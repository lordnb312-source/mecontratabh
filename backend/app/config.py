from __future__ import annotations
import os
from dataclasses import dataclass

def _int(name: str, default: int) -> int:
    try: return int(os.getenv(name, str(default)))
    except ValueError: return default

@dataclass(frozen=True)
class Settings:
    host: str = "0.0.0.0"
    port: int = 8080
    jooble_api_key: str = ""
    jooble_base_url: str = "https://br.jooble.org"
    adzuna_app_id: str = ""
    adzuna_app_key: str = ""
    adzuna_base_url: str = "https://api.adzuna.com/v1/api"
    cache_ttl_seconds: int = 21600
    http_timeout_seconds: int = 12
    max_pages_per_area: int = 2
    results_per_page: int = 50
    rate_limit_per_minute: int = 60

    @classmethod
    def from_env(cls) -> "Settings":
        return cls(
            host=os.getenv("HOST", "0.0.0.0"),
            port=_int("PORT", 8080),
            jooble_api_key=os.getenv("JOOBLE_API_KEY", "").strip(),
            jooble_base_url=os.getenv("JOOBLE_BASE_URL", "https://br.jooble.org").rstrip("/"),
            adzuna_app_id=os.getenv("ADZUNA_APP_ID", "").strip(),
            adzuna_app_key=os.getenv("ADZUNA_APP_KEY", "").strip(),
            adzuna_base_url=os.getenv("ADZUNA_BASE_URL", "https://api.adzuna.com/v1/api").rstrip("/"),
            cache_ttl_seconds=max(60, _int("CACHE_TTL_SECONDS", 21600)),
            http_timeout_seconds=max(2, _int("HTTP_TIMEOUT_SECONDS", 12)),
            max_pages_per_area=min(3, max(1, _int("MAX_PAGES_PER_AREA", 2))),
            results_per_page=min(50, max(10, _int("RESULTS_PER_PAGE", 50))),
            rate_limit_per_minute=max(1, _int("RATE_LIMIT_PER_MINUTE", 60)),
        )

    @property
    def jooble_configured(self) -> bool: return bool(self.jooble_api_key)
    @property
    def adzuna_configured(self) -> bool: return bool(self.adzuna_app_id and self.adzuna_app_key)
