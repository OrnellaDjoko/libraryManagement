package dao;

import model.Emprunt;
import util.DatabaseConnection;

import javax.xml.crypto.Data;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

public class EmpruntDAO {

    public void enregistrerEmprunt(Emprunt emprunt) throws SQLException {
        String sql = "INSERT INTO emprunts (membre_id, livre_id, date_emprunt, date_retour_prevue) " +
                "VALUES (?, ?, ?, ?)";
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, emprunt.getMembreId());
            stmt.setInt(2, emprunt.getLivreId());
            stmt.setDate(3, Date.valueOf(emprunt.getDateEmprunt()));
            stmt.setDate(4, Date.valueOf(emprunt.getDateRetourPrevue()));

            stmt.executeUpdate();

            try(ResultSet rs = stmt.getGeneratedKeys()) {
                if(rs.next()){
                }
            }
        }
    }

    public void enregistrerRetour(int empruntId, LocalDate dateRetour) throws SQLException{
        String sql = "UPDATE emprunts SET date_retour_effective = ? WHERE id_emprunt = ?";
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(dateRetour));
            stmt.setInt(2, empruntId);
            stmt.executeUpdate();
        }
    }

    public List<Emprunt> listerEmpruntsEnCours() throws SQLException {
        String sql = "SELECT * FROM emprunts WHERE date_retour_effective IS NULL";
        return executerRequete(sql);
    }

    public List<Emprunt> listerTousLesEmprunts() throws SQLException {
        String sql = "SELECT * FROM emprunts";
        return executerRequete(sql);
    }

    private List<Emprunt> executerRequete(String sql) throws SQLException {
        List<Emprunt> emprunts = new ArrayList<>();
        try(Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()){
                Emprunt e = new Emprunt(
                        rs.getInt("id_emprunt"),
                        rs.getInt("membre_id"),
                        rs.getInt("livre_id"),
                        rs.getDate("date_emprunt").toLocalDate(),
                        rs.getDate("date_retour_prevue").toLocalDate()
                );
                Date dateRetourEff = rs.getDate("date_retour_effective");
                if(dateRetourEff != null){
                    e.setDateRetourEffective(dateRetourEff.toLocalDate());
                }
                emprunts.add(e);
            }
        }
        return emprunts;
    }
}
