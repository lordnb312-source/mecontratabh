from __future__ import annotations
import json, time, urllib.error, urllib.request

class SourceError(Exception):
    pass

def request_json(url: str, *, method: str = "GET", payload: dict | None = None,
                 timeout: int = 12, retries: int = 1) -> dict:
    """HTTP JSON com retry curto apenas para falhas transitórias.
    Nunca registra URL completa, pois Jooble/Adzuna carregam credenciais nela."""
    data = json.dumps(payload).encode() if payload is not None else None
    headers = {"Accept": "application/json", "User-Agent": "MeContrataBH-Backend/0.1"}
    if data is not None: headers["Content-Type"] = "application/json"
    last_error: Exception | None = None
    for attempt in range(retries + 1):
        req = urllib.request.Request(url, data=data, headers=headers, method=method)
        try:
            with urllib.request.urlopen(req, timeout=timeout) as response:
                body = response.read().decode("utf-8", "replace")
                parsed = json.loads(body)
                if not isinstance(parsed, dict):
                    raise SourceError("Resposta da fonte não é um objeto JSON")
                return parsed
        except urllib.error.HTTPError as exc:
            last_error = exc
            if exc.code not in (429, 500, 502, 503, 504) or attempt >= retries:
                raise SourceError(f"Fonte respondeu HTTP {exc.code}") from None
        except (urllib.error.URLError, TimeoutError, json.JSONDecodeError) as exc:
            last_error = exc
            if attempt >= retries:
                raise SourceError("Falha de rede ou resposta inválida da fonte") from None
        time.sleep(0.6 * (attempt + 1))
    raise SourceError(str(last_error or "Falha desconhecida na fonte"))
