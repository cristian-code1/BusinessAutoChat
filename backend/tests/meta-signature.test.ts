import { createHmac } from 'node:crypto';
import test from 'node:test';
import assert from 'node:assert/strict';
import { verifyMetaSignature } from '../src/security/meta-signature.js';

test('aceita assinatura HMAC válida da Meta', () => {
  const body = Buffer.from('{"object":"whatsapp_business_account"}');
  const secret = 'test-secret';
  const digest = createHmac('sha256', secret).update(body).digest('hex');
  assert.equal(verifyMetaSignature(body, `sha256=${digest}`, secret), true);
});

test('rejeita assinatura inválida', () => {
  assert.equal(verifyMetaSignature(Buffer.from('{}'), 'sha256=invalid', 'secret'), false);
});

test('rejeita assinatura ausente', () => {
  assert.equal(verifyMetaSignature(Buffer.from('{}'), undefined, 'secret'), false);
});
