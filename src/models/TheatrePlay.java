package models;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class TheatrePlay extends Event{
    private String regizor;
    private List<String> actori;

    public TheatrePlay(String id, String nume, LocalDate data, LocalTime ora, Double pretDeBaza, Location locatie, String regizor, List<String> actori) {
        super(id, nume, data, ora, pretDeBaza, locatie);
        this.regizor = regizor;
        this.actori = actori;
    }

    public String getRegizor() {
        return regizor;
    }

    public void setRegizor(String regizor) {
        this.regizor = regizor;
    }

    public List<String> getActori() {
        return actori;
    }

    public void setActori(List<String> actori) {
        this.actori = actori;
    }
}
