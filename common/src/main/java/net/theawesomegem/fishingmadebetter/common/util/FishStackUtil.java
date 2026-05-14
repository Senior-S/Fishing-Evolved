package net.theawesomegem.fishingmadebetter.common.util;

import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.theawesomegem.fishingmadebetter.common.data.FishData;
import net.theawesomegem.fishingmadebetter.common.item.FishBucketItem;

public final class FishStackUtil {
    private static final String FISH_ID = "FishId";
    private static final String FISH_WEIGHT = "FishWeight";
    private static final String FISH_SCALE = "FishScale";
    private static final String FISH_CAUGHT_TIME = "FishCaughtTime";

    private FishStackUtil() {
    }

    public static ItemStack createCaughtFishStack(Item item, FishData fishData, int amount, int weight, long caughtTime) {
        ItemStack stack = new ItemStack(item, amount);
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(FISH_ID, fishData.fishId());
        tag.putInt(FISH_WEIGHT, weight);
        tag.putLong(FISH_CAUGHT_TIME, caughtTime);
        if (fishData.allowScaling()) {
            tag.putBoolean(FISH_SCALE, true);
        }
        stack.setHoverName(Component.literal(fishData.fishId()).withStyle(ChatFormatting.RESET));
        setLore(stack, weight, fishData.allowScaling());
        return stack;
    }

    @Nullable
    public static String getFishId(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(FISH_ID)) {
            return null;
        }
        return tag.getString(FISH_ID);
    }

    public static int getFishWeight(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(FISH_WEIGHT)) {
            return 1;
        }
        return tag.getInt(FISH_WEIGHT);
    }

    public static long getFishCaughtTime(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(FISH_CAUGHT_TIME)) {
            return 0L;
        }
        return tag.getLong(FISH_CAUGHT_TIME);
    }

    public static boolean hasScale(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(FISH_SCALE) && tag.getBoolean(FISH_SCALE);
    }

    public static void setHasScale(ItemStack stack, boolean value) {
        stack.getOrCreateTag().putBoolean(FISH_SCALE, value);
    }

    public static boolean isBetterFish(ItemStack stack) {
        String fishId = getFishId(stack);
        return !(stack.getItem() instanceof FishBucketItem) && fishId != null && !fishId.isEmpty();
    }

    private static void setLore(ItemStack stack, int weight, boolean hasScale) {
        ListTag lore = new ListTag();
        lore.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal("Weight: " + weight).withStyle(ChatFormatting.GRAY))));
        if (hasScale) {
            lore.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal("Scale: Attached").withStyle(ChatFormatting.GRAY))));
        }
        lore.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal("Alive").withStyle(ChatFormatting.BLUE, ChatFormatting.BOLD))));
        stack.getOrCreateTagElement(ItemStack.TAG_DISPLAY).put(ItemStack.TAG_LORE, lore);
    }
}
