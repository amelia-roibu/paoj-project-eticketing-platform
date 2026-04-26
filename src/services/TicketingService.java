package services;

import enums.*;
import exceptions.*;
import models.*;
import java.util.*;

public class TicketingService {
    private static TicketingService instance;
    private List<Location> locations;
    private Set<Event> events;
    private Map<String, List<Ticket>> clientTickets;

    private TicketingService() {
        this.locations = new ArrayList<>();
        this.events = new TreeSet<>();
        this.clientTickets = new HashMap<>();
    }

    private static class Holder {
        private static final TicketingService INSTANCE = new TicketingService();
    }

    public static TicketingService getInstance() {
        return Holder.INSTANCE;
    }

    public void addLocation(Location location){
        locations.add(location);
    }

    public void displayLocations(){
        for (Location location : locations){
            System.out.println(location);
        }
    }

    public void addEvent(Event event){
        events.add(event);
    }

    public void displayEvents(){
        for (Event event : events){
            System.out.println(event);
        }
    }

    public void registerClient(Client client){
        clientTickets.put(client.getId(), new ArrayList<>());
    }

    public void displayClientTickets(String clientId){
        List<Ticket> lista = clientTickets.get(clientId);
        if (lista == null)
            System.out.println("Clientul nu a cumparat niciun bilet momentan.");
        else {
            for (Ticket bilet : lista)
                System.out.println(bilet);
        }
    }

    public Event searchEventByName(String nume){
        for (Event event : events)
            if (nume.equalsIgnoreCase(event.getNume())) {
                return event;
            }
        throw new EventNotFoundException("Evenimentul cu numele '" + nume + "' nu exista in sistem.");    }

    public void checkAvailableSeats(Event event){
        int locuriLibere = 0;
        boolean[][] scaune = event.getLocatie().getSeats();
        for (int rand = 0; rand < scaune.length; rand++)
            for (int loc = 0; loc < scaune[rand].length; loc++)
                if (!scaune[rand][loc]){
                    locuriLibere++;
                    System.out.print("[R" + rand+1 + " L" + loc+1 + "] ");
                }
        System.out.println();
        System.out.println("Mai sunt " + locuriLibere + " locuri disponibile pentru acest eveniment");
    }

    public void buyTicket(Client client, Event event, int rand, int loc, TicketCategory categorie) {
        boolean[][] scaune = event.getLocatie().getSeats();
        if (rand < 0 || rand >= scaune.length || loc < 0 || loc >= scaune[0].length)
            throw new InvalidSeatException("Rand sau loc inexistent.");

        if (scaune[rand][loc])
            throw new SoldOutException("Locul este deja ocupat");

        Double pret = event.getPretDeBaza();

        if (categorie == TicketCategory.VIP) {
            pret = pret * 1.5;
        }

        Double fonduriClient = client.getFonduriDisponibile();

        if (fonduriClient >= pret) {
            client.setFonduriDisponibile(fonduriClient - pret);
            System.out.println("Plata a fost efectuata cu succes");
        } else {
            System.out.println("Fonduri insuficiente pentru plata");
            return;
        }

        scaune[rand][loc] = true;

        Ticket bilet = new Ticket(UUID.randomUUID().toString(), client.getId(), event.getId(), rand, loc, categorie, pret);
        clientTickets.get(client.getId()).add(bilet);
    }
}
