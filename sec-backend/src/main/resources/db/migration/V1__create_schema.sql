CREATE TABLE sport (
                       id BIGSERIAL PRIMARY KEY,
                       code VARCHAR(80) NOT NULL UNIQUE,
                       name VARCHAR(120) NOT NULL UNIQUE
);

CREATE TABLE competition (
                             id BIGSERIAL PRIMARY KEY,
                             _sport_id BIGINT NOT NULL,
                             business_key VARCHAR(120) NOT NULL UNIQUE,
                             name VARCHAR(160) NOT NULL,
                             competition_type VARCHAR(30) NOT NULL,
                             scope VARCHAR(20) NOT NULL,
                             country_code VARCHAR(3),
                             level INTEGER,
                             origin_competition_id VARCHAR(120),
                             CONSTRAINT fk_competition_sport FOREIGN KEY (_sport_id) REFERENCES sport (id),
                             CONSTRAINT chk_competition_type CHECK (
                                 competition_type IN ('LEAGUE', 'CUP', 'TOURNAMENT')
                                 ),
                             CONSTRAINT chk_scope CHECK (
                                 scope IN ('DOMESTIC', 'INTERNATIONAL')
                                 )
);

CREATE TABLE season (
                        id BIGSERIAL PRIMARY KEY,
                        _competition_id BIGINT NOT NULL,
                        name VARCHAR(40) NOT NULL,
                        year_start INTEGER NOT NULL,
                        year_end INTEGER,
                        start_date DATE,
                        end_date DATE,
                        is_current BOOLEAN NOT NULL DEFAULT FALSE,
                        CONSTRAINT fk_season_competition FOREIGN KEY (_competition_id) REFERENCES competition (id),
                        CONSTRAINT uq_season_competition_name UNIQUE (_competition_id, name),
                        CONSTRAINT uq_season_id_competition UNIQUE (id, _competition_id)
);

CREATE TABLE stage (
                       id BIGSERIAL PRIMARY KEY,
                       _season_id BIGINT NOT NULL,
                       name VARCHAR(120) NOT NULL,
                       external_id VARCHAR(120),
                       ordering INTEGER,
                       CONSTRAINT fk_stage_season FOREIGN KEY (_season_id) REFERENCES season (id),
                       CONSTRAINT uq_stage_season_name UNIQUE (_season_id, name),
                       CONSTRAINT uq_stage_season_external_id UNIQUE (_season_id, external_id)
);

CREATE TABLE team (
                      id BIGSERIAL PRIMARY KEY,
                      name VARCHAR(160) NOT NULL UNIQUE,
                      official_name VARCHAR(200),
                      slug VARCHAR(160) UNIQUE,
                      short_name VARCHAR(40),
                      country_code VARCHAR(3)
);

CREATE TABLE venue (
                       id BIGSERIAL PRIMARY KEY,
                       name VARCHAR(160) NOT NULL,
                       city VARCHAR(120) NOT NULL,
                       country_code VARCHAR(3) NOT NULL,
                       timezone VARCHAR(60) NOT NULL,
                       CONSTRAINT uq_venue_name_city_country UNIQUE (name, city, country_code)
);

CREATE TABLE event (
                       id BIGSERIAL PRIMARY KEY,
                       _competition_id BIGINT NOT NULL,
                       _season_id BIGINT NOT NULL,
                       _stage_id BIGINT,
                       _home_team_id BIGINT,
                       _away_team_id BIGINT,
                       _venue_id BIGINT,
                       status VARCHAR(20) NOT NULL,
                       start_time_utc TIMESTAMP NOT NULL,
                       date_venue DATE NOT NULL,
                       time_venue_utc TIME NOT NULL,
                       time_venue_local TIME,
                       home_score INTEGER,
                       away_score INTEGER,
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       CONSTRAINT fk_event_competition FOREIGN KEY (_competition_id) REFERENCES competition (id),
                       CONSTRAINT fk_event_stage FOREIGN KEY (_stage_id) REFERENCES stage (id),
                       CONSTRAINT fk_event_home_team FOREIGN KEY (_home_team_id) REFERENCES team (id),
                       CONSTRAINT fk_event_away_team FOREIGN KEY (_away_team_id) REFERENCES team (id),
                       CONSTRAINT fk_event_venue FOREIGN KEY (_venue_id) REFERENCES venue (id),
                       CONSTRAINT fk_event_season_competition
                           FOREIGN KEY (_season_id, _competition_id)
                               REFERENCES season (id, _competition_id),
                       CONSTRAINT chk_event_status CHECK (
                           status IN ('SCHEDULED', 'LIVE', 'FINISHED', 'POSTPONED', 'CANCELLED')
                           ),
                       CONSTRAINT chk_event_teams CHECK (
                           _home_team_id IS NULL OR _away_team_id IS NULL OR _home_team_id <> _away_team_id
                           )
);

CREATE INDEX idx_event_start_time_utc ON event (start_time_utc);
CREATE INDEX idx_event_date_venue ON event (date_venue);
CREATE INDEX idx_event_competition ON event (_competition_id);
CREATE INDEX idx_event_competition_season_date ON event (_competition_id, _season_id, date_venue);
CREATE INDEX idx_event_stage ON event (_stage_id);
CREATE INDEX idx_event_season ON event (_season_id);
CREATE INDEX idx_competition_sport ON competition (_sport_id);
CREATE INDEX idx_competition_country ON competition (country_code);
CREATE INDEX idx_season_competition ON season (_competition_id);
CREATE INDEX idx_stage_season ON stage (_season_id);
