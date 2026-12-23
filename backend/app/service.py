from __future__ import annotations
import logging
from .cache import TTLCache
from .config import Settings
from .http_client import SourceError
from .normalize import canonical_area, dedupe_jobs
from .sources.adzuna import AdzunaAdapter
from .sources.jooble import JoobleAdapter

logger = logging.getLogger("mecontrata.jobs")

class JobsService:
    def __init__(self, settings: Settings, adapters=None, cache: TTLCache | None = None):
        self.settings = settings
        self.adapters = adapters if adapters is not None else [JoobleAdapter(settings), AdzunaAdapter(settings)]
        self.cache = cache or TTLCache(settings.cache_ttl_seconds)
        self.last_errors: dict[str, str] = {}

    def status(self) -> dict:
        return {
            "sources": [
                {"name": a.name, "configured": bool(a.configured),
                 "lastError": self.last_errors.get(a.name)}
                for a in self.adapters
            ],
            "cacheTtlSeconds": self.settings.cache_ttl_seconds,
        }

    def fetch_jobs(self, areas_raw: str, city: str, radius_km: int) -> tuple[int, dict]:
        areas = []
        for raw in (areas_raw or "").split(","):
            area = canonical_area(raw.strip())
            if area and area not in areas:
                areas.append(area)
        areas = areas[:5]
        radius_km = max(1, min(100, radius_km or 20))
        configured = [a for a in self.adapters if a.configured]
        if not configured:
            return 503, {
                "jobs": [],
                "error": {
                    "code": "NO_SOURCES_CONFIGURED",
                    "message": "Nenhuma fonte real está configurada no servidor. Configure JOOBLE_API_KEY ou ADZUNA_APP_ID/ADZUNA_APP_KEY.",
                },
                "sources": self.status()["sources"],
            }
        cache_key = f"{','.join(sorted(areas))}|{city}|{radius_km}"
        cached = self.cache.get(cache_key)
        if cached is not None:
            return 200, cached
        jobs: list[dict] = []
        errors: dict[str, str] = {}
        for adapter in configured:
            try:
                jobs.extend(adapter.fetch(areas, city, radius_km))
                self.last_errors.pop(adapter.name, None)
            except SourceError as exc:
                errors[adapter.name] = str(exc)
                self.last_errors[adapter.name] = str(exc)
                logger.warning("Fonte %s indisponível: %s", adapter.name, exc)
            except Exception:  # não vaza detalhes/credenciais
                errors[adapter.name] = "Erro inesperado ao consultar a fonte"
                self.last_errors[adapter.name] = errors[adapter.name]
                logger.exception("Erro inesperado na fonte %s", adapter.name)
        jobs = dedupe_jobs(jobs)
        # Se o usuário pediu áreas, o feed do app também filtra; aqui já
        # devolvemos somente áreas classificadas compatíveis quando há pedido.
        if areas:
            jobs = [job for job in jobs if job.get("area") in areas]
        jobs.sort(key=lambda j: j.get("publishedAtMillis", 0), reverse=True)
        payload = {"jobs": jobs[:300]}
        if errors:
            payload["warnings"] = [
                {"source": name, "message": message} for name, message in errors.items()
            ]
        if jobs or not errors:
            self.cache.set(cache_key, payload)
        if not jobs and errors and len(errors) == len(configured):
            return 502, {"jobs": [], "error": {"code": "SOURCES_UNAVAILABLE",
                        "message": "As fontes configuradas não responderam agora."},
                        "warnings": payload["warnings"]}
        return 200, payload
