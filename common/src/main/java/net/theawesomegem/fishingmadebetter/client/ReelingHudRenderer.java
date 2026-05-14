package net.theawesomegem.fishingmadebetter.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.FishingHook;
import net.theawesomegem.fishingmadebetter.Constants;
import net.theawesomegem.fishingmadebetter.common.entity.FmbFishingHook;

public final class ReelingHudRenderer {
    private static final ResourceLocation OUTLINE = new ResourceLocation(Constants.MOD_ID, "textures/gui/reeling_hud_outline.png");
    private static final ResourceLocation TARGET = new ResourceLocation(Constants.MOD_ID, "textures/gui/reeling_hud_target.png");
    private static final ResourceLocation POSITION = new ResourceLocation(Constants.MOD_ID, "textures/gui/reeling_hud_position.png");
    private static final ResourceLocation UNDERLAY = new ResourceLocation(Constants.MOD_ID, "textures/gui/reeling_hud_underoverlay.png");
    private static final ResourceLocation FULLSIZE = new ResourceLocation(Constants.MOD_ID, "textures/gui/reeling_hud_fullsize.png");
    private static final ResourceLocation BIOME = new ResourceLocation(Constants.MOD_ID, "textures/gui/reeling_hud_biome.png");
    private static final int BAR_WIDTH = 128;
    private static final int BAR_HEIGHT = 24;
    private static final int OUTLINE_WIDTH = BAR_WIDTH + 6;
    private static final int OUTLINE_HEIGHT = BAR_HEIGHT + 6;

    private ReelingHudRenderer() {
    }

    public static void render(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !minecraft.player.isAlive()) {
            return;
        }

        FishingHook hook = minecraft.player.fishing;
        if (!(hook instanceof FmbFishingHook fmbHook)) {
            return;
        }

        HudPosition position = hudPosition(graphics.guiWidth(), graphics.guiHeight());
        int x = position.x();
        int y = position.y();

        RenderSystem.enableBlend();
        graphics.blit(OUTLINE, x - 3, y - 3, 0, 0, OUTLINE_WIDTH, OUTLINE_HEIGHT, OUTLINE_WIDTH, OUTLINE_HEIGHT);
        renderBackground(graphics, fmbHook, x, y);
        renderTarget(graphics, fmbHook, x, y);
        renderPosition(graphics, fmbHook, x, y);
        double distance = Math.max(0, fmbHook.getHudFishDepth() - fmbHook.getHudFishDistance()) / 10.0D;
        String distanceText = Component.translatable("fishingmadebetter.reelingoverlay.distance").getString()
                + String.format(": %.1fm", distance);
        if (FmbClientConfig.get().showHudDistance) {
            graphics.drawString(
                    minecraft.font,
                    distanceText,
                    x + (BAR_WIDTH - minecraft.font.width(distanceText)) / 2,
                    y + OUTLINE_HEIGHT + 2,
                    lineColor(fmbHook.getHudLineBreak()),
                    true
            );
        }
        RenderSystem.disableBlend();
    }

    private static HudPosition hudPosition(int screenWidth, int screenHeight) {
        FmbClientConfig.ClientConfig config = FmbClientConfig.get();
        int x = switch (config.hudAnchor) {
            case TOP_LEFT, BOTTOM_LEFT -> 6;
            case TOP_RIGHT, BOTTOM_RIGHT -> screenWidth - BAR_WIDTH - 6;
            case CENTER -> (screenWidth - BAR_WIDTH) / 2;
        };
        int y = switch (config.hudAnchor) {
            case TOP_LEFT, TOP_RIGHT -> 6;
            case BOTTOM_LEFT, BOTTOM_RIGHT -> screenHeight - BAR_HEIGHT - 42;
            case CENTER -> (screenHeight - BAR_HEIGHT) / 2;
        };
        return new HudPosition(
                clamp(x + config.hudOffsetX, 0, Math.max(0, screenWidth - BAR_WIDTH)),
                clamp(y + config.hudOffsetY, 0, Math.max(0, screenHeight - BAR_HEIGHT - 10))
        );
    }

    private static void renderBackground(GuiGraphics graphics, FmbFishingHook hook, int x, int y) {
        int dimension = hook.getHudBackgroundDimension();
        int cave = hook.getHudBackgroundCave();
        int time = hook.getHudBackgroundTime();
        int liquid = hook.getHudBackgroundLiquid();
        int biome = hook.getHudBackgroundBiome();

        if (dimension == 1) {
            blitBackground(graphics, UNDERLAY, x, y, 0, liquid == 0 ? 7 : liquid);
            blitBackground(graphics, FULLSIZE, x, y, 0, 0);
        } else if (dimension == -1) {
            blitBackground(graphics, UNDERLAY, x, y, 0, liquid);
            blitBackground(graphics, FULLSIZE, x, y, 0, 1);
        } else if (cave == 1) {
            blitBackground(graphics, UNDERLAY, x, y, 0, liquid == 0 ? 9 : liquid);
            blitBackground(graphics, FULLSIZE, x, y, 0, 2);
        } else {
            blitBackground(graphics, UNDERLAY, x, y, liquid == 0 ? 1 : 0, liquid == 0 ? biome : liquid);
            blitBackground(graphics, UNDERLAY, x, y, 0, time + 3);
            blitBackground(graphics, BIOME, x, y, 0, biome);
            blitBackground(graphics, UNDERLAY, x, y, 0, time + 5);
        }
    }

    private static void blitBackground(GuiGraphics graphics, ResourceLocation texture, int x, int y, int column, int row) {
        graphics.blit(texture, x, y, column * BAR_WIDTH, row * BAR_HEIGHT, BAR_WIDTH, BAR_HEIGHT, BAR_WIDTH * 2, BAR_HEIGHT * 10);
    }

    private static void renderTarget(GuiGraphics graphics, FmbFishingHook hook, int x, int y) {
        int target = clamp(hook.getHudReelTarget() / 10, 0, 100);
        graphics.blit(TARGET, x + 16 + target - 3, y + 14, 0, 0, 6, 6, 6, 6);
    }

    private static void renderPosition(GuiGraphics graphics, FmbFishingHook hook, int x, int y) {
        int amount = clamp(hook.getHudReelAmount() / 10, 0, 100);
        int variance = clamp(hook.getHudErrorVariance() / 10, 2, 50);
        int left = x + 16 + amount - variance;
        int width = variance * 2;
        graphics.blit(POSITION, left, y + 13, 0, 0, 2, 8, 8, 8);
        if (width > 4) {
            graphics.blit(POSITION, left + 2, y + 13, 2, 0, width - 4, 8, 8, 8);
        }
        graphics.blit(POSITION, left + width - 2, y + 13, 6, 0, 2, 8, 8, 8);
    }

    private static int lineColor(int lineBreak) {
        int red = Math.min(255, lineBreak * 17 / 2);
        int green = Math.min(255, 510 - lineBreak * 17 / 2);
        return 0xFF000000 | red << 16 | green << 8;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private record HudPosition(int x, int y) {
    }
}
