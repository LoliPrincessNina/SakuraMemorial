package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.SakuraMachineBlockEntity;
import com.sakurarina.sakuramemorial.menu.SakuraMachineMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Server-side JEI '+' recipe transfer handler for all {@link SakuraMachineMenu} screens
 * (including the 9×9 Sakura Fabricator). Pulls matching ingredients from player inventory
 * into exact machine input slots and optionally places a matching module into the empty Function Slot.
 */
public record TransferSakuraMachineRecipePayload(
        int containerId,
        List<SlotRequirement> requirements,
        List<ItemStack> optionalFunctionCandidates,
        boolean maxTransfer
) implements CustomPacketPayload {

    public record SlotRequirement(int inputSlotIndex, List<ItemStack> candidates, int countPerCraft) {
    }

    public static final Type<TransferSakuraMachineRecipePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "transfer_sakura_machine_recipe")
    );

    private static final int MAX_SLOTS = 96;
    private static final int MAX_CANDIDATES_PER_SLOT = 32;

    public static final StreamCodec<RegistryFriendlyByteBuf, TransferSakuraMachineRecipePayload> STREAM_CODEC =
            StreamCodec.of(TransferSakuraMachineRecipePayload::encode, TransferSakuraMachineRecipePayload::decode);

    private static void encode(RegistryFriendlyByteBuf buf, TransferSakuraMachineRecipePayload msg) {
        buf.writeVarInt(msg.containerId);
        int reqCount = Math.min(MAX_SLOTS, msg.requirements.size());
        buf.writeVarInt(reqCount);
        for (int i = 0; i < reqCount; i++) {
            SlotRequirement req = msg.requirements.get(i);
            buf.writeVarInt(req.inputSlotIndex);
            buf.writeVarInt(Math.max(1, req.countPerCraft));
            int candCount = Math.min(MAX_CANDIDATES_PER_SLOT, req.candidates.size());
            buf.writeVarInt(candCount);
            for (int c = 0; c < candCount; c++) {
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, req.candidates.get(c));
            }
        }
        int fnCount = Math.min(MAX_CANDIDATES_PER_SLOT, msg.optionalFunctionCandidates.size());
        buf.writeVarInt(fnCount);
        for (int i = 0; i < fnCount; i++) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, msg.optionalFunctionCandidates.get(i));
        }
        buf.writeBoolean(msg.maxTransfer);
    }

    private static TransferSakuraMachineRecipePayload decode(RegistryFriendlyByteBuf buf) {
        int cid = buf.readVarInt();
        int reqCount = Math.min(MAX_SLOTS, Math.max(0, buf.readVarInt()));
        List<SlotRequirement> reqs = new ArrayList<>(reqCount);
        for (int i = 0; i < reqCount; i++) {
            int slotIdx = buf.readVarInt();
            int countPerCraft = Math.max(1, buf.readVarInt());
            int candCount = Math.min(MAX_CANDIDATES_PER_SLOT, Math.max(0, buf.readVarInt()));
            List<ItemStack> cands = new ArrayList<>(candCount);
            for (int c = 0; c < candCount; c++) {
                ItemStack st = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
                if (!st.isEmpty()) {
                    cands.add(st);
                }
            }
            reqs.add(new SlotRequirement(slotIdx, cands, countPerCraft));
        }
        int fnCount = Math.min(MAX_CANDIDATES_PER_SLOT, Math.max(0, buf.readVarInt()));
        List<ItemStack> fnCands = new ArrayList<>(fnCount);
        for (int i = 0; i < fnCount; i++) {
            ItemStack st = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
            if (!st.isEmpty()) {
                fnCands.add(st);
            }
        }
        boolean max = buf.readBoolean();
        return new TransferSakuraMachineRecipePayload(cid, reqs, fnCands, max);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TransferSakuraMachineRecipePayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!(player.containerMenu instanceof SakuraMachineMenu menu) || menu.containerId != msg.containerId) {
                return;
            }
            SakuraMachineBlockEntity be = menu.getBlockEntity();
            if (be == null || be.isRemoved()) {
                return;
            }

            Inventory playerInv = player.getInventory();

            // 1. Optional: insert matching module into empty Function Slot if available in player inventory
            if (!msg.optionalFunctionCandidates.isEmpty()
                    && be.getMachineType().hasFunctionSlot()
                    && be.getFunctionSlot().getStackInSlot(0).isEmpty()) {
                for (int i = 0; i < playerInv.items.size(); i++) {
                    ItemStack pStack = playerInv.items.get(i);
                    if (pStack.isEmpty()) continue;
                    if (matchesAny(pStack, msg.optionalFunctionCandidates)
                            && be.getMachineType().isFunctionItemAllowed(pStack)) {
                        ItemStack single = pStack.copyWithCount(1);
                        ItemStack rem = be.getFunctionSlot().insertItem(0, single, false);
                        if (rem.isEmpty()) {
                            pStack.shrink(1);
                            break;
                        }
                    }
                }
            }

            // 2. Insert recipe item inputs into exact target machine slots
            IItemHandler inputHandler = be.getInputItems();
            int maxInputSlots = Math.min(be.getMachineType().getItemInputCount(), inputHandler.getSlots());
            int batches = msg.maxTransfer ? computeMaxBatches(playerInv, inputHandler, maxInputSlots, msg.requirements) : 1;
            if (batches <= 0) {
                batches = 1;
            }

            boolean movedAny = false;
            for (SlotRequirement req : msg.requirements) {
                int slotIdx = req.inputSlotIndex;
                if (slotIdx < 0 || slotIdx >= maxInputSlots || req.candidates.isEmpty()) {
                    continue;
                }
                int slotLimit = inputHandler.getSlotLimit(slotIdx);
                long wantLong = (long) Math.max(1, req.countPerCraft) * batches;
                int remaining = (int) Math.min(slotLimit, wantLong);

                for (int pIdx = 0; pIdx < playerInv.items.size() && remaining > 0; pIdx++) {
                    ItemStack pStack = playerInv.items.get(pIdx);
                    if (pStack.isEmpty() || !matchesAny(pStack, req.candidates)) {
                        continue;
                    }
                    int take = Math.min(remaining, pStack.getCount());
                    ItemStack toInsert = pStack.copyWithCount(take);
                    ItemStack leftover = inputHandler.insertItem(slotIdx, toInsert, false);
                    int inserted = take - leftover.getCount();
                    if (inserted > 0) {
                        pStack.shrink(inserted);
                        remaining -= inserted;
                        movedAny = true;
                    }
                }
            }

            if (movedAny) {
                playerInv.setChanged();
                be.setChanged();
                menu.broadcastChanges();
            }
        });
    }

    private static int computeMaxBatches(
            Inventory playerInv,
            IItemHandler inputHandler,
            int maxInputSlots,
            List<SlotRequirement> requirements
    ) {
        if (requirements.isEmpty()) {
            return 1;
        }
        int maxBatches = 64;
        // Count how many copies of each candidate group exist in player inventory
        for (SlotRequirement req : requirements) {
            if (req.inputSlotIndex < 0 || req.inputSlotIndex >= maxInputSlots || req.candidates.isEmpty()) {
                continue;
            }
            int limit = Math.max(1, inputHandler.getSlotLimit(req.inputSlotIndex));
            int existing = inputHandler.getStackInSlot(req.inputSlotIndex).getCount();
            int freeSpace = Math.max(0, limit - existing);
            int avail = 0;
            for (ItemStack pStack : playerInv.items) {
                if (!pStack.isEmpty() && matchesAny(pStack, req.candidates)) {
                    avail += pStack.getCount();
                }
            }
            int perCraft = Math.max(1, req.countPerCraft);
            int possible = Math.min(freeSpace, avail) / perCraft;
            maxBatches = Math.min(maxBatches, Math.max(1, possible));
        }
        return Math.max(1, maxBatches);
    }

    private static boolean matchesAny(ItemStack stack, List<ItemStack> candidates) {
        for (ItemStack cand : candidates) {
            if (ItemStack.isSameItemSameComponents(stack, cand)) {
                return true;
            }
            // Fallback for tag-matched items whose component patch is empty on the prototype
            if (cand.getComponentsPatch().isEmpty() && stack.is(cand.getItem())) {
                return true;
            }
        }
        return false;
    }
}
