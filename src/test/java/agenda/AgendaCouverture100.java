package agenda;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AgendaCouverture100 {
    private Agenda agenda;
    private Event event1;
    private Event event2;

    @BeforeEach
    void setUp() {
        agenda = new Agenda();

        event1 = new Event("Math", LocalDateTime.of(2020, 11, 1, 10, 0),
                Duration.ofMinutes(60));

        event2 = new Event("Sport", LocalDateTime.of(2020, 11, 1, 11, 0),
                Duration.ofMinutes(60));

        agenda.addEvent(event1);
        agenda.addEvent(event2);
    }

    @Test
    void testFindByTitle() {
        assertEquals(1, agenda.findByTitle("Math").size());
        assertEquals(event1, agenda.findByTitle("Math").get(0));
    }

    @Test
    void testFindByTitleNotFound() {
        assertTrue(agenda.findByTitle("Inconnu").isEmpty());
    }

    @Test
    void testIsFreeForTrue() {
        Event e = new Event("Libre",
                LocalDateTime.of(2020, 11, 1, 12, 0),
                Duration.ofMinutes(30));

        assertTrue(agenda.isFreeFor(e));
    }

    @Test
    void testIsFreeForFalse() {
        Event e = new Event("Conflit",
                LocalDateTime.of(2020, 11, 1, 10, 30),
                Duration.ofMinutes(30));

        assertFalse(agenda.isFreeFor(e));
    }

    @Test
    void testIsFreeForWhenSameEventIsIgnored() {
        Agenda a = new Agenda();

        Event e = new Event("Test",
                LocalDateTime.of(2020, 11, 1, 10, 0),
                Duration.ofMinutes(60));

        a.addEvent(e);

        // On vérifie que l'événement n'entre pas en conflit avec lui-même
        assertTrue(a.isFreeFor(e));
    }
}
