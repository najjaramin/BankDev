public class Client {
    private int id;
    private String nom;
    private int banqueId;

    public Client(int id, String nom, int banqueId) {
        this.id = id;
        this.nom = nom;
        this.banqueId = banqueId;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public int getBanqueId() {
        return banqueId;
    }

    @Override
    public String toString() {
        return "Client{id=" + id + ", nom='" + nom + "', banqueId=" + banqueId + "}";
    }
}
