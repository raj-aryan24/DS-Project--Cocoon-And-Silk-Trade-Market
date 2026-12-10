package com.cocoonsilk;

import com.cocoonsilk.model.Order;
import com.cocoonsilk.model.Product;
import com.cocoonsilk.phase1.CustomLinkedList;
import com.cocoonsilk.phase1.ExpressionEvaluator;
import com.cocoonsilk.phase1.LinkedQueue;
import com.cocoonsilk.phase1.LinkedStack;
import com.cocoonsilk.phase2.MarketGraph;
import com.cocoonsilk.phase2.ProductBST;
import com.cocoonsilk.phase3.SearchAlgorithms;
import com.cocoonsilk.phase3.SortAlgorithms;
import com.cocoonsilk.phase4.GreedyBuyer;
import com.cocoonsilk.phase4.LotCombinationFinder;
import com.cocoonsilk.phase4.TruckLoadOptimizer;
import com.cocoonsilk.service.MarketplaceService;
import com.cocoonsilk.service.SampleData;

import java.util.Arrays;
import java.util.List;

/**
 * PHASE 4 - "Final testing and demonstration of different algorithm use-cases".
 *
 * Console test-runner (no JUnit needed). Run:   java -cp out com.cocoonsilk.TestRunner
 * Prints a demo of every phase and a PASS/FAIL line for each check.
 */
public class TestRunner {

    private static int passed = 0, failed = 0;

    public static void main(String[] args) {
        System.out.println("\n========== COCOON AND SILK MARKETPLACE - TEST & DEMO ==========\n");
        phase1();
        phase2();
        phase3();
        phase4();
        integration();
        System.out.println("\n================================================================");
        System.out.printf("RESULT: %d passed, %d failed%n", passed, failed);
        System.out.println("================================================================");
        if (failed > 0) System.exit(1);
    }

    // ------------------------------------------------------------------
    private static void phase1() {
        title("PHASE 1 - Linear Data Structures");

        CustomLinkedList<Integer> list = new CustomLinkedList<>();
        list.addLast(20); list.addLast(30); list.addFirst(10); list.insertAt(3, 40); list.insertAt(1, 15);
        check("Linked list insert (first/last/position)", list.toList().equals(Arrays.asList(10, 15, 20, 30, 40)));
        list.remove(x -> x == 10); list.remove(x -> x == 40); list.remove(x -> x == 20);
        check("Linked list delete head/tail/middle", list.toList().equals(Arrays.asList(15, 30)) && list.size() == 2);
        StringBuilder sb = new StringBuilder();
        list.traverse(x -> sb.append(x).append(' '));
        check("Linked list traverse", sb.toString().equals("15 30 "));

        LinkedStack<String> stack = new LinkedStack<>();
        stack.push("A"); stack.push("B"); stack.push("C");
        check("Stack is LIFO", stack.pop().equals("C") && stack.peek().equals("B") && stack.size() == 2);

        LinkedQueue<String> queue = new LinkedQueue<>();
        queue.enqueue("Order-1"); queue.enqueue("Order-2"); queue.enqueue("Order-3");
        check("Queue is FIFO", queue.dequeue().equals("Order-1") && queue.peek().equals("Order-2"));

        ExpressionEvaluator.Result r = ExpressionEvaluator.evaluate("25 * 680 + 150");
        System.out.println("   Bill 25*680+150 -> postfix " + r.postfix + " = " + r.value);
        check("Expression evaluation with precedence", r.value == 17150);
        check("Expression with brackets", ExpressionEvaluator.evaluate("(120 + 80) * (5200 - 200) / 100").value == 10000);
        check("Unary minus at start", ExpressionEvaluator.evaluate("-5 + 10").value == 5);
        check("Negative number after operator", ExpressionEvaluator.evaluate("(1+2)*3 - -4").value == 13);
        check("Unary minus before bracket", ExpressionEvaluator.evaluate("-(2+3) * 2").value == -10);
        checkThrows("Lone '.' is rejected", () -> ExpressionEvaluator.evaluate("5 + ."));
        check("Balanced brackets detection", ExpressionEvaluator.isBalanced("{[(1+2)*3]}") && !ExpressionEvaluator.isBalanced("(1+2]"));
        checkThrows("Division by zero is rejected", () -> ExpressionEvaluator.evaluate("10/0"));
    }

