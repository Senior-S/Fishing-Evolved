package net.theawesomegem.fishingmadebetter.common.item.tracker;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class FishTrackerItem extends Item {
    private final TrackingVision trackingVision;
    private final TrackingLiquid trackingLiquid;
    private final int maxDepth;

    public FishTrackerItem(TrackingVision trackingVision, TrackingLiquid trackingLiquid, int maxDepth) {
        super(new Item.Properties().stacksTo(1));
        this.trackingVision = trackingVision;
        this.trackingLiquid = trackingLiquid;
        this.maxDepth = maxDepth;
    }

    public TrackingVision getTrackingVision() {
        return trackingVision;
    }

    public TrackingLiquid getTrackingLiquid() {
        return trackingLiquid;
    }

    public int getMaxDepth() {
        return maxDepth;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }

        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }

        BlockPos pos = hit.getBlockPos();
        FluidState fluidState = level.getFluidState(pos);
        if (!canProbe(level, pos, fluidState, player)) {
            return InteractionResultHolder.fail(stack);
        }

        player.displayClientMessage(Component.translatable("notif.fishingmadebetter.fish_tracker.tracking_start"), false);
        return InteractionResultHolder.success(stack);
    }

    private boolean canProbe(Level level, BlockPos pos, FluidState fluidState, Player player) {
        if (trackingLiquid == TrackingLiquid.VOID) {
            if (pos.getY() > level.getMinBuildHeight() + 3) {
                player.displayClientMessage(Component.translatable("notif.fishingmadebetter.fish_tracker.only_void"), false);
                return false;
            }
            return true;
        }

        Fluid expectedFluid = trackingLiquid == TrackingLiquid.LAVA ? Fluids.LAVA : Fluids.WATER;
        if (!fluidState.is(expectedFluid)) {
            player.displayClientMessage(Component.translatable(trackingLiquid == TrackingLiquid.LAVA
                    ? "notif.fishingmadebetter.fish_tracker.only_lava"
                    : "notif.fishingmadebetter.fish_tracker.only_water"), false);
            return false;
        }

        if (countNearbyFluid(level, pos, expectedFluid) < 25) {
            player.displayClientMessage(Component.translatable("notif.fishingmadebetter.fish_tracker.too_shallow"), false);
            return false;
        }

        return true;
    }

    private static int countNearbyFluid(Level level, BlockPos origin, Fluid fluid) {
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-2, -3, -2), origin.offset(2, 0, 2))) {
            if (level.getFluidState(pos).is(fluid)) {
                count++;
                if (count >= 25) {
                    return count;
                }
            }
        }
        return count;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.fishingmadebetter.fish_tracker.tooltip.max_depth")
                .append(": " + maxDepth)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(trackingVision.tooltipKey()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(trackingLiquid.tooltipKey()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.fishingmadebetter.fish_tracker.tooltip.right_click").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.fishingmadebetter.fish_tracker.tooltip.info.1")
                .append(" Shift ")
                .append(Component.translatable("item.fishingmadebetter.fish_tracker.tooltip.info.2"))
                .withStyle(ChatFormatting.GRAY));
    }

    public enum TrackingVision {
        BAD("item.fishingmadebetter.fish_tracker.tooltip.vision_bad", 40),
        NORMAL("item.fishingmadebetter.fish_tracker.tooltip.vision_normal", 20),
        BEST("item.fishingmadebetter.fish_tracker.tooltip.vision_best", 0);

        private final String tooltipKey;
        private final int minRarity;

        TrackingVision(String tooltipKey, int minRarity) {
            this.tooltipKey = tooltipKey;
            this.minRarity = minRarity;
        }

        public String tooltipKey() {
            return tooltipKey;
        }

        public int minRarity() {
            return minRarity;
        }
    }

    public enum TrackingLiquid {
        WATER("item.fishingmadebetter.fish_tracker.tooltip.probe_water"),
        LAVA("item.fishingmadebetter.fish_tracker.tooltip.probe_lava"),
        VOID("item.fishingmadebetter.fish_tracker.tooltip.probe_void");

        private final String tooltipKey;

        TrackingLiquid(String tooltipKey) {
            this.tooltipKey = tooltipKey;
        }

        public String tooltipKey() {
            return tooltipKey;
        }
    }
}
