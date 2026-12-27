package me.ramidzkh.mekae2.data;

import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

public class MekAE2DataGenerators {

    public static void onGatherRegistryEntries(GatherDataRegistryEntriesEvent event) {
        event.recipe(RecipeProvider::new);
    }

    public static void onGatherClientData(GatherDataEvent.Client event) {
        event.addProvider(BlockTagsProvider::new);
        event.addProvider(ItemTagsProvider::new);
        event.addProvider(ItemModelProvider::new);
    }
}
