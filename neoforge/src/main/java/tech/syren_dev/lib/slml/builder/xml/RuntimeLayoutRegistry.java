package tech.syren_dev.lib.slml.builder.xml;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.resources.ResourceLocation;

/**
 * In-memory layout source for runtime/server-synced XML.
 */
public final class RuntimeLayoutRegistry {
    private static final ConcurrentHashMap<ResourceLocation, String> LAYOUTS = new ConcurrentHashMap<>();
    private static final AtomicLong REVISION = new AtomicLong(0);

    /**
     * Creates a new RuntimeLayoutRegistry instance and initializes the internal state required for safe use by callers.
     * @param layouts the collection of values consumed by this operation
     */
    private RuntimeLayoutRegistry() {}

    public static void replaceAll(Map<ResourceLocation, String> layouts) {
        LAYOUTS.clear();
        if (layouts != null && !layouts.isEmpty()) {
            LAYOUTS.putAll(layouts);
        }
        REVISION.incrementAndGet();
    }

    /**
     * Clears the current state and resets any cached values tied to it.
     */
    public static void clear() {
        LAYOUTS.clear();
        REVISION.incrementAndGet();
    }

    /**
     * Computes and returns the get operation for this instance.
     * @param id the id input used by this operation
     * @return the computed result produced by this operation
     */
    public static Optional<String> get(ResourceLocation id) {
        return Optional.ofNullable(LAYOUTS.get(id));
    }

    /**
     * Computes and returns the revision operation for this instance.
     * @return the computed result produced by this operation
     */
    public static long revision() {
        return REVISION.get();
    }

    public static Map<ResourceLocation, String> snapshot() {
        return Collections.unmodifiableMap(new ConcurrentHashMap<>(LAYOUTS));
    }
}
