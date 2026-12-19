package com.loliprincessnina.sakuramemorial.item.cell;

import appeng.api.storage.StorageCells;
import appeng.items.storage.BasicStorageCell;
import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.ae2.key.SakuraMemorialKeyType;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Dedicated ME Storage Cell (1k ~ 256M) that exclusively whitelists all
 * {@link SakuraMemorialKeyType} AE keys (including any added in future updates).
 */
public class SakuraMemorialStorageCellItem extends BasicStorageCell {

    private final SakuraStorageTier tier;

    public SakuraMemorialStorageCellItem(SakuraStorageTier tier, Properties properties) {
        super(
                properties.stacksTo(1),
                tier.idleDrain(),
                tier.kilobytes(),
                tier.bytesPerType(),
                SakuraStorageTier.TOTAL_TYPES,
                SakuraMemorialKeyType.INSTANCE
        );
        this.tier = tier;
    }

    public SakuraStorageTier getTier() {
        return tier;
    }

    @Override
    public Component getName(ItemStack stack) {
        return com.loliprincessnina.sakuramemorial.item.SakuraNameStyle.forStorageTier(tier).apply(super.getName(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag advancedTooltips) {
        super.appendHoverText(stack, context, lines, advancedTooltips);
        lines.add(Component.translatable("tooltip." + SakuraMemorial.MOD_ID + ".storage_cell.whitelist")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && disassembleCell(stack, level, player)) {
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && player.isShiftKeyDown() && disassembleCell(stack, context.getLevel(), player)) {
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
        }
        return InteractionResult.PASS;
    }

    private boolean disassembleCell(ItemStack stack, Level level, Player player) {
        if (level.isClientSide()) {
            return true;
        }
        var inv = StorageCells.getCellInventory(stack, null);
        if (inv == null || !inv.getAvailableStacks().isEmpty()) {
            return false;
        }
        Inventory playerInv = player.getInventory();
        if (playerInv.getSelected() != stack) {
            return false;
        }
        playerInv.setItem(playerInv.selected, ItemStack.EMPTY);
        ItemStack component = new ItemStack(ModItems.STORAGE_COMPONENTS.get(tier).get());
        ItemStack housing = new ItemStack(ModItems.SAKURA_MEMORIAL_CELL_HOUSING.get());
        playerInv.placeItemBackInInventory(component);
        for (ItemStack upgrade : getUpgrades(stack)) {
            if (!upgrade.isEmpty()) {
                playerInv.placeItemBackInInventory(upgrade);
            }
        }
        playerInv.placeItemBackInInventory(housing);
        return true;
    }
}
