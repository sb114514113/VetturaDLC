/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.antaurora.vettura.vehicle.PickupTruckEntity
 *  com.antaurora.vettura.vehicle.physics.VehiclePhysics
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.entity.Entity
 */
package com.antaurora.vetturaopreplay.client;

import com.antaurora.vettura.vehicle.PickupTruckEntity;
import com.antaurora.vettura.vehicle.physics.VehiclePhysics;
import com.antaurora.vetturaopreplay.Snapshot;
import com.antaurora.vetturaopreplay.net.OpNet;
import java.util.ArrayDeque;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

public final class ClientRec {
    private static final ArrayDeque<byte[]> PENDING = new ArrayDeque();
    private static UUID vehicle;
    private static int wheels;
    private static int sent;
    private static long startedAt;

    private ClientRec() {
    }

    public static boolean active() {
        return vehicle != null;
    }

    public static void capture(PickupTruckEntity truck, Snapshot snapshot) {
        UUID v = vehicle;
        if (v == null || !v.equals(truck.m_20148_()) || wheels <= 0 || snapshot == null) {
            return;
        }
        if (PENDING.size() >= 8) {
            return;
        }
        PENDING.addLast(Snapshot.encode(snapshot, wheels));
    }

    public static void toggle() {
        if (ClientRec.active()) {
            ClientRec.stop();
        } else {
            ClientRec.start();
        }
    }

    private static void start() {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer player = mc.f_91074_;
        if (player == null) {
            return;
        }
        Entity entity = player.m_20202_();
        if (!(entity instanceof PickupTruckEntity)) {
            ClientRec.hint("\u5148\u5750\u5230\u9a7e\u9a76\u4f4d\uff0c\u518d\u6309 F8 \u5f00\u59cb\u5f55\u5236");
            return;
        }
        PickupTruckEntity truck = (PickupTruckEntity)entity;
        if (truck.seatOf((Entity)player) != 0) {
            ClientRec.hint("\u8981\u5750\u5728 0 \u53f7\u9a7e\u9a76\u4f4d\u624d\u80fd\u5f55\u5236");
            return;
        }
        VehiclePhysics p = truck.devPhysics();
        if (p == null) {
            ClientRec.hint("\u8f66\u8f86\u7269\u7406\u8fd8\u6ca1\u5c31\u7eea\uff0c\u8fc7\u4e00\u79d2\u518d\u6309");
            return;
        }
        if (mc.m_91403_() == null) {
            return;
        }
        PENDING.clear();
        sent = 0;
        startedAt = System.currentTimeMillis();
        vehicle = truck.m_20148_();
        wheels = p.travel.length;
        OpNet.toServer((Object)new OpNet.RecStart(truck.m_20148_(), truck.m_20185_(), truck.m_20186_(), truck.m_20189_(), truck.m_146908_(), wheels));
        ClientRec.hint("\u25cf \u6b63\u5728\u5f55\u5236\u6574\u8f66\u72b6\u6001\uff0c\u518d\u6309 F8 \u7ed3\u675f");
    }

    public static void stop() {
        if (vehicle == null) {
            return;
        }
        ClientRec.flush();
        vehicle = null;
        PENDING.clear();
        OpNet.toServer((Object)new OpNet.RecStop());
    }

    public static void tick() {
        PickupTruckEntity truck;
        Entity entity;
        if (vehicle == null) {
            return;
        }
        LocalPlayer player = Minecraft.m_91087_().f_91074_;
        if (player == null || !((entity = player.m_20202_()) instanceof PickupTruckEntity) || !vehicle.equals((truck = (PickupTruckEntity)entity).m_20148_()) || truck.seatOf((Entity)player) != 0) {
            ClientRec.stop();
            return;
        }
        ClientRec.flush();
    }

    private static void flush() {
        while (!PENDING.isEmpty()) {
            OpNet.toServer((Object)new OpNet.RecSample(PENDING.pollFirst()));
            ++sent;
        }
    }

    public static int ticks() {
        return sent;
    }

    private static void hint(String text) {
        LocalPlayer player = Minecraft.m_91087_().f_91074_;
        if (player != null) {
            player.m_5661_((Component)Component.m_237113_((String)("[\u590d\u523b] " + text)), true);
        }
    }
}

