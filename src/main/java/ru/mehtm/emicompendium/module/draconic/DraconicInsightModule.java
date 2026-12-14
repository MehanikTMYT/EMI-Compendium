package ru.mehtm.emicompendium.module.draconic;

import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;
import ru.mehtm.emicompendium.EmiCompendium;
import ru.mehtm.emicompendium.api.CompendiumModule;

import java.util.List;
import java.util.Optional;

public final class DraconicInsightModule implements CompendiumModule {
    private static boolean isAvailable() {
        return ModList.get().isLoaded(DraconicInsightCatalog.DE_MOD_ID);
    }

    @Override
    public String id() {
        return DraconicInsightCatalog.MODULE_ID;
    }

    @Override
    public void register(EmiRegistry registry) {
        if (!isAvailable()) {
            return;
        }
        for (var resolved : DraconicInsightCatalog.resolve(DraconicInsightModule::findItem)) {
            var entry = resolved.entry();
            EmiStack stack = EmiStack.of(resolved.item());
            if (stack.isEmpty()) {
                continue;
            }
            List<Component> text = entry.translationKeys().stream()
                .<Component>map(Component::translatable)
                .toList();
            registry.addRecipe(new EmiInfoRecipe(
                List.of(stack), text, EmiCompendium.id(entry.recipePath())
            ));
        }
    }

    private static Optional<Item> findItem(String path) {
        Identifier id = Identifier.fromNamespaceAndPath(DraconicInsightCatalog.DE_MOD_ID, path);
        return BuiltInRegistries.ITEM.get(id)
            .map(holder -> holder.value())
            .filter(item -> item != Items.AIR);
    }
}
