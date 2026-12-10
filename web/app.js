// ================= Cocoon & Silk Marketplace - frontend =================
// Talks to the Java backend with fetch(). All data structures live on the server.

// ---------- helpers ----------
const $ = (sel) => document.querySelector(sel);
const rs = (n) => "Rs." + Number(n).toLocaleString("en-IN", { maximumFractionDigits: 2 });
const kg = (n) => Number(n).toLocaleString("en-IN", { maximumFractionDigits: 2 }) + " kg";
const esc = (s) => String(s).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));

async function api(path, params = {}, method = "GET") {
  const body = new URLSearchParams(params).toString();
  const url = method === "GET" && body ? `${path}?${body}` : path;
  const res = await fetch(url, {
    method,
    headers: method === "POST" ? { "Content-Type": "application/x-www-form-urlencoded" } : {},
    body: method === "POST" ? body : undefined,
  });
  const data = await res.json();
  if (!res.ok) throw new Error(data.error || "Request failed");
  return data;
}

let toastTimer;
function toast(msg, isError = false) {
  const t = $("#toast");
  t.textContent = msg;
  t.className = "toast show" + (isError ? " err" : "");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => (t.className = "toast"), 3200);
}

function formData(form) {
  const data = {};
  new FormData(form).forEach((v, k) => (data[k] = v));
  return data;
}

/** Wires a form to an async handler and shows errors as toasts. */
function onSubmit(id, handler) {
  $(id).addEventListener("submit", async (e) => {
    e.preventDefault();
    try { await handler(formData(e.target), e.target); }
    catch (err) { toast(err.message, true); }
  });
}

function badge(cat) {
  return `<span class="badge ${cat.toLowerCase()}">${esc(cat)}</span>`;
}

function productTable(products, extraCol) {
  if (!products.length) return "<tr><td class='muted'>No products</td></tr>";
  return `<tr><th>ID</th><th>Name</th><th>Type</th><th>Variety</th><th>Grade</th>
      <th class="num">Price/kg</th><th class="num">Qty</th><th class="num">Lot value</th><th>Seller</th><th>Market</th>${extraCol ? "<th></th>" : ""}</tr>` +
    products.map((p) => `<tr>
      <td>#${p.id}</td><td>${esc(p.name)}</td><td>${badge(p.category)}</td><td>${esc(p.variety)}</td><td>${esc(p.grade)}</td>
      <td class="num">${rs(p.pricePerKg)}</td><td class="num">${kg(p.quantityKg)}</td><td class="num">${rs(p.totalValue)}</td>
      <td>${esc(p.seller)}</td><td>${esc(p.market)}</td>${extraCol ? `<td>${extraCol(p)}</td>` : ""}</tr>`).join("");
}

// ---------- navigation ----------
const loaders = {};
document.querySelectorAll(".nav").forEach((a) =>
  a.addEventListener("click", () => {
    document.querySelectorAll(".nav").forEach((n) => n.classList.remove("active"));
    document.querySelectorAll(".view").forEach((v) => v.classList.remove("active"));
    a.classList.add("active");
    $("#view-" + a.dataset.view).classList.add("active");
    if (loaders[a.dataset.view]) loaders[a.dataset.view]().catch((e) => toast(e.message, true));
    window.scrollTo(0, 0);
  })
);

// =====================================================================
// OVERVIEW
// =====================================================================
loaders.home = async () => {
  const [{ products }, orders, graph, bst] = await Promise.all([
    api("/api/products"), api("/api/orders"), api("/api/graph"), api("/api/bst"),
  ]);
  const cocoon = products.filter((p) => p.category === "Cocoon");
  const totalValue = products.reduce((s, p) => s + p.totalValue, 0);
  $("#stats").innerHTML = [
    [products.length, "Lots listed (linked list size)"],
    [kg(cocoon.reduce((s, p) => s + p.quantityKg, 0)), "Cocoon in stock"],
    [rs(totalValue), "Total inventory value"],
    [orders.pending.length, "Orders waiting in queue"],
    [graph.markets.length, "Markets in route graph"],
    [bst.height, "BST height (for " + bst.size + " nodes)"],
  ].map(([v, l]) => `<div class="stat"><b>${v}</b><span>${l}</span></div>`).join("");
};

