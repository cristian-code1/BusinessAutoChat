import 'dotenv/config';
import express from 'express';
import cors from 'cors';
import helmet from 'helmet';
import { prisma } from './prisma.js';
import { whatsappWebhookRouter } from './routes/whatsapp-webhook.js';

const app = express();
const port = Number(process.env.PORT ?? 3333);

app.disable('x-powered-by');
app.use(helmet());
app.use(cors({ origin: process.env.ADMIN_ORIGIN?.split(',') ?? false }));

// O endpoint Meta precisa do corpo bruto para validar X-Hub-Signature-256.
app.use('/webhooks/whatsapp', express.raw({ type: 'application/json', limit: '1mb' }), whatsappWebhookRouter);
app.use(express.json({ limit: '1mb' }));

app.get('/health', async (_req, res) => {
  try {
    await prisma.$queryRaw`SELECT 1`;
    res.json({ status: 'ok', service: 'businessautochat-api', database: 'connected' });
  } catch {
    res.status(503).json({ status: 'degraded', service: 'businessautochat-api', database: 'disconnected' });
  }
});

app.get('/', (_req, res) => res.json({ name: 'BusinessAutoChat API', version: '0.2.0' }));

const server = app.listen(port, () => {
  console.log(`BusinessAutoChat API ouvindo na porta ${port}`);
});

async function shutdown() {
  server.close();
  await prisma.$disconnect();
  process.exit(0);
}
process.on('SIGINT', shutdown);
process.on('SIGTERM', shutdown);
