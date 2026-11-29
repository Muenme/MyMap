import { GIGACHAT_CA_PEM } from "./gigachat_certs.ts";

const client = Deno.createHttpClient({ caCerts: GIGACHAT_CA_PEM });

const OAUTH_URL = "https://ngw.devices.sberbank.ru:9443/api/v2/oauth";
const CHAT_URL = "https://gigachat.devices.sberbank.ru/api/v1/chat/completions";

export async function getGigaToken(): Promise<string> {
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
  return data.access_token as string;
}

export async function askGiga(token: string, text: string): Promise<string> {
  const res = await fetch(CHAT_URL, {
    method: "POST",
    client,
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      model: "GigaChat",
      messages: [{ role: "user", content: text }],
      max_tokens: 10,
    }),
  });
  if (!res.ok) throw new Error(`gigachat chat ${res.status}`);
  const data = await res.json();
  return data.choices[0].message.content as string;
}