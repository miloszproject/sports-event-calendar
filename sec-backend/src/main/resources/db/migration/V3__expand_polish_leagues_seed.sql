INSERT INTO team (name, official_name, slug, short_name, country_code) VALUES
    ('Lech Poznan', 'KKS Lech Poznan', 'lech-poznan', 'LPO', 'POL'),
    ('Legia Warszawa', 'Legia Warszawa SA', 'legia-warszawa', 'LEG', 'POL'),
    ('Rakow Czestochowa', 'RKS Rakow Czestochowa', 'rakow-czestochowa', 'RCZ', 'POL'),
    ('Jagiellonia Bialystok', 'Jagiellonia Bialystok SSA', 'jagiellonia-bialystok', 'JAG', 'POL'),
    ('Pogon Szczecin', 'MKS Pogon Szczecin', 'pogon-szczecin', 'POG', 'POL'),
    ('Gornik Zabrze', 'Gornik Zabrze SA', 'gornik-zabrze', 'GOR', 'POL'),
    ('Widzew Lodz', 'RTS Widzew Lodz', 'widzew-lodz', 'WID', 'POL'),
    ('Slask Wroclaw', 'WKS Slask Wroclaw', 'slask-wroclaw', 'SLA', 'POL'),
    ('Wisla Krakow', 'TS Wisla Krakow', 'wisla-krakow', 'WIS', 'POL'),
    ('Arka Gdynia', 'Arka Gdynia SA', 'arka-gdynia', 'ARK', 'POL'),
    ('Bruk-Bet Termalica', 'Bruk-Bet Termalica Nieciecza', 'bruk-bet-termalica', 'BBT', 'POL'),
    ('GKS Tychy', 'GKS Tychy SA', 'gks-tychy', 'TYC', 'POL'),
    ('Ruch Chorzow', 'Ruch Chorzow SA', 'ruch-chorzow', 'RCH', 'POL'),
    ('Miedz Legnica', 'Miedz Legnica SA', 'miedz-legnica', 'MIE', 'POL'),
    ('Znicz Pruszkow', 'MKS Znicz Pruszkow', 'znicz-pruszkow', 'ZNI', 'POL'),
    ('Polonia Warszawa', 'KSP Polonia Warszawa', 'polonia-warszawa', 'POL', 'POL'),
    ('Wieczysta Krakow', 'KS Wieczysta Krakow', 'wieczysta-krakow', 'WKR', 'POL'),
    ('Hutnik Krakow', 'Hutnik Krakow', 'hutnik-krakow', 'HUT', 'POL'),
    ('KKS 1925 Kalisz', 'KKS 1925 Kalisz', 'kks-1925-kalisz', 'KKS', 'POL'),
    ('Olimpia Elblag', 'Olimpia Elblag', 'olimpia-elblag', 'OLI', 'POL'),
    ('Chojniczanka Chojnice', 'MKS Chojniczanka Chojnice', 'chojniczanka-chojnice', 'CHO', 'POL'),
    ('Resovia', 'CWKS Resovia', 'resovia', 'RES', 'POL'),
    ('Pogon Grodzisk Mazowiecki', 'Pogon Grodzisk Mazowiecki', 'pogon-grodzisk-mazowiecki', 'PGM', 'POL'),
    ('Rekord Bielsko-Biala', 'BTS Rekord Bielsko-Biala', 'rekord-bielsko-biala', 'RBB', 'POL')
ON CONFLICT (name) DO NOTHING;

INSERT INTO venue (name, city, country_code, timezone) VALUES
    ('Enea Stadion', 'Poznan', 'POL', 'Europe/Warsaw'),
    ('Stadion Wojska Polskiego', 'Warszawa', 'POL', 'Europe/Warsaw'),
    ('Miejski Stadion Pilkarski Rakow', 'Czestochowa', 'POL', 'Europe/Warsaw'),
    ('Chorten Arena', 'Bialystok', 'POL', 'Europe/Warsaw'),
    ('Stadion Miejski Szczecin', 'Szczecin', 'POL', 'Europe/Warsaw'),
    ('Arena Zabrze', 'Zabrze', 'POL', 'Europe/Warsaw'),
    ('Stadion Widzewa', 'Lodz', 'POL', 'Europe/Warsaw'),
    ('Tarczynski Arena', 'Wroclaw', 'POL', 'Europe/Warsaw'),
    ('Stadion Henryka Reymana', 'Krakow', 'POL', 'Europe/Warsaw'),
    ('Stadion Miejski Gdynia', 'Gdynia', 'POL', 'Europe/Warsaw'),
    ('Stadion w Niecieczy', 'Nieciecza', 'POL', 'Europe/Warsaw'),
    ('Stadion Miejski Tychy', 'Tychy', 'POL', 'Europe/Warsaw'),
    ('Stadion Slaski', 'Chorzow', 'POL', 'Europe/Warsaw'),
    ('Stadion Orla Bialego', 'Legnica', 'POL', 'Europe/Warsaw'),
    ('Stadion Znicza', 'Pruszkow', 'POL', 'Europe/Warsaw'),
    ('Stadion Polonii', 'Warszawa', 'POL', 'Europe/Warsaw'),
    ('Stadion Wieczystej', 'Krakow', 'POL', 'Europe/Warsaw'),
    ('Suche Stawy', 'Krakow', 'POL', 'Europe/Warsaw'),
    ('Stadion KKS Kalisz', 'Kalisz', 'POL', 'Europe/Warsaw'),
    ('Stadion Olimpii', 'Elblag', 'POL', 'Europe/Warsaw'),
    ('Stadion Chojniczanki', 'Chojnice', 'POL', 'Europe/Warsaw'),
    ('Stadion Miejski Resovii', 'Rzeszow', 'POL', 'Europe/Warsaw'),
    ('Stadion Pogoni Grodzisk', 'Grodzisk Mazowiecki', 'POL', 'Europe/Warsaw'),
    ('Stadion Rekordu', 'Bielsko-Biala', 'POL', 'Europe/Warsaw')
