package com.cocoonsilk.phase1;

/**
 * PHASE 1 - A single node of a singly linked list.
 *   [ data | next ] -> [ data | next ] -> null
 */
public class Node<T> {
    T data;
    Node<T> next;

    public Node(T data) {
        this.data = data;
        this.next = null;
    }
}
