package net.theawesomegem.fishingmadebetter;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.theawesomegem.fishingmadebetter.registry.ModItems;

@Mod(Constants.MOD_ID)
public class FishingMadeBetterForge {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Constants.MOD_ID);

    public FishingMadeBetterForge() {
        ModItems.ITEMS.forEach(definition -> ITEMS.register(definition.path(), () -> new Item(new Item.Properties())));

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modBus);
        FishingMadeBetter.init();
    }
}
