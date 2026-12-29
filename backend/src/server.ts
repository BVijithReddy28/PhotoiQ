import 'dotenv/config';
import express, { Request, Response } from 'express';
import helmet from 'helmet';

export interface AskAiPayload {
  question: string;
  modeHint?: string | null;
  imageBase64?: string | null;
  mimeType?: string | null;
  localMetricsSummary?: string | null;
  locationContext?: string | null;
  conversationHistory?: Array<{ role: string; text: string }>;
}

const ALLOWED_MIME_TYPES = new Set(['image/jpeg', 'image/png', 'image/webp']);
const MAX_QUESTION_LEN = 1200;

export function validateAskAiPayload(
  body: unknown,
  maxBase64Bytes = Number(process.env.MAX_IMAGE_BASE64_BYTES ?? 4_200_000)
): { ok: true; data: AskAiPayload } | { ok: false; error: string } {
  if (!body || typeof body !== 'object') {
    return { ok: false, error: 'Request body must be a JSON object.' };
  }
  const obj = body as Record<string, unknown>;
  if (typeof obj.question !== 'string' || obj.question.trim().length === 0) {
    return { ok: false, error: 'Field "question" must be a non-empty string.' };
  }
  if (obj.question.length > MAX_QUESTION_LEN) {
    return { ok: false, error: `Question exceeds maximum length (${MAX_QUESTION_LEN} chars).` };
  }

  if (obj.imageBase64 !== undefined && obj.imageBase64 !== null) {
    if (typeof obj.imageBase64 !== 'string') {
      return { ok: false, error: 'Field "imageBase64" must be a base64 string.' };
    }
    if (obj.imageBase64.length > maxBase64Bytes) {
      return { ok: false, error: 'Image preview exceeds maximum allowed payload size.' };
    }
    const mime = typeof obj.mimeType === 'string' ? obj.mimeType : 'image/jpeg';
    if (!ALLOWED_MIME_TYPES.has(mime)) {
      return { ok: false, error: `Unsupported mimeType "${mime}".` };
    }
  }

  return {
    ok: true,
    data: {
      question: obj.question.trim(),
      modeHint: typeof obj.modeHint === 'string' ? obj.modeHint : null,
      imageBase64: typeof obj.imageBase64 === 'string' ? obj.imageBase64 : null,
      mimeType: typeof obj.mimeType === 'string' ? obj.mimeType : 'image/jpeg',
      localMetricsSummary:
        typeof obj.localMetricsSummary === 'string' ? obj.localMetricsSummary : null,
      locationContext: typeof obj.locationContext === 'string' ? obj.locationContext : null,
      conversationHistory: Array.isArray(obj.conversationHistory)
        ? obj.conversationHistory.slice(-6)
        : [],
    },
  };
}

export class SlidingWindowRateLimiter {
  private hits = new Map<string, number[]>();

  constructor(
    private readonly maxRequests: number,
    private readonly windowMs: number
  ) {}

  allow(ip: string, now = Date.now()): boolean {
    const recent = (this.hits.get(ip) ?? []).filter((t) => now - t < this.windowMs);
    if (recent.length >= this.maxRequests) {
      this.hits.set(ip, recent);
      return false;
    }
    recent.push(now);
    this.hits.set(ip, recent);
    return true;
  }
}

