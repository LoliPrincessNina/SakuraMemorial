package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonUnitBlockEntity;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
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
import net.neoforged.neoforge.fluids.FluidUtil;
import org.jetbrains.annotations.Nullable;

/**
 * Unified block class for all Permafrost Pantheon functional units:
 * Blank, Item In/Out, Fluid In/Out, Pattern Unit (54 slots), Module Unit (54 slots),
 * and all 21 Speed/Parallel/Thread tier units (Sakura ~ Genesis).
 */
public class PermafrostPantheonUnitBlock extends BaseEntityBlock {

    public static final BooleanProperty ONLINE = BooleanProperty.create("online");
    public static final MapCodec<PermafrostPantheonUnitBlock> CODEC = simpleCodec(props ->
            new PermafrostPantheonUnitBlock(PermafrostPantheonUnitKind.BLANK, props));

    private final PermafrostPantheonUnitKind unitKind;

    public PermafrostPantheonUnitBlock(PermafrostPantheonUnitKind unitKind) {
        this(unitKind, BlockBehaviour.Properties.of()
                .strength(16.0F, 1200.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.NETHERITE_BLOCK)
                .mapColor(MapColor.ICE)
                .lightLevel(state -> state.getValue(ONLINE) ? 11 : 0));
    }

    public PermafrostPantheonUnitBlock(PermafrostPantheonUnitKind unitKind, Properties properties) {
        super(properties);
        this.unitKind = unitKind;
        this.registerDefaultState(this.stateDefinition.any().setValue(ONLINE, false));
    }

    public PermafrostPantheonUnitKind getUnitKind() {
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
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit) {
            unit.notifyNearbyControllers();
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult
    ) {
        if ((unitKind == PermafrostPantheonUnitKind.FLUID_INPUT || unitKind == PermafrostPantheonUnitKind.FLUID_OUTPUT)
                && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection())) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult
    ) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit) {
            if (unitKind.isOwnInventoryGui() || unitKind == PermafrostPantheonUnitKind.LINK) {
                player.openMenu(unit, pos);
                return InteractionResult.CONSUME;
            }
            if (unit.tryOpenLinkedControllerGui(player)) {
                return InteractionResult.CONSUME;
            }
        }
        return (unitKind.isOwnInventoryGui() || unitKind == PermafrostPantheonUnitKind.LINK)
                ? InteractionResult.sidedSuccess(level.isClientSide)
                : super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit) {
            var inv = unit.getItemHandler();
            if (inv != null) {
                for (int i = 0; i < inv.getSlots(); i++) {
                    ItemStack s = inv.getStackInSlot(i);
                    if (!s.isEmpty()) {
                        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), s);
                    }
                }
            }
            if (unitKind == PermafrostPantheonUnitKind.LINK) {
                ItemStack sing = unit.getSingularityInventory().getStackInSlot(0);
                if (!sing.isEmpty()) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), sing);
                }
                unit.disconnectQuantumLink();
            }
            if (unitKind == PermafrostPantheonUnitKind.ANCHOR) {
                unit.releaseAllForcedChunks();
            }
            unit.notifyControllerOnRemoval();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PermafrostPantheonUnitBlockEntity(ModBlockEntities.getPantheonUnitType(unitKind), pos, state, unitKind);
    }
}
