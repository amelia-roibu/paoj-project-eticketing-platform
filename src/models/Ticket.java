package models;

import enums.TicketCategory;

public record Ticket(
        String ticketId,
        String clientId,
        String eventId,
        int row,
        int seat,
        TicketCategory category,
        Double price
) {
}
