# MeContrata BH API no Cloudflare Workers

Versão gratuita do backend para Cloudflare Workers. Ela mantém os endpoints
esperados pelo Android: `/health`, `/sources/status` e `/jobs`.

## Publicação pelo painel

1. Na Cloudflare, abra **Workers & Pages** e crie uma aplicação a partir do
   repositório GitHub `lordnb312-source/mecontratabh`.
2. Use `cloudflare` como diretório raiz do projeto.
3. Comando de deploy: `npx wrangler deploy`.
4. Em **Settings > Variables and Secrets**, crie o segredo
   `JOOBLE_API_KEY` com a chave brasileira da Jooble.
5. Publique e envie a URL `workers.dev` gerada para teste.

Nunca coloque a chave neste repositório, no APK ou em mensagens.

## Limites e cache

O plano Workers Free tem limite diário de pedidos e pouco tempo de CPU por
invocação. Por isso esta versão busca uma página por área e guarda a resposta
no cache da Cloudflare por seis horas, protegendo o limite diário da Jooble.
