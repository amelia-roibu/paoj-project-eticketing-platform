import enums.*;
import exceptions.*;
import services.TicketingService;
import models.*;
import config.DatabaseConnection;
import java.sql.Connection;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Se încearcă conectarea la baza de date...");
        Connection dbConnection = DatabaseConnection.getConnection();

        Scanner scanner = new Scanner(System.in);
        TicketingService service = TicketingService.getInstance();

        service.syncData();
        Client client1 = repositories.ClientRepository.getInstance().findById("C1").orElse(null);

        while(true){
            System.out.println("\n===== Meniu =====");
            System.out.println("1. Afișează toate locațiile");
            System.out.println("2. Afișează evenimentele (cronologic)");
            System.out.println("3. Caută un eveniment după nume");
            System.out.println("4. Verifică locuri disponibile pentru un eveniment");
            System.out.println("5. Cumpara un bilet");
            System.out.println("6. Afiseaza biletele mele");
            System.out.println("7. Anuleaza un bilet (Delete)");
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

                        if (client1 != null) {
                            service.buyTicket(client1, eveniment, rand, loc, TicketCategory.STANDARD);
                        } else {
                            System.out.println("Eroare: Clientul nu a fost găsit în baza de date.");
                        }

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
                case 7: {
                    System.out.print("Introdu ID-ul clientului: ");
                    String idClient = scanner.nextLine();

                    service.displayClientTickets(idClient);

                    System.out.print("Introdu ID-ul biletului pe care vrei sa il anulezi: ");
                    String idBilet = scanner.nextLine();

                    service.cancelTicket(idClient, idBilet);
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