package repositories;

import config.DatabaseConnection;
import enums.TicketCategory;
import models.Ticket;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TicketRepository implements Repository<Ticket, String> {

    private static TicketRepository instance;
    private final Connection connection;

    private TicketRepository() {
        this.connection = DatabaseConnection.getConnection();
        initSchema();
    }

    public static TicketRepository getInstance() {
        if (instance == null) {
            instance = new TicketRepository();
        }
        return instance;
    }

    private void initSchema() {
        String sql = "CREATE TABLE IF NOT EXISTS tickets (" +
                "id VARCHAR(255) PRIMARY KEY, " +
                "client_id VARCHAR(255) NOT NULL, " +
                "event_id VARCHAR(255) NOT NULL, " +
                "rand_scaun INT NOT NULL, " +
                "loc_scaun INT NOT NULL, " +
                "categorie VARCHAR(50) NOT NULL, " +
                "pret DOUBLE NOT NULL, " +
                "FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE" +
                ")";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void save(Ticket entity) {
        String sql = "INSERT INTO tickets (id, client_id, event_id, rand_scaun, loc_scaun, categorie, pret) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, entity.ticketId());
            pstmt.setString(2, entity.clientId());
            pstmt.setString(3, entity.eventId());
            pstmt.setInt(4, entity.row());
            pstmt.setInt(5, entity.seat());
            pstmt.setString(6, entity.category().name()); // Salvăm enum-ul ca text
            pstmt.setDouble(7, entity.price());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Ticket> findById(String id) {
        String sql = "SELECT * FROM tickets WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Ticket ticket = new Ticket(
                        rs.getString("id"),
                        rs.getString("client_id"),
                        rs.getString("event_id"),
                        rs.getInt("rand_scaun"),
                        rs.getInt("loc_scaun"),
                        TicketCategory.valueOf(rs.getString("categorie")), // Convertim textul înapoi în Enum
                        rs.getDouble("pret")
                );
                return Optional.of(ticket);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Ticket> findAll() {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Ticket ticket = new Ticket(
                        rs.getString("id"),
                        rs.getString("client_id"),
                        rs.getString("event_id"),
                        rs.getInt("rand_scaun"),
                        rs.getInt("loc_scaun"),
                        TicketCategory.valueOf(rs.getString("categorie")),
                        rs.getDouble("pret")
                );
                tickets.add(ticket);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tickets;
    }

    @Override
    public void update(Ticket entity) {
        String sql = "UPDATE tickets SET client_id=?, event_id=?, rand_scaun=?, loc_scaun=?, categorie=?, pret=? WHERE id=?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, entity.clientId());
            pstmt.setString(2, entity.eventId());
            pstmt.setInt(3, entity.row());
            pstmt.setInt(4, entity.seat());
            pstmt.setString(5, entity.category().name());
            pstmt.setDouble(6, entity.price());
            pstmt.setString(7, entity.ticketId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM tickets WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void buyTicketTransaction(models.Client client, models.Ticket ticket) {
        String updateClientSql = "UPDATE clients SET fonduri_disponibile = ? WHERE id = ?";
        String insertTicketSql = "INSERT INTO tickets (id, client_id, event_id, rand_scaun, loc_scaun, categorie, pret) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {
            connection.setAutoCommit(false);

            try (PreparedStatement pstmt1 = connection.prepareStatement(updateClientSql)) {
                pstmt1.setDouble(1, client.getFonduriDisponibile());
                pstmt1.setString(2, client.getId());
                pstmt1.executeUpdate();
            }

            try (PreparedStatement pstmt2 = connection.prepareStatement(insertTicketSql)) {
                pstmt2.setString(1, ticket.ticketId());
                pstmt2.setString(2, ticket.clientId());
                pstmt2.setString(3, ticket.eventId());
                pstmt2.setInt(4, ticket.row());
                pstmt2.setInt(5, ticket.seat());
                pstmt2.setString(6, ticket.category().name());
                pstmt2.setDouble(7, ticket.price());
                pstmt2.executeUpdate();
            }

            connection.commit();
            System.out.println("✅ Tranzacția s-a efectuat cu succes (Bilet + Update Client).");

        } catch (SQLException e) {
            System.out.println("❌ Eroare în timpul cumpărării. Se aplică ROLLBACK (Anulare tranzacție)...");
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}