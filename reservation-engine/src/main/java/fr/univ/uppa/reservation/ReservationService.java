package fr.univ.uppa.reservation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class ReservationService {

    private final List<Reservation> reservations = new ArrayList<>();
    private long nextId = 1;

    /**
     * Permet de vérifier l'existence d'une ressource
     *
     * @param resourceId Identifiant de ressource
     * @return Retourne vrai si la ressource existe
     */
    private static boolean resourceExists(long resourceId) {
        return resourceId == 1L || resourceId == 2L;
    }

    /**
     * Permet de récupérer la liste des réservations
     *
     * @return Retourne une copie de la liste reservations
     */
    public List<Reservation> listReservations() {
        return List.copyOf(reservations);
    }

    /**
     * Fonction qui permet de créer une réservation
     *
     * @param user Nom d'utilisateur
     * @param resourceId Identifiant de ressource
     * @param start Début de la réservation
     * @param end Fin de la réservation
     * @return Retourne Result.ok si la réservation a été créé, Result.fail sinon
     */
    public Result<Reservation> createReservation(String user, long resourceId, LocalDateTime start, LocalDateTime end) {
        // Rule 1 - validate time: start < end
        if (!start.isBefore(end)) {
            return Result.fail(ErrorCode.INVALID_TIME);
        }
        // Rule 2 - validate resource exists (1 or 2)
        if (!resourceExists(resourceId)) {
            return Result.fail(ErrorCode.RESOURCE_NOT_FOUND);
        }
        // Rule 3 - check overlap on same resource
        for (Reservation r : reservations) {
            if (r.resourceId() == resourceId && r.status() == Status.CONFIRMED && overlap(start, end, r.start(), r.end())) {
                return Result.fail(ErrorCode.CONFLICT);
            }
        }
        // ok -> store new reservation and return ok
        Reservation res = new Reservation(nextId++, user, resourceId, start, end, Status.CONFIRMED);
        reservations.add(res);
        return Result.ok(res);
    }

    /**
     * Fonction qui permet de vérifier qu'il n'y ait pas d'overlap
     *
     * @param s1 Début du premier créneau
     * @param e1 Fin du premier créneau
     * @param s2 Début du deuxième créneau
     * @param e2 Fin du deuxième créneau
     * @return Retourne vrai si les créneaux ne se chevauchent pas
     */
    static boolean overlap(LocalDateTime s1, LocalDateTime e1, LocalDateTime s2, LocalDateTime e2) {
        // s1 < e2 AND s2 < e1
        return s1.isBefore(e2) && s2.isBefore(e1);
    }

    /**
     * Fonction qui permet de changer le statut d'une réservation de CONFIRMED à CANCELLED
     *
     * @param reservationId Identifiant de réservation
     * @return Retourne Result.ok si la réservation a été annulé, Result.fail sinon
     */
    public Result<Reservation> cancel(long reservationId) {
        for (int i = 0; i < reservations.size(); i++) {
            Reservation r = reservations.get(i);
            if (r.id() == reservationId) {
                Reservation cancelled = new Reservation(r.id(), r.user(), r.resourceId(), r.start(), r.end(), Status.CANCELLED);
                reservations.set(i, cancelled);
                return Result.ok(cancelled);
            }
        }
        return Result.fail(ErrorCode.NOT_FOUND);
    }

    /**
     * Fonction qui permet de rechercher les réservations par utilisateurs
     *
     * @param user Nom de l'utilisateur recherché
     * @return Retourne la liste des réservations avec l'utilisateur recherché
     */
    public List<Reservation> findByUser(String user){
        return reservations.stream()
                .filter(r->r.user().equals(user))
                .toList();
    }

    /**
     * Fonction qui permet de rechercher les réservations par identifiant de ressource
     *
     * @param resourceId Identifiant de la ressource recherchée
     * @return Retourne la liste des réservations avec l'identifiant de ressource recherché
     */
    public List<Reservation> findByResource(long resourceId){
        return reservations.stream()
                .filter(r -> r.resourceId() == resourceId)
                .toList();
    }

    /**
     * Permet de remplacer la liste des réservations par la liste en paramètre
     *
     * @param loadedReservations Liste utilisée pour remplacer l'actuelle
     */
    public void replaceReservations(List<Reservation> loadedReservations){
        reservations.clear();
        reservations.addAll(loadedReservations);
        nextId = loadedReservations.stream()
                .mapToLong(Reservation::id)
                .max()
                .orElse(0)+1;
    }
}
