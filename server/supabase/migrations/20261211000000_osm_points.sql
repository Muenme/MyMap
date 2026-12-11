create table if not exists public.osm_points (
  osm_id text primary key,
  type text not null,
  name text,
  lat double precision not null,
  lng double precision not null,
  fetched_at timestamptz not null default now()
);

create index if not exists osm_points_lat_lng_idx on public.osm_points (lat, lng);

alter table public.osm_points enable row level security;