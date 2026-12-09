package com.ecosched.web;

import java.util.LinkedHashMap;
import java.util.Map;

/** Tiny JSON writer (no external libraries). */
public final class Json {
    private Json() {}

    public static String write(Object o) { StringBuilder sb = new StringBuilder(); w(sb, o); return sb.toString(); }

    public static Map<String, Object> obj(Object... kv) {
        LinkedHashMap<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], kv[i + 1]);
        return m;
    }

    private static void w(StringBuilder sb, Object o) {
        if (o == null) sb.append("null");
        else if (o instanceof String s) {
            sb.append('"');
            for (char c : s.toCharArray()) {
                switch (c) {
                    case '"' -> sb.append("\\\"");
                    case '\\' -> sb.append("\\\\");
                    case '\n' -> sb.append("\\n");
                    case '\r' -> sb.append("\\r");
                    case '\t' -> sb.append("\\t");
                    default -> { if (c < 0x20) sb.append(String.format("\\u%04x", (int) c)); else sb.append(c); }
                }
            }
            sb.append('"');
        }
        else if (o instanceof Double d) { if (d.isNaN() || d.isInfinite()) sb.append("null"); else sb.append(d); }
        else if (o instanceof Number || o instanceof Boolean) sb.append(o);
        else if (o instanceof Map<?, ?> m) {
            sb.append('{'); boolean first = true;
            for (var e : m.entrySet()) { if (!first) sb.append(','); first = false; w(sb, String.valueOf(e.getKey())); sb.append(':'); w(sb, e.getValue()); }
            sb.append('}');
        }
        else if (o instanceof Iterable<?> it) {
            sb.append('['); boolean first = true;
            for (Object x : it) { if (!first) sb.append(','); first = false; w(sb, x); }
            sb.append(']');
        }
        else if (o instanceof Enum<?> en) w(sb, en.name());
        else w(sb, o.toString());
    }
}
