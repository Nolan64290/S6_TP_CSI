package fr.univ.uppa.reservation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class ReservationService {

    private static boolean resourceExists(long resourceId) {
        return resourceId == 1L || resourceId == 2L;
    }

    private final List<Reservation> reservations = new ArrayList<>();
    private long nextId = 1;

    public List<Reservation> listReservations() {
        return List.copyOf(reservations);
    }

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

    static boolean overlap(LocalDateTime s1, LocalDateTime e1, LocalDateTime s2, LocalDateTime e2) {
        // s1 < e2 AND s2 < e1
        return s1.isBefore(e2) && s2.isBefore(e1);
    }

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
}
