package com.example.buttermod.network;

import com.example.buttermod.ButterMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CowonculusAtmospherePayload(int skyMode, float butterfog, float shake) implements CustomPacketPayload {
    public static final int SKY_NORMAL = 0;
    public static final int SKY_DARK = 1;
    public static final int SKY_PURPLE = 2;

    public static final Type<CowonculusAtmospherePayload> TYPE = new Type<>(ButterMod.id("cowonculus_atmosphere"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CowonculusAtmospherePayload> STREAM_CODEC = StreamCodec
            .composite(
                    ByteBufCodecs.VAR_INT, CowonculusAtmospherePayload::skyMode,
                    ByteBufCodecs.FLOAT, CowonculusAtmospherePayload::butterfog,
                    ByteBufCodecs.FLOAT, CowonculusAtmospherePayload::shake,
                    CowonculusAtmospherePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}