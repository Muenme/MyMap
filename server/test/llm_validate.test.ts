import { assertEquals } from "jsr:@std/assert";
import { parseLlmJson, validateLlmResult } from "../supabase/functions/api/llm_validate.ts";

Deno.test("валидный ответ проходит и содержит только три поля", () => {
  const r = validateLlmResult({
    type: "TOILET",
    attributes: ["BABY_CHANGING", "FREE"],
    radius_m: 300,
    intent: "HACK",
    text: "лишнее",
  });
  assertEquals(r, { type: "TOILET", attributes: ["BABY_CHANGING", "FREE"], radius_m: 300 });
});

Deno.test("неизвестный тип даёт null", () => {
  assertEquals(validateLlmResult({ type: "SHOP", attributes: [], radius_m: 300 }), null);
});

Deno.test("неизвестный атрибут даёт null", () => {
  assertEquals(validateLlmResult({ type: "TOILET", attributes: ["WIFI"], radius_m: 300 }), null);
});

Deno.test("радиус вне диапазона даёт null", () => {
  assertEquals(validateLlmResult({ type: "TOILET", attributes: [], radius_m: 9000 }), null);
});

Deno.test("пустой результат (нет типа и атрибутов) даёт null", () => {
  assertEquals(validateLlmResult({ type: null, attributes: [], radius_m: 300 }), null);
});

Deno.test("JSON в обёртке ```json разбирается", () => {
  const raw = '```json\n{"type": "BENCH", "attributes": [], "radius_m": 500}\n```';
  assertEquals(parseLlmJson(raw), { type: "BENCH", attributes: [], radius_m: 500 });
});

Deno.test("мусор вместо JSON даёт null", () => {
  assertEquals(parseLlmJson("извините, не могу ответить"), null);
});

Deno.test("неполный ответ: нет attributes и radius_m, берутся значения по умолчанию", () => {
  assertEquals(validateLlmResult({ type: "CHANGING_TABLE" }), {
    type: "CHANGING_TABLE",
    attributes: [],
    radius_m: 500,
  });
});