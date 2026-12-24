import assert from "node:assert/strict";
import test from "node:test";
import worker, { normalizeJoobleJob } from "../src/index.js";

test("health responde sem segredo", async () => {
  const response = await worker.fetch(new Request("https://api.example/health"), {}, {});
  assert.equal(response.status, 200);
  assert.equal((await response.json()).ok, true);
});

test("jobs sem segredo não inventa vagas", async () => {
  const response = await worker.fetch(
    new Request("https://api.example/jobs?areas=Vendas"),
    {},
    {},
  );
  assert.equal(response.status, 503);
  assert.deepEqual((await response.json()).jobs, []);
});

test("normaliza vaga da Jooble na RMBH", () => {
  const job = normalizeJoobleJob({
    id: 123,
    title: "Vendedor",
    company: "Loja Exemplo",
    location: "Savassi, Belo Horizonte - MG",
    snippet: "Atendimento e vendas presenciais",
    salary: "R$ 2.500 - R$ 3.500",
    updated: "2026-12-23T12:00:00Z",
    link: "https://example.com/vaga",
  }, "Vendas");
  assert.equal(job.city, "Belo Horizonte");
  assert.equal(job.neighborhood, "Savassi");
  assert.equal(job.salaryMin, 2500);
  assert.equal(job.salaryMax, 3500);
  assert.equal(job.source, "Jooble");
});

test("descarta vaga fora da RMBH", () => {
  assert.equal(normalizeJoobleJob({
    title: "Vendedor",
    location: "São Paulo - SP",
  }, "Vendas"), null);
});

test("descarta vaga estrangeira classificada incorretamente em BH", () => {
  assert.equal(normalizeJoobleJob({
    title: "Especialista em Sistemas de Granadas",
    company: "Combined",
    location: "Belo Horizonte - MG",
    snippet: "Serviço oficial nas unidades militares das Forças Armadas da Ucrânia",
    salary: "US$ 1100 – 2800 por mês",
  }, "Tecnologia"), null);
});

test("marca híbrido quando há trabalho presencial e remoto", () => {
  const job = normalizeJoobleJob({
    title: "Analista de Suporte",
    company: "Empresa Exemplo",
    location: "Belo Horizonte - MG",
    snippet: "Provide on-site and remote technical support to users",
  }, "Tecnologia");
  assert.equal(job.mode, "HIBRIDO");
});

test("detecta bairro citado no título da vaga", () => {
  const job = normalizeJoobleJob({
    title: "Operador de Loja - BH Buritis",
    company: "Loja Exemplo",
    location: "Belo Horizonte - MG",
    snippet: "Atendimento ao cliente e reposição de mercadorias",
  }, "Comércio Varejista");
  assert.equal(job.neighborhood, "Buritis");
});

test("não confunde profissional com bairro Sion", () => {
  const job = normalizeJoobleJob({
    title: "Cozinheiro",
    company: "Restaurante Exemplo",
    location: "Belo Horizonte - MG",
    snippet: "Área e especialização profissional: Alimentação",
  }, "Alimentação");
  assert.equal(job.neighborhood, "");
});

test("descarta vaga de outra cidade e incompatível com a área", () => {
  assert.equal(normalizeJoobleJob({
    title: "PROFESSOR ES II - Psicologia | Unisul - Itajaí",
    location: "Belo Horizonte - MG",
    snippet: "Docência presencial",
  }, "Educação"), null);
  assert.equal(normalizeJoobleJob({
    title: "Analista de Tráfego Pago",
    location: "Belo Horizonte - MG",
    snippet: "Campanhas digitais",
  }, "Financeiro"), null);
});

test("limpa empresa que é apenas slogan de recrutamento", () => {
  const job = normalizeJoobleJob({
    title: "Analista de Suporte Junior",
    company: "VENHA SER #SANGUELARANJA 🧡🚀",
    location: "Belo Horizonte - MG",
    snippet: "Suporte técnico presencial em Belo Horizonte",
  }, "Tecnologia");
  assert.equal(job.company, "Empresa não informada");
});


function fakeCache() {
  const store = new Map();
  return {
    store,
    async match(request) {
      const response = store.get(request.url);
      return response ? response.clone() : undefined;
    },
    async put(request, response) {
      store.set(request.url, response.clone());
    },
  };
}

function joobleResponse(title) {
  return new Response(JSON.stringify({
    jobs: [{
      id: title,
      title,
      company: "Empresa Exemplo",
      location: "Belo Horizonte - MG",
      snippet: "Trabalho presencial em Belo Horizonte",
      salary: "R$ 2.500",
      updated: "2026-12-23T12:00:00Z",
      link: "https://example.com/vaga",
    }],
  }), { status: 200, headers: { "content-type": "application/json" } });
}

test("cache por área reaproveita área comum entre combinações", async () => {
  const originalFetch = globalThis.fetch;
  const originalCaches = globalThis.caches;
  let calls = 0;
  globalThis.caches = { default: fakeCache() };
  globalThis.fetch = async (_url, options) => {
    calls += 1;
    const body = JSON.parse(options.body);
    return joobleResponse(body.keywords.includes("vendas") ? "Vendedor" : "Analista de Suporte");
  };
  try {
    const env = { JOOBLE_API_KEY: "test", CACHE_TTL_SECONDS: "21600" };
    const first = await worker.fetch(new Request("https://api.example/jobs?areas=Tecnologia,Vendas"), env, {});
    assert.equal(first.status, 200);
    assert.equal(calls, 2);
    const second = await worker.fetch(new Request("https://api.example/jobs?areas=Vendas,Saúde"), env, {});
    assert.equal(second.status, 200);
    assert.equal(calls, 3);
  } finally {
    globalThis.fetch = originalFetch;
    globalThis.caches = originalCaches;
  }
});

