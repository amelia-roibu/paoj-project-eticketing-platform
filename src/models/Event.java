package models;

import java.time.LocalDate;
import java.time.LocalTime;

public abstract class Event implements Comparable<Event> {
    private String id;
    private String nume;
    private LocalDate data;
    private LocalTime ora;
    private Double pretDeBaza;
    private Location locatie;

    public Event(String id, String nume, LocalDate data, LocalTime ora, Double pretDeBaza, Location locatie) {
        this.id = id;
        this.nume = nume;
        this.data = data;
        this.ora = ora;
        this.pretDeBaza = pretDeBaza;
        this.locatie = locatie;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getOra() {
        return ora;
    }

    public void setOra(LocalTime ora) {
        this.ora = ora;
    }

    public Double getPretDeBaza() {
        return pretDeBaza;
    }

    public void setPretDeBaza(Double pretDeBaza) {
        this.pretDeBaza = pretDeBaza;
    }

    public Location getLocatie() {
        return locatie;
    }

    public void setLocatie(Location locatie) {
        this.locatie = locatie;
    }

    @Override
    public int compareTo(Event o) {
        if (this.data.compareTo(o.getData()) == 0)
            return this.ora.compareTo(o.getOra());
        return this.data.compareTo(o.getData());
    }

    @Override
    public String toString() {
        return "Event{" +
                "id='" + id + '\'' +
                ", nume='" + nume + '\'' +
                ", data=" + data +
                ", ora=" + ora +
                ", pretDeBaza=" + pretDeBaza +
                ", locatie=" + locatie +
                '}';
    }
}