ON CONFLICT (name, city, country_code) DO NOTHING;

DO $$
DECLARE
    competition_id BIGINT;
    season_year INTEGER;
    season_name TEXT;
    season_id BIGINT;
BEGIN
    FOREACH competition_id IN ARRAY ARRAY[1::BIGINT, 2::BIGINT, 30::BIGINT]
    LOOP
        FOR season_year IN 2025..2030
        LOOP
            season_name := season_year::TEXT || '/' || (season_year + 1)::TEXT;

            INSERT INTO season (
                _competition_id,
                name,
                year_start,
                year_end,
                start_date,
                end_date,
                is_current
            )
            SELECT
                competition_id,
                season_name,
                season_year,
                season_year + 1,
                make_date(season_year, 7, 1),
                make_date(season_year + 1, 6, 30),
                season_year = 2025
            WHERE NOT EXISTS (
                SELECT 1
                FROM season s
                WHERE s._competition_id = competition_id
                  AND s.name = season_name
            );

            SELECT s.id
            INTO season_id
            FROM season s
            WHERE s._competition_id = competition_id
              AND s.name = season_name;

            INSERT INTO stage (_season_id, name, external_id, ordering)
            SELECT season_id, 'Regular Season', 'REGULAR_SEASON', 1
            WHERE NOT EXISTS (
                SELECT 1
                FROM stage st
                WHERE st._season_id = season_id
                  AND st.name = 'Regular Season'
            );
        END LOOP;
    END LOOP;
END $$;

DO $$
DECLARE
    seed_date DATE;
    base_date CONSTANT DATE := DATE '2026-03-21';
    end_date CONSTANT DATE := DATE '2030-12-31';
    day_offset INTEGER;
    missing_events INTEGER;
    slot_index INTEGER;
    competition_id BIGINT;
    season_year INTEGER;
    season_name TEXT;
    season_id BIGINT;
    stage_id BIGINT;
    home_team_name TEXT;
    away_team_name TEXT;
    venue_name TEXT;
    venue_city TEXT;
    home_team_id BIGINT;
    away_team_id BIGINT;
    venue_id BIGINT;
    start_time_utc TIME;
    time_venue_local TIME;
    ekstraklasa_teams TEXT[] := ARRAY[
        'Lech Poznan', 'Legia Warszawa', 'Rakow Czestochowa', 'Jagiellonia Bialystok',
        'Pogon Szczecin', 'Gornik Zabrze', 'Widzew Lodz', 'Slask Wroclaw'
    ];
    ekstraklasa_venues TEXT[] := ARRAY[
        'Enea Stadion', 'Stadion Wojska Polskiego', 'Miejski Stadion Pilkarski Rakow', 'Chorten Arena',
        'Stadion Miejski Szczecin', 'Arena Zabrze', 'Stadion Widzewa', 'Tarczynski Arena'
    ];
    ekstraklasa_cities TEXT[] := ARRAY[
        'Poznan', 'Warszawa', 'Czestochowa', 'Bialystok',
        'Szczecin', 'Zabrze', 'Lodz', 'Wroclaw'
    ];
    first_liga_teams TEXT[] := ARRAY[
        'Wisla Krakow', 'Arka Gdynia', 'Bruk-Bet Termalica', 'GKS Tychy',
        'Ruch Chorzow', 'Miedz Legnica', 'Znicz Pruszkow', 'Polonia Warszawa'
    ];
    first_liga_venues TEXT[] := ARRAY[
        'Stadion Henryka Reymana', 'Stadion Miejski Gdynia', 'Stadion w Niecieczy', 'Stadion Miejski Tychy',
        'Stadion Slaski', 'Stadion Orla Bialego', 'Stadion Znicza', 'Stadion Polonii'
    ];
    first_liga_cities TEXT[] := ARRAY[
        'Krakow', 'Gdynia', 'Nieciecza', 'Tychy',
        'Chorzow', 'Legnica', 'Pruszkow', 'Warszawa'
    ];
    second_liga_teams TEXT[] := ARRAY[
        'Wieczysta Krakow', 'Hutnik Krakow', 'KKS 1925 Kalisz', 'Olimpia Elblag',
        'Chojniczanka Chojnice', 'Resovia', 'Pogon Grodzisk Mazowiecki', 'Rekord Bielsko-Biala'
    ];
    second_liga_venues TEXT[] := ARRAY[
        'Stadion Wieczystej', 'Suche Stawy', 'Stadion KKS Kalisz', 'Stadion Olimpii',
        'Stadion Chojniczanki', 'Stadion Miejski Resovii', 'Stadion Pogoni Grodzisk', 'Stadion Rekordu'
    ];
    second_liga_cities TEXT[] := ARRAY[
        'Krakow', 'Krakow', 'Kalisz', 'Elblag',
        'Chojnice', 'Rzeszow', 'Grodzisk Mazowiecki', 'Bielsko-Biala'
    ];