export function createApp() {
  const app = express();
  const model = process.env.GEMINI_MODEL || 'gemini-2.5-flash';
  const rateLimitPerMin = Number(process.env.RATE_LIMIT_PER_MIN ?? 20);
  const timeoutMs = Number(process.env.REQUEST_TIMEOUT_MS ?? 20_000);
  const limiter = new SlidingWindowRateLimiter(rateLimitPerMin, 60_000);

  app.use(helmet());
  app.use(express.json({ limit: '5mb' }));

  app.get('/health', (_req: Request, res: Response) => {
    res.json({ ok: true, model });
  });

  app.post('/api/v1/photography-guidance', async (req: Request, res: Response) => {
    const ip = req.ip || req.socket.remoteAddress || 'unknown';
    if (!limiter.allow(ip)) {
      res.status(429).json({
        ok: false,
        answerText: 'Rate limit reached. Please wait a moment before asking again.',
        error: 'RATE_LIMITED',
      });
      return;
    }

    const validation = validateAskAiPayload(req.body);
    if (!validation.ok) {
      res.status(400).json({
        ok: false,
        answerText: validation.error,
        error: 'INVALID_REQUEST',
      });
      return;
    }

    const apiKey = process.env.GEMINI_API_KEY;
    if (!apiKey || apiKey === 'your_gemini_api_key_here') {
      res.status(503).json({
        ok: false,
        answerText: 'Gemini proxy is not configured with a server GEMINI_API_KEY.',
        error: 'SERVER_NOT_CONFIGURED',
      });
      return;
    }

    const { data } = validation;
    const systemPrompt = [
      'You are PhotoIQ AI, an honest, practical photography assistant.',
      'Strictly distinguish what is directly observed in the image from suggestions or uncertain estimates.',
      'Never claim exact camera EXIF or invisible details you cannot determine.',
      'Return strict JSON with keys:',
      'sceneUnderstanding, recommendedCameraAngle, composition, lighting, subjectPosition,',
      'background, poseSuggestions, photographyStyle, additionalTips (array of strings), confidenceNote.',
    ].join(' ');

    const contextLines = [
      `User Question: ${data.question}`,
      data.modeHint ? `Selected Mode: ${data.modeHint}` : '',
      data.localMetricsSummary ? `On-Device Pixel Metrics: ${data.localMetricsSummary}` : '',
      data.locationContext ? `Solar/Location Context: ${data.locationContext}` : '',
      data.conversationHistory?.length
        ? `Recent Turns:\n${data.conversationHistory
            .map((h) => `${h.role}: ${h.text}`)
            .join('\n')}`
        : '',
    ]
      .filter(Boolean)
      .join('\n');

    const parts: Array<Record<string, unknown>> = [{ text: `${systemPrompt}\n\n${contextLines}` }];
    if (data.imageBase64) {
      parts.push({
        inline_data: {
          mime_type: data.mimeType || 'image/jpeg',
          data: data.imageBase64,
        },
      });
    }

    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), timeoutMs);

    try {
      const endpoint = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(
        model
      )}:generateContent?key=${encodeURIComponent(apiKey)}`;

      const upstream = await fetch(endpoint, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        signal: controller.signal,
        body: JSON.stringify({
          contents: [{ parts }],
          generationConfig: {
            responseMimeType: 'application/json',
            temperature: 0.35,
          },
        }),
      });

      clearTimeout(timer);

      if (!upstream.ok) {
        const errBody = await upstream.text().catch(() => '');
        res.status(502).json({
          ok: false,
          answerText: `Upstream Gemini service returned HTTP ${upstream.status}.`,
          error: errBody.slice(0, 200),
        });
        return;
      }

      const payload = (await upstream.json()) as {
        candidates?: Array<{ content?: { parts?: Array<{ text?: string }> } }>;
      };
      const rawText = payload.candidates?.[0]?.content?.parts?.[0]?.text ?? '{}';
      const parsed = JSON.parse(rawText) as Record<string, unknown>;

      res.json({
        ok: true,
        model,
        answerText: String(parsed.sceneUnderstanding ?? 'Guidance generated.'),
        guidance: {
          sceneUnderstanding: String(parsed.sceneUnderstanding ?? 'Scene analyzed.'),
          recommendedCameraAngle: String(parsed.recommendedCameraAngle ?? 'Eye-level or balanced perspective.'),
          composition: String(parsed.composition ?? 'Place focal subject along a Rule-of-Thirds intersection.'),
          lighting: String(parsed.lighting ?? 'Use soft directional light.'),
          subjectPosition: String(parsed.subjectPosition ?? 'Give breathing room toward subject gaze.'),
          background: String(parsed.background ?? 'Keep background free of bright distractions.'),
          poseSuggestions: String(parsed.poseSuggestions ?? 'Keep posture natural and relaxed.'),
          photographyStyle: String(parsed.photographyStyle ?? 'Clean Editorial'),
          additionalTips: Array.isArray(parsed.additionalTips)
            ? parsed.additionalTips.map(String).slice(0, 5)
            : [],
          confidenceNote: String(
            parsed.confidenceNote ??
              'Combines on-device pixel metrics with Gemini visual guidance.'
          ),
        },
      });
    } catch (err) {
      clearTimeout(timer);
      const isAbort = err instanceof Error && err.name === 'AbortError';
      res.status(isAbort ? 504 : 500).json({
        ok: false,
        answerText: isAbort
          ? 'Gemini proxy timed out; please use on-device guidance or retry.'
          : 'Failed to process photography guidance request.',
        error: err instanceof Error ? err.message : 'UNKNOWN_ERROR',
      });
    }
  });

  return app;
}

if (require.main === module) {
  const port = Number(process.env.PORT ?? 8787);
  const app = createApp();
  app.listen(port, () => {
    console.log(`PhotoIQ AI secure Gemini proxy listening on port ${port}`);
  });
}
