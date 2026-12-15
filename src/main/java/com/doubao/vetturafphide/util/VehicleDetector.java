/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.AbstractClientPlayer
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.Entity
 *  net.minecraftforge.registries.ForgeRegistries
 */
package com.doubao.vetturafphide.util;

import com.doubao.vetturafphide.VetturaFpHide;
import com.doubao.vetturafphide.config.HideConfig;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.registries.ForgeRegistries;

public final class VehicleDetector {
    private static final String VETTURA_PACKAGE = "com.antaurora.vettura";
    private static int cachedTick = Integer.MIN_VALUE;
    private static boolean cachedResult;
    private static boolean lastLogged;

    private VehicleDetector() {
    }

    public static boolean shouldHideHands(Minecraft minecraft) {
        int tick;
        LocalPlayer player = minecraft.f_91074_;
        int n = tick = player == null ? Integer.MIN_VALUE : player.f_19797_;
        if (tick != Integer.MIN_VALUE && tick == cachedTick) {
            return cachedResult;
        }
        boolean result = VehicleDetector.evaluate(minecraft);
        cachedTick = tick;
        cachedResult = result;
        if (HideConfig.logDecisions() && result != lastLogged) {
            lastLogged = result;
            VetturaFpHide.LOGGER.info("[VetturaFPHide] first-person hands {}", (Object)(result ? "hidden" : "shown"));
        }
        return result;
    }

    public static boolean shouldHideHands(AbstractClientPlayer player) {
        if (player == null) {
            return false;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ != player) {
            return VehicleDetector.evaluateVehicle(player);
        }
        return VehicleDetector.shouldHideHands(minecraft);
    }

    private static boolean evaluate(Minecraft minecraft) {
        LocalPlayer player = minecraft.f_91074_;
        if (player == null) {
            return false;
        }
        if (VehicleDetector.evaluateVehicle((AbstractClientPlayer)player)) {
            return true;
        }
        Entity cameraEntity = minecraft.m_91288_();
        return cameraEntity != null && cameraEntity != player && VehicleDetector.matchesVehicle(cameraEntity);
    }

    private static boolean evaluateVehicle(AbstractClientPlayer player) {
        if (!HideConfig.hideInVettura()) {
            return false;
        }
        Entity vehicle = player.m_20202_();
        if (vehicle == null) {
            return false;
        }
        return VehicleDetector.matchesVehicle(vehicle);
    }

    private static boolean matchesVehicle(Entity entity) {
        if (HideConfig.hideInAnyVehicle()) {
            return true;
        }
        for (Entity current = entity; current != null; current = current.m_20202_()) {
            if (!VehicleDetector.isVettura(current)) continue;
            return true;
        }
        return false;
    }

    private static boolean isVettura(Entity entity) {
        if (entity.getClass().getName().startsWith(VETTURA_PACKAGE)) {
            return true;
        }
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey((Object)entity.m_6095_());
        if (id == null) {
            return false;
        }
        List<String> namespaces = HideConfig.vehicleNamespaces();
        for (String namespace : namespaces) {
            if (!namespace.equals(id.m_135827_())) continue;
            return true;
        }
        return false;
    }
}

