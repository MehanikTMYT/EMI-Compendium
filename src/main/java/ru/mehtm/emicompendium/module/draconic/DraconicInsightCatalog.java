package ru.mehtm.emicompendium.module.draconic;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;

/** Version-tolerant descriptions; no game classes or numeric DE mechanics. */
final class DraconicInsightCatalog {
    static final String DE_MOD_ID = "draconicevolution";
    static final String MODULE_ID = "draconic_insight_ref";
    private static final String RECIPE_PREFIX = "/info/" + MODULE_ID + "/";
    private static final String KEY_PREFIX = "emi_compendium." + MODULE_ID + ".";
    private static final Pattern PATH = Pattern.compile("[a-z0-9_]+");
    private static final List<Entry> ENTRIES = buildEntries();

    enum Family {
        RELAY("relay", "relay_crystal"),
        DIRECT_IO("direct_io", "io_crystal"),
        WIRELESS("wireless", "wireless_crystal"),
        BINDER("binder", "crystal_binder");

        final String key;
        final String itemSuffix;

        Family(String key, String itemSuffix) {
            this.key = key;
            this.itemSuffix = itemSuffix;
        }
    }

    enum Tier {
        DRACONIUM("basic", "draconium"),
        WYVERN("wyvern", "wyvern"),
        DRACONIC("draconic", "draconic");

        final String itemPrefix;
        final String key;

        Tier(String itemPrefix, String key) {
            this.itemPrefix = itemPrefix;
            this.key = key;
        }
    }

    record Entry(String itemPath, Family family, Tier tier) {
        Entry {
            Objects.requireNonNull(family, "family");
            if (itemPath == null || !PATH.matcher(itemPath).matches()) {
                throw new IllegalArgumentException("Invalid DE item path: " + itemPath);
            }
            if ((family == Family.BINDER) != (tier == null)) {
                throw new IllegalArgumentException("Only a Binder entry has no tier");
            }
        }

        String itemId() {
            return DE_MOD_ID + ":" + itemPath;
        }

        String recipePath() {
            return RECIPE_PREFIX + itemPath;
        }

        List<String> translationKeys() {
            String description = KEY_PREFIX + "family." + family.key;
            return family == Family.BINDER
                ? List.of(description, KEY_PREFIX + "binder.links")
                : List.of(description, KEY_PREFIX + "tier." + tier.key, KEY_PREFIX + "crystal.links");
        }
    }

    record Resolved<T>(Entry entry, T item) {}

    private DraconicInsightCatalog() {}

    static List<Entry> entries() {
        return ENTRIES;
    }

    /** Re-resolve on every EMI reload. Never retain a previous registry's items. */
    static <T> List<Resolved<T>> resolve(Function<String, Optional<T>> lookup) {
        List<Resolved<T>> present = new ArrayList<>();
        for (Entry entry : ENTRIES) {
            lookup.apply(entry.itemPath()).ifPresent(item -> present.add(new Resolved<>(entry, item)));
        }
        return List.copyOf(present);
    }

    private static List<Entry> buildEntries() {
        List<Entry> entries = new ArrayList<>();
        for (Family family : Family.values()) {
            if (family == Family.BINDER) {
                entries.add(new Entry(family.itemSuffix, family, null));
            } else {
                for (Tier tier : Tier.values()) {
                    entries.add(new Entry(tier.itemPrefix + "_" + family.itemSuffix, family, tier));
                }
            }
        }
        return validateUnique(entries);
    }

    static List<Entry> validateUnique(List<Entry> entries) {
        Set<String> items = new HashSet<>();
        Set<String> recipes = new HashSet<>();
        for (Entry entry : entries) {
            if (!items.add(entry.itemId()) || !recipes.add(entry.recipePath())) {
                throw new IllegalArgumentException("Duplicate crystal entry: " + entry.itemId());
            }
        }
        return List.copyOf(entries);
    }
}
