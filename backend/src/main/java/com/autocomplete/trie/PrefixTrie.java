package com.autocomplete.trie;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Prefix trie for UTF-16 code units (supports spaces and typical text).
 */
public final class PrefixTrie {

    private final Node root = new Node();

    public void insert(String displayTerm, long seedWeight) {
        String t = displayTerm == null ? "" : displayTerm.trim();
        if (t.isEmpty()) {
            return;
        }
        Node cur = root;
        for (int i = 0; i < t.length(); i++) {
            char c = keyChar(t.charAt(i));
            cur = cur.children.computeIfAbsent(c, k -> new Node());
        }
        if (cur.terminal == null) {
            cur.terminal = new Terminal(t, seedWeight);
        } else {
            long w = Math.max(cur.terminal.seedWeight(), seedWeight);
            cur.terminal = new Terminal(cur.terminal.displayTerm(), w);
        }
    }

    /**
     * Returns all complete terms in the subtree under the given prefix (prefix may be empty for full scan — caller should avoid).
     */
    public List<Terminal> termsWithPrefix(String prefix) {
        String p = prefix == null ? "" : prefix.trim();
        Node cur = root;
        for (int i = 0; i < p.length(); i++) {
            char c = keyChar(p.charAt(i));
            cur = cur.children.get(c);
            if (cur == null) {
                return List.of();
            }
        }
        List<Terminal> out = new ArrayList<>();
        collect(cur, out);
        return out;
    }

    private static void collect(Node node, List<Terminal> out) {
        if (node.terminal != null) {
            out.add(node.terminal);
        }
        for (Node child : node.children.values()) {
            collect(child, out);
        }
    }

    public static String normalizeKey(String s) {
        if (s == null) {
            return "";
        }
        return s.trim().toLowerCase(Locale.ROOT);
    }

    private static char keyChar(char c) {
        return Character.toLowerCase(c);
    }

    public static final class Terminal {
        private final String displayTerm;
        private final long seedWeight;

        public Terminal(String displayTerm, long seedWeight) {
            this.displayTerm = displayTerm;
            this.seedWeight = seedWeight;
        }

        public String displayTerm() {
            return displayTerm;
        }

        public String normalizedKey() {
            return normalizeKey(displayTerm);
        }

        public long seedWeight() {
            return seedWeight;
        }
    }

    private static final class Node {
        private final Map<Character, Node> children = new HashMap<>();
        private Terminal terminal;
    }
}