// =====================================================================
// PHASE 1 - INVENTORY (linked list + undo stack)
// =====================================================================
loaders.inventory = async () => {
  const [{ products }, undo, graph] = await Promise.all([api("/api/products"), api("/api/undo"), api("/api/graph")]);
  $("#chain").innerHTML = `<span class="label">head</span><span class="arrow">&rarr;</span>` +
    products.map((p) => `<span class="node">#${p.id}</span><span class="arrow">&rarr;</span>`).join("") +
    `<span class="label">null</span>`;
  $("#productTable").innerHTML = productTable(products,
    (p) => `<button class="btn small danger" onclick="deleteProduct(${p.id})">Delete</button>`);
  $("#undoInfo").textContent = undo.size ? `Stack size ${undo.size} · top: ${undo.top}` : "Undo stack empty";
  $("#undoBtn").disabled = !undo.size;
  $("#marketList").innerHTML = graph.markets.map((m) => `<option value="${esc(m)}">`).join("");
};

onSubmit("#addForm", async (data, form) => {
  const r = await api("/api/products", data, "POST");
  toast(r.message);
  form.reset();
  loaders.inventory();
});

window.deleteProduct = async (id) => {
  try {
    const r = await api("/api/products/delete", { id }, "POST");
    toast(r.message);
    loaders.inventory();
  } catch (e) { toast(e.message, true); }
};

$("#undoBtn").addEventListener("click", async () => {
  try {
    const r = await api("/api/undo", {}, "POST");
    toast(r.message);
    loaders.inventory();
  } catch (e) { toast(e.message, true); }
});

// =====================================================================
// PHASE 1 - ORDERS (queue)
// =====================================================================
function statusBadge(s) {
  const cls = s === "COMPLETED" ? "ok" : s === "REJECTED" ? "bad" : "wait";
  return `<span class="badge ${cls}">${s}</span>`;
}

function renderOrders(o) {
  $("#queueVisual").innerHTML = o.pending.length
    ? o.pending.map((x, i) => `<div class="card ${i === 0 ? "front" : ""}">
        <span class="pos">${i === 0 ? "FRONT" : i === o.pending.length - 1 ? "REAR" : "#" + (i + 1)}</span>
        <b>Order #${x.id}</b><br>${esc(x.buyer)}<br>#${x.productId} ${esc(x.productName)}<br>
        ${kg(x.quantityKg)} · ${rs(x.amount)}</div>`).join("")
    : `<span class="empty">Queue is empty</span>`;
  $("#processedTable").innerHTML = o.processed.length
    ? `<tr><th>Order</th><th>Buyer</th><th>Product</th><th class="num">Qty</th><th>Bill expression</th><th class="num">Amount</th><th>Status</th><th>Remark</th></tr>` +
      o.processed.map((x) => `<tr><td>#${x.id}</td><td>${esc(x.buyer)}</td><td>#${x.productId} ${esc(x.productName)}</td>
        <td class="num">${kg(x.quantityKg)}</td><td><code>${esc(x.billExpression)}</code></td><td class="num">${rs(x.amount)}</td>
        <td>${statusBadge(x.status)}</td><td>${esc(x.remark)}</td></tr>`).join("")
    : "<tr><td class='muted'>No processed orders yet</td></tr>";
}

loaders.orders = async () => {
  const [{ products }, orders] = await Promise.all([api("/api/products"), api("/api/orders")]);
  $("#orderProduct").innerHTML = products.map((p) =>
    `<option value="${p.id}">#${p.id} ${esc(p.name)} — ${rs(p.pricePerKg)}/kg (${kg(p.quantityKg)})</option>`).join("");
  renderOrders(orders);
};

onSubmit("#orderForm", async (data, form) => {
  const r = await api("/api/orders", data, "POST");
  toast(r.message + " · bill " + rs(r.order.amount));
  form.querySelector("[name=quantityKg]").value = "";
  loaders.orders();
});

$("#processBtn").addEventListener("click", async () => {
  try {
    const r = await api("/api/orders/process", {}, "POST");
    toast(`Order #${r.order.id}: ${r.order.status} — ${r.order.remark}`, r.order.status === "REJECTED");
    loaders.orders();
  } catch (e) { toast(e.message, true); }
});

