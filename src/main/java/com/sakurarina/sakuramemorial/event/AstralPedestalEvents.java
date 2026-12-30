package com.sakurarina.sakuramemorial.event;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.AstralPedestalBlock;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.entity.AstralPedestalBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Ensures Sneak + Empty Main-Hand Right-Click on {@link AstralPedestalBlock} reliably toggles
 * rotation even when the player holds a shield, totem, or tool in their offhand (which would
 * otherwise cause vanilla's sneak-bypass check to skip block interaction).
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class AstralPedestalEvents {

    private AstralPedestalEvents() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Player player = event.getEntity();
        if (!player.isShiftKeyDown() || !player.getMainHandItem().isEmpty()) {
            return;
        }
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (!level.getBlockState(pos).is(ModBlocks.ASTRAL_PEDESTAL.get())) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof AstralPedestalBlockEntity be) {
            AstralPedestalBlock.toggleRotationWithFeedback(level, pos, player, be);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        }
    }
}
