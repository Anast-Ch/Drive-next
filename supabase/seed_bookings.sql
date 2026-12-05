-- Запускайте после seed_catalog.sql и завершения регистрации обоих тестовых аккаунтов.
-- ID 1–6 зарезервированы. Запускайте до создания обычных бронирований.
begin;
lock table public.bookings in share row exclusive mode;

do $$
declare
    v_demo uuid;
    v_test uuid;
    v_today timestamp := (now() at time zone 'Europe/Moscow')::date + time '08:00';
begin
    select p.id into v_demo from public.profiles p join auth.users u on u.id = p.id
        where lower(u.email) = 'demo@mail.ru';
    select p.id into v_test from public.profiles p join auth.users u on u.id = p.id
        where lower(u.email) = 'test@mail.ru';

    if v_demo is null or v_test is null then
        raise exception 'Both demo@mail.ru and test@mail.ru need completed profiles';
    end if;
    if (select count(*) from public.cars where id in (1, 3, 4) and status = 'PUBLISHED') <> 3 then
        raise exception 'Seed the catalog first';
    end if;
    if exists (select 1 from public.bookings where id between 1 and 6 and
        (user_id <> case when id <= 3 then v_demo else v_test end
         or car_id <> case (id - 1) % 3 when 0 then 1 when 1 then 3 else 4 end)) then
        raise exception 'Reserved demo IDs already used by other bookings';
    end if;

    insert into public.bookings (id, user_id, car_id, start_at, end_at, driver_name,
        license_number, price_per_day, insurance_per_day, deposit, total_price, status, cancelled_at)
    overriding system value
    select s.id, p.id, c.id,
        (v_today + s.start_days * interval '1 day') at time zone 'Europe/Moscow',
        (v_today + s.end_days * interval '1 day') at time zone 'Europe/Moscow',
        p.first_name || ' ' || p.last_name, p.license_number, c.price_per_day, 300, 15000,
        (s.end_days - s.start_days)::bigint * (c.price_per_day::bigint + 300), s.status,
        case when s.status = 'CANCELLED' then (v_today - interval '4 days') at time zone 'Europe/Moscow' end
    from (values
        (1, v_demo, 1, 2, 5, 'ACTIVE'),
        (2, v_demo, 3, -9, -6, 'COMPLETED'),
        (3, v_demo, 4, -3, 1, 'CANCELLED'),
        (4, v_test, 1, 2, 5, 'ACTIVE'),
        (5, v_test, 3, -9, -6, 'COMPLETED'),
        (6, v_test, 4, -3, 1, 'CANCELLED')
    ) as s(id, owner, car_id, start_days, end_days, status)
    join public.profiles p on p.id = s.owner
    join public.cars c on c.id = s.car_id
    on conflict (id) do nothing;

    perform setval(pg_get_serial_sequence('public.bookings', 'id'),
        greatest((select max(id) from public.bookings), (select last_value from public.bookings_id_seq)), true);
end;
$$;
commit;
