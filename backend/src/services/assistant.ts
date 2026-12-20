import OpenAI from 'openai';
import { prisma } from '../prisma.js';


export async function createAssistantReply(conversationId: string): Promise<string | null> {
  const apiKey = process.env.OPENAI_API_KEY;
  if (!apiKey) return null;
  const openai = new OpenAI({ apiKey });

  const conversation = await prisma.conversation.findUnique({
    where: { id: conversationId },
    include: { customer: true },
  });
  if (!conversation || !conversation.aiEnabled || conversation.status !== 'OPEN') return null;

  const recent = await prisma.message.findMany({
    where: { conversationId },
    orderBy: { createdAt: 'desc' },
    take: 12,
  });

  const history = recent.reverse().map((message) => ({
    role: message.direction === 'INBOUND' ? 'user' as const : 'assistant' as const,
    content: message.text || `[Mensagem do tipo ${message.type}]`,
  }));

  const response = await openai.responses.create({
    model: process.env.OPENAI_MODEL ?? 'gpt-4.1-mini',
    instructions: process.env.AI_SYSTEM_PROMPT ?? 'Responda em português brasileiro, com clareza e objetividade.',
    input: history,
    max_output_tokens: 350,
  });

  const answer = response.output_text?.trim();
  return answer || null;
}
