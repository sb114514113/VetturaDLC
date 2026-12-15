/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraftforge.network.NetworkRegistry$ChannelBuilder
 *  net.minecraftforge.network.simple.SimpleChannel
 */
package com.antaurora.vetturaremote.net;

import com.antaurora.vetturaremote.net.RemoteInput;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class RemotePackets {
    private static final String PROTOCOL = "2";
    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder.named((ResourceLocation)new ResourceLocation("vettura_remote", "main")).networkProtocolVersion(() -> "2").clientAcceptedVersions("2"::equals).serverAcceptedVersions("2"::equals).simpleChannel();

    private RemotePackets() {
    }

    public static void register() {
        CHANNEL.messageBuilder(RemoteInput.class, 0).encoder(RemoteInput::encode).decoder(RemoteInput::new).consumerMainThread(RemoteInput::handle).add();
    }

    public static void send(RemoteInput message) {
        CHANNEL.sendToServer((Object)message);
    }
}

