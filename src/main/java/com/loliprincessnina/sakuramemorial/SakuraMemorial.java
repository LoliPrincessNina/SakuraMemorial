package com.loliprincessnina.sakuramemorial;

import appeng.api.client.AEKeyRendering;
import appeng.api.features.GridLinkables;
import appeng.api.storage.StorageCells;
import appeng.items.storage.BasicStorageCell;
import appeng.items.tools.powered.PortableCellItem;
import com.loliprincessnina.sakuramemorial.item.cell.CreativeSakuraMemorialCellItem;
import com.loliprincessnina.sakuramemorial.ae2.key.ModAEKeyTypes;
import com.loliprincessnina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.loliprincessnina.sakuramemorial.ae2.key.SakuraMemorialKeyType;
import com.loliprincessnina.sakuramemorial.block.ModBlocks;
import com.loliprincessnina.sakuramemorial.block.entity.ModBlockEntities;
import com.loliprincessnina.sakuramemorial.client.ae2.SakuraMemorialKeyRenderHandler;
import com.loliprincessnina.sakuramemorial.client.model.IcyModel;
import com.loliprincessnina.sakuramemorial.client.render.ClientModuleIconResolver;
import com.loliprincessnina.sakuramemorial.client.render.CryoSaberItemDecorator;
import com.loliprincessnina.sakuramemorial.client.render.SakuraModuleBakedModel;
import com.loliprincessnina.sakuramemorial.client.render.SakuraModuleItemRenderer;
import com.loliprincessnina.sakuramemorial.client.render.SakuraRiuriConnectedBakedModel;
import com.loliprincessnina.sakuramemorial.client.render.drive.SakuraDriveCellModels;
import com.loliprincessnina.sakuramemorial.client.render.drive.SakuraMemorialDriveModel;
import com.loliprincessnina.sakuramemorial.client.render.drive.SakuraMemorialDriveRenderer;
import com.loliprincessnina.sakuramemorial.client.render.entity.AuroraArrowRenderer;
import com.loliprincessnina.sakuramemorial.client.render.entity.IcyBoltRenderer;
import com.loliprincessnina.sakuramemorial.client.render.entity.IcyRenderer;
import com.loliprincessnina.sakuramemorial.client.screen.SakuraMachineScreen;
import com.loliprincessnina.sakuramemorial.client.screen.SakuraMemorialDriveScreen;
import com.loliprincessnina.sakuramemorial.entity.ModEntities;
import com.loliprincessnina.sakuramemorial.fluid.ModFluids;
import com.loliprincessnina.sakuramemorial.item.ModCreativeModeTabs;
import com.loliprincessnina.sakuramemorial.item.ModDataComponents;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.loot.ModLootModifiers;
import com.loliprincessnina.sakuramemorial.machine.ModUpgrades;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.menu.ModMenus;
import com.loliprincessnina.sakuramemorial.network.ModNetwork;
import com.loliprincessnina.sakuramemorial.recipe.ModRecipes;
import com.mojang.logging.LogUtils;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

import org.slf4j.Logger;

@Mod(SakuraMemorial.MOD_ID)
public class SakuraMemorial {

