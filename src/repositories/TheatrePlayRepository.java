package repositories;

import config.DatabaseConnection;
import models.Location;
import models.TheatrePlay;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class TheatrePlayRepository implements Repository<TheatrePlay, String> {

    private static TheatrePlayRepository instance;
    private final Connection connection;

    private TheatrePlayRepository() {
        this.connection = DatabaseConnection.getConnection();
        initSchema();
    }

    public static TheatrePlayRepository getInstance() {
        if (instance == null) {
            instance = new TheatrePlayRepository();
        }
        return instance;
    }

    private void initSchema() {
        String sql = "CREATE TABLE IF NOT EXISTS theatre_plays (" +
                "id VARCHAR(255) PRIMARY KEY, " +
                "nume VARCHAR(255) NOT NULL, " +
                "data_ev DATE NOT NULL, " +
                "ora_ev TIME NOT NULL, " +
                "pret_de_baza DOUBLE NOT NULL, " +
                "regizor VARCHAR(255) NOT NULL, " +
                "actori TEXT NOT NULL, " +
                "location_id VARCHAR(255), " +
                "FOREIGN KEY (location_id) REFERENCES locations(id) ON DELETE SET NULL" +
                ")";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void save(TheatrePlay entity) {
        String sql = "INSERT INTO theatre_plays (id, nume, data_ev, ora_ev, pret_de_baza, regizor, actori, location_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, entity.getId());
            pstmt.setString(2, entity.getNume());
            pstmt.setDate(3, Date.valueOf(entity.getData()));
            pstmt.setTime(4, Time.valueOf(entity.getOra()));
            pstmt.setDouble(5, entity.getPretDeBaza());
            pstmt.setString(6, entity.getRegizor());
            pstmt.setString(7, String.join(",", entity.getActori()));
            pstmt.setString(8, entity.getLocatie().getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<TheatrePlay> findById(String id) {
        String sql = "SELECT * FROM theatre_plays WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String locationId = rs.getString("location_id");
                Location locatie = LocationRepository.getInstance().findById(locationId).orElse(null);

                List<String> listaActori = Arrays.asList(rs.getString("actori").split(","));

                TheatrePlay play = new TheatrePlay(
                        rs.getString("id"),
                        rs.getString("nume"),
                        rs.getDate("data_ev").toLocalDate(),
                        rs.getTime("ora_ev").toLocalTime(),
                        rs.getDouble("pret_de_baza"),
                        locatie,
                        rs.getString("regizor"),
                        listaActori
                );
                return Optional.of(play);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<TheatrePlay> findAll() {
        List<TheatrePlay> plays = new ArrayList<>();
        String sql = "SELECT t.*, l.nume AS loc_nume, l.adresa AS loc_adresa, l.nr_randuri, l.nr_coloane " +
                "FROM theatre_plays t INNER JOIN locations l ON t.location_id = l.id";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Location locatie = new Location(
                        rs.getString("location_id"),
                        rs.getString("loc_nume"),
                        rs.getString("loc_adresa"),
                        rs.getInt("nr_randuri"),
                        rs.getInt("nr_coloane")
                );

                List<String> listaActori = java.util.Arrays.asList(rs.getString("actori").split(","));

                TheatrePlay play = new TheatrePlay(
                        rs.getString("id"),
                        rs.getString("nume"),
                        rs.getDate("data_ev").toLocalDate(),
                        rs.getTime("ora_ev").toLocalTime(),
                        rs.getDouble("pret_de_baza"),
                        locatie,
                        rs.getString("regizor"),
                        listaActori
                );
                plays.add(play);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return plays;
    }

    @Override
    public void update(TheatrePlay entity) {
        String sql = "UPDATE theatre_plays SET nume=?, data_ev=?, ora_ev=?, pret_de_baza=?, regizor=?, actori=?, location_id=? WHERE id=?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, entity.getNume());
            pstmt.setDate(2, Date.valueOf(entity.getData()));
            pstmt.setTime(3, Time.valueOf(entity.getOra()));
            pstmt.setDouble(4, entity.getPretDeBaza());
            pstmt.setString(5, entity.getRegizor());
            pstmt.setString(6, String.join(",", entity.getActori()));
            pstmt.setString(7, entity.getLocatie().getId());
            pstmt.setString(8, entity.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM theatre_plays WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}