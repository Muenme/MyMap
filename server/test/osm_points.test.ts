import { assertEquals } from "jsr:@std/assert";
import { distanceM, toOsmRows } from "../supabase/functions/api/osm_points.ts";

const NOW = "2026-12-12T00:00:00.000Z";

Deno.test("OSM: node toilets даст TOILET", () => {
  const rows = toOsmRows(
    [{ type: "node", id: 1, lat: 55.75, lon: 37.6, tags: { amenity: "toilets", name: "WC" } }],
    NOW,
  );
  assertEquals(rows.length, 1);
  assertEquals(rows[0].osm_id, "node/1");
  assertEquals(rows[0].type, "TOILET");
  assertEquals(rows[0].name, "WC");
});

Deno.test("OSM: way берет координаты из center", () => {
  const rows = toOsmRows(
    [{ type: "way", id: 2, center: { lat: 55.74, lon: 37.61 }, tags: { amenity: "bench" } }],
    NOW,
  );
  assertEquals(rows[0].lat, 55.74);
  assertEquals(rows[0].lng, 37.61);
});

Deno.test("OSM: неизвестный amenity и элемент без координат пропускаются", () => {
  const rows = toOsmRows(
    [
      { type: "node", id: 3, lat: 55.7, lon: 37.6, tags: { amenity: "cafe" } },
      { type: "node", id: 4, tags: { amenity: "toilets" } },
    ],
    NOW,
  );
  assertEquals(rows.length, 0);
});

Deno.test("OSM: дубли по osm_id схлопываются", () => {
  const el = { type: "node", id: 5, lat: 55.7, lon: 37.6, tags: { amenity: "waste_basket" } };
  assertEquals(toOsmRows([el, el], NOW).length, 1);
});

Deno.test("distanceM: ноль и порядок величины", () => {
  assertEquals(distanceM(55.75, 37.6, 55.75, 37.6), 0);
  const d = distanceM(55, 37, 56, 37);
  assertEquals(d > 111_000 && d < 111_400, true);
});