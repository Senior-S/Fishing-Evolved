package net.theawesomegem.fishingmadebetter;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.theawesomegem.fishingmadebetter.registry.ModItems;

public class FishingMadeBetterFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ModItems.ITEMS.forEach(definition -> Registry.register(
                BuiltInRegistries.ITEM,
                new ResourceLocation(definition.namespace(), definition.path()),
                new Item(new Item.Properties())
        ));

        FishingMadeBetter.init();
    }
}
