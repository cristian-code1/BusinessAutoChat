import { prisma } from '../prisma.js';
import { createAssistantReply } from './assistant.js';
import { sendWhatsAppText } from './whatsapp.js';

type IncomingMessage = {
  id: string;
  from: string;
  timestamp?: string;
  type?: string;
  text?: { body?: string };
};

export async function processIncomingMessage(message: IncomingMessage, profileName?: string): Promise<void> {
  if (!message.id || !message.from) return;

  // Webhooks podem ser reenviados pela Meta; o wamid impede duplicação.
  const existing = await prisma.message.findUnique({ where: { waMessageId: message.id } });
  if (existing) return;

  const customer = await prisma.customer.upsert({
    where: { phone: message.from },
    create: { phone: message.from, name: profileName ?? null },
    update: profileName ? { name: profileName } : {},
  });

  let conversation = await prisma.conversation.findFirst({
    where: { customerId: customer.id, status: 'OPEN' },
    orderBy: { updatedAt: 'desc' },
  });

  if (!conversation) {
    conversation = await prisma.conversation.create({ data: { customerId: customer.id } });
  }

  const text = message.text?.body ?? (message.type && message.type !== 'text' ? `[Mensagem recebida: ${message.type}]` : '');
  await prisma.message.create({
    data: {
      conversationId: conversation.id,
      waMessageId: message.id,
      direction: 'INBOUND',
      type: message.type ?? 'unknown',
      text,
      status: 'received',
    },
  });
  await prisma.conversation.update({ where: { id: conversation.id }, data: { lastMessageAt: new Date() } });

  if (message.type !== 'text' || !text || !conversation.aiEnabled || conversation.status !== 'OPEN') return;

  const answer = await createAssistantReply(conversation.id);
  if (!answer) return;

  const waMessageId = await sendWhatsAppText(message.from, answer);
  await prisma.message.create({
    data: {
      conversationId: conversation.id,
      waMessageId,
      direction: 'OUTBOUND',
      type: 'text',
      text: answer,
      status: 'sent',
    },
  });
  await prisma.conversation.update({ where: { id: conversation.id }, data: { lastMessageAt: new Date() } });
}
