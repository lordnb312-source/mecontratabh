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
  "jaragua": ["Jaraguá", -19.8640, -43.9640],
  "dona clara": ["Dona Clara", -19.8740, -43.9470],
  "ouro preto": ["Ouro Preto", -19.8740, -43.9660],
  "santa amelia": ["Santa Amélia", -19.8530, -43.9680],
  "santa monica": ["Santa Mônica", -19.8420, -43.9780],
  "ceu azul": ["Céu Azul", -19.8190, -43.9770],
  "jardim leblon": ["Jardim Leblon", -19.8140, -43.9640],
  "planalto": ["Planalto", -19.8320, -43.9480],
  "itapoa": ["Itapoã", -19.8240, -43.9450],
  "sao luiz": ["São Luiz", -19.8660, -43.9750],
  "braunas": ["Braúnas", -19.8670, -43.9950],
  "manacas": ["Manacás", -19.8860, -44.0000],
  "alipio de melo": ["Alípio de Melo", -19.8920, -44.0120],
  "padre eustaquio": ["Padre Eustáquio", -19.9150, -43.9660],
  "nova suissa": ["Nova Suíça", -19.9310, -43.9820],
  "salgado filho": ["Salgado Filho", -19.9340, -43.9950],
  "betania": ["Betânia", -19.9620, -44.0150],
  "estoril": ["Estoril", -19.9600, -43.9780],
  "sao bento": ["São Bento", -19.9640, -43.9440],
  "villa da serra": ["Vila da Serra", -19.9790, -43.9450],
  "serra": ["Serra", -19.9380, -43.9180],
  "santa lucia": ["Santa Lúcia", -19.9490, -43.9260],
  "carmo": ["Carmo", -19.9400, -43.9350],
  "cruzeiro": ["Cruzeiro", -19.9450, -43.9280],
  "gameleira": ["Gameleira", -19.9240, -43.9850],
  "cabana": ["Cabana do Pai Tomás", -19.9340, -44.0200],
  "milionarios": ["Milionários", -19.9840, -44.0350],
  "teixeira dias": ["Teixeira Dias", -19.9900, -44.0200],
  "lindéia": ["Lindéia", -19.9980, -44.0300],
  "regina": ["Regina", -19.9950, -44.0450],
  "tirol": ["Tirol", -19.9860, -44.0550],
  "independencia": ["Independência", -20.0050, -44.0350],
  "vale do jatoba": ["Vale do Jatobá", -20.0150, -44.0250],
  "piratininga": ["Piratininga", -19.8250, -43.9250],
  "ribeiro de abreu": ["Ribeiro de Abreu", -19.8580, -43.9000],
  "goiania": ["Goiânia", -19.8710, -43.9010],
  "sao paulo": ["São Paulo", -19.8880, -43.9080],
  "fernao dias": ["Fernão Dias", -19.8950, -43.9130],
  "santa ines": ["Santa Inês", -19.9000, -43.9100],
  "boa vista": ["Boa Vista", -19.8950, -43.9050],
  "nova vista": ["Nova Vista", -19.9050, -43.8950],
  "sao geraldo": ["São Geraldo", -19.9080, -43.9050],
  "casa branca": ["Casa Branca", -19.9180, -43.8980],
  "sagrada familia": ["Sagrada Família", -19.9080, -43.9210],
  "horto": ["Horto", -19.9030, -43.9210],
  "pompeia": ["Pompéia", -19.9060, -43.9100],
  "esplanada": ["Esplanada", -19.9140, -43.9070],
  "vera cruz": ["Vera Cruz", -19.9200, -43.9000],
  "alto vera cruz": ["Alto Vera Cruz", -19.9240, -43.8950],
  "granja de freitas": ["Granja de Freitas", -19.9180, -43.8890],
  "taquaril": ["Taquaril", -19.9260, -43.8860],
  "baleia": ["Baleia", -19.9320, -43.9000],
  "paraiso": ["Paraíso", -19.9220, -43.9150],
  "santa efigenia": ["Santa Efigênia", -19.9230, -43.9180],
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

