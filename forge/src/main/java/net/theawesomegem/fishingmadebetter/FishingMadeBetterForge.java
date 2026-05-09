package net.theawesomegem.fishingmadebetter;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.theawesomegem.fishingmadebetter.common.block.BaitBoxBlock;
import net.theawesomegem.fishingmadebetter.common.item.BaitBoxItem;
import net.theawesomegem.fishingmadebetter.registry.ModBlocks;
import net.theawesomegem.fishingmadebetter.registry.ModItems;

@Mod(Constants.MOD_ID)
public class FishingMadeBetterForge {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Constants.MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Constants.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Constants.MOD_ID);
    private static final RegistryObject<Block> BAIT_BOX = BLOCKS.register(ModBlocks.BAIT_BOX.path(), BaitBoxBlock::new);
    private static final Map<String, RegistryObject<Item>> REGISTERED_ITEMS = new LinkedHashMap<>();

    static {
        REGISTERED_ITEMS.put(ModBlocks.BAIT_BOX.path(), ITEMS.register(
                ModBlocks.BAIT_BOX.path(),
                () -> new BaitBoxItem(BAIT_BOX.get(), new Item.Properties())
        ));

        ModItems.ITEMS.forEach(definition -> REGISTERED_ITEMS.put(
                definition.path(),
                ITEMS.register(definition.path(), () -> ModItems.create(definition.path()))
        ));

        CREATIVE_MODE_TABS.register("main", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(Component.translatable("itemGroup.fishingmadebetter"))
                .icon(() -> new ItemStack(REGISTERED_ITEMS.get("fishing_rod_wood").get()))
                .displayItems((parameters, output) -> REGISTERED_ITEMS.values().forEach(item -> output.accept(item.get())))
                .build());
    }

    public FishingMadeBetterForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        CREATIVE_MODE_TABS.register(modBus);
        FishingMadeBetter.init();
    }
}
