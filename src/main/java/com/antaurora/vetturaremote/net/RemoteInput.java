/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package com.antaurora.vetturaremote.net;

import com.antaurora.vetturaremote.RemoteControlServer;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public record RemoteInput(UUID vehicle, float steer, float throttle, float brake, boolean handbrake, int shift) {
    public RemoteInput(FriendlyByteBuf buf) {
        this(buf.m_130259_(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readBoolean(), buf.readByte());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.m_130077_(this.vehicle);
        buf.writeFloat(this.steer);
        buf.writeFloat(this.throttle);
        buf.writeFloat(this.brake);
        buf.writeBoolean(this.handbrake);
        buf.writeByte(this.shift);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender != null) {
                RemoteControlServer.accept(sender, this);
            }
        });
        context.setPacketHandled(true);
    }
}

