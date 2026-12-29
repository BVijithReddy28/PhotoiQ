import assert from 'node:assert/strict';
import test from 'node:test';
import { SlidingWindowRateLimiter, validateAskAiPayload } from './server';

test('validateAskAiPayload rejects empty question and oversized images', () => {
  const emptyRes = validateAskAiPayload({ question: '   ' });
  assert.equal(emptyRes.ok, false);

  const bigImgRes = validateAskAiPayload(
    { question: 'How is lighting?', imageBase64: 'A'.repeat(200), mimeType: 'image/jpeg' },
    100
  );
  assert.equal(bigImgRes.ok, false);

  const badMime = validateAskAiPayload({
    question: 'Check pose',
    imageBase64: 'AAAA',
    mimeType: 'application/pdf',
  });
  assert.equal(badMime.ok, false);

  const valid = validateAskAiPayload({
    question: 'Which angle is better?',
    imageBase64: 'AAAA',
    mimeType: 'image/jpeg',
  });
  assert.equal(valid.ok, true);
});

test('SlidingWindowRateLimiter enforces per-IP quota cleanly', () => {
  const limiter = new SlidingWindowRateLimiter(2, 60_000);
  assert.equal(limiter.allow('1.2.3.4', 1000), true);
  assert.equal(limiter.allow('1.2.3.4', 2000), true);
  assert.equal(limiter.allow('1.2.3.4', 3000), false);
  assert.equal(limiter.allow('1.2.3.4', 62_000), true);
});
