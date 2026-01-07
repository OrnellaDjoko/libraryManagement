package dao;

import model.Membre;
import util.DatabaseConnection;

import javax.xml.crypto.Data;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MembreDAO {
    public void inscrireMembre(Membre membre) throws SQLException{
        String sql = "INSERT INTO membres (nom, prenom, email, adhesion_date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){

            stmt.setString(1, membre.getNom());
            stmt.setString(2, membre.getPrenom());
            stmt.setString(3, membre.getEmail());
            stmt.setDate(4, Date.valueOf(membre.getAdhesionDate()));

            stmt.executeUpdate();
            try(ResultSet rs = stmt.getGeneratedKeys()){
                if(rs.next()){
                    membre.setId(rs.getInt(1));
                }
            }
        }
    }

    public void supprimerMembre(int id) throws SQLException {
        String sql = "DELETE FROM membres WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public List<Membre> rechercherParNom(String nom) throws SQLException {
        String sql = "SELECT * FROM membres WHERE nom ILIKE ?";
        List<Membre> membres = new ArrayList<>();
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)){

            stmt.setString(1, "%" + nom + "%");

            try(ResultSet rs = stmt.executeQuery()){
                while (rs.next()){
                    Membre membre = new Membre(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("email"),
                            rs.getDate("adhesion_date").toLocalDate()
                    );
                    membres.add(membre);
                }
            }
        }
        return membres;
    }

    public List<Membre> listerTousLesMembres() throws SQLException {
        String sql = "SELECT * FROM membres";
        List<Membre> membres = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {

            while(rs.next()) {
                Membre membre = new Membre(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("email"),
                        rs.getDate("adhesion_date").toLocalDate()
                );
                membres.add(membre);
            }
        }
        return membres;
    }
}
