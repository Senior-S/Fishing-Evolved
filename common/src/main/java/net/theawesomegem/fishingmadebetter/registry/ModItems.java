package net.theawesomegem.fishingmadebetter.registry;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.theawesomegem.fishingmadebetter.common.item.FishSliceItem;
import net.theawesomegem.fishingmadebetter.common.item.KnifeItem;
import net.theawesomegem.fishingmadebetter.Constants;

public final class ModItems {
    public static final List<ItemDefinition> ITEMS = List.of(
            item("fishing_rod_wood"),
            item("fishing_rod_iron"),
            item("fishing_rod_diamond"),
            item("fillet_knife_wood"),
            item("fillet_knife_iron"),
            item("fillet_knife_diamond"),
            item("scaling_knife_wood"),
            item("scaling_knife_iron"),
            item("scaling_knife_diamond"),
            item("fish_slice_raw"),
            item("fish_slice_cooked"),
            item("fish_tracker_iron"),
            item("fish_tracker_gold"),
            item("fish_tracker_diamond"),
            item("fish_tracker_obsidian"),
            item("fish_tracker_void"),
            item("reel_basic"),
            item("reel_fast"),
            item("reel_long"),
            item("bobber_basic"),
            item("bobber_obsidian"),
            item("bobber_void"),
            item("bobber_heavy"),
            item("bobber_lightweight"),
            item("hook_basic"),
            item("hook_barbed"),
            item("hook_fatty"),
            item("hook_shiny"),
            item("hook_magnetic"),
            item("fish_bucket"),
            item("bait_bucket")
    );

    private ModItems() {
    }

    private static ItemDefinition item(String path) {
        return new ItemDefinition(Constants.MOD_ID, path);
    }

    public static Item create(String path) {
        return switch (path) {
            case "fillet_knife_wood" -> new KnifeItem(Tiers.WOOD, "item.fishingmadebetter.fillet_knife.tooltip");
            case "fillet_knife_iron" -> new KnifeItem(Tiers.IRON, "item.fishingmadebetter.fillet_knife.tooltip");
            case "fillet_knife_diamond" -> new KnifeItem(Tiers.DIAMOND, "item.fishingmadebetter.fillet_knife.tooltip");
            case "scaling_knife_wood" -> new KnifeItem(Tiers.WOOD, "item.fishingmadebetter.scaling_knife.tooltip");
            case "scaling_knife_iron" -> new KnifeItem(Tiers.IRON, "item.fishingmadebetter.scaling_knife.tooltip");
            case "scaling_knife_diamond" -> new KnifeItem(Tiers.DIAMOND, "item.fishingmadebetter.scaling_knife.tooltip");
            case "fish_slice_raw" -> new FishSliceItem(2, 0.1F);
            case "fish_slice_cooked" -> new FishSliceItem(6, 0.8F);
            default -> new Item(new Item.Properties());
        };
    }

    public record ItemDefinition(String namespace, String path) {
    }
}
