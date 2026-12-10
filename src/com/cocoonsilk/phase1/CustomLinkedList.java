package com.cocoonsilk.phase1;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * PHASE 1 - "Implementing linked list for data storage" and
 *           "Performing basic operations (insert, delete, traverse)".
 *
 * A hand-written singly linked list (java.util.LinkedList is NOT used).
 * The marketplace inventory, the stack and the queue are all built on this class.
 *
 * Complexity:
 *   addFirst / addLast / removeFirst : O(1)  (we keep both head and tail)
 *   insertAt / remove / find          : O(n)
 *   traverse                          : O(n)
 */
public class CustomLinkedList<T> {

    private Node<T> head;
    private Node<T> tail;
    private int size;

    // ------------------------- INSERT -------------------------

    /** Insert at the beginning. */
    public void addFirst(T data) {
        Node<T> node = new Node<>(data);
        if (head == null) {
            head = tail = node;
        } else {
            node.next = head;
            head = node;
        }
        size++;
    }

    /** Insert at the end. */
    public void addLast(T data) {
        Node<T> node = new Node<>(data);
        if (tail == null) {
            head = tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        size++;
    }

    /** Insert at a given position (0 = first). */
    public void insertAt(int index, T data) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Position " + index + " is outside 0.." + size);
        }
        if (index == 0) { addFirst(data); return; }
        if (index == size) { addLast(data); return; }
        Node<T> prev = head;
        for (int i = 0; i < index - 1; i++) prev = prev.next;
        Node<T> node = new Node<>(data);
        node.next = prev.next;
        prev.next = node;
        size++;
    }

    // ------------------------- DELETE -------------------------

    /** Removes and returns the first element (null if empty). */
    public T removeFirst() {
        if (head == null) return null;
        T data = head.data;
        head = head.next;
        if (head == null) tail = null;
        size--;
        return data;
    }

    /** Removes the first element matching the condition, returns it (or null). */
    public T remove(Predicate<T> condition) {
        Node<T> prev = null;
        Node<T> current = head;
        while (current != null) {
            if (condition.test(current.data)) {
                if (prev == null) head = current.next;       // deleting the head
                else prev.next = current.next;               // bypass the node
                if (current == tail) tail = prev;            // deleting the tail
                size--;
                return current.data;
            }
            prev = current;
            current = current.next;
        }
        return null;
    }

    // ------------------------- TRAVERSE / ACCESS -------------------------

    /** Visits every node from head to tail. */
    public void traverse(Consumer<T> action) {
        Node<T> current = head;
        while (current != null) {
            action.accept(current.data);
            current = current.next;
        }
    }

    /** Returns the first element matching the condition (or null). */
    public T find(Predicate<T> condition) {
        Node<T> current = head;
        while (current != null) {
            if (condition.test(current.data)) return current.data;
            current = current.next;
        }
        return null;
    }

    public T peekFirst() {
        return head == null ? null : head.data;
    }

    public int size() { return size; }

    public boolean isEmpty() { return size == 0; }

    /** Copies the elements into a plain list - used only for displaying / sending to the UI. */
    public List<T> toList() {
        List<T> out = new ArrayList<>(size);
        traverse(out::add);
        return out;
    }
}
