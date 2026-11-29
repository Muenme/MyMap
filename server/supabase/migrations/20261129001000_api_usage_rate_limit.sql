-- Применено вручную в SQL Editor. Повторный запуск не нужен.

alter table public.llm_usage rename to api_usage;

create or replace function public.increment_usage(p_user uuid, p_limit int)
returns table(allowed boolean, used_now int)
language plpgsql
security definer
set search_path = public
as $$
declare
  v int;
begin
  insert into public.api_usage (user_id, day, used)
  values (p_user, current_date, 1)
  on conflict (user_id, day) do update
    set used = public.api_usage.used + 1
    where public.api_usage.used < p_limit
  returning used into v;

  if v is null then
    select u.used into v
    from public.api_usage u
    where u.user_id = p_user and u.day = current_date;
    return query select false, v;
  else
    return query select true, v;
  end if;
end $$;

revoke execute on function public.increment_usage(uuid, int) from public, anon, authenticated;
grant execute on function public.increment_usage(uuid, int) to service_role;