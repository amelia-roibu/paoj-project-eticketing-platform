import enums.*;
import exceptions.*;
import services.TicketingService;
import models.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        TicketingService service = TicketingService.getInstance();

        // dummy data
        Location locatie1 = new Location("LOC1", "Arenele Romane", "Parcul Carol", 10, 15);
        service.addLocation(locatie1);
        Client client1 = new Client("C1", "Gigel", "gigel@exemplu.com", 1000.0);
        service.registerClient(client1);
        Concert concert1 = new Concert("EV1", "Rock Fest", LocalDate.of(2024, 8, 15), LocalTime.of(20, 0), 150.0, locatie1,"Metallica", "Rock");
        Movie film1 = new Movie("EV2", "Dune 2", LocalDate.of(2024, 5, 20), LocalTime.of(19, 30), 45.0, locatie1 ,160, MovieType.IMAX);
        service.addEvent(concert1);
        service.addEvent(film1);

        while(true){
            System.out.println("\n===== Meniu =====");
            System.out.println("1. Afișează toate locațiile");
            System.out.println("2. Afișează evenimentele (cronologic)");
            System.out.println("3. Caută un eveniment după nume");
            System.out.println("4. Verifică locuri disponibile pentru un eveniment");
            System.out.println("5. Cumpara un bilet");
            System.out.println("6. Afiseaza biletele mele");
            System.out.println("0. Ieșire");
            System.out.print("Opțiune: ");

            int optiune = scanner.nextInt();
            scanner.nextLine();

            switch (optiune) {
                case 1: {
                    service.displayLocations();
                    break;
                }

                case 2: {
                    service.displayEvents();
                    break;
                }

                case 3: {
                    System.out.print("Nume eveniment: ");
                    String evenimentCautat = scanner.nextLine();
                    try {
                        Event eveniment = service.searchEventByName(evenimentCautat);
                        System.out.println(eveniment);
                    } catch (EventNotFoundException e) {
                        System.out.println("Eroare: " + e.getMessage());
                    }
                    break;
                }

                case 4: {
                    System.out.print("Nume eveniment: ");
                    String evenimentCautat = scanner.nextLine();
                    try {
                        Event eveniment = service.searchEventByName(evenimentCautat);
                        service.checkAvailableSeats(eveniment);
                    } catch (EventNotFoundException e) {
                        System.out.println("Eroare: " + e.getMessage());
                    }
                    break;
                }

                case 5: {
                    System.out.print("Nume eveniment: ");
                    String evenimentCautat = scanner.nextLine();
                    try {
                        Event eveniment = service.searchEventByName(evenimentCautat);
                        service.checkAvailableSeats(eveniment);

                        System.out.print("\nIntrodu randul dorit: ");
                        int rand = scanner.nextInt();
                        System.out.print("Introdu locul dorit: ");
                        int loc = scanner.nextInt();
                        scanner.nextLine();

                        service.buyTicket(client1, eveniment, rand, loc, TicketCategory.STANDARD);

                    } catch (EventNotFoundException | InvalidSeatException | SoldOutException e) {
                        System.out.println("Eroare tranzacție: " + e.getMessage());
                    }
                    break;
                }

                case 6: {
                    System.out.print("Introdu id client: ");
                    String idCautat = scanner.nextLine();
                    service.displayClientTickets(idCautat);
                    break;
                }

                case 0: {
                    System.out.println("La revedere!");
                    scanner.close();
                    return;
                }

                default:
                    System.out.println("Optiune invalida. Incearca din nou.");
            }
        }
    }
}