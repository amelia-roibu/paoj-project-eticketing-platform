package repositories;

import config.DatabaseConnection;
import enums.MovieType;
import models.Location;
import models.Movie;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MovieRepository implements Repository<Movie, String> {

    private static MovieRepository instance;
    private final Connection connection;

    private MovieRepository() {
        this.connection = DatabaseConnection.getConnection();
        initSchema();
    }

    public static MovieRepository getInstance() {
        if (instance == null) {
            instance = new MovieRepository();
        }
        return instance;
    }

    private void initSchema() {
        String sql = "CREATE TABLE IF NOT EXISTS movies (" +
                "id VARCHAR(255) PRIMARY KEY, " +
                "nume VARCHAR(255) NOT NULL, " +
                "data_ev DATE NOT NULL, " +
                "ora_ev TIME NOT NULL, " +
                "pret_de_baza DOUBLE NOT NULL, " +
                "durata_minute INT NOT NULL, " +
                "tip_proiectie VARCHAR(50) NOT NULL, " +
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
    public void save(Movie entity) {
        String sql = "INSERT INTO movies (id, nume, data_ev, ora_ev, pret_de_baza, durata_minute, tip_proiectie, location_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, entity.getId());
            pstmt.setString(2, entity.getNume());
            pstmt.setDate(3, Date.valueOf(entity.getData()));
            pstmt.setTime(4, Time.valueOf(entity.getOra()));
            pstmt.setDouble(5, entity.getPretDeBaza());
            pstmt.setInt(6, entity.getDurataMinute());
            pstmt.setString(7, entity.getTipProiectie().name());
            pstmt.setString(8, entity.getLocatie().getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Movie> findById(String id) {
        String sql = "SELECT * FROM movies WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String locationId = rs.getString("location_id");
                Location locatie = LocationRepository.getInstance().findById(locationId).orElse(null);

                Movie movie = new Movie(
                        rs.getString("id"),
                        rs.getString("nume"),
                        rs.getDate("data_ev").toLocalDate(),
                        rs.getTime("ora_ev").toLocalTime(),
                        rs.getDouble("pret_de_baza"),
                        locatie,
                        rs.getInt("durata_minute"),
                        MovieType.valueOf(rs.getString("tip_proiectie"))
                );
                return Optional.of(movie);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Movie> findAll() {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT m.*, l.nume AS loc_nume, l.adresa AS loc_adresa, l.nr_randuri, l.nr_coloane " +
                "FROM movies m INNER JOIN locations l ON m.location_id = l.id";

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

                Movie movie = new Movie(
                        rs.getString("id"),
                        rs.getString("nume"),
                        rs.getDate("data_ev").toLocalDate(),
                        rs.getTime("ora_ev").toLocalTime(),
                        rs.getDouble("pret_de_baza"),
                        locatie,
                        rs.getInt("durata_minute"),
                        enums.MovieType.valueOf(rs.getString("tip_proiectie"))
                );
                movies.add(movie);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return movies;
    }

    @Override
    public void update(Movie entity) {
        String sql = "UPDATE movies SET nume=?, data_ev=?, ora_ev=?, pret_de_baza=?, durata_minute=?, tip_proiectie=?, location_id=? WHERE id=?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, entity.getNume());
            pstmt.setDate(2, Date.valueOf(entity.getData()));
            pstmt.setTime(3, Time.valueOf(entity.getOra()));
            pstmt.setDouble(4, entity.getPretDeBaza());
            pstmt.setInt(5, entity.getDurataMinute());
            pstmt.setString(6, entity.getTipProiectie().name());
            pstmt.setString(7, entity.getLocatie().getId());
            pstmt.setString(8, entity.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM movies WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}