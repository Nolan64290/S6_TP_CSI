package fr.univ.uppa.reservation;

import java.time.LocalDateTime;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // Création du service de réservation
        ReservationService service = new ReservationService();
        // Lecture de l'entrée utilisateur
        Scanner sc = new Scanner(System.in);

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
                    String user = parts[1];
                    long resourceId = Long.parseLong(parts[2]);
                    LocalDateTime start = LocalDateTime.parse(parts[3]);
                    LocalDateTime end = LocalDateTime.parse(parts[4]);

                    var result = service.createReservation(user,resourceId,start,end);

                    if(result.isOk()) {
                        System.out.println("OK reservationId="+result.value().id());
                    } else {
                        System.out.println("ERR "+result.error());
                    }
                    break;

                // Annule une réservation
                case "cancel":
                    long id = Long.parseLong(parts[1]);
                    var res = service.cancel(id);

                    if(res.isOk()) {
                        System.out.println("OK cancelled");
                    } else {
                        System.out.println("ERR "+res.error());
                    }
                    break;

                default:
                    System.out.println("ERR UNKNOWN_COMMAND");
            }
        }
    }
}