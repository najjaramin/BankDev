public class Compte implements Comparable<Compte> {
    private int id;
    private String proprietaire;
    private double solde;

    public Compte(int id, String proprietaire, double solde) {
        this.id = id;
        this.proprietaire = proprietaire;
        this.solde = solde;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getProprietaire() {
        return proprietaire;
    }

    public double getSolde() {
        return solde;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setProprietaire(String proprietaire) {
        this.proprietaire = proprietaire;
    }

    public void setSolde(double solde) {
        this.solde = solde;
    }

    // Ajouter un montant au solde
    public void deposer(double montant) throws MontantNonValideException {
        if (montant <= 0) {
            throw new MontantNonValideException("Le montant du depot doit être positif: " + montant);
        }
        this.solde += montant;
    }

    // Retirer un montant du solde
    public void retirer(double montant) throws MontantNonValideException {
        if (montant <= 0) {
            throw new MontantNonValideException("Le montant du retrait doit être positif: " + montant);
        }
        if (montant > this.solde) {
            throw new MontantNonValideException("Fonds insuffisants pour retirer: " + montant);
        }
        this.solde -= montant;
    }

    @Override
    public String toString() {
        return "Compte{id=" + id + ", proprietaire='" + proprietaire + "', solde=" + solde + "}";
    }

    @Override
    public int compareTo(Compte other) {
        return Double.compare(this.solde, other.solde);
    }
}
