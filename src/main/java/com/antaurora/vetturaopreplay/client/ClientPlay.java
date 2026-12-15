/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.antaurora.vettura.vehicle.PickupTruckEntity
 *  com.antaurora.vettura.vehicle.physics.VehiclePhysics
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.LocalPlayer
 */
package com.antaurora.vetturaopreplay.client;

import com.antaurora.vettura.vehicle.PickupTruckEntity;
import com.antaurora.vettura.vehicle.physics.VehiclePhysics;
import com.antaurora.vetturaopreplay.Snapshot;
import com.antaurora.vetturaopreplay.net.OpNet;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class ClientPlay {
    private static final int CHUNK = 100;
    private static final int AHEAD = 60;
    private static long playId;
    private static int entityId;
    private static int wheels;
    private static int frames;
    private static int next;
    private static int requestedTo;
    private static TreeMap<Integer, byte[]> chunks;
    private static Snapshot lastSnap;

    private ClientPlay() {
    }

    public static boolean active() {
        return playId != 0L;
    }

    public static void onMeta(OpNet.PlayMeta m) {
        playId = m.playId();
        entityId = m.entityId();
        wheels = m.wheels();
        frames = m.frames();
        requestedTo = next = Math.max(0, m.from());
        chunks = new TreeMap();
        lastSnap = null;
        ClientPlay.request(next);
    }

    public static void onChunk(OpNet.FrameChunk m) {
        if (m.playId() != playId || wheels <= 0) {
            return;
        }
        chunks.put(m.from(), m.data());
        requestedTo = Math.max(requestedTo, m.from() + m.count());
        ClientPlay.prune();
    }

    public static void onEnd(long id) {
        if (id != playId) {
            return;
        }
        ClientPlay.clear();
    }

    public static void clear() {
        playId = 0L;
        entityId = -1;
        frames = 0;
        next = 0;
        requestedTo = 0;
        chunks = new TreeMap();
        lastSnap = null;
    }

    public static boolean apply(PickupTruckEntity truck, VehiclePhysics physics) {
        if (playId == 0L || truck.m_19879_() != entityId) {
            return false;
        }
        LocalPlayer player = Minecraft.m_91087_().f_91074_;
        if (player == null || player.m_20202_() != truck) {
            return false;
        }
        int fb = Snapshot.bytes(wheels);
        Snapshot snap = ClientPlay.decodeAt(next, fb);
        if (snap == null) {
            if (lastSnap != null) {
                lastSnap.applyTo(truck, physics, false);
            }
            ClientPlay.request(next);
            return true;
        }
        snap.applyTo(truck, physics, false);
        lastSnap = snap;
        if (++next >= frames) {
            OpNet.toServer((Object)new OpNet.PlayDone(playId));
        } else if (next + 60 > ClientPlay.availableEnd()) {
            ClientPlay.request(ClientPlay.availableEnd());
        }
        ClientPlay.prune();
        return true;
    }

    private static Snapshot decodeAt(int index, int fb) {
        Map.Entry<Integer, byte[]> e = chunks.floorEntry(index);
        if (e == null) {
            return null;
        }
        int off = (index - e.getKey()) * fb;
        if (off < 0 || off + fb > e.getValue().length) {
            return null;
        }
        return Snapshot.decode(e.getValue(), off, wheels);
    }

    private static int availableEnd() {
        if (chunks.isEmpty()) {
            return requestedTo;
        }
        Map.Entry<Integer, byte[]> last = chunks.lastEntry();
        return last.getKey() + last.getValue().length / Snapshot.bytes(wheels);
    }

    private static void request(int from) {
        if (playId == 0L || from >= frames || from < requestedTo) {
            return;
        }
        requestedTo = from + 100;
        OpNet.toServer((Object)new OpNet.FrameReq(playId, from));
    }

    private static void prune() {
        Map.Entry<Integer, byte[]> first;
        int end;
        while (!chunks.isEmpty() && (end = (first = chunks.firstEntry()).getKey() + first.getValue().length / Snapshot.bytes(wheels)) <= next) {
            chunks.pollFirstEntry();
        }
    }

    static {
        entityId = -1;
        chunks = new TreeMap();
    }
}