    public static final String MOD_ID = "sakuramemorial";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SakuraMemorial(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        NeoForge.EVENT_BUS.register(this);

        ModCreativeModeTabs.register(modEventBus);
        ModDataComponents.register(modEventBus);
        com.loliprincessnina.sakuramemorial.item.ModArmorMaterials.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModFluids.register(modEventBus);
        ModEntities.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModLootModifiers.register(modEventBus);

        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(ModEntities::registerAttributes);
        modEventBus.addListener(ModAEKeyTypes::register);
        modEventBus.addListener(ModBlockEntities::registerCapabilities);
        modEventBus.addListener(ModNetwork::register);

        if (net.neoforged.fml.loading.FMLEnvironment.dist == Dist.CLIENT) {
            com.loliprincessnina.sakuramemorial.compat.guideme.GuideMeBridge.initClient();
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("[Sakura Memorial] Hello from the other side ~");
        SakuraMachineType.logAe2LtOverloadTntStatus();
        event.enqueueWork(() -> {
            ModUpgrades.register();
            ModAEKeyTypes.registerSlotCapacities();
            StorageCells.addCellHandler(CreativeSakuraMemorialCellItem.CELL_HANDLER);
            SakuraDriveCellModels.register();
            com.loliprincessnina.sakuramemorial.ae2.strategy.SakuraMemorialBusStrategies.register();
            com.loliprincessnina.sakuramemorial.event.CosmiliteOmniToolWrenchCompat.registerCreateGogglesCompat();
            GridLinkables.register(
                    ModItems.SAKURA_MEMORIAL_CARD.get(),
                    com.loliprincessnina.sakuramemorial.item.SakuraMemoryCardItem.LINKABLE_HANDLER
            );
            GridLinkables.register(
                    ModItems.CRYO_SABER.get(),
                    com.loliprincessnina.sakuramemorial.item.CryoSaberItem.LINKABLE_HANDLER
            );
            GridLinkables.register(
                    ModItems.AURORA_BOW.get(),
                    com.loliprincessnina.sakuramemorial.item.AuroraBowItem.LINKABLE_HANDLER
            );
            GridLinkables.register(
                    ModItems.COSMILITE_OMNI_TOOL.get(),
                    com.loliprincessnina.sakuramemorial.item.CosmiliteOmniToolItem.LINKABLE_HANDLER
            );
            GridLinkables.register(
                    ModItems.MEMORIAL_RIURI_VEIL.get(),
                    com.loliprincessnina.sakuramemorial.item.MemorialRiuriArmorItem.LINKABLE_HANDLER
            );
            GridLinkables.register(
                    ModItems.MEMORIAL_RIURI_PLUME.get(),
                    com.loliprincessnina.sakuramemorial.item.MemorialRiuriArmorItem.LINKABLE_HANDLER
            );
            GridLinkables.register(
                    ModItems.MEMORIAL_RIURI_SILKS.get(),
                    com.loliprincessnina.sakuramemorial.item.MemorialRiuriArmorItem.LINKABLE_HANDLER
            );
            GridLinkables.register(
                    ModItems.MEMORIAL_RIURI_CHIMES.get(),
                    com.loliprincessnina.sakuramemorial.item.MemorialRiuriArmorItem.LINKABLE_HANDLER
            );
        });
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {

    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("[Sakura Memorial] Ciallo～(∠・ω<)⌒★");
    }
    @SubscribeEvent
    public void onServerStoping(ServerStoppingEvent event) {
        LOGGER.info("[Sakura Memorial] Genshin Impact, Deactivates!");
    }

    @EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            com.loliprincessnina.sakuramemorial.compat.guideme.GuideMeBridge.initClient();
            event.enqueueWork(() -> {
                AEKeyRendering.register(
                        SakuraMemorialKeyType.INSTANCE,
                        SakuraMemorialKey.class,
                        SakuraMemorialKeyRenderHandler.INSTANCE
                );
                net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(
                        ModFluids.SLIME.source().get(),
                        net.minecraft.client.renderer.RenderType.translucent()
                );
                net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(
                        ModFluids.SLIME.flowing().get(),
                        net.minecraft.client.renderer.RenderType.translucent()
                );
                net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(
                        ModFluids.GLACIAL_AETHER.source().get(),
                        net.minecraft.client.renderer.RenderType.translucent()
                );
                net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(
                        ModFluids.GLACIAL_AETHER.flowing().get(),
                        net.minecraft.client.renderer.RenderType.translucent()
                );
                net.minecraft.client.renderer.item.ItemProperties.register(
                        ModItems.CRYO_SABER.get(),
                        ResourceLocation.fromNamespaceAndPath(MOD_ID, "blade_state"),
                        (stack, level, entity, seed) -> {
                            if (!com.loliprincessnina.sakuramemorial.item.CryoSaberItem.hasPowerForAttack(stack)) {
                                return 2.0F;
                            }
                            if (!com.loliprincessnina.sakuramemorial.item.CryoSaberItem.hasFluid(stack)) {
                                return 1.0F;
                            }
                            return 0.0F;
                        }
                );
                net.minecraft.client.renderer.item.ItemProperties.register(
                        ModItems.AURORA_BOW.get(),
                        ResourceLocation.fromNamespaceAndPath(MOD_ID, "offline"),
                        (stack, level, entity, seed) -> com.loliprincessnina.sakuramemorial.item.AuroraBowItem.hasPowerForNormalAttack(stack) ? 0.0F : 1.0F
                );
                net.minecraft.client.renderer.item.ItemProperties.register(
                        ModItems.AURORA_BOW.get(),
                        ResourceLocation.withDefaultNamespace("pulling"),
                        (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
                );
                net.minecraft.client.renderer.item.ItemProperties.register(
                        ModItems.AURORA_BOW.get(),
                        ResourceLocation.withDefaultNamespace("pull"),
                        (stack, level, entity, seed) -> {
                            if (entity == null || entity.getUseItem() != stack) {
                                return 0.0F;
                            }
                            return (float) (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks())
                                    / (float) com.loliprincessnina.sakuramemorial.item.AuroraBowItem.SKY_FULL_CHARGE_TICKS;
                        }
                );
                net.minecraft.client.renderer.item.ItemProperties.register(
                        ModItems.COSMILITE_OMNI_TOOL.get(),
                        ResourceLocation.fromNamespaceAndPath(MOD_ID, "offline"),
                        (stack, level, entity, seed) -> ModItems.COSMILITE_OMNI_TOOL.get().hasPowerForStandardAction(stack) ? 0.0F : 1.0F
                );
                for (var armorItem : java.util.List.of(
                        ModItems.MEMORIAL_RIURI_VEIL.get(),
                        ModItems.MEMORIAL_RIURI_PLUME.get(),
                        ModItems.MEMORIAL_RIURI_SILKS.get(),
                        ModItems.MEMORIAL_RIURI_CHIMES.get()
                )) {
                    net.minecraft.client.renderer.item.ItemProperties.register(
                            armorItem,
                            ResourceLocation.fromNamespaceAndPath(MOD_ID, "offline"),
                            (stack, level, entity, seed) -> com.loliprincessnina.sakuramemorial.item.MemorialRiuriArmorItem.isPowered(stack) ? 0.0F : 1.0F
                    );
                }
            });
        }

        @SubscribeEvent
        public static void registerItemDecorations(RegisterItemDecorationsEvent event) {
            event.register(ModItems.CRYO_SABER.get(), new CryoSaberItemDecorator());
        }

        @SubscribeEvent
        public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
            // AE2's BasicStorageCell::getColor and PortableCellItem::getColor return 24-bit RGB (alpha = 0).
            // Minecraft 1.21.1 requires ARGB (0xAARRGGBB), so we must wrap with FastColor.ARGB32.opaque.
            for (var portable : ModItems.PORTABLE_CELLS.values()) {
                event.register(
                        (stack, tintIndex) -> FastColor.ARGB32.opaque(PortableCellItem.getColor(stack, tintIndex)),
                        portable.get()
                );
            }
            for (var cell : ModItems.STORAGE_CELLS.values()) {
                event.register(
                        (stack, tintIndex) -> FastColor.ARGB32.opaque(BasicStorageCell.getColor(stack, tintIndex)),
                        cell.get()
                );
            }
            event.register(
                    (stack, tintIndex) -> FastColor.ARGB32.opaque(CreativeSakuraMemorialCellItem.getColor(stack, tintIndex)),
                    ModItems.CREATIVE_SAKURA_MEMORIAL_CELL.get()
            );
        }

        @SubscribeEvent
        public static void registerGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
            event.register(
                    ResourceLocation.fromNamespaceAndPath(MOD_ID, "sakura_memorial_drive"),
                    SakuraMemorialDriveModel.Loader.INSTANCE
            );
        }

