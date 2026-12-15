/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.antaurora.vettura.client.vehicle.VehicleDriving
 *  com.antaurora.vettura.vehicle.PickupTruckEntity
 *  com.antaurora.vettura.vehicle.physics.VehiclePhysics
 *  com.mojang.blaze3d.platform.InputConstants
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.item.ItemStack
 */
package com.antaurora.vetturaremote.client;

import com.antaurora.vettura.client.vehicle.VehicleDriving;
import com.antaurora.vettura.vehicle.PickupTruckEntity;
import com.antaurora.vettura.vehicle.physics.VehiclePhysics;
import com.antaurora.vetturaremote.RemoteConfig;
import com.antaurora.vetturaremote.RemoteWheelItem;
import com.antaurora.vetturaremote.client.RemoteKeys;
import com.antaurora.vetturaremote.net.RemoteInput;
import com.antaurora.vetturaremote.net.RemotePackets;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.UUID;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public final class RemoteClient {
    private static float steer;
    private static float steerPrev;
    private static float throttle;
    private static float brake;
    private static boolean handbrake;
    private static boolean active;
    private static float rangeWarnCooldown;
    private static PickupTruckEntity cachedTruck;
    private static UUID cachedId;
    private static PickupTruckEntity current;
    private static boolean leverUp;
    private static boolean leverDown;

    private RemoteClient() {
    }

    public static boolean isActive() {
        return active;
    }

    public static boolean hijack() {
        return active;
    }

    public static boolean stealsPedals() {
        return active && RemoteConfig.throttle();
    }

    public static String gearLabel() {
        PickupTruckEntity truck = current;
        if (truck == null || truck.m_213877_()) {
            return "-";
        }
        VehiclePhysics physics = truck.devPhysics();
        if (physics == null) {
            return "-";
        }
        int gear = physics.drivetrain.gear;
        if (gear == 0) {
            return "N";
        }
        return gear < 0 ? "R" : Integer.toString(gear);
    }

    public static float steer(float partialTick) {
        return Mth.m_14179_((float)partialTick, (float)steerPrev, (float)steer);
    }

    public static float throttle() {
        return throttle;
    }

    public static float brake() {
        return brake;
    }

    public static boolean handbrake() {
        return handbrake;
    }

    public static void tick() {
        PickupTruckEntity cab;
        steerPrev = steer;
        active = false;
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer player = mc.f_91074_;
        if (player == null || mc.f_91073_ == null || mc.f_91080_ != null || player.m_5833_()) {
            RemoteClient.idle();
            return;
        }
        Entity entity = player.m_20202_();
        if (entity instanceof PickupTruckEntity && (cab = (PickupTruckEntity)entity).seatOf((Entity)player) == 0) {
            RemoteClient.idle();
            return;
        }
        ItemStack stack = RemoteClient.heldRemote(player);
        if (stack.m_41619_()) {
            RemoteClient.idle();
            return;
        }
        CompoundTag tag = stack.m_41783_();
        if (tag == null || !tag.m_128471_("On") || !tag.m_128403_("Vehicle")) {
            RemoteClient.idle();
            return;
        }
        UUID id = tag.m_128342_("Vehicle");
        PickupTruckEntity truck = RemoteClient.find(mc.f_91073_, id);
        if (truck == null) {
            RemoteClient.idle();
            return;
        }
        current = truck;
        double range = RemoteConfig.range();
        if (player.m_20280_((Entity)truck) > range * range) {
            if (rangeWarnCooldown <= 0.0f) {
                player.m_5661_((Component)Component.m_237115_((String)"message.vettura_remote.out_of_range"), true);
                rangeWarnCooldown = 20.0f;
            } else {
                rangeWarnCooldown -= 1.0f;
            }
            RemoteClient.idle();
            return;
        }
        rangeWarnCooldown = 0.0f;
        float target = (mc.f_91066_.f_92088_.m_90857_() ? 1.0f : 0.0f) - (mc.f_91066_.f_92086_.m_90857_() ? 1.0f : 0.0f);
        if (RemoteConfig.smoothSteer()) {
            float rate = target == 0.0f ? 0.22f : 0.14f;
            steer = Mth.m_14121_((float)steer, (float)target, (float)rate);
        } else {
            steer = target;
        }
        boolean pedals = RemoteConfig.throttle();
        throttle = pedals && mc.f_91066_.f_92085_.m_90857_() ? 1.0f : 0.0f;
        brake = pedals && mc.f_91066_.f_92087_.m_90857_() ? 1.0f : 0.0f;
        handbrake = RemoteClient.held(RemoteKeys.HANDBRAKE);
        boolean up = RemoteClient.held(VehicleDriving.SHIFT_UP);
        boolean down = RemoteClient.held(VehicleDriving.SHIFT_DOWN);
        int shift = 0;
        if (up && !leverUp) {
            shift = 1;
        } else if (down && !leverDown) {
            shift = -1;
        }
        leverUp = up;
        leverDown = down;
        active = true;
        RemotePackets.send(new RemoteInput(id, steer, throttle, brake, handbrake, shift));
    }

    private static PickupTruckEntity find(ClientLevel level, UUID id) {
        if (cachedTruck != null && cachedTruck.m_9236_() == level && !cachedTruck.m_213877_() && id.equals(cachedId)) {
            return cachedTruck;
        }
        for (Entity entity : level.m_104735_()) {
            PickupTruckEntity truck;
            if (!(entity instanceof PickupTruckEntity) || !id.equals((truck = (PickupTruckEntity)entity).m_20148_())) continue;
            cachedTruck = truck;
            cachedId = id;
            return truck;
        }
        cachedTruck = null;
        cachedId = null;
        return null;
    }

    private static void idle() {
        current = null;
        steer = Mth.m_14121_((float)steer, (float)0.0f, (float)0.25f);
        throttle = 0.0f;
        brake = 0.0f;
        handbrake = false;
    }

    private static boolean held(KeyMapping mapping) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.m_91268_() == null) {
            return mapping.m_90857_();
        }
        return InputConstants.m_84830_((long)mc.m_91268_().m_85439_(), (int)mapping.getKey().m_84873_());
    }

    private static ItemStack heldRemote(LocalPlayer player) {
        ItemStack main = player.m_21205_();
        if (RemoteWheelItem.isRemote(main)) {
            return main;
        }
        ItemStack off = player.m_21206_();
        if (RemoteWheelItem.isRemote(off)) {
            return off;
        }
        return ItemStack.f_41583_;
    }
}

