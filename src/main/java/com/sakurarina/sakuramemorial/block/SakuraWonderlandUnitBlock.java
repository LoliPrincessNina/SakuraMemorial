package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandUnitBlockEntity;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Unified block class for all functional units of <b>Sakura Wonderland</b>:
 * Blank Unit, Pattern Unit (54 slots), Upload Unit, and 6 tiers each of Speed / Parallel / Thread units.
 */
public class SakuraWonderlandUnitBlock extends BaseEntityBlock {

    public static final BooleanProperty ONLINE = BooleanProperty.create("online");
    public static final MapCodec<SakuraWonderlandUnitBlock> CODEC = simpleCodec(props ->
            new SakuraWonderlandUnitBlock(SakuraWonderlandUnitKind.BLANK, props));

    private final SakuraWonderlandUnitKind unitKind;

    public SakuraWonderlandUnitBlock(SakuraWonderlandUnitKind unitKind) {
        this(unitKind, BlockBehaviour.Properties.of()
                .strength(16.0F, 1200.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.NETHERITE_BLOCK)
                .mapColor(MapColor.COLOR_LIGHT_GREEN)
                .lightLevel(state -> state.getValue(ONLINE) ? 12 : 0));
    }

    public SakuraWonderlandUnitBlock(SakuraWonderlandUnitKind unitKind, Properties properties) {
        super(properties);
        this.unitKind = unitKind;
        this.registerDefaultState(this.stateDefinition.any().setValue(ONLINE, false));
    }

    public SakuraWonderlandUnitKind getUnitKind() {
        return unitKind;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ONLINE);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SakuraWonderlandUnitBlockEntity unit) {
            unit.notifyNearbyCores();
        }
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult
    ) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SakuraWonderlandUnitBlockEntity unit) {
            if (unitKind.hasOwnInventoryGui() || unitKind == SakuraWonderlandUnitKind.LINK) {
                player.openMenu(unit, pos);
                return InteractionResult.CONSUME;
            }
            if (unit.tryOpenLinkedCoreGui(player)) {
                return InteractionResult.CONSUME;
            }
        }
        return (unitKind.hasOwnInventoryGui() || unitKind == SakuraWonderlandUnitKind.LINK)
                ? InteractionResult.sidedSuccess(level.isClientSide)
                : super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof SakuraWonderlandUnitBlockEntity unit) {
            var inv = unit.getPatternInventory();
            if (inv != null) {
                for (int i = 0; i < inv.size(); i++) {
                    ItemStack s = inv.getStackInSlot(i);
                    if (!s.isEmpty()) {
                        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), s);
                    }
                }
            }
            if (unitKind == SakuraWonderlandUnitKind.LINK) {
                ItemStack sing = unit.getSingularityInventory().getStackInSlot(0);
                if (!sing.isEmpty()) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), sing);
                }
                unit.disconnectQuantumLink();
            }
            if (unitKind == SakuraWonderlandUnitKind.ANCHOR) {
                unit.releaseAllForcedChunks();
            }
            unit.notifyCoreOnRemoval();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SakuraWonderlandUnitBlockEntity(ModBlockEntities.getWonderlandUnitType(unitKind), pos, state, unitKind);
    }
}
