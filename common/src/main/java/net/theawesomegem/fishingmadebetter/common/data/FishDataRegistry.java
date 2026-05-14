package net.theawesomegem.fishingmadebetter.common.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.theawesomegem.fishingmadebetter.Constants;
import net.theawesomegem.fishingmadebetter.common.data.FishData.FishingLiquid;
import net.theawesomegem.fishingmadebetter.common.data.FishData.TimeToFish;

public final class FishDataRegistry {
    private static final Map<String, FishData> FISH_DATA = new LinkedHashMap<>();

    private FishDataRegistry() {
    }

    public static void init() {
        FISH_DATA.clear();
        registerDefaults();
        Constants.LOG.info("Loaded {} built-in fish data entries", FISH_DATA.size());
    }

    public static void reload(Map<ResourceLocation, JsonElement> jsonData) {
        FISH_DATA.clear();
        registerDefaults();
        int loaded = 0;
        for (Map.Entry<ResourceLocation, JsonElement> entry : jsonData.entrySet()) {
            try {
                FishData fishData = parse(entry.getKey(), GsonHelper.convertToJsonObject(entry.getValue(), "fish data"));
                if (register(fishData)) {
                    loaded++;
                }
            } catch (JsonSyntaxException | IllegalArgumentException exception) {
                Constants.LOG.warn("Skipping invalid fish data {}: {}", entry.getKey(), exception.getMessage());
            }
        }
        Constants.LOG.info("Loaded {} fish data entries ({} from datapacks)", FISH_DATA.size(), loaded);
    }

    @Nullable
    public static FishData get(String fishId) {
        return FISH_DATA.get(fishId);
    }

    public static Collection<FishData> all() {
        return FISH_DATA.values();
    }

    @Nullable
    public static Item resolveItem(String itemId) {
        ResourceLocation id = ResourceLocation.tryParse(itemId);
        if (id == null) {
            return null;
        }
        Item item = BuiltInRegistries.ITEM.get(id);
        return item == Items.AIR ? null : item;
    }

    private static void registerDefaults() {
        register(defaultFish("Clownfish", "minecraft:tropical_fish", "a bright orange fish with white stripes and black edges", 600, 800, 3, 5, 1, 1, 15, 5, 25, 55, 80, 16, 9, 4, false, "", false, false, false, "", false, List.of("vegetable")));
        register(defaultFish("Pufferfish", "minecraft:pufferfish", "a small, yellow, thorny fish that inflates when threatened", 1200, 1600, 2, 4, 8, 14, 6, 10, 30, 55, 80, 16, 12, 5, true, "minecraft:arrow", true, true, true, "", true, List.of("meat_normal")));
        register(defaultFish("Cod", "minecraft:cod", "a large grey-green stout bodied fish with a large head and long chin barbel", 1600, 2000, 1, 3, 10, 40, 20, 40, 100, 55, 80, 16, 20, 8, false, "", false, true, true, "", true, List.of("meat_normal")));
        register(defaultFish("Red Salmon", "minecraft:salmon", "a decent sized red fish with a hooked jaw", 1000, 1400, 1, 4, 2, 8, 20, 10, 60, 55, 120, 16, 15, 6, false, "", false, true, true, "", true, List.of("meat_normal")));
    }

