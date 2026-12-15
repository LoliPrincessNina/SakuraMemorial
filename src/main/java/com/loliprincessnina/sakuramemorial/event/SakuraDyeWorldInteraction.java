package com.loliprincessnina.sakuramemorial.event;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.block.ModBlocks;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.Map;
import java.util.function.Supplier;

/**
 * Right-clicking an in-world AE2 Budding Certus Quartz block with Sakura Dye
 * converts it in-place into the matching stage of Budding Sakura Crystal.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class SakuraDyeWorldInteraction {

    private static final Map<ResourceLocation, Supplier<? extends Block>> BUDDING_MAP = Map.of(
            ResourceLocation.parse("ae2:flawless_budding_quartz"), ModBlocks.FLAWLESS_BUDDING_SAKURA_CRYSTAL,
            ResourceLocation.parse("ae2:flawed_budding_quartz"), ModBlocks.FLAWED_BUDDING_SAKURA_CRYSTAL,
            ResourceLocation.parse("ae2:chipped_budding_quartz"), ModBlocks.CHIPPED_BUDDING_SAKURA_CRYSTAL,
            ResourceLocation.parse("ae2:damaged_budding_quartz"), ModBlocks.DAMAGED_BUDDING_SAKURA_CRYSTAL
    );

    private SakuraDyeWorldInteraction() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !stack.is(ModItems.SAKURA_DYE.get())) {
            return;
        }
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        Supplier<? extends Block> targetSupplier = BUDDING_MAP.get(blockId);
        if (targetSupplier == null) {
            return;
        }

        if (!level.isClientSide) {
            level.setBlock(pos, targetSupplier.get().defaultBlockState(), Block.UPDATE_ALL);
            Player player = event.getEntity();
            if (player != null && !player.isCreative()) {
                stack.shrink(1);
            }
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.25F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        ParticleTypes.CHERRY_LEAVES,
                        pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5,
                        18, 0.35, 0.35, 0.35, 0.04
                );
            }
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }
}
