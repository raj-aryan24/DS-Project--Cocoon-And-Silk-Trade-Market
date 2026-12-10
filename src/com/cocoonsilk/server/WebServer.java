package com.cocoonsilk.server;

import com.cocoonsilk.model.Order;
import com.cocoonsilk.model.Product;
import com.cocoonsilk.phase1.ExpressionEvaluator;
import com.cocoonsilk.phase2.CategoryTree;
import com.cocoonsilk.phase2.MarketGraph;
import com.cocoonsilk.phase2.ProductBST;
import com.cocoonsilk.phase3.PerformanceAnalyzer;
import com.cocoonsilk.phase3.SearchAlgorithms;
import com.cocoonsilk.phase3.SortAlgorithms;
import com.cocoonsilk.phase4.GreedyBuyer;
import com.cocoonsilk.phase4.LotCombinationFinder;
import com.cocoonsilk.phase4.TruckLoadOptimizer;
import com.cocoonsilk.service.MarketplaceService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * BACKEND web server using only the JDK (com.sun.net.httpserver) - no frameworks needed.
 *
 *  - Serves the FRONTEND files (web/index.html, style.css, app.js)
 *  - Exposes a small REST-style API under /api/... that the frontend calls with fetch()
 *
 * Every API endpoint returns JSON. Errors return {"error": "..."} with HTTP 400.
 */
public class WebServer {

    private final MarketplaceService service;
    private final Path webRoot;

    public WebServer(MarketplaceService service, Path webRoot) {
        this.service = service;
        this.webRoot = webRoot;
    }

