# MeContrata BH — backend de fontes reais

Backend pequeno, modular e sem dependências externas (Python 3.12 padrão)
para entregar ao app Android vagas reais de **Belo Horizonte e região
metropolitana** no contrato já usado pelo `BackendJobSource`.

As chaves ficam **somente no servidor**. Nenhuma chave vai para o APK,
para o Git ou para logs. Sem fonte configurada, o backend responde erro
estruturado e **não inventa vagas**.

## Arquitetura

```text
app/
  config.py          variáveis de ambiente
  cache.py           cache em memória com TTL
  http_client.py     HTTP com timeout/retry curto, sem logar URLs com chave
  normalize.py       áreas, cidades RMBH, salário, modalidade, deduplicação
  service.py         orquestra fontes, cache, erros e contrato /jobs
  server.py          rotas HTTP e rate limit básico
  sources/
    jooble.py        adapter Jooble Brasil
    adzuna.py        adapter Adzuna Brasil
tests/               fixtures e testes automatizados
```

Adicionar uma fonte futura (por exemplo, um feed atual e licenciado de
dados abertos PBH/SINE) significa criar outro adapter em `app/sources/`
e registrá-lo no serviço, sem reescrever o app.

## Endpoints

```http
GET /health
GET /sources/status
GET /jobs?areas=Tecnologia,Vendas&city=Belo%20Horizonte&radiusKm=20
```

`/jobs` responde exatamente o contrato do Android:

```json
{
  "jobs": [
    {
      "id": "id-estavel-na-fonte",
      "title": "Analista de Suporte",
      "company": "Empresa",
      "area": "Tecnologia",
      "description": "Resumo da vaga",
      "neighborhood": "Savassi",
      "city": "Belo Horizonte",
      "lat": -19.936,
      "lng": -43.934,
      "mode": "HIBRIDO",
      "salaryMin": 3200,
      "salaryMax": 4200,
      "publishedAtMillis": 1766500000000,
      "source": "Jooble",
      "sourceUrl": "https://..."
    }
  ]
}
```

Se nenhuma fonte estiver configurada: HTTP `503`, `jobs: []` e
`error.code = NO_SOURCES_CONFIGURED`. Se todas as fontes configuradas
falharem: HTTP `502`, também sem vagas fictícias. Se uma fonte falhar e
outra responder, o backend entrega as vagas disponíveis e inclui
`warnings` (o app atual ignora campos extras).

## Fontes, limites e licenças

### Jooble Brasil

- Adapter usa `POST https://br.jooble.org/api/{JOOBLE_API_KEY}` com
  `keywords`, `location`, `radius` (valores permitidos: 0, 4, 8, 16, 26,
  40 ou 80 km; o backend escolhe o mais próximo), `page` e
  `companysearch=false`.
- Cada país/domínio exige chave própria: a chave precisa ser do
  **Brasil** (`br.jooble.org`), não de outro domínio.
- O plano gratuito documentado é de **100 pedidos/dia por chave**.
  Por isso o padrão é cache de 6 horas, no máximo 2 páginas por área e
  no máximo 5 áreas por consulta. Não reduza o cache sem recalcular:
  5 áreas × 2 páginas = 10 pedidos por combinação nova.
- Para obter a chave, Brener deve solicitar acesso à API no site
  brasileiro da Jooble e aceitar os termos em seu próprio nome. Este
  projeto não registra contas nem aceita termos por ele.

### Adzuna Brasil

- Adapter usa `GET /jobs/br/search/{page}` com `app_id`, `app_key`,
  `what`, `where=Belo Horizonte`, `distance`, `results_per_page` e
  ordenação por data.
- Salários anuais da Adzuna são convertidos para mensal. Salário apenas
  **previsto** (`salary_is_predicted`) não é exibido como salário real.
- A atribuição aparece em `source: "Adzuna"` e o link aponta para a
  Adzuna. Mantenha a atribuição visível no app conforme os termos.
- **Uso comercial/receita:** os termos da Adzuna tratam o acesso como
  trial de 14 dias para validação; depois pode ser exigida licença.
  Não lance Premium/receita usando dados Adzuna sem confirmar a licença
  diretamente com a Adzuna.
