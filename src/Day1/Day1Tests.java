package Day1;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

/**
 * Tests for Day 1: Priority Queue Planner.
 * Run this class's main method. Each test prints PASS or FAIL.
 *
 * Part A tests should pass once you finish Part A (and keep passing after Part B).
 * Part B tests will FAIL until you finish Part B. That is expected.
 *
 * You do not need to change this file.
 */
public class Day1Tests {

    public static void main(String[] args) {
        System.out.println("===== PART A: Assignment + Planner basics =====");
        test("A1  constructor stores course, title, days, hours", Day1Tests::testGetters);
        test("A2  constructor rejects bad input", Day1Tests::testBadInput);
        test("A3  compareTo agrees with getPriority()", Day1Tests::testCompareTo);
        test("A4  new planner is empty", Day1Tests::testEmptyPlanner);
        test("A5  add() grows size, peekNext() does not remove", Day1Tests::testAddAndPeek);
        test("A6  add(null) throws IllegalArgumentException", Day1Tests::testAddNull);
        test("A7  peekNext()/finishNext() on empty planner throw", Day1Tests::testEmptyThrows);
        test("A8  finishNext() returns most urgent first (100 random)", Day1Tests::testRandomOrder);
        test("A9  inOrder() is sorted and keeps every assignment", Day1Tests::testInOrder);
        test("A10 fromFile() loads all 8 assignments", Day1Tests::testFromFile);

        System.out.println();
        System.out.println("===== PART B: computed + cached priority =====");
        test("B1  getPriority() == daysUntilDue - hours", Day1Tests::testFormula);
        test("B2  priority is calculated once and cached", Day1Tests::testCaching);
        test("B3  assignments.txt comes out in the right order", Day1Tests::testFileOrder);
        test("B4  a new urgent assignment jumps to the front", Day1Tests::testJumpToFront);

        System.out.println();
        System.out.println("Passed " + passed + " of " + (passed + failed) + " tests.");
    }

    // ------------------------------ Part A ------------------------------

    static void testGetters() {
        Assignment a = new Assignment("Math", "Problem set 7", 4, 1);
        check(a.getCourse().equals("Math"), "getCourse() should be \"Math\" but was \"" + a.getCourse() + "\"");
        check(a.getTitle().equals("Problem set 7"), "getTitle() returned \"" + a.getTitle() + "\"");
        check(a.getDaysUntilDue() == 4, "getDaysUntilDue() should be 4 but was " + a.getDaysUntilDue());
        check(a.getHours() == 1, "getHours() should be 1 but was " + a.getHours());
    }

    static void testBadInput() {
        expectThrows(IllegalArgumentException.class, () -> new Assignment(null, "x", 1, 1), "null course");
        expectThrows(IllegalArgumentException.class, () -> new Assignment("x", null, 1, 1), "null title");
        expectThrows(IllegalArgumentException.class, () -> new Assignment("x", "y", -1, 1), "negative days");
        expectThrows(IllegalArgumentException.class, () -> new Assignment("x", "y", 1, -1), "negative hours");
    }

    static void testCompareTo() {
        Random rnd = new Random(1);
        for (int i = 0; i < 200; i++) {
            Assignment a = randomAssignment(rnd);
            Assignment b = randomAssignment(rnd);
            int expected = Integer.signum(Integer.compare(a.getPriority(), b.getPriority()));
            int actual = Integer.signum(a.compareTo(b));
            check(expected == actual, "priority " + a.getPriority() + " vs " + b.getPriority()
                    + ": compareTo should be " + word(expected) + " but was " + word(actual));
            check(Integer.signum(b.compareTo(a)) == -actual,
                    "a.compareTo(b) and b.compareTo(a) should have opposite signs");
        }
    }

    static void testEmptyPlanner() {
        HomeworkPlanner p = new HomeworkPlanner();
        check(p.isEmpty(), "isEmpty() should be true for a new planner");
        check(p.size() == 0, "size() should be 0 but was " + p.size());
    }

    static void testAddAndPeek() {
        HomeworkPlanner p = new HomeworkPlanner();
        Assignment a = new Assignment("Math", "Set 1", 5, 1);
        p.add(a);
        check(p.size() == 1, "size() should be 1 after one add, but was " + p.size());
        check(!p.isEmpty(), "isEmpty() should be false after add");
        check(p.peekNext() == a, "peekNext() should return the only assignment");
        check(p.size() == 1, "peekNext() should NOT remove anything (size changed to " + p.size() + ")");
    }

    static void testAddNull() {
        HomeworkPlanner p = new HomeworkPlanner();
        expectThrows(IllegalArgumentException.class, () -> p.add(null), "add(null)");
    }

    static void testEmptyThrows() {
        HomeworkPlanner p = new HomeworkPlanner();
        expectThrows(NoSuchElementException.class, p::peekNext, "peekNext() on empty planner");
        expectThrows(NoSuchElementException.class, p::finishNext, "finishNext() on empty planner");
    }

