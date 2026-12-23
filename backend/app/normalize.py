from __future__ import annotations
import hashlib, html, re, unicodedata
from datetime import datetime, timezone

AREAS = [
    "Tecnologia", "Administrativo", "Vendas", "Atendimento ao Cliente",
    "Saúde", "Educação", "Logística", "Financeiro", "Engenharia",
    "Construção Civil", "Alimentação", "Serviços Gerais", "Indústria",
    "Transporte", "Marketing", "Recursos Humanos", "Jurídico",
    "Beleza e Estética", "Segurança", "Comércio Varejista",
]

# Palavras de busca por área. São termos genéricos de cargo/área, usados
# somente nas APIs oficiais configuradas.
AREA_KEYWORDS = {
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
}

AREA_HINTS = {
    "Tecnologia": ["tecnologia", "software", "desenvolvedor", "programador", "suporte tecnico", "help desk", "sistemas", "dados", "ti "],
    "Administrativo": ["administrativo", "assistente administrativo", "auxiliar administrativo", "escritorio", "secretaria"],
    "Vendas": ["vendas", "vendedor", "consultor comercial", "representante comercial"],
    "Atendimento ao Cliente": ["atendimento", "recepcionista", "telemarketing", "call center", "sac"],
    "Saúde": ["enfermagem", "enfermeiro", "hospital", "clinica", "farmacia", "saude"],
    "Educação": ["professor", "educador", "escola", "pedagog"],
    "Logística": ["logistica", "estoque", "expedicao", "almoxarifado", "separador"],
    "Financeiro": ["financeiro", "contas a pagar", "contas a receber", "contabil", "fiscal"],
    "Engenharia": ["engenharia", "engenheiro"],
    "Construção Civil": ["construcao", "obra", "pedreiro", "servente", "mestre de obras"],
    "Alimentação": ["cozinheiro", "cozinha", "restaurante", "padaria", "alimentacao", "garcom"],
    "Serviços Gerais": ["servicos gerais", "limpeza", "faxineir", "conservacao"],
    "Indústria": ["industria", "producao", "operador de maquina", "fabrica"],
    "Transporte": ["motorista", "entregador", "transporte", "cnh"],
    "Marketing": ["marketing", "social media", "conteudo", "publicidade"],
    "Recursos Humanos": ["recursos humanos", "recrutamento", "departamento pessoal", " rh"],
    "Jurídico": ["juridico", "advogado", "advocacia"],
    "Beleza e Estética": ["beleza", "estetica", "cabeleireiro", "manicure", "barbeiro"],
    "Segurança": ["vigilante", "porteiro", "seguranca patrimonial"],
    "Comércio Varejista": ["varejo", "loja", "caixa", "repositor", "estoquista"],
}

METRO_CITIES = {
    "Belo Horizonte": (-19.9191, -43.9386), "Contagem": (-19.9320, -44.0530),
    "Betim": (-19.9670, -44.1980), "Nova Lima": (-19.9850, -43.8500),
    "Santa Luzia": (-19.7690, -43.8510), "Ribeirão das Neves": (-19.7670, -44.0860),
    "Ibirité": (-20.0220, -44.0570), "Sabará": (-19.8890, -43.8060),
    "Lagoa Santa": (-19.6270, -43.8880), "Vespasiano": (-19.6910, -43.9200),
    "Esmeraldas": (-19.7610, -44.3130), "Caeté": (-19.8840, -43.6720),
    "Brumadinho": (-20.1430, -44.2000), "Mateus Leme": (-19.9870, -44.4260),
    "Sarzedo": (-20.0350, -44.1450), "Mário Campos": (-20.0540, -44.1870),
    "São Joaquim de Bicas": (-20.0540, -44.2730), "Confins": (-19.6320, -43.9660),
    "Pedro Leopoldo": (-19.6180, -44.0430), "Juatuba": (-19.9530, -44.3380),
    "Igarapé": (-20.0710, -44.3050), "Raposos": (-19.9670, -43.8030),
    "Rio Acima": (-20.0850, -43.7920), "Florestal": (-19.8840, -44.4310),
}

NEIGHBORHOODS = {
    "centro": ("Centro", -19.9191, -43.9386), "savassi": ("Savassi", -19.9360, -43.9340),
    "santa efigenia": ("Santa Efigênia", -19.9230, -43.9180),
    "cidade nova": ("Cidade Nova", -19.8860, -43.9270),
    "pampulha": ("Pampulha", -19.8510, -43.9670),
    "venda nova": ("Venda Nova", -19.8150, -43.9530),
    "buritis": ("Buritis", -19.9710, -43.9630),
    "barreiro": ("Barreiro", -19.9760, -44.0240),
    "eldorado": ("Eldorado", -19.9320, -44.0530),
}

def fold(text: object) -> str:
    value = unicodedata.normalize("NFKD", str(text or "").lower())
    return "".join(c for c in value if not unicodedata.combining(c)).strip()

def clean_text(text: object, limit: int = 2000) -> str:
    value = html.unescape(re.sub(r"<[^>]+>", " ", str(text or "")))
    return re.sub(r"\s+", " ", value).strip()[:limit]

def canonical_area(area: str) -> str | None:
    folded = fold(area)
    return next((a for a in AREAS if fold(a) == folded), None)

