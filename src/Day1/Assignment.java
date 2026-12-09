package Day1;

/**
 * One homework assignment. Assignments are Comparable so a priority queue
 * can decide which one is most urgent.
 *
 * Lower priority number = more urgent = comes out of the MinPQ first.
 *
 * Fill in every method marked TODO. Follow the handout:
 *   Part A: priority = daysUntilDue
 *   Part B: priority = daysUntilDue - hours, calculated ONCE and saved
 */
public class Assignment implements Comparable<Assignment> {

    private String course;
    private String title;
    private int daysUntilDue;
    private int hours;          // estimated hours of work
    // Part B: add a field here to save (cache) the priority.
    private int priority;

    // ---------------------------------------------------------------
    // PROVIDED: do not change.
    // Counts how many times a priority is calculated. The tests use this
    // to check that you calculate it ONCE (in the constructor) and cache it.
    static int priorityCalculations = 0;

    private static int computePriority(int daysUntilDue, int hours) {
        priorityCalculations++;
        // If you work 1 hour per day, this is the latest day you can start.
        return daysUntilDue - hours;
    }
    // ---------------------------------------------------------------

    public Assignment(String cours, String titl, int daysUntilDu, int hour) {
        // TODO 1: throw an IllegalArgumentException if course or title is null,
        //         or if daysUntilDue or hours is negative.
        if(cours==null||titl==null||daysUntilDu<0||hour<0){throw new IllegalArgumentException("PROBLEM ALERT ALERT");}

        // TODO 2: save the four parameters into the fields.
        course = cours;
        title = titl;
        daysUntilDue = daysUntilDu;
        hours=hour;

        // Part B TODO: call computePriority(...) ONE time and save the result.
        priority = computePriority(daysUntilDu,hour);
    }

    public String getCourse() {
        return course;   // TODO
    }

    public String getTitle() {
        return title;   // TODO
    }

    public int getDaysUntilDue() {
        return daysUntilDue;      // TODO
    }

    public int getHours() {
        return hours;      // TODO
    }

    /** Part A: return daysUntilDue.  Part B: return the cached priority. */
    public int getPriority() {
        return priority;      // TODO
    }

    /**
     * Compare by priority.
     * Return a negative number if this assignment is MORE urgent (smaller priority),
     * a positive number if it is LESS urgent, and 0 if they tie.
     */
    @Override
    public int compareTo(Assignment other) {
        return (getPriority()-other.getPriority());      // TODO
    }

    // PROVIDED
    @Override
    public String toString() {
        return String.format("[priority %3d]  %-10s %-28s due in %2d days, ~%d hrs",
                getPriority(), course, title, daysUntilDue, hours);
    }
}
