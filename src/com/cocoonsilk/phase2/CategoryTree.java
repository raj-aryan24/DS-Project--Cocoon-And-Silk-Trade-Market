package com.cocoonsilk.phase2;

import com.cocoonsilk.model.Product;
import com.cocoonsilk.server.Json;

import java.util.ArrayList;
import java.util.List;

/**
 * PHASE 2 - "Implementing binary tree for structured data storage".
 *
 * A general BINARY TREE (not a search tree) that stores the marketplace category hierarchy.
 * Each node keeps a count of the products that fall under it.
 *
 *                     Sericulture Market
 *                   /                    \
 *              Cocoon                     Silk
 *             /      \                  /      \
 *     Mulberry      Vanya          Mulberry    Vanya
 *      Cocoon       Cocoon           Silk       Silk
 *                (Tasar/Eri/Muga)           (Tasar/Eri/Muga)
 */
public class CategoryTree {

    public static class TreeNode {
        final String label;
        int productCount;
        TreeNode left, right;

        TreeNode(String label) { this.label = label; }
    }

    private final TreeNode root;

    public CategoryTree() {
        root = new TreeNode("Sericulture Market");
        root.left = new TreeNode("Cocoon");
        root.right = new TreeNode("Silk");
        root.left.left = new TreeNode("Mulberry Cocoon");
        root.left.right = new TreeNode("Vanya Cocoon");
        root.right.left = new TreeNode("Mulberry Silk");
        root.right.right = new TreeNode("Vanya Silk");
    }

    /** Places every product into its leaf and updates counts on the path from the root. */
    public void build(List<Product> products) {
        reset(root);
        for (Product p : products) {
            TreeNode branch = p.getCategory().equalsIgnoreCase("Cocoon") ? root.left : root.right;
            TreeNode leaf = p.getVariety().equalsIgnoreCase("Mulberry") ? branch.left : branch.right;
            root.productCount++;
            branch.productCount++;
            leaf.productCount++;
        }
    }

    private void reset(TreeNode n) {
        if (n == null) return;
        n.productCount = 0;
        reset(n.left);
        reset(n.right);
    }

    public List<String> preorder() {
        List<String> out = new ArrayList<>();
        preorder(root, out);
        return out;
    }

    private void preorder(TreeNode n, List<String> out) {
        if (n == null) return;
        out.add(n.label + " (" + n.productCount + ")");
        preorder(n.left, out);
        preorder(n.right, out);
    }

    public List<String> inorder() {
        List<String> out = new ArrayList<>();
        inorder(root, out);
        return out;
    }

    private void inorder(TreeNode n, List<String> out) {
        if (n == null) return;
        inorder(n.left, out);
        out.add(n.label + " (" + n.productCount + ")");
        inorder(n.right, out);
    }

    public List<String> postorder() {
        List<String> out = new ArrayList<>();
        postorder(root, out);
        return out;
    }

    private void postorder(TreeNode n, List<String> out) {
        if (n == null) return;
        postorder(n.left, out);
        postorder(n.right, out);
        out.add(n.label + " (" + n.productCount + ")");
    }

    public String toJson() {
        return toJson(root);
    }

    private String toJson(TreeNode n) {
        if (n == null) return "null";
        return new Json()
                .put("label", n.label)
                .put("count", n.productCount)
                .raw("left", toJson(n.left))
                .raw("right", toJson(n.right))
                .toString();
    }
}
