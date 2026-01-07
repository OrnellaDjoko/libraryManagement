import dao.EmpruntDAO;
import dao.LivreDAO;
import dao.MembreDAO;
import model.Emprunt;
import model.Livre;
import model.Membre;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class BibliothequeApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static final LivreDAO livreDAO = new LivreDAO();
    private static final MembreDAO membreDAO = new MembreDAO();
    private static final EmpruntDAO empruntDAO = new EmpruntDAO();



    public static void main(String[] args) {

       try{
           System.out.println("Bienvenue dans le système de gestion de bibliothèque !");
           while (true){
               afficherMenu();
               int choix = scanner.nextInt();
               scanner.nextLine();

               switch (choix){
                   case 1 -> gestionLivres();
                   case 2 -> gestionMembres();
                   case 3 -> gestionEmprunts();
                   case 4 -> rechercheLivre();
                   case 5 -> afficherEmpruntsEnRetard();
                   case 0 -> {
                       System.out.println("Au revoir !");
                       return;
                   }
                   default -> System.out.println("Choix invalide.");
               }
           }
       } catch (Exception e) {
           System.err.println("Erreur critique : " + e.getMessage());
           e.printStackTrace();
       }
    }

    private static void afficherMenu(){
        System.out.println("\n=== MENU PRINCIPAL ===");
        System.out.println("1. Gestion des livres");
        System.out.println("2. Gestion des membres");
        System.out.println("3. Gestions des emprunts");
        System.out.println("4. Rechercher un livre");
        System.out.println("5. Afficher les emprunts en retard");
        System.out.println("0. Quitter");
        System.out.print("Votre choix : ");
    }

    private static void gestionLivres(){
        System.out.println("\n--- Gestion des livres ---");
        System.out.println("1. Ajouter un livre");
        System.out.println("2. Modifier un livre");
        System.out.println("3. Supprimer un livre");
        System.out.println("4. Afficher tous les livres");
        System.out.print("Choix : " );
        int choix = scanner.nextInt();
        scanner.nextLine();

        try{
            switch (choix) {
                case 1 -> {
                    System.out.print("Titre : "); String t = scanner.nextLine();
                    System.out.print("Auteur : "); String a = scanner.nextLine();
                    System.out.print("Catégorie : "); String c = scanner.nextLine();
                    System.out.print("Nombres d'exemplaires : "); int n = scanner.nextInt();
                    Livre nouveau = new Livre(0, t, a, c, n);
                    livreDAO.ajouterLivre(nouveau);
                    System.out.println("Livre ajouté avec ID : " + nouveau.getId());
                }
                case 2 -> {
                    System.out.println("ID du livre à modifier : "); int id = scanner.nextInt();
                    scanner.nextLine();
                    System.out.println("Nouveau titre : "); String t = scanner.nextLine();
                    System.out.print("Nouvel auteur : "); String a = scanner.nextLine();
                    System.out.print("Nouvelle catégorie : "); String c = scanner.nextLine();
                    System.out.print("Nouveau nombre : "); int n = scanner.nextInt();
                    Livre modif = new Livre(id, t, a, c, n);
                    livreDAO.modifierLivre(modif);
                    System.out.println("✅ Livre modifié.");
                }
                case 3 -> {
                    System.out.print("ID du livre à supprimer : ");
                    livreDAO.supprimerLivre(scanner.nextInt());
                    System.out.println("✅ Livre supprimé.");
                }
                case 4 -> {
                    List<Livre> livres = livreDAO.listerTousLesLivres();
                    if (livres.isEmpty()) {
                        System.out.println("Aucun livre enregistré.");
                    } else {
                        livres.forEach(Livre::afficherDetails);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

    }

    private static void gestionMembres(){
        System.out.println("\n--- Gestion des Membres ---");
        System.out.println("1. Inscrire un membre");
        System.out.println("2. Supprimer un membre");
        System.out.println("3. Rechercher par nom");
        System.out.println("4. Lister tous les membres");
        System.out.print("Choix : ");
        int choix = scanner.nextInt();
        scanner.nextLine();

        try{
            switch (choix){
                case 1 -> {
                    System.out.print("Nom : "); String n = scanner.nextLine();
                    System.out.print("Prénom : "); String p = scanner.nextLine();
                    System.out.print("Email : "); String e = scanner.nextLine();
                    System.out.print("Date d'adhésion (AAAA-MM-JJ) : "); String dateStr = scanner.nextLine();
                    LocalDate date = LocalDate.parse(dateStr);
                    Membre m = new Membre(0, n, p, e, date);
                    membreDAO.inscrireMembre(m);
                    System.out.println("Membre inscrit avec ID : " + m.getId());
                }
                case 2 -> {
                    System.out.print("ID du membre à supprimer : ");
                    membreDAO.supprimerMembre(scanner.nextInt());
                    System.out.println("Membre supprimé.");
                }
                case 3 -> {
                    System.out.print("Nom à rechercher : ");
                    List<Membre> membres = membreDAO.rechercherParNom(scanner.nextLine());
                    if(membres.isEmpty()){
                        System.out.println("Aucun membre trouvé.");
                    } else {
                        membres.forEach(Membre::afficherDetails);
                    }

                }
                case 4 -> {
                    List<Membre> membres = membreDAO.listerTousLesMembres();
                    if(membres.isEmpty()){
                        System.out.println("Aucun membre inscrit.");
                    } else {
                        membres.forEach(Membre::afficherDetails);
                    }
                }
            }
        } catch (DateTimeParseException e) {
            System.out.println("Format de date invalide. Utilisez AAAA-MM-JJ.");
        }
        catch (Exception e){
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void gestionEmprunts(){
        System.out.println("\n---Gestion des Emprunts ---");
        System.out.println("1. Enregistrer un emprunt");
        System.out.println("2. Enregistrer un retour");
        System.out.print("Choix : ");
        int choix = scanner.nextInt();
        scanner.nextLine();

        try{
            switch (choix){
                case 1 ->{
                    System.out.print("ID du membre : "); int membreId = scanner.nextInt();
                    System.out.print("ID du livre : "); int livreId = scanner.nextInt();
                    System.out.print("Date d'emprunt (AAAA-MM-JJ) : ");
                    LocalDate dateEmprunt = LocalDate.parse(scanner.next());
                    System.out.print("Date de retour prévue (AAAA-MM-JJ) : ");
                    LocalDate dateRetourPrevue = LocalDate.parse(scanner.next());

                    //Vérifier la disponibilité
                    List<Livre> disponibles = livreDAO.listerLivresDisponibles();
                    boolean disponible = disponibles.stream().anyMatch(l -> l.getId() == livreId &&
                            l.getNombreExemplaires()>0);
                    if(!disponible){
                        System.out.println("Ce livre n'est pas disponible");
                        return;
                    }
                    Emprunt emprunt = new Emprunt(0, membreId, livreId, dateEmprunt, dateRetourPrevue);
                    empruntDAO.enregistrerEmprunt(emprunt);
                    livreDAO.reduireExemplaire(livreId);
                    System.out.println("Emprunt enregistré.");

                }
                case 2 -> {
                    System.out.print("ID de l'emprunt : "); int empruntId = scanner.nextInt();
                    System.out.print("Date de retour effective (AAAA-MM-JJ) : ");
                    LocalDate dateRetour = LocalDate.parse(scanner.next());
                    empruntDAO.enregistrerRetour(empruntId, dateRetour);
                    System.out.println("Retour enregistré.");
                }
            }
        } catch (DateTimeParseException e){
            System.out.println("Format de date invalide.");
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void rechercheLivre(){
        System.out.println("\n--- Recherche de Livres ---");
        System.out.println("1. Par titre");
        System.out.println("2. Par auteur");
        System.out.println("3. Par catégorie");
        System.out.print("Choix : ");
        int choix = scanner.nextInt();
        scanner.nextLine();
        try{
            System.out.print("Terme de recherche : ");
            String terme = scanner.nextLine();
            List<Livre> resultats = switch (choix) {
                case 1 -> livreDAO.rechercherParTitre(terme);
                case 2 -> livreDAO.rechercherParAuteur(terme);
                case 3 -> livreDAO.rechercherParCategorie(terme);
                default -> throw new IllegalArgumentException("Choix invalide");
            };

            if(resultats.isEmpty()){
                System.out.println("Aucun livre trouvé");
            } else {
                resultats.forEach(Livre::afficherDetails);
            }
        } catch (Exception e){
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void afficherEmpruntsEnRetard(){
        try {
            List<Emprunt> emprunts = empruntDAO.listerTousLesEmprunts();
            boolean found = false;
            for(Emprunt e : emprunts){
                if(e.estEnRetard()){
                    System.out.println(e);
                    found = true;
                }
            }
            if(!found){
                System.out.println("Aucun emprunt n'est en retard.");
            }
        } catch (Exception e) {
            System.out.println("Erreur lors de la verification des retards : " + e.getMessage());
        }
    }
}