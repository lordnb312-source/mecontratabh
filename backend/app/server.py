from __future__ import annotations
import json, logging, threading, time
from collections import defaultdict, deque
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, urlparse
from .config import Settings
from .service import JobsService

logger = logging.getLogger("mecontrata.server")

class RateLimiter:
    def __init__(self, per_minute: int):
        self.per_minute = per_minute
        self.hits: dict[str, deque[float]] = defaultdict(deque)
        self.lock = threading.Lock()
    def allow(self, key: str) -> bool:
        now = time.time()
        with self.lock:
            queue = self.hits[key]
            while queue and queue[0] <= now - 60:
                queue.popleft()
            if len(queue) >= self.per_minute:
                return False
            queue.append(now)
            return True

def make_handler(service: JobsService, limiter: RateLimiter):
    class Handler(BaseHTTPRequestHandler):
        server_version = "MeContrataBH/0.1"
        def log_message(self, fmt, *args):
            logger.info("%s %s", self.command, urlparse(self.path).path)
        def _send(self, status: int, payload: dict):
            body = json.dumps(payload, ensure_ascii=False).encode()
            self.send_response(status)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Content-Length", str(len(body)))
            self.send_header("Cache-Control", "public, max-age=300")
            self.end_headers()
            self.wfile.write(body)
        def do_GET(self):
            parsed = urlparse(self.path)
            if parsed.path == "/health":
                return self._send(200, {"status": "ok", "service": "mecontrata-bh-backend"})
            if parsed.path == "/sources/status":
                return self._send(200, service.status())
            if parsed.path != "/jobs":
                return self._send(404, {"error": {"code": "NOT_FOUND", "message": "Rota não encontrada"}})
            client = self.headers.get("X-Forwarded-For", self.client_address[0]).split(",")[0].strip()
            if not limiter.allow(client):
                return self._send(429, {"jobs": [], "error": {"code": "RATE_LIMITED",
                                        "message": "Muitas requisições. Tente novamente em instantes."}})
            params = parse_qs(parsed.query)
            areas = params.get("areas", [""])[0]
            city = params.get("city", ["Belo Horizonte"])[0]
            try: radius = int(params.get("radiusKm", ["20"])[0])
            except ValueError: radius = 20
            status, payload = service.fetch_jobs(areas, city, radius)
            return self._send(status, payload)
    return Handler

def run(settings: Settings | None = None) -> None:
    settings = settings or Settings.from_env()
    logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s %(message)s")
    service = JobsService(settings)
    server = ThreadingHTTPServer((settings.host, settings.port),
                                 make_handler(service, RateLimiter(settings.rate_limit_per_minute)))
    logger.info("MeContrata BH backend em %s:%s", settings.host, settings.port)
    server.serve_forever()
