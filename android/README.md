# MeContrata BH: Vagas e Currículo — MVP publicável (Android)

**Vaga perto. Currículo pronto.**

Aplicativo Android independente para acompanhar vagas de emprego em
**Belo Horizonte e região metropolitana**, com:

- escolha de áreas de atuação (**até 3 no Gratuito, até 5 no Premium**);
- cargos/palavras-chave e habilidades;
- bairro/cidade de referência (sem endereço exato) e raio máximo;
- **ranking de compatibilidade explicável** (área, palavras-chave/
  habilidades, distância estimada, modalidade, salário e recência);
- **mapa esquemático offline** com pinos por bairro/cidade e botão para
  abrir a rota no aplicativo de mapas do aparelho;
- favoritar, marcar como vista/candidatada;
- **alertas** periódicos (WorkManager) de vagas novas acima de um limiar
  de compatibilidade, sem repetir vagas já notificadas;
- atalhos externos de busca (LinkedIn, Indeed) e canais oficiais locais
  (GO BH/PBH, SINE municipal, Emprega Brasil).

Versão: **0.1.0** (`versionCode 1`), pacote `com.brener.mecontratabh`,
`minSdk 26`, `targetSdk/compileSdk 34`, Kotlin + Jetpack Compose
(Material Design 3), MVVM com camadas enxutas (domain/data/presentation),
Room (estado das vagas) e DataStore (perfil).

## Modelo freemium (direção aprovada)

- **Gratuito:** até 3 áreas, filtros básicos, distância aproximada em
  km/mapa, compatibilidade básica, resumo diário de alertas e até 10
  vagas salvas.
- **Premium:** até 5 áreas, filtros avançados (ex.: salário mínimo),
  distância inteligente (tempo/custo/raio por tempo quando houver
  backend/dados), alertas quase imediatos, compatibilidade detalhada,
  salvas/acompanhamento sem limite e currículo com IA.

Neste MVP **não há cobrança real**: a arquitetura de entitlement
(`domain/Models.kt`, objeto `Entitlements`) e a tela Premium já
existem, com uma **alternância local de demonstração claramente
rotulada** para testar os limites — ela não é assinatura paga. A
cobrança futura deve usar Play Billing e validar o entitlement no
backend.

## Currículo

- Criação guiada **local** (nome, contato opcional, objetivo,
  experiências, formação, habilidades), edição e salvamento no aparelho.
- Compartilhamento/exportação do currículo local **em texto** já
  funciona.
- Melhoria com IA é Premium e depende de backend: consentimento
  explícito antes de qualquer processamento, sugestões em
  **antes × depois** para aceite individual e regra visível de que a
  IA **não inventa** emprego, curso, certificado ou habilidade.
- Adapter em `data/ResumeAi.kt`, sem chave no APK. Contrato previsto:
  `POST /resume/improve`, `/resume/create`, `/resume/import`
  (PDF/DOCX/texto), `/resume/adapt`, `/resume/cover-letter` e
  `/resume/export-pdf`, sempre com `consent: true` quando houver
  processamento. Sem backend configurado, o app informa que o serviço
  não está ativo — **não simula IA nem PDF**.

## Estado atual: demonstração

**Ainda não há backend nem chaves de fontes configuradas.** Por isso o
app abre em **modo demonstração**, com vagas **fictícias e claramente
identificadas** dentro do app (banner, selo "VAGA DE DEMONSTRAÇÃO" e
fonte "Demonstração"). Elas servem apenas para validar áreas, ranking,
mapa e alertas. **Não são vagas reais.**

Este é um **MVP/base publicável em build debug**, não uma publicação
pronta na Play Store. Veja "O que falta para publicar" abaixo.

## Fontes e conformidade

A versão publicável usa **somente fontes permitidas**:

- APIs oficiais/licenciadas de agregadores (ex.: Adzuna, Jooble)
  acessadas **pelo backend**, nunca direto do APK;
- dados públicos/abertos (ex.: PBH/SINE) respeitando licença e
  atribuição, também via backend;
- links externos para a candidatura sempre na fonte original.

**Não** há scraping, bots com login, contorno de CAPTCHA/bloqueios,
proxies de evasão nem candidatura automática. LinkedIn e Indeed não
oferecem API pública de busca de vagas para este uso; por isso o app
**não coleta dados deles** — apenas abre buscas externas já filtradas
pelas áreas do usuário em Belo Horizonte, para uso dos alertas nativos
dessas plataformas. O app não afirma integração direta com LinkedIn,
Indeed, PBH ou SINE e não tem vínculo oficial com essas instituições.

