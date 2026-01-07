package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Emprunt {

    private int idEmprunt;
    private int membreId;
    private int livreId;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrevue;
    private LocalDate dateRetourEffective;

    public static final double PENALITE_PAR_JOUR = 100.0;

    public Emprunt(int idEmprunt, int membreId, int livreId, LocalDate dateEmprunt,
                   LocalDate dateRetourPrevue) {
        this.idEmprunt = idEmprunt;
        this.membreId = membreId;
        this.livreId = livreId;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourPrevue = dateRetourPrevue;
    }

    public int getIdEmprunt() {
        return idEmprunt;
    }

    public int getMembreId() {
        return membreId;
    }

    public int getLivreId() {
        return livreId;
    }

    public LocalDate getDateEmprunt() {
        return dateEmprunt;
    }

    public LocalDate getDateRetourPrevue() {
        return dateRetourPrevue;
    }

    public LocalDate getDateRetourEffective() {
        return dateRetourEffective;
    }

    public void setDateRetourEffective(LocalDate dateRetourEffective) {
        this.dateRetourEffective = dateRetourEffective;
    }

    /**
     * Vérifie si le livre est en retard(retourné après la date prévue ou pas encore retourné alors
     * que la date est passée).
     */
    public boolean estEnRetard(){
        if(dateRetourEffective != null){
            return dateRetourEffective.isAfter(dateRetourPrevue);
        } else{
            return LocalDate.now().isAfter(dateRetourPrevue);
        }
    }

    /**
     * Calcule la pénalité en FCFA selon le nombre de jours de retard.
     * @return montant de la pénalité (0 si pas de retard)
     */

    public double calculerPenalite(){
        if(!estEnRetard()){
            return 0.0;
        }
        LocalDate dateFin = (dateRetourEffective != null) ? dateRetourEffective : LocalDate.now();
        long joursRetard = ChronoUnit.DAYS.between(dateRetourPrevue, dateFin);
        return joursRetard * PENALITE_PAR_JOUR;
    }

    @Override
    public String toString(){
        return "Emprunt{" +
                "idEmprunt=" + idEmprunt +
                ", membreId=" + membreId +
                ", livreId=" + livreId +
                ", dateEmprunt=" + dateEmprunt +
                ", dateRetourPrevue=" + dateRetourPrevue +
                ", dateRetourEffective=" + dateRetourEffective +
                ", pénalité=" + calculerPenalite() + " FCFA" +
                '}';
    }
}
