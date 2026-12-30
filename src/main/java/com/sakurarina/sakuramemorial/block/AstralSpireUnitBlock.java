package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.block.entity.AstralSpireUnitBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind;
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
 * Block for non-energy Astral Convergence Spire functional wall units:
 * Blank Unit, Coolant Unit, Solid Fuel Unit, Fluid Fuel Unit, and (when Mekanism is loaded) Chemical Fuel Unit.
 */
public class AstralSpireUnitBlock extends BaseEntityBlock {

    public static final BooleanProperty ONLINE = BooleanProperty.create("online");
    public static final MapCodec<AstralSpireUnitBlock> CODEC = simpleCodec(props ->
            new AstralSpireUnitBlock(AstralSpireUnitKind.BLANK, props));

    private final AstralSpireUnitKind unitKind;

    public AstralSpireUnitBlock(AstralSpireUnitKind unitKind) {
        this(unitKind, BlockBehaviour.Properties.of()
                .strength(15.0F, 1200.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.NETHERITE_BLOCK)
                .mapColor(MapColor.COLOR_PURPLE)
                .lightLevel(state -> state.getValue(ONLINE) ? 10 : 0));
    }

    public AstralSpireUnitBlock(AstralSpireUnitKind unitKind, Properties properties) {
        super(properties);
        this.unitKind = unitKind;
        this.registerDefaultState(this.stateDefinition.any().setValue(ONLINE, false));
    }

    public AstralSpireUnitKind getUnitKind() {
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
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity unit) {
            unit.notifyNearbyControllers();
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult
    ) {
        if ((unitKind == AstralSpireUnitKind.COOLANT || unitKind == AstralSpireUnitKind.FLUID_FUEL)
                && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection())) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult
    ) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity unit) {
            if (unitKind == AstralSpireUnitKind.LINK) {
                player.openMenu(unit, pos);
                return InteractionResult.CONSUME;
            }
            if (unit.tryOpenLinkedControllerGui(player)) {
                return InteractionResult.CONSUME;
            }
        }
        return unitKind == AstralSpireUnitKind.LINK
                ? InteractionResult.sidedSuccess(level.isClientSide)
                : super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity unit) {
            if (unitKind == AstralSpireUnitKind.SOLID_FUEL && unit.getSolidFuelInventory() != null) {
                var inv = unit.getSolidFuelInventory();
                for (int i = 0; i < inv.getSlots(); i++) {
                    ItemStack s = inv.getStackInSlot(i);
                    if (!s.isEmpty()) {
                        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), s);
                    }
                }
            }
            if (unitKind == AstralSpireUnitKind.COOLANT && unit.getSolidCoolantInventory() != null) {
                var inv = unit.getSolidCoolantInventory();
                for (int i = 0; i < inv.getSlots(); i++) {
                    ItemStack s = inv.getStackInSlot(i);
                    if (!s.isEmpty()) {
                        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), s);
                    }
                }
            }
            if (unitKind == AstralSpireUnitKind.LINK) {
                var sing = unit.getSingularityInventory().getStackInSlot(0);
                if (!sing.isEmpty()) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), sing);
                }
                unit.disconnectQuantumLink();
            }
            if (unitKind == AstralSpireUnitKind.ANCHOR) {
                unit.releaseAllForcedChunks();
            }
            if (unitKind == AstralSpireUnitKind.CHEMICAL_FUEL || unitKind == AstralSpireUnitKind.COOLANT) {
                unit.dumpChemicalRadiation();
            }
            unit.notifyControllerOnRemoval();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AstralSpireUnitBlockEntity(ModBlockEntities.getSpireUnitType(unitKind), pos, state, unitKind);
    }
}
