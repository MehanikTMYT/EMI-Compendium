package ru.mehtm.emicompendium.module.draconic;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static ru.mehtm.emicompendium.module.draconic.DraconicInsightCatalog.Family;
import static ru.mehtm.emicompendium.module.draconic.DraconicInsightCatalog.Tier;

public final class DraconicInsightCatalogTest {
    private DraconicInsightCatalogTest() {}

    public static void main(String[] args) {
        var entries = DraconicInsightCatalog.entries();
        if (args.length == 1 && args[0].equals("--translation-keys")) {
            entries.stream().flatMap(e -> e.translationKeys().stream()).distinct().sorted().forEach(System.out::println);
            return;
        }
        run("exact 9 crystals plus Binder", () -> {
            Set<String> expected = Set.of(
                "draconicevolution:basic_relay_crystal", "draconicevolution:wyvern_relay_crystal",
                "draconicevolution:draconic_relay_crystal", "draconicevolution:basic_io_crystal",
                "draconicevolution:wyvern_io_crystal", "draconicevolution:draconic_io_crystal",
                "draconicevolution:basic_wireless_crystal", "draconicevolution:wyvern_wireless_crystal",
                "draconicevolution:draconic_wireless_crystal", "draconicevolution:crystal_binder"
            );
            check(entries.size() == expected.size());
            check(new HashSet<>(entries.stream().map(DraconicInsightCatalog.Entry::itemId).toList()).equals(expected));
        });
        run("stable unique recipe IDs", () -> {
            Set<String> seen = new HashSet<>();
            for (var entry : entries) {
                check(seen.add(entry.recipePath()));
                check(entry.recipePath().equals("/info/draconic_insight_ref/" + entry.itemPath()));
            }
        });
        run("rejects malformed item paths and wrong tier", () -> {
            for (String invalid : List.of("", "A", "other:thing", "../thing", "a/b", "foo bar")) {
                rejects(() -> new DraconicInsightCatalog.Entry(invalid, Family.RELAY, Tier.DRACONIUM));
            }
            rejects(() -> new DraconicInsightCatalog.Entry("crystal_binder", Family.BINDER, Tier.WYVERN));
            rejects(() -> new DraconicInsightCatalog.Entry("basic_relay_crystal", Family.RELAY, null));
        });
        run("rejects duplicate catalog entries", () ->
            rejects(() -> DraconicInsightCatalog.validateUnique(List.of(entries.getFirst(), entries.getFirst()))));
        run("empty registry yields no page candidates", () ->
            check(DraconicInsightCatalog.resolve(path -> Optional.empty()).isEmpty()));
        run("missing item skipped, next reload re-resolves", () -> {
            var partial = DraconicInsightCatalog.resolve(path ->
                path.equals("crystal_binder") ? Optional.empty() : Optional.of(path));
            var first = DraconicInsightCatalog.resolve(Optional::of);
            var second = DraconicInsightCatalog.resolve(Optional::of);
            check(partial.size() == 9);
            check(partial.stream().noneMatch(r -> r.entry().family() == Family.BINDER));
            check(first.size() == 10 && first.equals(second));
        });
        run("each page has nonempty, distinct translation keys", () -> {
            for (var entry : entries) {
                var keys = entry.translationKeys();
                check(keys.size() == (entry.tier() == null ? 2 : 3));
                check(new HashSet<>(keys).size() == keys.size());
                check(keys.stream().allMatch(k -> k.startsWith("emi_compendium.draconic_insight_ref.")));
            }
        });
    }

    private static void run(String name, Runnable test) {
        test.run();
        System.out.println("PASS: " + name);
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("Unexpected catalog result");
    }

    private static void rejects(Runnable command) {
        try {
            command.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expected IllegalArgumentException");
    }
}
