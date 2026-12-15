/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.antaurora.vettura.vehicle.PickupTruckEntity
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 */
package com.antaurora.vetturaopreplay;

import com.antaurora.vettura.vehicle.PickupTruckEntity;
import com.antaurora.vetturaopreplay.Clip;
import com.antaurora.vetturaopreplay.ClipBinding;
import com.antaurora.vetturaopreplay.ClipStore;
import com.antaurora.vetturaopreplay.OpConfig;
import com.antaurora.vetturaopreplay.PlaySessions;
import com.antaurora.vetturaopreplay.PlayerModes;
import com.antaurora.vetturaopreplay.Snapshot;
import com.antaurora.vetturaopreplay.net.OpNet;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class RecSessions {
    private static final Map<UUID, Session> BY_PLAYER = new HashMap<UUID, Session>();
    private static final int MIN_TICKS = 20;
    private static final int STALL_TICKS = 100;

    private RecSessions() {
    }

    public static boolean recording(ServerPlayer player) {
        return player != null && BY_PLAYER.containsKey(player.m_20148_());
    }

    public static void start(ServerPlayer player, OpNet.RecStart msg) {
        PickupTruckEntity truck;
        if (player == null) {
            return;
        }
        if (BY_PLAYER.containsKey(player.m_20148_())) {
            RecSessions.stop(player);
        }
        if (PlaySessions.activeOnVehicle(msg.vehicle())) {
            RecSessions.msg(player, "\u8fd9\u53f0\u8f66\u6b63\u5728\u65e0\u4eba\u590d\u523b\uff0c\u5148\u7b49\u5b83\u8dd1\u5b8c\u6216\u6309 F7 \u505c\u4e0b");
            return;
        }
        ServerLevel level = player.m_284548_();
        Entity entity = level.m_8791_(msg.vehicle());
        if (!(entity instanceof PickupTruckEntity) || (truck = (PickupTruckEntity)entity).m_213877_()) {
            RecSessions.msg(player, "\u627e\u4e0d\u5230\u90a3\u53f0\u8f66\uff0c\u5148\u4e0a\u8f66\u518d\u6309 F8");
            return;
        }
        if (truck.seatOf((Entity)player) != 0) {
            RecSessions.msg(player, "\u8981\u5750\u5728 0 \u53f7\u9a7e\u9a76\u4f4d\u624d\u80fd\u5f55\u5236");
            return;
        }
        if (truck.devPhysics() == null) {
            RecSessions.msg(player, "\u8f66\u8f86\u7269\u7406\u8fd8\u6ca1\u5c31\u7eea\uff0c\u8fc7\u4e00\u79d2\u518d\u6309");
            return;
        }
        if (msg.wheels() <= 0) {
            RecSessions.msg(player, "\u8fd9\u53f0\u8f66\u6ca1\u6709\u8f6e\u5b50\u6570\u636e\uff0c\u5f55\u4e0d\u4e86\u6574\u8f66\u72b6\u6001");
            return;
        }
        Session s = new Session();
        s.playerId = player.m_20148_();
        s.vehicleId = msg.vehicle();
        s.level = level;
        s.clip.vehicle = BuiltInRegistries.f_256780_.m_7981_((Object)truck.m_6095_()).toString();
        s.clip.uid = truck.m_20148_().toString();
        s.clip.dim = level.m_46472_().m_135782_().toString();
        s.clip.wheels = msg.wheels();
        s.clip.x = msg.x();
        s.clip.y = msg.y();
        s.clip.z = msg.z();
        s.clip.yaw = msg.yaw();
        s.clip.created = System.currentTimeMillis();
        s.clip.id = "clip-" + s.clip.created;
        s.clip.name = Clip.defaultName(s.clip.created);
        ItemStack held = ClipBinding.heldReplayItem((Player)player);
        if (held != null) {
            UUID bound = ClipBinding.bound(held);
            if (bound == null) {
                ClipBinding.bind(held, truck);
                RecSessions.msg(player, "\u8fd9\u6bb5\u5f55\u5b8c\u5c31\u5f52\u8fd9\u4e2a\u590d\u523b\u5668\u4e86\uff08\u5df2\u7ed1\u5b9a\u5230\u8fd9\u53f0\u8f66\uff09");
            } else if (!bound.equals(truck.m_20148_())) {
                RecSessions.msg(player, "\u624b\u4e0a\u7684\u590d\u523b\u5668\u7ed1\u7684\u662f\u53e6\u4e00\u53f0\u8f66\uff0c\u8fd9\u6bb5\u7167\u6837\u5f55\uff0c\u4f46\u5b83\u653e\u4e0d\u4e86");
            }
        }
        s.lastX = msg.x();
        s.lastZ = msg.z();
        s.lastSample = level.m_46467_();
        BY_PLAYER.put(player.m_20148_(), s);
        RecSessions.msg(player, "\u25cf \u5f00\u59cb\u5f55\u5236\u6574\u8f66\u72b6\u6001\uff08" + s.clip.wheels + " \u8f6e \u00b7 \u4e0a\u9650 " + Clip.clockOf(OpConfig.maxTicks()) + "\uff09\uff0c\u518d\u6309 F8 \u7ed3\u675f");
    }

    public static void sample(ServerPlayer player, byte[] frame) {
        PickupTruckEntity truck;
        if (player == null || frame == null) {
            return;
        }
        Session s = BY_PLAYER.get(player.m_20148_());
        if (s == null) {
            return;
        }
        if (s.ticks >= OpConfig.maxTicks()) {
            RecSessions.finish(player, s, "\u5230\u8fbe\u65f6\u957f\u4e0a\u9650");
            return;
        }
        if (frame.length != Snapshot.bytes(s.clip.wheels)) {
            return;
        }
        Entity entity = s.level.m_8791_(s.vehicleId);
        if (!(entity instanceof PickupTruckEntity) || (truck = (PickupTruckEntity)entity).m_213877_()) {
            RecSessions.finish(player, s, "\u8f66\u8f86\u4e0d\u5728\u4e86");
            return;
        }
        s.data.write(frame, 0, frame.length);
        ++s.ticks;
        s.lastSample = s.level.m_46467_();
        double dx = truck.m_20185_() - s.lastX;
        double dz = truck.m_20189_() - s.lastZ;
        double step = Math.sqrt(dx * dx + dz * dz);
        if (step < 50.0) {
            s.distance += step;
        }
        s.speed = step * 20.0 * 3.6;
        s.lastX = truck.m_20185_();
        s.lastZ = truck.m_20189_();
    }

    public static void stop(ServerPlayer player) {
        if (player == null) {
            return;
        }
        Session s = BY_PLAYER.get(player.m_20148_());
        if (s != null) {
            RecSessions.finish(player, s, "\u7ed3\u675f\u5f55\u5236");
        }
    }

    private static void finish(ServerPlayer player, Session s, String reason) {
        BY_PLAYER.remove(s.playerId);
        Clip c = s.clip;
        c.frames = s.ticks;
        c.data = s.data.toByteArray();
        c.distance = s.distance;
        if (s.ticks < 20) {
            RecSessions.msg(player, "\u53ea\u5f55\u5230 " + s.ticks + " \u523b\uff0c\u592a\u77ed\uff0c\u5df2\u4e22\u5f03");
            return;
        }
        if (ClipStore.save(player.m_20194_(), c) != null) {
            RecSessions.msg(player, "\u5df2\u4fdd\u5b58\u6574\u8f66\u72b6\u6001\uff1a" + c.name + " \u00b7 " + c.clock() + " \u00b7 " + Math.round(c.distance) + " \u683c \u00b7 " + c.frames + " \u5e27\uff08" + reason + "\uff09");
        } else {
            RecSessions.msg(player, "\u4fdd\u5b58\u5931\u8d25\uff0c\u770b\u770b\u670d\u52a1\u7aef\u65e5\u5fd7");
        }
    }

    public static void tickServer(MinecraftServer server) {
        if (BY_PLAYER.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Session>> it = BY_PLAYER.entrySet().iterator();
        while (it.hasNext()) {
            PickupTruckEntity truck;
            Session s = it.next().getValue();
            ServerPlayer player = server.m_6846_().m_11259_(s.playerId);
            if (player == null) {
                it.remove();
                continue;
            }
            Entity entity = s.level.m_8791_(s.vehicleId);
            if (!(entity instanceof PickupTruckEntity) || (truck = (PickupTruckEntity)entity).m_213877_()) {
                it.remove();
                RecSessions.msg(player, "\u5f55\u5236\u4e2d\u6b62\uff1a\u8f66\u8f86\u4e0d\u5728\u4e86");
                continue;
            }
            if (truck.m_6688_() != player) {
                RecSessions.finish(player, s, "\u5df2\u79bb\u5f00\u9a7e\u9a76\u4f4d");
                continue;
            }
            if (s.level.m_46467_() - s.lastSample > 100L) {
                RecSessions.finish(player, s, "\u5ba2\u6237\u7aef\u65ad\u6d41");
                continue;
            }
            if (--s.statusCooldown > 0) continue;
            s.statusCooldown = 4;
            OpNet.toPlayer(player, (Object)new OpNet.Status(truck.m_19879_(), 1, s.clip.name, 0, 0, false, (float)s.speed, 0.0f, (float)s.distance, s.ticks));
        }
    }

    public static void delete(ServerPlayer player, UUID vehicle, String id) {
        if (player == null) {
            return;
        }
        if (ClipStore.delete(player.m_20194_(), id)) {
            RecSessions.msg(player, "\u5df2\u5220\u9664\u8fd9\u6bb5\u590d\u523b");
        }
        RecSessions.sendList(player, vehicle);
    }

    public static void sendList(ServerPlayer player, UUID vehicle) {
        if (player == null) {
            return;
        }
        ArrayList<Clip> out = new ArrayList<Clip>();
        String want = vehicle == null ? "" : vehicle.toString();
        for (Clip c : ClipStore.list(player.m_20194_())) {
            if (!want.isEmpty() && !c.uid.equals(want)) continue;
            out.add(c);
        }
        OpNet.toPlayer(player, (Object)new OpNet.ModeState(PlayerModes.selfDrive(player.m_20148_())));
        OpNet.toPlayer(player, (Object)OpNet.ClipList.of(out));
    }

    static void msg(ServerPlayer player, String text) {
        if (player != null) {
            player.m_213846_((Component)Component.m_237113_((String)("[\u590d\u523b] " + text)));
        }
    }

    static final class Session {
        UUID playerId;
        UUID vehicleId;
        ServerLevel level;
        Clip clip = new Clip();
        ByteArrayOutputStream data = new ByteArrayOutputStream(65536);
        int ticks;
        double distance;
        double speed;
        double lastX;
        double lastZ;
        long lastSample;
        int statusCooldown;

        Session() {
        }
    }
}

