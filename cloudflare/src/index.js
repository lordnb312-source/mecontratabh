const AREAS = [
  "Tecnologia", "Administrativo", "Vendas", "Atendimento ao Cliente",
  "Saúde", "Educação", "Logística", "Financeiro", "Engenharia",
  "Construção Civil", "Alimentação", "Serviços Gerais", "Indústria",
  "Transporte", "Marketing", "Recursos Humanos", "Jurídico",
  "Beleza e Estética", "Segurança", "Comércio Varejista",
];

const AREA_KEYWORDS = {
  "Tecnologia": "tecnologia suporte desenvolvedor analista sistemas",
  "Administrativo": "administrativo assistente auxiliar escritório",
  "Vendas": "vendas vendedor consultor comercial",
  "Atendimento ao Cliente": "atendimento cliente recepcionista call center",
  "Saúde": "saúde enfermagem técnico enfermeiro",
  "Educação": "educação professor educador escola",
  "Logística": "logística estoque expedição almoxarifado",
  "Financeiro": "financeiro contas pagar receber analista",
  "Engenharia": "engenharia engenheiro técnico",
  "Construção Civil": "construção civil obra pedreiro",
  "Alimentação": "alimentação cozinheiro restaurante cozinha",
  "Serviços Gerais": "serviços gerais limpeza auxiliar",
  "Indústria": "indústria produção operador fábrica",
  "Transporte": "transporte motorista entregador",
  "Marketing": "marketing digital conteúdo social media",
  "Recursos Humanos": "recursos humanos recrutamento pessoal",
  "Jurídico": "jurídico advogado assistente jurídico",
  "Beleza e Estética": "beleza estética cabeleireiro manicure",
  "Segurança": "segurança vigilante porteiro",
  "Comércio Varejista": "varejo loja caixa repositor",
};

const METRO_CITIES = {
  "Belo Horizonte": [-19.9191, -43.9386], "Contagem": [-19.9320, -44.0530],
  "Betim": [-19.9670, -44.1980], "Nova Lima": [-19.9850, -43.8500],
  "Santa Luzia": [-19.7690, -43.8510], "Ribeirão das Neves": [-19.7670, -44.0860],
  "Ibirité": [-20.0220, -44.0570], "Sabará": [-19.8890, -43.8060],
  "Lagoa Santa": [-19.6270, -43.8880], "Vespasiano": [-19.6910, -43.9200],
  "Esmeraldas": [-19.7610, -44.3130], "Caeté": [-19.8840, -43.6720],
  "Brumadinho": [-20.1430, -44.2000], "Mateus Leme": [-19.9870, -44.4260],
  "Sarzedo": [-20.0350, -44.1450], "Mário Campos": [-20.0540, -44.1870],
  "São Joaquim de Bicas": [-20.0540, -44.2730], "Confins": [-19.6320, -43.9660],
  "Pedro Leopoldo": [-19.6180, -44.0430], "Juatuba": [-19.9530, -44.3380],
  "Igarapé": [-20.0710, -44.3050], "Raposos": [-19.9670, -43.8030],
  "Rio Acima": [-20.0850, -43.7920], "Florestal": [-19.8840, -44.4310],
};

