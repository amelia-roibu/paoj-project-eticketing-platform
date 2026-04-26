package models;

import enums.MovieType;

import java.time.LocalDate;
import java.time.LocalTime;

public class Movie extends Event{
    private int durataMinute;
    private MovieType tipProiectie;

    public Movie(String id, String nume, LocalDate data, LocalTime ora, Double pretDeBaza, Location locatie, int durataMinute, MovieType tipProiectie) {
        super(id, nume, data, ora, pretDeBaza, locatie);
        this.durataMinute = durataMinute;
        this.tipProiectie = tipProiectie;
    }

    public int getDurataMinute() {
        return durataMinute;
    }

    public void setDurataMinute(int durataMinute) {
        this.durataMinute = durataMinute;
    }

    public MovieType getTipProiectie() {
        return tipProiectie;
    }

    public void setTipProiectie(MovieType tipProiectie) {
        this.tipProiectie = tipProiectie;
    }
}
