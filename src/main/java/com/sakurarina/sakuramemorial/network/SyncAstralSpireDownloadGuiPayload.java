package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.menu.AstralSpireDownloadMenu;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireDownloadConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Server-to-client snapshot sync payload for {@link AstralSpireDownloadMenu}.
 */
public record SyncAstralSpireDownloadGuiPayload(
        int containerId,
        AstralSpireDownloadConfig configSnapshot,
        boolean hasCoolantUnit,
        boolean hasSolidFuelUnit,
        boolean hasFluidFuelUnit,
        boolean hasChemicalFuelUnit,
        boolean mekLoaded,
        boolean appMekLoaded,
        boolean genesisCoolantDisabled,
        List<ItemStack> solidFilters
) implements CustomPacketPayload {

    public static final Type<SyncAstralSpireDownloadGuiPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "sync_astral_spire_download_gui"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncAstralSpireDownloadGuiPayload> STREAM_CODEC =
            StreamCodec.of(SyncAstralSpireDownloadGuiPayload::encode, SyncAstralSpireDownloadGuiPayload::decode);

    private static void encode(RegistryFriendlyByteBuf buf, SyncAstralSpireDownloadGuiPayload p) {
        buf.writeVarInt(p.containerId);
        p.configSnapshot.encodeScalars(buf);
        buf.writeBoolean(p.hasCoolantUnit);
        buf.writeBoolean(p.hasSolidFuelUnit);
        buf.writeBoolean(p.hasFluidFuelUnit);
        buf.writeBoolean(p.hasChemicalFuelUnit);
        buf.writeBoolean(p.mekLoaded);
        buf.writeBoolean(p.appMekLoaded);
        buf.writeBoolean(p.genesisCoolantDisabled);
        for (int i = 0; i < AstralSpireDownloadConfig.SOLID_FILTER_SLOTS; i++) {
            ItemStack st = i < p.solidFilters.size() ? p.solidFilters.get(i) : ItemStack.EMPTY;
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, st);
        }
    }

    private static SyncAstralSpireDownloadGuiPayload decode(RegistryFriendlyByteBuf buf) {
        int id = buf.readVarInt();
        AstralSpireDownloadConfig cfg = new AstralSpireDownloadConfig();
        cfg.decodeScalars(buf);
        boolean hasCool = buf.readBoolean();
        boolean hasSolid = buf.readBoolean();
        boolean hasFluid = buf.readBoolean();
        boolean hasChem = buf.readBoolean();
        boolean mek = buf.readBoolean();
        boolean appMek = buf.readBoolean();
        boolean genCoolOff = buf.readBoolean();
        List<ItemStack> filters = new ArrayList<>(AstralSpireDownloadConfig.SOLID_FILTER_SLOTS);
        for (int i = 0; i < AstralSpireDownloadConfig.SOLID_FILTER_SLOTS; i++) {
            ItemStack st = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
            cfg.setSolidFilter(i, st);
            filters.add(st);
        }
        return new SyncAstralSpireDownloadGuiPayload(
                id, cfg, hasCool, hasSolid, hasFluid, hasChem, mek, appMek, genCoolOff, filters);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncAstralSpireDownloadGuiPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            var player = Minecraft.getInstance().player;
            if (player != null && player.containerMenu instanceof AstralSpireDownloadMenu menu
                    && menu.containerId == payload.containerId) {
                menu.applySync(payload);
            }
        });
    }
}
