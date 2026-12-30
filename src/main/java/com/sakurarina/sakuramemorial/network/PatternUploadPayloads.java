package com.sakurarina.sakuramemorial.network;

import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.security.IActionHost;
import appeng.api.stacks.AEItemKey;
import appeng.menu.locator.MenuHostLocator;
import appeng.menu.me.crafting.CraftAmountMenu;
import appeng.menu.me.items.PatternEncodingTermMenu;
import appeng.menu.slot.RestrictedInputSlot;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandCoreBlockEntity;
import com.sakurarina.sakuramemorial.mixin.PatternEncodingTermMenuAccessor;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandPatternHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Payloads powering the Sakura Wonderland &amp; Permafrost Pantheon upload buttons inside
 * AE2's {@link PatternEncodingTermMenu} (and {@code ae2wtlib}'s wireless encoding terminal).
 */
public final class PatternUploadPayloads {

    public static final class ClientUploadStatus {
        public static volatile boolean wonderlandPresent = false;
        public static volatile boolean wonderlandHasUpload = false;
        public static volatile boolean pantheonPresent = false;
        public static volatile boolean pantheonHasUpload = false;

        private ClientUploadStatus() {
        }

        public static void reset() {
            wonderlandPresent = false;
            wonderlandHasUpload = false;
            pantheonPresent = false;
            pantheonHasUpload = false;
        }
    }

    private PatternUploadPayloads() {
    }

    @Nullable
    private static IGrid resolveActiveGrid(PatternEncodingTermMenu menu) {
        if (menu.getHost() instanceof IActionHost actionHost) {
            IGridNode node = actionHost.getActionableNode();
            if (node != null && node.isActive()) {
                return node.getGrid();
            }
        }
        return null;
    }

    private static SyncUploadStatusPayload computeStatus(@Nullable IGrid grid) {
        boolean wonderlandPresent = false;
        boolean wonderlandHasUpload = false;
        boolean pantheonPresent = false;
        boolean pantheonHasUpload = false;

        if (grid != null) {
            for (SakuraWonderlandCoreBlockEntity core : grid.getMachines(SakuraWonderlandCoreBlockEntity.class)) {
                if (core != null && core.isFormed() && core.getMainNode().isActive()) {
                    wonderlandPresent = true;
                    if (core.hasUploadUnit()) {
                        wonderlandHasUpload = true;
                        break;
                    }
                }
            }
            for (PermafrostPantheonControllerBlockEntity ctrl : grid.getMachines(PermafrostPantheonControllerBlockEntity.class)) {
                if (ctrl != null && ctrl.isFormed() && ctrl.getMainNode().isActive()) {
                    pantheonPresent = true;
                    if (ctrl.hasUploadUnit()) {
                        pantheonHasUpload = true;
                        break;
                    }
                }
            }
        }
        return new SyncUploadStatusPayload(
                wonderlandPresent, wonderlandHasUpload,
                pantheonPresent, pantheonHasUpload
        );
    }

