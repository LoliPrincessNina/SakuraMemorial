package com.loliprincessnina.sakuramemorial.recipe;

import appeng.api.config.Actionable;
import appeng.api.implementations.items.IAEItemPowerStorage;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Virtual block-breaking engine for the Sakura Starbreaker
 * ({@link com.loliprincessnina.sakuramemorial.machine.SakuraMachineType#SAKURA_STARBREAKER}).
 *
 * <ul>
 *   <li>Accepts any vanilla or modded tool (pickaxes, axes, shovels, hoes, shears, AIOTs, paxels,
 *       Mekanism Atomic Disassembler, Meka-Tool, electric drills, etc.).</li>
 *   <li>Always operates on a defensive copy of the tool stack so durability and stored tool energy
 *       (FE / J / AE) are never consumed.</li>
 *   <li>Energizes the throwaway copy for FE / AE / Mekanism electric tools so unpowered tools still
 *       report their proper destroy speed, harvest level, and module enchantments.</li>
 *   <li>Computes exact vanilla break duration using block hardness, tool destroy speed, Efficiency
 *       bonus ({@code level^2 + 1}), and correct/wrong tool divisor ({@code 30} vs {@code 100}).</li>
 *   <li>Generates drops via vanilla {@link LootParams} ({@link BlockState#getDrops}), respecting
 *       Fortune, Silk Touch, shears, datapacks, and Global Loot Modifiers, as well as vanilla
 *       {@code requiresCorrectToolForDrops} drop suppression.</li>
 * </ul>
 */
public final class SakuraStarbreakerHelper {

    public static final double BASE_ENERGY_PER_TICK_PER_SLOT = 10.0;

    private static final ResourceLocation MEK_ATOMIC_DISASSEMBLER =
            ResourceLocation.parse("mekanism:atomic_disassembler");
    private static final ResourceLocation MEK_MEKA_TOOL =
            ResourceLocation.parse("mekanism:meka_tool");

    private static volatile boolean mekanismReflectionInitialized = false;
    @Nullable
    private static Method mekGetEnergyContainerMethod = null;

    private SakuraStarbreakerHelper() {
    }

    /**
     * Checks whether an item is accepted in the Starbreaker's top-left tool slot.
     */
    public static boolean isValidTool(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        if (stack.has(DataComponents.TOOL)) {
            return true;
        }
        if (item instanceof DiggerItem
                || item instanceof ShearsItem
                || item instanceof SwordItem
                || item instanceof TieredItem) {
            return true;
        }
        if (stack.is(Tags.Items.TOOLS)) {
            return true;
        }
        if (stack.canPerformAction(ItemAbilities.PICKAXE_DIG)
                || stack.canPerformAction(ItemAbilities.AXE_DIG)
                || stack.canPerformAction(ItemAbilities.SHOVEL_DIG)
                || stack.canPerformAction(ItemAbilities.HOE_DIG)
                || stack.canPerformAction(ItemAbilities.SHEARS_DIG)
                || stack.canPerformAction(ItemAbilities.SWORD_DIG)) {
            return true;
        }
        if (isMekanismMultiTool(stack)) {
            return true;
        }
        // Fallback for custom modded multi-tools / drills / AIOTs that override getDestroySpeed
        ItemStack probe = createVirtualToolCopy(stack);
        return probe.getDestroySpeed(Blocks.STONE.defaultBlockState()) > 1.0F
                || probe.getDestroySpeed(Blocks.DIRT.defaultBlockState()) > 1.0F
                || probe.getDestroySpeed(Blocks.OAK_LOG.defaultBlockState()) > 1.0F
                || probe.getDestroySpeed(Blocks.OAK_LEAVES.defaultBlockState()) > 1.0F;
    }

    /**
     * Resolves a breakable {@link BlockState} from an input {@link ItemStack}.
     * Returns {@code null} if the item is not a {@link BlockItem} or if the block is unbreakable
     * ({@code destroyTime < 0}, e.g. Bedrock, Barrier, Command Block).
     */
    @Nullable
    public static BlockState resolveBreakableBlock(Level level, BlockPos pos, ItemStack inputStack) {
        if (inputStack == null || inputStack.isEmpty()) {
            return null;
        }
        if (!(inputStack.getItem() instanceof BlockItem blockItem)) {
            return null;
        }
        Block block = blockItem.getBlock();
        if (block == Blocks.AIR) {
            return null;
        }
        BlockState state = block.defaultBlockState();
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0.0F) {
            return null;
        }
        return state;
    }

    /**
     * Creates a throwaway defensive copy of the tool stack and virtually tops up FE / AE / Mekanism
     * energy buffers on the copy only, so unpowered electric tools (e.g. Atomic Disassembler,
     * Meka-Tool, drills) work at full capability without ever draining the real tool in the slot.
     */
    public static ItemStack createVirtualToolCopy(ItemStack rawTool) {
        if (rawTool == null || rawTool.isEmpty() || ModItems.isPlaceholder(rawTool)) {
            return ItemStack.EMPTY;
        }
        ItemStack copy = rawTool.copy();

        // 1. NeoForge FE energy capability (on copy only)
        try {
            IEnergyStorage fe = copy.getCapability(Capabilities.EnergyStorage.ITEM);
            if (fe != null && fe.canReceive() && fe.getEnergyStored() < fe.getMaxEnergyStored()) {
                fe.receiveEnergy(Integer.MAX_VALUE, false);
            }
        } catch (Throwable ignored) {
        }

        // 2. AE2 item power storage (on copy only)
        if (copy.getItem() instanceof IAEItemPowerStorage aeStorage) {
            try {
                double max = aeStorage.getAEMaxPower(copy);
                double cur = aeStorage.getAECurrentPower(copy);
                if (max > cur) {
                    aeStorage.injectAEPower(copy, max - cur, Actionable.MODULATE);
                }
            } catch (Throwable ignored) {
            }
        }

        // 3. Mekanism energy container (Atomic Disassembler, Meka-Tool, etc., on copy only)
        if (ModList.get().isLoaded("mekanism")) {
            tryTopUpMekanismEnergy(copy);
        }

        return copy;
    }

    /**
     * Evaluates tool suitability, destroy speed, and exact vanilla base break ticks for a block.
     */
    public static BreakPlan computeBreakPlan(Level level, BlockPos pos, BlockState state, ItemStack virtualTool) {
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0.0F) {
            return new BreakPlan(false, false, 0, 0.0F);
        }

        boolean correctTool = isCorrectToolForBlock(virtualTool, state);
        if (hardness == 0.0F) {
            return new BreakPlan(true, correctTool, 1, 1.0F);
        }

        float destroySpeed = computeEffectiveDestroySpeed(level, virtualTool, state);
        int divisor = correctTool ? 30 : 100;
        double progressPerTick = (double) destroySpeed / (double) hardness / (double) divisor;
        int baseTicks;
        if (progressPerTick >= 1.0D) {
            baseTicks = 1;
        } else if (progressPerTick <= 0.0D) {
            baseTicks = Integer.MAX_VALUE;
        } else {
            baseTicks = Math.max(1, (int) Math.ceil(1.0D / progressPerTick));
        }

        return new BreakPlan(true, correctTool, baseTicks, destroySpeed);
    }

    /**
     * Generates block drops using vanilla {@link LootParams} with the virtual tool copy.
     * Respects {@link BlockState#requiresCorrectToolForDrops()} and all enchantments / GLMs.
     */
    public static List<ItemStack> rollBlockDrops(
            ServerLevel serverLevel,
            BlockPos pos,
            BlockState state,
            ItemStack virtualTool,
            boolean correctTool
    ) {
        if (state.requiresCorrectToolForDrops() && !correctTool) {
            return List.of();
        }
        LootParams.Builder builder = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, virtualTool);
        List<ItemStack> rawDrops = state.getDrops(builder);
        if (rawDrops.isEmpty()) {
            return List.of();
        }
        List<ItemStack> cleaned = new ArrayList<>(rawDrops.size());
        for (ItemStack drop : rawDrops) {
            if (drop != null && !drop.isEmpty()) {
                cleaned.add(drop.copy());
            }
        }
        return cleaned;
    }

    public static boolean isCorrectToolForBlock(ItemStack virtualTool, BlockState state) {
        if (!state.requiresCorrectToolForDrops()) {
            return true;
        }
        if (virtualTool.isEmpty()) {
            return false;
        }
        try {
            if (virtualTool.isCorrectToolForDrops(state)) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        // Fallback for Mekanism Atomic Disassembler / Meka-Tool if mod check still requires player context
        if (isMekanismMultiTool(virtualTool)) {
            return true;
        }
        return false;
    }

    public static float computeEffectiveDestroySpeed(Level level, ItemStack virtualTool, BlockState state) {
        if (virtualTool.isEmpty()) {
            return 1.0F;
        }
        float speed = 1.0F;
        try {
            speed = virtualTool.getDestroySpeed(state);
        } catch (Throwable ignored) {
            speed = 1.0F;
        }

        // Fallback if Mekanism multi-tool returned <= 1.0F (e.g. unpowered or mode=OFF fallback)
        if (speed <= 1.0F) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(virtualTool.getItem());
            if (MEK_ATOMIC_DISASSEMBLER.equals(id)) {
                speed = 20.0F;
            } else if (MEK_MEKA_TOOL.equals(id)) {
                speed = 16.0F;
            }
        }

        if (speed <= 0.0F) {
            speed = 1.0F;
        }

        // Vanilla Efficiency bonus: when toolSpeed > 1.0F, add (level^2 + 1)
        if (speed > 1.0F) {
            int efficiencyLevel = getEfficiencyLevel(level, virtualTool);
            if (efficiencyLevel > 0) {
                speed += (float) (efficiencyLevel * efficiencyLevel + 1);
            }
        }

        return speed;
    }

    private static int getEfficiencyLevel(Level level, ItemStack tool) {
        if (tool.isEmpty()) {
            return 0;
        }
        try {
            HolderLookup.RegistryLookup<Enchantment> enchLookup =
                    level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            Optional<Holder.Reference<Enchantment>> effHolder = enchLookup.get(Enchantments.EFFICIENCY);
            if (effHolder.isPresent()) {
                return tool.getEnchantmentLevel(effHolder.get());
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static boolean isMekanismMultiTool(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return MEK_ATOMIC_DISASSEMBLER.equals(id) || MEK_MEKA_TOOL.equals(id);
    }

    private static void tryTopUpMekanismEnergy(ItemStack copy) {
        try {
            if (!mekanismReflectionInitialized) {
                synchronized (SakuraStarbreakerHelper.class) {
                    if (!mekanismReflectionInitialized) {
                        try {
                            Class<?> storageUtils = Class.forName("mekanism.common.util.StorageUtils");
                            mekGetEnergyContainerMethod = storageUtils.getMethod(
                                    "getEnergyContainer", ItemStack.class, int.class);
                        } catch (Throwable ignored) {
                            mekGetEnergyContainerMethod = null;
                        }
                        mekanismReflectionInitialized = true;
                    }
                }
            }
            if (mekGetEnergyContainerMethod == null) {
                return;
            }
            Object container = mekGetEnergyContainerMethod.invoke(null, copy, 0);
            if (container == null) {
                return;
            }
            Method getMax = container.getClass().getMethod("getMaxEnergy");
            Object maxEnergy = getMax.invoke(container);
            if (maxEnergy == null) {
                return;
            }
            for (Method m : container.getClass().getMethods()) {
                if (m.getName().equals("setEnergy") && m.getParameterCount() == 1) {
                    Class<?> paramType = m.getParameterTypes()[0];
                    if (paramType.isInstance(maxEnergy)
                            || (paramType == long.class && maxEnergy instanceof Long)) {
                        m.invoke(container, maxEnergy);
                        return;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public record BreakPlan(boolean breakable, boolean correctTool, int baseTicks, float effectiveSpeed) {
    }
}
