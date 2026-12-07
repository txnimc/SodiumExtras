package toni.sodiumextras.feature;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** How often each tweak did something. Only the playtest checks read it (java counted fog). */
public final class Stats {
    private static final ConcurrentHashMap<String, AtomicLong> COUNTS = new ConcurrentHashMap<>();
    public static volatile String lastHudText = "";

    private Stats() {
    }

    public static void count(String name) {
        COUNTS.computeIfAbsent(name, k -> new AtomicLong()).incrementAndGet();
    }

    public static long get(String name) {
        AtomicLong count = COUNTS.get(name);
        return count == null ? 0 : count.get();
    }

    public static void reset() {
        COUNTS.clear();
    }
}
