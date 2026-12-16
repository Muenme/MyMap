import type { SupabaseClient } from "npm:@supabase/supabase-js@2";

// Зеркала Overpass, пробуем по порядку. overpass-api.de и openstreetmap.fr не добавляем:
// первый банит наши запросы, второй пускает только из белого списка.
const OVERPASS_URLS = [
  "https://overpass.kumi.systems/api/interpreter",
  "https://maps.vk.com/osm/tools/overpass/api/interpreter",
];
// Район MVP: south,west,north,east. Примерно 5 x 4 км вокруг центра.
const BBOX = "  "56.1876534,56.4023796,43.7206829,44.1119581";
const QUERY = `[out:json][timeout:25];
nwr["amenity"~"toilets|bench|waste_basket|drinking_water"](${BBOX});
out center;`;
const USER_AGENT = "ComfortMap/0.1 (student project; https://github.com/Muenme/MyMap)";
// Сервер Overpass сам обрывает запрос через 25 с (timeout в QUERY), клиенту даем чуть больше
const FETCH_TIMEOUT_MS = 35_000;
const BATCH_SIZE = 500;

// Значения типов должны совпадать с PointType в domain и с TYPE_VALUES в parse.ts
const TYPE_BY_AMENITY = new Map<string, string>([
  ["toilets", "TOILET"],
  ["bench", "BENCH"],
  ["waste_basket", "TRASH_BIN"],
  ["drinking_water", "DRINKING_WATER"],
]);

export class OsmSyncError extends Error {}

type OsmRow = {
  osm_id: string;
  type: string;
  name: string | null;
  lat: number;
  lng: number;
  fetched_at: string;
};

/** Элементы Overpass в строки таблицы. Дубли по osm_id убираем, иначе upsert упадет. */
export function toOsmRows(elements: any[], fetchedAt: string): OsmRow[] {
  const byId = new Map<string, OsmRow>();
  for (const el of elements) {
    const type = TYPE_BY_AMENITY.get(el.tags?.amenity);
    const lat = el.lat ?? el.center?.lat;
    const lng = el.lon ?? el.center?.lon;
    if (!type || typeof lat !== "number" || typeof lng !== "number") continue;
    const osmId = `${el.type}/${el.id}`;
    byId.set(osmId, {
      osm_id: osmId,
      type,
      name: el.tags?.name ?? null,
      lat,
      lng,
      fetched_at: fetchedAt,
    });
  }
  return [...byId.values()];
}

function shortText(s: string): string {
  return s.replace(/\s+/g, " ").slice(0, 120);
}

/**
 * Запрос к одному зеркалу Overpass. Бросает Error с причиной, если ответ не годится:
 * не 2xx, не JSON, поле error/remark или нет массива elements.
 */
async function fetchFromMirror(url: string): Promise<any[]> {
  const res = await fetch(url, {
    method: "POST",
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
      "User-Agent": USER_AGENT,
    },
    body: new URLSearchParams({ data: QUERY }),
    signal: AbortSignal.timeout(FETCH_TIMEOUT_MS),
  });
  const text = await res.text();
  if (!res.ok) throw new Error(`http ${res.status}`);

  let json: any;
  try {
    json = JSON.parse(text);
  } catch {
    throw new Error(`not json: ${shortText(text)}`);
  }
  if (json.error || json.remark) {
    throw new Error(`refused: ${shortText(String(json.error ?? json.remark))}`);
  }
  if (!Array.isArray(json.elements)) throw new Error("no elements");
  return json.elements;
}

/** Перебирает зеркала по очереди, возвращает элементы первого успешного ответа. */
async function fetchOverpass(): Promise<any[]> {
  const errors: string[] = [];
  for (const url of OVERPASS_URLS) {
    try {
      return await fetchFromMirror(url);
    } catch (e) {
      const reason = e instanceof Error ? e.message : String(e);
      errors.push(`${new URL(url).host}: ${reason}`);
    }
  }
  throw new OsmSyncError(`overpass failed: ${errors.join(" | ")}`);
}

/** Загрузка снимка района из Overpass и обновление таблицы. Бросает OsmSyncError при отказе. */
export async function syncOsm(admin: SupabaseClient): Promise<{ synced: number }> {
  const startedAt = new Date().toISOString();

  const elements = await fetchOverpass();

  const rows = toOsmRows(elements, startedAt);
  // Пустой ответ не должен стереть базу
  if (rows.length === 0) throw new OsmSyncError("overpass returned 0 rows, skipped");

  for (let i = 0; i < rows.length; i += BATCH_SIZE) {
    const { error } = await admin
      .from("osm_points")
      .upsert(rows.slice(i, i + BATCH_SIZE), { onConflict: "osm_id" });
    if (error) throw new OsmSyncError(`upsert: ${error.message}`);
  }

  // Удаляем точки, которых не было в этом снимке
  const { error: deleteError } = await admin
    .from("osm_points")
    .delete()
    .lt("fetched_at", startedAt);
  if (deleteError) throw new OsmSyncError(`delete: ${deleteError.message}`);

  return { synced: rows.length };
}

export function distanceM(lat1: number, lng1: number, lat2: number, lng2: number): number {
  const earthRadius = 6_371_000;
  const toRad = (d: number) => (d * Math.PI) / 180;
  const dLat = toRad(lat2 - lat1);
  const dLng = toRad(lng2 - lng1);
  const a = Math.sin(dLat / 2) ** 2 +
    Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLng / 2) ** 2;
  return 2 * earthRadius * Math.asin(Math.sqrt(a));
}

/** Точки OSM в радиусе. Сначала грубый фильтр по прямоугольнику (индекс), потом точное расстояние. */
export async function nearbyOsmPoints(
  admin: SupabaseClient,
  lat: number,
  lng: number,
  radiusM: number,
): Promise<unknown[]> {
  const dLat = radiusM / 111_320;
  const dLng = radiusM / (111_320 * Math.cos((lat * Math.PI) / 180));

  const { data, error } = await admin
    .from("osm_points")
    .select("osm_id, type, name, lat, lng")
    .gte("lat", lat - dLat)
    .lte("lat", lat + dLat)
    .gte("lng", lng - dLng)
    .lte("lng", lng + dLng);
  if (error) throw new Error(error.message);

  return (data ?? []).flatMap((r: any) => {
    const d = distanceM(lat, lng, r.lat, r.lng);
    if (d > radiusM) return [];
    return [{
      id: r.osm_id,
      type: r.type,
      name: r.name,
      lat: r.lat,
      lng: r.lng,
      distance_m: Math.round(d),
      last_verified_at: null,
      attributes: [],
      source: "OSM",
    }];
  });
}
