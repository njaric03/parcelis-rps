-- Izmišljeni podaci za demonstraciju. Baza je prazna, pa redovi dobijaju id 1, 2, 3 … po redosledu upisa.
INSERT INTO location (name, area, price, truck_access, latitude, longitude, note) VALUES
    ('Severna industrijska zona',       6200, 285000, 'YES',     45.2847, 19.8136, 'Ravno zemljište, ulaz sa servisne saobraćajnice.'),
    ('Kać, radna zona uz državni put',  5000, 300000, 'YES',     45.2970, 19.9420, 'Ulaz u radnu zonu, uz postojeću halu suseda.'),
    ('Rumenački put, kod nadvožnjaka',  5800, 260000, 'UNKNOWN', 45.2780, 19.7720, 'Ulaz se sa puta ne vidi jasno.'),
    ('Rimski šančevi, uz kanal',        8400, 340000, 'YES',     45.3220, 19.8460, 'Pristupni put širine 7 m.'),
    ('Veternik, iza stambenog bloka',   6900, 240000, 'NO',      45.2510, 19.7620, 'Prilazna ulica široka 4 m.'),
    ('Čenej, uz stari put za Bečej',   12000, 210000, 'UNKNOWN', 45.3690, 19.8120, 'Bez priključaka.'),
    ('Futog, plac uz prugu',            3200, NULL,   'UNKNOWN', 45.2430, 19.7060, 'Vlasnik još nije rekao cenu.');

INSERT INTO case_file (name, client, min_area, max_price, truck_access_required, note, status, analyst_username, analyst_name) VALUES
    ('Skladišna hala sa dvorištem, Novi Sad', 'Panonska skladišta d.o.o.', 5000, 300000, true,
     'Važna je blizina auto-puta i obilaznice.', 'IN_PREPARATION', 'analiticar', 'Ana Petrović'),
    ('Distributivni centar za dostavu', 'Bačka distribucija d.o.o.', 4000, 250000, false,
     'Dostavna vozila do 3,5 t.', 'IN_REVIEW', 'analiticar', 'Ana Petrović');

INSERT INTO candidate (case_file_id, location_id) VALUES (1, 1), (1, 2), (1, 3), (1, 4);

-- Drugi predmet je već na pregledu, pa njegovi kandidati imaju prepisane podatke.
INSERT INTO candidate (case_file_id, location_id, copied_area, copied_price, copied_truck_access) VALUES
    (2, 3, 5800, 260000, 'UNKNOWN'),
    (2, 5, 6900, 240000, 'NO'),
    (2, 7, 3200, NULL,   'UNKNOWN');

INSERT INTO status_change (case_file_id, new_status, changed_by, changed_at) VALUES
    (2, 'IN_REVIEW', 'Ana Petrović', '2026-12-12 10:30:00+01');
