package repositories;

import config.DatabaseConnection;
import models.Location;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LocationRepository implements Repository<Location, String> {

    private static LocationRepository instance;
    private final Connection connection;

    private LocationRepository() {
        this.connection = DatabaseConnection.getConnection();
        initSchema();
    }

    public static LocationRepository getInstance() {
        if (instance == null) {
            instance = new LocationRepository();
        }
        return instance;
    }

    private void initSchema() {
        String sql = "CREATE TABLE IF NOT EXISTS locations (" +
                "id VARCHAR(255) PRIMARY KEY, " +
                "nume VARCHAR(255) NOT NULL, " +
                "adresa VARCHAR(255) NOT NULL, " +
                "nr_randuri INT NOT NULL, " +
                "nr_coloane INT NOT NULL" +
                ")";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void save(Location entity) {
        String sql = "INSERT INTO locations (id, nume, adresa, nr_randuri, nr_coloane) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, entity.getId());
            pstmt.setString(2, entity.getNume());
            pstmt.setString(3, entity.getAdresa());
            pstmt.setInt(4, entity.getSeats().length);
            pstmt.setInt(5, entity.getSeats()[0].length);

            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Location> findById(String id) {
        String sql = "SELECT * FROM locations WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String nume = rs.getString("nume");
                String adresa = rs.getString("adresa");
                int nrRanduri = rs.getInt("nr_randuri");
                int nrColoane = rs.getInt("nr_coloane");
                return Optional.of(new Location(id, nume, adresa, nrRanduri, nrColoane));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Location> findAll() {
        List<Location> locations = new ArrayList<>();
        String sql = "SELECT * FROM locations";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Location loc = new Location(
                        rs.getString("id"),
                        rs.getString("nume"),
                        rs.getString("adresa"),
                        rs.getInt("nr_randuri"),
                        rs.getInt("nr_coloane")
                );
                locations.add(loc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return locations;
    }

    @Override
    public void update(Location entity) {
        String sql = "UPDATE locations SET nume = ?, adresa = ?, nr_randuri = ?, nr_coloane = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, entity.getNume());
            pstmt.setString(2, entity.getAdresa());
            pstmt.setInt(3, entity.getSeats().length);
            pstmt.setInt(4, entity.getSeats()[0].length);
            pstmt.setString(5, entity.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM locations WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}