CREATE DATABASE IF NOT EXISTS eticketing_db;
USE eticketing_db;

CREATE TABLE IF NOT EXISTS locations (
    id VARCHAR(255) PRIMARY KEY,
    nume VARCHAR(255) NOT NULL,
    adresa VARCHAR(255) NOT NULL,
    nr_randuri INT NOT NULL,
    nr_coloane INT NOT NULL
    );

CREATE TABLE IF NOT EXISTS clients (
    id VARCHAR(255) PRIMARY KEY,
    nume VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    fonduri_disponibile DOUBLE NOT NULL
    );

CREATE TABLE IF NOT EXISTS concerts (
    id VARCHAR(255) PRIMARY KEY,
    nume VARCHAR(255) NOT NULL,
    data_ev DATE NOT NULL,
    ora_ev TIME NOT NULL,
    pret_de_baza DOUBLE NOT NULL,
    artist VARCHAR(255) NOT NULL,
    gen_muzical VARCHAR(255) NOT NULL,
    location_id VARCHAR(255),
    FOREIGN KEY (location_id) REFERENCES locations(id) ON DELETE SET NULL
    );

CREATE TABLE IF NOT EXISTS movies (
    id VARCHAR(255) PRIMARY KEY,
    nume VARCHAR(255) NOT NULL,
    data_ev DATE NOT NULL,
    ora_ev TIME NOT NULL,
    pret_de_baza DOUBLE NOT NULL,
    durata_minute INT NOT NULL,
    tip_proiectie VARCHAR(50) NOT NULL,
    location_id VARCHAR(255),
    FOREIGN KEY (location_id) REFERENCES locations(id) ON DELETE SET NULL
    );

CREATE TABLE IF NOT EXISTS theatre_plays (
    id VARCHAR(255) PRIMARY KEY,
    nume VARCHAR(255) NOT NULL,
    data_ev DATE NOT NULL,
    ora_ev TIME NOT NULL,
    pret_de_baza DOUBLE NOT NULL,
    regizor VARCHAR(255) NOT NULL,
    actori TEXT NOT NULL,
    location_id VARCHAR(255),
    FOREIGN KEY (location_id) REFERENCES locations(id) ON DELETE SET NULL
    );

CREATE TABLE IF NOT EXISTS tickets (
    id VARCHAR(255) PRIMARY KEY,
    client_id VARCHAR(255) NOT NULL,
    event_id VARCHAR(255) NOT NULL,
    rand_scaun INT NOT NULL,
    loc_scaun INT NOT NULL,
    categorie VARCHAR(50) NOT NULL,
    pret DOUBLE NOT NULL,
    FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE
    );