package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/**
 * Indestructible outer shell foundation &amp; structural skeleton block of <b>Sakura Wonderland</b>
 * ({@code sakura_wonderland_border_block}).
 * <ul>
 *   <li>Immune to explosions, Withers, Ender Dragons, and piston movement.</li>
 *   <li>Strictly breakable ONLY by a powered {@link CosmiliteOmniToolItem} or Creative Mode players.</li>
 * </ul>
 */
public class SakuraWonderlandBorderBlock extends Block {

    /** Effective mining hardness when harvested with a powered Cosmilite Omni-Tool. */
    protected static final float OMNI_TOOL_EFFECTIVE_HARDNESS = 4.0F;

    public SakuraWonderlandBorderBlock() {
        this(BlockBehaviour.Properties.of()
                .strength(-1.0F, 3_600_000.0F)
                .sound(SoundType.NETHERITE_BLOCK)
                .mapColor(MapColor.COLOR_LIGHT_GREEN)
                .pushReaction(PushReaction.BLOCK));
    }

    public SakuraWonderlandBorderBlock(Properties properties) {
        super(properties);
    }

    public static boolean canPlayerBreakBorder(Player player, BlockState state) {
        if (player == null) {
            return false;
        }
        if (player.getAbilities().instabuild) {
            return true;
        }
        ItemStack held = player.getMainHandItem();
        return held.getItem() instanceof CosmiliteOmniToolItem omniTool
                && omniTool.canMineBlockForPlayer(held, state, player);
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (player == null) {
            return 0.0F;
        }
        if (player.getAbilities().instabuild) {
            return 1.0F;
        }
        ItemStack held = player.getMainHandItem();
        if (held.getItem() instanceof CosmiliteOmniToolItem omniTool
                && omniTool.canMineBlockForPlayer(held, state, player)) {
            float speed = player.getDigSpeed(state, pos);
            return Math.max(0.02F, speed / OMNI_TOOL_EFFECTIVE_HARDNESS / 30.0F);
        }
        return 0.0F;
    }

    @Override
    public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return false;
    }

    @Override
    public boolean dropFromExplosion(Explosion explosion) {
        return false;
    }
}
