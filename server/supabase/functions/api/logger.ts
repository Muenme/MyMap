type Fields = Record<string, string | number | boolean | null>;

// Убирает похожие на токены и ключи фрагменты и обрезает строку до 100 символов
export function safeReason(s: string): string {
  return s
    .replace(/eyJ[A-Za-z0-9_\-.]+/g, "[redacted]")
    .replace(/sb_[a-z]+_[A-Za-z0-9_\-]+/gi, "[redacted]")
    .slice(0, 100);
}

// Одна строка JSON на событие. Не передавайте сюда тексты запросов,
// ответы модели, токены и ключи.
export function logEvent(event: string, fields: Fields = {}) {
  console.log(JSON.stringify({ ts: new Date().toISOString(), fn: "api", event, ...fields }));
}