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
