package com.loliprincessnina.sakuramemorial.menu;

import com.loliprincessnina.sakuramemorial.block.entity.SakuraMachineBlockEntity;
import com.loliprincessnina.sakuramemorial.machine.MachineUpgradeStats;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.mojang.datafixers.util.Pair;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

import java.util.Objects;

/**
 * Unified container menu for all 8 Sakura Memorial AE2 machines.
 * Slot ordering:
 * 0. Function slot (1, top-left above energy bar)
 * 1. Item input slots
 * 2. Catalyst slot (0 or 1)
 * 3. Item output slots
 * 4. Upgrade slots (1 AE Output Card + 4 general upgrades, vertical 1+4 column on right)
 * 5. Player main inventory (27) + hotbar (9)
 */
public class SakuraMachineMenu extends AbstractContainerMenu {

    private final SakuraMachineBlockEntity blockEntity;
    private final SakuraMachineType machineType;
    private final ContainerData data;

    private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final ResourceLocation[] ARMOR_EMPTY_ICONS = new ResourceLocation[]{
            InventoryMenu.EMPTY_ARMOR_SLOT_HELMET,
            InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
            InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS,
            InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS
    };

    private final int functionSlotIndex;
    private final int inputStartIndex;
    private final int inputEndIndex;
    private final int catalystEndIndex;
    private final int outputEndIndex;
    private final int upgradeStartIndex;
    private final int upgradeEndIndex;
    private final int batterySlotIndex;
    private final int equipmentStartIndex;
    private final int equipmentEndIndex;
    private final int playerInvStartIndex;
    private final int playerInvEndIndex;

