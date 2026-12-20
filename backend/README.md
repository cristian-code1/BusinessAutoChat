# BusinessAutoChat Backend — base recuperada / etapa inicial

Backend Node.js 22+, TypeScript, Express 5, Prisma e PostgreSQL para uso interno da Soberano Capital. Esta é uma base inicial, ainda não pronta para produção.

## Requisitos
- Node.js 22 ou superior
- Docker com Docker Compose
- Conta Meta Developers com WhatsApp Cloud API configurada
- Chave OpenAI somente se as respostas automáticas com IA forem habilitadas

## 1. Preparar ambiente

```bash
cd backend
cp .env.example .env
```

Edite `.env` e substitua `POSTGRES_PASSWORD` por uma senha forte. Atualize a senha correspondente dentro de `DATABASE_URL`. Preencha as credenciais Meta/OpenAI apenas quando for configurar essas integrações.

```bash
npm install
docker compose up -d
```

O PostgreSQL é publicado somente em `127.0.0.1:5432` no host local. Não exponha a porta do banco à internet.

## 2. Criar banco e gerar Prisma Client

```bash
npm run db:generate
npm run db:migrate -- --name init
```

## 3. Iniciar servidor

```bash
npm run dev
```

Verificação local: `http://localhost:3333/health`.

## 4. Configurar Webhook na Meta

- Callback URL: `https://SEU-DOMINIO/webhooks/whatsapp`
- Verify Token: mesmo valor de `META_VERIFY_TOKEN` no `.env`
- Assinar o campo `messages` na configuração de Webhooks do WhatsApp
- `META_APP_SECRET`: App Secret da aplicação Meta
- `META_PHONE_NUMBER_ID`: ID do número de telefone, não o número em si
- `META_ACCESS_TOKEN`: token de acesso apropriado

Para desenvolvimento local, use um túnel HTTPS confiável. Não publique o webhook por HTTP.

## Testes e build

```bash
npm test
npm run build
```

## Escopo existente
- Endpoint `/health` com verificação PostgreSQL
- Verificação GET do webhook Meta
- Validação HMAC SHA-256 do POST recebido
- Recepção inicial de mensagens e atualizações de status
- Cadastro automático de cliente e conversa
- Persistência de mensagens com ID único da Meta
- Contexto das últimas 12 mensagens enviado à OpenAI
- Envio de resposta de texto pela WhatsApp Cloud API

## Limitações e segurança

- Não há login/autenticação da API para o app Android.
- Não há painel web nem tela Android de conversas.
- Não há fila persistente/retry: o webhook confirma recebimento antes de terminar o processamento. Uma falha após o ACK pode exigir recuperação manual.
- Não há controle de atendente humano pela API.
- Não há tratamento completo de mídia, templates ou regras de janela de atendimento.
- Ainda faltam rate limiting, observabilidade, política de retenção, testes de integração e revisão de segurança.
- Nunca envie `.env`, tokens, App Secret ou chaves de API ao GitHub.

Não conecte números reais nem habilite respostas automáticas em produção antes de concluir autenticação, fila persistente, controle humano e testes de homologação.
