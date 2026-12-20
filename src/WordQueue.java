/*
Author: Yigit Kokoglu

FIFO queue (linked list) of candidates waiting to be checked.
Used by CandidateGenerator to work level by level.
*/

public class WordQueue {

    private static class Node {
        Candidate data;
        Node next;

        Node(Candidate data) {
            this.data = data;
        }
    }

    private Node head;
    private Node tail;


    /*
    enqueue
    Parameters: c - candidate to add to the end
    Returns: nothing

    ! This method is similar to addLast from the lectures, literally just renamed

    Pseudocode:
    create a new node with c (it only has the node.data which is type Candidate, its node.next is null by default).
    if the queue is empty, head = new node
    otherwise, connect the tail to the new node
    tail = new node

    */

    void enqueue(Candidate c) {
        Node node = new Node(c); // create a new node with the data c, no next node

        if(head == null) {
            head = node; // IF the queue is empty, the new box is the head.
        } else {
            tail.next = node; // if it isnt, connect tail's node to our new node
            // we also do this before tail = node because we DONT want to lose our tails node (or whatever its pointing to)
        }

        tail = node; // the new node is the last one (the tail node)
    }



    /*
    dequeue
    Parameters: none
    Returns: Candidate - the first candidate, null if the queue is empty

    removes the first node, and returns its value.
    the returned value is type Candidate, and it will return a Node's data variable.

    Pseudocode:
    if the queue is empty, return null
    save the data of head
    move head to the next node
    if head is null now, tail = null
    return the saved data
    
    */

     
    Candidate dequeue() {
        if(isEmpty()) {
            return null; // there is literally nothing to remove, return null.
        }

        Candidate temp = head.data;
        head = head.next;

        if(head == null) {
            tail = null; // IF we removed the only node, we also need to update tail as null so we know the list is empty.
        }

        return temp; // return the value of the removed
    }

    /*
    isEmpty
    Parameters: none
    Returns: boolean - true if there are no candidates

    Pseudocode:
    return true if the head node is empty
    return false if not
    */

    boolean isEmpty() {
        if(head == null) {
            return true;
        } else {
            return false;
        }
    }
}
