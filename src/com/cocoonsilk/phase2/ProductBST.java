package com.cocoonsilk.phase2;

import com.cocoonsilk.model.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * PHASE 2 - "Implementing binary search tree for efficient data access" and
 *           "Performing tree traversals (inorder, preorder, postorder)".
 *
 * Products are indexed by their ID.  Rule: left subtree IDs < node ID < right subtree IDs.
 * Looking up a product by ID takes O(h) comparisons (h = height), which is O(log n)
 * for a balanced tree instead of O(n) for walking the linked list.
 */
public class ProductBST {

    private static class BSTNode {
        Product data;
        BSTNode left, right;

        BSTNode(Product data) { this.data = data; }
    }

    private BSTNode root;
    private int size;
    private int lastComparisons;   // how many nodes the last search visited
    private final List<Integer> lastPath = new ArrayList<>();

    // ------------------------- INSERT -------------------------

    /** Returns false if a product with the same ID already exists. */
    public boolean insert(Product p) {
        if (search(p.getId()) != null) return false;
        root = insert(root, p);
        size++;
        return true;
    }

    private BSTNode insert(BSTNode node, Product p) {
        if (node == null) return new BSTNode(p);
        if (p.getId() < node.data.getId()) node.left = insert(node.left, p);
        else node.right = insert(node.right, p);
        return node;
    }

    // ------------------------- SEARCH -------------------------

    public Product search(int id) {
        lastComparisons = 0;
        lastPath.clear();
        BSTNode current = root;
        while (current != null) {
            lastComparisons++;
            lastPath.add(current.data.getId());
            if (id == current.data.getId()) return current.data;
            current = (id < current.data.getId()) ? current.left : current.right;
        }
        return null;
    }

    public int getLastComparisons() { return lastComparisons; }

    /** IDs of the nodes visited during the last search (root -> found node). */
    public List<Integer> getLastPath() { return new ArrayList<>(lastPath); }

    // ------------------------- DELETE -------------------------

    public boolean delete(int id) {
        if (search(id) == null) return false;
        root = delete(root, id);
        size--;
        return true;
    }

    private BSTNode delete(BSTNode node, int id) {
        if (node == null) return null;
        if (id < node.data.getId()) {
            node.left = delete(node.left, id);
        } else if (id > node.data.getId()) {
            node.right = delete(node.right, id);
        } else {
            // Case 1 & 2: zero or one child
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            // Case 3: two children -> replace with inorder successor (smallest in right subtree)
            BSTNode successor = node.right;
            while (successor.left != null) successor = successor.left;
            node.data = successor.data;
            node.right = delete(node.right, successor.data.getId());
        }
        return node;
    }

    // ------------------------- TRAVERSALS -------------------------

    /** Left - Root - Right  : gives products sorted by ID. */
    public List<Product> inorder() {
        List<Product> out = new ArrayList<>();
        inorder(root, out);
        return out;
    }

    private void inorder(BSTNode n, List<Product> out) {
        if (n == null) return;
        inorder(n.left, out);
        out.add(n.data);
        inorder(n.right, out);
    }

    /** Root - Left - Right  : useful to copy / rebuild the same tree. */
    public List<Product> preorder() {
        List<Product> out = new ArrayList<>();
        preorder(root, out);
        return out;
    }

    private void preorder(BSTNode n, List<Product> out) {
        if (n == null) return;
        out.add(n.data);
        preorder(n.left, out);
        preorder(n.right, out);
    }

    /** Left - Right - Root  : useful when deleting a whole tree (children first). */
    public List<Product> postorder() {
        List<Product> out = new ArrayList<>();
        postorder(root, out);
        return out;
    }

    private void postorder(BSTNode n, List<Product> out) {
        if (n == null) return;
        postorder(n.left, out);
        postorder(n.right, out);
        out.add(n.data);
    }

    // ------------------------- INFO -------------------------

    public int height() { return height(root); }

    private int height(BSTNode n) {
        return n == null ? 0 : 1 + Math.max(height(n.left), height(n.right));
    }

    public int size() { return size; }

    public Product min() {
        if (root == null) return null;
        BSTNode n = root;
        while (n.left != null) n = n.left;
        return n.data;
    }

    public Product max() {
        if (root == null) return null;
        BSTNode n = root;
        while (n.right != null) n = n.right;
        return n.data;
    }

    /** Tree shape as nested JSON for drawing in the browser: {"id":108,"left":{...},"right":null}. */
    public String shapeJson() {
        return shapeJson(root);
    }

    private String shapeJson(BSTNode n) {
        if (n == null) return "null";
        return "{\"id\":" + n.data.getId()
                + ",\"left\":" + shapeJson(n.left)
                + ",\"right\":" + shapeJson(n.right) + "}";
    }
}
