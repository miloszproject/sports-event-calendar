INSERT INTO competition (
    _sport_id,
    business_key,
    name,
    competition_type,
    scope,
    country_code,
    level,
    origin_competition_id
)
SELECT
    s.id,
    data.business_key,
    data.name,
    'LEAGUE',
    'DOMESTIC',
    'ESP',
    data.level,
    data.origin_competition_id
FROM sport s
CROSS JOIN (
    VALUES
        ('football:segunda-division', 'Segunda Division', 2, 'SD-01'),
        ('football:primera-federacion', 'Primera Federacion', 3, 'PF-01')
) AS data(business_key, name, level, origin_competition_id)
WHERE s.code = 'football'
  AND NOT EXISTS (
      SELECT 1
      FROM competition c
      WHERE c.business_key = data.business_key
  );

INSERT INTO team (name, official_name, slug, short_name, country_code) VALUES
    ('Valencia', 'Valencia CF', 'valencia', 'VAL', 'ESP'),
    ('Athletic Bilbao', 'Athletic Club', 'athletic-bilbao', 'ATH', 'ESP'),
    ('Villarreal', 'Villarreal CF', 'villarreal', 'VIL', 'ESP'),
    ('Deportivo La Coruna', 'Real Club Deportivo La Coruna', 'deportivo-la-coruna', 'DEP', 'ESP'),
    ('Real Zaragoza', 'Real Zaragoza', 'real-zaragoza', 'RZG', 'ESP'),
    ('Sporting Gijon', 'Real Sporting de Gijon', 'sporting-gijon', 'SPG', 'ESP'),
    ('Cadiz', 'Cadiz CF', 'cadiz', 'CAD', 'ESP'),
    ('Malaga', 'Malaga CF', 'malaga', 'MLG', 'ESP'),
    ('Granada', 'Granada CF', 'granada', 'GRA', 'ESP'),
    ('Tenerife', 'CD Tenerife', 'tenerife', 'TEN', 'ESP'),
    ('Eibar', 'SD Eibar', 'eibar', 'EIB', 'ESP'),
    ('Real Murcia', 'Real Murcia CF', 'real-murcia', 'RMU', 'ESP'),
    ('Cultural Leonesa', 'Cultural y Deportiva Leonesa', 'cultural-leonesa', 'CUL', 'ESP'),
    ('Ponferradina', 'SD Ponferradina', 'ponferradina', 'PON', 'ESP'),
    ('Ibiza', 'UD Ibiza', 'ibiza', 'IBI', 'ESP'),
    ('Antequera', 'Antequera CF', 'antequera', 'ANT', 'ESP'),
    ('Ceuta', 'AD Ceuta FC', 'ceuta', 'CEU', 'ESP'),
    ('Nastic Tarragona', 'Gimnastic de Tarragona', 'nastic-tarragona', 'NAS', 'ESP'),
    ('Lugo', 'CD Lugo', 'lugo', 'LUG', 'ESP')
ON CONFLICT (name) DO NOTHING;

INSERT INTO venue (name, city, country_code, timezone) VALUES
    ('Ramon Sanchez-Pizjuan', 'Sevilla', 'ESP', 'Europe/Madrid'),
    ('Reale Arena', 'San Sebastian', 'ESP', 'Europe/Madrid'),
    ('Mestalla', 'Valencia', 'ESP', 'Europe/Madrid'),
    ('San Mames', 'Bilbao', 'ESP', 'Europe/Madrid'),
    ('Estadio de la Ceramica', 'Villarreal', 'ESP', 'Europe/Madrid'),
    ('Riazor', 'A Coruna', 'ESP', 'Europe/Madrid'),
    ('La Romareda', 'Zaragoza', 'ESP', 'Europe/Madrid'),
    ('El Molinon', 'Gijon', 'ESP', 'Europe/Madrid'),
    ('Nuevo Mirandilla', 'Cadiz', 'ESP', 'Europe/Madrid'),
    ('La Rosaleda', 'Malaga', 'ESP', 'Europe/Madrid'),
    ('Nuevo Los Carmenes', 'Granada', 'ESP', 'Europe/Madrid'),
    ('Heliodoro Rodriguez Lopez', 'Santa Cruz de Tenerife', 'ESP', 'Europe/Madrid'),
    ('Ipurua', 'Eibar', 'ESP', 'Europe/Madrid'),
    ('Enrique Roca', 'Murcia', 'ESP', 'Europe/Madrid'),
    ('Reino de Leon', 'Leon', 'ESP', 'Europe/Madrid'),
    ('El Toralin', 'Ponferrada', 'ESP', 'Europe/Madrid'),
    ('Can Misses', 'Ibiza', 'ESP', 'Europe/Madrid'),
    ('El Mauli', 'Antequera', 'ESP', 'Europe/Madrid'),
    ('Alfonso Murube', 'Ceuta', 'ESP', 'Europe/Madrid'),
    ('Nou Estadi Costa Daurada', 'Tarragona', 'ESP', 'Europe/Madrid'),
    ('Anxo Carro', 'Lugo', 'ESP', 'Europe/Madrid')
