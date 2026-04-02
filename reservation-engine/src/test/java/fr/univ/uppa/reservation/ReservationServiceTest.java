package fr.univ.uppa.reservation;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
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
        // TODO: Given / When / Then
    }

    @Test
    void test_create_boundary_not_conflict() {
        // TODO: Given / When / Then
    }
}