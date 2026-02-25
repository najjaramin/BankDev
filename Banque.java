public class Banque {
    private int id;
    private String nom;

    public Banque(int id, String nom) {
        this.id = id;
        this.nom = nom;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    @Override
    public String toString() {
        return "Banque{id=" + id + ", nom='" + nom + "'}";
    }
}
