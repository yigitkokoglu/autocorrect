/*
Author: Yigit Kokoglu

Min-heap of capacity k. The root is the worst suggestion kept so far.
Used by AutocorrectEngine to find the best k suggestions.
*/
public class TopKHeap {


    // the tree is stored in an array
    // parent of index i = (i - 1) / 2, child of a parent in index i = (2 * i) + 1 (for left), (2 * i) + 2 (for right)
    private Candidate[] heap;   
    private int size; // how many candidates in the heap

    /*
    TopKHeap
    Parameters: k - maximum number of suggestions to keep
    Returns: nothing (constructor)

    Pseudocode:
    create an empty array of length k
    set size to 0
    */
    TopKHeap(int k) {
        heap = new Candidate[k]; // not to confuse things, heap.length = k, not size, size is the amount of candidates
        size = 0;
    }

    /*
    add
    Parameters: c - candidate to try to add
    Returns: nothing

    Pseudocode:
    if the heap is not full:
    put c at the end of the array
    increase size
    move c up to its correct place
    else if c is better than the root (the worst one kept):
    replace the root with c
    move c down to its correct place
    otherwise ignore c
    */
    void add(Candidate c) {
        if(size < heap.length) {
            heap[size] = c;
            size++;
            moveUp(size - 1);

        } else if(size > 0 && c.isBetterThan(heap[0])){
            heap[0] = c;
            moveDown(0);
        }
    }

    /*
    getSorted
    Parameters: none
    Returns: Candidate[] - suggestions from best to worst (empties the heap)

    Pseudocode:
    create a result array of length size
    for i from the last index of result down to 0:
    put the root (the worst remaining) into result[i]
    decrease size
    move the last candidate to the root and clear its old place
    move the new root down to its correct place
    return result
    */
    Candidate[] getSorted() {
        Candidate[] result = new Candidate[size];

        for(int i = result.length - 1; i >= 0; i--) {
            result[i] = heap[0];
            size--;
            heap[0] = heap[size];
            heap[size] = null;
            moveDown(0);
        }
        return result;
    }

    /*
    moveUp
    Parameters: i - index of the candidate to move up
    Returns: nothing

    Pseudocode:
    while i is not the root:
    find the parent of i
    if the parent is not better than the candidate at i, stop
    swap them
    set i to the parent
    */
    private void moveUp(int i) {
        while(i > 0) {
            int parent = (i - 1) / 2;

            if(!heap[parent].isBetterThan(heap[i])) {
                return;
            }
            swap(i, parent);
            i = parent;
        }
    }

    /*
    moveDown
    Parameters: i - index of the candidate to move down
    Returns: nothing

    Pseudocode:
    while i has at least one child:
    find the worse of its children
    if the candidate at i is not better than that child, stop
    swap them
    set i to that child
    */
    private void moveDown(int i) {
        while((2 * i) + 1 < size) { 
            int left = 2 * i + 1;
            int right = 2 * i + 2;

            int worse = left; // ASSUME left is worse one

            if(right < size && heap[left].isBetterThan(heap[right])) {
                worse = right; // basically if our assumption of left one was the worse one is wrong, we correct it
            }

            if(!heap[i].isBetterThan(heap[worse])) {
                return; // if the candidate is already worse than its worse child, it is in the right place, so we stop
                        
            } 
                
            swap(i, worse); // and if our condition isnt met (the if above) we continue and swap them
            i = worse; // and update i's value
        }
    }

    /*
    swap
    Parameters: i, j - indexes of the two candidates to swap
    Returns: nothing

    Pseudocode:
    keep heap[i] in a temporary variable
    put heap[j] into heap[i]
    put the temporary value into heap[j]
    */
    private void swap(int i, int j) {
        Candidate temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

}