def classify_area(title: str, description: str, requested: list[str], category: str = "") -> str:
    category_folded = fold(category)
    category_map = {
        "it-jobs": "Tecnologia", "admin-jobs": "Administrativo", "sales-jobs": "Vendas",
        "customer-services-jobs": "Atendimento ao Cliente", "healthcare-nursing-jobs": "Saúde",
        "teaching-jobs": "Educação", "logistics-warehouse-jobs": "Logística",
        "accounting-finance-jobs": "Financeiro", "engineering-jobs": "Engenharia",
        "construction-property-jobs": "Construção Civil", "hospitality-catering-jobs": "Alimentação",
        "manufacturing-jobs": "Indústria", "retail-jobs": "Comércio Varejista",
        "pr-advertising-marketing-jobs": "Marketing", "hr-jobs": "Recursos Humanos",
        "legal-jobs": "Jurídico",
    }
    if category_folded in category_map:
        return category_map[category_folded]
    haystack = f" {fold(title)} {fold(description)} "
    best_area, best_score = None, 0
    for area, hints in AREA_HINTS.items():
        score = sum(3 if hint in fold(title) else 1 for hint in hints if hint in haystack)
        if area in requested: score += 2
        if score > best_score:
            best_area, best_score = area, score
    if best_area and best_score >= 2:
        return best_area
    return requested[0] if requested else "Administrativo"

def detect_city(location_text: str, area_parts: list[str] | None = None) -> str | None:
    candidates = [fold(p) for p in (area_parts or [])] + [fold(location_text)]
    # Correspondência exata em partes estruturadas primeiro.
    for city in METRO_CITIES:
        if fold(city) in candidates:
            return city
    joined = " | ".join(candidates)
    # Cidades mais longas primeiro evita, por exemplo, confundir nomes contidos.
    for city in sorted(METRO_CITIES, key=len, reverse=True):
        if re.search(rf"(?<![a-z]){re.escape(fold(city))}(?![a-z])", joined):
            return city
    return None

def detect_neighborhood(location_text: str, city: str) -> tuple[str, float | None, float | None]:
    folded = fold(location_text)
    for key, (label, lat, lng) in NEIGHBORHOODS.items():
        if re.search(rf"(?<![a-z]){re.escape(key)}(?![a-z])", folded):
            return label, lat, lng
    lat, lng = METRO_CITIES.get(city, (None, None))
    return "", lat, lng

def detect_mode(title: str, description: str, type_text: str = "") -> str:
    text = fold(f"{title} {description} {type_text}")
    if any(term in text for term in ("hibrido", "hybrid")):
        return "HIBRIDO"
    if any(term in text for term in ("remoto", "home office", "remote", "trabalho a distancia")):
        return "REMOTO"
    return "PRESENCIAL"

def parse_date_millis(value: object) -> int:
    if isinstance(value, (int, float)) and value > 0:
        return int(value if value > 10_000_000_000 else value * 1000)
    text = str(value or "").strip()
    if text:
        try:
            parsed = datetime.fromisoformat(text.replace("Z", "+00:00"))
            if parsed.tzinfo is None: parsed = parsed.replace(tzinfo=timezone.utc)
            return int(parsed.timestamp() * 1000)
        except ValueError:
            pass
        for fmt in ("%Y-%m-%d %H:%M:%S", "%d/%m/%Y", "%Y-%m-%d"):
            try:
                return int(datetime.strptime(text, fmt).replace(tzinfo=timezone.utc).timestamp() * 1000)
            except ValueError:
                continue
    return int(datetime.now(timezone.utc).timestamp() * 1000)

def monthly_salary(value: object) -> int | None:
    try:
        number = float(str(value).replace(".", "").replace(",", ".")) if isinstance(value, str) else float(value)
    except (TypeError, ValueError):
        return None
    if number <= 0: return None
    # Adzuna documenta salários anuais; valores brasileiros mensais típicos
    # ficam abaixo deste limiar. A heurística evita exibir R$ 36.000/mês
    # quando a fonte quis dizer R$ 36.000/ano.
    if number >= 12000:
        number /= 12
    return int(round(number))

def parse_salary_text(text: object) -> tuple[int | None, int | None]:
    raw = str(text or "")
    numbers = []
    for match in re.findall(r"\d{1,3}(?:[.\s]\d{3})*(?:,\d{1,2})?|\d+(?:[.,]\d+)?", raw):
        value = monthly_salary(match)
        if value and 300 <= value <= 100000:
            numbers.append(value)
    if not numbers: return None, None
    return min(numbers), max(numbers)

def stable_id(source: str, raw_id: object, title: str, company: str, url: str) -> str:
    if str(raw_id or "").strip():
        return str(raw_id).strip()
    digest = hashlib.sha256(f"{source}|{title}|{company}|{url}".encode()).hexdigest()[:20]
    return f"{fold(source).replace(' ', '-')}-{digest}"

def dedupe_jobs(jobs: list[dict]) -> list[dict]:
    seen: set[tuple[str, str]] = set()
    seen_fuzzy: set[tuple[str, str, str]] = set()
    result = []
    for job in jobs:
        exact = (fold(job.get("source")), str(job.get("id")))
        fuzzy = (fold(job.get("title")), fold(job.get("company")), fold(job.get("city")))
        if exact in seen or (fuzzy[0] and fuzzy[1] and fuzzy in seen_fuzzy):
            continue
        seen.add(exact); seen_fuzzy.add(fuzzy); result.append(job)
    return result