const AMBIGUOUS_NEIGHBORHOODS = new Set([
  "independencia", "floresta", "serra", "carmo", "cruzeiro", "horto",
  "baleia", "paraiso", "castelo", "prado", "regina", "tirol", "sao paulo",
  "boa vista", "nova vista", "casa branca", "cabana", "milionarios",
]);

function detectNeighborhood(location, city, description = "") {
  for (const [index, text] of [location, description].entries()) {
    const folded = fold(text);
    for (const [key, value] of Object.entries(NEIGHBORHOODS)) {
      if (key === "centro") continue;
      const escaped = key.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
      const pattern = new RegExp(`(^|[^a-z])${escaped}([^a-z]|$)`);
      if (!pattern.test(folded)) continue;
      // Na descrição, nomes que também são palavras comuns só contam com
      // contexto de lugar ("bairro Independência", "unidade no Prado"...),
      // para não transformar "busca independência" em localização.
      if (index === 1 && AMBIGUOUS_NEIGHBORHOODS.has(key)) {
        const contextual = new RegExp(
          `(bairro|local|unidade|loja|regiao|endereco)\\s+(de\\s+|do\\s+|da\\s+|no\\s+|na\\s+)?${escaped}([^a-z]|$)` +
          `|(^|[^a-z])(em|no|na)\\s+(o\\s+|a\\s+)?${escaped}([^a-z]|$)` +
          `|(^|[^a-z])${escaped}\\s*[-,/]\\s*(bh|belo horizonte)([^a-z]|$)`,
        );
        if (!contextual.test(folded)) continue;
      }
      return value;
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
  let city = detectCity(location);
  if (!city) return null;
  const description = cleanText(item?.snippet || item?.description, 2000);
  if (city === "Belo Horizonte") {
    const explicitText = fold(`${title} ${description}`);
    const explicitCity = Object.keys(METRO_CITIES)
      .filter((candidate) => candidate !== "Belo Horizonte")
      .find((candidate) => new RegExp(`\\b(em|para|local|unidade)\\s+(de\\s+)?${fold(candidate).replace(/[.*+?^${}()|[\]\\]/g, "\\$&")}\\b`).test(explicitText));
    if (explicitCity) city = explicitCity;
  }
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
    locationConfidence: neighborhood ? "neighborhood" : "city",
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

function dedupeJobs(jobs) {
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

async function fetchAreaJobs(env, area, radiusKm, city = "Belo Horizonte") {
  const maxPages = Math.max(1, Math.min(2, Number(env.MAX_PAGES_PER_AREA || 1)));
  const jobs = [];
  for (let page = 1; page <= maxPages; page += 1) {
    const response = await fetch(`https://br.jooble.org/api/${env.JOOBLE_API_KEY}`, {
      method: "POST",
      headers: { "content-type": "application/json", accept: "application/json" },
      body: JSON.stringify({
        keywords: AREA_KEYWORDS[area] || area,
        location: `${city}, Minas Gerais`,
        radius: String(nearestRadius(radiusKm)),
        page,
        ResultOnPage: 20,
        companysearch: false,
      }),
    });
    if (!response.ok) {
      const error = new Error(`Jooble respondeu HTTP ${response.status}`);
      error.status = response.status;
      throw error;
    }
    const payload = await response.json();
    const rawJobs = Array.isArray(payload.jobs) ? payload.jobs : [];
    for (const item of rawJobs) {
      const job = normalizeJoobleJob(item, area);
      if (job) jobs.push(job);
    }
    if (!rawJobs.length) break;
  }
  return dedupeJobs(jobs);
}

const CACHE_VERSION = "8";
const STALE_TTL_SECONDS = 48 * 60 * 60;

function cacheRequest(path) {
  return new Request(`https://cache.beagatrampo.local/${path}`, { method: "GET" });
}

function areaCachePath(kind, area, radiusKm, city = "Belo Horizonte") {
  const citySlug = encodeURIComponent(fold(city).replace(/\s+/g, "-"));
  return `${kind}/v${CACHE_VERSION}/${encodeURIComponent(fold(area))}/${citySlug}/r${nearestRadius(radiusKm)}`;
}

async function readCacheJson(cache, path, env = {}) {
  if (env.JOBS_KV) {
    try {
      const value = await env.JOBS_KV.get(path, "json");
      if (value) return value;
    } catch {
      // Fall through to Cache API.
    }
  }
  if (!cache) return null;
  try {
    const response = await cache.match(cacheRequest(path));
    return response ? await response.json() : null;
  } catch {
    return null;
  }
}

async function writeCacheJson(cache, ctx, path, body, ttlSeconds, env = {}) {
  if (env.JOBS_KV) {
    try {
      const put = env.JOBS_KV.put(path, JSON.stringify(body), { expirationTtl: ttlSeconds });
      if (ctx?.waitUntil) ctx.waitUntil(put);
      else await put;
    } catch {
      // Fall through to Cache API.
    }
  }
  if (!cache) return;
  const response = json(body, 200, ttlSeconds);
  try {
    const put = cache.put(cacheRequest(path), response);
    if (ctx?.waitUntil) ctx.waitUntil(put);
    else await put;
  } catch {
    // Cache é otimização; falha de cache não deve derrubar a resposta.
  }
}

function todayUtc() {
  return new Date().toISOString().slice(0, 10);
}

async function readSourceState(cache, env = {}) {
  const state = await readCacheJson(cache, `state/v${CACHE_VERSION}/jooble`, env);
  if (!state || state.day !== todayUtc()) {
    return { day: todayUtc(), used: 0, pausedUntil: 0, lastError: null };
  }
  return {
    day: state.day,
    used: Number(state.used || 0),
    pausedUntil: Number(state.pausedUntil || 0),
    lastError: state.lastError || null,
  };
}

async function writeSourceState(cache, ctx, state, env = {}) {
  // Estado da fonte precisa persistir antes da resposta: sem waitUntil,
  // para orçamento/pausa não se perderem entre requisições.
  await writeCacheJson(cache, null, `state/v${CACHE_VERSION}/jooble`, state, 36 * 60 * 60, env);
}

function qualityMetrics(jobs) {
  const total = jobs.length;
  const pct = (count) => total ? Math.round((count / total) * 100) : 0;
  return {
    total,
    salaryPct: pct(jobs.filter((job) => job.salaryMin || job.salaryMax).length),
    neighborhoodPct: pct(jobs.filter((job) => job.neighborhood).length),
    unknownCompanyPct: pct(jobs.filter((job) => job.company === "Empresa não informada").length),
    cities: [...new Set(jobs.map((job) => job.city))],
  };
}

function fitScore(profile, job) {
  let score = 0;
  const reasons = [];
  const gaps = [];
  const areas = (profile.areas || []).map(fold);
  if (areas.includes(fold(job.area || ""))) { score += 35; reasons.push("Área que você procura"); }
  else gaps.push("Área diferente das suas");
  const keywords = [...(profile.roles || []), ...(profile.skills || [])].map(fold).filter(Boolean);
  const text = fold(`${job.title || ""} ${job.description || ""}`);
  const matched = keywords.filter((k) => text.includes(k));
  if (keywords.length) {
    score += Math.round(30 * matched.length / keywords.length);
    if (matched.length) reasons.push(`Combina com: ${matched.slice(0, 3).join(", ")}`);
    else gaps.push("Cargo/habilidades não aparecem na vaga");
  }
  if (profile.city && fold(profile.city) === fold(job.city || "")) { score += 15; reasons.push("Na sua cidade"); }
  else if (job.city) gaps.push(`Cidade: ${job.city}`);
  if (profile.neighborhood && job.neighborhood && fold(profile.neighborhood) === fold(job.neighborhood)) {
    score += 5; reasons.push("No seu bairro");
  }
  const modes = (profile.modes || []).map((m) => String(m).toUpperCase());
  if (modes.length && modes.includes(job.mode)) { score += 10; reasons.push("Modelo que você aceita"); }
  else if (modes.length) gaps.push("Modelo diferente do desejado");
  if (profile.minSalary && (job.salaryMax || job.salaryMin)) {
    if ((job.salaryMax || job.salaryMin) >= profile.minSalary) { score += 10; reasons.push("Salário dentro do mínimo"); }
    else gaps.push("Salário abaixo do mínimo");
  } else if (profile.minSalary) {
    gaps.push("Salário não informado");
  }
  return { score: Math.min(100, score), reasons, gaps };
}

export default {
  async fetch(request, env, ctx) {
    const url = new URL(request.url);
    const cache = globalThis.caches?.default;
    const requestedCity = detectCity(url.searchParams.get("city") || "") || "Belo Horizonte";

    if (url.pathname === "/health") {
      return json({ ok: true, service: "mecontrata-bh-api", runtime: "cloudflare-workers" });
    }

    if (url.pathname === "/sources/status") {
      const state = await readSourceState(cache, env);
      return json({
        sources: [{
          name: "Jooble",
          configured: Boolean(env.JOOBLE_API_KEY),
          lastError: state.lastError,
          pausedUntil: state.pausedUntil > Date.now() ? new Date(state.pausedUntil).toISOString() : null,
          dailyBudgetUsed: state.used,
          dailyBudget: Number(env.JOOBLE_DAILY_BUDGET || 80),
          durableCache: Boolean(env.JOBS_KV),
        }],
        cacheTtlSeconds: Number(env.CACHE_TTL_SECONDS || 21600),
        staleTtlSeconds: STALE_TTL_SECONDS,
      });
    }

    if (url.pathname === "/quality/status") {
      const radiusKm = Math.max(1, Math.min(100, Number(url.searchParams.get("radiusKm") || 20)));
      const areas = [];
      let total = 0;
      let salary = 0;
      let neighborhood = 0;
      for (const area of AREAS) {
        const entry = await readCacheJson(cache, areaCachePath("fresh", area, radiusKm, requestedCity), env)
          || await readCacheJson(cache, areaCachePath("stale", area, radiusKm, requestedCity), env);
        if (!entry?.jobs) continue;
        areas.push({ area, generatedAt: entry.generatedAt, quality: entry.quality });
        total += entry.jobs.length;
        salary += entry.jobs.filter((job) => job.salaryMin || job.salaryMax).length;
        neighborhood += entry.jobs.filter((job) => job.neighborhood).length;
      }
      const pct = (count) => total ? Math.round((count / total) * 100) : 0;
      return json({
        areas,
        totals: { jobs: total, salaryPct: pct(salary), neighborhoodPct: pct(neighborhood) },
        note: "Somente cache; esta rota não consulta a Jooble.",
      });
    }


    if (url.pathname === "/fit" && request.method === "POST") {
      let payload;
      try { payload = await request.json(); } catch { return json({ error: { code: "INVALID_JSON" } }, 400); }
      const profile = payload?.profile || {};
      const jobs = Array.isArray(payload?.jobs) ? payload.jobs.slice(0, 100) : [];
      const ranked = jobs.map((job) => ({ id: job.id, ...fitScore(profile, job) }))
        .sort((a, b) => b.score - a.score);
      return json({ ranked, note: "Compatibilidade calculada sem IA e sem guardar perfil." });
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
    const searchAreas = areas.length ? areas : ["Administrativo"];
    const radiusKm = Math.max(1, Math.min(100, Number(url.searchParams.get("radiusKm") || 20)));
    const cacheTtl = Math.max(300, Number(env.CACHE_TTL_SECONDS || 21600));
    const dailyBudget = Math.max(1, Number(env.JOOBLE_DAILY_BUDGET || 80));
    const pauseSeconds = Math.max(60, Number(env.JOOBLE_PAUSE_SECONDS || 3600));
    const state = await readSourceState(cache, env);
    const warnings = [];
    const allJobs = [];
    const areaMeta = [];
    let stale = false;
    let oldestGeneratedAt = null;

    for (const area of searchAreas) {
      const fresh = await readCacheJson(cache, areaCachePath("fresh", area, radiusKm, requestedCity), env);
      if (fresh?.jobs) {
        allJobs.push(...fresh.jobs);
        areaMeta.push({ area, generatedAt: fresh.generatedAt, stale: false, quality: fresh.quality });
        oldestGeneratedAt = oldestGeneratedAt && oldestGeneratedAt < fresh.generatedAt
          ? oldestGeneratedAt : fresh.generatedAt;
        continue;
      }

      const staleEntry = await readCacheJson(cache, areaCachePath("stale", area, radiusKm, requestedCity), env);
      const paused = state.pausedUntil > Date.now();
      const budgetExceeded = state.used >= dailyBudget;

      if (paused || budgetExceeded) {
        const message = paused
          ? "Jooble em pausa após limite temporário."
          : "Orçamento diário de consultas da Jooble atingido.";
        warnings.push({ source: "Jooble", area, message });
        if (staleEntry?.jobs) {
          stale = true;
          allJobs.push(...staleEntry.jobs);
          areaMeta.push({ area, generatedAt: staleEntry.generatedAt, stale: true, quality: staleEntry.quality });
          oldestGeneratedAt = oldestGeneratedAt && oldestGeneratedAt < staleEntry.generatedAt
            ? oldestGeneratedAt : staleEntry.generatedAt;
        }
        continue;
      }

      try {
        state.used += 1;
        const jobs = await fetchAreaJobs(env, area, radiusKm, requestedCity);
        const entry = {
          jobs,
          generatedAt: new Date().toISOString(),
          quality: qualityMetrics(jobs),
        };
        await writeCacheJson(cache, ctx, areaCachePath("fresh", area, radiusKm, requestedCity), entry, cacheTtl, env);
        if (jobs.length) {
          await writeCacheJson(cache, ctx, areaCachePath("stale", area, radiusKm, requestedCity), entry, STALE_TTL_SECONDS, env);
        }
        allJobs.push(...jobs);
        areaMeta.push({ area, generatedAt: entry.generatedAt, stale: false, quality: entry.quality });
        oldestGeneratedAt = oldestGeneratedAt && oldestGeneratedAt < entry.generatedAt
          ? oldestGeneratedAt : entry.generatedAt;
      } catch (error) {
        state.lastError = String(error?.message || "Erro inesperado");
        if (error?.status === 429) {
          state.pausedUntil = Date.now() + pauseSeconds * 1000;
        }
        warnings.push({ source: "Jooble", area, message: state.lastError });
        if (staleEntry?.jobs) {
          stale = true;
          allJobs.push(...staleEntry.jobs);
          areaMeta.push({ area, generatedAt: staleEntry.generatedAt, stale: true, quality: staleEntry.quality });
          oldestGeneratedAt = oldestGeneratedAt && oldestGeneratedAt < staleEntry.generatedAt
            ? oldestGeneratedAt : staleEntry.generatedAt;
        }
      }
    }

    await writeSourceState(cache, ctx, state, env);
    const jobs = dedupeJobs(allJobs);
    const body = {
      jobs,
      generatedAt: oldestGeneratedAt,
      stale,
      warnings,
      areas: areaMeta,
      sources: [{
        name: "Jooble",
        configured: true,
        lastError: state.lastError,
        pausedUntil: state.pausedUntil > Date.now() ? new Date(state.pausedUntil).toISOString() : null,
      }],
    };

    if (!jobs.length && warnings.length) {
      return json({
        ...body,
        error: {
          code: "SOURCES_UNAVAILABLE",
          message: "A fonte configurada não respondeu agora.",
        },
      }, 502);
    }
    return json(body, 200, Math.min(cacheTtl, 900));
  },
};
