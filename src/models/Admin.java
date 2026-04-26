package models;

public class Admin extends User{
    private int nivelAcces;

    public Admin(String id, String nume, String email, int nivelAcces) {
        super(id, nume, email);
        this.nivelAcces = nivelAcces;
    }

    public int getNivelAcces() {
        return nivelAcces;
    }

    public void setNivelAcces(int nivelAcces) {
        this.nivelAcces = nivelAcces;
    }
}