BEGIN
    seed_date := base_date;

    WHILE seed_date <= end_date LOOP
        day_offset := seed_date - base_date;

        SELECT GREATEST(0, 4 - COUNT(*))
        INTO missing_events
        FROM event e
        WHERE e.date_venue = seed_date;

        FOR slot_index IN 1..missing_events LOOP
            IF slot_index = 1 THEN
                competition_id := 1;
                start_time_utc := TIME '11:30:00';
                time_venue_local := TIME '12:30:00';
                home_team_name := ekstraklasa_teams[(day_offset % 8) + 1];
                away_team_name := ekstraklasa_teams[((day_offset + 3) % 8) + 1];
                venue_name := ekstraklasa_venues[(day_offset % 8) + 1];
                venue_city := ekstraklasa_cities[(day_offset % 8) + 1];
            ELSIF slot_index = 2 THEN
                competition_id := 2;
                start_time_utc := TIME '14:00:00';
                time_venue_local := TIME '15:00:00';
                home_team_name := first_liga_teams[((day_offset + 1) % 8) + 1];
                away_team_name := first_liga_teams[((day_offset + 5) % 8) + 1];
                venue_name := first_liga_venues[((day_offset + 1) % 8) + 1];
                venue_city := first_liga_cities[((day_offset + 1) % 8) + 1];
            ELSIF slot_index = 3 THEN
                competition_id := 30;
                start_time_utc := TIME '16:30:00';
                time_venue_local := TIME '17:30:00';
                home_team_name := second_liga_teams[((day_offset + 2) % 8) + 1];
                away_team_name := second_liga_teams[((day_offset + 6) % 8) + 1];
                venue_name := second_liga_venues[((day_offset + 2) % 8) + 1];
                venue_city := second_liga_cities[((day_offset + 2) % 8) + 1];
            ELSE
                competition_id := 30;
                start_time_utc := TIME '19:00:00';
                time_venue_local := TIME '20:00:00';
                home_team_name := second_liga_teams[((day_offset + 4) % 8) + 1];
                away_team_name := second_liga_teams[(day_offset % 8) + 1];
                venue_name := second_liga_venues[((day_offset + 4) % 8) + 1];
                venue_city := second_liga_cities[((day_offset + 4) % 8) + 1];
            END IF;

            season_year := EXTRACT(YEAR FROM seed_date);
            IF EXTRACT(MONTH FROM seed_date) < 7 THEN
                season_year := season_year - 1;
            END IF;
            season_name := season_year::TEXT || '/' || (season_year + 1)::TEXT;

            SELECT s.id
            INTO season_id
            FROM season s
            WHERE s._competition_id = competition_id
              AND s.name = season_name;

            SELECT st.id
            INTO stage_id
            FROM stage st
            WHERE st._season_id = season_id
              AND st.name = 'Regular Season';

            SELECT t.id INTO home_team_id FROM team t WHERE t.name = home_team_name;
            SELECT t.id INTO away_team_id FROM team t WHERE t.name = away_team_name;
            SELECT v.id
            INTO venue_id
            FROM venue v
            WHERE v.name = venue_name
              AND v.city = venue_city
              AND v.country_code = 'POL';

            INSERT INTO event (
                _competition_id,
                _season_id,
                _stage_id,
                _home_team_id,
                _away_team_id,
                _venue_id,
                status,
                start_time_utc,
                date_venue,
                time_venue_utc,
                time_venue_local,
                home_score,
                away_score
            ) VALUES (
                competition_id,
                season_id,
                stage_id,
                home_team_id,
                away_team_id,
                venue_id,
                'SCHEDULED',
                seed_date + start_time_utc,
                seed_date,
                start_time_utc,
                time_venue_local,
                NULL,
                NULL
            );
        END LOOP;

        seed_date := seed_date + 1;
    END LOOP;
END $$;
