import { Hono } from "npm:hono@4";
import { createClient } from "npm:@supabase/supabase-js@2";
import type { Context } from "npm:hono@4";
import { getGigaToken, askGiga, type ChatMessage } from "./gigachat.ts";
import { parseLlmJson, validateLlmResult } from "./llm_validate.ts";
import { parseByRules, TYPE_VALUES, ATTR_VALUES, type Parsed } from "./parse.ts";
import { logEvent, safeReason } from "./logger.ts";
import { syncOsm, nearbyOsmPoints, OsmSyncError } from "./osm_points.ts";

// Функция вызывается по адресу /functions/v1/api/..., поэтому префикс «/api»
type Env = { Variables: { requestId: string } };

const app = new Hono<Env>().basePath("/api");;

// Каждому запросу выдаем request_id, пишем одну строку request на выходе
app.use("*", async (c, next) => {
  const started = Date.now();
  const requestId = `req_${crypto.randomUUID().slice(0, 8)}`;
  c.set("requestId", requestId);
  c.header("X-Request-Id", requestId);

  await next();

  logEvent("request", {
    request_id: requestId,
    method: c.req.method,
    path: c.req.path,
    status: c.res.status,
    ms: Date.now() - started,
  });
});

app.use("*", async (c, next) => {
  const t = Date.now();
  await next();
  console.log(JSON.stringify({
    method: c.req.method, path: c.req.path, status: c.res.status, ms: Date.now() - t,
  }));
});

const PROFILES = ["DEFAULT", "WITH_STROLLER", "WITH_DOG", "ELDERLY", "DISABLED"];

//общие функции

function apiError(
  c: Context<Env>,
  status: number,
  code: string,
  message: string,
  details: Record<string, unknown> | null = null,
  reason: safeReason(msg),
) {
  const requestId = c.get("requestId") ?? "req_unknown";

  // Все ошибки авторизации проходят через эту функцию, поэтому логируем здесь один раз
  if (code.startsWith("AUTH_")) {
    logEvent("auth_failed", {
      request_id: requestId,
      code,
      status,
      path: c.req.path,
    });
  }

  return c.json({
    error: {
      code,
      message,
      details,
      request_id: requestId,
      timestamp: new Date().toISOString(),
    },
  }, status as any);
}

// Клиент от имени пользователя: действует RLS
function userClient(authHeader?: string) {
  return createClient(
    Deno.env.get("SUPABASE_URL")!,
    Deno.env.get("SUPABASE_ANON_KEY")!,
    { global: { headers: authHeader ? { Authorization: authHeader } : {} } },
  );
}

// Пустая строка и мусор дают null, а не 0 или NaN
function toNumber(raw: string | undefined): number | null {
  if (raw === undefined || raw.trim() === "") return null;
  const n = Number(raw);
  return Number.isFinite(n) ? n : null;
}

function bearerToken(c: Context): string | null {
  const h = c.req.header("Authorization") ?? "";
  return h.startsWith("Bearer ") ? h.slice(7) : null;
}

// Возвращает id пользователя или null. Токен передаем явно, иначе сессии не будет
async function currentUserId(c: Context): Promise<string | null> {
  const token = bearerToken(c);
  if (!token) return null;
  const supabase = userClient(`Bearer ${token}`);
  const { data: { user } } = await supabase.auth.getUser(token);
  return user?.id ?? null;
}

//health

app.get("/v1/health", (c) =>
  c.json({ status: "ok", time: new Date().toISOString() }));

//points