// =====================================================================
// PHASE 1 - BILL CALCULATOR (stack expression)
// =====================================================================
const tokenHtml = (list) => list.map((t) => `<span class="tok ${/^-?[0-9.]/.test(t) ? "" : "op"}">${esc(t)}</span>`).join("");

onSubmit("#exprForm", async (data) => {
  try {
    const r = await api("/api/expression", data, "POST");
    $("#exprResult").innerHTML = `
      <div class="muted">Tokens (infix)</div><div class="tokens">${tokenHtml(r.tokens)}</div>
      <div class="muted">Postfix (after operator stack)</div><div class="tokens">${tokenHtml(r.postfix)}</div>
      <div class="muted">Result (after operand stack)</div><div class="result-big">${rs(r.value)}</div>`;
  } catch (e) {
    $("#exprResult").innerHTML = `<div class="err-box">${esc(e.message)}</div>`;
  }
});

// =====================================================================
// PHASE 2 - tree drawing (shared by BST and category tree)
// =====================================================================
function drawTree(root, labelOf, highlight = new Set(), opts = {}) {
  const nodeW = opts.nodeW || 54, gapY = 70, r = opts.radius || 20;
  const nodes = [], edges = [];
  let x = 0;
  (function walk(n, depth, parent) {          // inorder walk gives x positions
    if (!n) return;
    const me = { n, depth };
    walk(n.left, depth + 1, me);
    me.x = x++;
    nodes.push(me);
    if (parent) edges.push([parent, me]);
    walk(n.right, depth + 1, me);
  })(root, 0, null);
  if (!nodes.length) return "<p class='muted'>Empty tree</p>";

  const depthMax = Math.max(...nodes.map((d) => d.depth));
  const top = r + 10;
  const W = nodes.length * nodeW + 40, H = depthMax * gapY + 2 * top;
  const px = (d) => 20 + d.x * nodeW + nodeW / 2, py = (d) => top + d.depth * gapY;
  const lines = edges.map(([a, b]) =>
    `<line x1="${px(a)}" y1="${py(a)}" x2="${px(b)}" y2="${py(b)}" stroke="#d9c9b0" stroke-width="2"/>`).join("");
  const circles = nodes.map((d) => {
    const hl = highlight.has(d.n);
    const [l1, l2] = labelOf(d.n);
    return `<g><circle cx="${px(d)}" cy="${py(d)}" r="${r}" fill="${hl ? "#6b2d5c" : "#fffdf8"}" stroke="#6b2d5c" stroke-width="2"/>
      <text x="${px(d)}" y="${py(d) + (l2 ? -1 : 4)}" text-anchor="middle" font-size="${opts.font || 12}" font-weight="600" fill="${hl ? "#fff" : "#6b2d5c"}">${esc(l1)}</text>
      ${l2 ? `<text x="${px(d)}" y="${py(d) + 12}" text-anchor="middle" font-size="10" fill="${hl ? "#fff" : "#7a6a5a"}">${esc(l2)}</text>` : ""}</g>`;
  }).join("");
  return `<svg width="${W}" height="${H}" viewBox="0 0 ${W} ${H}">${lines}${circles}</svg>`;
}

function findPathNodes(root, ids) {
  const set = new Set();
  let n = root;
  for (const id of ids) {
    while (n && n.id !== id) n = id < n.id ? n.left : n.right;
    if (n) set.add(n);
  }
  return set;
}

// =====================================================================
// PHASE 2 - BST
// =====================================================================
let bstCache = null;
loaders.bst = async (highlightIds = []) => {
  bstCache = await api("/api/bst");
  const hl = findPathNodes(bstCache.shape, highlightIds);
  $("#bstSvg").innerHTML = drawTree(bstCache.shape, (n) => ["#" + n.id], hl);
  $("#bstInfo").innerHTML = `
    <div><b>Size / height</b> ${bstCache.size} nodes, height ${bstCache.height}</div>
    <div><b>Inorder</b> ${bstCache.inorder.join(" → ")} <span class="muted">(Left-Root-Right: sorted)</span></div>
    <div><b>Preorder</b> ${bstCache.preorder.join(" → ")} <span class="muted">(Root-Left-Right)</span></div>
    <div><b>Postorder</b> ${bstCache.postorder.join(" → ")} <span class="muted">(Left-Right-Root)</span></div>`;
};

