package net.theawesomegem.fishingmadebetter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.object.builder.v1.client.model.FabricModelPredicateProviderRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.theawesomegem.fishingmadebetter.Constants;
import net.theawesomegem.fishingmadebetter.client.FmbClientConfig;
import net.theawesomegem.fishingmadebetter.client.RodModelProperties;
import net.theawesomegem.fishingmadebetter.client.ReelingKeyMappings;
import net.theawesomegem.fishingmadebetter.client.ReelingHudRenderer;
import net.theawesomegem.fishingmadebetter.common.network.ReelingInput;
import net.theawesomegem.fishingmadebetter.registry.ModEntities;

public class FishingMadeBetterFabricClient implements ClientModInitializer {
    private static final ResourceLocation REELING_INPUT_PACKET = new ResourceLocation(Constants.MOD_ID, "reeling_input");
    private static final String YACL_MOD_ID = "yet_another_config_lib_v3";

    @Override
    public void onInitializeClient() {
        FmbClientConfig.init(FabricLoader.getInstance().getConfigDir());
        EntityRendererRegistry.register(ModEntities.WATER_FISHING_HOOK.get(), FishingHookRenderer::new);
        EntityRendererRegistry.register(ModEntities.LAVA_FISHING_HOOK.get(), FishingHookRenderer::new);
        EntityRendererRegistry.register(ModEntities.VOID_FISHING_HOOK.get(), FishingHookRenderer::new);
        KeyBindingHelper.registerKeyBinding(ReelingKeyMappings.REEL_IN);
        KeyBindingHelper.registerKeyBinding(ReelingKeyMappings.REEL_OUT);
        KeyBindingHelper.registerKeyBinding(ReelingKeyMappings.OPEN_CONFIG);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ReelingKeyMappings.clientTick(FishingMadeBetterFabricClient::sendReelingInput);
            openConfigScreen(client);
        });
        HudRenderCallback.EVENT.register((graphics, tickDelta) -> ReelingHudRenderer.render(graphics));
        registerRodModelProperties();
    }

    private static void openConfigScreen(Minecraft client) {
        while (ReelingKeyMappings.OPEN_CONFIG.consumeClick()) {
            if (!FabricLoader.getInstance().isModLoaded(YACL_MOD_ID)) {
                Constants.LOG.warn("Install YetAnotherConfigLib to open the Fishing Evolved config screen.");
                return;
            }
            client.setScreen(FishingMadeBetterConfigScreen.create(client.screen));
        }
    }

    private static void registerRodModelProperties() {
        RodModelProperties.rodItems().forEach(item -> {
            FabricModelPredicateProviderRegistry.register(item, RodModelProperties.REEL, (stack, level, entity, seed) -> RodModelProperties.reel(stack));
            FabricModelPredicateProviderRegistry.register(item, RodModelProperties.BOBBER, (stack, level, entity, seed) -> RodModelProperties.bobber(stack));
            FabricModelPredicateProviderRegistry.register(item, RodModelProperties.HOOK, (stack, level, entity, seed) -> RodModelProperties.hook(stack));
            FabricModelPredicateProviderRegistry.register(item, RodModelProperties.CAST, (stack, level, entity, seed) -> RodModelProperties.cast(stack, entity));
        });
    }

    private static void sendReelingInput(ReelingInput input) {
        FriendlyByteBuf buffer = PacketByteBufs.create();
        buffer.writeEnum(input);
        ClientPlayNetworking.send(REELING_INPUT_PACKET, buffer);
    }
}
