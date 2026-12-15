/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.antaurora.vettura.vehicle.PickupTruckEntity
 *  com.antaurora.vettura.vehicle.physics.VehicleInput
 *  com.antaurora.vettura.vehicle.physics.VehiclePhysics
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$ServerTickEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 */
package com.antaurora.vetturaremote;

import com.antaurora.vettura.vehicle.PickupTruckEntity;
import com.antaurora.vettura.vehicle.physics.VehicleInput;
import com.antaurora.vettura.vehicle.physics.VehiclePhysics;
import com.antaurora.vetturaremote.RemoteConfig;
import com.antaurora.vetturaremote.RemoteWheelItem;
import com.antaurora.vetturaremote.net.RemoteInput;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class RemoteControlServer {
    private static final int DRIVER_SEAT = 0;
    private static final int TIMEOUT = 6;
    private static final int CRANK_TICKS = 80;
    private static final int RETIRE = 120;
    private static final int SHIFT_HOLD = 40;
    private static final Map<UUID, Session> SESSIONS = new ConcurrentHashMap<UUID, Session>();

    private RemoteControlServer() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SESSIONS.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Session>> it = SESSIONS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Session> entry = it.next();
            Session session = entry.getValue();
            ++session.age;
            if (session.age <= 120) continue;
            it.remove();
            RemoteControlServer.release(entry.getKey(), session);
        }
    }

    private static void release(UUID id, Session session) {
        PickupTruckEntity truck;
        if (session.level == null) {
            return;
        }
        Entity entity = session.level.m_8791_(id);
        if (!(entity instanceof PickupTruckEntity) || (truck = (PickupTruckEntity)entity).m_213877_()) {
            return;
        }
        if (truck.seated(0)) {
            return;
        }
        VehiclePhysics physics = truck.devPhysics();
        if (physics != null) {
            physics.drivetrain.running = false;
        }
    }

    public static void accept(ServerPlayer player, RemoteInput message) {
        PickupTruckEntity truck;
        Level level = player.m_9236_();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel)level;
        Entity entity = level2.m_8791_(message.vehicle());
        if (!(entity instanceof PickupTruckEntity) || (truck = (PickupTruckEntity)entity).m_213877_()) {
            return;
        }
        if (!RemoteControlServer.holdsRemoteFor(player, message.vehicle())) {
            return;
        }
        if (truck.seated(0)) {
            return;
        }
        double range = RemoteConfig.range();
        if (player.m_20280_((Entity)truck) > range * range) {
            return;
        }
        Session session = SESSIONS.computeIfAbsent(message.vehicle(), key -> new Session());
        session.level = level2;
        if (session.owner == null || !session.owner.equals(player.m_20148_()) || session.age > 6) {
            session.ignitionTicks = 80;
        }
        session.owner = player.m_20148_();
        session.steer = Mth.m_14036_((float)message.steer(), (float)-1.0f, (float)1.0f);
        session.throttle = Mth.m_14036_((float)message.throttle(), (float)0.0f, (float)1.0f);
        session.brake = Mth.m_14036_((float)message.brake(), (float)0.0f, (float)1.0f);
        session.handbrake = message.handbrake();
        if (message.shift() != 0) {
            session.shift = Integer.signum(message.shift());
            session.shiftAge = 0;
            session.manual = true;
        }
        session.age = 0;
    }

    public static boolean active(PickupTruckEntity truck) {
        Session session = SESSIONS.get(truck.m_20148_());
        return session != null && session.age <= 6;
    }

    public static VehicleInput input(PickupTruckEntity truck, VehicleInput original) {
        Session session = SESSIONS.get(truck.m_20148_());
        if (session == null || session.age > 6) {
            return original;
        }
        boolean running = truck.engineRunning();
        boolean crank = false;
        if (!running && session.ignitionTicks > 0) {
            crank = true;
            --session.ignitionTicks;
        }
        boolean fueled = truck.fuel() > 0 && !truck.damage().wrecked();
        VehiclePhysics physics = truck.devPhysics();
        int shift = 0;
        if (physics != null) {
            boolean bl = physics.drivetrain.autoShift = !session.manual && RemoteConfig.autoGear();
            if (session.shift != 0) {
                if (!physics.drivetrain.shifting()) {
                    shift = session.shift;
                    session.shift = 0;
                } else if (++session.shiftAge > 40) {
                    session.shift = 0;
                }
            }
        }
        return new VehicleInput(session.throttle, session.brake, session.steer, session.handbrake, shift, false, crank, fueled, true);
    }

    private static boolean holdsRemoteFor(ServerPlayer player, UUID vehicle) {
        for (InteractionHand hand : InteractionHand.values()) {
            CompoundTag tag;
            ItemStack stack = player.m_21120_(hand);
            if (!RemoteWheelItem.isRemote(stack) || !RemoteWheelItem.isOn(stack) || (tag = stack.m_41783_()) == null || !tag.m_128403_("Vehicle") || !vehicle.equals(tag.m_128342_("Vehicle"))) continue;
            return true;
        }
        return false;
    }

    public static final class Session {
        ServerLevel level;
        UUID owner;
        float steer;
        float throttle;
        float brake;
        boolean handbrake;
        int shift;
        int shiftAge;
        boolean manual;
        int ignitionTicks;
        int age;
    }
}

