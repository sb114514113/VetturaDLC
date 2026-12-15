/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.ForgeConfigSpec
 *  net.minecraftforge.common.ForgeConfigSpec$BooleanValue
 *  net.minecraftforge.common.ForgeConfigSpec$Builder
 *  net.minecraftforge.common.ForgeConfigSpec$DoubleValue
 */
package com.antaurora.vetturaremote;

import net.minecraftforge.common.ForgeConfigSpec;

public final class RemoteConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue RANGE;
    public static final ForgeConfigSpec.BooleanValue THROTTLE;
    public static final ForgeConfigSpec.BooleanValue SMOOTH_STEER;
    public static final ForgeConfigSpec.BooleanValue AUTO_GEAR;

    private RemoteConfig() {
    }

    public static double range() {
        try {
            return (Double)RANGE.get();
        }
        catch (IllegalStateException e) {
            return 64.0;
        }
    }

    public static boolean throttle() {
        try {
            return (Boolean)THROTTLE.get();
        }
        catch (IllegalStateException e) {
            return true;
        }
    }

    public static boolean autoGear() {
        try {
            return (Boolean)AUTO_GEAR.get();
        }
        catch (IllegalStateException e) {
            return true;
        }
    }

    public static boolean smoothSteer() {
        try {
            return (Boolean)SMOOTH_STEER.get();
        }
        catch (IllegalStateException e) {
            return true;
        }
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Vettura Remote Wheel").push("remote_wheel");
        RANGE = builder.comment("How far (in blocks) the remote still talks to its vehicle.").defineInRange("range", 64.0, 4.0, 512.0);
        THROTTLE = builder.comment("Let W/S drive the linked vehicle's throttle and brake. Turn off if you only want A/D to steer.").define("throttle_on_ws", true);
        SMOOTH_STEER = builder.comment("Ramp the steering input up and down so the wheel turns instead of snapping.").define("smooth_steer", true);
        AUTO_GEAR = builder.comment("Let the gearbox shift itself while remote driving. Pressing R or C takes over by hand anyway.").define("auto_gear", true);
        builder.pop();
        SPEC = builder.build();
    }
}