    static void testRandomOrder() {
        Random rnd = new Random(42);
        HomeworkPlanner p = new HomeworkPlanner();
        for (int i = 0; i < 100; i++) p.add(randomAssignment(rnd));
        int last = Integer.MIN_VALUE;
        for (int i = 0; i < 100; i++) {
            Assignment a = p.finishNext();
            check(a.getPriority() >= last, "finishNext() #" + (i + 1) + " had priority " + a.getPriority()
                    + ", which is smaller than the previous one (" + last + ")");
            last = a.getPriority();
        }
        check(p.isEmpty(), "planner should be empty after removing all 100");
    }

    static void testInOrder() {
        Random rnd = new Random(7);
        HomeworkPlanner p = new HomeworkPlanner();
        for (int i = 0; i < 20; i++) p.add(randomAssignment(rnd));
        List<Assignment> list = p.inOrder();
        check(list != null, "inOrder() returned null");
        check(list.size() == 20, "inOrder() should return 20 assignments but returned " + list.size());
        for (int i = 1; i < list.size(); i++) {
            check(list.get(i - 1).getPriority() <= list.get(i).getPriority(),
                    "inOrder() is not sorted at position " + i);
        }
        check(p.size() == 20, "after inOrder() the planner should still have 20 assignments, but has " + p.size());
        check(p.peekNext().getPriority() == list.get(0).getPriority(),
                "after inOrder(), peekNext() should still return the most urgent assignment");
    }

    static void testFromFile() {
        HomeworkPlanner p = HomeworkPlanner.fromFile("assignments.txt");
        check(p.size() == 8, "expected 8 assignments from assignments.txt but got " + p.size()
                + " (is assignments.txt in the folder your program runs from?)");
    }

    // ------------------------------ Part B ------------------------------

    static void testFormula() {
        int[][] cases = { {10, 8, 2}, {4, 1, 3}, {1, 1, 0}, {3, 5, -2} };
        for (int[] c : cases) {
            Assignment a = new Assignment("X", "Y", c[0], c[1]);
            check(a.getPriority() == c[2], "days=" + c[0] + ", hours=" + c[1] + ": priority should be "
                    + c[2] + " but was " + a.getPriority());
        }
    }

    static void testCaching() {
        int before = Assignment.priorityCalculations;
        Assignment a = new Assignment("CS", "8-puzzle", 10, 8);
        Assignment b = new Assignment("Math", "Set 7", 4, 1);
        int afterConstructors = Assignment.priorityCalculations;
        check(afterConstructors - before == 2, "the constructor should call computePriority() exactly once "
                + "(2 assignments made, but it was called " + (afterConstructors - before) + " times)");
        for (int i = 0; i < 1000; i++) {
            a.compareTo(b);
            a.getPriority();
        }
        int calls = Assignment.priorityCalculations - afterConstructors;
        check(calls == 0, "compareTo()/getPriority() recalculated the priority " + calls
                + " times. Save it in a field in the constructor instead.");
    }

    static void testFileOrder() {
        String[] expected = { "History", "Spanish", "CS", "Math", "Biology", "English", "Chemistry", "Art" };
        HomeworkPlanner p = HomeworkPlanner.fromFile("assignments.txt");
        for (int i = 0; i < expected.length; i++) {
            String got = p.finishNext().getCourse();
            check(got.equals(expected[i]), "item #" + (i + 1) + " should be " + expected[i] + " but was " + got);
        }
    }

    static void testJumpToFront() {
        HomeworkPlanner p = HomeworkPlanner.fromFile("assignments.txt");
        p.finishNext();   // History
        p.finishNext();   // Spanish
        p.add(new Assignment("Physics", "Lab write-up", 5, 5));   // priority 0
        check(p.peekNext().getCourse().equals("Physics"),
                "Physics (priority 0) should be next, but peekNext() returned " + p.peekNext().getCourse());
        check(p.size() == 7, "size should be 7 but was " + p.size());
    }

    // ----------------------------- helpers ------------------------------

    private static int passed = 0;
    private static int failed = 0;

    interface TestBody { void run() throws Exception; }

    static void test(String name, TestBody body) {
        try {
            body.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable e) {
            failed++;
            String msg = (e instanceof AssertionError) ? e.getMessage() : e.toString();
            System.out.println("FAIL  " + name);
            System.out.println("        -> " + msg);
        }
    }

    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    static void expectThrows(Class<? extends Throwable> type, TestBody body, String what) {
        try {
            body.run();
        } catch (Throwable e) {
            if (type.isInstance(e)) return;
            throw new AssertionError(what + " should throw " + type.getSimpleName() + " but threw " + e);
        }
        throw new AssertionError(what + " should throw " + type.getSimpleName() + " but threw nothing");
    }

    static Assignment randomAssignment(Random rnd) {
        return new Assignment("C" + rnd.nextInt(10), "T" + rnd.nextInt(100), rnd.nextInt(15), rnd.nextInt(10));
    }

    static String word(int sign) {
        return sign < 0 ? "negative" : (sign > 0 ? "positive" : "zero");
    }
}
