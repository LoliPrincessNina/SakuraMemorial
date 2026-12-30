package com.sakurarina.sakuramemorial.event;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.MnemosyneLecternBlock;
import com.sakurarina.sakuramemorial.block.entity.AstralSpireControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandCoreBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereControllerBlockEntity;
import com.sakurarina.sakuramemorial.multiblock.MultiblockUnitSlotHelper;
import com.sakurarina.sakuramemorial.multiblock.MultiblockUnitSlotHelper.HeldUnitInfo;
import com.sakurarina.sakuramemorial.multiblock.MultiblockUnitSlotHelper.MatchedSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Allows players holding a multiblock functional unit to directly right-click a highlighted
 * replaceable placeholder slot (Blank Unit, Casing, Border Block, Sea Lantern) to swap it
 * in-place without manually breaking it first.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class MultiblockUnitReplaceInteraction {

    private MultiblockUnitReplaceInteraction() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player == null || player.isSpectator()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        HeldUnitInfo held = MultiblockUnitSlotHelper.classifyStack(stack);
        if (held == null || held.isBlank()) {
            return;
        }

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        Direction face = event.getFace();
        if (!level.mayInteract(player, pos) || (face != null && !player.mayUseItemAt(pos, face, stack))) {
            return;
        }

        BlockState currentState = level.getBlockState(pos);
        MatchedSlot matched = MultiblockUnitSlotHelper.findReplaceableSlot(level, pos, currentState, held);
        if (matched == null) {
            return;
        }

        if (!level.isClientSide) {
            BlockEvent.BreakEvent breakEvent = new BlockEvent.BreakEvent(level, pos, currentState, player);
            NeoForge.EVENT_BUS.post(breakEvent);
            if (breakEvent.isCanceled()) {
                return;
            }

            BlockState newState = resolvePlacementState(held.block(), player);
            ItemStack replacedDrop = new ItemStack(currentState.getBlock());

            if (!level.setBlock(pos, newState, Block.UPDATE_ALL)) {
                return;
            }

            newState.getBlock().setPlacedBy(level, pos, newState, player, stack);
            notifyController(matched.controllerEntity());

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
                if (!replacedDrop.isEmpty() && !player.getInventory().add(replacedDrop)) {
                    player.drop(replacedDrop, false);
                }
            }

            SoundType soundType = newState.getSoundType(level, pos, player);
            level.playSound(
                    null, pos,
                    soundType.getPlaceSound(),
                    SoundSource.BLOCKS,
                    (soundType.getVolume() + 1.0F) / 2.0F,
                    soundType.getPitch() * 0.8F
            );
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }

    private static BlockState resolvePlacementState(Block block, Player player) {
        BlockState state = block.defaultBlockState();
        if (block instanceof MnemosyneLecternBlock) {
            return state.setValue(MnemosyneLecternBlock.FACING, player.getDirection().getOpposite());
        }
        return state;
    }

    private static void notifyController(BlockEntity controllerBe) {
        if (controllerBe instanceof AstralSpireControllerBlockEntity spire) {
            spire.requestValidation();
        } else if (controllerBe instanceof PermafrostPantheonControllerBlockEntity pantheon) {
            pantheon.requestValidation();
        } else if (controllerBe instanceof SomniumPlanisphereControllerBlockEntity planisphere) {
            planisphere.requestValidation();
        } else if (controllerBe instanceof SakuraWonderlandCoreBlockEntity wonderland) {
            wonderland.requestValidation();
        } else if (controllerBe instanceof MnemosyneAthenaeumCoreBlockEntity mnemosyne) {
            mnemosyne.markStructureDirty();
        }
    }
}
