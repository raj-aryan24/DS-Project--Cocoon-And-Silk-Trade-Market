package com.cocoonsilk.service;

import com.cocoonsilk.model.Product;
import com.cocoonsilk.phase2.MarketGraph;

import java.util.ArrayList;
import java.util.List;

/**
 * PHASE 1 - "Defining project input data (list of elements/records)".
 *
 * Starting records for the marketplace. Prices are indicative values for a student project.
 *
 * NOTE: IDs are inserted in a "middle-first" order (108, 104, 112, ...) so that the
 * Binary Search Tree built from them is balanced (height 4 instead of 14).
 * Inserting 101, 102, 103... in order would make the BST look like a linked list -
 * a good point to mention in the viva!
 */
public class SampleData {

    public static List<Product> products() {
        List<Product> list = new ArrayList<>();
        list.add(new Product(108, "Mulberry Cocoon (Organic)",  "Cocoon", "Mulberry", "A",   720, 80,  "Manjunath S",              "Kolar"));
        list.add(new Product(104, "Eri Cut Cocoon",             "Cocoon", "Eri",      "B",   450, 60,  "Assam Eri Growers",        "Guwahati"));
        list.add(new Product(112, "Dupion Silk",                "Silk",   "Mulberry", "C",  3100, 45,  "Mysuru Silk House",        "Mysuru"));
        list.add(new Product(102, "Cross-breed Mulberry Cocoon","Cocoon", "Mulberry", "B",   520, 200, "Lakshmi Devi",             "Sidlaghatta"));
        list.add(new Product(106, "Raw Silk 2A",                "Silk",   "Mulberry", "A",  5200, 40,  "Karnataka Silk Reelers",   "Ramanagara"));
        list.add(new Product(110, "Eri Spun Silk",              "Silk",   "Eri",      "B",  2800, 50,  "NE Eri Spinners",          "Guwahati"));
        list.add(new Product(114, "Mulberry Cocoon (CSR)",      "Cocoon", "Mulberry", "B",   600, 150, "Gowramma",                 "Mysuru"));
        list.add(new Product(101, "Bivoltine Mulberry Cocoon",  "Cocoon", "Mulberry", "A",   680, 120, "Ravi Kumar",               "Ramanagara"));
        list.add(new Product(103, "Tasar Cocoon",               "Cocoon", "Tasar",    "A",   380, 90,  "Jharkhand Tasar Co-op",    "Bhagalpur"));
        list.add(new Product(105, "Muga Cocoon",                "Cocoon", "Muga",     "A",  1200, 25,  "Sualkuchi Muga Farm",      "Guwahati"));
        list.add(new Product(107, "Raw Silk 3A",                "Silk",   "Mulberry", "A",  5600, 30,  "Sidlaghatta Reeling Unit", "Sidlaghatta"));
        list.add(new Product(109, "Tasar Silk Yarn",            "Silk",   "Tasar",    "B",  4200, 35,  "Bhagalpur Weavers Co-op",  "Bhagalpur"));
        list.add(new Product(111, "Muga Silk Yarn",             "Silk",   "Muga",     "A", 18000, 10,  "Sualkuchi Muga Farm",      "Guwahati"));
        list.add(new Product(113, "Twisted Silk Yarn",          "Silk",   "Mulberry", "B",  4800, 55,  "Dharmavaram Traders",      "Dharmavaram"));
        return list;
    }

    /** Trade routes between sericulture markets (approximate road distance in km). */
    public static void loadMarkets(MarketGraph g) {
        g.addRoute("Ramanagara", "Bengaluru", 50);
        g.addRoute("Ramanagara", "Mysuru", 95);
        g.addRoute("Bengaluru", "Sidlaghatta", 75);
        g.addRoute("Bengaluru", "Kolar", 70);
        g.addRoute("Sidlaghatta", "Kolar", 55);
        g.addRoute("Bengaluru", "Hosur", 40);
        g.addRoute("Bengaluru", "Dharmavaram", 210);
        g.addRoute("Hosur", "Kanchipuram", 200);
        g.addRoute("Bengaluru", "Varanasi", 1900);
        g.addRoute("Varanasi", "Bhagalpur", 470);
        g.addRoute("Bhagalpur", "Guwahati", 720);
    }
}
