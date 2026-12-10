# Cocoon and Silk Marketplace

**Course:** 26MCC1L211 – Data Structures and Algorithms Practical
**Language:** Java (JDK 11 or newer) · **Frontend:** HTML, CSS, JavaScript · **No external libraries, no database**

An online marketplace where sericulture farmers list **cocoon** lots and reelers/weavers list **silk**.
Buyers can browse, search, sort, place orders and plan purchases. Every feature is built on a data
structure or algorithm written by hand (java.util.LinkedList, Stack, Queue, Collections.sort etc. are **not** used for the core logic).

---

## 1. How to run

### Windows
Double-click **`run.bat`** – it compiles the code, starts the server and opens the browser.
Or from Command Prompt inside the project folder:
```
run.bat          -> start the web app  (http://localhost:8080)
run.bat test     -> run the test & demo program
```

### Linux / macOS
```
./run.sh         -> start the web app
./run.sh test    -> run the test & demo program
```

### Manually (any OS / any IDE)
```
javac -d out src/com/cocoonsilk/*.java src/com/cocoonsilk/*/*.java
java -cp out com.cocoonsilk.Main          # web app on http://localhost:8080
java -cp out com.cocoonsilk.TestRunner    # 47 automated checks
```
> Run from the **project root folder**, because the server looks for the `web/` folder there.
> In Eclipse / IntelliJ / VS Code: open the folder, mark `src` as the source folder, set the working
> directory to the project root, and run `com.cocoonsilk.Main`.

---

## 2. Project structure

```
CocoonSilkMarketplace/
├── src/com/cocoonsilk/
│   ├── Main.java                     Starts the web server
│   ├── TestRunner.java               Phase 4: final testing & demonstration (console)
│   ├── model/
│   │   ├── Product.java              Phase 1: input record (one cocoon / silk lot)
│   │   └── Order.java                Buyer order record
│   ├── phase1/                       LINEAR DATA STRUCTURES
│   │   ├── Node.java
│   │   ├── CustomLinkedList.java     Singly linked list: insert / delete / traverse
│   │   ├── LinkedStack.java          Stack built on the linked list
│   │   ├── LinkedQueue.java          Queue built on the linked list
│   │   └── ExpressionEvaluator.java  Stack: brackets check, infix->postfix, evaluation
│   ├── phase2/                       TREES AND GRAPHS
│   │   ├── CategoryTree.java         Binary tree of categories + 3 traversals
│   │   ├── ProductBST.java           Binary search tree (by product ID) + 3 traversals
│   │   └── MarketGraph.java          Adjacency list + matrix, BFS, fewest-stop route
│   ├── phase3/                       SEARCHING AND SORTING
│   │   ├── SearchAlgorithms.java     Linear search, binary search
│   │   ├── SortAlgorithms.java       Merge sort, insertion sort
│   │   └── PerformanceAnalyzer.java  Comparison counts vs Big-O
│   ├── phase4/                       ALGORITHMIC PROBLEM SOLVING
│   │   ├── GreedyBuyer.java          Greedy (fractional knapsack)
│   │   ├── TruckLoadOptimizer.java   Dynamic programming (0/1 knapsack)
│   │   └── LotCombinationFinder.java Backtracking (subset sum)
│   ├── service/
│   │   ├── MarketplaceService.java   Backend logic – connects all data structures
│   │   └── SampleData.java           Starting products and market routes
│   └── server/
│       ├── WebServer.java            HTTP server + REST API (JDK built-in HttpServer)
│       └── Json.java                 Small JSON builder
├── web/                              FRONTEND
│   ├── index.html
│   ├── style.css
│   └── app.js
├── run.bat / run.sh
└── README.md
```

**Architecture:** Browser (HTML/CSS/JS) → `fetch()` → `WebServer` (API) → `MarketplaceService` → data structures & algorithms.

---

## 3. Phase-wise mapping to the syllabus

### Phase 1 – Linear Data Structures Implementation (CLO1)
| Syllabus point | Where in the project | Screen |
|---|---|---|
| Defining project input data | `Product` record, `SampleData` (14 lots) | Inventory |
| Linked list for data storage | `CustomLinkedList` holds the whole inventory | Inventory (head → … → null chain) |
| Basic operations: insert, delete, traverse | `addFirst / addLast / insertAt`, `remove`, `traverse` | Add Lot, Delete, table |
| Stack and queue using linked list | `LinkedStack` (undo history), `LinkedQueue` (buyer orders) | Undo button, Orders |
| Stack for simple expression handling | `ExpressionEvaluator` – bill calculator, also used for every order bill | Bill Calculator |

