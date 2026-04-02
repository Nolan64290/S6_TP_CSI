package fr.univ.uppa.reservation;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class ReservationServiceTest {

    @Test
    void test_create_ok() {
        // TODO: Given / When / Then
        // Given
        ReservationService service = new ReservationService();
        LocalDateTime start = LocalDateTime.of(2025,1,1,10,0);
        LocalDateTime end = LocalDateTime.of(2025,1,1,11,0);

        // When
        var result = service.createReservation("Alice", 1,start,end);

        // Then
        assertTrue(result.isOk());
        assertEquals(1, result.value().id());
    }

    @Test
    void test_create_overlap_conflict() {

        ReservationService service = new ReservationService();

        LocalDateTime start1 = LocalDateTime.of(2025,1,1,10,0);
        LocalDateTime end1 = LocalDateTime.of(2025,1,1,11,0);

        service.createReservation("Alice", 1,start1,end1);

        LocalDateTime start2 = LocalDateTime.of(2025,1,1,10,30);
        LocalDateTime end2 = LocalDateTime.of(2025,1,1,11,30);

        var result = service.createReservation("Alice", 1,start2,end2);

        assertEquals(ErrorCode.CONFLICT, result.error());
    }

    @Test
    void test_create_boundary_not_conflict() {
        // TODO: Given / When / Then
        // Given
        ReservationService service = new ReservationService();

        LocalDateTime start1 = LocalDateTime.of(2025,1,1,10,0);
        LocalDateTime end1 = LocalDateTime.of(2025,1,1,11,0);

        service.createReservation("Alice", 1,start1,end1);

        LocalDateTime start2 = LocalDateTime.of(2025,1,1,11,0);
        LocalDateTime end2 = LocalDateTime.of(2025,1,1,12,0);

        // When
        var result = service.createReservation("Alice", 1, start2, end2);

        // Then
        assertTrue(result.isOk());
    }

    @Test // Test de vérification d'annulation de réservation
    void test_cancel_frees_slot() {
        // Given
        ReservationService service = new ReservationService();

        var start1 = LocalDateTime.of(2026,2,10,10,0);
        var end1 = LocalDateTime.of(2026,2,10,11,0);

        var start2 = LocalDateTime.of(2026,2,10,10,30);
        var end2 = LocalDateTime.of(2026,2,10,11,30);

        // When
        var r1 = service.createReservation("Alice",1,start1,end1);
        service.cancel(r1.value().id());

        var result = service.createReservation("Bob",1,start2,end2);

        // Then
        assertTrue(result.isOk());  // ← doit maintenant passer
    }

    @Test
    void saveAndLoadShouldPreserveReservations() {
        ReservationService service = new ReservationService();
        ReservationCsvStore store = new ReservationCsvStore();

        // Given
        service.createReservation("Alice", 1,
                LocalDateTime.parse("2026-03-20T10:00"),
                LocalDateTime.parse("2026-03-20T11:00"));

        // When
        store.save("test.csv", service.listReservations());
        List<Reservation> loaded = store.load("test.csv");

        // Then
        assertEquals(1, loaded.size());
        assertEquals("Alice", loaded.get(0).user());
    }

    @Test
    void cancelledReservationShouldStayCancelledAfterLoad() {
        ReservationService service = new ReservationService();
        ReservationCsvStore store = new ReservationCsvStore();

        // Given
        var res = service.createReservation("Bob", 1,
                LocalDateTime.parse("2026-03-20T10:00"),
                LocalDateTime.parse("2026-03-20T11:00"));

        service.cancel(res.value().id());

        // When
        store.save("test.csv", service.listReservations());
        List<Reservation> loaded = store.load("test.csv");

        // Then
        assertEquals(Status.CANCELLED, loaded.get(0).status());
    }

    @Test
    void findByUserShouldReturnCorrectReservations() {
        ReservationService service = new ReservationService();

        // Given
        service.createReservation("Alice", 1,
                LocalDateTime.parse("2026-03-20T10:00"),
                LocalDateTime.parse("2026-03-20T11:00"));

        service.createReservation("Bob", 2,
                LocalDateTime.parse("2026-03-20T12:00"),
                LocalDateTime.parse("2026-03-20T13:00"));

        // When
        List<Reservation> result = service.findByUser("Alice");

        // Then
        assertEquals(1, result.size());
        assertEquals("Alice", result.get(0).user());
    }

    @Test
    void findByResourceShouldReturnCorrectReservations() {
        ReservationService service = new ReservationService();

        // Given
        service.createReservation("Alice", 1,
                LocalDateTime.parse("2026-03-20T10:00"),
                LocalDateTime.parse("2026-03-20T11:00"));

        service.createReservation("Bob", 2,
                LocalDateTime.parse("2026-03-20T12:00"),
                LocalDateTime.parse("2026-03-20T13:00"));

        // When
        List<Reservation> result = service.findByResource(1);

        // Then
        assertEquals(1, result.size());
        assertEquals("Alice", result.get(0).user());
    }

    @Test
    void afterLoadConflictShouldStillBeDetected() {
        ReservationService service = new ReservationService();
        ReservationCsvStore store = new ReservationCsvStore();

        // Given
        service.createReservation("Alice", 1,
                LocalDateTime.parse("2026-03-20T10:00"),
                LocalDateTime.parse("2026-03-20T11:00"));

        store.save("test.csv", service.listReservations());

        // When
        List<Reservation> loaded = store.load("test.csv");
        service.replaceReservations(loaded);

        var result = service.createReservation("Bob", 1,
                LocalDateTime.parse("2026-03-20T10:30"),
                LocalDateTime.parse("2026-03-20T11:30"));

        // Then
        assertFalse(result.isOk());
        assertEquals(ErrorCode.CONFLICT, result.error());
    }

    @Test
    void cancelledReservationShouldNotBlockAfterLoad() {
        ReservationService service = new ReservationService();
        ReservationCsvStore store = new ReservationCsvStore();

        // Given
        var res = service.createReservation("Alice", 1,
                LocalDateTime.parse("2026-03-20T10:00"),
                LocalDateTime.parse("2026-03-20T11:00"));

        service.cancel(res.value().id());

        store.save("test.csv", service.listReservations());

        // When
        List<Reservation> loaded = store.load("test.csv");
        service.replaceReservations(loaded);

        var result = service.createReservation("Bob", 1,
                LocalDateTime.parse("2026-03-20T10:30"),
                LocalDateTime.parse("2026-03-20T11:30"));

        // Then
        assertTrue(result.isOk());
    }

    @Test
    void nextIdShouldBeCorrectAfterLoad() {
        ReservationService service = new ReservationService();
        ReservationCsvStore store = new ReservationCsvStore();

        // Given
        service.createReservation("Alice", 1,
                LocalDateTime.parse("2026-03-20T10:00"),
                LocalDateTime.parse("2026-03-20T11:00"));

        store.save("test.csv", service.listReservations());

        // When
        List<Reservation> loaded = store.load("test.csv");
        service.replaceReservations(loaded);

        var result = service.createReservation("Bob", 1,
                LocalDateTime.parse("2026-03-20T12:00"),
                LocalDateTime.parse("2026-03-20T13:00"));

        // Then
        assertEquals(2, result.value().id());
    }
}