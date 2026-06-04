package repositories;

import config.DatabaseConnection;
import models.Concert;
import models.Location;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConcertRepository implements Repository<Concert, String> {

    private static ConcertRepository instance;
    private final Connection connection;

    private ConcertRepository() {
        this.connection = DatabaseConnection.getConnection();
        initSchema();
    }

    public static ConcertRepository getInstance() {
        if (instance == null) {
            instance = new ConcertRepository();
        }
        return instance;
    }

    private void initSchema() {
        String sql = "CREATE TABLE IF NOT EXISTS concerts (" +
                "id VARCHAR(255) PRIMARY KEY, " +
                "nume VARCHAR(255) NOT NULL, " +
                "data_ev DATE NOT NULL, " +
                "ora_ev TIME NOT NULL, " +
                "pret_de_baza DOUBLE NOT NULL, " +
                "artist VARCHAR(255) NOT NULL, " +
                "gen_muzical VARCHAR(255) NOT NULL, " +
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
    public void save(Concert entity) {
        String sql = "INSERT INTO concerts (id, nume, data_ev, ora_ev, pret_de_baza, artist, gen_muzical, location_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, entity.getId());
            pstmt.setString(2, entity.getNume());
            pstmt.setDate(3, Date.valueOf(entity.getData())); // Conversie LocalDate -> java.sql.Date
            pstmt.setTime(4, Time.valueOf(entity.getOra()));  // Conversie LocalTime -> java.sql.Time
            pstmt.setDouble(5, entity.getPretDeBaza());
            pstmt.setString(6, entity.getArtist());
            pstmt.setString(7, entity.getGenMuzical());
            pstmt.setString(8, entity.getLocatie().getId()); // Salvam doar ID-ul locatiei
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Concert> findById(String id) {
        String sql = "SELECT * FROM concerts WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String locationId = rs.getString("location_id");
                Location locatie = LocationRepository.getInstance().findById(locationId).orElse(null);

                Concert concert = new Concert(
                        rs.getString("id"),
                        rs.getString("nume"),
                        rs.getDate("data_ev").toLocalDate(),
                        rs.getTime("ora_ev").toLocalTime(),
                        rs.getDouble("pret_de_baza"),
                        locatie,
                        rs.getString("artist"),
                        rs.getString("gen_muzical")
                );
                return Optional.of(concert);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Concert> findAll() {
        List<Concert> concerts = new ArrayList<>();
        String sql = "SELECT c.*, l.nume AS loc_nume, l.adresa AS loc_adresa, l.nr_randuri, l.nr_coloane " +
                "FROM concerts c INNER JOIN locations l ON c.location_id = l.id";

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

                Concert concert = new Concert(
                        rs.getString("id"),
                        rs.getString("nume"),
                        rs.getDate("data_ev").toLocalDate(),
                        rs.getTime("ora_ev").toLocalTime(),
                        rs.getDouble("pret_de_baza"),
                        locatie,
                        rs.getString("artist"),
                        rs.getString("gen_muzical")
                );
                concerts.add(concert);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return concerts;
    }

    @Override
    public void update(Concert entity) {
        String sql = "UPDATE concerts SET nume=?, data_ev=?, ora_ev=?, pret_de_baza=?, artist=?, gen_muzical=?, location_id=? WHERE id=?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, entity.getNume());
            pstmt.setDate(2, Date.valueOf(entity.getData()));
            pstmt.setTime(3, Time.valueOf(entity.getOra()));
            pstmt.setDouble(4, entity.getPretDeBaza());
            pstmt.setString(5, entity.getArtist());
            pstmt.setString(6, entity.getGenMuzical());
            pstmt.setString(7, entity.getLocatie().getId());
            pstmt.setString(8, entity.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM concerts WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}