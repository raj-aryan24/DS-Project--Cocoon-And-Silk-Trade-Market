package com.cocoonsilk.server;

import java.util.List;

/**
 * Tiny JSON builder so the project needs NO external libraries.
 *   new Json().put("name", "Raw Silk").put("price", 5200).toString()
 *   -> {"name":"Raw Silk","price":5200}
 */
public class Json {

    private final StringBuilder sb = new StringBuilder("{");
    private boolean first = true;

    /** Adds a String / Number / Boolean / null value. */
    public Json put(String key, Object value) {
        return raw(key, value(value));
    }

    /** Adds a value that is already valid JSON text (an object or array). */
    public Json raw(String key, String rawJson) {
        if (!first) sb.append(',');
        first = false;
        sb.append(quote(key)).append(':').append(rawJson);
        return this;
    }

    @Override
    public String toString() {
        return sb + "}";
    }

    // ---------- static helpers ----------

    public static String value(Object v) {
        if (v == null) return "null";
        if (v instanceof Boolean) return v.toString();
        if (v instanceof Integer || v instanceof Long) return v.toString();
        if (v instanceof Number) return number(((Number) v).doubleValue());
        return quote(v.toString());
    }

    public static String number(double d) {
        if (Double.isNaN(d) || Double.isInfinite(d)) return "null";
        if (d == Math.rint(d) && Math.abs(d) < 1e15) return String.valueOf((long) d);
        return String.valueOf(Math.round(d * 100.0) / 100.0);
    }

    public static String quote(String s) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': out.append("\\\""); break;
                case '\\': out.append("\\\\"); break;
                case '\n': out.append("\\n"); break;
                case '\r': out.append("\\r"); break;
                case '\t': out.append("\\t"); break;
                default:
                    if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
                    else out.append(c);
            }
        }
        return out.append('"').toString();
    }

    /** Joins items that are already JSON text into a JSON array. */
    public static String array(List<String> rawItems) {
        return "[" + String.join(",", rawItems) + "]";
    }

    /** Converts plain strings into a JSON array of strings. */
    public static String stringArray(List<String> items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(quote(items.get(i)));
        }
        return sb.append(']').toString();
    }
}
