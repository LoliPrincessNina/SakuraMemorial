package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.menu.AstralSpireDownloadMenu;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireDownloadConfig;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Sets or clears a ghost whitelist filter slot in {@link AstralSpireDownloadMenu}, supporting both
 * carried cursor clicks ({@code directId == null}) and direct JEI ghost drops ({@code directId != null}).
 * Category: {@code 0 = Solid Fuel}, {@code 1 = Fluid Fuel}, {@code 2 = Chemical Fuel}.
 */
public record SetAstralSpireDownloadFilterPayload(
        int containerId,
        int category,
        int slotIndex,
        boolean clear,
        @Nullable ResourceLocation directId
) implements CustomPacketPayload {

    public static final int CAT_SOLID = 0;
    public static final int CAT_FLUID = 1;
    public static final int CAT_CHEMICAL = 2;

    public SetAstralSpireDownloadFilterPayload(int containerId, int category, int slotIndex, boolean clear) {
        this(containerId, category, slotIndex, clear, null);
    }

    public static final Type<SetAstralSpireDownloadFilterPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "set_astral_spire_download_filter"));

    public static final StreamCodec<FriendlyByteBuf, SetAstralSpireDownloadFilterPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, p) -> {
                        buf.writeVarInt(p.containerId);
                        buf.writeVarInt(p.category);
                        buf.writeVarInt(p.slotIndex);
                        buf.writeBoolean(p.clear);
                        buf.writeBoolean(p.directId != null);
                        if (p.directId != null) {
                            buf.writeResourceLocation(p.directId);
                        }
                    },
                    buf -> new SetAstralSpireDownloadFilterPayload(
                            buf.readVarInt(),
                            buf.readVarInt(),
                            buf.readVarInt(),
                            buf.readBoolean(),
                            buf.readBoolean() ? buf.readResourceLocation() : null
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetAstralSpireDownloadFilterPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            if (!(sp.containerMenu instanceof AstralSpireDownloadMenu menu)
                    || menu.containerId != payload.containerId) return;

            var be = menu.getBlockEntity();
            AstralSpireDownloadConfig cfg = be.getDownloadConfig();
            ItemStack carried = menu.getCarried();

            if (payload.category == CAT_SOLID && payload.slotIndex >= 0 && payload.slotIndex < AstralSpireDownloadConfig.SOLID_FILTER_SLOTS) {
                if (payload.clear) {
                    cfg.setSolidFilter(payload.slotIndex, ItemStack.EMPTY);
                } else if (payload.directId != null) {
                    Item item = BuiltInRegistries.ITEM.get(payload.directId);
                    if (item != Items.AIR) {
                        ItemStack candidate = new ItemStack(item, 1);
                        if (AstralSpireFuelHelper.isAllowedSolidFuel(candidate)) {
                            cfg.setSolidFilter(payload.slotIndex, candidate);
                        }
                    }
                } else if (carried.isEmpty()) {
                    cfg.setSolidFilter(payload.slotIndex, ItemStack.EMPTY);
                } else if (AstralSpireFuelHelper.isAllowedSolidFuel(carried)) {
                    cfg.setSolidFilter(payload.slotIndex, carried.copyWithCount(1));
                }
            } else if (payload.category == CAT_FLUID && payload.slotIndex >= 0 && payload.slotIndex < AstralSpireDownloadConfig.FLUID_FILTER_SLOTS) {
                if (payload.clear) {
                    cfg.setFluidFilter(payload.slotIndex, null);
                } else if (payload.directId != null) {
                    Fluid f = BuiltInRegistries.FLUID.get(payload.directId);
                    if (f != Fluids.EMPTY && AstralSpireFuelHelper.isAllowedFluidFuel(new FluidStack(f, 1000))) {
                        cfg.setFluidFilter(payload.slotIndex, payload.directId);
                    }
                } else if (carried.isEmpty()) {
                    cfg.setFluidFilter(payload.slotIndex, null);
                } else {
                    Optional<FluidStack> opt = FluidUtil.getFluidContained(carried);
                    if (opt.isPresent() && AstralSpireFuelHelper.isAllowedFluidFuel(opt.get())) {
                        ResourceLocation fid = BuiltInRegistries.FLUID.getKey(opt.get().getFluid());
                        cfg.setFluidFilter(payload.slotIndex, fid);
                    }
                }
            } else if (payload.category == CAT_CHEMICAL && payload.slotIndex >= 0 && payload.slotIndex < AstralSpireDownloadConfig.CHEMICAL_FILTER_SLOTS) {
                if (payload.clear) {
                    cfg.setChemicalFilter(payload.slotIndex, null);
                } else if (payload.directId != null) {
                    if (PhasorChemicalBridge.isAllowedSpireChemicalFuel(payload.directId)) {
                        cfg.setChemicalFilter(payload.slotIndex, payload.directId);
                    }
                } else if (carried.isEmpty()) {
                    cfg.setChemicalFilter(payload.slotIndex, null);
                } else {
                    ResourceLocation cid = PhasorChemicalBridge.getContainedChemicalId(carried);
                    if (cid != null && PhasorChemicalBridge.isAllowedSpireChemicalFuel(cid)) {
                        cfg.setChemicalFilter(payload.slotIndex, cid);
                    }
                }
            }

            be.markDownloadConfigChanged();
            menu.forceSyncToPlayer(sp);
        });
    }
}
