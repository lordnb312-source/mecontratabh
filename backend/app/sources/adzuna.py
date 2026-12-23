from __future__ import annotations
from urllib.parse import urlencode
from ..config import Settings
from ..http_client import request_json
from ..normalize import (AREA_KEYWORDS, classify_area, clean_text, detect_city,
                         detect_mode, detect_neighborhood, monthly_salary,
                         parse_date_millis, stable_id)

class AdzunaAdapter:
    name = "Adzuna"
    def __init__(self, settings: Settings, http=request_json):
        self.settings = settings
        self.http = http
    @property
    def configured(self) -> bool: return self.settings.adzuna_configured

    def fetch(self, areas: list[str], city: str, radius_km: int) -> list[dict]:
        if not self.configured: return []
        jobs: list[dict] = []
        for area in (areas or ["Administrativo"])[:5]:
            for page in range(1, self.settings.max_pages_per_area + 1):
                params = {
                    "app_id": self.settings.adzuna_app_id,
                    "app_key": self.settings.adzuna_app_key,
                    "results_per_page": self.settings.results_per_page,
                    "what": AREA_KEYWORDS.get(area, area),
                    "where": "Belo Horizonte",
                    "distance": max(1, min(100, radius_km)),
                    "sort_by": "date",
                    "content-type": "application/json",
                }
                url = f"{self.settings.adzuna_base_url}/jobs/br/search/{page}?{urlencode(params)}"
                response = self.http(url, timeout=self.settings.http_timeout_seconds)
                raw_jobs = response.get("results") or []
                jobs.extend(self._normalize(item, [area]) for item in raw_jobs if isinstance(item, dict))
                if not raw_jobs:
                    break
        return [job for job in jobs if job is not None]

    def _normalize(self, item: dict, requested: list[str]) -> dict | None:
        title = clean_text(item.get("title"), 300)
        if not title: return None
        location = item.get("location") or {}
        display = clean_text(location.get("display_name"), 300) if isinstance(location, dict) else ""
        area_parts = [str(p) for p in location.get("area", [])] if isinstance(location, dict) else []
        city = detect_city(display, area_parts)
        if not city: return None
        description = clean_text(item.get("description"), 2000)
        neighborhood, city_lat, city_lng = detect_neighborhood(display, city)
        lat = item.get("latitude") if isinstance(item.get("latitude"), (int, float)) else city_lat
        lng = item.get("longitude") if isinstance(item.get("longitude"), (int, float)) else city_lng
        company_obj = item.get("company") or {}
        company = clean_text(company_obj.get("display_name") if isinstance(company_obj, dict) else company_obj, 200) or "Empresa não informada"
        category_obj = item.get("category") or {}
        category = str(category_obj.get("tag") or "") if isinstance(category_obj, dict) else ""
        # Salário previsto pela Adzuna não é apresentado como salário da vaga.
        predicted = str(item.get("salary_is_predicted") or "0") in ("1", "true", "True")
        salary_min = None if predicted else monthly_salary(item.get("salary_min"))
        salary_max = None if predicted else monthly_salary(item.get("salary_max"))
        url = clean_text(item.get("redirect_url"), 1000)
        return {
            "id": stable_id(self.name, item.get("id"), title, company, url),
            "title": title, "company": company,
            "area": classify_area(title, description, requested, category),
            "description": description, "neighborhood": neighborhood, "city": city,
            "lat": lat, "lng": lng,
            "mode": detect_mode(title, description, f"{item.get('contract_type','')} {item.get('contract_time','')}"),
            "salaryMin": salary_min, "salaryMax": salary_max,
            "publishedAtMillis": parse_date_millis(item.get("created")),
            "source": self.name, "sourceUrl": url,
        }
