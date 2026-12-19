package com.loliprincessnina.sakuramemorial.item;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.implementations.items.IAEItemPowerStorage;
import com.loliprincessnina.sakuramemorial.block.BuddingSakuraCrystalBlock;
import com.loliprincessnina.sakuramemorial.recipe.CrystalGrowthRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * AE-powered Memorial Staff (幻憶手杖):
 * - Max energy: 640,000 AE (64 uses at 10,000 AE per harvest)
 * - Starts at 0 AE when crafted; never takes vanilla durability damage or breaks.
 * - Right-click harvests budding blocks (vanilla, AE2, Sakura Memorial, cross-mod),
 *   Bedrock, and AE2LT Firmament Conversion Core directly into inventory.
 */
public class MemorialStaffItem extends Item implements IAEItemPowerStorage {

    public static final double MAX_POWER = 640_000.0;
    public static final double USE_COST = 10_000.0;
    private static final double CHARGE_RATE = 8_000.0;

    private static final ResourceLocation FIRMAMENT_CORE_ID =
            ResourceLocation.fromNamespaceAndPath("ae2lt", "firmament_conversion_core");
    private static final java.util.Set<ResourceLocation> UNBREAKABLE_MACHINE_IDS = java.util.Set.of(
            FIRMAMENT_CORE_ID,
            ResourceLocation.fromNamespaceAndPath("evilcraft", "environmental_accumulator"),
            ResourceLocation.fromNamespaceAndPath("malum", "void_conduit"),
            ResourceLocation.fromNamespaceAndPath("malum", "weeping_well_center"),
            ResourceLocation.fromNamespaceAndPath("apotheosis", "boss_spawner")
    );

    public MemorialStaffItem() {
        super(SakuraNameStyle.MEMORIAL_STAFF.applyTo(new Properties().stacksTo(1).fireResistant()));
    }

    @Override
    public Component getName(ItemStack stack) {
        return SakuraNameStyle.MEMORIAL_STAFF.apply(super.getName(stack));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (player == null) {
            return InteractionResult.PASS;
        }

        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        if (!isHarvestableTarget(block)) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        boolean creative = player.getAbilities().instabuild;
        if (!creative) {
            double stored = getAECurrentPower(stack);
            if (stored + 1e-6 < USE_COST) {
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.memorial_staff.no_energy")
                                .withStyle(ChatFormatting.RED),
                        true
                );
                return InteractionResult.FAIL;
            }
        }

        Item dropItem = block.asItem();
        if (dropItem == Items.AIR) {
            return InteractionResult.PASS;
        }

        ItemStack dropStack = new ItemStack(dropItem, 1);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity != null) {
            blockEntity.saveToItem(dropStack, level.registryAccess());
            level.removeBlockEntity(pos);
        }

        // Remove block without triggering normal block drops
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);

        if (!player.getInventory().add(dropStack)) {
            player.drop(dropStack, false);
        }

        if (!creative) {
            extractAEPower(stack, USE_COST, Actionable.MODULATE);
        }

        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.15F);
        return InteractionResult.CONSUME;
    }

    public static boolean isHarvestableTarget(Block block) {
        if (block == Blocks.BEDROCK
                || block == Blocks.REINFORCED_DEEPSLATE
                || block == Blocks.END_PORTAL_FRAME
                || block == Blocks.SPAWNER
                || block == Blocks.TRIAL_SPAWNER
                || block == Blocks.VAULT
                || block == Blocks.BUDDING_AMETHYST
                || block instanceof BuddingSakuraCrystalBlock) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        if (UNBREAKABLE_MACHINE_IDS.contains(id)) {
            return true;
        }
        if (CrystalGrowthRegistry.isBuddingBlock(id)) {
            return true;
        }
        String path = id.getPath();
        return path.contains("budding") || path.contains("mother_rock") || path.contains("parent_rock");
    }

    // ==================== IAEItemPowerStorage ====================

    @Override
    public double injectAEPower(ItemStack stack, double amount, Actionable mode) {
        if (amount <= 0) {
            return 0;
        }
        double current = getAECurrentPower(stack);
        double max = getAEMaxPower(stack);
        double accepted = Math.min(amount, max - current);
        if (accepted > 0 && mode == Actionable.MODULATE) {
            setAECurrentPower(stack, current + accepted);
        }
        return amount - accepted;
    }

    @Override
    public double extractAEPower(ItemStack stack, double amount, Actionable mode) {
        if (amount <= 0) {
            return 0;
        }
        double current = getAECurrentPower(stack);
        double extracted = Math.min(amount, current);
        if (extracted > 0 && mode == Actionable.MODULATE) {
            setAECurrentPower(stack, Math.max(0.0, current - extracted));
        }
        return extracted;
    }

    @Override
    public double getAEMaxPower(ItemStack stack) {
        return MAX_POWER;
    }

    @Override
    public double getAECurrentPower(ItemStack stack) {
        Double val = stack.get(ModDataComponents.STORED_ENERGY.get());
        return val != null ? Mth.clamp(val, 0.0, MAX_POWER) : 0.0;
    }

    private static void setAECurrentPower(ItemStack stack, double power) {
        stack.set(ModDataComponents.STORED_ENERGY.get(), Mth.clamp(power, 0.0, MAX_POWER));
    }

    @Override
    public AccessRestriction getPowerFlow(ItemStack stack) {
        return AccessRestriction.READ_WRITE;
    }

    @Override
    public double getChargeRate(ItemStack stack) {
        return CHARGE_RATE;
    }

    // ==================== Energy Bar & Tooltip ====================

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        double ratio = getAECurrentPower(stack) / getAEMaxPower(stack);
        return Mth.clamp((int) Math.round(ratio * 13.0), 0, 13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFF8CC4; // Sakura pink energy bar
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        NumberFormat fmt = NumberFormat.getIntegerInstance(Locale.ROOT);
        long cur = Math.round(getAECurrentPower(stack));
        long max = Math.round(getAEMaxPower(stack));
        tooltip.add(Component.translatable(
                "tooltip.sakuramemorial.memorial_staff.energy",
                fmt.format(cur), fmt.format(max)
        ).withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.sakuramemorial.memorial_staff.desc")
                .withStyle(ChatFormatting.GRAY));
    }
}
