from __future__ import annotations
from ..config import Settings
from ..http_client import request_json
from ..normalize import (AREA_KEYWORDS, classify_area, clean_text, detect_city,
                         detect_mode, detect_neighborhood, parse_date_millis,
                         parse_salary_text, stable_id)

ALLOWED_RADIUS = [0, 4, 8, 16, 26, 40, 80]

def nearest_radius(radius_km: int) -> int:
    return min(ALLOWED_RADIUS, key=lambda value: abs(value - radius_km))

class JoobleAdapter:
    name = "Jooble"
    def __init__(self, settings: Settings, http=request_json):
        self.settings = settings
        self.http = http
    @property
    def configured(self) -> bool: return self.settings.jooble_configured

    def fetch(self, areas: list[str], city: str, radius_km: int) -> list[dict]:
        if not self.configured: return []
        jobs: list[dict] = []
        search_areas = areas or ["Administrativo"]
        # Uma busca por área e poucas páginas: o plano gratuito documentado
        # é de 100 pedidos/dia por chave de país. O cache do serviço evita
        # repetir a mesma combinação a cada usuário/alerta.
        for area in search_areas[:5]:
            for page in range(1, self.settings.max_pages_per_area + 1):
                payload = {
                    "keywords": AREA_KEYWORDS.get(area, area),
                    "location": "Belo Horizonte, Minas Gerais",
                    "radius": str(nearest_radius(radius_km)),
                    "page": page,
                    "companysearch": False,
                }
                url = f"{self.settings.jooble_base_url}/api/{self.settings.jooble_api_key}"
                response = self.http(url, method="POST", payload=payload,
                                     timeout=self.settings.http_timeout_seconds)
                raw_jobs = response.get("jobs") or []
                jobs.extend(self._normalize(item, [area]) for item in raw_jobs if isinstance(item, dict))
                if not raw_jobs:
                    break
        return [job for job in jobs if job is not None]

    def _normalize(self, item: dict, requested: list[str]) -> dict | None:
        title = clean_text(item.get("title"), 300)
        if not title: return None
        location = clean_text(item.get("location"), 300)
        city = detect_city(location)
        if not city: return None
        description = clean_text(item.get("snippet") or item.get("description"), 2000)
        neighborhood, lat, lng = detect_neighborhood(location, city)
        salary_min, salary_max = parse_salary_text(item.get("salary"))
        company = clean_text(item.get("company"), 200) or "Empresa não informada"
        url = clean_text(item.get("link"), 1000)
        return {
            "id": stable_id(self.name, item.get("id"), title, company, url),
            "title": title, "company": company,
            "area": classify_area(title, description, requested),
            "description": description, "neighborhood": neighborhood, "city": city,
            "lat": lat, "lng": lng,
            "mode": detect_mode(title, description, str(item.get("type") or "")),
            "salaryMin": salary_min, "salaryMax": salary_max,
            "publishedAtMillis": parse_date_millis(item.get("updated")),
            "source": self.name, "sourceUrl": url,
        }
