package Day2;

import java.util.NoSuchElementException;
import java.util.PriorityQueue;
import java.util.Random;

/**
 * Tests for Day 2: Day2.MyMinPQ (binary heap).
 * Run this class's main method. Each test prints PASS or FAIL.
 * Work through them in order: each part of the handout unlocks the next group.
 *
 * You do not need to change this file.
 */
public class MyMinPQTests {

    public static void main(String[] args) {
        System.out.println("===== Step 1: size, isEmpty, min =====");
        test("1a  new heap is empty", MyMinPQTests::testEmpty);
        test("1b  min() on an empty heap throws", MyMinPQTests::testMinEmptyThrows);

        System.out.println();
        System.out.println("===== Step 2: insert + swim =====");
        test("2a  insert one key, min() returns it", MyMinPQTests::testInsertOne);
        test("2b  insert 5, 3, 8, 1  ->  array [1, 3, 8, 5]", MyMinPQTests::testSwimLayout1);
        test("2c  insert 10, 4, 9, 2, 7  ->  array [2, 4, 9, 10, 7]", MyMinPQTests::testSwimLayout2);
        test("2d  heap order holds after every insert (100 random)", MyMinPQTests::testHeapOrderAfterInsert);

        System.out.println();
        System.out.println("===== Step 3: delMin + sink =====");
        test("3a  delMin from [1, 3, 8, 5]  ->  returns 1, array [3, 5, 8]", MyMinPQTests::testSinkLayout1);
        test("3b  sink picks the SMALLER child  ->  array [2, 5, 3, 6, 7]", MyMinPQTests::testSinkSmallerChild);
        test("3c  delMin() on an empty heap throws", MyMinPQTests::testDelMinEmptyThrows);
        test("3d  20 random numbers come out sorted", MyMinPQTests::testTwentySorted);
        test("3e  duplicates: 3, 1, 3, 1, 2  ->  1, 1, 2, 3, 3", MyMinPQTests::testDuplicates);

        System.out.println();
        System.out.println("===== Step 4: stress tests =====");
        test("4a  grows past its starting size (1,000 keys)", MyMinPQTests::testGrow);
        test("4b  10,000 random inserts/deletes match Java's PriorityQueue", MyMinPQTests::testRandomOps);
        test("4c  works with Strings, not just Integers", MyMinPQTests::testStrings);

        System.out.println();
        System.out.println("Passed " + passed + " of " + (passed + failed) + " tests.");
        if (failed == 0) {
            System.out.println("All green! Now do Step 5: swap Day2.MyMinPQ into your HomeworkPlanner and re-run Day1Tests.");
        }
    }

    // ------------------------------ Step 1 ------------------------------

    static void testEmpty() {
        MyMinPQ<Integer> pq = new MyMinPQ<Integer>();
        check(pq.isEmpty(), "isEmpty() should be true for a new heap");
        check(pq.size() == 0, "size() should be 0 but was " + pq.size());
    }

    static void testMinEmptyThrows() {
        MyMinPQ<Integer> pq = new MyMinPQ<Integer>();
        expectThrows(NoSuchElementException.class, pq::min, "min() on an empty heap");
    }

    // ------------------------------ Step 2 ------------------------------

    static void testInsertOne() {
        MyMinPQ<Integer> pq = new MyMinPQ<Integer>();
        pq.insert(42);
        check(pq.size() == 1, "size() should be 1 after one insert, but was " + pq.size());
        check(!pq.isEmpty(), "isEmpty() should be false after an insert");
        check(Integer.valueOf(42).equals(pq.min()), "min() should be 42 but was " + pq.min());
        check(pq.size() == 1, "min() should NOT remove anything");
    }

    static void testSwimLayout1() {
        MyMinPQ<Integer> pq = build(5, 3, 8, 1);
        checkArray(pq, "[1, 3, 8, 5]", "after inserting 5, 3, 8, 1");
    }

    static void testSwimLayout2() {
        MyMinPQ<Integer> pq = build(10, 4, 9, 2, 7);
        checkArray(pq, "[2, 4, 9, 10, 7]", "after inserting 10, 4, 9, 2, 7");
    }

    static void testHeapOrderAfterInsert() {
        Random rnd = new Random(3);
        MyMinPQ<Integer> pq = new MyMinPQ<Integer>();
        for (int i = 1; i <= 100; i++) {
            pq.insert(rnd.nextInt(1000));
            check(pq.isMinHeap(), "heap order broken after insert #" + i + ": " + pq.heapArray());
            check(pq.size() == i, "size() should be " + i + " but was " + pq.size());
        }
    }

