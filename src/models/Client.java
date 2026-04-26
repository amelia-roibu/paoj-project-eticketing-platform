package models;

public class Client extends User{
    private Double fonduriDisponibile;

    public Client(String id, String nume, String email, Double fonduriDisponibile) {
        super(id, nume, email);
        this.fonduriDisponibile = fonduriDisponibile;
    }

    public Double getFonduriDisponibile() {
        return fonduriDisponibile;
    }

    public void setFonduriDisponibile(Double fonduriDisponibile) {
        this.fonduriDisponibile = fonduriDisponibile;
    }
}
