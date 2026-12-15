/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.ForgeConfigSpec
 *  net.minecraftforge.common.ForgeConfigSpec$BooleanValue
 *  net.minecraftforge.common.ForgeConfigSpec$Builder
 *  net.minecraftforge.common.ForgeConfigSpec$ConfigValue
 *  net.minecraftforge.fml.event.config.ModConfigEvent
 */
package com.doubao.vetturafphide.config;

import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.event.config.ModConfigEvent;

public final class HideConfig {
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue HIDE_IN_VETTURA;
    private static final ForgeConfigSpec.BooleanValue HIDE_IN_ANY_VEHICLE;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> VEHICLE_NAMESPACES;
    private static final ForgeConfigSpec.BooleanValue LOG_DECISIONS;
    private static volatile boolean hideInVettura;
    private static volatile boolean hideInAnyVehicle;
    private static volatile List<String> vehicleNamespaces;
    private static volatile boolean logDecisions;

    private HideConfig() {
    }

    public static boolean hideInVettura() {
        return hideInVettura;
    }

    public static boolean hideInAnyVehicle() {
        return hideInAnyVehicle;
    }

    public static List<String> vehicleNamespaces() {
        return vehicleNamespaces;
    }

    public static boolean logDecisions() {
        return logDecisions;
    }

    public static void onConfigEvent(ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) {
            HideConfig.refresh();
        }
    }

    private static void refresh() {
        hideInVettura = (Boolean)HIDE_IN_VETTURA.get();
        hideInAnyVehicle = (Boolean)HIDE_IN_ANY_VEHICLE.get();
        logDecisions = (Boolean)LOG_DECISIONS.get();
        ArrayList<String> namespaces = new ArrayList<String>();
        for (String raw : (List)VEHICLE_NAMESPACES.get()) {
            if (raw == null || raw.isBlank()) continue;
            namespaces.add(raw.trim());
        }
        if (namespaces.isEmpty()) {
            namespaces.add("vettura");
        }
        vehicleNamespaces = List.copyOf(namespaces);
    }

    static {
        hideInVettura = true;
        hideInAnyVehicle = false;
        vehicleNamespaces = List.of("vettura");
        logDecisions = false;
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment(new String[]{"Vettura First-Person Hide - client side only.", "Hides the first-person hand layer (vanilla arms, Punchy! arms, held item) while you", "are sitting in a Vettura vehicle. Vettura's own hands-on-the-wheel pose is rendered", "by Vettura itself and is kept."}).push("hands");
        HIDE_IN_VETTURA = b.comment("Hide the first-person hands once you sit in a Vettura vehicle.").define("hideInVettura", true);
        HIDE_IN_ANY_VEHICLE = b.comment("Hide the first-person hands in every vehicle, not only Vettura ones.").define("hideInAnyVehicle", false);
        VEHICLE_NAMESPACES = b.comment(new String[]{"Registry namespaces that count as a Vettura vehicle.", "The Vettura default is \"vettura\"; add more if a vehicle pack registers its own namespace."}).defineListAllowEmpty("vehicleNamespaces", List.of("vettura"), o -> {
            String s;
            return o instanceof String && !(s = (String)o).isBlank();
        });
        LOG_DECISIONS = b.comment("Log a line every time the hand layer is hidden or shown again (debug aid).").define("logDecisions", false);
        b.pop();
        SPEC = b.build();
    }
}

