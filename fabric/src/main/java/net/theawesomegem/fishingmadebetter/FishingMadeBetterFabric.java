package net.theawesomegem.fishingmadebetter;

import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.theawesomegem.fishingmadebetter.common.block.BaitBoxBlock;
import net.theawesomegem.fishingmadebetter.common.block.BaitBoxBlockEntity;
import net.theawesomegem.fishingmadebetter.common.data.FishDataReloadListener;
import net.theawesomegem.fishingmadebetter.common.entity.LavaFishingHook;
import net.theawesomegem.fishingmadebetter.common.entity.VoidFishingHook;
import net.theawesomegem.fishingmadebetter.common.entity.WaterFishingHook;
import net.theawesomegem.fishingmadebetter.common.item.BaitBoxItem;
import net.theawesomegem.fishingmadebetter.common.network.ReelingInput;
import net.theawesomegem.fishingmadebetter.common.network.ReelingInputHandler;
import net.theawesomegem.fishingmadebetter.common.recipe.BaitBucketRecipe;
import net.theawesomegem.fishingmadebetter.common.recipe.BaitedRodRecipe;
import net.theawesomegem.fishingmadebetter.common.recipe.FishBucketRecipe;
import net.theawesomegem.fishingmadebetter.common.recipe.FishScaleRecipe;
import net.theawesomegem.fishingmadebetter.common.recipe.FishSliceRecipe;
import net.theawesomegem.fishingmadebetter.common.recipe.RodAttachmentRecipe;
import net.theawesomegem.fishingmadebetter.registry.ModBlockEntities;
import net.theawesomegem.fishingmadebetter.registry.ModBlocks;
import net.theawesomegem.fishingmadebetter.registry.ModEntities;
import net.theawesomegem.fishingmadebetter.registry.ModItems;
import net.theawesomegem.fishingmadebetter.registry.ModRecipeSerializers;

public class FishingMadeBetterFabric implements ModInitializer {
    private static final ResourceLocation REELING_INPUT_PACKET = new ResourceLocation(Constants.MOD_ID, "reeling_input");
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

        BlockEntityType<BaitBoxBlockEntity> baitBoxBlockEntityType = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                new ResourceLocation(ModBlocks.BAIT_BOX.namespace(), ModBlocks.BAIT_BOX.path()),
                BlockEntityType.Builder.of(BaitBoxBlockEntity::new, baitBox).build(null)
        );
        ModBlockEntities.BAIT_BOX = () -> baitBoxBlockEntityType;

        EntityType<WaterFishingHook> waterFishingHook = Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                new ResourceLocation(Constants.MOD_ID, "water_fishing_hook"),
                EntityType.Builder.<WaterFishingHook>of(WaterFishingHook::new, MobCategory.MISC)
                        .noSave()
                        .noSummon()
                        .sized(0.25F, 0.25F)
                        .clientTrackingRange(4)
                        .updateInterval(5)
                        .build("water_fishing_hook")
        );
        EntityType<LavaFishingHook> lavaFishingHook = Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                new ResourceLocation(Constants.MOD_ID, "lava_fishing_hook"),
                EntityType.Builder.<LavaFishingHook>of(LavaFishingHook::new, MobCategory.MISC)
                        .noSave()
                        .noSummon()
                        .sized(0.25F, 0.25F)
                        .clientTrackingRange(4)
                        .updateInterval(5)
                        .build("lava_fishing_hook")
        );
        EntityType<VoidFishingHook> voidFishingHook = Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                new ResourceLocation(Constants.MOD_ID, "void_fishing_hook"),
                EntityType.Builder.<VoidFishingHook>of(VoidFishingHook::new, MobCategory.MISC)
                        .noSave()
                        .noSummon()
                        .sized(0.25F, 0.25F)
                        .clientTrackingRange(4)
                        .updateInterval(5)
                        .build("void_fishing_hook")
        );
        ModEntities.WATER_FISHING_HOOK = () -> waterFishingHook;
        ModEntities.LAVA_FISHING_HOOK = () -> lavaFishingHook;
        ModEntities.VOID_FISHING_HOOK = () -> voidFishingHook;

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

        RecipeSerializer<RodAttachmentRecipe> rodAttachmentSerializer = Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER,
                ModRecipeSerializers.ROD_ATTACHMENT_ID,
                ModRecipeSerializers.ROD_ATTACHMENT.get()
        );
        ModRecipeSerializers.ROD_ATTACHMENT = () -> rodAttachmentSerializer;
        RecipeSerializer<BaitedRodRecipe> baitedRodSerializer = Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER,
                ModRecipeSerializers.BAITED_ROD_ID,
                ModRecipeSerializers.BAITED_ROD.get()
        );
        ModRecipeSerializers.BAITED_ROD = () -> baitedRodSerializer;
        RecipeSerializer<BaitBucketRecipe> baitBucketSerializer = Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER,
                ModRecipeSerializers.BAIT_BUCKET_ID,
                ModRecipeSerializers.BAIT_BUCKET.get()
        );
        ModRecipeSerializers.BAIT_BUCKET = () -> baitBucketSerializer;
        RecipeSerializer<FishBucketRecipe> fishBucketSerializer = Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER,
                ModRecipeSerializers.FISH_BUCKET_ID,
                ModRecipeSerializers.FISH_BUCKET.get()
        );
        ModRecipeSerializers.FISH_BUCKET = () -> fishBucketSerializer;
        RecipeSerializer<FishSliceRecipe> fishSliceSerializer = Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER,
                ModRecipeSerializers.FISH_SLICE_ID,
                ModRecipeSerializers.FISH_SLICE.get()
        );
        ModRecipeSerializers.FISH_SLICE = () -> fishSliceSerializer;
        RecipeSerializer<FishScaleRecipe> fishScaleSerializer = Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER,
                ModRecipeSerializers.FISH_SCALE_ID,
                ModRecipeSerializers.FISH_SCALE.get()
        );
        ModRecipeSerializers.FISH_SCALE = () -> fishScaleSerializer;

        FishingMadeBetter.init();
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new FabricFishDataReloadListener());
        ServerPlayNetworking.registerGlobalReceiver(REELING_INPUT_PACKET, (server, player, handler, buffer, responseSender) -> {
            ReelingInput input = buffer.readEnum(ReelingInput.class);
            server.execute(() -> ReelingInputHandler.handle(player, input));
        });
    }

    private static Item createItem(String path) {
        Item item = ModItems.create(path);
        REGISTERED_ITEMS.put(path, item);
        return item;
    }

    private static Item createBlockItem(String path, Block block) {
        Item item = new BaitBoxItem(block, new Item.Properties());
        REGISTERED_ITEMS.put(path, item);
        return item;
    }

    private static final class FabricFishDataReloadListener extends FishDataReloadListener implements IdentifiableResourceReloadListener {
        @Override
        public ResourceLocation getFabricId() {
            return FishDataReloadListener.ID;
        }
    }
}
