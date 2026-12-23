CREATE TABLE users (
    id            SERIAL PRIMARY KEY,
    username      TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL
);

CREATE TABLE human_beings (
    id                 SERIAL PRIMARY KEY,
    name               TEXT NOT NULL,
    x                  INTEGER NOT NULL,
    y                  INTEGER NOT NULL,
    creation_date      DATE NOT NULL,
    real_hero          BOOLEAN NOT NULL,
    has_toothpick      BOOLEAN,
    impact_speed       DOUBLE PRECISION NOT NULL,
    soundtrack_name    TEXT NOT NULL,
    minutes_of_waiting INTEGER,
    mood               TEXT NOT NULL,
    car_name           TEXT,
    car_cool           BOOLEAN,
    owner_id           INTEGER NOT NULL REFERENCES users (id)
);
