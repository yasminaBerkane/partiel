package agenda;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class EventCouverture100 {
        @Test
    void addExceptionThrowsWhenNotRepetitive() {
        Event e = new Event("E",
                LocalDateTime.of(2020, 11, 1, 10, 0),
                Duration.ofMinutes(60));

        assertThrows(IllegalStateException.class, () ->
                e.addException(LocalDate.of(2020, 11, 2))
        );
    }

    @Test
    void getTerminationDateReturnsNull() {
        Event e = new Event("E",
                LocalDateTime.of(2020, 11, 1, 10, 0),
                Duration.ofMinutes(60));

        assertNull(e.getTerminationDate());
    }

    @Test
    void getNumberOfOccurrencesDefaultIsOne() {
        Event e = new Event("E",
                LocalDateTime.of(2020, 11, 1, 10, 0),
                Duration.ofMinutes(60));

        assertEquals(1L, e.getNumberOfOccurrences());
    }

    @Test
    void setTerminationDoesNothingWithoutRepetition_date() {
        Event e = new Event("E",
                LocalDateTime.of(2020, 11, 1, 10, 0),
                Duration.ofMinutes(60));

        // Doit simplement ne pas planter
        e.setTermination(LocalDate.of(2020, 11, 10));
        assertNull(e.getTerminationDate());
    }

    @Test
    void setTerminationDoesNothingWithoutRepetition_count() {
        Event e = new Event("E",
                LocalDateTime.of(2020, 11, 1, 10, 0),
                Duration.ofMinutes(60));

        // Doit simplement ne pas planter
        e.setTermination(5);
        assertEquals(1L, e.getNumberOfOccurrences());
    }

    @Test
    void repetitiveEventBeforeStart() {
        Event e = new Event("Daily",
                LocalDateTime.of(2020, 11, 3, 10, 0),
                Duration.ofMinutes(60));
        e.setRepetition(ChronoUnit.DAYS);

        assertFalse(e.isInDay(LocalDate.of(2020, 11, 2)));
    }

    @Test
    void repetitiveEventAfterTermination() {
        Event e = new Event("Weekly",
                LocalDateTime.of(2020, 11, 1, 10, 0),
                Duration.ofMinutes(60));
        e.setRepetition(ChronoUnit.WEEKS);
        e.setTermination(LocalDate.of(2020, 11, 15));

        // 3 occurrences : 1, 8, 15 novembre
        assertFalse(e.isInDay(LocalDate.of(2020, 11, 22)));
    }

    @Test
    void repetitiveEventOverlappingPreviousDay() {
        Event e = new Event("Overlap",
                LocalDateTime.of(2020, 11, 1, 23, 0),
                Duration.ofMinutes(120));
        e.setRepetition(ChronoUnit.DAYS);

        // chevauche le 2 novembre
        assertTrue(e.isInDay(LocalDate.of(2020, 11, 2)));
    }

    @Test
    void repetitiveEventTerminationByNumber() {
        Event e = new Event("Weekly",
                LocalDateTime.of(2020, 11, 1, 10, 0),
                Duration.ofMinutes(60));
        e.setRepetition(ChronoUnit.WEEKS);
        e.setTermination(3);

        assertTrue(e.isInDay(LocalDate.of(2020, 11, 15))); // 3ème occurrence
        assertFalse(e.isInDay(LocalDate.of(2020, 11, 22))); // dépasse
    }

    @Test
    void repetitiveEventWithException() {
        Event e = new Event("Daily",
                LocalDateTime.of(2020, 11, 1, 10, 0),
                Duration.ofMinutes(60));
        e.setRepetition(ChronoUnit.DAYS);
        e.addException(LocalDate.of(2020, 11, 3));

        assertFalse(e.isInDay(LocalDate.of(2020, 11, 3)));
    }

}
