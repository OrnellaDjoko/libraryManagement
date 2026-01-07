package dao;

import model.Livre;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LivreDAO {

    public void ajouterLivre(Livre livre) throws SQLException{
        String sql = "INSERT INTO livres (titre, auteur, categorie, nombre_exemplaires) VALUES" +
                "(?, ?, ?, ?)";
        try(Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            stmt.setString(1, livre.getTitre());
            stmt.setString(2, livre.getAuteur());
            stmt.setString(3, livre.getCategorie());
            stmt.setInt(4, livre.getNombreExemplaires());

            stmt.executeUpdate();

            try(ResultSet rs = stmt.getGeneratedKeys()){
                if(rs.next()){
                    livre.setId(rs.getInt(1));
                }
            }
        }
    }

    public void modifierLivre(Livre livre) throws SQLException{
        String sql = "UPDATE livres SET titre = ?, auteur = ?, categorie = ?, nombre_exemplaires = ?" +
                "WHERE id = ?";
        try(Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setString(1, livre.getTitre());
            stmt.setString(2, livre.getAuteur());
            stmt.setString(3, livre.getCategorie());
            stmt.setInt(4, livre.getNombreExemplaires());
            stmt.setInt(5, livre.getId());

            stmt.executeUpdate();
        }
    }

    public void supprimerLivre(int id) throws SQLException{
        String sql = "DELETE FROM livres WHERE id = ?";
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public List<Livre> rechercherParTitre(String titre) throws SQLException {
        String sql = "SELECT * FROM livres WHERE titre ILIKE ?";
        return executerRequete(sql, "%" + titre + "%");
    }

    public List<Livre> rechercherParAuteur(String auteur) throws SQLException {
        String sql = "SELECT * FROM livres WHERE auteur ILIKE ?";
        return executerRequete(sql, "%" + auteur + "%");
    }

    public List<Livre> rechercherParCategorie(String categorie) throws SQLException {
        String sql = "SELECT * FROM livres WHERE categorie ILIKE ?";
        return executerRequete(sql, "%" + categorie + "%");
    }

    public List<Livre> listerTousLesLivres() throws SQLException {
        String sql = "SELECT * FROM livres";
        return executerRequete(sql);
    }

    public List<Livre> listerLivresDisponibles() throws SQLException {
        String sql = "SELECT * FROM livres WHERE nombre_exemplaires > 0";
        return executerRequete(sql);
    }

    public void reduireExemplaire(int livreId) throws SQLException {
        String sql = "UPDATE livres SET nombre_exemplaires = nombre_exemplaires - 1 WHERE id = ? AND nombre_exemplaires > 0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, livreId);
            stmt.executeUpdate();
        }
    }

    public void augmenterExemplaire(int livreId) throws SQLException {
        String sql = "UPDATE livres SET nombre_exemplaires = nombre_exemplaires + 1 WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, livreId);
            stmt.executeUpdate();
        }
    }

    // Méthode privée réutilisable
    private List<Livre> executerRequete(String sql, Object... params) throws SQLException {
        List<Livre> livres = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Livre livre = new Livre(
                            rs.getInt("id"),
                            rs.getString("titre"),
                            rs.getString("auteur"),
                            rs.getString("categorie"),
                            rs.getInt("nombre_exemplaires")
                    );
                    livres.add(livre);
                }
            }
        }
        return livres;
    }

}
