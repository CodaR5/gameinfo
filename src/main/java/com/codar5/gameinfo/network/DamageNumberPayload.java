package com.codar5.gameinfo.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record DamageNumberPayload(double x, double y, double z, float amount)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<DamageNumberPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    Identifier.fromNamespaceAndPath("gameinfo", "damage_number")
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, DamageNumberPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE, DamageNumberPayload::x,
                    ByteBufCodecs.DOUBLE, DamageNumberPayload::y,
                    ByteBufCodecs.DOUBLE, DamageNumberPayload::z,
                    ByteBufCodecs.FLOAT, DamageNumberPayload::amount,
                    DamageNumberPayload::new
            );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
