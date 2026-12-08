CREATE TABLE apersonne (
    id  BIGINT       NOT NULL PRIMARY KEY,
    uid VARCHAR(255) UNIQUE
);

CREATE TABLE eleve (
    id  BIGINT      NOT NULL PRIMARY KEY,
    INE VARCHAR(11),
    CONSTRAINT fk_eleve_apersonne FOREIGN KEY (id) REFERENCES apersonne (id)
);

INSERT INTO apersonne (id, uid) VALUES (1, 'uid-6e');
INSERT INTO eleve (id, INE) VALUES (1, '1234567890A');