Nenhuma chave de API fica no APK. `BuildConfig.BACKEND_URL` guarda
apenas a URL pública do backend (vazia = demonstração).

## Arquitetura de fontes

A UI e o ranking dependem só da interface `JobSource`
(`data/JobSources.kt`):

- `DemoJobSource` — vagas fictícias identificadas (padrão sem backend);
- `BackendJobSource` — consome o backend normalizado configurado em
  `BuildConfig.BACKEND_URL` (em `app/build.gradle.kts`).

Trocar demonstração por dados reais não exige reescrever telas: basta
apontar `BACKEND_URL` para o servidor. Uma futura edição pessoal deve
ser um flavor/build separado (`BuildConfig.EDITION = "public"` nesta
versão), sem misturar conectores pessoais na versão publicável.

### Contrato do backend normalizado

```
GET {BACKEND_URL}/jobs?areas=Tecnologia,Vendas&city=Belo%20Horizonte&radiusKm=20
Accept: application/json
```

Resposta `200`:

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
      "lat": -19.9360,
      "lng": -43.9340,
      "mode": "PRESENCIAL",
      "salaryMin": 3200,
      "salaryMax": 4200,
      "publishedAtMillis": 1766500000000,
      "source": "Nome da fonte licenciada",
      "sourceUrl": "https://fonte.example/vaga/123"
    }
  ]
}
```

Regras do contrato:

- `id` + `source` formam a chave de deduplicação no app;
- `mode` ∈ `PRESENCIAL` | `HIBRIDO` | `REMOTO`;
- `lat`/`lng` são do bairro/cidade da vaga (aproximados), podem ser
  `null` quando a fonte não informa localização;
- `salaryMin`/`salaryMax` em R$/mês, podem ser `null`;
- `area` deve usar o catálogo de áreas do app (`domain/Models.kt`);
- o backend é responsável por licenças, atribuição, cache, limites de
  requisição das fontes e por guardar as chaves (Adzuna/Jooble/etc.).

## Como abrir e compilar

Requisitos: Android Studio recente ou JDK 17 + Android SDK 34.

```bash
# na raiz do projeto, com local.properties apontando para o SDK
./gradlew testDebugUnitTest   # testes unitários
./gradlew assembleDebug       # APK debug em app/build/outputs/apk/debug/
```

Para apontar para um backend real, edite `BACKEND_URL` em
`app/build.gradle.kts` (sem barra final) e recompile. Vazio mantém a
demonstração.

## Privacidade (resumo)

- Sem conta obrigatória, sem senha de terceiros.
- Perfil, favoritas e marcações ficam **somente no aparelho** nesta
  versão (DataStore + Room).
- Sem endereço exato e sem localização precisa obrigatória: a distância
  é estimada a partir do bairro/cidade de referência escolhido e da
  localização informada na vaga — **não é rota exata**.
- Permissão de notificação (Android 13+) é pedida na tela de Alertas.

## Testes

`app/src/test/java/com/brener/mecontratabh/MatchEngineTest.kt` cobre:
limite de 5 áreas, distância (haversine), filtro de raio/região/área,
score explicável, ordenação do ranking e deduplicação por fonte+id.

## O que falta para dados reais e publicação

1. **Backend** com fontes licenciadas (Adzuna/Jooble e/ou dados
   abertos PBH/SINE), chaves no servidor, cache e atribuição; serviço
   de IA de currículo e validação de entitlement Premium.
2. Revisão dos **termos de cada fonte** e da forma de exibição exigida.
3. **Política de privacidade hospedada** (URL pública) e formulário de
   segurança de dados da Play Store coerente com ela (LGPD).
4. **Play Billing** para o Premium (produtos, compra, restauração e
   validação no backend) e **assinatura release** própria com Android
   App Bundle
   (`./gradlew bundleRelease`), ficha da loja, ícones/capturas finais.
5. Revisão da Play Store; considerar conta de desenvolvedor e testes
   fechados exigidos para contas novas.
6. Opcional: mapa real (SDK de mapas) no lugar do esquemático, push
   via servidor (FCM) além da verificação periódica local, e login/
   sincronização entre aparelhos — cada um com sua revisão de
   privacidade e termos.
