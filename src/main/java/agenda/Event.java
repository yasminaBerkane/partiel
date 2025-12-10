package agenda;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Event {

    /**
     * The myTitle of this event
     */
    private String myTitle;
    
    /**
     * The starting time of the event
     */
    private LocalDateTime myStart;

    /**
     * The durarion of the event 
     */
    private Duration myDuration;

    private Repetition myRepetition;


    /**
     * Constructs an event
     *
     * @param title the title of this event
     * @param start the start time of this event
     * @param duration the duration of this event
     */
    public Event(String title, LocalDateTime start, Duration duration) {
        this.myTitle = title;
        this.myStart = start;
        this.myDuration = duration;
    }

    public String getTitle() {
        return myTitle;
    }

    public LocalDateTime getStart() {
        return myStart;
    }

    public LocalDateTime getEnd() {
        return myStart.plus(myDuration);
    }

    public Repetition getRepetition() {
        return myRepetition;
    }

    public void setRepetition(ChronoUnit frequency) {
        this.myRepetition = new Repetition(frequency);
    }

    public void addException(LocalDate date) {
        if (this.myRepetition == null) {
            throw new IllegalStateException("Ce n'est pas un événement répétitif");
        }
        this.myRepetition.addException(date);
    }

    public void setTermination(LocalDate terminationInclusive) {
        if (this.myRepetition != null) {
            Termination myTermination = new Termination(myStart.toLocalDate(), myRepetition.getFrequency(), terminationInclusive);
            this.myRepetition.setTermination(myTermination);
        }
    }

    public void setTermination(long numberOfOccurrences) {
        if (this.myRepetition != null) {
            Termination myTermination = new Termination(myStart.toLocalDate(), myRepetition.getFrequency(), numberOfOccurrences);
            this.myRepetition.setTermination(myTermination);
        }
    }

    public long getNumberOfOccurrences() {
        if (this.myRepetition != null && this.myRepetition.getTermination() != null) {
            return this.myRepetition.getTermination().numberOfOccurrences();
        }
        return 1L;
    }

    public LocalDate getTerminationDate() {
        if (myRepetition != null && myRepetition.getTermination() != null) {
            return myRepetition.getTermination().terminationDateInclusive();
        }
        return null;
    }

    /**
     * Tests if an event occurs on a given day
     *
     * @param aDay the day to test
     * @return true if the event occurs on that day, false otherwise
     */
    public boolean isInDay(LocalDate aDay) {
        LocalDateTime dayStart = aDay.atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1);

        // Cas événement simple
        if (myRepetition == null) {
            LocalDateTime eventEnd = myStart.plus(myDuration);
            return myStart.isBefore(dayEnd) && eventEnd.isAfter(dayStart);
        }
        if (myRepetition.isException(aDay)) {
            return false;
        }

        // Cas événement répétitif
        LocalDate startDate = myStart.toLocalDate();
        ChronoUnit f = myRepetition.getFrequency();
        if (aDay.isBefore(startDate)) return false;
        long diff = f.between(startDate, aDay);
        long[] candidates = { diff - 1, diff };

        for (long n : candidates) {
            if (n < 0) continue;
            Termination term = myRepetition.getTermination();
            if (term != null && n >= term.numberOfOccurrences()) {
                continue;
            }
            LocalDate occDate = startDate.plus(n, f);
            if (term != null && term.terminationDateInclusive() != null &&
                    occDate.isAfter(term.terminationDateInclusive())) {
                continue;
            }
            if (myRepetition.isException(occDate)) continue;
            LocalDateTime occStart = LocalDateTime.of(occDate, myStart.toLocalTime());
            LocalDateTime occEnd = occStart.plus(myDuration);
            if (occStart.isBefore(dayEnd) && occEnd.isAfter(dayStart)) {
                return true;
            }
        }
        return false;
    }
   
    /**
     * @return the myDuration
     */
    public Duration getDuration() {
        return myDuration;
    }

    @Override
    public String toString() {
        return "Event{title='%s', start=%s, duration=%s}".formatted(myTitle, myStart, myDuration);
    }
}