onSubmit("#bstForm", async (data) => {
  const r = await api("/api/bst/search", data);
  await loaders.bst(r.path);
  $("#bstResult").innerHTML = r.product
    ? `<p>Found <b>#${r.product.id} ${esc(r.product.name)}</b> (${rs(r.product.pricePerKg)}/kg, ${kg(r.product.quantityKg)}).
        Path: ${r.path.join(" → ")} — <b>${r.comparisons}</b> comparisons
        (walking the linked list would take ${r.linearWouldTake}).</p>`
    : `<div class="err-box">ID ${esc(data.id)} not found after ${r.comparisons} comparisons (path ${r.path.join(" → ") || "empty"}).</div>`;
});

// =====================================================================
// PHASE 2 - CATEGORY TREE
// =====================================================================
loaders.category = async () => {
  const r = await api("/api/category-tree");
  $("#catSvg").innerHTML = drawTree(r.tree, (n) => [n.label.replace(" Cocoon", "").replace(" Silk", "").replace("Sericulture Market", "Market"), n.count + " lots"],
    new Set(), { nodeW: 110, radius: 38, font: 11.5 });
  $("#catInfo").innerHTML = `
    <div><b>Preorder</b> ${r.preorder.map(esc).join(" → ")}</div>
    <div><b>Inorder</b> ${r.inorder.map(esc).join(" → ")}</div>
    <div><b>Postorder</b> ${r.postorder.map(esc).join(" → ")}</div>
    <div class="muted">Left child of a type node = Mulberry, right child = Vanya (Tasar / Eri / Muga). Counts update from the live inventory.</div>`;
};

// =====================================================================
// PHASE 2 - GRAPH
// =====================================================================
loaders.graph = async () => {
  const g = await api("/api/graph");
  const opts = g.markets.map((m) => `<option>${esc(m)}</option>`).join("");
  if (!$("#bfsFrom").options.length) {
    $("#bfsFrom").innerHTML = opts;
    $("#bfsTo").innerHTML = `<option value="">— none —</option>` + opts;
    $("#bfsTo").value = "Guwahati";
  }
  $("#adjList").innerHTML = g.adjacencyList.map((a) =>
    `<div style="margin-bottom:6px"><b>${esc(a.market)}</b> → ${a.routes.map((r) => `${esc(r.to)} <span class="muted">(${r.km} km)</span>`).join(" → ") || "<span class='muted'>no routes</span>"}</div>`).join("");
  const short = (m) => m.slice(0, 4);
  $("#matrix").innerHTML = `<tr><th></th>${g.markets.map((m) => `<th title="${esc(m)}">${esc(short(m))}</th>`).join("")}</tr>` +
    g.matrix.map((row, i) => `<tr><th title="${esc(g.markets[i])}">${esc(short(g.markets[i]))}</th>${row.map((v) =>
      `<td class="${v ? "edge" : "zero"}">${v}</td>`).join("")}</tr>`).join("");
};

onSubmit("#bfsForm", async (data) => {
  const r = await api("/api/graph/bfs", data);
  const maxLevel = Math.max(...r.levels.map((l) => l.level));
  let html = `<h3 style="margin-top:14px">BFS visiting order</h3><div class="path">${r.order.map((m, i) =>
    `<span class="stop">${i + 1}. ${esc(m)}</span>`).join("")}</div>`;
  html += `<div class="traversals">${[...Array(maxLevel + 1).keys()].map((lv) =>
    `<div><b>Level ${lv}</b> ${r.levels.filter((l) => l.level === lv).map((l) => esc(l.market)).join(", ")}</div>`).join("")}</div>`;
  if (r.path) {
    html += r.path.length
      ? `<h3 style="margin-top:16px">Fewest-stops route (${r.path.length - 1} hops, ${r.distanceKm} km)</h3>
         <div class="path">${r.path.map((m) => `<span class="stop">${esc(m)}</span>`).join("<span>→</span>")}</div>
         <p class="muted">Lots available at markets on this route:</p><div class="table-wrap"><table>${productTable(r.productsOnRoute)}</table></div>`
      : `<div class="err-box">No route found.</div>`;
  }
  $("#bfsResult").innerHTML = html;
});

