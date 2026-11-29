import { GIGACHAT_CA_PEM } from "./gigachat_certs.ts";

const client = Deno.createHttpClient({ caCerts: GIGACHAT_CA_PEM });

const OAUTH_URL = "https://ngw.devices.sberbank.ru:9443/api/v2/oauth";
const CHAT_URL = "https://gigachat.devices.sberbank.ru/api/v1/chat/completions";

// Токен живёт около 30 минут. Кэшируем, чтобы не делать OAuth на каждый запрос.
let cached: { token: string; expiresAt: number } | null = null;

export async function getGigaToken(): Promise<string> {
  if (cached && cached.expiresAt - Date.now() > 60_000) return cached.token;

  const key = Deno.env.get("GIGACHAT_AUTH_KEY");
  if (!key) throw new Error("GIGACHAT_AUTH_KEY not set");

  const res = await fetch(OAUTH_URL, {
    method: "POST",
    client,
    headers: {
      Authorization: `Basic ${key}`,
      RqUID: crypto.randomUUID(),
      "Content-Type": "application/x-www-form-urlencoded",
    },
    body: new URLSearchParams({ scope: "GIGACHAT_API_PERS" }),
  });
  if (!res.ok) throw new Error(`gigachat oauth ${res.status}`);

  const data = await res.json();
  cached = { token: data.access_token, expiresAt: Number(data.expires_at) };
  return data.access_token as string;
}

export type ChatMessage = { role: "system" | "user" | "assistant"; content: string };

export async function askGiga(
  token: string,
  messages: ChatMessage[],
  maxTokens = 300,
): Promise<string> {
  const res = await fetch(CHAT_URL, {
    method: "POST",
    client,
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      model: "GigaChat",
      messages,
      temperature: 0,
      max_tokens: maxTokens,
    }),
  });
  if (res.status === 401) cached = null; // токен отозван, при следующем запросе получим новый
  if (!res.ok) throw new Error(`gigachat chat ${res.status}`);

  const data = await res.json();
  return data.choices[0].message.content as string;
}