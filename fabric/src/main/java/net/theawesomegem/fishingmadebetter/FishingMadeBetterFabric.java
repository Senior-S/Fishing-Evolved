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
import net.minecraft.world.level.block.Block;
import net.theawesomegem.fishingmadebetter.common.block.BaitBoxBlock;
import net.theawesomegem.fishingmadebetter.common.item.BaitBoxItem;
import net.theawesomegem.fishingmadebetter.registry.ModBlocks;
import net.theawesomegem.fishingmadebetter.registry.ModItems;

public class FishingMadeBetterFabric implements ModInitializer {
    private static final Map<String, Item> REGISTERED_ITEMS = new LinkedHashMap<>();
    private static final Map<String, Block> REGISTERED_BLOCKS = new LinkedHashMap<>();

    @Override
    public void onInitialize() {
        Block baitBox = Registry.register(
                BuiltInRegistries.BLOCK,
                new ResourceLocation(ModBlocks.BAIT_BOX.namespace(), ModBlocks.BAIT_BOX.path()),
                new BaitBoxBlock()
        );
        REGISTERED_BLOCKS.put(ModBlocks.BAIT_BOX.path(), baitBox);

        Registry.register(
                BuiltInRegistries.ITEM,
                new ResourceLocation(ModBlocks.BAIT_BOX.namespace(), ModBlocks.BAIT_BOX.path()),
                createBlockItem(ModBlocks.BAIT_BOX.path(), baitBox)
        );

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
                        .displayItems((parameters, output) -> {
                            output.accept(REGISTERED_ITEMS.get(ModBlocks.BAIT_BOX.path()));
                            REGISTERED_ITEMS.values().stream()
                                    .filter(item -> item != REGISTERED_ITEMS.get(ModBlocks.BAIT_BOX.path()))
                                    .forEach(output::accept);
                        })
                        .build()
        );

        FishingMadeBetter.init();
    }

    private static Item createItem(String path) {
        Item item = new Item(new Item.Properties());
        REGISTERED_ITEMS.put(path, item);
        return item;
    }

    private static Item createBlockItem(String path, Block block) {
        Item item = new BaitBoxItem(block, new Item.Properties());
        REGISTERED_ITEMS.put(path, item);
        return item;
    }
}