app.get("/v1/points", async (c) => {
  const lat = toNumber(c.req.query("lat"));
  const lng = toNumber(c.req.query("lng"));
  const rawRadius = c.req.query("radius");
  const radius = rawRadius === undefined ? 500 : toNumber(rawRadius);

  if (lat === null || lat < -90 || lat > 90) {
    return apiError(c, 400, "VALIDATION_ERROR", "Параметр lat обязателен, диапазон -90..90", { field: "lat" });
  }
  if (lng === null || lng < -180 || lng > 180) {
    return apiError(c, 400, "VALIDATION_ERROR", "Параметр lng обязателен, диапазон -180..180", { field: "lng" });
  }
  if (radius === null || radius < 1) {
    return apiError(c, 400, "VALIDATION_ERROR", "Параметр radius должен быть положительным числом", { field: "radius" });
  }
  if (radius > 5000) {
    return apiError(c, 422, "RADIUS_TOO_LARGE", "Параметр radius не может превышать 5000",
      { field: "radius", value: radius, max: 5000 });
  }

  const supabase = userClient(c.req.header("Authorization"));
  const { data, error } = await supabase.rpc("nearby_points", {
    p_lat: lat, p_lng: lng, p_radius_m: Math.round(radius),
  });
  if (error) {
    if (error.code === "PGRST301" || /jwt/i.test(error.message)) {
      return apiError(c, 401, "AUTH_TOKEN_INVALID", "Токен недействителен или истек");
    }
    return apiError(c, 500, "INTERNAL_ERROR", error.message);
  }
  
  const rows = data ?? [];

  // Атрибуты берем отдельным запросом по id найденных точек.
  const attributesByPoint = new Map<string, string[]>();
  const ids = rows.map((r: any) => r.point_id);
  if (ids.length > 0) {
    const { data: attrRows, error: attrError } = await supabase
      .from("point_attributes")
      .select("point_id, attribute")
      .in("point_id", ids);
    if (attrError) {
      return apiError(c, 500, "INTERNAL_ERROR", attrError.message);
    }
    for (const row of (attrRows ?? []) as any[]) {
      const list = attributesByPoint.get(row.point_id) ?? [];
      list.push(row.attribute);
      attributesByPoint.set(row.point_id, list);
    }
  }

  // Приводим поля к формату спецификации
  // Пользовательские точки из нашей базы
  const serverItems = rows.map((r: any) => ({
    id: r.point_id,
    type: r.point_type,
    name: r.point_name,
    lat: r.lat,
    lng: r.lng,
    distance_m: Math.round(r.distance_m),
    last_verified_at: r.last_verified_at,
    attributes: attributesByPoint.get(r.point_id) ?? [],
    source: "SERVER",
  }));

  // Точки OSM из osm_points. Если чтение упало, отдаем только пользовательские точки.
  let osmItems: unknown[] = [];
  try {
    osmItems = await nearbyOsmPoints(admin, lat, lng, radius);
  } catch (e) {
    logEvent("osm_read_failed", {
      request_id: c.get("requestId"),
      reason: safeReason(String(e)),
    });
  }

  return c.json({ data: [...serverItems, ...osmItems], next_cursor: null });
});

//me

app.get("/v1/me", async (c) => {
  const token = bearerToken(c);
  if (!token) return apiError(c, 401, "AUTH_TOKEN_MISSING", "Требуется токен");

  const supabase = userClient(`Bearer ${token}`);
  const { data: { user }, error: authError } = await supabase.auth.getUser(token);
  if (authError || !user) {
    return apiError(c, 401, "AUTH_TOKEN_INVALID", "Токен недействителен или истек");
  }

  const { data, error } = await supabase
    .from("users").select("*").eq("id", user.id).maybeSingle();
  if (error) return apiError(c, 500, "INTERNAL_ERROR", error.message);
  if (!data) return apiError(c, 404, "USER_NOT_FOUND", "Профиль не найден");

  return c.json(data);
});

//LLM
const admin = createClient(
  Deno.env.get("SUPABASE_URL")!,
  Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!,
);

const LLM_DAILY_LIMIT = Number(Deno.env.get("RATE_LIMIT_PER_DAY") ?? "100");
const LLM_TIMEOUT_MS = 8000;

type LlmOutcome = { parsed: Parsed | null; limited: boolean };

function buildPrompt(text: string): ChatMessage[] {
  const system = [
    "Ты разбираешь поисковый запрос пользователя для карты доступной городской среды.",
    "Верни ТОЛЬКО JSON без пояснений в формате:",
    '{"type": <значение из списка или null>, "attributes": [<значения из списка>], "radius_m": <целое число от 100 до 5000>}',
    `Допустимые type: ${TYPE_VALUES.join(", ")} или null.`,
    `Допустимые attributes: ${ATTR_VALUES.join(", ")}. Можно пустой массив.`,
    "Если радиус не указан, radius_m = 500. Если сказано «рядом», radius_m = 300.",
    "Не добавляй других полей и не используй значения вне списков.",
  ].join("\n");
  return [
    { role: "system", content: system },
    { role: "user", content: text },
  ];
}

function withTimeout<T>(p: Promise<T>, ms: number): Promise<T> {
  return new Promise((resolve, reject) => {
    const t = setTimeout(() => reject(new Error("llm timeout")), ms);
    p.then(
      (v) => { clearTimeout(t); resolve(v); },
      (e) => { clearTimeout(t); reject(e); },
    );
  });
}

