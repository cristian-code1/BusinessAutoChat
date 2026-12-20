import { Router, type Request, type Response } from 'express';
import { verifyMetaSignature } from '../security/meta-signature.js';
import { processIncomingMessage } from '../services/inbound-message.js';
import { prisma } from '../prisma.js';

export const whatsappWebhookRouter = Router();

whatsappWebhookRouter.get('/', (req: Request, res: Response) => {
  const mode = req.query['hub.mode'];
  const token = req.query['hub.verify_token'];
  const challenge = req.query['hub.challenge'];
  const verifyToken = process.env.META_VERIFY_TOKEN;

  if (mode === 'subscribe' && verifyToken && token === verifyToken && typeof challenge === 'string') {
    return res.status(200).send(challenge);
  }
  return res.sendStatus(403);
});

whatsappWebhookRouter.post('/', async (req: Request, res: Response) => {
  const rawBody = Buffer.isBuffer(req.body) ? req.body : Buffer.from('');
  const appSecret = process.env.META_APP_SECRET;
  if (!appSecret || !verifyMetaSignature(rawBody, req.header('x-hub-signature-256'), appSecret)) {
    return res.sendStatus(401);
  }

  let payload: any;
  try {
    payload = JSON.parse(rawBody.toString('utf8'));
  } catch {
    return res.sendStatus(400);
  }

  // Responder rapidamente à Meta; o processamento acontece em segundo plano.
  res.sendStatus(200);

  if (payload.object !== 'whatsapp_business_account' || !Array.isArray(payload.entry)) return;

  for (const entry of payload.entry) {
    for (const change of entry.changes ?? []) {
      const value = change.value ?? {};
      const contacts = new Map<string, string>();
      for (const contact of value.contacts ?? []) {
        if (contact.wa_id) contacts.set(contact.wa_id, contact.profile?.name ?? '');
      }

      for (const message of value.messages ?? []) {
        void processIncomingMessage(message, contacts.get(message.from) || undefined)
          .catch((error) => console.error('Falha ao processar mensagem recebida:', error));
      }

      for (const status of value.statuses ?? []) {
        if (status.id && status.status) {
          void prisma.message.updateMany({
            where: { waMessageId: status.id },
            data: { status: status.status },
          }).catch((error) => console.error('Falha ao atualizar status da mensagem:', error));
        }
      }
    }
  }
});