    public record RequestUploadStatusPayload() implements CustomPacketPayload {
        public static final RequestUploadStatusPayload INSTANCE = new RequestUploadStatusPayload();
        public static final Type<RequestUploadStatusPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "request_pattern_upload_status")
        );
        public static final StreamCodec<ByteBuf, RequestUploadStatusPayload> STREAM_CODEC =
                StreamCodec.unit(INSTANCE);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(RequestUploadStatusPayload msg, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (!(ctx.player() instanceof ServerPlayer player)) {
                    return;
                }
                if (!(player.containerMenu instanceof PatternEncodingTermMenu menu)) {
                    return;
                }
                PacketDistributor.sendToPlayer(player, computeStatus(resolveActiveGrid(menu)));
            });
        }
    }

    public record SyncUploadStatusPayload(
            boolean wonderlandPresent,
            boolean wonderlandHasUpload,
            boolean pantheonPresent,
            boolean pantheonHasUpload
    ) implements CustomPacketPayload {
        public static final Type<SyncUploadStatusPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "sync_pattern_upload_status")
        );
        public static final StreamCodec<ByteBuf, SyncUploadStatusPayload> STREAM_CODEC = StreamCodec.of(
                (buf, msg) -> {
                    buf.writeBoolean(msg.wonderlandPresent);
                    buf.writeBoolean(msg.wonderlandHasUpload);
                    buf.writeBoolean(msg.pantheonPresent);
                    buf.writeBoolean(msg.pantheonHasUpload);
                },
                buf -> new SyncUploadStatusPayload(
                        buf.readBoolean(),
                        buf.readBoolean(),
                        buf.readBoolean(),
                        buf.readBoolean()
                )
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(SyncUploadStatusPayload msg, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                ClientUploadStatus.wonderlandPresent = msg.wonderlandPresent;
                ClientUploadStatus.wonderlandHasUpload = msg.wonderlandHasUpload;
                ClientUploadStatus.pantheonPresent = msg.pantheonPresent;
                ClientUploadStatus.pantheonHasUpload = msg.pantheonHasUpload;
            });
        }
    }

    public record UploadEncodedPatternPayload(boolean isPantheon) implements CustomPacketPayload {
        public static final Type<UploadEncodedPatternPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "upload_encoded_pattern")
        );
        public static final StreamCodec<ByteBuf, UploadEncodedPatternPayload> STREAM_CODEC = StreamCodec.of(
                (buf, msg) -> buf.writeBoolean(msg.isPantheon),
                buf -> new UploadEncodedPatternPayload(buf.readBoolean())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(UploadEncodedPatternPayload msg, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (!(ctx.player() instanceof ServerPlayer player)) {
                    return;
                }
                if (!(player.containerMenu instanceof PatternEncodingTermMenu menu)) {
                    return;
                }
                IGrid grid = resolveActiveGrid(menu);
                if (grid == null) {
                    int targetType = msg.isPantheon
                            ? UploadToastPayload.TARGET_PANTHEON
                            : UploadToastPayload.TARGET_WONDERLAND;
                    sendUploadFailure(player, targetType, msg.isPantheon
                            ? "message.sakuramemorial.upload.pantheon_offline"
                            : "message.sakuramemorial.upload.wonderland_offline");
                    return;
                }

                RestrictedInputSlot slot = ((PatternEncodingTermMenuAccessor) menu).sakuramemorial$getEncodedPatternSlot();
                ItemStack stack = slot.getItem();
                if (stack.isEmpty()) {
                    int targetType = msg.isPantheon
                            ? UploadToastPayload.TARGET_PANTHEON
                            : UploadToastPayload.TARGET_WONDERLAND;
                    sendUploadFailure(player, targetType, "message.sakuramemorial.upload.empty");
                    return;
                }

                if (msg.isPantheon) {
                    handlePantheonUpload(player, menu, grid, slot, stack);
                } else {
                    handleWonderlandUpload(player, menu, grid, slot, stack);
                }

                PacketDistributor.sendToPlayer(player, computeStatus(grid));
            });
        }

        private static void handleWonderlandUpload(
                ServerPlayer player,
                PatternEncodingTermMenu menu,
                IGrid grid,
                RestrictedInputSlot slot,
                ItemStack stack
        ) {
            executeWonderlandUpload(player, grid, stack, () -> consumeOnePattern(menu, slot, stack));
        }

        private static void handlePantheonUpload(
                ServerPlayer player,
                PatternEncodingTermMenu menu,
                IGrid grid,
                RestrictedInputSlot slot,
                ItemStack stack
        ) {
            executePantheonUpload(player, grid, stack, menu.getLocator(), () -> consumeOnePattern(menu, slot, stack));
        }

        private static void consumeOnePattern(
                PatternEncodingTermMenu menu,
                RestrictedInputSlot slot,
                ItemStack stack
        ) {
            stack.shrink(1);
            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            menu.broadcastChanges();
        }
    }

    /**
     * Shared Sakura Wonderland upload handler used by both AE2's Pattern Encoding Terminal
     * and the Mnemosyne Lectern / Wireless Terminal.
     */
    public static boolean executeWonderlandUpload(
            ServerPlayer player,
            IGrid grid,
            ItemStack stack,
            Runnable onConsume
    ) {
        List<SakuraWonderlandCoreBlockEntity> uploadTargets = new ArrayList<>();
        boolean anyOnline = false;
        for (SakuraWonderlandCoreBlockEntity core : grid.getMachines(SakuraWonderlandCoreBlockEntity.class)) {
            if (core != null && core.isFormed() && core.getMainNode().isActive()) {
                anyOnline = true;
                if (core.hasUploadUnit()) {
                    uploadTargets.add(core);
                }
            }
        }
        if (!anyOnline) {
            sendUploadFailure(player, UploadToastPayload.TARGET_WONDERLAND, "message.sakuramemorial.upload.wonderland_offline");
            return false;
        }
        if (uploadTargets.isEmpty()) {
            sendUploadFailure(player, UploadToastPayload.TARGET_WONDERLAND, "message.sakuramemorial.upload.wonderland_no_unit");
            return false;
        }

        var validated = SakuraWonderlandPatternHelper.decodeAndValidate(stack, player.level());
        if (validated == null) {
            sendUploadFailure(player, UploadToastPayload.TARGET_WONDERLAND, "message.sakuramemorial.upload.wonderland_invalid");
            return false;
        }
        for (SakuraWonderlandCoreBlockEntity core : uploadTargets) {
            if (core.hasDuplicateSignature(validated.signature(), null, -1)) {
                sendUploadFailure(player, UploadToastPayload.TARGET_WONDERLAND, "message.sakuramemorial.upload.wonderland_duplicate");
                return false;
            }
        }
        for (SakuraWonderlandCoreBlockEntity core : uploadTargets) {
            var placed = core.uploadPatternWithPlacement(stack);
            if (placed.result() == SakuraWonderlandCoreBlockEntity.UploadResult.SUCCESS && placed.unitPos() != null) {
                onConsume.run();
                Component title = Component.translatable("message.sakuramemorial.upload.toast.success_wonderland")
                        .withStyle(ChatFormatting.GREEN);
                Component posLine = formatPosSlotsLine(placed.unitPos(), placed.unitFree(), placed.totalFree());
                PacketDistributor.sendToPlayer(player, new UploadToastPayload(
                        UploadToastPayload.TARGET_WONDERLAND,
                        UploadToastPayload.BADGE_SUCCESS,
                        title,
                        List.of(new UploadToastPayload.ToastLine(UploadToastPayload.ICON_NONE, posLine)),
                        4000
                ));
                return true;
            }
        }
        sendUploadFailure(player, UploadToastPayload.TARGET_WONDERLAND, "message.sakuramemorial.upload.wonderland_full");
        return false;
    }

    /**
     * Shared Permafrost Pantheon smart-upload handler used by both AE2's Pattern Encoding Terminal
     * and the Mnemosyne Lectern / Wireless Terminal.
     */
    public static boolean executePantheonUpload(
            ServerPlayer player,
            IGrid grid,
            ItemStack stack,
            @Nullable MenuHostLocator locator,
            Runnable onConsume
    ) {
        List<PermafrostPantheonControllerBlockEntity> uploadTargets = new ArrayList<>();
        boolean anyOnline = false;
        for (PermafrostPantheonControllerBlockEntity ctrl : grid.getMachines(PermafrostPantheonControllerBlockEntity.class)) {
            if (ctrl != null && ctrl.isFormed() && ctrl.getMainNode().isActive()) {
                anyOnline = true;
                if (ctrl.hasUploadUnit()) {
                    uploadTargets.add(ctrl);
                }
            }
        }
        if (!anyOnline) {
            sendUploadFailure(player, UploadToastPayload.TARGET_PANTHEON, "message.sakuramemorial.upload.pantheon_offline");
            return false;
        }
        if (uploadTargets.isEmpty()) {
            sendUploadFailure(player, UploadToastPayload.TARGET_PANTHEON, "message.sakuramemorial.upload.pantheon_no_unit");
            return false;
        }

        boolean sawDuplicate = false;
        boolean sawFull = false;
        for (PermafrostPantheonControllerBlockEntity ctrl : uploadTargets) {
            var outcome = ctrl.uploadPatternSmart(stack, player.getUUID());
            if (outcome.result() == PermafrostPantheonControllerBlockEntity.UploadResult.SUCCESS
                    && outcome.patternUnitPos() != null) {
                onConsume.run();

                boolean hasMissing = !outcome.missingModules().isEmpty() || !outcome.missingCatalysts().isEmpty();
                boolean hasAuto = !outcome.autoInstalledModules().isEmpty() || !outcome.autoInstalledCatalysts().isEmpty();
                boolean hasCraft = !outcome.craftablePrereqs().isEmpty() && locator != null;
                boolean writeChat = hasMissing || hasAuto || hasCraft;

                int badge = hasMissing
                        ? UploadToastPayload.BADGE_WARNING
                        : (hasAuto ? UploadToastPayload.BADGE_AUTO_PULL : UploadToastPayload.BADGE_SUCCESS);

                Component toastTitle = Component.translatable("message.sakuramemorial.upload.toast.success_pantheon")
                        .withStyle(hasMissing ? ChatFormatting.YELLOW : ChatFormatting.GREEN);
                Component posLine = formatPosSlotsLine(
                        outcome.patternUnitPos(), outcome.patternUnitFree(), outcome.patternTotalFree());

                List<UploadToastPayload.ToastLine> toastLines = new ArrayList<>();
                toastLines.add(new UploadToastPayload.ToastLine(UploadToastPayload.ICON_NONE, posLine));

                List<Component> chatSubLines = new ArrayList<>();
                for (var mod : outcome.autoInstalledModules()) {
                    Component line = Component.translatable(
                            "message.sakuramemorial.upload.pantheon_auto_module_pos",
                            mod.stack().getHoverName(),
                            formatCoords(mod.unitPos()),
                            mod.unitFree(),
                            mod.totalFree()
                    ).withStyle(ChatFormatting.AQUA);
                    toastLines.add(new UploadToastPayload.ToastLine(UploadToastPayload.ICON_AUTO_PULL, line));
                    chatSubLines.add(line);
                }
                for (var cat : outcome.autoInstalledCatalysts()) {
                    Component line = Component.translatable(
                            "message.sakuramemorial.upload.pantheon_auto_catalyst_pos",
                            cat.stack().getHoverName(),
                            formatCoords(cat.unitPos()),
                            cat.unitFree(),
                            cat.totalFree()
                    ).withStyle(ChatFormatting.AQUA);
                    toastLines.add(new UploadToastPayload.ToastLine(UploadToastPayload.ICON_AUTO_PULL, line));
                    chatSubLines.add(line);
                }
                if (!outcome.missingModules().isEmpty()) {
                    String key = outcome.missingModules().size() > 1
                            ? "message.sakuramemorial.upload.pantheon_missing_module_any"
                            : "message.sakuramemorial.upload.pantheon_missing_module_detail";
                    Component line = Component.translatable(key, formatItemList(outcome.missingModules(), 5))
                            .withStyle(ChatFormatting.YELLOW);
                    toastLines.add(new UploadToastPayload.ToastLine(UploadToastPayload.ICON_MISSING_MODULE, line));
                    chatSubLines.add(line);
                }
                if (!outcome.missingCatalysts().isEmpty()) {
                    String key = outcome.missingCatalysts().size() > 1
                            ? "message.sakuramemorial.upload.pantheon_missing_catalyst_any"
                            : "message.sakuramemorial.upload.pantheon_missing_catalyst_detail";
                    Component line = Component.translatable(key, formatItemList(outcome.missingCatalysts(), 5))
                            .withStyle(ChatFormatting.GOLD);
                    toastLines.add(new UploadToastPayload.ToastLine(UploadToastPayload.ICON_MISSING_CATALYST, line));
                    chatSubLines.add(line);
                }

                AEItemKey firstCraftable = null;
                if (hasCraft) {
                    firstCraftable = outcome.craftablePrereqs().getFirst();
                    Component line = Component.translatable(
                            "message.sakuramemorial.upload.pantheon_open_craft",
                            firstCraftable.getDisplayName()
                    ).withStyle(ChatFormatting.LIGHT_PURPLE);
                    toastLines.add(new UploadToastPayload.ToastLine(UploadToastPayload.ICON_CRAFT_ORDER, line));
                    chatSubLines.add(line);
                }

                PacketDistributor.sendToPlayer(player, new UploadToastPayload(
                        UploadToastPayload.TARGET_PANTHEON,
                        badge,
                        toastTitle,
                        List.copyOf(toastLines),
                        writeChat ? 6000 : 4000
                ));

                if (writeChat) {
                    player.displayClientMessage(Component.translatable(
                            "message.sakuramemorial.upload.chat.success_pantheon",
                            formatCoords(outcome.patternUnitPos()),
                            outcome.patternUnitFree(),
                            outcome.patternTotalFree()
                    ).withStyle(hasMissing ? ChatFormatting.YELLOW : ChatFormatting.GREEN), false);
                    for (Component sub : chatSubLines) {
                        player.displayClientMessage(Component.literal("  - ").withStyle(ChatFormatting.GRAY).append(sub), false);
                    }
                }

                if (firstCraftable != null && locator != null) {
                    CraftAmountMenu.open(player, locator, firstCraftable, 1);
                }
                return true;
            } else if (outcome.result() == PermafrostPantheonControllerBlockEntity.UploadResult.DUPLICATE) {
                sawDuplicate = true;
            } else if (outcome.result() == PermafrostPantheonControllerBlockEntity.UploadResult.FULL) {
                sawFull = true;
            }
        }

        if (sawDuplicate) {
            sendUploadFailure(player, UploadToastPayload.TARGET_PANTHEON, "message.sakuramemorial.upload.pantheon_duplicate");
        } else if (sawFull) {
            sendUploadFailure(player, UploadToastPayload.TARGET_PANTHEON, "message.sakuramemorial.upload.pantheon_full");
        } else {
            sendUploadFailure(player, UploadToastPayload.TARGET_PANTHEON, "message.sakuramemorial.upload.pantheon_invalid");
        }
        return false;
    }

    /**
     * Notifies the player (Toast + private Chat) when a crafted Pantheon module or catalyst
     * finishes crafting and is automatically pulled into a Module/Catalyst Unit.
     */
    public static void notifyPantheonPostCraftAutoPull(
            ServerPlayer player,
            PermafrostPantheonControllerBlockEntity.PlacedPrereq placed,
            boolean isModule
    ) {
        Component title = Component.translatable("message.sakuramemorial.upload.toast.pantheon_post_craft")
                .withStyle(ChatFormatting.AQUA);
        Component itemLine = Component.translatable(
                isModule
                        ? "message.sakuramemorial.upload.pantheon_auto_module"
                        : "message.sakuramemorial.upload.pantheon_auto_catalyst",
                placed.stack().getHoverName()
        ).withStyle(ChatFormatting.AQUA);
        Component posLine = formatPosSlotsLine(placed.unitPos(), placed.unitFree(), placed.totalFree());

        PacketDistributor.sendToPlayer(player, new UploadToastPayload(
                UploadToastPayload.TARGET_PANTHEON,
                UploadToastPayload.BADGE_AUTO_PULL,
                title,
                List.of(
                        new UploadToastPayload.ToastLine(UploadToastPayload.ICON_AUTO_PULL, itemLine),
                        new UploadToastPayload.ToastLine(UploadToastPayload.ICON_NONE, posLine)
                ),
                6000
        ));

        player.displayClientMessage(Component.translatable(
                isModule
                        ? "message.sakuramemorial.upload.chat.pantheon_post_craft_module"
                        : "message.sakuramemorial.upload.chat.pantheon_post_craft_catalyst",
                placed.stack().getHoverName(),
                formatCoords(placed.unitPos()),
                placed.unitFree(),
                placed.totalFree()
        ).withStyle(ChatFormatting.AQUA), false);
    }

    /**
     * Notifies the player (Toast only — clean success) when a pattern is uploaded to Mnemosyne Quantum Crafter Unit.
     */
    public static void notifyQuantumUploadSuccess(
            ServerPlayer player,
            BlockPos unitPos,
            int unitFree,
            int totalFree
    ) {
        Component title = Component.translatable("message.sakuramemorial.upload.toast.success_quantum")
                .withStyle(ChatFormatting.GREEN);
        Component posLine = formatPosSlotsLine(unitPos, unitFree, totalFree);
        PacketDistributor.sendToPlayer(player, new UploadToastPayload(
                UploadToastPayload.TARGET_QUANTUM,
                UploadToastPayload.BADGE_SUCCESS,
                title,
                List.of(new UploadToastPayload.ToastLine(UploadToastPayload.ICON_NONE, posLine)),
                4000
        ));
    }

    /**
     * Unified failure notification (Toast + private Chat) for Wonderland, Pantheon, and Quantum Crafter Unit.
     */
    public static void sendUploadFailure(ServerPlayer player, int targetType, String reasonKey) {
        String titleKey = switch (targetType) {
            case UploadToastPayload.TARGET_WONDERLAND -> "message.sakuramemorial.upload.toast.fail_wonderland";
            case UploadToastPayload.TARGET_QUANTUM -> "message.sakuramemorial.upload.toast.fail_quantum";
            default -> "message.sakuramemorial.upload.toast.fail_pantheon";
        };
        Component title = Component.translatable(titleKey).withStyle(ChatFormatting.RED);
        Component reason = Component.translatable(reasonKey).withStyle(ChatFormatting.RED);

        PacketDistributor.sendToPlayer(player, new UploadToastPayload(
                targetType,
                UploadToastPayload.BADGE_ERROR,
                title,
                List.of(new UploadToastPayload.ToastLine(UploadToastPayload.ICON_ERROR, reason)),
                6000
        ));
        player.displayClientMessage(Component.translatable(
                "message.sakuramemorial.upload.chat.fail_prefix",
                title,
                reason
        ).withStyle(ChatFormatting.RED), false);
    }

    private static String formatCoords(BlockPos pos) {
        return pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
    }

    private static Component formatPosSlotsLine(BlockPos pos, int unitFree, int totalFree) {
        return Component.translatable(
                "message.sakuramemorial.upload.pos_slots",
                formatCoords(pos),
                unitFree,
                totalFree
        ).withStyle(ChatFormatting.GRAY);
    }

    private static Component formatItemList(List<ItemStack> stacks, int maxShown) {
        MutableComponent out = Component.empty();
        int limit = Math.min(stacks.size(), maxShown);
        for (int i = 0; i < limit; i++) {
            if (i > 0) {
                out.append(Component.literal(" / "));
            }
            out.append(stacks.get(i).getHoverName().copy());
        }
        if (stacks.size() > maxShown) {
            out.append(Component.literal(" ... (+" + (stacks.size() - maxShown) + ")"));
        }
        return out;
    }
}
