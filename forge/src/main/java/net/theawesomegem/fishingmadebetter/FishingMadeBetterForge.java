package net.theawesomegem.fishingmadebetter;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.theawesomegem.fishingmadebetter.registry.ModItems;

@Mod(Constants.MOD_ID)
public class FishingMadeBetterForge {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Constants.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Constants.MOD_ID);
    private static final Map<String, RegistryObject<Item>> REGISTERED_ITEMS = new LinkedHashMap<>();

    static {
        ModItems.ITEMS.forEach(definition -> REGISTERED_ITEMS.put(
                definition.path(),
                ITEMS.register(definition.path(), () -> new Item(new Item.Properties()))
        ));

        CREATIVE_MODE_TABS.register("main", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(Component.translatable("itemGroup.fishingmadebetter"))
                .icon(() -> new ItemStack(REGISTERED_ITEMS.get("fishing_rod_wood").get()))
                .displayItems((parameters, output) -> REGISTERED_ITEMS.values().forEach(item -> output.accept(item.get())))
                .build());
    }

    public FishingMadeBetterForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modBus);
        CREATIVE_MODE_TABS.register(modBus);
        FishingMadeBetter.init();
    }
}