const NEIGHBORHOODS = {
  "centro": ["Centro", -19.9191, -43.9386],
  "savassi": ["Savassi", -19.9360, -43.9340],
  "santa efigenia": ["Santa Efigênia", -19.9230, -43.9180],
  "cidade nova": ["Cidade Nova", -19.8860, -43.9270],
  "pampulha": ["Pampulha", -19.8510, -43.9670],
  "venda nova": ["Venda Nova", -19.8150, -43.9530],
  "buritis": ["Buritis", -19.9710, -43.9630],
  "barreiro": ["Barreiro", -19.9760, -44.0240],
  "eldorado": ["Eldorado", -19.9320, -44.0530],
  "mangabeiras": ["Mangabeiras", -19.9530, -43.9180],
  "belvedere": ["Belvedere", -19.9770, -43.9440],
  "floresta": ["Floresta", -19.9110, -43.9230],
  "barro preto": ["Barro Preto", -19.9220, -43.9470],
  "castelo": ["Castelo", -19.8890, -43.9990],
  "lourdes": ["Lourdes", -19.9350, -43.9450],
  "funcionarios": ["Funcionários", -19.9300, -43.9330],
  "santo agostinho": ["Santo Agostinho", -19.9280, -43.9480],
  "santa tereza": ["Santa Tereza", -19.9120, -43.9130],
  "sion": ["Sion", -19.9480, -43.9330],
  "anchieta": ["Anchieta", -19.9470, -43.9210],
  "gutierrez": ["Gutierrez", -19.9340, -43.9590],
  "prado": ["Prado", -19.9230, -43.9620],
  "carlos prates": ["Carlos Prates", -19.9150, -43.9580],
  "sao pedro": ["São Pedro", -19.9430, -43.9280],
};

export function fold(value) {
  return String(value ?? "")
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "")
    .toLowerCase()
    .trim();
}

export function cleanText(value, limit = 2000) {
  return String(value ?? "")
    .replace(/<[^>]+>/g, " ")
    .replace(/&nbsp;/gi, " ")
    .replace(/&amp;/gi, "&")
    .replace(/\s+/g, " ")
    .trim()
    .slice(0, limit);
}

function canonicalAreas(raw) {
  const result = [];
  for (const item of String(raw ?? "").split(",")) {
    const area = AREAS.find((candidate) => fold(candidate) === fold(item));
    if (area && !result.includes(area)) result.push(area);
    if (result.length === 5) break;
  }
  return result;
}

function detectCity(location) {
  const folded = fold(location);
  const cities = Object.keys(METRO_CITIES).sort((a, b) => b.length - a.length);
  return cities.find((city) => {
    const pattern = new RegExp(`(^|[^a-z])${fold(city).replace(/[.*+?^${}()|[\]\\]/g, "\\$&")}([^a-z]|$)`);
    return pattern.test(folded);
  }) ?? null;
}

function detectNeighborhood(location, city, description = "") {
  for (const text of [location, description]) {
    const folded = fold(text);
    for (const [key, value] of Object.entries(NEIGHBORHOODS)) {
      const pattern = new RegExp(`(^|[^a-z])${key.replace(/[.*+?^${}()|[\]\\]/g, "\\$&")}([^a-z]|$)`);
      if (key !== "centro" && pattern.test(folded)) return value;
    }
  }
  if (fold(location).includes("centro")) return NEIGHBORHOODS.centro;
  const [lat, lng] = METRO_CITIES[city] ?? [null, null];
  return ["", lat, lng];
}

function detectMode(title, description, type = "") {
  const text = fold(`${title} ${description} ${type}`);
  const remote = ["remoto", "home office", "remote", "trabalho a distancia"]
    .some((term) => text.includes(term));
  const onsite = ["presencial", "on-site", "onsite", "no local"]
    .some((term) => text.includes(term));
  if (text.includes("hibrido") || text.includes("hybrid") || (remote && onsite)) return "HIBRIDO";
  if (remote) return "REMOTO";
  return "PRESENCIAL";
}

function isClearlyOutsideRegion(title, description, salary) {
  const text = fold(`${title} ${description}`);
  const foreignConflict = [
    "ucrania", "forcas armadas", "linha de frente", "sistemas de granadas",
    "servico militar", "unidades militares", "relocate to", "us market",
    "itajai", "unisul",
  ].some((term) => text.includes(term));
  const foreignSalary = /us\$|usd|eur|€/i.test(String(salary ?? ""));
  const localEvidence = ["belo horizonte", "minas gerais", "regiao metropolitana", " bh"]
    .some((term) => text.includes(term));
  return foreignConflict || (foreignSalary && !localEvidence);
}

