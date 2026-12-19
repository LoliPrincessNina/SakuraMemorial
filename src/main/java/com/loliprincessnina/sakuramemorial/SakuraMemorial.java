package com.loliprincessnina.sakuramemorial;

import appeng.api.client.AEKeyRendering;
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
import com.loliprincessnina.sakuramemorial.client.render.ClientModuleIconResolver;
import com.loliprincessnina.sakuramemorial.client.render.SakuraModuleBakedModel;
import com.loliprincessnina.sakuramemorial.client.render.SakuraModuleItemRenderer;
import com.loliprincessnina.sakuramemorial.client.screen.SakuraMachineScreen;
import com.loliprincessnina.sakuramemorial.client.screen.SakuraMemorialDriveScreen;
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
import net.minecraft.util.FastColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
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
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModFluids.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModLootModifiers.register(modEventBus);

        modEventBus.addListener(this::addCreative);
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
            com.loliprincessnina.sakuramemorial.ae2.strategy.SakuraMemorialBusStrategies.register();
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
            event.enqueueWork(() -> AEKeyRendering.register(
                    SakuraMemorialKeyType.INSTANCE,
                    SakuraMemorialKey.class,
                    SakuraMemorialKeyRenderHandler.INSTANCE
            ));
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
        public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
            for (ModelResourceLocation moldModel : ClientModuleIconResolver.allMoldModelLocations()) {
                event.register(moldModel);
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