### Phase 2 – Hierarchical and Graph Structures (CLO2)
| Syllabus point | Where | Screen |
|---|---|---|
| Binary tree for structured data | `CategoryTree` – Market → Cocoon/Silk → Mulberry/Vanya | Category Tree |
| Inorder, preorder, postorder | Both trees implement all three | BST & Category Tree |
| BST for efficient data access | `ProductBST` – find a product by ID in ≤ height comparisons; search path highlighted | Product Index |
| Graph representation (list/matrix) | `MarketGraph` – adjacency list (using our linked list) + generated matrix | Market Routes |
| Simple traversal (BFS) | BFS order, BFS levels, fewest-stops route + lots available on that route | Market Routes |

### Phase 3 – Searching and Sorting Operations (CLO2)
| Syllabus point | Where | Screen |
|---|---|---|
| Linear and binary search | `SearchAlgorithms` with step-by-step trace and comparison count | Search Products |
| Sorting (merge sort, insertion sort) | `SortAlgorithms` – generic, any field, asc/desc | Sort Catalogue |
| Comparing performance | `PerformanceAnalyzer` – n = 10 … 5000, comparisons vs n²/4 and n log n | Performance |
| Sorting + searching in workflow | Binary search first merge-sorts by ID; Greedy & Backtracking reuse merge sort | Search, Smart Buy |

### Phase 4 – Basic Algorithmic Problem Solving (CLO3)
| Technique | Marketplace problem | Class |
|---|---|---|
| **Greedy** | *Smart Buy*: maximum kg of cocoon/silk for a budget – buy cheapest Rs./kg first, last lot partially | `GreedyBuyer` |
| **Dynamic programming** | *Truck Loader*: whole lots only, maximise value without exceeding truck capacity (0/1 knapsack) | `TruckLoadOptimizer` |
| **Backtracking** | *Exact Lots*: every combination of whole lots that adds up to exactly the required kg (subset sum with pruning) | `LotCombinationFinder` |
| Integration into application flow | Smart Buy can place its plan directly as orders in the queue; DP can be limited to one pick-up market | Smart Buy, Truck Loader |
| Final testing & demonstration | `TestRunner` – 47 checks across all phases + full workflow | `run.bat test` |

---

## 4. Complexity summary

| Operation | Time | Notes |
|---|---|---|
| Linked list addFirst / addLast / removeFirst | O(1) | head and tail pointers |
| Linked list delete by ID / traverse | O(n) | |
| Stack push/pop, Queue enqueue/dequeue | O(1) | |
| Expression evaluation | O(n) | n = tokens |
| BST search / insert / delete | O(h) | h = 4 for the 14 sample lots, O(log n) if balanced, O(n) worst |
| Tree traversals | O(n) | |
| BFS | O(V + E) | |
| Linear search | O(n) | |
| Binary search | O(log n) | data must be sorted |
| Insertion sort | O(n²) worst, O(n) best | in place, stable |
| Merge sort | O(n log n) | O(n) extra space, stable |
| Greedy smart buy | O(n log n) | dominated by sorting |
| DP truck loader | O(n × W) | W = capacity in kg |
| Backtracking exact lots | O(2ⁿ) worst | pruning cuts most branches |

---

## 5. Suggested demo flow (viva)

1. **Overview** – explain the idea and the four phases.
2. **Inventory** – add a lot (tail insert), delete one, press **Undo** twice (stack LIFO).
3. **Orders** – place 2–3 orders, process them one by one (queue FIFO); one with too much quantity gets rejected.
4. **Bill Calculator** – show tokens → postfix → result; try an unbalanced bracket.
5. **Product Index** – search ID 113, path 108 → 112 → 114 → 113 is highlighted (4 comparisons vs 14).
6. **Category Tree / Market Routes** – traversals; BFS from Mysuru to Guwahati.
7. **Search / Sort / Performance** – compare comparisons; explain why binary search needs sorting.
8. **Smart Buy → Truck Loader → Exact Lots** – greedy vs DP (why greedy fails when lots cannot be split), then backtracking.
9. Run **`run.bat test`** to show all checks passing.

### Likely viva questions
- *Why is the inventory a linked list and not an array?* – frequent insert/delete without shifting elements; size grows dynamically.
- *Why are sample IDs inserted as 108, 104, 112 …?* – inserting sorted IDs (101, 102, 103 …) makes the BST a straight line (height 14); middle-first gives height 4.
- *Why does greedy work for Smart Buy but not for the truck?* – Smart Buy can split lots (fractional knapsack), the truck cannot (0/1 knapsack needs DP).
- *Why BFS and not DFS for routes?* – BFS explores level by level, so the first time it reaches a market it has used the fewest stops.
- *Difference between BST and the category tree?* – the BST follows the left < root < right ordering rule; the category tree is a general binary tree whose shape is fixed by meaning, not by key order.

---

## 6. Notes
- Data is kept in memory; restarting the server reloads the sample data (the syllabus does not require a database).
- Prices and distances in the sample data are indicative values for a student project.
- Change the port: `java -cp out com.cocoonsilk.Main 9090`.