ON CONFLICT (name, city, country_code) DO NOTHING;

DO $$
DECLARE
    competition_key TEXT;
    competition_id BIGINT;
    season_year INTEGER;
    season_name TEXT;
    season_id BIGINT;
BEGIN
    FOREACH competition_key IN ARRAY ARRAY[
        'football:la-liga',
        'football:segunda-division',
        'football:primera-federacion'
    ]
    LOOP
        SELECT c.id
        INTO competition_id
        FROM competition c
        WHERE c.business_key = competition_key;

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
    slot_index INTEGER;
    competition_key TEXT;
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
    laliga_teams TEXT[] := ARRAY[
        'Real Madrid', 'Barcelona', 'Atletico Madrid', 'Sevilla',
        'Real Sociedad', 'Valencia', 'Athletic Bilbao', 'Villarreal'
    ];
    laliga_venues TEXT[] := ARRAY[
        'Santiago Bernabeu', 'Spotify Camp Nou', 'Metropolitano Stadium', 'Ramon Sanchez-Pizjuan',
        'Reale Arena', 'Mestalla', 'San Mames', 'Estadio de la Ceramica'
    ];
    laliga_cities TEXT[] := ARRAY[
        'Madrid', 'Barcelona', 'Madrid', 'Sevilla',
        'San Sebastian', 'Valencia', 'Bilbao', 'Villarreal'
    ];
    segunda_teams TEXT[] := ARRAY[
        'Deportivo La Coruna', 'Real Zaragoza', 'Sporting Gijon', 'Cadiz',
        'Malaga', 'Granada', 'Tenerife', 'Eibar'
    ];
    segunda_venues TEXT[] := ARRAY[
        'Riazor', 'La Romareda', 'El Molinon', 'Nuevo Mirandilla',
        'La Rosaleda', 'Nuevo Los Carmenes', 'Heliodoro Rodriguez Lopez', 'Ipurua'
    ];
    segunda_cities TEXT[] := ARRAY[
        'A Coruna', 'Zaragoza', 'Gijon', 'Cadiz',
        'Malaga', 'Granada', 'Santa Cruz de Tenerife', 'Eibar'
    ];
    primera_federacion_teams TEXT[] := ARRAY[
        'Real Murcia', 'Cultural Leonesa', 'Ponferradina', 'Ibiza',
        'Antequera', 'Ceuta', 'Nastic Tarragona', 'Lugo'
    ];
    primera_federacion_venues TEXT[] := ARRAY[
        'Enrique Roca', 'Reino de Leon', 'El Toralin', 'Can Misses',
        'El Mauli', 'Alfonso Murube', 'Nou Estadi Costa Daurada', 'Anxo Carro'
    ];
    primera_federacion_cities TEXT[] := ARRAY[
        'Murcia', 'Leon', 'Ponferrada', 'Ibiza',
        'Antequera', 'Ceuta', 'Tarragona', 'Lugo'
    ];
BEGIN
    seed_date := base_date;

    WHILE seed_date <= end_date LOOP
        day_offset := seed_date - base_date;

        FOR slot_index IN 1..3 LOOP
            IF slot_index = 1 THEN
                competition_key := 'football:primera-federacion';
                start_time_utc := TIME '14:00:00';
                time_venue_local := TIME '15:00:00';
                home_team_name := primera_federacion_teams[(day_offset % 8) + 1];
                away_team_name := primera_federacion_teams[((day_offset + 3) % 8) + 1];
                venue_name := primera_federacion_venues[(day_offset % 8) + 1];
                venue_city := primera_federacion_cities[(day_offset % 8) + 1];
            ELSIF slot_index = 2 THEN
                competition_key := 'football:segunda-division';
                start_time_utc := TIME '16:00:00';
                time_venue_local := TIME '17:00:00';
                home_team_name := segunda_teams[((day_offset + 1) % 8) + 1];
                away_team_name := segunda_teams[((day_offset + 5) % 8) + 1];
                venue_name := segunda_venues[((day_offset + 1) % 8) + 1];
                venue_city := segunda_cities[((day_offset + 1) % 8) + 1];
            ELSE
                competition_key := 'football:la-liga';
                start_time_utc := TIME '18:00:00';
                time_venue_local := TIME '19:00:00';
                home_team_name := laliga_teams[((day_offset + 2) % 8) + 1];
                away_team_name := laliga_teams[((day_offset + 6) % 8) + 1];
                venue_name := laliga_venues[((day_offset + 2) % 8) + 1];
                venue_city := laliga_cities[((day_offset + 2) % 8) + 1];
            END IF;

            SELECT c.id
            INTO competition_id
            FROM competition c
            WHERE c.business_key = competition_key;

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
              AND v.country_code = 'ESP';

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
