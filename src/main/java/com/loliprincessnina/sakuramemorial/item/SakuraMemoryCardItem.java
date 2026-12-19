package com.loliprincessnina.sakuramemorial.item;

import com.loliprincessnina.sakuramemorial.block.entity.SakuraMachineBlockEntity;
import com.loliprincessnina.sakuramemorial.client.ClientScreenOpener;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.network.ApplyMemoryCardPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Sakura Memory Card (繁櫻幻憶卡) — Mod-specific advanced configuration card.
 * - Shift + Right-Click air: opens configuration GUI (sync checkboxes + chain toggle + 1..1024 slider/input).
 * - Shift + Right-Click machine: saves machine config into the card.
 * - Right-Click machine: applies selected config items to that machine (or BFS chain if chain toggle is enabled).
 * - Ctrl + Right-Click machine: forces BFS chain paste across adjacent identical machines in loaded chunks.
 */
public class SakuraMemoryCardItem extends Item {

    public SakuraMemoryCardItem() {
        super(SakuraNameStyle.MEMORY_CARD.applyTo(new Properties().stacksTo(1)));
    }

    @Override
    public Component getName(ItemStack stack) {
        return SakuraNameStyle.MEMORY_CARD.apply(super.getName(stack));
    }

    public static SakuraMemoryCardData getData(ItemStack stack) {
        SakuraMemoryCardData data = stack.get(ModDataComponents.MEMORY_CARD_DATA.get());
        return data != null ? data : SakuraMemoryCardData.DEFAULT;
    }

    public static void setData(ItemStack stack, SakuraMemoryCardData data) {
        stack.set(ModDataComponents.MEMORY_CARD_DATA.get(), data);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (level.isClientSide) {
                ClientScreenOpener.openMemoryCardScreen(hand, getData(stack));
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return super.use(level, player, hand);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof SakuraMachineBlockEntity machine)) {
            return InteractionResult.PASS;
        }

