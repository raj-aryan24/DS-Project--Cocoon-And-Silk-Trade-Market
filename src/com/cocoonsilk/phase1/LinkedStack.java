package com.cocoonsilk.phase1;

import java.util.List;

/**
 * PHASE 1 - "Implementing stack ... using linked list".
 *
 * LIFO (Last In, First Out). The top of the stack is the HEAD of the linked list,
 * so push and pop are both O(1).
 *
 * Used in the project for: UNDO history of inventory changes and expression handling.
 */
public class LinkedStack<T> {

    private final CustomLinkedList<T> list = new CustomLinkedList<>();

    public void push(T item) {
        list.addFirst(item);
    }

    public T pop() {
        if (list.isEmpty()) throw new IllegalStateException("Stack underflow - stack is empty");
        return list.removeFirst();
    }

    public T peek() {
        return list.peekFirst();
    }

    public boolean isEmpty() { return list.isEmpty(); }

    public int size() { return list.size(); }

    /** Top first. */
    public List<T> toList() { return list.toList(); }
}
