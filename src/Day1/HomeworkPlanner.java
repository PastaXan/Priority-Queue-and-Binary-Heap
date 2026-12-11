package Day1;

import edu.princeton.cs.algs4.MinPQ;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * A homework planner that always tells you what to work on next.
 * It is a thin wrapper around a priority queue of Assignments.
 *
 * Fill in every method marked TODO. Use the MinPQ methods:
 *     insert(x), delMin(), min(), isEmpty(), size()
 */
public class HomeworkPlanner {

    // Day 2: change MinPQ to Day2.MyMinPQ here (and in the constructor).
    private Day2.MyMinPQ<Assignment> pq;

    /** Create an empty planner. */
    public HomeworkPlanner() {
        // TODO: create a new, empty MinPQ and save it in pq
        pq = new Day2.MyMinPQ<>();
    }

    /** Add an assignment to the planner. */
    public void add(Assignment a) {
        // TODO: throw an IllegalArgumentException if a is null,
        //       otherwise insert it into the priority queue
        if(a==null){throw new IllegalArgumentException("Bad add");}
        pq.insert(a);
    }

    /** Return the most urgent assignment WITHOUT removing it. */
    public Assignment peekNext() {
        // TODO
        return pq.min();
    }

    /** Remove and return the most urgent assignment (you finished it!). */
    public Assignment finishNext() {
        return pq.delMin();
    }

    public int size() {
        return pq.size();      // TODO
    }

    public boolean isEmpty() {
        return pq.isEmpty();   // TODO
    }

    /**
     * Return every assignment, most urgent first, WITHOUT losing any of them.
     * When this method finishes, the planner must still hold every assignment.
     */
    public List<Assignment> inOrder() {
        List<Assignment> result = new ArrayList<Assignment>();
        // TODO: Step 1 - take every assignment out of pq (most urgent first)
        //                and add it to result.
        while (!pq.isEmpty()){
            result.add(pq.delMin());
        }
        // TODO: Step 2 - put every assignment back into pq,
        //                so the planner is not empty afterwards.
        for(Assignment a:result){
            pq.insert(a);
        }
        return result;
    }

    // ===================================================================
    // PROVIDED: everything below this line. You do not need to change it.
    // ===================================================================

    /**
     * Build a planner from a text file. Each line looks like:
     *     course,title,daysUntilDue,hours
     * Blank lines and lines starting with # are skipped.
     */
    public static HomeworkPlanner fromFile(String filename) {
        HomeworkPlanner planner = new HomeworkPlanner();
        try (Scanner in = new Scanner(new File(filename))) {
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split(",");
                planner.add(new Assignment(parts[0].trim(), parts[1].trim(),
                        Integer.parseInt(parts[2].trim()),
                        Integer.parseInt(parts[3].trim())));
            }
        } catch (FileNotFoundException e) {
            throw new IllegalArgumentException("Could not find file: " + filename);
        }
        return planner;
    }

    /** An interactive menu so you can use your planner for real. */
    public static void main(String[] args) {
        String filename = (args.length > 0) ? args[0] : "assignments.txt";
        HomeworkPlanner planner = fromFile(filename);
        Scanner keyboard = new Scanner(System.in);

        System.out.println("Loaded " + planner.size() + " assignments from " + filename);
        while (true) {
            System.out.println();
            System.out.println("1) What should I work on next?");
            System.out.println("2) I finished it!");
            System.out.println("3) Add a new assignment");
            System.out.println("4) Show my whole plan");
            System.out.println("5) Quit");
            System.out.print("> ");
            if (!keyboard.hasNextLine()) break;
            String choice = keyboard.nextLine().trim();

            if (choice.equals("1")) {
                if (planner.isEmpty()) System.out.println("Nothing left. Go outside!");
                else System.out.println("Next up: " + planner.peekNext());
            } else if (choice.equals("2")) {
                if (planner.isEmpty()) System.out.println("Nothing left. Go outside!");
                else System.out.println("Done: " + planner.finishNext());
            } else if (choice.equals("3")) {
                System.out.print("Course: ");
                String course = keyboard.nextLine().trim();
                System.out.print("Title: ");
                String title = keyboard.nextLine().trim();
                System.out.print("Days until due: ");
                int days = Integer.parseInt(keyboard.nextLine().trim());
                System.out.print("Estimated hours: ");
                int hours = Integer.parseInt(keyboard.nextLine().trim());
                planner.add(new Assignment(course, title, days, hours));
                System.out.println("Added. Next up is now: " + planner.peekNext());
            } else if (choice.equals("4")) {
                int i = 1;
                for (Assignment a : planner.inOrder()) {
                    System.out.println(i + ". " + a);
                    i++;
                }
            } else if (choice.equals("5")) {
                break;
            }
        }
    }
}