    // ------------------------------ Step 3 ------------------------------

    static void testSinkLayout1() {
        MyMinPQ<Integer> pq = build(5, 3, 8, 1);
        Integer got = pq.delMin();
        check(Integer.valueOf(1).equals(got), "delMin() should return 1 but returned " + got);
        check(pq.size() == 3, "size() should be 3 after delMin, but was " + pq.size());
        checkArray(pq, "[3, 5, 8]", "after delMin");
    }

    static void testSinkSmallerChild() {
        MyMinPQ<Integer> pq = build(1, 5, 2, 6, 7, 3);
        checkArray(pq, "[1, 5, 2, 6, 7, 3]", "after inserting 1, 5, 2, 6, 7, 3");
        pq.delMin();
        checkArray(pq, "[2, 5, 3, 6, 7]", "after delMin (3 should sink toward 2, the smaller child)");
    }

    static void testDelMinEmptyThrows() {
        MyMinPQ<Integer> pq = new MyMinPQ<Integer>();
        expectThrows(NoSuchElementException.class, pq::delMin, "delMin() on an empty heap");
        pq.insert(7);
        pq.delMin();
        expectThrows(NoSuchElementException.class, pq::delMin, "delMin() after the heap is emptied again");
    }

    static void testTwentySorted() {
        Random rnd = new Random(20);
        MyMinPQ<Integer> pq = new MyMinPQ<Integer>();
        for (int i = 0; i < 20; i++) pq.insert(rnd.nextInt(100));
        int last = Integer.MIN_VALUE;
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            int x = pq.delMin();
            out.append(x).append(' ');
            check(x >= last, "came out of order: " + out.toString().trim());
            check(pq.isMinHeap(), "heap order broken after delMin: " + pq.heapArray());
            last = x;
        }
        check(pq.isEmpty(), "heap should be empty after 20 delMins");
    }

    static void testDuplicates() {
        MyMinPQ<Integer> pq = build(3, 1, 3, 1, 2);
        int[] expected = {1, 1, 2, 3, 3};
        for (int e : expected) {
            int got = pq.delMin();
            check(got == e, "expected " + e + " but delMin() returned " + got);
        }
    }

    // ------------------------------ Step 4 ------------------------------

    static void testGrow() {
        MyMinPQ<Integer> pq = new MyMinPQ<Integer>();
        for (int i = 1000; i >= 1; i--) pq.insert(i);
        check(pq.size() == 1000, "size() should be 1000 but was " + pq.size());
        for (int i = 1; i <= 1000; i++) {
            int got = pq.delMin();
            check(got == i, "expected " + i + " but delMin() returned " + got);
        }
    }

    static void testRandomOps() {
        Random rnd = new Random(99);
        MyMinPQ<Integer> mine = new MyMinPQ<Integer>();
        PriorityQueue<Integer> java = new PriorityQueue<Integer>();
        for (int i = 0; i < 10000; i++) {
            if (java.isEmpty() || rnd.nextInt(3) > 0) {
                int x = rnd.nextInt(500);
                mine.insert(x);
                java.add(x);
            } else {
                int expected = java.poll();
                int got = mine.delMin();
                check(got == expected, "operation " + i + ": delMin() returned " + got + ", expected " + expected);
            }
            check(mine.size() == java.size(), "operation " + i + ": size() is " + mine.size()
                    + ", expected " + java.size());
        }
    }

    static void testStrings() {
        MyMinPQ<String> pq = new MyMinPQ<String>();
        for (String s : new String[] {"pear", "apple", "mango", "kiwi", "banana"}) pq.insert(s);
        String[] expected = {"apple", "banana", "kiwi", "mango", "pear"};
        for (String e : expected) {
            String got = pq.delMin();
            check(e.equals(got), "expected \"" + e + "\" but delMin() returned \"" + got + "\"");
        }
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

    static void checkArray(MyMinPQ<Integer> pq, String expected, String when) {
        String actual = pq.heapArray();
        check(actual.equals(expected), when + ", the heap array should be " + expected + " but was " + actual);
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

    static MyMinPQ<Integer> build(int... keys) {
        MyMinPQ<Integer> pq = new MyMinPQ<Integer>();
        for (int k : keys) pq.insert(k);
        return pq;
    }
}