    public SakuraMachineMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, resolveBlockEntity(playerInventory, extraData));
    }

    public SakuraMachineMenu(int containerId, Inventory playerInventory, SakuraMachineBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.data);
    }

    public SakuraMachineMenu(
            int containerId,
            Inventory playerInventory,
            SakuraMachineBlockEntity blockEntity,
            ContainerData data
    ) {
        super(ModMenus.getType(blockEntity.getMachineType()), containerId);
        this.blockEntity = blockEntity;
        this.machineType = blockEntity.getMachineType();
        this.data = data;

        // 0. Function Slot (top-left above energy bar)
        this.functionSlotIndex = this.slots.size();
        addSlot(new FunctionSlot(
                blockEntity,
                blockEntity.getFunctionSlot(),
                0,
                machineType.getFunctionSlotX() + 1,
                machineType.getFunctionSlotY() + 1,
                machineType
        ));

        // 1. Item Inputs (supports large stack sizes via Capacity Cards)
        this.inputStartIndex = this.slots.size();
        for (int i = 0; i < machineType.getItemInputCount(); i++) {
            int sx = machineType.getInputSlotX(i) + 1;
            int sy = machineType.getInputSlotY(i) + 1;
            if (machineType == SakuraMachineType.SAKURA_MIXER) {
                if (i == 0) {
                    addSlot(new MixerReagentSlot(blockEntity, blockEntity.getInputItems(), i, sx, sy));
                } else {
                    addSlot(new MixerBottleSlot(blockEntity, blockEntity.getInputItems(), i, sx, sy));
                }
            } else {
                addSlot(new LargeStackSlot(blockEntity, blockEntity.getInputItems(), i, sx, sy));
            }
        }
        this.inputEndIndex = this.slots.size();

        // 2. Catalyst Slot(s) (unconsumed, e.g. Germinator 4 vertical budding/sapling slots)
        for (int i = 0; i < machineType.getCatalystSlotCount(); i++) {
            addSlot(new LargeStackSlot(
                    blockEntity,
                    blockEntity.getCatalystItems(),
                    i,
                    machineType.getCatalystX() + 1,
                    machineType.getCatalystY() + i * 18 + 1
            ));
        }
        this.catalystEndIndex = this.slots.size();

        // 3. Item Outputs (extract-only for player placement)
        int outCols = Math.max(1, machineType.getItemOutputCols());
        for (int i = 0; i < machineType.getItemOutputCount(); i++) {
            int col = i % outCols;
            int row = i / outCols;
            addSlot(new OutputSlot(
                    blockEntity,
                    blockEntity.getOutputItems(),
                    i,
                    machineType.getOutputX() + col * 18 + 1,
                    machineType.getOutputY() + row * 18 + 1
            ));
        }
        this.outputEndIndex = this.slots.size();

        // 4. Upgrade Slots (1 + 4 vertical column on right side)
        this.upgradeStartIndex = this.slots.size();
        IItemHandler upgradeHandler = blockEntity.getUpgradeItems();
        int upgX = machineType.getUpgradeSlotX();
        for (int i = 0; i < SakuraMachineType.UPGRADE_SLOTS; i++) {
            addSlot(new MachineUpgradeSlot(
                    blockEntity,
                    upgradeHandler,
                    i,
                    upgX + 1,
                    machineType.getUpgradeSlotY(i) + 1,
                    machineType
            ));
        }
        this.upgradeEndIndex = this.slots.size();

        // 4a. Energy / Battery Discharge Slot (below energy bar on all energy-consuming machines)
        if (machineType.hasBatterySlot()) {
            this.batterySlotIndex = this.slots.size();
            addSlot(new BatterySlot(
                    blockEntity,
                    blockEntity.getBatterySlot(),
                    0,
                    machineType.getBatterySlotX() + 1,
                    machineType.getBatterySlotY() + 1
            ));
        } else {
            this.batterySlotIndex = -1;
        }

        // 4b. Player Armor (4 vertical right of energy bar) + Offhand (1 above energy bar) on Omni Galvanizer
        this.equipmentStartIndex = this.slots.size();
        if (machineType == SakuraMachineType.SAKURA_GALVANIZER) {
            for (int i = 0; i < 4; i++) {
                EquipmentSlot equipSlot = ARMOR_SLOTS[i];
                ResourceLocation emptyIcon = ARMOR_EMPTY_ICONS[i];
                int invIndex = 39 - i; // 39=Head, 38=Chest, 37=Legs, 36=Feet
                addSlot(new PlayerArmorSlot(playerInventory, playerInventory.player, equipSlot, emptyIcon, invIndex, 29 + 1, 18 + i * 18 + 1));
            }
            addSlot(new PlayerOffhandSlot(playerInventory, 40, 7 + 1, 18 + 1));
        }
        // 4c. Dreamweaver special slots: Slot 0 = Data Energistics Multiplication Card (above arrow),
        //     Slot 1 = AE2LT Lightning Collapse Matrix (below arrow)
        if (machineType == SakuraMachineType.SAKURA_DREAMWEAVER) {
            addSlot(new SlotItemHandler(blockEntity.getDreamweaverSpecialSlots(), 0,
                    machineType.getProgressX() + 1, machineType.getProgressY() - 21 + 1) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return SakuraMachineBlockEntity.isDreamweaverSpecialSlotValid(0, stack);
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }
            });
            addSlot(new SlotItemHandler(blockEntity.getDreamweaverSpecialSlots(), 1,
                    machineType.getProgressX() + 1, machineType.getProgressY() + 21 + 1) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return SakuraMachineBlockEntity.isDreamweaverSpecialSlotValid(1, stack);
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }
            });
        }
        this.equipmentEndIndex = this.slots.size();

        // 5. Player Inventory
        this.playerInvStartIndex = this.slots.size();
        int invX = machineType.getPlayerInvX();
        int invY = machineType.getPlayerInvY();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, invX + col * 18 + 1, invY + row * 18 + 1));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, invX + col * 18 + 1, invY + 58 + 1));
        }
        this.playerInvEndIndex = this.slots.size();

        addDataSlots(data);
    }

    private static SakuraMachineBlockEntity resolveBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        var pos = extraData.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof SakuraMachineBlockEntity be) {
            return be;
        }
        throw new IllegalStateException("Expected SakuraMachineBlockEntity at " + pos);
    }

    public SakuraMachineBlockEntity getBlockEntity() {
        return blockEntity;
    }

    public SakuraMachineType getMachineType() {
        return machineType;
    }

    public int getProgress() {
        return data.get(0);
    }

    public int getMaxProgress() {
        return data.get(1);
    }

    public long getStoredEnergy() {
        return unpackLong(2);
    }

    public long getMaxEnergy() {
        return Math.max(1L, unpackLong(6));
    }

    public boolean isGridPowered() {
        return data.get(10) != 0;
    }

    public boolean hasAeOutputCard() {
        return MachineUpgradeStats.isAeOutputCard(blockEntity.getUpgradeItems().getStackInSlot(MachineUpgradeStats.AE_OUTPUT_SLOT));
    }

    public int getFunctionSlotIndex() {
        return functionSlotIndex;
    }

    public int getBatterySlotIndex() {
        return batterySlotIndex;
    }

    public int getUpgradeStartIndex() {
        return upgradeStartIndex;
    }

    public int getUpgradeEndIndex() {
        return upgradeEndIndex;
    }

    public int getInputStartIndex() {
        return inputStartIndex;
    }

    public int getInputEndIndex() {
        return inputEndIndex;
    }

    public int getEquipmentStartIndex() {
        return equipmentStartIndex;
    }

    public int getEquipmentEndIndex() {
        return equipmentEndIndex;
    }

    public long getGeneratorAePerTick() {
        long lo = data.get(11) & 0xFFFFL;
        long hi = data.get(12) & 0xFFFFL;
        return lo | (hi << 16);
    }

    public int getGeneratorActiveParallel() {
        return data.get(13);
    }

    private long unpackLong(int startIndex) {
        long b0 = data.get(startIndex) & 0xFFFFL;
        long b1 = data.get(startIndex + 1) & 0xFFFFL;
        long b2 = data.get(startIndex + 2) & 0xFFFFL;
        long b3 = data.get(startIndex + 3) & 0xFFFFL;
        return b0 | (b1 << 16) | (b2 << 32) | (b3 << 48);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack slotStack = slot.getItem();
        ItemStack copy = slotStack.copy();

        if (index >= equipmentStartIndex && index < equipmentEndIndex) {
            // Equipment (Armor/Offhand) on Omni Galvanizer: shift-click chargeable items into charging slots, else player inventory
            boolean moved = false;
            if (SakuraMachineBlockEntity.isChargeableAndNotFull(slotStack)
                    && inputEndIndex > inputStartIndex) {
                moved = moveItemStackTo(slotStack, inputStartIndex, inputEndIndex, false);
            }
            if (!moved && !moveItemStackTo(slotStack, playerInvStartIndex, playerInvEndIndex, true)) {
                return ItemStack.EMPTY;
            }
        } else if (index < playerInvStartIndex) {
            // Machine slots -> on Omni Galvanizer, try equipping fully charged armor back into its empty armor slot first
            boolean moved = false;
            if (machineType == SakuraMachineType.SAKURA_GALVANIZER
                    && index >= inputStartIndex && index < inputEndIndex
                    && equipmentEndIndex > equipmentStartIndex) {
                EquipmentSlot eq = player.getEquipmentSlotForItem(slotStack);
                if (eq.isArmor()) {
                    int armorSlotIdx = equipmentStartIndex + (3 - eq.getIndex());
                    if (armorSlotIdx >= equipmentStartIndex && armorSlotIdx < equipmentStartIndex + 4
                            && !this.slots.get(armorSlotIdx).hasItem()) {
                        moved = moveItemStackTo(slotStack, armorSlotIdx, armorSlotIdx + 1, false);
                    }
                }
            }
            if (!moved && !moveItemStackTo(slotStack, playerInvStartIndex, playerInvEndIndex, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (machineType.isFunctionItemAllowed(slotStack)) {
                if (!moveItemStackTo(slotStack, functionSlotIndex, functionSlotIndex + 1, false)) {
                    if (!tryMoveIntoInputsOrCatalyst(slotStack)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (MachineUpgradeStats.isAeOutputCard(slotStack)) {
                if (!moveItemStackTo(slotStack, upgradeStartIndex, upgradeStartIndex + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (MachineUpgradeStats.isGeneralUpgradeCard(slotStack)) {
                if (!moveItemStackTo(slotStack, upgradeStartIndex + 1, upgradeEndIndex, false)) {
                    if (!tryMoveIntoInputsOrCatalyst(slotStack)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (machineType == SakuraMachineType.SAKURA_GALVANIZER) {
                boolean moved = false;
                if (SakuraMachineBlockEntity.isChargeableAndNotFull(slotStack)) {
                    moved = tryMoveIntoInputsOrCatalyst(slotStack);
                }
                if (!moved && equipmentEndIndex > equipmentStartIndex) {
                    EquipmentSlot eq = player.getEquipmentSlotForItem(slotStack);
                    if (eq.isArmor()) {
                        int armorSlotIdx = equipmentStartIndex + (3 - eq.getIndex());
                        if (armorSlotIdx >= equipmentStartIndex && armorSlotIdx < equipmentStartIndex + 4
                                && !this.slots.get(armorSlotIdx).hasItem()) {
                            moved = moveItemStackTo(slotStack, armorSlotIdx, armorSlotIdx + 1, false);
                        }
                    }
                }
                if (!moved && !tryMoveIntoInputsOrCatalyst(slotStack)) {
                    return ItemStack.EMPTY;
                }
            } else if (batterySlotIndex >= 0
                    && machineType != SakuraMachineType.SAKURA_GALVANIZER
                    && SakuraMachineBlockEntity.isBatterySlotAllowed(machineType, slotStack)) {
                if (!moveItemStackTo(slotStack, batterySlotIndex, batterySlotIndex + 1, false)) {
                    if (!tryMoveIntoInputsOrCatalyst(slotStack)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (!tryMoveIntoInputsOrCatalyst(slotStack)) {
                return ItemStack.EMPTY;
            }
        }

        if (slotStack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        return copy;
    }

    private boolean tryMoveIntoInputsOrCatalyst(ItemStack stack) {
        if (machineType == SakuraMachineType.SAKURA_MIXER) {
            if (blockEntity.isMixerBottleValidForSlot(stack)) {
                ItemStack remainder = blockEntity.insertMixerBottleBalanced(stack, false);
                if (remainder.getCount() < stack.getCount()) {
                    stack.setCount(remainder.getCount());
                    return true;
                }
            }
            if (blockEntity.isMixerReagentValidForSlot(stack)) {
                return moveItemStackTo(stack, inputStartIndex, inputStartIndex + 1, false);
            }
            return false;
        }
        if (inputEndIndex > inputStartIndex && moveItemStackTo(stack, inputStartIndex, inputEndIndex, false)) {
            if ((machineType == SakuraMachineType.SAKURA_CALCINER
                    || machineType == SakuraMachineType.SAKURA_DISINTEGRATOR
                    || machineType == SakuraMachineType.SAKURA_HARMONIZER
                    || machineType == SakuraMachineType.SAKURA_STARBREAKER)
                    && blockEntity.isAutoBalance()) {
                blockEntity.rebalanceCalcinerInputSlots();
            }
            return true;
        }
        if (catalystEndIndex > inputEndIndex && moveItemStackTo(stack, inputEndIndex, catalystEndIndex, false)) {
            if (machineType == SakuraMachineType.SAKURA_GERMINATOR && blockEntity.isAutoBalance()) {
                blockEntity.rebalanceGerminatorCatalystSlots();
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(
                ContainerLevelAccess.create(Objects.requireNonNull(blockEntity.getLevel()), blockEntity.getBlockPos()),
                player,
                machineType.getBlock()
        );
    }

    private static class FunctionSlot extends SlotItemHandler {
        private final SakuraMachineBlockEntity blockEntity;
        private final SakuraMachineType machineType;

        FunctionSlot(SakuraMachineBlockEntity blockEntity, IItemHandler itemHandler, int index, int xPosition, int yPosition, SakuraMachineType machineType) {
            super(itemHandler, index, xPosition, yPosition);
            this.blockEntity = blockEntity;
            this.machineType = machineType;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return machineType.isFunctionItemAllowed(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            blockEntity.onMenuSlotChanged(true, false);
        }
    }

    private static class LargeStackSlot extends SlotItemHandler {
        private final SakuraMachineBlockEntity blockEntity;

        LargeStackSlot(SakuraMachineBlockEntity blockEntity, IItemHandler itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition);
            this.blockEntity = blockEntity;
        }

        @Override
        public int getMaxStackSize() {
            return getItemHandler().getSlotLimit(getSlotIndex());
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            if (com.loliprincessnina.sakuramemorial.item.ModItems.isPlaceholder(stack) || stack.getMaxStackSize() == 1) {
                return 1;
            }
            return getMaxStackSize();
        }

        @Override
        public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
            super.setByPlayer(newStack, oldStack);
            if (blockEntity.isAutoBalance()
                    && !newStack.isEmpty()
                    && !com.loliprincessnina.sakuramemorial.item.ModItems.isPlaceholder(newStack)
                    && (oldStack.isEmpty() || newStack.getCount() > oldStack.getCount())) {
                if (getItemHandler() == blockEntity.getInputItems()
                        && (blockEntity.getMachineType() == SakuraMachineType.SAKURA_CALCINER
                                || blockEntity.getMachineType() == SakuraMachineType.SAKURA_DISINTEGRATOR
                                || blockEntity.getMachineType() == SakuraMachineType.SAKURA_HARMONIZER
                                || blockEntity.getMachineType() == SakuraMachineType.SAKURA_STARBREAKER)) {
                    blockEntity.rebalanceCalcinerInputSlots();
                } else if (getItemHandler() == blockEntity.getCatalystItems()
                        && blockEntity.getMachineType() == SakuraMachineType.SAKURA_GERMINATOR) {
                    blockEntity.rebalanceGerminatorCatalystSlots();
                }
            }
        }

        @Override
        public void setChanged() {
            super.setChanged();
            blockEntity.onMenuSlotChanged(false, false);
        }
    }

    private static class MixerReagentSlot extends LargeStackSlot {
        private final SakuraMachineBlockEntity mixerBe;

        MixerReagentSlot(SakuraMachineBlockEntity blockEntity, IItemHandler itemHandler, int index, int xPosition, int yPosition) {
            super(blockEntity, itemHandler, index, xPosition, yPosition);
            this.mixerBe = blockEntity;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return com.loliprincessnina.sakuramemorial.item.ModItems.isPlaceholder(stack) || mixerBe.isMixerReagentValidForSlot(stack);
        }
    }

    private static class MixerBottleSlot extends LargeStackSlot {
        private final SakuraMachineBlockEntity mixerBe;

        MixerBottleSlot(SakuraMachineBlockEntity blockEntity, IItemHandler itemHandler, int index, int xPosition, int yPosition) {
            super(blockEntity, itemHandler, index, xPosition, yPosition);
            this.mixerBe = blockEntity;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return com.loliprincessnina.sakuramemorial.item.ModItems.isPlaceholder(stack) || mixerBe.isMixerBottleValidForSlot(stack);
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            if (com.loliprincessnina.sakuramemorial.item.ModItems.isPlaceholder(stack)) {
                return 1;
            }
            return mixerBe.getMixerBottleStackLimit(stack);
        }

        @Override
        public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
            super.setByPlayer(newStack, oldStack);
            if (mixerBe.isAutoBalance()
                    && !newStack.isEmpty()
                    && !com.loliprincessnina.sakuramemorial.item.ModItems.isPlaceholder(newStack)
                    && (oldStack.isEmpty() || newStack.getCount() > oldStack.getCount())) {
                mixerBe.rebalanceMixerBottleSlots();
            }
        }
    }

    private static class OutputSlot extends LargeStackSlot {
        private final SakuraMachineBlockEntity outBe;

        OutputSlot(SakuraMachineBlockEntity blockEntity, IItemHandler itemHandler, int index, int xPosition, int yPosition) {
            super(blockEntity, itemHandler, index, xPosition, yPosition);
            this.outBe = blockEntity;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return com.loliprincessnina.sakuramemorial.item.ModItems.isPlaceholder(stack);
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            if (com.loliprincessnina.sakuramemorial.item.ModItems.isPlaceholder(stack)) {
                return 1;
            }
            if (outBe.getMachineType() == SakuraMachineType.SAKURA_MIXER) {
                return outBe.getMixerBottleStackLimit(stack);
            }
            return super.getMaxStackSize(stack);
        }
    }

    private static class MachineUpgradeSlot extends SlotItemHandler {
        private final SakuraMachineBlockEntity blockEntity;
        private final SakuraMachineType machineType;
        private final int slotIndex;

        MachineUpgradeSlot(SakuraMachineBlockEntity blockEntity, IItemHandler itemHandler, int index, int xPosition, int yPosition, SakuraMachineType machineType) {
            super(itemHandler, index, xPosition, yPosition);
            this.blockEntity = blockEntity;
            this.machineType = machineType;
            this.slotIndex = index;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return machineType.isUpgradeAllowedForSlot(slotIndex, stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            blockEntity.onMenuSlotChanged(false, true);
        }
    }

    private static class PlayerArmorSlot extends Slot {
        private final Player owner;
        private final EquipmentSlot equipmentSlot;
        private final ResourceLocation emptyIcon;

        PlayerArmorSlot(Inventory playerInv, Player owner, EquipmentSlot equipmentSlot, ResourceLocation emptyIcon, int slot, int x, int y) {
            super(playerInv, slot, x, y);
            this.owner = owner;
            this.equipmentSlot = equipmentSlot;
            this.emptyIcon = emptyIcon;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.canEquip(equipmentSlot, owner);
        }

        @Override
        public boolean mayPickup(Player player) {
            ItemStack stack = getItem();
            return (stack.isEmpty() || player.isCreative() || !EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE))
                    && super.mayPickup(player);
        }

        @Override
        public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
            return Pair.of(InventoryMenu.BLOCK_ATLAS, emptyIcon);
        }
    }

    private static class PlayerOffhandSlot extends Slot {
        PlayerOffhandSlot(Inventory playerInv, int slot, int x, int y) {
            super(playerInv, slot, x, y);
        }

        @Override
        public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
            return Pair.of(InventoryMenu.BLOCK_ATLAS, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD);
        }
    }

    private static class BatterySlot extends SlotItemHandler {
        private final SakuraMachineBlockEntity be;

        BatterySlot(SakuraMachineBlockEntity be, IItemHandler handler, int index, int x, int y) {
            super(handler, index, x, y);
            this.be = be;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return SakuraMachineBlockEntity.isBatterySlotAllowed(be.getMachineType(), stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return 1;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            be.setChanged();
        }
    }

    public boolean isInputOrOutputSlot(Slot slot) {
        int idx = slot.index;
        return (idx >= inputStartIndex && idx < inputEndIndex)
                || (idx >= catalystEndIndex && idx < outputEndIndex);
    }
}