function isAreaMismatch(title, area) {
  const text = fold(title);
  const mismatches = {
    "Financeiro": ["trafego pago", "social media", "marketing digital"],
    "Marketing": ["servico social", "assistente social"],
    "Beleza e Estética": ["professor", "gerente de contas"],
    "Educação": ["auxiliar de servicos gerais"],
  };
  return (mismatches[area] ?? []).some((term) => text.includes(term));
}

function cleanCompany(value, title) {
  const company = cleanText(value, 200)
    .replace(/[#*_~`]/g, " ")
    .replace(/[\u{1F300}-\u{1FAFF}\u{2600}-\u{27BF}]/gu, " ")
    .replace(/\s+/g, " ")
    .trim();
  const folded = fold(company);
  if (!company || folded === fold(title) || folded.startsWith("venha ser") ||
      ["administrador de redes", "consultor de vendas"].includes(folded)) {
    return "Empresa não informada";
  }
  return company;
}

function parseSalary(text) {
  const values = [];
  for (const match of String(text ?? "").matchAll(/\d{1,3}(?:[.\s]\d{3})*(?:,\d{1,2})?|\d+(?:[.,]\d+)?/g)) {
    let value = Number(match[0].replace(/\./g, "").replace(",", "."));
    if (!Number.isFinite(value) || value <= 0) continue;
    if (value >= 12000) value /= 12;
    value = Math.round(value);
    if (value >= 300 && value <= 100000) values.push(value);
  }
  if (!values.length) return [null, null];
  return [Math.min(...values), Math.max(...values)];
}

function parseDateMillis(value) {
  const parsed = Date.parse(String(value ?? ""));
  return Number.isFinite(parsed) ? parsed : Date.now();
}

export function normalizeJoobleJob(item, requestedArea) {
  const title = cleanText(item?.title, 300);
  if (!title) return null;
  const location = cleanText(item?.location, 300);
  const city = detectCity(location);
  if (!city) return null;
  const description = cleanText(item?.snippet || item?.description, 2000);
  if (isClearlyOutsideRegion(title, description, item?.salary)) return null;
  if (isAreaMismatch(title, requestedArea)) return null;
  const [neighborhood, lat, lng] = detectNeighborhood(location, city, `${title} ${description}`);
  const [salaryMin, salaryMax] = parseSalary(item?.salary);
  const company = cleanCompany(item?.company, title);
  const sourceUrl = cleanText(item?.link, 1000);
  return {
    id: String(item?.id ?? `${fold(title)}-${fold(company)}`).trim(),
    title,
    company,
    area: requestedArea,
    description,
    neighborhood,
    city,
    lat,
    lng,
    mode: detectMode(title, description, item?.type),
    salaryMin,
    salaryMax,
    publishedAtMillis: parseDateMillis(item?.updated),
    source: "Jooble",
    sourceUrl,
  };
}

function nearestRadius(radiusKm) {
  return [0, 4, 8, 16, 26, 40, 80]
    .reduce((best, value) => Math.abs(value - radiusKm) < Math.abs(best - radiusKm) ? value : best, 0);
}

function json(body, status = 200, cacheTtl = 0) {
  const headers = { "content-type": "application/json; charset=utf-8" };
  if (cacheTtl > 0) headers["cache-control"] = `public, max-age=${cacheTtl}`;
  return new Response(JSON.stringify(body), { status, headers });
}

async function fetchJobs(env, areas, radiusKm) {
  const searchAreas = areas.length ? areas : ["Administrativo"];
  const maxPages = Math.max(1, Math.min(2, Number(env.MAX_PAGES_PER_AREA || 1)));
  const jobs = [];

  for (const area of searchAreas) {
    for (let page = 1; page <= maxPages; page += 1) {
      const response = await fetch(`https://br.jooble.org/api/${env.JOOBLE_API_KEY}`, {
        method: "POST",
        headers: { "content-type": "application/json", accept: "application/json" },
        body: JSON.stringify({
          keywords: AREA_KEYWORDS[area] || area,
          location: "Belo Horizonte, Minas Gerais",
          radius: String(nearestRadius(radiusKm)),
          page,
          ResultOnPage: 20,
          companysearch: false,
        }),
      });
      if (!response.ok) throw new Error(`Jooble respondeu HTTP ${response.status}`);
      const payload = await response.json();
      const rawJobs = Array.isArray(payload.jobs) ? payload.jobs : [];
      for (const item of rawJobs) {
        const job = normalizeJoobleJob(item, area);
        if (job) jobs.push(job);
      }
      if (!rawJobs.length) break;
    }
  }

  const seen = new Set();
  return jobs
    .filter((job) => {
      const titleKey = fold(job.title)
        .replace(/\b(cozinheira|vendedora|operadora|assistente administrativa)\b/g, (term) => ({
          "cozinheira": "cozinheiro",
          "vendedora": "vendedor",
          "operadora": "operador",
          "assistente administrativa": "assistente administrativo",
        }[term]))
        .replace(/[^a-z0-9 ]/g, " ")
        .replace(/\s+/g, " ")
        .trim();
      const companyKey = fold(job.company)
        .replace(/\b(group|grupo|brasil|ltda|limitada|eireli|sa)\b/g, " ")
        .replace(/\s+/g, " ")
        .trim();
      const descriptionKey = fold(job.description)
        .replace(/[^a-z0-9 ]/g, " ")
        .replace(/\s+/g, " ")
        .trim()
        .slice(0, 180);
      const keys = [
        `${titleKey}|${companyKey}|${fold(job.city)}`,
        `${titleKey}|${descriptionKey}`,
      ];
      if (keys.some((key) => seen.has(key))) return false;
      keys.forEach((key) => seen.add(key));
      return true;
    })
    .sort((a, b) => b.publishedAtMillis - a.publishedAtMillis)
    .slice(0, 300);
}

export default {
  async fetch(request, env, ctx) {
    const url = new URL(request.url);

    if (url.pathname === "/health") {
      return json({ ok: true, service: "mecontrata-bh-api", runtime: "cloudflare-workers" });
    }

    if (url.pathname === "/sources/status") {
      return json({
        sources: [{ name: "Jooble", configured: Boolean(env.JOOBLE_API_KEY), lastError: null }],
        cacheTtlSeconds: Number(env.CACHE_TTL_SECONDS || 21600),
      });
    }

    if (url.pathname !== "/jobs") {
      return json({ error: { code: "NOT_FOUND", message: "Rota não encontrada." } }, 404);
    }

    if (!env.JOOBLE_API_KEY) {
      return json({
        jobs: [],
        error: {
          code: "NO_SOURCES_CONFIGURED",
          message: "Configure o segredo JOOBLE_API_KEY na Cloudflare.",
        },
        sources: [{ name: "Jooble", configured: false, lastError: null }],
      }, 503);
    }

    const areas = canonicalAreas(url.searchParams.get("areas"));
    const radiusKm = Math.max(1, Math.min(100, Number(url.searchParams.get("radiusKm") || 20)));
    const cacheTtl = Math.max(300, Number(env.CACHE_TTL_SECONDS || 21600));
    const cacheUrl = new URL(url);
    cacheUrl.search = new URLSearchParams({
      qualityVersion: "5",
      areas: [...areas].sort().join(","),
      city: url.searchParams.get("city") || "Belo Horizonte",
      radiusKm: String(radiusKm),
    }).toString();
    const cacheKey = new Request(cacheUrl.toString(), { method: "GET" });
    const cache = globalThis.caches?.default;

    if (cache) {
      const cached = await cache.match(cacheKey);
      if (cached) return cached;
    }

    try {
      const jobs = await fetchJobs(env, areas, radiusKm);
      const response = json({ jobs }, 200, cacheTtl);
      if (cache && ctx?.waitUntil) ctx.waitUntil(cache.put(cacheKey, response.clone()));
      return response;
    } catch (error) {
      return json({
        jobs: [],
        error: {
          code: "SOURCES_UNAVAILABLE",
          message: "A fonte configurada não respondeu agora.",
        },
        warnings: [{ source: "Jooble", message: String(error?.message || "Erro inesperado") }],
      }, 502);
    }
  },
};