// Возвращает результат LLM или null. Никогда не бросает исключение наружу.
async function askLlm(text: string, userId: string): Promise<LlmOutcome> {
  const started = Date.now();
  const done = (
    outcome: string,
    parsed: Parsed | null,
    limited: boolean,
    reason?: string,
  ): LlmOutcome => {
    logEvent("llm_call", {
      outcome,
      ms: Date.now() - started,
      text_len: text.length,
      reason: reason ?? null,
    });
    return { parsed, limited };
  };

  // 1. Квота. Сначала учитываем вызов, потом идем в GigaChat
  const { data: quota, error: quotaError } = await admin.rpc("increment_usage", {
    p_user: userId,
    p_limit: LLM_DAILY_LIMIT,
  });
  if (quotaError) return done("quota_error", null, false, safeReason(quotaError.message));
  if (!quota?.[0]?.allowed) return done("limited", null, true);

  // 2. Вызов модели
  try {
    const token = await getGigaToken();
    const raw = await withTimeout(askGiga(token, buildPrompt(text), 300), LLM_TIMEOUT_MS);
    const parsed = validateLlmResult(parseLlmJson(raw));
    return done(parsed ? "ok" : "invalid", parsed, false);
  } catch (e) {
    const msg = String(e);
    return done(msg.includes("timeout") ? "timeout" : "error", null, false, safeReason(msg));
  }
}

app.post("/v1/search/parse", async (c) => {
  const userId = await currentUserId(c);
  if (!userId) {
    return apiError(c, 401, "AUTH_TOKEN_MISSING", "Требуется токен");
  }

  let body: any;
  try { body = await c.req.json(); }
  catch { return apiError(c, 400, "VALIDATION_ERROR", "Невалидный JSON"); }

  const text = typeof body?.text === "string" ? body.text.trim() : "";
  if (text.length === 0 || text.length > 500) {
    return apiError(c, 400, "VALIDATION_ERROR", "Поле text: 1–500 символов", { field: "text" });
  }

  const profile = body?.profile ?? "DEFAULT";
  if (!PROFILES.includes(profile)) {
    return apiError(c, 400, "VALIDATION_ERROR", "Неизвестный profile", { field: "profile", value: profile });
  }

  // Сначала правила. LLM вызываем только если правила не нашли тип.
  const rules = parseByRules(text);
  let llm: LlmOutcome = { parsed: null, limited: false };
  if (rules.type === null) {
    llm = await askLlm(text, userId);
  }

  if (llm.parsed) {
    return c.json({
      intent: "FIND_POINT",
      ...llm.parsed,
      profile,
      source: "llm",
      fallback: false,
      llm_limited: false,
    });
  }

  const nothingFound = rules.type === null && rules.attributes.length === 0;
  return c.json({
    intent: rules.type ? "FIND_POINT" : null,
    ...rules,
    profile,
    source: "rules",
    fallback: nothingFound,
    llm_limited: llm.limited,
  });
});

app.post("/v1/internal/osm-sync", async (c) => {
  const expected = Deno.env.get("OSM_SYNC_TOKEN");
  const given = c.req.header("X-Sync-Token") ?? "";
  if (!expected || given !== expected) {
    return apiError(c, 401, "AUTH_TOKEN_INVALID", "Неверный токен синхронизации");
  }
  try {
    const result = await syncOsm(admin);
    logEvent("osm_sync", { request_id: c.get("requestId"), synced: result.synced });
    return c.json(result);
  } catch (e) {
    const msg = e instanceof OsmSyncError ? e.message : String(e);
    const reason = safeReason(msg);
    logEvent("osm_sync_failed", {
      request_id: c.get("requestId"),
      reason: reason,
    });
    return apiError(c, 502, "INTERNAL_ERROR", "Синхронизация OSM не выполнена: " + reason);
  }
});

app.notFound((c) => apiError(c, 404, "NOT_FOUND", "Маршрут не найден"));

app.onError((err, c) => {
  logEvent("internal_error", {
    request_id: c.get("requestId") ?? "req_unknown",
    path: c.req.path,
    reason: safeReason(String(err)),
  });
  return apiError(c, 500, "INTERNAL_ERROR", "Внутренняя ошибка сервера");
});

Deno.serve(app.fetch);
