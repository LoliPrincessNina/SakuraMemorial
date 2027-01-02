package com.sakurarina.sakuramemorial;

import appeng.api.client.AEKeyRendering;
import appeng.api.features.GridLinkables;
import appeng.api.storage.StorageCells;
import appeng.items.storage.BasicStorageCell;
import appeng.items.tools.powered.PortableCellItem;
import com.sakurarina.sakuramemorial.item.cell.CreativeSakuraMemorialCellItem;
import com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellItem;
import com.sakurarina.sakuramemorial.ae2.key.ModAEKeyTypes;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKeyType;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import com.sakurarina.sakuramemorial.client.ae2.SakuraMemorialKeyRenderHandler;
import com.sakurarina.sakuramemorial.client.model.IcyModel;
import com.sakurarina.sakuramemorial.client.render.AstralPedestalRenderer;
import com.sakurarina.sakuramemorial.client.render.ClientModuleIconResolver;
import com.sakurarina.sakuramemorial.client.render.CryoSaberItemDecorator;
import com.sakurarina.sakuramemorial.client.render.SakuraModuleBakedModel;
import com.sakurarina.sakuramemorial.client.render.SakuraModuleItemRenderer;
import com.sakurarina.sakuramemorial.client.render.SakuraPillarConnectedBakedModel;
import com.sakurarina.sakuramemorial.client.render.SakuraRiuriConnectedBakedModel;
import com.sakurarina.sakuramemorial.client.render.SakuraRiuriPaneConnectedBakedModel;
import com.sakurarina.sakuramemorial.client.render.SakuraStandardConnectedBakedModel;
import com.sakurarina.sakuramemorial.client.render.drive.SakuraDriveCellModels;
import com.sakurarina.sakuramemorial.client.render.drive.SakuraMemorialDriveModel;
import com.sakurarina.sakuramemorial.client.render.drive.SakuraMemorialDriveRenderer;
import com.sakurarina.sakuramemorial.client.render.entity.AuroraArrowRenderer;
import com.sakurarina.sakuramemorial.client.render.entity.IcyBoltRenderer;
import com.sakurarina.sakuramemorial.client.render.entity.IcyRenderer;
import com.sakurarina.sakuramemorial.client.screen.SakuraMachineScreen;
import com.sakurarina.sakuramemorial.client.screen.SakuraMemorialDriveScreen;
import com.sakurarina.sakuramemorial.entity.ModEntities;
import com.sakurarina.sakuramemorial.fluid.ModFluids;
import com.sakurarina.sakuramemorial.item.ModCreativeModeTabs;
import com.sakurarina.sakuramemorial.item.ModDataComponents;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.loot.ModLootModifiers;
import com.sakurarina.sakuramemorial.machine.ModUpgrades;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.menu.ModMenus;
import com.sakurarina.sakuramemorial.network.ModNetwork;
import com.sakurarina.sakuramemorial.recipe.ModRecipes;
import com.sakurarina.sakuramemorial.worldgen.ModWorldgen;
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
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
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
        net.neoforged.neoforge.common.NeoForgeMod.enableMilkFluid();
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON,
                com.sakurarina.sakuramemorial.config.SakuraCommonConfig.SPEC);
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER,
                com.sakurarina.sakuramemorial.config.SakuraServerConfig.SPEC);
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT,
                com.sakurarina.sakuramemorial.config.SakuraClientConfig.SPEC);
        modEventBus.addListener(this::onConfigLoading);
        modEventBus.addListener(this::onConfigReloading);
        modEventBus.addListener(this::commonSetup);
        NeoForge.EVENT_BUS.register(this);

        ModCreativeModeTabs.register(modEventBus);
        ModDataComponents.register(modEventBus);
        com.sakurarina.sakuramemorial.sound.ModSounds.register(modEventBus);
        com.sakurarina.sakuramemorial.item.ModArmorMaterials.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModFluids.register(modEventBus);
        ModEntities.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        com.sakurarina.sakuramemorial.menu.MnemosyneSlotSemantics.init();
        ModMenus.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModLootModifiers.register(modEventBus);
        ModWorldgen.register(modEventBus);

        // Must register AE2WTLib AddTerminalEvent handler before RegisterEvent(ITEM) fires.
        com.sakurarina.sakuramemorial.compat.ae2wtlib.Ae2WtLibBridge.registerTerminalHandler();

        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(ModEntities::registerAttributes);
        modEventBus.addListener(ModEntities::registerSpawnPlacements);
        modEventBus.addListener(ModAEKeyTypes::register);
        modEventBus.addListener(ModBlockEntities::registerCapabilities);
        modEventBus.addListener(com.sakurarina.sakuramemorial.multiblock.MultiblockChunkLoadingService::registerTicketControllers);
        modEventBus.addListener(ModNetwork::register);

        if (net.neoforged.fml.loading.FMLEnvironment.dist == Dist.CLIENT) {
            com.sakurarina.sakuramemorial.client.ClientConfigScreenRegistrar.register(modContainer);
            com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge.initClient();
        }
    }

    private void onConfigLoading(net.neoforged.fml.event.config.ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == com.sakurarina.sakuramemorial.config.SakuraCommonConfig.SPEC) {
            com.sakurarina.sakuramemorial.config.SakuraCommonConfig.bake();
        } else if (event.getConfig().getSpec() == com.sakurarina.sakuramemorial.config.SakuraServerConfig.SPEC) {
            com.sakurarina.sakuramemorial.config.SakuraServerConfig.bake();
        } else if (event.getConfig().getSpec() == com.sakurarina.sakuramemorial.config.SakuraClientConfig.SPEC) {
            com.sakurarina.sakuramemorial.config.SakuraClientConfig.bake();
        }
    }

    private void onConfigReloading(net.neoforged.fml.event.config.ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == com.sakurarina.sakuramemorial.config.SakuraCommonConfig.SPEC) {
            com.sakurarina.sakuramemorial.config.SakuraCommonConfig.bake();
        } else if (event.getConfig().getSpec() == com.sakurarina.sakuramemorial.config.SakuraServerConfig.SPEC) {
            com.sakurarina.sakuramemorial.config.SakuraServerConfig.bake();
        } else if (event.getConfig().getSpec() == com.sakurarina.sakuramemorial.config.SakuraClientConfig.SPEC) {
            com.sakurarina.sakuramemorial.config.SakuraClientConfig.bake();
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("[Sakura Memorial] Hello from the other side ~");
        SakuraMachineType.logAe2LtOverloadTntStatus();
        event.enqueueWork(() -> {
            ModUpgrades.register();
            ModAEKeyTypes.registerSlotCapacities();
            StorageCells.addCellHandler(CreativeSakuraMemorialCellItem.CELL_HANDLER);
            StorageCells.addCellHandler(SakuraInfiniteCellItem.CELL_HANDLER);
            StorageCells.addCellHandler(com.sakurarina.sakuramemorial.multiblock.MnemosyneStorageUnitCellHandler.INSTANCE);
            SakuraDriveCellModels.register();
            com.sakurarina.sakuramemorial.ae2.strategy.SakuraMemorialBusStrategies.register();
            com.sakurarina.sakuramemorial.event.CosmiliteOmniToolWrenchCompat.registerCreateGogglesCompat();
            GridLinkables.register(
                    ModItems.SAKURA_MEMORIAL_CARD.get(),
                    com.sakurarina.sakuramemorial.item.SakuraMemoryCardItem.LINKABLE_HANDLER
            );
            GridLinkables.register(
                    ModItems.CRYO_SABER.get(),
                    com.sakurarina.sakuramemorial.item.CryoSaberItem.LINKABLE_HANDLER
            );
            GridLinkables.register(
                    ModItems.AURORA_BOW.get(),
                    com.sakurarina.sakuramemorial.item.AuroraBowItem.LINKABLE_HANDLER
            );
            GridLinkables.register(
                    ModItems.COSMILITE_OMNI_TOOL.get(),
                    com.sakurarina.sakuramemorial.item.CosmiliteOmniToolItem.LINKABLE_HANDLER
            );
            GridLinkables.register(
                    ModItems.MEMORIAL_RIURI_VEIL.get(),
                    com.sakurarina.sakuramemorial.item.MemorialRiuriArmorItem.LINKABLE_HANDLER
            );
            GridLinkables.register(
                    ModItems.MEMORIAL_RIURI_PLUME.get(),
                    com.sakurarina.sakuramemorial.item.MemorialRiuriArmorItem.LINKABLE_HANDLER
            );
            GridLinkables.register(
                    ModItems.MEMORIAL_RIURI_SILKS.get(),
                    com.sakurarina.sakuramemorial.item.MemorialRiuriArmorItem.LINKABLE_HANDLER
            );
            GridLinkables.register(
                    ModItems.MEMORIAL_RIURI_CHIMES.get(),
                    com.sakurarina.sakuramemorial.item.MemorialRiuriArmorItem.LINKABLE_HANDLER
            );
            com.sakurarina.sakuramemorial.compat.curios.CuriosBridge.registerCurioPredicates();
            com.sakurarina.sakuramemorial.compat.curios.CuriosBridge.registerGridLinkable();
            GridLinkables.register(
                    ModItems.DREAMWAND.get(),
                    com.sakurarina.sakuramemorial.item.DreamwandItem.LINKABLE_HANDLER
            );
            GridLinkables.register(
                    ModItems.CHRONO_WEATHER_STAFF.get(),
                    com.sakurarina.sakuramemorial.item.ChronoWeatherStaffItem.LINKABLE_HANDLER
            );
            GridLinkables.register(
                    ModBlocks.MNEMOSYNE_NODE.asItem(),
                    com.sakurarina.sakuramemorial.block.MnemosyneNodeBlock.LINKABLE_HANDLER
            );
            if (ModItems.WIRELESS_MNEMOSYNE_TERMINAL != null) {
                com.sakurarina.sakuramemorial.compat.ae2wtlib.Ae2WtLibBridge
                        .registerGridLinkable(ModItems.WIRELESS_MNEMOSYNE_TERMINAL.get());
            }
            net.minecraft.world.level.block.DispenserBlock.registerBehavior(
                    ModItems.WHITE_RABBIT_EGG.get(),
                    new net.minecraft.core.dispenser.DefaultDispenseItemBehavior() {
                        @Override
                        protected net.minecraft.world.item.ItemStack execute(
                                net.minecraft.core.dispenser.BlockSource source,
                                net.minecraft.world.item.ItemStack stack) {
                            net.minecraft.core.Direction dir = source.state()
                                    .getValue(net.minecraft.world.level.block.DispenserBlock.FACING);
                            net.minecraft.core.BlockPos pos = source.pos().relative(dir);
                            if (com.sakurarina.sakuramemorial.item.WhiteRabbitEggItem
                                    .spawnRabbit(source.level(), stack, null, pos, dir != net.minecraft.core.Direction.DOWN)) {
                                stack.shrink(1);
                                source.level().gameEvent(null, net.minecraft.world.level.gameevent.GameEvent.ENTITY_PLACE, pos);
                            }
                            return stack;
                        }
                    }
            );
            for (var eggHolder : java.util.List.of(
                    ModItems.CARD_SOLDIER_SPAWN_EGG,
                    ModItems.CHESHIRE_CAT_SPAWN_EGG,
                    ModItems.MAD_HATTER_SPAWN_EGG,
                    ModItems.MARCH_HARE_SPAWN_EGG,
                    ModItems.BLUE_CATERPILLAR_SPAWN_EGG,
                    ModItems.QUEEN_OF_HEARTS_SPAWN_EGG,
                    ModItems.JABBERWOCK_SPAWN_EGG,
                    ModItems.CHESS_PIECE_SPAWN_EGG,
                    ModItems.TWEEDLE_TWIN_SPAWN_EGG,
                    ModItems.HUMPTY_DUMPTY_SPAWN_EGG,
                    ModItems.DORMOUSE_SPAWN_EGG,
                    ModItems.DODO_SPAWN_EGG,
                    ModItems.MOCK_TURTLE_SPAWN_EGG,
                    ModItems.GRYPHON_SPAWN_EGG,
                    ModItems.WHITE_QUEEN_SPAWN_EGG,
                    ModItems.RED_QUEEN_SPAWN_EGG
            )) {
                var eggItem = eggHolder.get();
                net.minecraft.world.level.block.DispenserBlock.registerBehavior(
                        eggItem,
                        new net.minecraft.core.dispenser.DefaultDispenseItemBehavior() {
                            @Override
                            protected net.minecraft.world.item.ItemStack execute(
                                    net.minecraft.core.dispenser.BlockSource source,
                                    net.minecraft.world.item.ItemStack stack) {
                                net.minecraft.core.Direction dir = source.state()
                                        .getValue(net.minecraft.world.level.block.DispenserBlock.FACING);
                                net.minecraft.core.BlockPos pos = source.pos().relative(dir);
                                if (eggItem.spawnMob(source.level(), stack, null, pos, dir != net.minecraft.core.Direction.DOWN)) {
                                    stack.shrink(1);
                                    source.level().gameEvent(null, net.minecraft.world.level.gameevent.GameEvent.ENTITY_PLACE, pos);
                                }
                                return stack;
                            }
                        }
                );
            }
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
            com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge.initClient();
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
                        ModFluids.POWDER_SNOW.source().get(),
                        net.minecraft.client.renderer.RenderType.translucent()
                );
                net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(
                        ModFluids.POWDER_SNOW.flowing().get(),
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
                net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(
                        ModFluids.LIQUID_MEMORY.source().get(),
                        net.minecraft.client.renderer.RenderType.translucent()
                );
                net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(
                        ModFluids.LIQUID_MEMORY.flowing().get(),
                        net.minecraft.client.renderer.RenderType.translucent()
                );
                net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(
                        ModFluids.STELLAR_PERMAFROST.source().get(),
                        net.minecraft.client.renderer.RenderType.translucent()
                );
                net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(
                        ModFluids.STELLAR_PERMAFROST.flowing().get(),
                        net.minecraft.client.renderer.RenderType.translucent()
                );
                net.minecraft.client.renderer.item.ItemProperties.register(
                        ModItems.CRYO_SABER.get(),
                        ResourceLocation.fromNamespaceAndPath(MOD_ID, "blade_state"),
                        (stack, level, entity, seed) -> {
                            if (!com.sakurarina.sakuramemorial.item.CryoSaberItem.hasPowerForAttack(stack)) {
                                return 2.0F;
                            }
                            if (!com.sakurarina.sakuramemorial.item.CryoSaberItem.hasFluid(stack)) {
                                return 1.0F;
                            }
                            return 0.0F;
                        }
                );
                net.minecraft.client.renderer.item.ItemProperties.register(
                        ModItems.AURORA_BOW.get(),
                        ResourceLocation.fromNamespaceAndPath(MOD_ID, "offline"),
                        (stack, level, entity, seed) -> com.sakurarina.sakuramemorial.item.AuroraBowItem.hasPowerForNormalAttack(stack) ? 0.0F : 1.0F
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
                                    / (float) com.sakurarina.sakuramemorial.item.AuroraBowItem.SKY_FULL_CHARGE_TICKS;
                        }
                );
                net.minecraft.client.renderer.item.ItemProperties.register(
                        ModItems.COSMILITE_OMNI_TOOL.get(),
                        ResourceLocation.fromNamespaceAndPath(MOD_ID, "offline"),
                        (stack, level, entity, seed) -> ModItems.COSMILITE_OMNI_TOOL.get().hasPowerForStandardAction(stack) ? 0.0F : 1.0F
                );
                net.minecraft.client.renderer.item.ItemProperties.register(
                        ModItems.CHRONO_WEATHER_STAFF.get(),
                        ResourceLocation.fromNamespaceAndPath(MOD_ID, "offline"),
                        (stack, level, entity, seed) -> com.sakurarina.sakuramemorial.item.ChronoWeatherStaffItem.isPowered(stack) ? 0.0F : 1.0F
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
                            (stack, level, entity, seed) -> com.sakurarina.sakuramemorial.item.MemorialRiuriArmorItem.isPowered(stack) ? 0.0F : 1.0F
                    );
                }
                com.sakurarina.sakuramemorial.compat.curios.CuriosBridge.registerClientItemProperties();
                com.sakurarina.sakuramemorial.compat.curios.CuriosBridge.registerClientRenderers();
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
            for (var infCell : ModItems.INFINITE_CELLS.values()) {
                event.register(
                        (stack, tintIndex) -> FastColor.ARGB32.opaque(SakuraInfiniteCellItem.getColor(stack, tintIndex)),
                        infCell.get()
                );
            }
            event.register(
                    (stack, tintIndex) -> FastColor.ARGB32.opaque(CreativeSakuraMemorialCellItem.getColor(stack, tintIndex)),
                    ModItems.CREATIVE_SAKURA_MEMORIAL_CELL.get()
            );
            event.register(
                    (stack, tintIndex) -> FastColor.ARGB32.opaque(
                            com.sakurarina.sakuramemorial.item.EnvironmentCardItem.getColor(stack, tintIndex)),
                    ModItems.BIOME_CARD.get(),
                    ModItems.DIMENSION_CARD.get(),
                    ModItems.HEIGHT_CARD.get()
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
        public static void registerDimensionEffects(net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent event) {
            event.register(
                    ModWorldgen.id("alice_in_wonderland"),
                    new com.sakurarina.sakuramemorial.client.render.WonderlandDimensionEffects()
            );
        }

        @SubscribeEvent
        public static void registerDimensionTransitionScreens(
                net.neoforged.neoforge.client.event.RegisterDimensionTransitionScreenEvent event) {
            event.registerIncomingEffect(
                    ModWorldgen.ALICE_IN_WONDERLAND_LEVEL,
                    (supplier, reason) -> new com.sakurarina.sakuramemorial.client.screen.WonderlandReceivingLevelScreen(supplier, reason, true)
            );
            event.registerOutgoingEffect(
                    ModWorldgen.ALICE_IN_WONDERLAND_LEVEL,
                    (supplier, reason) -> new com.sakurarina.sakuramemorial.client.screen.WonderlandReceivingLevelScreen(supplier, reason, false)
            );
        }

        @SubscribeEvent
        public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(IcyModel.LAYER_LOCATION, IcyModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.WhiteRabbitModel.LAYER_LOCATION,
                    com.sakurarina.sakuramemorial.client.model.WhiteRabbitModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.CardSoldierModel.LAYER_LOCATION,
                    com.sakurarina.sakuramemorial.client.model.CardSoldierModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.CheshireCatModel.LAYER_LOCATION,
                    com.sakurarina.sakuramemorial.client.model.CheshireCatModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.MadHatterModel.LAYER_LOCATION,
                    com.sakurarina.sakuramemorial.client.model.MadHatterModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.MarchHareModel.LAYER_LOCATION,
                    com.sakurarina.sakuramemorial.client.model.MarchHareModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.BlueCaterpillarModel.LAYER_LOCATION,
                    com.sakurarina.sakuramemorial.client.model.BlueCaterpillarModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.QueenOfHeartsModel.LAYER_LOCATION,
                    com.sakurarina.sakuramemorial.client.model.QueenOfHeartsModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.JabberwockModel.LAYER_LOCATION,
                    com.sakurarina.sakuramemorial.client.model.JabberwockModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.ChessPieceModel.LAYER_LOCATION,
                    com.sakurarina.sakuramemorial.client.model.ChessPieceModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.TweedleTwinModel.LAYER_LOCATION,
                    com.sakurarina.sakuramemorial.client.model.TweedleTwinModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.HumptyDumptyModel.LAYER_LOCATION,
                    com.sakurarina.sakuramemorial.client.model.HumptyDumptyModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.DormouseModel.LAYER_LOCATION,
                    com.sakurarina.sakuramemorial.client.model.DormouseModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.CroquetHedgehogModel.LAYER_LOCATION,
                    com.sakurarina.sakuramemorial.client.model.CroquetHedgehogModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.DodoModel.LAYER_LOCATION,
                    com.sakurarina.sakuramemorial.client.model.DodoModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.MockTurtleModel.LAYER_LOCATION,
                    com.sakurarina.sakuramemorial.client.model.MockTurtleModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.GryphonModel.LAYER_LOCATION,
                    com.sakurarina.sakuramemorial.client.model.GryphonModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.ChessQueenModel.WHITE_LAYER,
                    com.sakurarina.sakuramemorial.client.model.ChessQueenModel::createBodyLayer);
            event.registerLayerDefinition(
                    com.sakurarina.sakuramemorial.client.model.ChessQueenModel.RED_LAYER,
                    com.sakurarina.sakuramemorial.client.model.ChessQueenModel::createBodyLayer);
        }

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(
                    ModBlockEntities.SAKURA_MEMORIAL_DRIVE.get(),
                    SakuraMemorialDriveRenderer::new
            );
            event.registerBlockEntityRenderer(
                    ModBlockEntities.ASTRAL_PEDESTAL.get(),
                    AstralPedestalRenderer::new
            );
            event.registerBlockEntityRenderer(
                    ModBlockEntities.ASTRAL_SPIRE_CONTROLLER.get(),
                    com.sakurarina.sakuramemorial.client.render.AstralSpireCoreRenderer::new
            );
            event.registerBlockEntityRenderer(
                    ModBlockEntities.PERMAFROST_PANTHEON_CONTROLLER.get(),
                    com.sakurarina.sakuramemorial.client.render.PermafrostPantheonAltarRenderer::new
            );
            event.registerBlockEntityRenderer(
                    ModBlockEntities.SOMNIUM_PLANISPHERE_CONTROLLER.get(),
                    com.sakurarina.sakuramemorial.client.render.SomniumPlanisphereCoreRenderer::new
            );
            event.registerBlockEntityRenderer(
                    ModBlockEntities.SAKURA_WONDERLAND_CORE.get(),
                    com.sakurarina.sakuramemorial.client.render.SakuraWonderlandCoreRenderer::new
            );
            event.registerBlockEntityRenderer(
                    ModBlockEntities.MNEMOSYNE_ATHENAEUM_CORE.get(),
                    com.sakurarina.sakuramemorial.client.render.MnemosyneAthenaeumCoreRenderer::new
            );
            event.registerBlockEntityRenderer(
                    ModBlockEntities.getMnemosyneUnitType(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.LECTERN),
                    com.sakurarina.sakuramemorial.client.render.MnemosyneLecternRenderer::new
            );
            event.registerBlockEntityRenderer(
                    ModBlockEntities.AUTHOR_FUMO.get(),
                    com.sakurarina.sakuramemorial.client.render.AuthorFumoRenderer::new
            );
            event.registerEntityRenderer(ModEntities.ICY.get(), IcyRenderer::new);
            event.registerEntityRenderer(ModEntities.WHITE_RABBIT.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.WhiteRabbitRenderer::new);
            event.registerEntityRenderer(ModEntities.CARD_SOLDIER.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.CardSoldierRenderer::new);
            event.registerEntityRenderer(ModEntities.CHESHIRE_CAT.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.CheshireCatRenderer::new);
            event.registerEntityRenderer(ModEntities.MAD_HATTER.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.MadHatterRenderer::new);
            event.registerEntityRenderer(ModEntities.MARCH_HARE.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.MarchHareRenderer::new);
            event.registerEntityRenderer(ModEntities.BLUE_CATERPILLAR.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.BlueCaterpillarRenderer::new);
            event.registerEntityRenderer(ModEntities.QUEEN_OF_HEARTS.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.QueenOfHeartsRenderer::new);
            event.registerEntityRenderer(ModEntities.QUEEN_CARD_PROJECTILE.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.QueenCardProjectileRenderer::new);
            event.registerEntityRenderer(ModEntities.JABBERWOCK.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.JabberwockRenderer::new);
            event.registerEntityRenderer(ModEntities.CHESS_PIECE.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.ChessPieceRenderer::new);
            event.registerEntityRenderer(ModEntities.TWEEDLE_TWIN.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.TweedleTwinRenderer::new);
            event.registerEntityRenderer(ModEntities.HUMPTY_DUMPTY.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.HumptyDumptyRenderer::new);
            event.registerEntityRenderer(ModEntities.DORMOUSE.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.DormouseRenderer::new);
            event.registerEntityRenderer(ModEntities.CROQUET_HEDGEHOG.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.CroquetHedgehogRenderer::new);
            event.registerEntityRenderer(ModEntities.DODO.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.DodoRenderer::new);
            event.registerEntityRenderer(ModEntities.MOCK_TURTLE.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.MockTurtleRenderer::new);
            event.registerEntityRenderer(ModEntities.GRYPHON.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.GryphonRenderer::new);
            event.registerEntityRenderer(ModEntities.WHITE_QUEEN.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.WhiteQueenRenderer::new);
            event.registerEntityRenderer(ModEntities.RED_QUEEN.get(),
                    com.sakurarina.sakuramemorial.client.render.entity.RedQueenRenderer::new);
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
            for (ModelResourceLocation mnemosyneObj :
                    com.sakurarina.sakuramemorial.client.render.MnemosyneAthenaeumCoreRenderer.allObjModels()) {
                event.register(mnemosyneObj);
            }
            for (ModelResourceLocation wonderlandObj :
                    com.sakurarina.sakuramemorial.client.render.SakuraWonderlandCoreRenderer.allObjModels()) {
                event.register(wonderlandObj);
            }
            for (ModelResourceLocation somniumObj :
                    com.sakurarina.sakuramemorial.client.render.SomniumPlanisphereCoreRenderer.allObjModels()) {
                event.register(somniumObj);
            }
            for (ModelResourceLocation permafrostObj :
                    com.sakurarina.sakuramemorial.client.render.PermafrostPantheonAltarRenderer.allObjModels()) {
                event.register(permafrostObj);
            }
            for (ModelResourceLocation astralObj :
                    com.sakurarina.sakuramemorial.client.render.AstralSpireCoreRenderer.allObjModels()) {
                event.register(astralObj);
            }
        }

        @SubscribeEvent
        public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
            ClientModuleIconResolver.clearCache();
            com.sakurarina.sakuramemorial.client.render.MultiblockPreviewSceneRenderer.invalidateAll();
            ModelResourceLocation filledLoc = ModelResourceLocation.inventory(ModItems.FILLED_MODULE.getId());
            BakedModel existing = event.getModels().get(filledLoc);
            if (existing != null) {
                event.getModels().put(filledLoc, new SakuraModuleBakedModel(existing));
            }
            wrapConnectedRiuriModel(event, ModBlocks.SAKURA_RIURI.get());
            wrapConnectedRiuriModel(event, ModBlocks.SAKURA_MEMORIAL_RIURI.get());
            wrapConnectedRiuriModel(event, ModBlocks.LOOKING_GLASS_BLOCK.get());
            wrapConnectedRiuriPaneModel(event, ModBlocks.SAKURA_RIURI_PANE.get());
            wrapConnectedRiuriPaneModel(event, ModBlocks.SAKURA_MEMORIAL_RIURI_PANE.get());

            // Standard 5-tile CTM blocks (base blocks without no-CTM flag, tiles/cracked tiles, chiseled blocks)
            java.util.Set<net.minecraft.world.level.block.Block> astralTilesGroup = java.util.Set.of(
                    ModBlocks.ASTRAL_TILES.get(),
                    ModBlocks.CRACKED_ASTRAL_TILES.get()
            );
            java.util.Set<net.minecraft.world.level.block.Block> sakuraTilesGroup = java.util.Set.of(
                    ModBlocks.SAKURA_TILES.get(),
                    ModBlocks.CRACKED_SAKURA_TILES.get()
            );
            for (var ctmBlock : java.util.List.of(
                    ModBlocks.SAKURA_CRYSTAL_BLOCK,
                    ModBlocks.SAKURA_CRYSTAL_TILES,
                    ModBlocks.CHISELED_SAKURA_CRYSTAL_BLOCK,
                    ModBlocks.SAKURA_PEARL_BLOCK,
                    ModBlocks.SAKURA_PEARL_TILES,
                    ModBlocks.CHISELED_SAKURA_PEARL_BLOCK,
                    ModBlocks.GLACIAL_PRISM_BLOCK,
                    ModBlocks.CHISELED_GLACIAL_PRISM_BLOCK,
                    ModBlocks.ASTRAL_BLOCK,
                    ModBlocks.ASTRAL_TILES,
                    ModBlocks.CRACKED_ASTRAL_TILES,
                    ModBlocks.CHISELED_ASTRAL_BLOCK,
                    ModBlocks.SAKURA_BLOCK,
                    ModBlocks.SAKURA_TILES,
                    ModBlocks.CRACKED_SAKURA_TILES,
                    ModBlocks.CHISELED_SAKURA_BLOCK,
                    ModBlocks.LOOKING_GLASS_CRYSTAL_BLOCK,
                    ModBlocks.IVORY_CHESS_TILE,
                    ModBlocks.ONYX_CHESS_TILE
            )) {
                java.util.Set<net.minecraft.world.level.block.Block> group = java.util.Set.of();
                if (astralTilesGroup.contains(ctmBlock.get())) {
                    group = astralTilesGroup;
                } else if (sakuraTilesGroup.contains(ctmBlock.get())) {
                    group = sakuraTilesGroup;
                }
                wrapStandardCtmModel(event, ctmBlock.get(), ctmBlock.getId().getPath(), group);
            }

            // Axial CTM pillars
            for (var pillarBlock : java.util.List.of(
                    ModBlocks.SAKURA_CRYSTAL_PILLAR,
                    ModBlocks.SAKURA_PEARL_PILLAR,
                    ModBlocks.GLACIAL_PRISM_PILLAR,
                    ModBlocks.ASTRAL_PILLAR,
                    ModBlocks.SAKURA_PILLAR,
                    ModBlocks.IVORY_CHESS_PILLAR,
                    ModBlocks.ONYX_CHESS_PILLAR
            )) {
                wrapPillarCtmModel(event, pillarBlock.get(), pillarBlock.getId().getPath());
            }

            // Astral Convergence Spire Casing (5-tile CTM)
            wrapStandardCtmModel(event,
                    ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(),
                    "astral_convergence_spire_casing",
                    java.util.Set.of());

            // Astral Convergence Spire unified cross-block CTM across Controller & ALL functional wall units
            java.util.Set<net.minecraft.world.level.block.Block> spireWallGroup =
                    com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint.getWallCtmBlockSet();
            wrapSpireWallCtmModel(event, ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get(),
                    "astral_convergence_spire_core", true, spireWallGroup);
            for (var kind : com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.values()) {
                net.minecraft.world.level.block.Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    wrapSpireWallCtmModel(event, blk, kind.getId(), false, spireWallGroup);
                }
            }
            for (var tier : com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.values()) {
                wrapSpireWallCtmModel(event, tier.getBlock(), tier.getId(), false, spireWallGroup);
            }

            // Permafrost Pantheon Casing (5-tile CTM) & Iridescent Glass (Translucent CTM)
            wrapStandardCtmModel(event,
                    ModBlocks.PERMAFROST_PANTHEON_CASING.get(),
                    "permafrost_pantheon_casing",
                    java.util.Set.of());
            wrapPermafrostIridescentGlassModel(event, ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get());

            // Permafrost Pantheon unified cross-block 32x32 CTM across Controller & ALL functional units
            java.util.Set<net.minecraft.world.level.block.Block> pantheonWallGroup =
                    com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonBlueprint.getWallCtmBlockSet();
            wrapPantheonWallCtmModel(event, ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get(),
                    "permafrost_pantheon_core", true, pantheonWallGroup);
            for (var kind : com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.values()) {
                net.minecraft.world.level.block.Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    wrapPantheonWallCtmModel(event, blk, kind.getId(), false, pantheonWallGroup);
                }
            }

            // Somnium Planisphere unified cross-block 32x32 CTM across Casing, Controller & ALL functional units
            java.util.Set<net.minecraft.world.level.block.Block> planisphereWallGroup =
                    com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint.getWallCtmBlockSet();
            wrapPlanisphereWallCtmModel(event, ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(),
                    "somnium_planisphere_casing", false, false, planisphereWallGroup);
            wrapPlanisphereWallCtmModel(event, ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get(),
                    "somnium_planisphere_core", true, true, planisphereWallGroup);
            for (var kind : com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.values()) {
                net.minecraft.world.level.block.Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    wrapPlanisphereWallCtmModel(event, blk, kind.getId(), false, true, planisphereWallGroup);
                }
            }

            // Sakura Wonderland Border Block (standard 5-tile CTM) & unified cross-block 32x32 CTM across Core & ALL functional units
            wrapStandardCtmModel(event,
                    ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(),
                    "sakura_wonderland_border_block",
                    java.util.Set.of());
            java.util.Set<net.minecraft.world.level.block.Block> wonderlandWallGroup =
                    com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandBlueprint.getWallCtmBlockSet();
            wrapWonderlandWallCtmModel(event, ModBlocks.SAKURA_WONDERLAND_CORE.get(),
                    "sakura_wonderland_core", true, wonderlandWallGroup);
            for (var kind : com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.values()) {
                net.minecraft.world.level.block.Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    wrapWonderlandWallCtmModel(event, blk, kind.getId(), false, wonderlandWallGroup);
                }
            }

            // Mnemosyne Athenaeum Casing (5-tile CTM), Stained Glass (translucent 16x16 CTM), & unified unit wall CTM
            wrapStandardCtmModel(event,
                    ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(),
                    "mnemosyne_athenaeum_casing",
                    java.util.Set.of());
            wrapMnemosyneStainedGlassModel(event, ModBlocks.MNEMOSYNE_ATHENAEUM_STAINED_GLASS.get());
            java.util.Set<net.minecraft.world.level.block.Block> mnemosyneWallGroup =
                    com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint.getWallCtmBlockSet();
            wrapMnemosyneUnitCtmModel(event, ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get(), mnemosyneWallGroup);
            for (var kind : com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.values()) {
                if (kind == com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.LECTERN
                        || !kind.isRegistered()) {
                    continue;
                }
                net.minecraft.world.level.block.Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    wrapMnemosyneUnitCtmModel(event, blk, mnemosyneWallGroup);
                }
            }
        }

        private static void wrapMnemosyneStainedGlassModel(
                ModelEvent.ModifyBakingResult event,
                net.minecraft.world.level.block.Block block
        ) {
            for (var state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation loc = net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state);
                BakedModel existing = event.getModels().get(loc);
                if (existing != null && !(existing instanceof com.sakurarina.sakuramemorial.client.render.MnemosyneStainedGlassConnectedBakedModel)) {
                    event.getModels().put(loc,
                            new com.sakurarina.sakuramemorial.client.render.MnemosyneStainedGlassConnectedBakedModel(existing));
                }
            }
        }

        private static void wrapMnemosyneUnitCtmModel(
                ModelEvent.ModifyBakingResult event,
                net.minecraft.world.level.block.Block block,
                java.util.Set<net.minecraft.world.level.block.Block> wallGroup
        ) {
            for (var state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation loc = net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state);
                BakedModel existing = event.getModels().get(loc);
                if (existing != null && !(existing instanceof com.sakurarina.sakuramemorial.client.render.MnemosyneUnitConnectedBakedModel)) {
                    event.getModels().put(loc,
                            new com.sakurarina.sakuramemorial.client.render.MnemosyneUnitConnectedBakedModel(existing, wallGroup));
                }
            }
        }

        private static void wrapWonderlandWallCtmModel(
                ModelEvent.ModifyBakingResult event,
                net.minecraft.world.level.block.Block block,
                String texName,
                boolean coreMode,
                java.util.Set<net.minecraft.world.level.block.Block> wallGroup
        ) {
            for (var state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation loc = net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state);
                BakedModel existing = event.getModels().get(loc);
                if (existing != null && !(existing instanceof com.sakurarina.sakuramemorial.client.render.SakuraWonderlandUnitConnectedBakedModel)) {
                    event.getModels().put(loc,
                            new com.sakurarina.sakuramemorial.client.render.SakuraWonderlandUnitConnectedBakedModel(
                                    existing, texName, coreMode, wallGroup));
                }
            }
        }

        private static void wrapPlanisphereWallCtmModel(
                ModelEvent.ModifyBakingResult event,
                net.minecraft.world.level.block.Block block,
                String texName,
                boolean controllerMode,
                boolean supportsOnline,
                java.util.Set<net.minecraft.world.level.block.Block> wallGroup
        ) {
            for (var state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation loc = net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state);
                BakedModel existing = event.getModels().get(loc);
                if (existing != null && !(existing instanceof com.sakurarina.sakuramemorial.client.render.SomniumPlanisphereUnitConnectedBakedModel)) {
                    event.getModels().put(loc,
                            new com.sakurarina.sakuramemorial.client.render.SomniumPlanisphereUnitConnectedBakedModel(
                                    existing, texName, controllerMode, supportsOnline, wallGroup));
                }
            }
        }

        private static void wrapPantheonWallCtmModel(
                ModelEvent.ModifyBakingResult event,
                net.minecraft.world.level.block.Block block,
                String texName,
                boolean controllerMode,
                java.util.Set<net.minecraft.world.level.block.Block> wallGroup
        ) {
            for (var state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation loc = net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state);
                BakedModel existing = event.getModels().get(loc);
                if (existing != null && !(existing instanceof com.sakurarina.sakuramemorial.client.render.PermafrostPantheonUnitConnectedBakedModel)) {
                    event.getModels().put(loc,
                            new com.sakurarina.sakuramemorial.client.render.PermafrostPantheonUnitConnectedBakedModel(
                                    existing, texName, controllerMode, wallGroup));
                }
            }
        }

        private static void wrapPermafrostIridescentGlassModel(
                ModelEvent.ModifyBakingResult event,
                net.minecraft.world.level.block.Block block
        ) {
            for (var state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation loc = net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state);
                BakedModel existing = event.getModels().get(loc);
                if (existing != null && !(existing instanceof com.sakurarina.sakuramemorial.client.render.PermafrostIridescentGlassConnectedBakedModel)) {
                    event.getModels().put(loc,
                            new com.sakurarina.sakuramemorial.client.render.PermafrostIridescentGlassConnectedBakedModel(existing));
                }
            }
        }

        private static void wrapSpireWallCtmModel(
                ModelEvent.ModifyBakingResult event,
                net.minecraft.world.level.block.Block block,
                String texName,
                boolean controllerMode,
                java.util.Set<net.minecraft.world.level.block.Block> wallGroup
        ) {
            for (var state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation loc = net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state);
                BakedModel existing = event.getModels().get(loc);
                if (existing != null && !(existing instanceof com.sakurarina.sakuramemorial.client.render.AstralSpireUnitConnectedBakedModel)) {
                    event.getModels().put(loc,
                            new com.sakurarina.sakuramemorial.client.render.AstralSpireUnitConnectedBakedModel(
                                    existing, texName, controllerMode, wallGroup));
                }
            }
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

        private static void wrapConnectedRiuriPaneModel(ModelEvent.ModifyBakingResult event, net.minecraft.world.level.block.Block block) {
            for (var state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation loc = net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state);
                BakedModel existing = event.getModels().get(loc);
                if (existing != null && !(existing instanceof SakuraRiuriPaneConnectedBakedModel)) {
                    event.getModels().put(loc, new SakuraRiuriPaneConnectedBakedModel(existing));
                }
            }
        }

        private static void wrapStandardCtmModel(
                ModelEvent.ModifyBakingResult event,
                net.minecraft.world.level.block.Block block,
                String texName,
                java.util.Set<net.minecraft.world.level.block.Block> compatibleGroup
        ) {
            for (var state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation loc = net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state);
                BakedModel existing = event.getModels().get(loc);
                if (existing != null && !(existing instanceof SakuraStandardConnectedBakedModel)) {
                    event.getModels().put(loc, new SakuraStandardConnectedBakedModel(existing, texName, compatibleGroup));
                }
            }
        }

        private static void wrapPillarCtmModel(ModelEvent.ModifyBakingResult event, net.minecraft.world.level.block.Block block, String pillarName) {
            for (var state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation loc = net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state);
                BakedModel existing = event.getModels().get(loc);
                if (existing != null && !(existing instanceof SakuraPillarConnectedBakedModel)) {
                    event.getModels().put(loc, new SakuraPillarConnectedBakedModel(existing, pillarName));
                }
            }
        }

        @SubscribeEvent
        public static void registerTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
            event.register(
                    com.sakurarina.sakuramemorial.item.tooltip.InfiniteResourceTooltipComponent.class,
                    com.sakurarina.sakuramemorial.client.tooltip.ClientInfiniteResourceTooltipComponent::new
            );
        }

        @SubscribeEvent
        public static void registerScreens(RegisterMenuScreensEvent event) {
            for (SakuraMachineType machineType : SakuraMachineType.values()) {
                event.register(ModMenus.getType(machineType), SakuraMachineScreen::new);
            }
            event.register(ModMenus.SAKURA_MEMORIAL_DRIVE.get(), SakuraMemorialDriveScreen::new);
            event.register(ModMenus.SAKURA_MEMORIAL_PATTERN_PROVIDER.get(),
                    com.sakurarina.sakuramemorial.client.screen.SakuraMemorialPatternProviderScreen::new);
            event.register(ModMenus.LOOKING_GLASS_PATTERN_PROVIDER.get(),
                    com.sakurarina.sakuramemorial.client.screen.LookingGlassPatternProviderScreen::new);
            event.register(ModMenus.CHRONO_WATCH_ACCELERATOR.get(),
                    com.sakurarina.sakuramemorial.client.screen.ChronoWatchAcceleratorScreen::new);
            event.register(ModMenus.FOUR_SUIT_CELESTIAL_ANCHOR.get(),
                    com.sakurarina.sakuramemorial.client.screen.FourSuitCelestialAnchorScreen::new);
            event.register(ModMenus.SAKURA_MEMORIAL_INTERFACE.get(),
                    com.sakurarina.sakuramemorial.client.screen.SakuraMemorialInterfaceScreen::new);
            event.register(ModMenus.ASTRAL_SPIRE_CONTROLLER.get(),
                    com.sakurarina.sakuramemorial.client.screen.AstralSpireControllerScreen::new);
            event.register(ModMenus.ASTRAL_SPIRE_DOWNLOAD.get(),
                    com.sakurarina.sakuramemorial.client.screen.AstralSpireDownloadScreen::new);
            event.register(ModMenus.PERMAFROST_PANTHEON_CONTROLLER.get(),
                    com.sakurarina.sakuramemorial.client.screen.PermafrostPantheonControllerScreen::new);
            event.register(ModMenus.PERMAFROST_PANTHEON_UNIT.get(),
                    com.sakurarina.sakuramemorial.client.screen.PermafrostPantheonUnitScreen::new);
            event.register(ModMenus.SOMNIUM_PLANISPHERE_CONTROLLER.get(),
                    com.sakurarina.sakuramemorial.client.screen.SomniumPlanisphereControllerScreen::new);
            event.register(ModMenus.SOMNIUM_CRAFT_CONFIRM.get(),
                    com.sakurarina.sakuramemorial.client.screen.SomniumCraftConfirmScreen::new);
            event.register(ModMenus.SOMNIUM_IGNORE_COMPONENT_UNIT.get(),
                    com.sakurarina.sakuramemorial.client.screen.SomniumIgnoreComponentUnitScreen::new);
            event.register(ModMenus.SAKURA_WONDERLAND_CORE.get(),
                    com.sakurarina.sakuramemorial.client.screen.SakuraWonderlandCoreScreen::new);
            event.register(ModMenus.SAKURA_WONDERLAND_PATTERN_UNIT.get(),
                    com.sakurarina.sakuramemorial.client.screen.SakuraWonderlandPatternUnitScreen::new);
            event.register(ModMenus.MULTIBLOCK_LINK_UNIT.get(),
                    com.sakurarina.sakuramemorial.client.screen.MultiblockLinkScreen::new);
            event.register(ModMenus.MNEMOSYNE_CORE.get(),
                    com.sakurarina.sakuramemorial.client.screen.MnemosyneCoreScreen::new);
            event.register(ModMenus.MNEMOSYNE_NODE.get(),
                    com.sakurarina.sakuramemorial.client.screen.MnemosyneNodeScreen::new);
            event.register(ModMenus.MNEMOSYNE_IO_PORT.get(),
                    com.sakurarina.sakuramemorial.client.screen.MnemosyneIoPortScreen::new);
            event.register(ModMenus.MNEMOSYNE_UNIT_CONFIG.get(),
                    com.sakurarina.sakuramemorial.client.screen.MnemosyneUnitConfigScreen::new);
            event.<com.sakurarina.sakuramemorial.menu.MnemosyneLecternMenu, com.sakurarina.sakuramemorial.client.screen.MnemosyneLecternScreen>register(
                    ModMenus.MNEMOSYNE_LECTERN.get(), (menu, inv, title) -> {
                        appeng.client.gui.style.ScreenStyle style =
                                appeng.client.gui.style.StyleManager.loadStyleDoc("/screens/sakuramemorial/mnemosyne_lectern.json");
                        if (com.sakurarina.sakuramemorial.compat.ae2wtlib.Ae2WtLibBridge.isLoaded()) {
                            return com.sakurarina.sakuramemorial.compat.ae2wtlib.Ae2WtLibClientCompat
                                    .createWutLecternScreen(menu, inv, title, style);
                        }
                        return new com.sakurarina.sakuramemorial.client.screen.MnemosyneLecternScreen(menu, inv, title, style);
                    });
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

            event.registerItem(new IClientItemExtensions() {
                @Override
                public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                    return com.sakurarina.sakuramemorial.client.render.AuthorFumoRenderer.getItemRenderer();
                }
            }, ModBlocks.AUTHOR_FUMO.asItem(),
                    ModBlocks.RIURI_FUMO.asItem(),
                    ModBlocks.SHIORI_FUMO.asItem(),
                    ModBlocks.VIVIAN_FUMO.asItem(),
                    ModBlocks.FROSTELLA_FUMO.asItem(),
                    ModBlocks.AYA_FUMO.asItem(),
                    ModBlocks.ANN_FUMO.asItem(),
                    ModBlocks.FREYNIA_FUMO.asItem(),
                    ModBlocks.SHADOW_MISTRESS_FUMO.asItem(),
                    ModBlocks.YINXIN_FUMO.asItem(),
                    ModBlocks.ARTEMIS_FUMO.asItem(),
                    ModBlocks.FLAMING_SPIRIT_FUMO.asItem(),
                    ModBlocks.MERCENARY_F_FUMO.asItem(),
                    ModBlocks.GINA_FUMO.asItem(),
                    ModBlocks.ZHIMENG_FUMO.asItem(),
                    ModBlocks.EDITH_FUMO.asItem(),
                    ModBlocks.ICY_FUMO.asItem());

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
