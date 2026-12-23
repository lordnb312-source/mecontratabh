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
