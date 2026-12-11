package Day2;

import java.util.NoSuchElementException;

/**
 * A minimum priority queue built on a binary heap.
 *
 * The heap lives in an array, starting at index 1 (index 0 is unused):
 *     parent of k      = k / 2
 *     children of k    = 2k and 2k + 1
 * Heap order: every parent is <= both of its children,
 * so the smallest key is always at pq[1].
 *
 * Fill in every method marked TODO, in the order the handout gives.
 */
public class MyMinPQ<Key extends Comparable<Key>> {

    private Key[] pq;   // the heap: pq[1..n]
    private int n;      // number of keys in the heap

    // PROVIDED
    @SuppressWarnings("unchecked")
    public MyMinPQ() {
        pq = (Key[]) new Comparable[2];
        n = 0;
    }

    /** Is the priority queue empty? */
    public boolean isEmpty() {
        return n==0;  // TODO (Step 1)
    }

    /** Number of keys in the priority queue. */
    public int size() {
        return n;     // TODO (Step 1)
    }

    /** Return (but do not remove) the smallest key. */
    public Key min() {
        // TODO (Step 1): throw a NoSuchElementException if the heap is empty,
        //                otherwise return the smallest key. Where does it live?
        if(isEmpty()){throw new NoSuchElementException("Empty heap");}
        return pq[1];
    }

    /** Add a key: put it at the end, then swim it up. */
    public void insert(Key x) {
        if (n == pq.length - 1) resize(2 * pq.length);   // PROVIDED line: grow when full
        // TODO (Step 2):
        //   1. add one to n
        //   2. put x at the end of the heap (index n)
        //   3. swim it up
        n++;
        pq[n]=x;
        swim(n);

    }

    /** Remove and return the smallest key: swap root with last, shrink, sink the new root. */
    public Key delMin() {
        // TODO (Step 3):
        //   0. throw a NoSuchElementException if the heap is empty
        //   1. save the smallest key (the root) in a variable
        //   2. swap the root with the LAST key
        //   3. subtract one from n
        //   4. sink the new root
        //   5. set pq[n + 1] = null so the old key is not left behind
        //   6. return the key you saved in step 1
        if(isEmpty()){throw new NoSuchElementException("Heap is empty");}
        Key smallest = pq[1];
        exch(1,n);
        n--;
        sink(1);
        pq[n+1] = null;
        return smallest;
    }

    /** Move the key at index k UP while it is smaller than its parent. */
    private void swim(int k) {
        // TODO (Step 2): while k is not the root AND its parent is greater than it,
        //                swap k with its parent, then move k up to the parent's index.
        while(k!=1&&pq[k].compareTo(pq[k/2])<0){
            exch(k,k/2);
            k=k/2;
        }
    }

    /** Move the key at index k DOWN while it is larger than its smaller child. */
    private void sink(int k) {
        // TODO (Step 3): while k has at least one child (2k <= n):
        //   1. let j = the left child (2k)
        //   2. if there is a right child (j < n) and it is smaller, use it instead (j++)
        //   3. if pq[k] is NOT greater than pq[j], stop: heap order is fine
        //   4. otherwise swap k and j, and move k down to j
        while(2*k <= n){

            int j=2*k;
            if(j<n&&pq[j].compareTo(pq[j+1])>0){
                j++;
            }
            else if(pq[k].compareTo(pq[j])<=0){
                return;
            }
            exch(k,j);
            k=j;
        }
    }

    // ===================================================================
    // PROVIDED helpers: you do not need to change anything below.
    // ===================================================================

    /** Is pq[i] greater than pq[j]? */
    private boolean greater(int i, int j) {
        return pq[i].compareTo(pq[j]) > 0;
    }

    /** Swap pq[i] and pq[j]. */
    private void exch(int i, int j) {
        Key temp = pq[i];
        pq[i] = pq[j];
        pq[j] = temp;
    }

    /** Copy the heap into a new array of the given capacity. */
    @SuppressWarnings("unchecked")
    private void resize(int capacity) {
        Key[] temp = (Key[]) new Comparable[capacity];
        for (int i = 1; i <= n; i++) temp[i] = pq[i];
        pq = temp;
    }

    /** Does every parent satisfy parent <= child? (used by the tests) */
    boolean isMinHeap() {
        for (int k = 2; k <= n; k++) {
            if (pq[k] == null) return false;
            if (greater(k / 2, k)) return false;
        }
        return true;
    }

    /** The heap array as text, e.g. "[1, 3, 8, 5]" (index 0 is skipped). */
    String heapArray() {
        StringBuilder sb = new StringBuilder("[");
        for (int k = 1; k <= n; k++) {
            sb.append(pq[k]);
            if (k < n) sb.append(", ");
        }
        return sb.append("]").toString();
    }

    /** Print the heap as a sideways tree (root on the left). Try it! */
    public void printTree() {
        printTree(1, 0);
    }

    private void printTree(int k, int depth) {
        if (k > n) return;
        printTree(2 * k + 1, depth + 1);
        System.out.println("      ".repeat(depth) + pq[k]);
        printTree(2 * k, depth + 1);
    }
}
