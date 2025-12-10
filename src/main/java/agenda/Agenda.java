package agenda;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Description : An agenda that stores events
 */
public class Agenda {

    private final List<Event> events = new ArrayList<>();

    /**
     * Adds an event to this agenda
     *
     * @param e the event to add
     */
    public void addEvent(Event e) {
        this.events.add(e);
    }

    /**
     * Computes the events that occur on a given day
     *
     * @param day the day toi test
     * @return a list of events that occur on that day
     */
    public List<Event> eventsInDay(LocalDate day) {
        List<Event> eventsToday = new ArrayList<>();
        for (Event event : events) {
            if (event.isInDay(day)) {
                eventsToday.add(event);
            }
        }
        return eventsToday;
    }

        /**
     * Trouver les événements de l'agenda en fonction de leur titre
     * @param title le titre à rechercher
     * @return les événements qui ont le même titre
     */
    public List<Event> findByTitle(String title) {
        List<Event> foundEvents = new ArrayList<>();
        for (Event event : events) {
            if (event.getTitle().equals(title)) {
                foundEvents.add(event);
            }
        }
        return foundEvents;
    }
    
    /**
     * Déterminer s’il y a de la place dans l'agenda pour un événement (aucun autre événement au même moment)
     * @param e L'événement à tester (on se limitera aux événements sans répétition)
     * @return vrai s’il y a de la place dans l'agenda pour cet événement
     */
    public boolean isFreeFor(Event e) {
        LocalDateTime start = e.getStart();
        LocalDateTime end = start.plus(e.getDuration());

        for (Event existing : events) {
            if (existing == e) continue;

            LocalDateTime existingStart = existing.getStart();
            LocalDateTime existingEnd = existingStart.plus(existing.getDuration());

            if (start.isBefore(existingEnd) && end.isAfter(existingStart)) { // on regarde si y'a pas chevauchement
                return false;
            }
        }
        return true;
    }
}