    private static FishData parse(ResourceLocation id, JsonObject json) {
        String fishId = GsonHelper.getAsString(json, "fish_id", id.toString());
        String itemId = GsonHelper.getAsString(json, "item");
        String description = GsonHelper.getAsString(json, "description", "");
        int minFishTime = GsonHelper.getAsInt(json, "min_fish_time", 600);
        int maxFishTime = GsonHelper.getAsInt(json, "max_fish_time", 1200);
        int minErrorVariance = GsonHelper.getAsInt(json, "min_error_variance", 1);
        int maxErrorVariance = GsonHelper.getAsInt(json, "max_error_variance", 5);
        int minWeight = GsonHelper.getAsInt(json, "min_weight", 1);
        int maxWeight = GsonHelper.getAsInt(json, "max_weight", 1);
        TimeToFish timeToFish = TimeToFish.valueOf(GsonHelper.getAsString(json, "time_to_fish", TimeToFish.ANY.name()).toUpperCase());
        FishingLiquid liquid = FishingLiquid.valueOf(GsonHelper.getAsString(json, "liquid", FishingLiquid.WATER.name()).toUpperCase());
        boolean rainRequired = GsonHelper.getAsBoolean(json, "rain_required", false);
        boolean thunderRequired = GsonHelper.getAsBoolean(json, "thunder_required", false);
        int rarity = GsonHelper.getAsInt(json, "rarity", 10);
        int minDeepLevel = GsonHelper.getAsInt(json, "min_depth", 0);
        int maxDeepLevel = GsonHelper.getAsInt(json, "max_depth", 320);
        int minYLevel = GsonHelper.getAsInt(json, "min_y", 0);
        int maxYLevel = GsonHelper.getAsInt(json, "max_y", 320);
        int maxLightLevel = GsonHelper.getAsInt(json, "max_light", 15);
        int reproductionTicks = GsonHelper.getAsInt(json, "reproduction_ticks", 20);
        int eatingFrequencyMinutes = GsonHelper.getAsInt(json, "eating_frequency_minutes", 8);
        boolean trackable = GsonHelper.getAsBoolean(json, "trackable", true);
        boolean biomeListBlacklist = GsonHelper.getAsBoolean(json, "biome_list_blacklist", false);
        boolean dimensionListBlacklist = GsonHelper.getAsBoolean(json, "dimension_list_blacklist", false);
        List<String> biomeList = readStringList(json, "biomes");
        List<String> dimensionList = readStringList(json, "dimensions");
        int timeAliveOutsideWater = GsonHelper.getAsInt(json, "time_alive_outside_water", 20);
        boolean allowScaling = GsonHelper.getAsBoolean(json, "allow_scaling", false);
        String scalingItem = GsonHelper.getAsString(json, "scaling_item", "");
        boolean scalingUseWeight = GsonHelper.getAsBoolean(json, "scaling_use_weight", false);
        boolean allowFillet = GsonHelper.getAsBoolean(json, "allow_fillet", true);
        boolean defaultFillet = GsonHelper.getAsBoolean(json, "default_fillet", true);
        String filletItem = GsonHelper.getAsString(json, "fillet_item", "");
        boolean filletUseWeight = GsonHelper.getAsBoolean(json, "fillet_use_weight", true);
        List<String> validBaits = readStringList(json, "valid_baits");

        return new FishData(
                fishId,
                itemId,
                description,
                minFishTime,
                maxFishTime,
                minErrorVariance,
                maxErrorVariance,
                minWeight,
                maxWeight,
                timeToFish,
                liquid,
                rainRequired,
                thunderRequired,
                rarity,
                minDeepLevel,
                maxDeepLevel,
                minYLevel,
                maxYLevel,
                maxLightLevel,
                reproductionTicks,
                eatingFrequencyMinutes,
                trackable,
                biomeListBlacklist,
                dimensionListBlacklist,
                biomeList,
                dimensionList,
                timeAliveOutsideWater,
                allowScaling,
                scalingItem,
                scalingUseWeight,
                allowFillet,
                defaultFillet,
                filletItem,
                filletUseWeight,
                validBaits
        );
    }

    private static FishData defaultFish(String fishId, String itemId, String description, int minFishTime, int maxFishTime, int minErrorVariance, int maxErrorVariance, int minWeight, int maxWeight, int rarity, int minDeepLevel, int maxDeepLevel, int minYLevel, int maxYLevel, int maxLightLevel, int reproductionTicks, int eatingFrequencyMinutes, boolean allowScaling, String scalingItem, boolean scalingUseWeight, boolean allowFillet, boolean defaultFillet, String filletItem, boolean filletUseWeight, List<String> validBaits) {
        return new FishData(
                fishId,
                itemId,
                description,
                minFishTime,
                maxFishTime,
                minErrorVariance,
                maxErrorVariance,
                minWeight,
                maxWeight,
                TimeToFish.ANY,
                FishingLiquid.WATER,
                false,
                false,
                rarity,
                minDeepLevel,
                maxDeepLevel,
                minYLevel,
                maxYLevel,
                maxLightLevel,
                reproductionTicks,
                eatingFrequencyMinutes,
                true,
                false,
                true,
                List.of("minecraft:ocean", "minecraft:beach", "minecraft:river", "minecraft:mountains", "minecraft:plains", "minecraft:forest", "minecraft:swamp", "minecraft:cold_ocean"),
                List.of("minecraft:the_nether", "minecraft:the_end"),
                20,
                allowScaling,
                scalingItem,
                scalingUseWeight,
                allowFillet,
                defaultFillet,
                filletItem,
                filletUseWeight,
                validBaits
        );
    }

    private static List<String> readStringList(JsonObject json, String key) {
        if (!json.has(key)) {
            return List.of();
        }
        JsonArray array = GsonHelper.getAsJsonArray(json, key);
        List<String> values = new ArrayList<>();
        for (JsonElement element : array) {
            values.add(GsonHelper.convertToString(element, key));
        }
        return List.copyOf(values);
    }

    private static boolean register(FishData fishData) {
        if (resolveItem(fishData.itemId()) == null) {
            Constants.LOG.warn("Skipping fish data entry with missing item: {}", fishData.itemId());
            return false;
        }
        if (!fishData.scalingItem().isEmpty() && resolveItem(fishData.scalingItem()) == null) {
            Constants.LOG.warn("Skipping fish data entry with missing scaling item: {}", fishData.scalingItem());
            return false;
        }
        if (!fishData.filletItem().isEmpty() && resolveItem(fishData.filletItem()) == null) {
            Constants.LOG.warn("Skipping fish data entry with missing fillet item: {}", fishData.filletItem());
            return false;
        }
        FISH_DATA.put(fishData.fishId(), fishData);
        return true;
    }
}