    // ------------------------------------------------------------------
    private static void phase2() {
        title("PHASE 2 - Trees and Graphs");

        ProductBST bst = new ProductBST();
        for (Product p : SampleData.products()) bst.insert(p);
        List<Integer> in = idsOf(bst.inorder());
        System.out.println("   Inorder   : " + in);
        System.out.println("   Preorder  : " + idsOf(bst.preorder()));
        System.out.println("   Postorder : " + idsOf(bst.postorder()));
        check("BST inorder gives sorted IDs", isSorted(in) && in.size() == 14);
        check("BST preorder starts at root 108", bst.preorder().get(0).getId() == 108);
        check("BST postorder ends at root 108", bst.postorder().get(13).getId() == 108);
        check("BST is balanced (height 4)", bst.height() == 4);
        check("BST search found in <= height comparisons", bst.search(113) != null && bst.getLastComparisons() <= 4);
        check("BST search missing ID", bst.search(999) == null);
        bst.delete(108);   // root with two children
        check("BST delete root keeps order", isSorted(idsOf(bst.inorder())) && bst.size() == 13 && bst.search(108) == null);

        MarketGraph g = new MarketGraph();
        SampleData.loadMarkets(g);
        List<String> order = g.bfs("Ramanagara");
        System.out.println("   BFS from Ramanagara : " + order);
        check("BFS visits every connected market", order.size() == g.markets().size());
        check("BFS visits neighbours first", order.get(1).equals("Bengaluru") && order.get(2).equals("Mysuru"));
        List<String> path = g.fewestStopsPath("Mysuru", "Guwahati");
        System.out.println("   Fewest stops Mysuru -> Guwahati : " + path + " (" + g.pathDistance(path) + " km)");
        check("Fewest-stops path", path.equals(Arrays.asList("Mysuru", "Ramanagara", "Bengaluru", "Varanasi", "Bhagalpur", "Guwahati")));
        int[][] m = g.adjacencyMatrix();
        check("Adjacency matrix is symmetric", m[0][1] == 50 && m[1][0] == 50);
    }

    // ------------------------------------------------------------------
    private static void phase3() {
        title("PHASE 3 - Searching and Sorting");

        Product[] a = SampleData.products().toArray(new Product[0]);
        Product[] b = a.clone();
        SortAlgorithms.SortStats ms = SortAlgorithms.mergeSort(a, SortAlgorithms.comparatorFor("price", true));
        SortAlgorithms.SortStats is = SortAlgorithms.insertionSort(b, SortAlgorithms.comparatorFor("price", true));
        System.out.println("   Merge sort comparisons: " + ms.comparisons + ", insertion sort: " + is.comparisons);
        check("Merge sort by price", a[0].getPricePerKg() == 380 && a[13].getPricePerKg() == 18000);
        check("Insertion sort gives same order", Arrays.equals(idsArr(a), idsArr(b)));

        Integer[] nums = {5, 3, 9, 1, 5, 7};
        SortAlgorithms.mergeSort(nums, Integer::compare);
        check("Merge sort integers", Arrays.equals(nums, new Integer[]{1, 3, 5, 5, 7, 9}));

        SearchAlgorithms.SearchResult lin = SearchAlgorithms.linearSearch(SampleData.products(), "muga");
        check("Linear search 'muga' finds 2 lots", lin.found.size() == 2 && lin.comparisons == 14);

        Product[] byId = SampleData.products().toArray(new Product[0]);
        SortAlgorithms.mergeSort(byId, SortAlgorithms.comparatorFor("id", true));
        SearchAlgorithms.SearchResult bin = SearchAlgorithms.binarySearchById(byId, 111);
        System.out.println("   Binary search #111 steps: " + bin.steps);
        check("Binary search finds #111 quickly", bin.found.size() == 1 && bin.comparisons <= 4);
        check("Binary search not found", SearchAlgorithms.binarySearchById(byId, 500).found.isEmpty());
    }

