package fr.univ.uppa.reservation;

import java.time.LocalDateTime;
import java.util.*;

public class Main {

    public static void main(String[] args) {

        // Création du service de réservation
        ReservationService service = new ReservationService();
        // Création du service de sauvegarde CSV
        ReservationCsvStore store = new ReservationCsvStore();
        // Lecture de l'entrée utilisateur
        Scanner sc = new Scanner(System.in);

        long resourceId;
        String user;

        while(true) {

            String line = sc.nextLine();
            String[] parts = line.split(" ");

            switch(parts[0]) {

                // Quitte le programme
                case "quit":
                    return;

                // Liste les ressources
                case "resources":
                    System.out.println("OK resources=1,2");
                    break;

                // Liste toutes les réservations
                case "reservations":
                    service.listReservations().forEach(System.out::println);
                    break;

                // Crée une réservation
                case "reserve":
                    user = parts[1];
                    resourceId = Long.parseLong(parts[2]);
                    LocalDateTime start = LocalDateTime.parse(parts[3]);
                    LocalDateTime end = LocalDateTime.parse(parts[4]);

                    var result = service.createReservation(user,resourceId,start,end);

                    if(result.isOk()) {
                        System.out.println("OK reservationId="+result.value().id());
                    } else {
                        System.out.println("ERR "+result.error() + " overlap");
                    }
                    break;

                // Annule une réservation
                case "cancel":
                    long id = Long.parseLong(parts[1]);
                    var res = service.cancel(id);

                    if(res.isOk()) {
                        System.out.println("OK cancelled");
                    } else {
                        System.out.println("ERR "+res.error() + " reservationId=" + id);
                    }
                    break;

                // Sauvegarde dans reservations.csv
                case "save":
                    store.save("reservations.csv", service.listReservations());
                    System.out.println("OK saved");
                    break;

                // Chargement de reservations.csv
                case "load":
                    List<Reservation> loaded = store.load("reservations.csv");
                    service.replaceReservations(loaded);
                    System.out.println("OK loaded=" + loaded.size());
                    break;

                    // Recherche par User
                case "findByUser":
                    user = parts[1];
                    List<Reservation> byUser = service.findByUser(user);
                    System.out.println("OK count=" + byUser.size());
                    break;

                // Recherche par Ressource
                case "findByResource":
                    resourceId = Long.parseLong(parts[1]);
                    List<Reservation> byRes = service.findByResource(resourceId);
                    System.out.println("OK count=" + byRes.size());
                    break;

                default:
                    System.out.println("ERR UNKNOWN_COMMAND");
            }
        }
    }
}