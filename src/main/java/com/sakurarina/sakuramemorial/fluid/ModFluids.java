package com.sakurarina.sakuramemorial.fluid;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.GlacialAetherLiquidBlock;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.MoltenLiquidBlock;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.item.SakuraNameStyle;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class ModFluids {

    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, SakuraMemorial.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, SakuraMemorial.MOD_ID);
    public static final DeferredRegister.Items BUCKET_ITEMS =
            DeferredRegister.createItems(SakuraMemorial.MOD_ID);

    public static final List<FluidEntry> ALL_FLUIDS = new ArrayList<>();

    public record FluidEntry(
            String name,
            DeferredHolder<FluidType, FluidType> type,
            DeferredHolder<Fluid, FlowingFluid> source,
            DeferredHolder<Fluid, FlowingFluid> flowing,
            DeferredBlock<LiquidBlock> block,
            DeferredItem<BucketItem> bucket,
            ResourceLocation stillTexture,
            ResourceLocation flowTexture,
            int tintColor
    ) {
    }

    // 流體（嚴格依進度排序：基礎 -> 細雪/熔櫻 -> 霜華 -> 星輝 -> 幻憶 -> 靈泉 -> 星穹永凍）
    public static final FluidEntry MAGMA = registerFluid(
            "magma", 1300, 15, 3000, 6000, SakuraNameStyle.FLUID_MAGMA, 0xFFFFFFFF);
    public static final FluidEntry SLIME = registerFluid(
            "slime", 310, 0, 1500, 3500, SakuraNameStyle.FLUID_SLIME, 0xFFFFFFFF);
    public static final FluidEntry POWDER_SNOW = registerFluid(
            "powder_snow", 240, 0, 950, 1400, SakuraNameStyle.FLUID_POWDER_SNOW, 0xFFFFFFFF, true);
    public static final FluidEntry MOLTEN_SAKURA = registerFluid(
            "molten_sakura", 1300, 12, 2500, 4500, SakuraNameStyle.SAKURA, 0xFFFFFFFF);
    public static final FluidEntry GLACIAL_AETHER = registerFluid(
            "glacial_aether", 200, 15, 1000, 1000, SakuraNameStyle.GLACIAL, 0xFFFFFFFF, true);
    public static final FluidEntry MOLTEN_ASTRAL = registerFluid(
            "molten_astral", 1400, 15, 2500, 4500, SakuraNameStyle.ASTRAL, 0xFFFFFFFF);
    public static final FluidEntry MOLTEN_SAKURA_MEMORIAL = registerFluid(
            "molten_sakura_memorial", 1500, 15, 2500, 4500, SakuraNameStyle.SAKURA_MEMORIAL, 0xFFFFFFFF);
    public static final FluidEntry LIQUID_MEMORY = registerFluid(
            "liquid_memory", 290, 12, 1050, 1000, SakuraNameStyle.FLUID_MEMORY, 0xFFFFFFFF);
    public static final FluidEntry STELLAR_PERMAFROST = registerFluid(
            "stellar_permafrost", 50, 15, 1200, 1200, SakuraNameStyle.STELLAR_PERMAFROST, 0xFFFFFFFF, true);

    private ModFluids() {
    }

    private static FluidEntry registerFluid(
            String name,
            int temperature,
            int lightLevel,
            int density,
            int viscosity,
            SakuraNameStyle nameStyle,
            int tintColor
    ) {
        return registerFluid(name, temperature, lightLevel, density, viscosity, nameStyle, tintColor, false);
    }

    private static FluidEntry registerFluid(
            String name,
            int temperature,
            int lightLevel,
            int density,
            int viscosity,
            SakuraNameStyle nameStyle,
            int tintColor,
            boolean freezing
    ) {
        Rarity rarity = nameStyle.rarity();
        boolean hot = temperature >= 1000;
        FluidType.Properties fluidTypeProps = FluidType.Properties.create()
                .descriptionId("fluid_type." + SakuraMemorial.MOD_ID + "." + name)
                .temperature(temperature)
                .lightLevel(lightLevel)
                .density(density)
                .viscosity(viscosity)
                .rarity(rarity)
                .sound(SoundActions.BUCKET_FILL, hot ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, hot ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY);
        if (hot) {
            fluidTypeProps.canExtinguish(false);
        }
        DeferredHolder<FluidType, FluidType> type = FLUID_TYPES.register(name, () -> new FluidType(fluidTypeProps));

        // Holder references populated lazily via BaseFlowingFluid.Properties
        @SuppressWarnings("unchecked")
        final DeferredHolder<Fluid, FlowingFluid>[] sourceRef = new DeferredHolder[1];
        @SuppressWarnings("unchecked")
        final DeferredHolder<Fluid, FlowingFluid>[] flowingRef = new DeferredHolder[1];
        @SuppressWarnings("unchecked")
        final DeferredBlock<LiquidBlock>[] blockRef = new DeferredBlock[1];
        @SuppressWarnings("unchecked")
        final DeferredItem<BucketItem>[] bucketRef = new DeferredItem[1];

        Supplier<BaseFlowingFluid.Properties> props = () -> new BaseFlowingFluid.Properties(
                type,
                sourceRef[0],
                flowingRef[0]
        )
                .slopeFindDistance(freezing ? 4 : 2)
                .levelDecreasePerBlock(freezing ? 1 : 2)
                .tickRate(temperature >= 1000 ? 20 : (freezing ? 5 : 10))
                .block(blockRef[0])
                .bucket(bucketRef[0]);

        sourceRef[0] = FLUIDS.register(name, () -> new BaseFlowingFluid.Source(props.get()));
        flowingRef[0] = FLUIDS.register("flowing_" + name, () -> new BaseFlowingFluid.Flowing(props.get()));

        blockRef[0] = ModBlocks.BLOCKS.register(name + "_fluid_block", () -> {
            BlockBehaviour.Properties blockProps = BlockBehaviour.Properties
                    .ofFullCopy(hot ? Blocks.LAVA : Blocks.WATER)
                    .lightLevel(state -> lightLevel)
                    .noLootTable();
            if (freezing) {
                return new GlacialAetherLiquidBlock(sourceRef[0].get(), blockProps);
            }
            if (hot) {
                return new MoltenLiquidBlock(sourceRef[0].get(), blockProps);
            }
            return new LiquidBlock(sourceRef[0].get(), blockProps);
        });

        bucketRef[0] = BUCKET_ITEMS.register(name + "_bucket", () -> nameStyle.createBucketItem(
                sourceRef[0].get(),
                new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
        ));
        ModItems.ALL_ITEMS.add(bucketRef[0]);

        ResourceLocation stillTex = ResourceLocation.fromNamespaceAndPath(
                SakuraMemorial.MOD_ID, "block/fluid/" + name + "_still");
        ResourceLocation flowTex = ResourceLocation.fromNamespaceAndPath(
                SakuraMemorial.MOD_ID, "block/fluid/" + name + "_flow");

        FluidEntry entry = new FluidEntry(
                name, type, sourceRef[0], flowingRef[0], blockRef[0], bucketRef[0],
                stillTex, flowTex, tintColor
        );
        ALL_FLUIDS.add(entry);
        return entry;
    }

    public static void register(IEventBus eventBus) {
        FLUID_TYPES.register(eventBus);
        FLUIDS.register(eventBus);
        BUCKET_ITEMS.register(eventBus);
    }
}