        @SubscribeEvent
        public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(IcyModel.LAYER_LOCATION, IcyModel::createBodyLayer);
        }

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(
                    ModBlockEntities.SAKURA_MEMORIAL_DRIVE.get(),
                    SakuraMemorialDriveRenderer::new
            );
            event.registerEntityRenderer(ModEntities.ICY.get(), IcyRenderer::new);
            event.registerEntityRenderer(ModEntities.ICY_BOLT.get(), IcyBoltRenderer::new);
            event.registerEntityRenderer(ModEntities.CRYSTAL_ARROW.get(),
                    ctx -> new AuroraArrowRenderer<>(ctx, AuroraArrowRenderer.CRYSTAL_ARROW_TEXTURE));
            event.registerEntityRenderer(ModEntities.EXPLOSIVE_ARROW.get(),
                    ctx -> new AuroraArrowRenderer<>(ctx, AuroraArrowRenderer.EXPLOSIVE_ARROW_TEXTURE));
            event.registerEntityRenderer(ModEntities.REBOUND_ARROW.get(),
                    ctx -> new AuroraArrowRenderer<>(ctx, AuroraArrowRenderer.REBOUND_ARROW_TEXTURE));
            event.registerEntityRenderer(ModEntities.SKY_ARROW.get(),
                    ctx -> new AuroraArrowRenderer<>(ctx, AuroraArrowRenderer.CRYSTAL_ARROW_TEXTURE));
        }

        @SubscribeEvent
        public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
            for (ModelResourceLocation moldModel : ClientModuleIconResolver.allMoldModelLocations()) {
                event.register(moldModel);
            }
            for (ResourceLocation driveModel : SakuraDriveCellModels.allModels()) {
                event.register(ModelResourceLocation.standalone(driveModel));
            }
        }

        @SubscribeEvent
        public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
            ClientModuleIconResolver.clearCache();
            ModelResourceLocation filledLoc = ModelResourceLocation.inventory(ModItems.FILLED_MODULE.getId());
            BakedModel existing = event.getModels().get(filledLoc);
            if (existing != null) {
                event.getModels().put(filledLoc, new SakuraModuleBakedModel(existing));
            }
            wrapConnectedRiuriModel(event, ModBlocks.SAKURA_RIURI.get());
            wrapConnectedRiuriModel(event, ModBlocks.SAKURA_MEMORIAL_RIURI.get());
        }

        private static void wrapConnectedRiuriModel(ModelEvent.ModifyBakingResult event, net.minecraft.world.level.block.Block block) {
            for (var state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation loc = net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state);
                BakedModel existing = event.getModels().get(loc);
                if (existing != null && !(existing instanceof SakuraRiuriConnectedBakedModel)) {
                    event.getModels().put(loc, new SakuraRiuriConnectedBakedModel(existing));
                }
            }
        }

        @SubscribeEvent
        public static void registerScreens(RegisterMenuScreensEvent event) {
            for (SakuraMachineType machineType : SakuraMachineType.values()) {
                event.register(ModMenus.getType(machineType), SakuraMachineScreen::new);
            }
            event.register(ModMenus.SAKURA_MEMORIAL_DRIVE.get(), SakuraMemorialDriveScreen::new);
        }

        @SubscribeEvent
        public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
            event.registerItem(new IClientItemExtensions() {
                private SakuraModuleItemRenderer renderer;

                @Override
                public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                    if (renderer == null) {
                        renderer = new SakuraModuleItemRenderer();
                    }
                    return renderer;
                }
            }, ModItems.FILLED_MODULE.get());

            for (ModFluids.FluidEntry entry : ModFluids.ALL_FLUIDS) {
                event.registerFluidType(new IClientFluidTypeExtensions() {
                    @Override
                    public net.minecraft.resources.ResourceLocation getStillTexture() {
                        return entry.stillTexture();
                    }

                    @Override
                    public net.minecraft.resources.ResourceLocation getFlowingTexture() {
                        return entry.flowTexture();
                    }

                    @Override
                    public int getTintColor() {
                        return entry.tintColor();
                    }
                }, entry.type().get());
            }
        }
    }
}
