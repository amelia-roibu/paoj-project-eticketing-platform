package services;

import enums.*;
import exceptions.*;
import models.*;
import java.util.*;
import repositories.*;


public class TicketingService {
    private static TicketingService instance;
    private List<Location> locations;
    private Set<Event> events;
    private Map<String, List<Ticket>> clientTickets;

    private final LocationRepository locationRepo = LocationRepository.getInstance();
    private final ClientRepository clientRepo = ClientRepository.getInstance();
    private final ConcertRepository concertRepo = ConcertRepository.getInstance();
    private final TicketRepository ticketRepo = TicketRepository.getInstance();
    private final MovieRepository movieRepo = MovieRepository.getInstance();
    private final TheatrePlayRepository theatreRepo = TheatrePlayRepository.getInstance();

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
        this.locations.add(location);
        locationRepo.save(location);
        AuditService.getInstance().logAction("adaugare_locatie");
    }

    public void displayLocations(){
        for (Location location : locations){
            System.out.println(location);
        }
        AuditService.getInstance().logAction("afisare_locatii");
    }

    public void addEvent(Event event){
        events.add(event);
        if (event instanceof Concert concert) {
            concertRepo.save(concert);
        } else if (event instanceof Movie movie) {
            movieRepo.save(movie);
        } else if (event instanceof TheatrePlay play) {
            theatreRepo.save(play);
        }
        AuditService.getInstance().logAction("adaugare_eveniment");
    }

    public void displayEvents(){
        for (Event event : events){
            System.out.println(event);
        }
        AuditService.getInstance().logAction("afisare_evenimente");
    }

    public void registerClient(Client client){
        clientTickets.put(client.getId(), new ArrayList<>());
        clientRepo.save(client);
        AuditService.getInstance().logAction("inregistrare_client");
    }

    public void displayClientTickets(String clientId){
        List<Ticket> lista = clientTickets.get(clientId);
        if (lista == null)
            System.out.println("Clientul nu a cumparat niciun bilet momentan.");
        else {
            for (Ticket bilet : lista)
                System.out.println(bilet);
        }
        AuditService.getInstance().logAction("afisare_bilete_client");
    }

    public Event searchEventByName(String nume){
        for (Event event : events)
            if (nume.equalsIgnoreCase(event.getNume())) {
                AuditService.getInstance().logAction("cautare_eveniment_dupa_nume");
                return event;
            }
        throw new EventNotFoundException("Evenimentul cu numele '" + nume + "' nu exista in sistem.");
    }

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
        AuditService.getInstance().logAction("verificare_locuri_libere");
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
            clientRepo.update(client);

            System.out.println("Plata a fost efectuata cu succes");
        } else {
            System.out.println("Fonduri insuficiente pentru plata");
            return;
        }

        scaune[rand][loc] = true;

        Ticket bilet = new Ticket(UUID.randomUUID().toString(), client.getId(), event.getId(), rand, loc, categorie, pret);
        clientTickets.get(client.getId()).add(bilet);

        ticketRepo.buyTicketTransaction(client, bilet);
        AuditService.getInstance().logAction("cumparare_bilet");
    }

    public void cancelTicket(String clientId, String ticketId) {
        ticketRepo.delete(ticketId);

        if (clientTickets.containsKey(clientId)) {
            clientTickets.get(clientId).removeIf(t -> t.ticketId().equals(ticketId));
        }

        System.out.println("Biletul a fost anulat și șters din baza de date cu succes!");
        AuditService.getInstance().logAction("anulare_bilet");
    }

    public void syncData() {
        this.locations.addAll(locationRepo.findAll());
        this.events.addAll(concertRepo.findAll());
        this.events.addAll(movieRepo.findAll());
        this.events.addAll(theatreRepo.findAll());

        for (Client c : clientRepo.findAll()) {
            clientTickets.put(c.getId(), new ArrayList<>());
        }

        for (Ticket t : ticketRepo.findAll()) {
            if (clientTickets.containsKey(t.clientId())) {
                clientTickets.get(t.clientId()).add(t);
            }
        }

        if (this.locations.isEmpty()) {
            System.out.println("Baza de date este goală. Se populează cu date de test...");
            Location locatie1 = new Location("LOC1", "Arenele Romane", "Parcul Carol", 10, 15);
            addLocation(locatie1);

            Client client1 = new Client("C1", "Gigel", "gigel@exemplu.com", 1000.0);
            registerClient(client1);

            Concert concert1 = new Concert("EV1", "Rock Fest", java.time.LocalDate.of(2024, 8, 15), java.time.LocalTime.of(20, 0), 150.0, locatie1,"Metallica", "Rock");
            addEvent(concert1);

            Movie film1 = new Movie("EV2", "Dune 2", java.time.LocalDate.of(2024, 5, 20), java.time.LocalTime.of(19, 30), 45.0, locatie1 ,160, enums.MovieType.IMAX);
            addEvent(film1);
        } else {
            System.out.println("Datele au fost încărcate cu succes din baza de date în memorie!");
        }
    }
}
