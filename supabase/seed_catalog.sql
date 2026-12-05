-- Перед запуском загрузите JPEG в приватный бакет car-photos: <UUID demo>/1/photo_0.jpg
-- и <UUID demo>/2/photo_0.jpg. Существующие автомобили не изменяются.
begin;

do $$
declare
    v_owner uuid;
begin
    select u.id into v_owner from auth.users u
    join public.profiles p on p.id = u.id
    where lower(u.email) = 'demo@mail.ru';

    if v_owner is null then
        raise exception 'Register demo@mail.ru and finish its profile first';
    end if;

    if not exists (select 1 from storage.objects where bucket_id = 'car-photos'
        and name = v_owner::text || '/1/photo_0.jpg')
        or not exists (select 1 from storage.objects where bucket_id = 'car-photos'
        and name = v_owner::text || '/2/photo_0.jpg') then
        raise exception 'Upload both initial car photos first';
    end if;

    if exists (select 1 from public.cars where id between 1 and 6) then
        raise exception 'Seed already applied or car IDs 1-6 are occupied; no data was changed';
    end if;

    insert into public.cars (id, owner_id, brand, model, price_per_day, transmission,
        fuel_type, address, description, status)
    values
        (1, v_owner, 'Mercedes-Benz', 'S 500 Sedan', 2500, 'A/T', 'Бензин', 'Авиамоторная ул., 8, стр. 2', 'Комфортный седан представительского класса с автоматической коробкой передач.', 'PUBLISHED'),
        (2, v_owner, 'Tesla', 'Model 3 2019', 2500, 'A/T', 'Электро', 'Авиамоторная ул., 8, стр. 2', 'Tesla Model 3 оснащена электрическим двигателем, который обеспечивает 460 лошадиных сил. Полный привод', 'PUBLISHED'),
        (3, v_owner, 'BMW', '3 Series', 3200, 'A/T', 'Бензин', 'Лефортовский Вал, 5', 'Динамичный седан с комфортным салоном.', 'PUBLISHED'),
        (4, v_owner, 'Audi', 'A4', 2800, 'A/T', 'Бензин', 'Красноказарменная ул., 13', 'Удобный автомобиль для городских и загородных поездок.', 'PUBLISHED'),
        (5, v_owner, 'Toyota', 'Camry', 2300, 'A/T', 'Гибрид', 'Авиамоторная ул., 8, стр. 2', 'Просторный седан для повседневных поездок.', 'PUBLISHED'),
        (6, v_owner, 'BMW', 'X5', 5200, 'A/T', 'Дизель', 'Лефортовский Вал, 5', 'Просторный кроссовер для длительных поездок.', 'PUBLISHED');

    insert into public.car_photos (car_id, storage_path, position)
    values (1, v_owner::text || '/1/photo_0.jpg', 0),
           (2, v_owner::text || '/2/photo_0.jpg', 0);

    -- Явно заданные ID не сдвигают счётчик identity автоматически.
    perform setval('public.cars_id_seq', greatest((select max(id) from public.cars),
        (select last_value from public.cars_id_seq)), true);
end;
$$;

commit;