        if (player.isShiftKeyDown()) {
            // Save target machine configuration into card
            if (!level.isClientSide) {
                CompoundTag configTag = machine.exportMemoryCardConfig(level.registryAccess());
                ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(machine.getBlockState().getBlock());
                SakuraMemoryCardData updated = getData(stack).withSavedConfig(blockId.toString(), configTag);
                setData(stack, updated);
                player.displayClientMessage(
                        Component.translatable(
                                "message.sakuramemorial.memory_card.saved",
                                machine.getMachineType().getDisplayName()
                        ).withStyle(ChatFormatting.LIGHT_PURPLE),
                        true
                );
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.2F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // Paste (single or chain): client detects Ctrl key and sends C2S ApplyMemoryCardPayload
        if (level.isClientSide) {
            boolean forceChain = ClientScreenOpener.isControlDown();
            PacketDistributor.sendToServer(new ApplyMemoryCardPayload(
                    pos,
                    context.getHand() == InteractionHand.MAIN_HAND,
                    forceChain
            ));
            return InteractionResult.SUCCESS;
        }
        // Consume on server so the machine GUI does not open; ApplyMemoryCardPayload executes the paste.
        return InteractionResult.CONSUME;
    }

    /**
     * Executes single or BFS chain paste on the server.
     * Strictly restricts BFS traversal to already-loaded chunks so no unloaded chunks are ever forced to load.
     */
    public static void applyToMachine(
            ServerLevel level,
            ServerPlayer player,
            BlockPos originPos,
            ItemStack stack,
            boolean forceChain
    ) {
        SakuraMemoryCardData data = getData(stack);
        if (!data.hasConfig()) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.memory_card.no_config")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }
        if (!data.hasAnySyncOption()) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.memory_card.no_sync_option")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }
        if (!isLoadedChunkPos(level, originPos)) {
            return;
        }
        BlockEntity originBe = level.getBlockEntity(originPos);
        if (!(originBe instanceof SakuraMachineBlockEntity originMachine)) {
            return;
        }

        CompoundTag configTag = data.configTag();
        var registries = level.registryAccess();
        boolean doChain = forceChain || data.chainEnabled();

        if (!doChain) {
            originMachine.applyMemoryCardConfig(
                    configTag,
                    data.syncIo(),
                    data.syncWhitelist(),
                    data.syncRedstone(),
                    data.syncAutoBalance(),
                    registries
            );
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.memory_card.applied_single")
                            .withStyle(ChatFormatting.GREEN),
                    true
            );
            level.playSound(null, originPos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7F, 1.25F);
            return;
        }

        // BFS chain paste across adjacent identical machines strictly within loaded chunks
        SakuraMachineType targetType = originMachine.getMachineType();
        int maxTargets = Mth.clamp(data.chainLimit(), SakuraMemoryCardData.MIN_CHAIN_LIMIT, SakuraMemoryCardData.MAX_CHAIN_LIMIT);

        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        BlockPos start = originPos.immutable();
        queue.add(start);
        visited.add(start);

        int appliedCount = 0;
        while (!queue.isEmpty() && appliedCount < maxTargets) {
            BlockPos current = queue.poll();
            if (!isLoadedChunkPos(level, current)) {
                continue;
            }
            BlockEntity currentBe = level.getBlockEntity(current);
            if (!(currentBe instanceof SakuraMachineBlockEntity currentMachine)
                    || currentMachine.getMachineType() != targetType) {
                continue;
            }

            currentMachine.applyMemoryCardConfig(
                    configTag,
                    data.syncIo(),
                    data.syncWhitelist(),
                    data.syncRedstone(),
                    data.syncAutoBalance(),
                    registries
            );
            appliedCount++;

            if (appliedCount >= maxTargets) {
                break;
            }

            for (Direction dir : Direction.values()) {
                BlockPos next = current.relative(dir);
                if (!visited.add(next)) {
                    continue;
                }
                if (!isLoadedChunkPos(level, next)) {
                    continue;
                }
                BlockEntity nextBe = level.getBlockEntity(next);
                if (nextBe instanceof SakuraMachineBlockEntity nextMachine
                        && nextMachine.getMachineType() == targetType) {
                    queue.add(next);
                }
            }
        }

        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.memory_card.applied_chain", appliedCount)
                        .withStyle(ChatFormatting.AQUA),
                true
        );
        level.playSound(null, originPos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.85F, 1.35F);
    }

    /**
     * Checks world bounds and chunk loaded state without ever triggering chunk loading.
     */
    private static boolean isLoadedChunkPos(ServerLevel level, BlockPos pos) {
        return level.isInWorldBounds(pos)
                && level.getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        SakuraMemoryCardData data = getData(stack);

        if (data.hasConfig()) {
            Component machineName = resolveSourceMachineName(data.sourceMachineId());
            tooltip.add(Component.translatable("tooltip.sakuramemorial.memory_card.stored", machineName)
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        } else {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.memory_card.empty")
                    .withStyle(ChatFormatting.GRAY));
        }

        // Active sync options summary
        List<Component> activeOpts = new ArrayList<>();
        if (data.syncIo()) {
            activeOpts.add(Component.translatable("gui.sakuramemorial.memory_card.sync_io"));
        }
        if (data.syncWhitelist()) {
            activeOpts.add(Component.translatable("gui.sakuramemorial.memory_card.sync_whitelist"));
        }
        if (data.syncRedstone()) {
            activeOpts.add(Component.translatable("gui.sakuramemorial.memory_card.sync_redstone"));
        }
        if (data.syncAutoBalance()) {
            activeOpts.add(Component.translatable("gui.sakuramemorial.memory_card.sync_auto_balance"));
        }
        MutableComponent optsLine = Component.empty();
        if (activeOpts.isEmpty()) {
            optsLine.append(Component.translatable("gui.sakuramemorial.jade.none").withStyle(ChatFormatting.RED));
        } else {
            for (int i = 0; i < activeOpts.size(); i++) {
                if (i > 0) {
                    optsLine.append(Component.literal(", ").withStyle(ChatFormatting.DARK_GRAY));
                }
                optsLine.append(activeOpts.get(i).copy().withStyle(ChatFormatting.AQUA));
            }
        }
        tooltip.add(Component.translatable("tooltip.sakuramemorial.memory_card.sync_items", optsLine)
                .withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.translatable(
                "tooltip.sakuramemorial.memory_card.chain_status",
                Component.translatable(data.chainEnabled()
                                ? "tooltip.sakuramemorial.common.on"
                                : "tooltip.sakuramemorial.common.off")
                        .withStyle(data.chainEnabled() ? ChatFormatting.GREEN : ChatFormatting.GRAY),
                data.chainLimit()
        ).withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.translatable("tooltip.sakuramemorial.memory_card.hint_gui")
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.sakuramemorial.memory_card.hint_use")
                .withStyle(ChatFormatting.DARK_GRAY));
    }

    public static Component resolveSourceMachineName(String sourceMachineId) {
        if (sourceMachineId != null && !sourceMachineId.isEmpty()) {
            ResourceLocation id = ResourceLocation.tryParse(sourceMachineId);
            if (id != null && BuiltInRegistries.BLOCK.containsKey(id)) {
                Block block = BuiltInRegistries.BLOCK.get(id);
                return block.getName();
            }
        }
        return Component.translatable("gui.sakuramemorial.jade.none");
    }
}