test("429 usa última lista boa e marca resposta como antiga", async () => {
  const originalFetch = globalThis.fetch;
  const originalCaches = globalThis.caches;
  const cache = fakeCache();
  globalThis.caches = { default: cache };
  let fail = false;
  globalThis.fetch = async () => fail
    ? new Response("limited", { status: 429 })
    : joobleResponse("Vendedor");
  try {
    const env = { JOOBLE_API_KEY: "test", CACHE_TTL_SECONDS: "21600" };
    const first = await worker.fetch(new Request("https://api.example/jobs?areas=Vendas"), env, {});
    assert.equal(first.status, 200);
    for (const key of [...cache.store.keys()]) {
      if (key.includes("/fresh/")) cache.store.delete(key);
    }
    fail = true;
    const second = await worker.fetch(new Request("https://api.example/jobs?areas=Vendas"), env, {});
    const body = await second.json();
    assert.equal(second.status, 200);
    assert.equal(body.stale, true);
    assert.equal(body.jobs.length, 1);
    assert.match(body.warnings[0].message, /429/);
  } finally {
    globalThis.fetch = originalFetch;
    globalThis.caches = originalCaches;
  }
});


test("detecta bairro expandido e confiança de localização", () => {
  const job = normalizeJoobleJob({
    title: "Atendente - Padre Eustáquio",
    company: "Loja Exemplo",
    location: "Belo Horizonte - MG",
    snippet: "Atendimento presencial",
  }, "Atendimento ao Cliente");
  assert.equal(job.neighborhood, "Padre Eustáquio");
  assert.equal(job.locationConfidence, "neighborhood");
});

test("corrige cidade metropolitana explícita no texto", () => {
  const job = normalizeJoobleJob({
    title: "Vendedor para unidade em Contagem",
    company: "Loja Exemplo",
    location: "Belo Horizonte - MG",
    snippet: "Vaga presencial para unidade em Contagem",
  }, "Vendas");
  assert.equal(job.city, "Contagem");
});

test("não confunde palavra comum com bairro ambíguo", () => {
  const comum = normalizeJoobleJob({
    title: "Consultor de Vendas",
    company: "Empresa Exemplo",
    location: "Belo Horizonte - MG",
    snippet: "Você tem paixão por vendas e busca independência financeira",
  }, "Vendas");
  assert.equal(comum.neighborhood, "");
  assert.equal(comum.locationConfidence, "city");

  const contextual = normalizeJoobleJob({
    title: "Consultor de Vendas",
    company: "Empresa Exemplo",
    location: "Belo Horizonte - MG",
    snippet: "Vaga presencial para unidade no bairro Independência",
  }, "Vendas");
  assert.equal(contextual.neighborhood, "Independência");
});

test("busca direcionada por cidade metropolitana", async () => {
  const originalFetch = globalThis.fetch;
  const originalCaches = globalThis.caches;
  let location = "";
  globalThis.caches = { default: fakeCache() };
  globalThis.fetch = async (_url, options) => {
    location = JSON.parse(options.body).location;
    return new Response(JSON.stringify({
      jobs: [{
        id: 1, title: "Operador de Estoque", company: "Empresa Exemplo",
        location: "Contagem - MG", snippet: "Trabalho presencial em Contagem",
        salary: "R$ 2.200", updated: "2026-12-23T12:00:00Z",
        link: "https://example.com/vaga",
      }],
    }), { status: 200, headers: { "content-type": "application/json" } });
  };
  try {
    const env = { JOOBLE_API_KEY: "test" };
    const response = await worker.fetch(
      new Request("https://api.example/jobs?areas=Logística&city=Contagem"), env, {});
    const body = await response.json();
    assert.equal(location, "Contagem, Minas Gerais");
    assert.equal(body.jobs[0].city, "Contagem");
  } finally {
    globalThis.fetch = originalFetch;
    globalThis.caches = originalCaches;
  }
});

test("rota de qualidade responde sem consultar a fonte", async () => {
  const originalCaches = globalThis.caches;
  globalThis.caches = { default: fakeCache() };
  try {
    const response = await worker.fetch(
      new Request("https://api.example/quality/status"), {}, {});
    assert.equal(response.status, 200);
    const body = await response.json();
    assert.equal(body.totals.jobs, 0);
  } finally {
    globalThis.caches = originalCaches;
  }
});

test("compatibilidade pontua e explica sem inventar", async () => {
  const response = await worker.fetch(new Request("https://api.example/fit", {
    method: "POST",
    headers: { "content-type": "application/json" },
    body: JSON.stringify({
      profile: { areas: ["Vendas"], roles: ["vendedor"], skills: ["atendimento"],
        city: "Belo Horizonte", modes: ["PRESENCIAL"], minSalary: 2000 },
      jobs: [
        { id: "a", area: "Vendas", title: "Vendedor", description: "atendimento ao cliente",
          city: "Belo Horizonte", mode: "PRESENCIAL", salaryMax: 2500 },
        { id: "b", area: "Saúde", title: "Enfermeiro", description: "hospital",
          city: "Betim", mode: "PRESENCIAL", salaryMax: 1500 },
      ],
    }),
  }), {}, {});
  const body = await response.json();
  assert.equal(body.ranked[0].id, "a");
  assert.ok(body.ranked[0].score >= 90);
  assert.ok(body.ranked[0].reasons.length >= 3);
  assert.ok(body.ranked[1].gaps.length >= 2);
});