    // ------------------------------------------------------------------
    private static void phase4() {
        title("PHASE 4 - Greedy / Dynamic Programming / Backtracking");

        GreedyBuyer.Plan plan = GreedyBuyer.maxKgWithinBudget(SampleData.products(), "Cocoon", "Mulberry", 150000);
        plan.steps.forEach(s -> System.out.println("   " + s));
        check("Greedy buys cheapest lot first (#102 @ Rs.520)", plan.items.get(0).lot.getId() == 102);
        check("Greedy stays within budget", plan.totalCost <= 150000.01);
        check("Greedy: 200 kg @520 + 76.66 kg @600", Math.abs(plan.totalKg - 276.66) < 0.01);

        // classic textbook check: weights 10,20,30 values 60,100,120 capacity 50 -> 220
        List<Product> lots = Arrays.asList(
                new Product(1, "L1", "Cocoon", "Mulberry", "A", 6, 10, "s", "m"),
                new Product(2, "L2", "Cocoon", "Mulberry", "A", 5, 20, "s", "m"),
                new Product(3, "L3", "Cocoon", "Mulberry", "A", 4, 30, "s", "m"));
        TruckLoadOptimizer.Result dp = TruckLoadOptimizer.optimize(lots, 50);
        check("0/1 Knapsack DP textbook answer = 220", dp.totalValue == 220 && dp.usedKg == 50);
        TruckLoadOptimizer.Result truck = TruckLoadOptimizer.optimize(SampleData.products(), 300);
        System.out.println("   Truck 300 kg -> value Rs." + truck.totalValue + " using " + truck.usedKg + " kg, lots " + idsOf(truck.chosen));
        check("DP never exceeds truck capacity", truck.usedKg <= 300);

        LotCombinationFinder.Result bt = LotCombinationFinder.find(SampleData.products(), "Cocoon", 200, 20);
        for (List<Product> c : bt.combinations) System.out.println("   200 kg = " + idsOf(c));
        check("Backtracking finds exact 200 kg combinations", !bt.combinations.isEmpty());
        boolean allExact = true;
        for (List<Product> c : bt.combinations) {
            double sum = 0;
            for (Product p : c) sum += p.getQuantityKg();
            if (sum != 200) allExact = false;
        }
        check("Every combination sums to exactly 200 kg", allExact);
        check("Backtracking: impossible target gives none", LotCombinationFinder.find(SampleData.products(), "Cocoon", 1, 5).combinations.isEmpty());
    }

    // ------------------------------------------------------------------
    private static void integration() {
        title("INTEGRATION - full marketplace workflow");
        MarketplaceService s = new MarketplaceService(true);

        Product p = s.addProduct("Test Cocoon", "cocoon", "mulberry", "a", 500, 10, "Raj", "Kolar");
        check("Add product gets next ID 115", p.getId() == 115 && s.findById(115) != null);
        s.deleteProduct(101);
        check("Delete removes from list AND BST", s.findById(101) == null && s.listProducts().size() == 14);
        s.undo();
        check("Undo restores deleted product", s.findById(101) != null && s.listProducts().size() == 15);
        s.undo();
        check("Undo removes added product", s.findById(115) == null);
        checkThrows("Undo on empty stack is rejected", s::undo);

        Order o1 = s.placeOrder("Weaver A", 101, 20);
        Order o2 = s.placeOrder("Weaver B", 105, 100);   // more than stock (25 kg)
        check("Order bill = qty x price (via expression stack)", o1.getAmount() == 20 * 680);
        Order first = s.processNextOrder();
        check("Queue processes the first order first", first.getId() == o1.getId() && first.getStatus() == Order.Status.COMPLETED);
        check("Stock reduced after order", s.findById(101).getQuantityKg() == 100);
        Order second = s.processNextOrder();
        check("Order larger than stock is rejected", second.getId() == o2.getId() && second.getStatus() == Order.Status.REJECTED);
    }

    // ------------------------------------------------------------------
    private static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "  [PASS] " : "  [FAIL] ") + name);
    }

    private static void checkThrows(String name, Runnable r) {
        try {
            r.run();
            check(name, false);
        } catch (RuntimeException e) {
            check(name, true);
        }
    }

    private static void title(String t) {
        System.out.println("\n--- " + t + " ---");
    }

    private static List<Integer> idsOf(List<Product> list) {
        Integer[] ids = new Integer[list.size()];
        for (int i = 0; i < ids.length; i++) ids[i] = list.get(i).getId();
        return Arrays.asList(ids);
    }

    private static int[] idsArr(Product[] arr) {
        int[] ids = new int[arr.length];
        for (int i = 0; i < arr.length; i++) ids[i] = arr[i].getId();
        return ids;
    }

    private static boolean isSorted(List<Integer> l) {
        for (int i = 1; i < l.size(); i++) if (l.get(i - 1) > l.get(i)) return false;
        return true;
    }
}
