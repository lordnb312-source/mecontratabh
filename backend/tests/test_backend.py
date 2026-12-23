import json, pathlib, sys, unittest
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
from app.config import Settings
from app.http_client import SourceError
from app.normalize import dedupe_jobs, parse_salary_text
from app.service import JobsService
from app.sources.adzuna import AdzunaAdapter
from app.sources.jooble import JoobleAdapter, nearest_radius

FIXTURES = pathlib.Path(__file__).parent / "fixtures"
def fixture(name): return json.loads((FIXTURES / name).read_text())

class FakeHttp:
    def __init__(self, response): self.response, self.calls = response, []
    def __call__(self, url, **kwargs):
        self.calls.append((url, kwargs)); return self.response

class BackendTests(unittest.TestCase):
    def test_jooble_normalizes_filters_region_and_uses_brazil_domain(self):
        http = FakeHttp(fixture("jooble.json"))
        settings = Settings(jooble_api_key="test-only", max_pages_per_area=1)
        jobs = JoobleAdapter(settings, http=http).fetch(["Tecnologia"], "Belo Horizonte", 20)
        self.assertEqual(2, len(jobs))  # São Paulo fora; duplicata removida no serviço
        self.assertTrue(http.calls[0][0].startswith("https://br.jooble.org/api/"))
        self.assertEqual("16", http.calls[0][1]["payload"]["radius"])
        self.assertEqual("Savassi", jobs[0]["neighborhood"])
        self.assertEqual((3200, 4200), (jobs[0]["salaryMin"], jobs[0]["salaryMax"]))
        self.assertEqual("HIBRIDO", jobs[0]["mode"])

    def test_adzuna_normalizes_monthly_salary_and_hides_predicted(self):
        http = FakeHttp(fixture("adzuna.json"))
        settings = Settings(adzuna_app_id="id", adzuna_app_key="key", max_pages_per_area=1)
        jobs = AdzunaAdapter(settings, http=http).fetch(["Administrativo", "Logística"], "Belo Horizonte", 20)
        admin = next(j for j in jobs if j["id"] == "adzuna-1")
        logistics = next(j for j in jobs if j["id"] == "adzuna-2")
        self.assertEqual((2100, 2600), (admin["salaryMin"], admin["salaryMax"]))
        self.assertIsNone(logistics["salaryMin"])
        self.assertEqual("Contagem", logistics["city"])
        self.assertIn("/jobs/br/search/1", http.calls[0][0])

    def test_dedupe_and_salary_parser(self):
        jobs = [
            {"id": "1", "source": "Jooble", "title": "Vendedor", "company": "Loja", "city": "Belo Horizonte"},
            {"id": "2", "source": "Adzuna", "title": "Vendedor", "company": "Loja", "city": "Belo Horizonte"},
        ]
        self.assertEqual(1, len(dedupe_jobs(jobs)))
        self.assertEqual((2000, 2500), parse_salary_text("R$ 2.000 - R$ 2.500"))
        self.assertEqual(26, nearest_radius(30))

    def test_no_sources_configured_returns_structured_error(self):
        service = JobsService(Settings(), adapters=[JoobleAdapter(Settings()), AdzunaAdapter(Settings())])
        status, payload = service.fetch_jobs("Tecnologia", "Belo Horizonte", 20)
        self.assertEqual(503, status)
        self.assertEqual([], payload["jobs"])
        self.assertEqual("NO_SOURCES_CONFIGURED", payload["error"]["code"])

    def test_source_error_is_reported_without_fake_jobs(self):
        class Broken:
            name, configured = "Jooble", True
            def fetch(self, areas, city, radius): raise SourceError("Fonte respondeu HTTP 429")
        service = JobsService(Settings(), adapters=[Broken()])
        status, payload = service.fetch_jobs("Tecnologia", "Belo Horizonte", 20)
        self.assertEqual(502, status)
        self.assertEqual([], payload["jobs"])
        self.assertEqual("SOURCES_UNAVAILABLE", payload["error"]["code"])

    def test_jobs_contract_shape(self):
        http = FakeHttp(fixture("adzuna.json"))
        settings = Settings(adzuna_app_id="id", adzuna_app_key="key", max_pages_per_area=1)
        service = JobsService(settings, adapters=[AdzunaAdapter(settings, http=http)])
        status, payload = service.fetch_jobs("Administrativo", "Belo Horizonte", 20)
        self.assertEqual(200, status)
        job = payload["jobs"][0]
        self.assertEqual({"id","title","company","area","description","neighborhood","city","lat","lng","mode","salaryMin","salaryMax","publishedAtMillis","source","sourceUrl"}, set(job))

if __name__ == "__main__":
    unittest.main()
