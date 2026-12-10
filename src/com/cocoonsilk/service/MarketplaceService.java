package com.cocoonsilk.service;

import com.cocoonsilk.model.Order;
import com.cocoonsilk.model.Product;
import com.cocoonsilk.phase1.CustomLinkedList;
import com.cocoonsilk.phase1.ExpressionEvaluator;
import com.cocoonsilk.phase1.LinkedQueue;
import com.cocoonsilk.phase1.LinkedStack;
import com.cocoonsilk.phase2.CategoryTree;
import com.cocoonsilk.phase2.MarketGraph;
import com.cocoonsilk.phase2.ProductBST;

import java.util.List;

/**
 * The "backend brain" of the marketplace. It connects every data structure:
 *
 *   inventory      -> CustomLinkedList<Product>   (Phase 1: main storage, insert/delete/traverse)
 *   history        -> LinkedStack<Action>         (Phase 1: UNDO last add/delete)
 *   pendingOrders  -> LinkedQueue<Order>          (Phase 1: first-come-first-served orders)
 *   billing        -> ExpressionEvaluator         (Phase 1: stack-based bill calculation)
 *   index          -> ProductBST                  (Phase 2: fast lookup by product ID)
 *   categories     -> CategoryTree                (Phase 2: binary tree of categories)
 *   markets        -> MarketGraph                 (Phase 2: graph of markets + BFS)
 *
 * Phase 3 and Phase 4 algorithms read data from here (see WebServer).
 */
public class MarketplaceService {

    /** One entry on the undo stack. */
    private static class Action {
        final String type;      // "ADD" or "DELETE"
        final Product product;

        Action(String type, Product product) {
            this.type = type;
            this.product = product;
        }
    }

    private final CustomLinkedList<Product> inventory = new CustomLinkedList<>();
    private final ProductBST index = new ProductBST();
    private final LinkedStack<Action> history = new LinkedStack<>();
    private final LinkedQueue<Order> pendingOrders = new LinkedQueue<>();
    private final CustomLinkedList<Order> processedOrders = new CustomLinkedList<>();
    private final CategoryTree categoryTree = new CategoryTree();
    private final MarketGraph graph = new MarketGraph();

    private int nextProductId = 101;
    private int nextOrderId = 1;

    public MarketplaceService(boolean loadSampleData) {
        if (loadSampleData) {
            for (Product p : SampleData.products()) store(p);
            SampleData.loadMarkets(graph);
        }
    }

    // =========================== PRODUCTS ===========================

    public Product addProduct(String name, String category, String variety, String grade,
                              double pricePerKg, double quantityKg, String seller, String market) {
        require(name, "Product name");
        require(seller, "Seller name");
        require(market, "Market");
        if (!category.equalsIgnoreCase("Cocoon") && !category.equalsIgnoreCase("Silk")) {
            throw new IllegalArgumentException("Category must be Cocoon or Silk");
        }
        if (pricePerKg <= 0) throw new IllegalArgumentException("Price must be more than 0");
        if (quantityKg <= 0) throw new IllegalArgumentException("Quantity must be more than 0");

        Product p = new Product(nextProductId, name.trim(), capitalize(category), capitalize(variety),
                grade.trim().toUpperCase(), pricePerKg, quantityKg, seller.trim(), capitalize(market));
        store(p);
        graph.addMarket(p.getMarket());           // a new town becomes a graph vertex
        history.push(new Action("ADD", p));
        return p;
    }

    public Product deleteProduct(int id) {
        Product removed = inventory.remove(p -> p.getId() == id);
        if (removed == null) throw new IllegalArgumentException("No product with ID " + id);
        index.delete(id);
        history.push(new Action("DELETE", removed));
        return removed;
    }

    /** Undo the most recent add/delete using the stack (LIFO). */
    public String undo() {
        if (history.isEmpty()) throw new IllegalStateException("Nothing to undo");
        Action last = history.pop();
        if (last.type.equals("ADD")) {
            inventory.remove(p -> p.getId() == last.product.getId());
            index.delete(last.product.getId());
            return "Undo: removed newly added product #" + last.product.getId() + " " + last.product.getName();
        } else {
            store(last.product);
            return "Undo: restored deleted product #" + last.product.getId() + " " + last.product.getName();
        }
    }

    /** Fast lookup through the BST instead of scanning the linked list. */
    public Product findById(int id) {
        return index.search(id);
    }

    /** Traversal of the linked list (insertion order). */
    public List<Product> listProducts() {
        return inventory.toList();
    }

    public Product[] productArray() {
        return inventory.toList().toArray(new Product[0]);
    }

    public int undoStackSize() { return history.size(); }

    public String peekUndo() {
        Action a = history.peek();
        return a == null ? null : a.type + " #" + a.product.getId() + " " + a.product.getName();
    }

    private void store(Product p) {
        inventory.addLast(p);
        index.insert(p);
        if (p.getId() >= nextProductId) nextProductId = p.getId() + 1;
    }

    // =========================== ORDERS (QUEUE) ===========================

    public Order placeOrder(String buyer, int productId, double quantityKg) {
        require(buyer, "Buyer name");
        if (quantityKg <= 0) throw new IllegalArgumentException("Quantity must be more than 0");
        Product p = findById(productId);
        if (p == null) throw new IllegalArgumentException("No product with ID " + productId);

        // the bill is calculated with the stack-based expression evaluator
        String expr = num(quantityKg) + " * " + num(p.getPricePerKg());
        double amount = ExpressionEvaluator.evaluate(expr).value;

        Order o = new Order(nextOrderId++, buyer.trim(), p.getId(), p.getName(), quantityKg, amount, expr);
        pendingOrders.enqueue(o);
        return o;
    }

    /** Dequeue the order at the FRONT and try to fulfil it from stock. */
    public Order processNextOrder() {
        if (pendingOrders.isEmpty()) throw new IllegalStateException("No pending orders in the queue");
        Order o = pendingOrders.dequeue();
        Product p = findById(o.getProductId());
        if (p == null) {
            o.reject("Product was removed from the marketplace");
        } else if (p.getQuantityKg() < o.getQuantityKg()) {
            o.reject("Only " + num(p.getQuantityKg()) + " kg in stock");
        } else {
            p.setQuantityKg(p.getQuantityKg() - o.getQuantityKg());
            o.complete("Dispatched. Stock left: " + num(p.getQuantityKg()) + " kg");
        }
        processedOrders.addFirst(o);   // newest first
        return o;
    }

    public List<Order> pendingOrders() { return pendingOrders.toList(); }

    public List<Order> processedOrders() { return processedOrders.toList(); }

    // =========================== TREE & GRAPH ===========================

    public ProductBST getIndex() { return index; }

    public CategoryTree categoryTree() {
        categoryTree.build(listProducts());
        return categoryTree;
    }

    public MarketGraph getGraph() { return graph; }

    // =========================== HELPERS ===========================

    private static void require(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required");
    }

    private static String capitalize(String s) {
        s = s == null ? "" : s.trim();
        if (s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /** 25.0 -> "25", 12.5 -> "12.5" */
    private static String num(double d) {
        return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d);
    }
}