- Para obter credenciais, Brener deve criar a conta de desenvolvedor da
  Adzuna e gerar `app_id`/`app_key` em seu próprio nome.

### PBH/SINE, GO BH, LinkedIn e Indeed

- GO BH/SINE/LinkedIn/Indeed continuam como links externos no app.
- Não há scraping, bot com login, contorno de bloqueio ou candidatura
  automática.
- Dados abertos PBH/SINE podem virar adapter futuro se houver feed atual,
  licença e atribuição adequados; a publicação trimestral conhecida não
  serve como fonte principal de alertas.

## Configuração

Veja `.env.example`. Variáveis principais:

| Variável | Uso |
|---|---|
| `JOOBLE_API_KEY` | chave Jooble Brasil |
| `ADZUNA_APP_ID` / `ADZUNA_APP_KEY` | credenciais Adzuna |
| `PORT` | porta HTTP (padrão 8080) |
| `CACHE_TTL_SECONDS` | cache das consultas (padrão 21600 = 6h) |
| `MAX_PAGES_PER_AREA` | páginas por área/fonte (padrão 2, máximo 3) |
| `RATE_LIMIT_PER_MINUTE` | limite por IP no backend (padrão 60) |

Guarde segredos no gerenciador de segredos da hospedagem. Não crie um
`.env` com chaves dentro do ZIP nem faça commit dele.

## Rodar localmente

Requer apenas Python 3.11+.

```bash
cd mecontrata-bh-backend
JOOBLE_API_KEY="sua-chave" python3 run.py
# ou
ADZUNA_APP_ID="seu-id" ADZUNA_APP_KEY="sua-chave" python3 run.py
```

Em outro terminal:

```bash
curl http://127.0.0.1:8080/health
curl http://127.0.0.1:8080/sources/status
curl "http://127.0.0.1:8080/jobs?areas=Tecnologia,Vendas&city=Belo%20Horizonte&radiusKm=20"
```

Sem chaves, `/health` responde normalmente e `/jobs` responde `503`
com `NO_SOURCES_CONFIGURED` — comportamento esperado.

## Testes

```bash
python3 -m unittest discover -s tests -v
```

Os testes usam fixtures simuladas de Jooble/Adzuna e cobrem
normalização, filtro BH/RMBH, salário, deduplicação, fonte não
configurada, erro de fonte e o formato exato do contrato `/jobs`.
Nenhum teste chama as APIs reais nem precisa de chave.

## Deploy sugerido

Opção simples: container em serviço gerenciado ou VM pequena.

```bash
docker build -t mecontrata-bh-backend .
docker run --rm -p 8080:8080 \
  -e JOOBLE_API_KEY="..." \
  -e ADZUNA_APP_ID="..." \
  -e ADZUNA_APP_KEY="..." \
  mecontrata-bh-backend
```

Requisitos de produção:

- URL pública **HTTPS** (o Android deve apontar para HTTPS, não HTTP).
- Segredos somente nas variáveis do provedor.
- Logs sem URLs completas das fontes, pois elas contêm credenciais.
- Monitorar `/health`, erros das fontes e consumo diário da Jooble.
- Considerar custo de hospedagem, domínio, certificado (muitos
  provedores incluem), licença Adzuna se houver receita e eventual
  plano pago de API se o volume passar dos limites gratuitos.
- Cache atual é em memória: reiniciar o serviço limpa o cache. Para
  várias instâncias, evoluir para Redis/banco e rate limit compartilhado.

## Ligar o Android aos dados reais

Depois que houver URL pública HTTPS e pelo menos uma fonte configurada:

1. No projeto Android, definir `BACKEND_URL` em `app/build.gradle.kts`
   sem barra final, por exemplo `https://api.seudominio.com.br`.
2. Recompilar o APK/AAB. O app passa a usar `BackendJobSource` e sai do
   modo demonstração.
3. Testar feed, mapa, alertas e links das fontes com dados reais.
4. Manter atribuição das fontes visível e revisar termos/licenças antes
   de publicar ou cobrar Premium.