    public HttpServer start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/", this::handleApi);
        server.createContext("/", this::handleStatic);
        server.setExecutor(null);   // single thread -> our data structures are used safely
        server.start();
        return server;
    }

    // =====================================================================
    //  API ROUTER
    // =====================================================================

    private void handleApi(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();
        Map<String, String> q = params(ex);
        String body;
        int status = 200;

        try {
            switch (method + " " + path) {
                // ---------------- PHASE 1 ----------------
                case "GET /api/products":            body = products(); break;
                case "POST /api/products":           body = addProduct(q); break;
                case "POST /api/products/delete":    body = deleteProduct(q); break;
                case "POST /api/undo":               body = new Json().put("message", service.undo()).raw("state", undoState()).toString(); break;
                case "GET /api/undo":                body = undoState(); break;
                case "GET /api/orders":              body = orders(); break;
                case "POST /api/orders":             body = placeOrder(q); break;
                case "POST /api/orders/process":     body = new Json().raw("order", service.processNextOrder().toJson()).raw("all", orders()).toString(); break;
                case "POST /api/expression":         body = expression(q); break;
                // ---------------- PHASE 2 ----------------
                case "GET /api/bst":                 body = bst(); break;
                case "GET /api/bst/search":          body = bstSearch(q); break;
                case "GET /api/category-tree":       body = categoryTree(); break;
                case "GET /api/graph":               body = graph(); break;
                case "GET /api/graph/bfs":           body = bfs(q); break;
                // ---------------- PHASE 3 ----------------
                case "GET /api/search/linear":       body = linearSearch(q); break;
                case "GET /api/search/binary":       body = binarySearch(q); break;
                case "GET /api/sort":                body = sort(q); break;
                case "GET /api/performance":         body = performance(); break;
                // ---------------- PHASE 4 ----------------
                case "POST /api/greedy":             body = greedy(q); break;
                case "POST /api/dp":                 body = dp(q); break;
                case "POST /api/backtrack":          body = backtrack(q); break;
                default:
                    status = 404;
                    body = new Json().put("error", "Unknown endpoint " + method + " " + path).toString();
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            status = 400;
            body = new Json().put("error", e.getMessage()).toString();
        } catch (Exception e) {
            status = 500;
            body = new Json().put("error", "Server error: " + e).toString();
            e.printStackTrace();
        }
        send(ex, status, "application/json; charset=utf-8", body.getBytes(StandardCharsets.UTF_8));
    }

    // =====================================================================
    //  PHASE 1 HANDLERS
    // =====================================================================

    private String products() {
        List<String> items = new ArrayList<>();
        for (Product p : service.listProducts()) items.add(p.toJson());
        return new Json().put("count", items.size()).raw("products", Json.array(items)).toString();
    }

    private String addProduct(Map<String, String> q) {
        Product p = service.addProduct(q.get("name"), str(q, "category"), str(q, "variety"), str(q, "grade"),
                dbl(q, "pricePerKg"), dbl(q, "quantityKg"), q.get("seller"), q.get("market"));
        return new Json().put("message", "Added product #" + p.getId()).raw("product", p.toJson()).toString();
    }

    private String deleteProduct(Map<String, String> q) {
        Product p = service.deleteProduct(integer(q, "id"));
        return new Json().put("message", "Deleted product #" + p.getId() + " (pushed onto undo stack)").toString();
    }

    private String undoState() {
        return new Json().put("size", service.undoStackSize()).put("top", service.peekUndo()).toString();
    }

    private String orders() {
        List<String> pending = new ArrayList<>();
        for (Order o : service.pendingOrders()) pending.add(o.toJson());
        List<String> done = new ArrayList<>();
        for (Order o : service.processedOrders()) done.add(o.toJson());
        return new Json().raw("pending", Json.array(pending)).raw("processed", Json.array(done)).toString();
    }

    private String placeOrder(Map<String, String> q) {
        Order o = service.placeOrder(q.get("buyer"), integer(q, "productId"), dbl(q, "quantityKg"));
        return new Json().put("message", "Order #" + o.getId() + " added to the queue").raw("order", o.toJson()).toString();
    }

    private String expression(Map<String, String> q) {
        ExpressionEvaluator.Result r = ExpressionEvaluator.evaluate(q.get("expr"));
        return new Json()
                .raw("tokens", Json.stringArray(r.tokens))
                .raw("postfix", Json.stringArray(r.postfix))
                .put("value", r.value)
                .toString();
    }

    // =====================================================================
    //  PHASE 2 HANDLERS
    // =====================================================================

    private String bst() {
        ProductBST t = service.getIndex();
        return new Json()
                .put("size", t.size())
                .put("height", t.height())
                .raw("inorder", ids(t.inorder()))
                .raw("preorder", ids(t.preorder()))
                .raw("postorder", ids(t.postorder()))
                .raw("shape", t.shapeJson())
                .toString();
    }

    private String bstSearch(Map<String, String> q) {
        int id = integer(q, "id");
        Product p = service.findById(id);
        ProductBST t = service.getIndex();
        List<String> path = new ArrayList<>();
        for (Integer i : t.getLastPath()) path.add(String.valueOf(i));
        return new Json()
                .raw("product", p == null ? "null" : p.toJson())
                .put("comparisons", t.getLastComparisons())
                .raw("path", Json.array(path))
                .put("linearWouldTake", positionInList(id))
                .toString();
    }

    private int positionInList(int id) {
        List<Product> all = service.listProducts();
        for (int i = 0; i < all.size(); i++) if (all.get(i).getId() == id) return i + 1;
        return all.size();
    }

    private String categoryTree() {
        CategoryTree t = service.categoryTree();
        return new Json()
                .raw("tree", t.toJson())
                .raw("preorder", Json.stringArray(t.preorder()))
                .raw("inorder", Json.stringArray(t.inorder()))
                .raw("postorder", Json.stringArray(t.postorder()))
                .toString();
    }

    private String graph() {
        MarketGraph g = service.getGraph();
        List<String> lists = new ArrayList<>();
        for (String m : g.markets()) {
            List<String> routes = new ArrayList<>();
            for (MarketGraph.Route r : g.neighbours(m)) {
                routes.add(new Json().put("to", r.to).put("km", r.km).toString());
            }
            lists.add(new Json().put("market", m).raw("routes", Json.array(routes)).toString());
        }
        int[][] matrix = g.adjacencyMatrix();
        List<String> rows = new ArrayList<>();
        for (int[] row : matrix) {
            List<String> cells = new ArrayList<>();
            for (int v : row) cells.add(String.valueOf(v));
            rows.add(Json.array(cells));
        }
        return new Json()
                .raw("markets", Json.stringArray(g.markets()))
                .raw("adjacencyList", Json.array(lists))
                .raw("matrix", Json.array(rows))
                .toString();
    }

    private String bfs(Map<String, String> q) {
        MarketGraph g = service.getGraph();
        String from = str(q, "from");
        String to = str(q, "to");
        Map<String, Integer> levels = g.bfsLevels(from);
        List<String> levelJson = new ArrayList<>();
        for (Map.Entry<String, Integer> e : levels.entrySet()) {
            levelJson.add(new Json().put("market", e.getKey()).put("level", e.getValue()).toString());
        }
        Json j = new Json()
                .raw("order", Json.stringArray(g.bfs(from)))
                .raw("levels", Json.array(levelJson));
        if (!to.isEmpty()) {
            List<String> path = g.fewestStopsPath(from, to);
            j.raw("path", Json.stringArray(path)).put("distanceKm", g.pathDistance(path));
            // which products are available along this route?
            List<String> along = new ArrayList<>();
            for (Product p : service.listProducts()) if (path.contains(p.getMarket())) along.add(p.toJson());
            j.raw("productsOnRoute", Json.array(along));
        }
        return j.toString();
    }

    // =====================================================================
    //  PHASE 3 HANDLERS
    // =====================================================================

    private String linearSearch(Map<String, String> q) {
        SearchAlgorithms.SearchResult r = SearchAlgorithms.linearSearch(service.listProducts(), str(q, "q"));
        return searchJson(r);
    }

    /** Workflow: merge sort by ID first, THEN binary search (binary search needs sorted data). */
    private String binarySearch(Map<String, String> q) {
        Product[] arr = service.productArray();
        SortAlgorithms.SortStats s = SortAlgorithms.mergeSort(arr, SortAlgorithms.comparatorFor("id", true));
        SearchAlgorithms.SearchResult r = SearchAlgorithms.binarySearchById(arr, integer(q, "id"));
        List<String> sortedIds = new ArrayList<>();
        for (Product p : arr) sortedIds.add(String.valueOf(p.getId()));
        return new Json()
                .raw("result", searchJson(r))
                .put("sortComparisons", s.comparisons)
                .raw("sortedIds", Json.array(sortedIds))
                .toString();
    }

    private String searchJson(SearchAlgorithms.SearchResult r) {
        List<String> found = new ArrayList<>();
        for (Product p : r.found) found.add(p.toJson());
        return new Json()
                .put("algorithm", r.algorithm)
                .put("comparisons", r.comparisons)
                .raw("steps", Json.stringArray(r.steps))
                .raw("found", Json.array(found))
                .toString();
    }

    private String sort(Map<String, String> q) {
        String by = q.getOrDefault("by", "price");
        boolean asc = !"desc".equals(q.get("order"));
        String algo = q.getOrDefault("algo", "merge");
        Product[] arr = service.productArray();
        SortAlgorithms.SortStats s = algo.equals("insertion")
                ? SortAlgorithms.insertionSort(arr, SortAlgorithms.comparatorFor(by, asc))
                : SortAlgorithms.mergeSort(arr, SortAlgorithms.comparatorFor(by, asc));
        List<String> items = new ArrayList<>();
        for (Product p : arr) items.add(p.toJson());
        return new Json()
                .put("algorithm", s.algorithm)
                .put("comparisons", s.comparisons)
                .put("timeMicros", s.timeNanos / 1000.0)
                .raw("products", Json.array(items))
                .toString();
    }

    private String performance() {
        List<String> rows = new ArrayList<>();
        for (PerformanceAnalyzer.Row r : PerformanceAnalyzer.compare(new int[]{10, 100, 500, 1000, 5000})) {
            rows.add(new Json()
                    .put("n", r.n)
                    .put("insertionComparisons", r.insertionComparisons)
                    .put("mergeComparisons", r.mergeComparisons)
                    .put("insertionMs", r.insertionMs)
                    .put("mergeMs", r.mergeMs)
                    .put("linearComparisons", r.linearComparisons)
                    .put("binaryComparisons", r.binaryComparisons)
                    .put("nSquaredQuarter", r.nSquaredHalf)
                    .put("nLogN", r.nLogN)
                    .put("log2n", r.log2n)
                    .toString());
        }
        return new Json().raw("rows", Json.array(rows)).toString();
    }

    // =====================================================================
    //  PHASE 4 HANDLERS
    // =====================================================================

    private String greedy(Map<String, String> q) {
        GreedyBuyer.Plan plan = GreedyBuyer.maxKgWithinBudget(service.listProducts(),
                str(q, "category"), str(q, "variety"), dbl(q, "budget"));

        // INTEGRATION: optionally turn the plan straight into real orders in the queue
        List<String> placed = new ArrayList<>();
        if ("true".equals(q.get("placeOrders"))) {
            String buyer = str(q, "buyer").isEmpty() ? "Smart Buyer" : str(q, "buyer");
            for (GreedyBuyer.Item it : plan.items) {
                placed.add(service.placeOrder(buyer, it.lot.getId(), it.kg).toJson());
            }
        }

        List<String> items = new ArrayList<>();
        for (GreedyBuyer.Item it : plan.items) {
            items.add(new Json().raw("lot", it.lot.toJson()).put("kg", it.kg).put("cost", it.cost).toString());
        }
        return new Json()
                .put("budget", plan.budget)
                .put("totalKg", plan.totalKg)
                .put("totalCost", plan.totalCost)
                .put("remainingBudget", plan.remainingBudget)
                .raw("items", Json.array(items))
                .raw("steps", Json.stringArray(plan.steps))
                .raw("ordersPlaced", Json.array(placed))
                .toString();
    }

    private String dp(Map<String, String> q) {
        String market = str(q, "market");
        String category = str(q, "category");
        List<Product> lots = new ArrayList<>();
        for (Product p : service.listProducts()) {
            if (!market.isEmpty() && !p.getMarket().equalsIgnoreCase(market)) continue;
            if (!category.isEmpty() && !p.getCategory().equalsIgnoreCase(category)) continue;
            lots.add(p);
        }
        TruckLoadOptimizer.Result r = TruckLoadOptimizer.optimize(lots, integer(q, "capacity"));
        List<String> chosen = new ArrayList<>();
        for (Product p : r.chosen) chosen.add(p.toJson());
        return new Json()
                .put("capacity", r.capacity)
                .put("usedKg", r.usedKg)
                .put("totalValue", r.totalValue)
                .put("lotsConsidered", r.lotsConsidered)
                .put("tableCells", r.tableCells)
                .raw("chosen", Json.array(chosen))
                .toString();
    }

    private String backtrack(Map<String, String> q) {
        LotCombinationFinder.Result r = LotCombinationFinder.find(service.listProducts(),
                str(q, "category"), integer(q, "target"), 15);
        List<String> combos = new ArrayList<>();
        for (List<Product> c : r.combinations) {
            List<String> lots = new ArrayList<>();
            for (Product p : c) lots.add(p.toJson());
            combos.add(Json.array(lots));
        }
        return new Json()
                .put("target", r.target)
                .put("nodesExplored", r.nodesExplored)
                .put("branchesPruned", r.branchesPruned)
                .put("limitReached", r.limitReached)
                .raw("combinations", Json.array(combos))
                .toString();
    }

    // =====================================================================
    //  STATIC FILES (frontend)
    // =====================================================================

    private void handleStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";
        Path file = webRoot.resolve(path.substring(1)).normalize();
        if (!file.startsWith(webRoot) || !Files.isRegularFile(file)) {
            send(ex, 404, "text/plain", "404 Not Found".getBytes(StandardCharsets.UTF_8));
            return;
        }
        String type = path.endsWith(".html") ? "text/html; charset=utf-8"
                : path.endsWith(".css") ? "text/css; charset=utf-8"
                : path.endsWith(".js") ? "application/javascript; charset=utf-8"
                : path.endsWith(".svg") ? "image/svg+xml"
                : "application/octet-stream";
        send(ex, 200, type, Files.readAllBytes(file));
    }

    // =====================================================================
    //  HELPERS
    // =====================================================================

    private static void send(HttpExchange ex, int status, String type, byte[] bytes) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    /** Reads parameters from the URL query string AND a form-encoded POST body. */
    private static Map<String, String> params(HttpExchange ex) throws IOException {
        Map<String, String> map = new HashMap<>();
        parseInto(map, ex.getRequestURI().getRawQuery());
        if ("POST".equals(ex.getRequestMethod())) {
            try (InputStream in = ex.getRequestBody()) {
                parseInto(map, new String(in.readAllBytes(), StandardCharsets.UTF_8));
            }
        }
        return map;
    }

    private static void parseInto(Map<String, String> map, String raw) {
        if (raw == null || raw.isEmpty()) return;
        for (String pair : raw.split("&")) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String k = eq < 0 ? pair : pair.substring(0, eq);
            String v = eq < 0 ? "" : pair.substring(eq + 1);
            map.put(URLDecoder.decode(k, StandardCharsets.UTF_8), URLDecoder.decode(v, StandardCharsets.UTF_8));
        }
    }

    private static String str(Map<String, String> q, String key) {
        String v = q.get(key);
        return v == null ? "" : v.trim();
    }

    private static int integer(Map<String, String> q, String key) {
        try {
            return Integer.parseInt(str(q, key));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + key + "' must be a whole number");
        }
    }

    private static double dbl(Map<String, String> q, String key) {
        try {
            return Double.parseDouble(str(q, key));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + key + "' must be a number");
        }
    }

    private static String ids(List<Product> list) {
        List<String> out = new ArrayList<>();
        for (Product p : list) out.add(String.valueOf(p.getId()));
        return Json.array(out);
    }
}
