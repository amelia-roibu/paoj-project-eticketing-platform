package repositories;

import config.DatabaseConnection;
import models.Client;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientRepository implements Repository<Client, String> {

    private static ClientRepository instance;
    private final Connection connection;

    private ClientRepository() {
        this.connection = DatabaseConnection.getConnection();
        initSchema();
    }

    public static ClientRepository getInstance() {
        if (instance == null) {
            instance = new ClientRepository();
        }
        return instance;
    }

    private void initSchema() {
        String sql = "CREATE TABLE IF NOT EXISTS clients (" +
                "id VARCHAR(255) PRIMARY KEY, " +
                "nume VARCHAR(255) NOT NULL, " +
                "email VARCHAR(255) NOT NULL, " +
                "fonduri_disponibile DOUBLE NOT NULL" +
                ")";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void save(Client entity) {
        String sql = "INSERT INTO clients (id, nume, email, fonduri_disponibile) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, entity.getId());
            pstmt.setString(2, entity.getNume());
            pstmt.setString(3, entity.getEmail());
            pstmt.setDouble(4, entity.getFonduriDisponibile());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Client> findById(String id) {
        String sql = "SELECT * FROM clients WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Client client = new Client(
                        rs.getString("id"),
                        rs.getString("nume"),
                        rs.getString("email"),
                        rs.getDouble("fonduri_disponibile")
                );
                return Optional.of(client);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Client> findAll() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Client client = new Client(
                        rs.getString("id"),
                        rs.getString("nume"),
                        rs.getString("email"),
                        rs.getDouble("fonduri_disponibile")
                );
                clients.add(client);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return clients;
    }

    @Override
    public void update(Client entity) {
        String sql = "UPDATE clients SET nume = ?, email = ?, fonduri_disponibile = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, entity.getNume());
            pstmt.setString(2, entity.getEmail());
            pstmt.setDouble(3, entity.getFonduriDisponibile());
            pstmt.setString(4, entity.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM clients WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}