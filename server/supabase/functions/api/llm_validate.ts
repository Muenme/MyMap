import { type Parsed, TYPE_VALUES, ATTR_VALUES } from "./parse.ts";

const TYPES = new Set<string>(TYPE_VALUES);
const ATTRS = new Set<string>(ATTR_VALUES);

// Снимает возможную обёртку ```json ... ``` и парсит JSON. При ошибке — null.
export function parseLlmJson(raw: string): unknown | null {
  const cleaned = raw
    .trim()
    .replace(/^```(?:json)?\s*/i, "")
    .replace(/\s*```$/, "");
  try {
    return JSON.parse(cleaned);
  } catch {
    return null;
  }
}

// Проверяет ответ LLM. Возвращает только известные поля или null.
export function validateLlmResult(input: unknown): Parsed | null {
  if (typeof input !== "object" || input === null || Array.isArray(input)) return null;
  const o = input as Record<string, unknown>;

  // Нет поля type — считаем null (тип не определён)
  const type = o.type ?? null;
  if (type !== null && (typeof type !== "string" || !TYPES.has(type))) return null;

  // Нет поля attributes — считаем пустым списком
  const attrs = o.attributes ?? [];
  if (!Array.isArray(attrs)) return null;
  if (!attrs.every((a) => typeof a === "string" && ATTRS.has(a))) return null;
  const attributes = [...new Set(attrs as string[])];

  // Нет поля radius_m — берём 500 по умолчанию
  const radius = o.radius_m ?? 500;
  if (typeof radius !== "number" || !Number.isInteger(radius)) return null;
  if (radius < 100 || radius > 5000) return null;

  // Пустой результат не считаем успешным: тогда остаются правила
  if (type === null && attributes.length === 0) return null;

  return { type: type as string | null, attributes, radius_m: radius };
}