// =====================================================================
// PHASE 3 - SEARCH
// =====================================================================
onSubmit("#linForm", async (data) => {
  const r = await api("/api/search/linear", data);
  $("#linResult").innerHTML = `<div class="summary"><div><b>${r.found.length}</b>matches</div><div><b>${r.comparisons}</b>comparisons</div></div>
    ${r.found.map((p) => `<div class="combo">#${p.id} <b>${esc(p.name)}</b> ${badge(p.category)} · ${rs(p.pricePerKg)}/kg · ${kg(p.quantityKg)} · ${esc(p.market)}</div>`).join("")}
    <details><summary class="muted">Show every step</summary><ol class="steps">${r.steps.map((s) => `<li>${esc(s)}</li>`).join("")}</ol></details>`;
});

onSubmit("#binForm", async (data) => {
  const { result: r, sortComparisons, sortedIds } = await api("/api/search/binary", data);
  $("#binResult").innerHTML = `<p class="muted">Step 1 — merge sort by ID (${sortComparisons} comparisons): ${sortedIds.join(", ")}</p>
    <div class="summary"><div><b>${r.found.length ? "Found" : "Not found"}</b>result</div><div><b>${r.comparisons}</b>comparisons</div></div>
    ${r.found.map((p) => `<div class="combo">#${p.id} <b>${esc(p.name)}</b> ${badge(p.category)} · ${rs(p.pricePerKg)}/kg · ${kg(p.quantityKg)} · ${esc(p.seller)}</div>`).join("")}
    <ol class="steps">${r.steps.map((s) => `<li>${esc(s)}</li>`).join("")}</ol>`;
});

// =====================================================================
// PHASE 3 - SORT
// =====================================================================
onSubmit("#sortForm", async (data) => {
  const r = await api("/api/sort", data);
  $("#sortInfo").innerHTML = `<div class="summary"><div><b>${esc(r.algorithm)}</b>algorithm</div>
    <div><b>${r.comparisons}</b>comparisons</div><div><b>${r.timeMicros} µs</b>time</div><div><b>${r.products.length}</b>lots</div></div>`;
  $("#sortTable").innerHTML = productTable(r.products);
});
loaders.sort = async () => { if (!$("#sortTable").innerHTML) $("#sortForm").requestSubmit(); };

// =====================================================================
// PHASE 3 - PERFORMANCE
// =====================================================================
$("#perfBtn").addEventListener("click", async () => {
  try {
    const { rows } = await api("/api/performance");
    $("#perfTable").innerHTML = `<tr><th class="num">n</th><th class="num">Insertion cmp</th><th class="num">≈ n²/4</th>
      <th class="num">Merge cmp</th><th class="num">≈ n log₂n</th><th class="num">Insertion ms</th><th class="num">Merge ms</th>
      <th class="num">Linear search cmp</th><th class="num">Binary search cmp</th><th class="num">⌈log₂n⌉</th></tr>` +
      rows.map((r) => `<tr><td class="num">${r.n}</td><td class="num">${r.insertionComparisons.toLocaleString()}</td><td class="num muted">${r.nSquaredQuarter.toLocaleString()}</td>
        <td class="num">${r.mergeComparisons.toLocaleString()}</td><td class="num muted">${r.nLogN.toLocaleString()}</td>
        <td class="num">${r.insertionMs}</td><td class="num">${r.mergeMs}</td>
        <td class="num">${r.linearComparisons}</td><td class="num">${r.binaryComparisons}</td><td class="num muted">${r.log2n}</td></tr>`).join("");
    const max = Math.max(...rows.map((r) => r.insertionComparisons));
    $("#perfBars").innerHTML = `<div class="bars"><div class="muted">Comparisons (bar length) — <span style="color:#b9853a">■ insertion</span> <span style="color:#6b2d5c">■ merge</span></div>` +
      rows.map((r) => `<div class="bar-row"><span>n = ${r.n}</span><div>
        <div class="bar ins" style="width:${Math.max(0.3, (r.insertionComparisons / max) * 100)}%"></div>
        <div class="bar mer" style="width:${Math.max(0.3, (r.mergeComparisons / max) * 100)}%;margin-top:2px"></div></div></div>`).join("") + "</div>";
  } catch (e) { toast(e.message, true); }
});

// =====================================================================
// PHASE 4 - GREEDY
// =====================================================================
onSubmit("#greedyForm", async (data) => {
  if (!data.placeOrders) data.placeOrders = "false";
  const r = await api("/api/greedy", data, "POST");
  $("#greedyResult").innerHTML = `<div class="summary"><div><b>${kg(r.totalKg)}</b>total bought</div>
      <div><b>${rs(r.totalCost)}</b>spent</div><div><b>${rs(r.remainingBudget)}</b>left over</div>
      <div><b>${r.items.length}</b>lots used</div></div>
    <table><tr><th>Lot</th><th>Seller / Market</th><th class="num">Price/kg</th><th class="num">Available</th><th class="num">Taken</th><th class="num">Cost</th></tr>
      ${r.items.map((i) => `<tr><td>#${i.lot.id} ${esc(i.lot.name)}</td><td>${esc(i.lot.seller)}, ${esc(i.lot.market)}</td>
        <td class="num">${rs(i.lot.pricePerKg)}</td><td class="num">${kg(i.lot.quantityKg)}</td><td class="num"><b>${kg(i.kg)}</b></td><td class="num">${rs(i.cost)}</td></tr>`).join("")}</table>
    <ol class="steps">${r.steps.map((s) => `<li>${esc(s)}</li>`).join("")}</ol>
    ${r.ordersPlaced.length ? `<p><span class="badge ok">${r.ordersPlaced.length} orders added to the queue</span> — see Orders (Queue).</p>` : ""}`;
});

// =====================================================================
// PHASE 4 - DP
// =====================================================================
loaders.dp = async () => {
  if ($("#dpMarket").options.length > 1) return;
  const g = await api("/api/graph");
  $("#dpMarket").innerHTML += g.markets.map((m) => `<option>${esc(m)}</option>`).join("");
};

onSubmit("#dpForm", async (data) => {
  const r = await api("/api/dp", data, "POST");
  const pct = r.capacity ? Math.round((r.usedKg / r.capacity) * 100) : 0;
  $("#dpResult").innerHTML = `<div class="summary"><div><b>${rs(r.totalValue)}</b>maximum value</div>
      <div><b>${r.usedKg} / ${r.capacity} kg</b>truck used (${pct}%)</div><div><b>${r.chosen.length} of ${r.lotsConsidered}</b>lots loaded</div>
      <div><b>${r.tableCells.toLocaleString()}</b>DP table cells</div></div>
    <div class="table-wrap"><table>${productTable(r.chosen)}</table></div>`;
});

// =====================================================================
// PHASE 4 - BACKTRACKING
// =====================================================================
onSubmit("#btForm", async (data) => {
  const r = await api("/api/backtrack", data, "POST");
  $("#btResult").innerHTML = `<div class="summary"><div><b>${r.combinations.length}${r.limitReached ? "+" : ""}</b>combinations</div>
      <div><b>${r.nodesExplored}</b>recursive calls</div><div><b>${r.branchesPruned}</b>branches pruned</div></div>
    ${r.combinations.length ? r.combinations.map((c, i) => `<div class="combo"><b>Option ${i + 1}:</b>
        ${c.map((p) => `#${p.id} ${esc(p.name)} (${kg(p.quantityKg)}, ${esc(p.market)})`).join(" + ")}
        = <b>${kg(c.reduce((s, p) => s + p.quantityKg, 0))}</b> · ${rs(c.reduce((s, p) => s + p.totalValue, 0))}</div>`).join("")
      : `<div class="err-box">No combination of whole lots adds up to exactly ${kg(r.target)}.</div>`}
    ${r.limitReached ? `<p class="muted">Showing the first ${r.combinations.length} combinations.</p>` : ""}`;
});

// ---------- start ----------
loaders.home().catch((e) => toast("Cannot reach the Java server: " + e.message, true));
