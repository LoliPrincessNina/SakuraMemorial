package com.sakurarina.sakuramemorial.compat.external;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEKey;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.machine.DistinctGenericKeyInv;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.Set;
import java.util.function.IntConsumer;

/**
 * Shared helper for recipes that consume player experience levels (e.g. Ender IO Soul Binder,
 * Apothic Enchanting Infusion).
 *
 * <p>Conversion standard (matches Minecraft vanilla XP curve &amp; Ender IO {@code ExperienceUtil}):
 * <ul>
 *     <li>1 XP point = {@value #MB_PER_XP} mB of {@code #c:experience} liquid experience</li>
 *     <li>1 XP point = 1 {@link SakuraMemorialKey#CHRONO_ECHO} (歲月殘響)</li>
 * </ul>
 */
public final class ExperienceCostHelper {

    public static final TagKey<Fluid> XP_FLUID_TAG =
            TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "experience"));

    public static final TagKey<Fluid> FORGE_XP_FLUID_TAG =
            TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("forge", "experience"));

    public static final int MB_PER_XP = 20;

    private static final ResourceLocation ENDERIO_XP_JUICE_ID =
            ResourceLocation.fromNamespaceAndPath("enderio", "fluid_xp_juice_still");

    private static final Set<ResourceLocation> FALLBACK_XP_FLUID_IDS = Set.of(
            ENDERIO_XP_JUICE_ID,
            ResourceLocation.fromNamespaceAndPath("industrialforegoing", "essence"),
            ResourceLocation.fromNamespaceAndPath("pneumaticcraft", "memory_essence"),
            ResourceLocation.fromNamespaceAndPath("mob_grinding_utils", "fluid_xp"),
            ResourceLocation.fromNamespaceAndPath("create_enchantment_industry", "experience")
    );

    public record XpConsumptionPlan(int maxBatch, IntConsumer consume) {
    }

    private ExperienceCostHelper() {
    }

    /**
     * Exact vanilla Minecraft / Ender IO total XP points required to reach {@code levels} from level 0.
     */
    public static long totalXpForLevels(int levels) {
        if (levels <= 0) {
            return 0L;
        }
        if (levels < 17) {
            return (long) levels * levels + 6L * levels;
        }
        if (levels < 32) {
            return (long) (2.5 * levels * levels - 40.5 * levels + 360.0);
        }
        return (long) (4.5 * levels * levels - 162.5 * levels + 2220.0);
    }

    public static int fluidMbForXpPoints(long xpPoints) {
        if (xpPoints <= 0L) {
            return 0;
        }
        long mb = xpPoints * MB_PER_XP;
        return (int) Math.min(Integer.MAX_VALUE, mb);
    }

    public static boolean hasAnyExperienceFluid() {
        Optional<HolderSet.Named<Fluid>> tag = BuiltInRegistries.FLUID.getTag(XP_FLUID_TAG);
        if (tag.isPresent() && tag.get().size() > 0) {
            return true;
        }
        Optional<HolderSet.Named<Fluid>> forgeTag = BuiltInRegistries.FLUID.getTag(FORGE_XP_FLUID_TAG);
        if (forgeTag.isPresent() && forgeTag.get().size() > 0) {
            return true;
        }
        for (ResourceLocation id : FALLBACK_XP_FLUID_IDS) {
            Fluid f = BuiltInRegistries.FLUID.get(id);
            if (f != Fluids.EMPTY) {
                return true;
            }
        }
        return false;
    }

    public static Optional<SizedFluidIngredient> createXpFluidIngredient(long xpPoints) {
        int fluidMb = fluidMbForXpPoints(xpPoints);
        if (fluidMb <= 0) {
            return Optional.empty();
        }
        Optional<HolderSet.Named<Fluid>> tag = BuiltInRegistries.FLUID.getTag(XP_FLUID_TAG);
        if (tag.isPresent() && tag.get().size() > 0) {
            return Optional.of(SizedFluidIngredient.of(XP_FLUID_TAG, fluidMb));
        }
        for (ResourceLocation id : FALLBACK_XP_FLUID_IDS) {
            Fluid f = BuiltInRegistries.FLUID.get(id);
            if (f != Fluids.EMPTY) {
                return Optional.of(SizedFluidIngredient.of(f, fluidMb));
            }
        }
        return Optional.empty();
    }

    public static boolean isExperienceFluid(Fluid fluid) {
        if (fluid == null || fluid == Fluids.EMPTY) {
            return false;
        }
        var holder = BuiltInRegistries.FLUID.wrapAsHolder(fluid);
        if (holder.is(XP_FLUID_TAG) || holder.is(FORGE_XP_FLUID_TAG)) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
        return FALLBACK_XP_FLUID_IDS.contains(id);
    }

    public static boolean isExperienceFluid(FluidStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return isExperienceFluid(stack.getFluid());
    }

    /**
     * Plans experience consumption from either:
     * <ol>
     *     <li>Any {@code #c:experience} {@link AEFluidKey} in {@code keyIn} ({@value #MB_PER_XP} mB per XP)</li>
     *     <li>Any {@code #c:experience} fluid in {@code fluidIn1} or {@code fluidIn2} ({@value #MB_PER_XP} mB per XP)</li>
     *     <li>{@link SakuraMemorialKey#CHRONO_ECHO} in {@code keyIn} (1 per XP)</li>
     * </ol>
     * Returns {@code null} if insufficient experience is available.
     */
    @Nullable
    public static XpConsumptionPlan planConsumption(
            long xpPoints,
            @Nullable FluidTank fluidIn1,
            @Nullable FluidTank fluidIn2,
            @Nullable DistinctGenericKeyInv keyIn,
            int maxParallel
    ) {
        if (xpPoints <= 0L) {
            return new XpConsumptionPlan(maxParallel, b -> {});
        }
        long reqMb = xpPoints * MB_PER_XP;

        // 1. Check AEFluidKey slots in Dreamweaver's generic key inventory
        if (keyIn != null) {
            for (int i = 0; i < keyIn.size(); i++) {
                AEKey key = keyIn.getKey(i);
                long amount = keyIn.getAmount(i);
                if (key instanceof AEFluidKey fluidKey && amount >= reqMb) {
                    if (isExperienceFluid(fluidKey.toStack(1))) {
                        int batch = (int) Math.min(maxParallel, amount / reqMb);
                        if (batch > 0) {
                            final AEFluidKey targetKey = fluidKey;
                            return new XpConsumptionPlan(batch, b -> {
                                int slot = keyIn.findSlot(targetKey);
                                if (slot >= 0) {
                                    keyIn.extract(slot, targetKey, reqMb * b, Actionable.MODULATE);
                                }
                            });
                        }
                    }
                }
            }
        }

        // 2. Check standard FluidTanks (e.g. Sakura Refluentor)
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        for (FluidTank tank : tanks) {
            if (tank == null || tank.isEmpty()) {
                continue;
            }
            FluidStack fluid = tank.getFluid();
            if (isExperienceFluid(fluid) && fluid.getAmount() >= reqMb && reqMb <= Integer.MAX_VALUE) {
                int reqMbInt = (int) reqMb;
                int batch = Math.min(maxParallel, fluid.getAmount() / reqMbInt);
                if (batch > 0) {
                    final FluidTank targetTank = tank;
                    return new XpConsumptionPlan(batch, b ->
                            targetTank.drain(reqMbInt * b, IFluidHandler.FluidAction.EXECUTE));
                }
            }
        }

        // 3. Check SakuraMemorialKey.CHRONO_ECHO (歲月殘響, 1:1 with XP points)
        if (keyIn != null) {
            long availEcho = keyIn.getAmountOf(SakuraMemorialKey.CHRONO_ECHO);
            if (availEcho >= xpPoints) {
                int batch = (int) Math.min(maxParallel, availEcho / xpPoints);
                if (batch > 0) {
                    return new XpConsumptionPlan(batch, b -> {
                        int slot = keyIn.findSlot(SakuraMemorialKey.CHRONO_ECHO);
                        if (slot >= 0) {
                            keyIn.extract(slot, SakuraMemorialKey.CHRONO_ECHO, xpPoints * b, Actionable.MODULATE);
                        }
                    });
                }
            }
        }

        return null;
    }
}
