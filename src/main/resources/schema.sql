
CREATE TABLE IF NOT EXISTS user_entity (
    uuid UUID PRIMARY KEY,
    login TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS game_entity (
    uuid UUID PRIMARY KEY,
    board TEXT NOT NULL,
    with_bot BOOLEAN NOT NULL,
    first_user UUID REFERENCES user_entity(uuid),
    second_user UUID REFERENCES user_entity(uuid),
    state VARCHAR(50) NOT NULL,
    creation_date VARCHAR(10) NOT NULL
);
