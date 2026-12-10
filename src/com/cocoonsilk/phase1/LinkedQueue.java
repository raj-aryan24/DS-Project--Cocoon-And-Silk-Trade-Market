package com.cocoonsilk.phase1;

import java.util.List;

/**
 * PHASE 1 - "Implementing ... queue using linked list".
 *
 * FIFO (First In, First Out). Enqueue at the TAIL, dequeue from the HEAD - both O(1).
 *
 * Used in the project for: buyer orders (first come, first served) and BFS on the market graph.
 */
public class LinkedQueue<T> {

    private final CustomLinkedList<T> list = new CustomLinkedList<>();

    public void enqueue(T item) {
        list.addLast(item);
    }

    public T dequeue() {
        if (list.isEmpty()) throw new IllegalStateException("Queue underflow - queue is empty");
        return list.removeFirst();
    }

    public T peek() {
        return list.peekFirst();
    }

    public boolean isEmpty() { return list.isEmpty(); }

    public int size() { return list.size(); }

    /** Front first. */
    public List<T> toList() { return list.toList(); }
}
