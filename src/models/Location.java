package models;

import java.util.Arrays;

public class Location {
    private String id;
    private String nume;
    private String adresa;
    private boolean[][] seats;

    public Location(String id, String nume, String adresa, int nrRanduri, int nrColoane) {
        this.id = id;
        this.nume = nume;
        this.adresa = adresa;
        this.seats = new boolean[nrRanduri][nrColoane];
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

    public String getAdresa() {
        return adresa;
    }

    public void setAdresa(String adresa) {
        this.adresa = adresa;
    }

    public boolean[][] getSeats() {
        return seats;
    }

    public void setSeats(boolean[][] seats) {
        this.seats = seats;
    }

    @Override
    public String toString() {
        return "Location{" +
                "id='" + id + '\'' +
                ", nume='" + nume + '\'' +
                ", adresa='" + adresa + '\'' +
                ", seats=" + Arrays.toString(seats) +
                '}';
    }
}
