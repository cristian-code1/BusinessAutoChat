const graphVersion = process.env.META_GRAPH_API_VERSION ?? 'v26.0';

export async function sendWhatsAppText(to: string, body: string): Promise<string> {
  const phoneNumberId = process.env.META_PHONE_NUMBER_ID;
  const accessToken = process.env.META_ACCESS_TOKEN;
  if (!phoneNumberId || !accessToken) throw new Error('META_PHONE_NUMBER_ID ou META_ACCESS_TOKEN não configurado.');

  const response = await fetch(`https://graph.facebook.com/${graphVersion}/${phoneNumberId}/messages`, {
    method: 'POST',
    headers: {
      Authorization: `Bearer ${accessToken}`,
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      messaging_product: 'whatsapp',
      recipient_type: 'individual',
      to,
      type: 'text',
      text: { preview_url: false, body },
    }),
  });

  const payload = await response.json() as {
    messages?: Array<{ id?: string }>;
    error?: { message?: string; code?: number; error_subcode?: number };
  };

  if (!response.ok) {
    throw new Error(`Meta Graph API ${response.status}: ${payload.error?.message ?? 'falha ao enviar mensagem'}`);
  }

  const messageId = payload.messages?.[0]?.id;
  if (!messageId) throw new Error('A Meta não retornou o ID da mensagem enviada.');
  return messageId;
}
