package net.theawesomegem.fishingmadebetter;

import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.theawesomegem.fishingmadebetter.registry.ModItems;

public class FishingMadeBetterFabric implements ModInitializer {
    private static final Map<String, Item> REGISTERED_ITEMS = new LinkedHashMap<>();

    @Override
    public void onInitialize() {
        ModItems.ITEMS.forEach(definition -> Registry.register(
                BuiltInRegistries.ITEM,
                new ResourceLocation(definition.namespace(), definition.path()),
                createItem(definition.path())
        ));

        Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                new ResourceLocation(Constants.MOD_ID, "main"),
                CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                        .title(Component.translatable("itemGroup.fishingmadebetter"))
                        .icon(() -> new ItemStack(REGISTERED_ITEMS.get("fishing_rod_wood")))
                        .displayItems((parameters, output) -> REGISTERED_ITEMS.values().forEach(output::accept))
                        .build()
        );

        FishingMadeBetter.init();
    }

    private static Item createItem(String path) {
        Item item = new Item(new Item.Properties());
        REGISTERED_ITEMS.put(path, item);
        return item;
    }
}
