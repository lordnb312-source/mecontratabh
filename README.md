# MeContrata BH

Aplicativo Android de vagas para Belo Horizonte e região metropolitana, com ranking de compatibilidade, distâncias estimadas, alertas e ajuda com currículo.

## Estrutura

- `android/` — aplicativo Android (Kotlin e Jetpack Compose).
- `backend/` — serviço Python que consulta fontes permitidas de vagas e entrega os resultados normalizados ao aplicativo.
- `cloudflare/` — versão gratuita do backend para Cloudflare Workers.

## Fontes de vagas

O backend foi preparado para Jooble Brasil e Adzuna Brasil. As credenciais devem ficar somente nas variáveis secretas do servidor (`JOOBLE_API_KEY`, `ADZUNA_APP_ID` e `ADZUNA_APP_KEY`), nunca no aplicativo nem neste repositório.

LinkedIn, Indeed, GO BH e SINE são acessados por links externos, sem coleta automatizada indevida.

## Estado atual

MVP em desenvolvimento. O aplicativo ainda usa vagas de demonstração até o backend ser hospedado com HTTPS, configurado com uma fonte real e conectado ao app.
