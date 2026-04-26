package models;

import java.time.LocalDate;
import java.time.LocalTime;

public class Concert extends Event{
    private String artist;
    private String genMuzical;

    public Concert(String id, String nume, LocalDate data, LocalTime ora, Double pretDeBaza, Location locatie, String artist, String genMuzical) {
        super(id, nume, data, ora, pretDeBaza, locatie);
        this.artist = artist;
        this.genMuzical = genMuzical;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getGenMuzical() {
        return genMuzical;
    }

    public void setGenMuzical(String genMuzical) {
        this.genMuzical = genMuzical;
    }
}
