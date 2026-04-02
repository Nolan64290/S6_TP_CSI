package fr.univ.uppa.reservation;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

public final class ReservationCsvStore {

    /**
     * Permet de charger les réservations stockées sur un fichier CSV
     *
     * @param path Fichier à partir duquel seront chargées les réservations
     * @return Retourne une liste de réservations
     */
    public List<Reservation> load(String path){
        List<Reservation> reservations = new ArrayList<>();

        try {
            List<String> lines = Files.readAllLines(Path.of(path));

            if (lines.isEmpty()) {
                return reservations;
            }

            // On saute l'en-tête (ligne 0)
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);

                String[] parts = line.split(";");
                if (parts.length != 6) {
                    continue; // ligne invalide → on ignore
                }

                long id = Long.parseLong(parts[0]);
                String user = parts[1];
                long resourceId = Long.parseLong(parts[2]);
                LocalDateTime start = LocalDateTime.parse(parts[3]);
                LocalDateTime end = LocalDateTime.parse(parts[4]);
                Status status = Status.valueOf(parts[5]);

                Reservation reservation = new Reservation(
                        id, user, resourceId, start, end, status
                );

                reservations.add(reservation);
            }

        } catch (IOException e) {
            System.out.println("ERR IO error while loading file");
        }

        return reservations;
    }

    /**
     * Permet de sauvegarder les réservations dans un fichier CSV
     *
     * @param path Fichier dans lequel seront écrites les réservations
     * @param reservations Liste contenant toutes les réservations
     */
    public void save(String path, List<Reservation> reservations){
        List<String> lines = new ArrayList<>();

        // En-tête obligatoire
        lines.add("id;user;resourceId;start;end;status");

        for (Reservation r : reservations) {
            String line = r.id() + ";" +
                    r.user() + ";" +
                    r.resourceId() + ";" +
                    r.start() + ";" +
                    r.end() + ";" +
                    r.status();

            lines.add(line);
        }

        try {
            Files.write(Path.of(path), lines);
        } catch (IOException e) {
            System.out.println("ERR IO error while saving file");
        }
    }
}
