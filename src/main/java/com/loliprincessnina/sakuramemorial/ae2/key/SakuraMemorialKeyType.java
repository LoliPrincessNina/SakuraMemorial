package com.loliprincessnina.sakuramemorial.ae2.key;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;

/**
 * AEKeyType for {@link SakuraMemorialKey}.
 */
public final class SakuraMemorialKeyType extends AEKeyType {

    public static final int AMOUNT_UNIT = 1000;
    public static final SakuraMemorialKeyType INSTANCE = new SakuraMemorialKeyType();

    private SakuraMemorialKeyType() {
        super(
                SakuraMemorialKey.TYPE_ID,
                SakuraMemorialKey.class,
                Component.translatable("key_type." + SakuraMemorial.MOD_ID + ".memorial_key")
        );
    }

    @Override
    public MapCodec<? extends AEKey> codec() {
        return SakuraMemorialKey.MAP_CODEC;
    }

    @Override
    public int getAmountPerByte() {
        return 8 * AMOUNT_UNIT;
    }

    @Override
    public int getAmountPerOperation() {
        return AMOUNT_UNIT;
    }

    @Override
    public int getAmountPerUnit() {
        return AMOUNT_UNIT;
    }

    @Override
    public String getUnitSymbol() {
        return "U";
    }

    @Override
    public AEKey readFromPacket(RegistryFriendlyByteBuf input) {
        return SakuraMemorialKey.fromOrdinal(input.readVarInt());
    }
}
