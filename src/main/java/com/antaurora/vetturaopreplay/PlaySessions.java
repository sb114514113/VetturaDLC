/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.antaurora.vettura.vehicle.PickupTruckEntity
 *  com.antaurora.vettura.vehicle.physics.VehiclePhysics
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 */
package com.antaurora.vetturaopreplay;

import com.antaurora.vettura.vehicle.PickupTruckEntity;
import com.antaurora.vettura.vehicle.physics.VehiclePhysics;
import com.antaurora.vetturaopreplay.Clip;
import com.antaurora.vetturaopreplay.ClipBinding;
import com.antaurora.vetturaopreplay.ClipStore;
import com.antaurora.vetturaopreplay.OpConfig;
import com.antaurora.vetturaopreplay.PlayerModes;
import com.antaurora.vetturaopreplay.RecSessions;
import com.antaurora.vetturaopreplay.Snapshot;
import com.antaurora.vetturaopreplay.net.OpNet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class PlaySessions {
    private static final Map<UUID, Session> BY_VEHICLE = new HashMap<UUID, Session>();
    private static final int STALL_TICKS = 40;
    private static final int DRIVER_STALL = 120;
    private static final int CHUNK = 100;
    private static final double NOTIFY_RADIUS = 64.0;
    private static final Random RAND = new Random();

    private PlaySessions() {
    }

    public static boolean activeOnVehicle(UUID id) {
        return BY_VEHICLE.containsKey(id);
    }

    public static void openGui(ServerPlayer player, ItemStack stack) {
        if (player == null) {
            return;
        }
        PickupTruckEntity truck = PlaySessions.targetTruck(player);
        if (truck == null) {
            PlaySessions.msg(player, "\u8eab\u8fb9 " + OpConfig.pickRadius() + " \u683c\u5185\u6ca1\u6709\u8f66\uff0c\u9760\u8fd1\u70b9\u518d\u53f3\u952e");
            return;
        }
        if (stack != null && !PlaySessions.ensureBound(player, stack, truck)) {
            return;
        }
        OpNet.toPlayer(player, (Object)new OpNet.OpenGui(truck.m_20148_(), truck.m_7755_().getString()));
        OpNet.toPlayer(player, (Object)new OpNet.ModeState(PlayerModes.selfDrive(player.m_20148_())));
        RecSessions.sendList(player, truck.m_20148_());
    }

    public static void quickPlay(ServerPlayer player, ItemStack stack) {
        if (player == null || stack == null) {
            return;
        }
        PickupTruckEntity truck = PlaySessions.targetTruck(player);
        if (truck == null) {
            PlaySessions.msg(player, "\u8eab\u8fb9 " + OpConfig.pickRadius() + " \u683c\u5185\u6ca1\u6709\u53ef\u7528\u7684\u8f66\uff08\u9a7e\u9a76\u4f4d\u8981\u7a7a\u7740\uff0c\u522b\u7684\u5ea7\u4f4d\u968f\u610f\uff09");
            return;
        }
        if (!PlaySessions.ensureBound(player, stack, truck)) {
            return;
        }
        Clip c = PlaySessions.nearestOf(player.m_284548_(), truck);
        if (c == null) {
            PlaySessions.msg(player, "\u8fd9\u53f0\u8f66\u8fd8\u6ca1\u6709\u590d\u523b\u8282\u70b9\u3002\u5750\u8fdb\u9a7e\u9a76\u4f4d\u6309 F8 \u5f55\u4e00\u6bb5\uff0c\u5f55\u5236\u8d77\u70b9\u5c31\u662f\u8282\u70b9");
            return;
        }
        double dist = PlaySessions.horizontal(truck.m_20185_(), truck.m_20189_(), c.x, c.z);
        int radius = OpConfig.nodeRadius();
        if (radius > 0 && dist > (double)radius) {
            PlaySessions.msg(player, "\u300c" + c.name + "\u300d\u7684\u8282\u70b9\u5728 " + PlaySessions.bearing(c.x - truck.m_20185_(), c.z - truck.m_20189_()) + " \u65b9\u5411 " + Math.round(dist) + " \u683c\u5916\uff0c\u5148\u628a\u8f66\u5f00\u8fdb " + radius + " \u683c\u518d\u6309");
            return;
        }
        PlaySessions.startAt(player, truck, c, false);
    }

    private static boolean ensureBound(ServerPlayer player, ItemStack stack, PickupTruckEntity truck) {
        UUID bound = ClipBinding.bound(stack);
        if (bound == null) {
            ClipBinding.bind(stack, truck);
            PlaySessions.msg(player, "\u8fd9\u4e2a\u590d\u523b\u5668\u5f52\u300c" + truck.m_7755_().getString() + "\u300d\u4e86\uff0c\u4ee5\u540e\u5b83\u53ea\u653e\u8fd9\u53f0\u8f66");
            return true;
        }
        if (bound.equals(truck.m_20148_())) {
            return true;
        }
        Entity old = player.m_284548_().m_8791_(bound);
        if (old instanceof PickupTruckEntity) {
            PlaySessions.msg(player, "\u8fd9\u4e2a\u590d\u523b\u5668\u7ed1\u7684\u662f\u300c" + ClipBinding.boundName(stack) + "\u300d\uff0c\u4e0d\u662f\u773c\u524d\u8fd9\u53f0");
            return false;
        }
        ClipBinding.bind(stack, truck);
        PlaySessions.msg(player, "\u539f\u6765\u7ed1\u7684\u90a3\u53f0\u8f66\u627e\u4e0d\u5230\u4e86\uff0c\u5df2\u6539\u7ed1\u5230\u8fd9\u53f0");
        return true;
    }

    public static boolean startOnVehicle(ServerPlayer player, UUID vehicleId, String clipId, boolean loop) {
        PickupTruckEntity truck;
        if (player == null || player.m_20194_() == null || vehicleId == null) {
            return false;
        }
        Entity e = player.m_284548_().m_8791_(vehicleId);
        if (!(e instanceof PickupTruckEntity) || (truck = (PickupTruckEntity)e).m_213877_()) {
            PlaySessions.msg(player, "\u8f66\u4e0d\u5728\u4e86\uff0c\u91cd\u65b0\u53f3\u952e\u4e00\u6b21");
            return false;
        }
        double reach = (double)OpConfig.pickRadius() + 16.0;
        if (truck.m_20280_((Entity)player) > reach * reach) {
            PlaySessions.msg(player, "\u79bb\u90a3\u53f0\u8f66\u592a\u8fdc\u4e86");
            return false;
        }
        Clip c = ClipStore.byId(player.m_20194_(), clipId);
        if (c == null) {
            PlaySessions.msg(player, "\u627e\u4e0d\u5230\u8fd9\u6bb5\u590d\u523b\uff1a" + clipId);
            return false;
        }
        return PlaySessions.startAt(player, truck, c, loop);
    }

    public static void stopOnVehicle(ServerPlayer player, UUID vehicleId) {
        if (player == null || vehicleId == null) {
            return;
        }
        Session s = BY_VEHICLE.get(vehicleId);
        if (s == null) {
            PlaySessions.msg(player, "\u8fd9\u53f0\u8f66\u73b0\u5728\u6ca1\u5728\u590d\u523b");
            return;
        }
        PlaySessions.stopSession(s, "\u4f60\u63a5\u7ba1\u4e86\uff0c\u590d\u523b\u7ed3\u675f");
    }

    private static Clip nearestOf(ServerLevel level, PickupTruckEntity truck) {
        UUID self = truck.m_20148_();
        Clip best = null;
        double bd = Double.MAX_VALUE;
        String dim = level.m_46472_().m_135782_().toString();
        for (Clip c : ClipStore.list(level.m_7654_())) {
            double dz;
            double dx;
            double d;
            if (!c.dim.isEmpty() && !c.dim.equals(dim) || !c.uid.isEmpty() && !c.uid.equals(self.toString()) || !((d = (dx = c.x - truck.m_20185_()) * dx + (dz = c.z - truck.m_20189_()) * dz) < bd)) continue;
            bd = d;
            best = c;
        }
        return best;
    }

    public static boolean startAt(ServerPlayer player, PickupTruckEntity truck, Clip c, boolean loop) {
        ServerLevel level = (ServerLevel)truck.m_9236_();
        if (!c.dim.isEmpty() && !c.dim.equals(level.m_46472_().m_135782_().toString())) {
            PlaySessions.msg(player, "\u8fd9\u6bb5\u662f\u5728 " + c.dim + " \u5f55\u7684\uff0c\u8bf7\u5230\u90a3\u4e2a\u7ef4\u5ea6\u518d\u653e");
            return false;
        }
        ItemStack held = ClipBinding.heldReplayItem((Player)player);
        if (held != null) {
            UUID bound = ClipBinding.bound(held);
            if (bound == null) {
                ClipBinding.bind(held, truck);
                PlaySessions.msg(player, "\u8fd9\u4e2a\u590d\u523b\u5668\u5f52\u300c" + truck.m_7755_().getString() + "\u300d\u4e86");
            } else if (!bound.equals(truck.m_20148_())) {
                PlaySessions.msg(player, "\u8fd9\u4e2a\u590d\u523b\u5668\u7ed1\u7684\u662f\u300c" + ClipBinding.boundName(held) + "\u300d\uff0c\u53ea\u8ba4\u90a3\u4e00\u53f0\u8f66");
                return false;
            }
        }
        if (c.uid.isEmpty()) {
            PlaySessions.msg(player, "\u8fd9\u6bb5\u662f\u65e7\u683c\u5f0f\u5f55\u7684\uff0c\u6ca1\u6709\u8f66\u8f86\u7ed1\u5b9a\u4fe1\u606f\uff0c\u91cd\u5f55\u4e00\u6bb5");
            return false;
        }
        if (!c.uid.equals(truck.m_20148_().toString())) {
            PlaySessions.msg(player, "\u8fd9\u6bb5\u4e0d\u662f\u8fd9\u53f0\u8f66\u5f55\u7684\uff08\u662f\u53e6\u4e00\u53f0\u540c\u578b\u53f7\u7684\u8f66\uff09\uff0c\u590d\u523b\u5668\u8ba4\u8f66\u4e0d\u8ba4\u578b\u53f7");
            return false;
        }
        String clipErr = PlaySessions.checkClip(level, truck, c);
        if (clipErr != null) {
            PlaySessions.msg(player, clipErr);
            return false;
        }
        ServerPlayer driver = null;
        if (truck.seated(0)) {
            LivingEntity occ = truck.m_6688_();
            if (!(occ instanceof ServerPlayer)) {
                PlaySessions.msg(player, "\u9a7e\u9a76\u4f4d\u6709\u4eba\uff0c\u8ba9\u5f00\u4e00\u4e0b");
                return false;
            }
            ServerPlayer dp = (ServerPlayer)occ;
            if (!PlayerModes.selfDrive(dp.m_20148_())) {
                PlaySessions.msg(player, "\u9a7e\u9a76\u4f4d\u5f97\u7a7a\u7740\u624d\u80fd\u590d\u523b\uff08\u5148\u5728\u804a\u5929\u6846\u8bf4\u300c\u6211\u8981\u81ea\u5df1\u590d\u523b\u9a7e\u9a76\u300d\u624d\u80fd\u81ea\u5df1\u5750\u8fdb\u53bb\uff09");
                return false;
            }
            if (!ClipBinding.gripping((Player)dp)) {
                PlaySessions.msg(player, "\u81ea\u5df1\u590d\u523b\u9a7e\u9a76\u5f97\u5148\u628a\u65b9\u5411\u76d8\u63e1\u4f4f\uff08\u5750\u8fdb\u53bb\u53f3\u952e\u90a3\u4e2a\u76d8\uff09\uff0c\u518d\u5f00");
                return false;
            }
            driver = dp;
        }
        double dist = PlaySessions.horizontal(truck.m_20185_(), truck.m_20189_(), c.x, c.z);
        int radius = OpConfig.nodeRadius();
        if (radius > 0 && dist > (double)radius) {
            PlaySessions.msg(player, "\u8fd8\u6ca1\u5230\u8282\u70b9\uff1a\u5dee " + Math.round(dist) + " \u683c\uff08\u8981\u6c42 " + radius + " \u683c\u5185\uff0c" + PlaySessions.bearing(c.x - truck.m_20185_(), c.z - truck.m_20189_()) + " \u65b9\u5411\uff09");
            return false;
        }
        VehiclePhysics p = truck.devPhysics();
        if (p == null) {
            PlaySessions.msg(player, "\u8f66\u8f86\u7269\u7406\u8fd8\u6ca1\u5c31\u7eea\uff0c\u7b49\u4e00\u4e0b\u518d\u8bd5");
            return false;
        }
        Session old = BY_VEHICLE.remove(truck.m_20148_());
        if (old != null) {
            PlaySessions.stopSession(old, null);
        }
        Session s = new Session();
        s.vehicleId = truck.m_20148_();
        s.level = level;
        s.clip = c;
        s.loop = loop;
        s.msgX = truck.m_20185_();
        s.msgY = truck.m_20186_();
        s.msgZ = truck.m_20189_();
        s.lastVehicleTick = level.m_46467_();
        s.lastProgAt = level.m_46467_();
        BY_VEHICLE.put(s.vehicleId, s);
        if (OpConfig.autoAlign()) {
            PlaySessions.align(truck, c);
        }
        s.lastX = truck.m_20185_();
        s.lastZ = truck.m_20189_();
        if (driver != null) {
            PlaySessions.beginDriver(s, driver, 0);
            PlaySessions.msg(player, "\u25b6 \u81ea\u5df1\u590d\u523b\u9a7e\u9a76\uff1a" + c.name + " \u00b7 " + c.clock() + " \u00b7 " + c.frames + " \u5e27" + (String)(driver == player ? "" : "\uff08" + driver.m_36316_().getName() + " \u5750\u8fdb\u53bb\uff09"));
        } else {
            PlaySessions.msg(player, "\u25b6 \u56de\u653e\u6574\u8f66\u72b6\u6001\uff1a" + c.name + " \u00b7 " + c.clock() + " \u00b7 " + c.frames + " \u5e27 \u00b7 " + Math.round(c.distance) + " \u683c" + (loop ? " \u00b7 \u5faa\u73af" : ""));
        }
        return true;
    }

    private static String checkClip(ServerLevel level, PickupTruckEntity truck, Clip c) {
        if (!c.dim.isEmpty() && !c.dim.equals(level.m_46472_().m_135782_().toString())) {
            return "\u8fd9\u6bb5\u662f\u5728 " + c.dim + " \u5f55\u7684\uff0c\u8bf7\u5230\u90a3\u4e2a\u7ef4\u5ea6\u518d\u653e";
        }
        if (truck.damage().wrecked()) {
            return "\u8fd9\u53f0\u8f66\u5df2\u7ecf\u62a5\u5e9f\u4e86\uff0c\u5148\u4fee\u4e00\u4e0b";
        }
        VehiclePhysics p = truck.devPhysics();
        if (p == null) {
            return "\u8f66\u8f86\u7269\u7406\u8fd8\u6ca1\u5c31\u7eea\uff0c\u7b49\u4e00\u4e0b\u518d\u8bd5";
        }
        if (c.wheels != p.travel.length) {
            return "\u8fd9\u6bb5\u662f " + c.wheels + " \u8f6e\u7684\u8f66\u5f55\u7684\uff0c\u773c\u524d\u8fd9\u53f0\u662f " + p.travel.length + " \u8f6e\uff0c\u5bf9\u4e0d\u4e0a";
        }
        if (c.frames <= 0) {
            return "\u8fd9\u6bb5\u662f\u7a7a\u7684";
        }
        return null;
    }

    private static void beginDriver(Session s, ServerPlayer driver, int from) {
        s.driver = driver;
        s.playId = RAND.nextLong();
        s.streamed = from;
        s.idx = Math.max(s.idx, from);
        s.lastProgAt = s.level.m_46467_();
        Entity e = s.level.m_8791_(s.vehicleId);
        OpNet.toPlayer(driver, (Object)new OpNet.PlayMeta(s.playId, e == null ? -1 : e.m_19879_(), s.clip.wheels, s.clip.frames, from, s.clip.name));
    }

    private static void endDriver(Session s, boolean tell) {
        if (s.driver != null && tell) {
            OpNet.toPlayer(s.driver, (Object)new OpNet.PlayEnd(s.playId));
        }
        if (s.driver != null) {
            PlayerModes.disarm(s.driver.m_20148_());
            OpNet.toPlayer(s.driver, (Object)new OpNet.ModeState(false));
        }
        s.driver = null;
        s.playId = 0L;
        s.seeded = false;
    }

    public static void onFrameReq(ServerPlayer player, long playId, int from) {
        Session s = PlaySessions.find(playId);
        if (s == null || s.driver == null || !s.driver.m_20148_().equals(player.m_20148_())) {
            return;
        }
        if (from < 0 || from >= s.clip.frames) {
            return;
        }
        int count = Math.min(100, s.clip.frames - from);
        int fb = Snapshot.bytes(s.clip.wheels);
        byte[] data = new byte[count * fb];
        System.arraycopy(s.clip.data, from * fb, data, 0, data.length);
        OpNet.toPlayer(player, (Object)new OpNet.FrameChunk(playId, from, count, data));
        s.streamed = Math.max(s.streamed, from + count);
        s.idx = Math.max(s.idx, from);
        s.lastProgAt = s.level.m_46467_();
    }

    public static void onPlayDone(ServerPlayer player, long playId) {
        Session s = PlaySessions.find(playId);
        if (s == null || s.driver == null || !s.driver.m_20148_().equals(player.m_20148_())) {
            return;
        }
        PlaySessions.stopSession(s, "\u81ea\u5df1\u590d\u523b\u9a7e\u9a76\u5b8c\u6210");
    }

    private static Session find(long playId) {
        for (Session s : BY_VEHICLE.values()) {
            if (s.playId == 0L || s.playId != playId) continue;
            return s;
        }
        return null;
    }

    public static boolean stopForPlayer(ServerPlayer player, String reason) {
        if (player == null) {
            return false;
        }
        Session best = null;
        for (Session s : BY_VEHICLE.values()) {
            double pd;
            if (s.level != player.m_284548_()) continue;
            if (s.driver != null && s.driver.m_20148_().equals(player.m_20148_())) {
                best = s;
                break;
            }
            Entity e = s.level.m_8791_(s.vehicleId);
            if (e != null && player.m_20202_() == e) {
                best = s;
                break;
            }
            if (best != null || !((pd = (player.m_20185_() - s.msgX) * (player.m_20185_() - s.msgX) + (player.m_20189_() - s.msgZ) * (player.m_20189_() - s.msgZ)) <= 4096.0)) continue;
            best = s;
        }
        if (best == null) {
            return false;
        }
        PlaySessions.stopSession(best, reason);
        return true;
    }

    public static void stopNear(ServerPlayer player) {
        if (!PlaySessions.stopForPlayer(player, "\u624b\u52a8\u4e2d\u6b62")) {
            PlaySessions.msg(player, "\u9644\u8fd1\u6ca1\u6709\u6b63\u5728\u590d\u523b\u7684\u8f66");
        }
    }

    public static void beforeVehicleTick(PickupTruckEntity truck) {
        if (BY_VEHICLE.isEmpty()) {
            return;
        }
        Session s = BY_VEHICLE.get(truck.m_20148_());
        if (s == null) {
            return;
        }
        VehiclePhysics p = truck.devPhysics();
        if (p == null) {
            return;
        }
        if (s.driver == null && p.asleep) {
            p.wake();
        }
        s.lastVehicleTick = truck.m_9236_().m_46467_();
    }

    public static void afterStep(PickupTruckEntity truck, VehiclePhysics physics) {
        if (BY_VEHICLE.isEmpty()) {
            return;
        }
        Session s = BY_VEHICLE.get(truck.m_20148_());
        if (s == null || s.clip == null || s.driver != null) {
            return;
        }
        if (s.idx >= s.clip.frames) {
            return;
        }
        Snapshot snap = s.clip.snapshot(s.idx);
        if (snap == null) {
            ++s.idx;
            ++s.elapsed;
            return;
        }
        snap.applyTo(truck, physics, !s.seeded);
        s.seeded = true;
        ++s.idx;
        ++s.elapsed;
    }

    public static void afterVehicleTick(PickupTruckEntity truck) {
        double dz;
        if (BY_VEHICLE.isEmpty()) {
            return;
        }
        Session s = BY_VEHICLE.get(truck.m_20148_());
        if (s == null) {
            return;
        }
        s.msgX = truck.m_20185_();
        s.msgY = truck.m_20186_();
        s.msgZ = truck.m_20189_();
        double dx = truck.m_20185_() - s.lastX;
        double step = Math.sqrt(dx * dx + (dz = truck.m_20189_() - s.lastZ) * dz);
        if (step < 50.0) {
            s.travelled += step;
        }
        s.speed = step * 20.0 * 3.6;
        s.lastX = truck.m_20185_();
        s.lastZ = truck.m_20189_();
        if (s.driver != null) {
            PlaySessions.tickDriver(s, truck);
            if (--s.statusCooldown <= 0) {
                s.statusCooldown = 4;
                PlaySessions.broadcast(truck, s);
            }
            return;
        }
        if (truck.seated(0)) {
            ServerPlayer dp;
            LivingEntity occ = truck.m_6688_();
            if (occ instanceof ServerPlayer && PlayerModes.selfDrive((dp = (ServerPlayer)occ).m_20148_()) && ClipBinding.gripping((Player)dp)) {
                PlaySessions.beginDriver(s, dp, s.idx);
                PlaySessions.msg(dp, "\u25b6 \u6362\u6210\u4f60\u81ea\u5df1\u5750\u8fdb\u53bb\u8dd1\u8fd9\u6bb5\uff08\u624b\u63e1\u65b9\u5411\u76d8\uff0c\u522b\u4e71\u8e29\uff09");
                return;
            }
            PlaySessions.stopSession(s, "\u6709\u4eba\u5750\u8fdb\u4e86\u9a7e\u9a76\u4f4d\uff0c\u65e0\u4eba\u590d\u523b\u4e2d\u6b62");
            return;
        }
        if (s.idx >= s.clip.frames) {
            if (s.loop) {
                PlaySessions.align(truck, s.clip);
                s.idx = 0;
                s.tail = -1;
                s.finishing = false;
                s.seeded = false;
                s.elapsed = 0;
                s.travelled = 0.0;
                s.lastX = truck.m_20185_();
                s.lastZ = truck.m_20189_();
            } else if (!s.finishing) {
                s.finishing = true;
                s.tail = Math.max(1, OpConfig.tailTicks());
            } else if (--s.tail <= 0) {
                PlaySessions.stopSession(s, "\u590d\u523b\u5b8c\u6210");
                return;
            }
        }
        if (--s.statusCooldown <= 0) {
            s.statusCooldown = 4;
            PlaySessions.broadcast(truck, s);
        }
    }

    private static void tickDriver(Session s, PickupTruckEntity truck) {
        ServerPlayer d = s.driver;
        if (d == null) {
            return;
        }
        if (d.m_213877_() || d.m_20202_() != truck) {
            PlaySessions.endDriver(s, true);
            if (truck.seated(0)) {
                PlaySessions.stopSession(s, "\u5750\u56de\u522b\u7684\u5ea7\u4f4d\u4e86\uff0c\u81ea\u5df1\u590d\u523b\u9a7e\u9a76\u7ed3\u675f");
            }
            return;
        }
        if (!ClipBinding.gripping((Player)d)) {
            PlaySessions.stopSession(s, "\u677e\u5f00\u65b9\u5411\u76d8\uff0c\u81ea\u5df1\u590d\u523b\u9a7e\u9a76\u4e2d\u6b62");
            return;
        }
        if (s.level.m_46467_() - s.lastProgAt > 120L) {
            PlaySessions.stopSession(s, "\u81ea\u5df1\u590d\u523b\u9a7e\u9a76\u5361\u4f4f\u4e86\uff08\u5ba2\u6237\u7aef\u6ca1\u6709\u63a8\u8fdb\uff09");
        }
    }

    public static void tickServer(MinecraftServer server) {
        if (BY_VEHICLE.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Session>> it = BY_VEHICLE.entrySet().iterator();
        while (it.hasNext()) {
            PickupTruckEntity truck;
            VehiclePhysics p;
            Session s = it.next().getValue();
            if (s.level.m_46467_() - s.lastVehicleTick <= 40L) continue;
            it.remove();
            PlaySessions.endDriver(s, true);
            Entity e = s.level.m_8791_(s.vehicleId);
            if (e instanceof PickupTruckEntity && (p = (truck = (PickupTruckEntity)e).devPhysics()) != null) {
                p.drivetrain.running = false;
                p.wake();
            }
            PlaySessions.msgNear(s.level, s.msgX, s.msgY, s.msgZ, "\u25a0 \u56de\u653e\u4e2d\u65ad\uff1a\u8f66\u6240\u5728\u533a\u5757\u6ca1\u5728\u52a0\u8f7d");
        }
    }

    private static PickupTruckEntity targetTruck(ServerPlayer player) {
        PickupTruckEntity t;
        Entity ride = player.m_20202_();
        if (ride instanceof PickupTruckEntity && !(t = (PickupTruckEntity)ride).m_213877_()) {
            return t;
        }
        return PlaySessions.nearest(player.m_284548_(), player, OpConfig.pickRadius());
    }

    private static PickupTruckEntity nearest(ServerLevel level, ServerPlayer player, double radius) {
        PickupTruckEntity best = null;
        double bd = Double.MAX_VALUE;
        for (PickupTruckEntity t : level.m_45976_(PickupTruckEntity.class, player.m_20191_().m_82400_(radius))) {
            double d;
            if (t.m_213877_() || t.seated(0) || !((d = t.m_20280_((Entity)player)) < bd)) continue;
            bd = d;
            best = t;
        }
        return best;
    }

    private static void align(PickupTruckEntity truck, Clip c) {
        VehiclePhysics p = truck.devPhysics();
        if (p == null) {
            return;
        }
        truck.m_20334_(0.0, 0.0, 0.0);
        truck.m_6034_(c.x, c.y, c.z);
        truck.m_146922_(c.yaw);
        truck.m_5616_(c.yaw);
        p.reset(c.x, c.y, c.z, c.yaw);
        p.wake();
    }

    private static void stopSession(Session s, String reason) {
        PickupTruckEntity truck;
        VehiclePhysics p;
        BY_VEHICLE.remove(s.vehicleId);
        PlaySessions.endDriver(s, true);
        Entity e = s.level.m_8791_(s.vehicleId);
        if (e instanceof PickupTruckEntity && (p = (truck = (PickupTruckEntity)e).devPhysics()) != null) {
            p.drivetrain.running = false;
            p.wake();
        }
        if (reason != null && s.clip != null) {
            PlaySessions.msgNear(s.level, s.msgX, s.msgY, s.msgZ, "\u25a0 " + reason + " \u00b7 " + s.clip.name + " \u00b7 \u884c\u9a76 " + Math.round(s.travelled) + " \u683c / " + Clip.clockOf(s.elapsed == 0 ? s.idx : s.elapsed));
        }
    }

    private static double horizontal(double x1, double z1, double x2, double z2) {
        double dx = x2 - x1;
        double dz = z2 - z1;
        return Math.sqrt(dx * dx + dz * dz);
    }

    private static String bearing(double dx, double dz) {
        double a = Math.toDegrees(Math.atan2(dz, dx));
        String[] names = new String[]{"\u4e1c", "\u4e1c\u5357", "\u5357", "\u897f\u5357", "\u897f", "\u897f\u5317", "\u5317", "\u4e1c\u5317"};
        int i = (int)Math.round(a / 45.0);
        return names[(i % 8 + 8) % 8];
    }

    private static double drift(PickupTruckEntity truck, Session s) {
        if (s.clip == null) {
            return 0.0;
        }
        Snapshot snap = s.clip.snapshot(Math.min(s.idx, s.clip.frames - 1));
        if (snap == null) {
            return 0.0;
        }
        return PlaySessions.horizontal(truck.m_20185_(), truck.m_20189_(), snap.state.x(), snap.state.z());
    }

    private static void broadcast(PickupTruckEntity truck, Session s) {
        OpNet.Status st = new OpNet.Status(truck.m_19879_(), 2, s.clip.name, s.idx, s.clip.frames, s.loop, (float)s.speed, (float)PlaySessions.drift(truck, s), (float)s.travelled, 0);
        for (ServerPlayer p : s.level.m_6907_()) {
            if (!(p.m_20280_((Entity)truck) < 4096.0)) continue;
            OpNet.toPlayer(p, (Object)st);
        }
    }

    private static void msgNear(ServerLevel level, double x, double y, double z, String text) {
        for (ServerPlayer p : level.m_6907_()) {
            double dz;
            double dy;
            double dx = p.m_20185_() - x;
            if (!(dx * dx + (dy = p.m_20186_() - y) * dy + (dz = p.m_20189_() - z) * dz < 4096.0)) continue;
            p.m_213846_((Component)Component.m_237113_((String)("[\u590d\u523b] " + text)));
        }
    }

    static void msg(ServerPlayer player, String text) {
        if (player != null && !text.isEmpty()) {
            RecSessions.msg(player, text);
        }
    }

    static final class Session {
        UUID vehicleId;
        ServerLevel level;
        Clip clip;
        int idx;
        int tail = -1;
        boolean finishing;
        boolean loop;
        boolean seeded;
        int elapsed;
        double speed;
        double travelled;
        double lastX;
        double lastZ;
        double msgX;
        double msgY;
        double msgZ;
        long lastVehicleTick;
        int statusCooldown;
        ServerPlayer driver;
        long playId;
        int streamed;
        long lastProgAt;

        Session() {
        }
    }
}

