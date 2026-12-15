/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.ForgeConfigSpec
 *  net.minecraftforge.common.ForgeConfigSpec$BooleanValue
 *  net.minecraftforge.common.ForgeConfigSpec$Builder
 *  net.minecraftforge.common.ForgeConfigSpec$IntValue
 */
package com.antaurora.vetturaopreplay;

import net.minecraftforge.common.ForgeConfigSpec;

public final class OpConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue MAX_TICKS;
    public static final ForgeConfigSpec.IntValue PATH_STEP;
    public static final ForgeConfigSpec.BooleanValue AUTO_ALIGN;
    public static final ForgeConfigSpec.IntValue TAIL_TICKS;
    public static final ForgeConfigSpec.IntValue CRANK_TICKS;
    public static final ForgeConfigSpec.IntValue PICK_RADIUS;
    public static final ForgeConfigSpec.BooleanValue FORCE_AUTO_SHIFT;
    public static final ForgeConfigSpec.BooleanValue SHOW_HUD;
    public static final ForgeConfigSpec.IntValue NODE_RADIUS;

    private OpConfig() {
    }

    public static int maxTicks() {
        return OpConfig.get(MAX_TICKS, 24000);
    }

    public static int pathStep() {
        return OpConfig.get(PATH_STEP, 4);
    }

    public static boolean autoAlign() {
        try {
            return (Boolean)AUTO_ALIGN.get();
        }
        catch (IllegalStateException e) {
            return true;
        }
    }

    public static int tailTicks() {
        return OpConfig.get(TAIL_TICKS, 30);
    }

    public static int crankTicks() {
        return OpConfig.get(CRANK_TICKS, 40);
    }

    public static int pickRadius() {
        return OpConfig.get(PICK_RADIUS, 24);
    }

    public static boolean forceAutoShift() {
        try {
            return (Boolean)FORCE_AUTO_SHIFT.get();
        }
        catch (IllegalStateException e) {
            return true;
        }
    }

    public static int nodeRadius() {
        return OpConfig.get(NODE_RADIUS, 12);
    }

    public static boolean showHud() {
        try {
            return (Boolean)SHOW_HUD.get();
        }
        catch (IllegalStateException e) {
            return true;
        }
    }

    private static int get(ForgeConfigSpec.IntValue v, int fallback) {
        try {
            return (Integer)v.get();
        }
        catch (IllegalStateException e) {
            return fallback;
        }
    }

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("Vettura \u64cd\u4f5c\u590d\u523b\uff08\u65e0\u4eba\u56de\u653e\uff09").push("opreplay");
        MAX_TICKS = b.comment("\u5355\u6b21\u5f55\u5236\u6700\u957f\u523b\u6570\u300220 \u523b = 1 \u79d2\uff0c24000 = 20 \u5206\u949f\u3002").defineInRange("max_ticks", 24000, 100, 240000);
        PATH_STEP = b.comment("\u6bcf\u9694\u591a\u5c11\u523b\u8bb0\u5f55\u4e00\u6b21\u8f66\u8f86\u4f4d\u59ff\uff0c\u7528\u4e8e\u56de\u653e\u65f6\u663e\u793a\u504f\u79bb\u91cf\u3002").defineInRange("path_step", 4, 1, 40);
        AUTO_ALIGN = b.comment("\u56de\u653e\u5f00\u59cb\u65f6\u628a\u8f66\u653e\u56de\u5f55\u5236\u8d77\u70b9\uff08\u540c\u4e00\u4f4d\u7f6e\u3001\u671d\u5411\u3001\u6321\u4f4d\u3001\u521d\u901f\uff09\u3002").define("auto_align", true);
        TAIL_TICKS = b.comment("\u56de\u653e\u7ed3\u675f\u540e\u7ee7\u7eed\u8f7b\u8e29\u5239\u8f66\u6536\u5c3e\u7684\u523b\u6570\uff0c\u4e4b\u540e\u7184\u706b\u9a7b\u8f66\u3002").defineInRange("tail_ticks", 30, 0, 200);
        CRANK_TICKS = b.comment("\u5f55\u5236\u65f6\u8f66\u662f\u7184\u706b\u7684\uff0c\u56de\u653e\u65f6\u4ee3\u4e3a\u6253\u706b\u7684\u523b\u6570\u3002").defineInRange("crank_ticks", 40, 0, 200);
        PICK_RADIUS = b.comment("\u5f00\u59cb\u56de\u653e\u65f6\uff0c\u4ee5\u73a9\u5bb6\u4e3a\u5706\u5fc3\u627e\u7a7a\u8f66\u7684\u534a\u5f84\uff08\u683c\uff09\u3002").defineInRange("pick_radius", 24, 4, 64);
        FORCE_AUTO_SHIFT = b.comment("\u56de\u653e\u671f\u95f4\u5f3a\u5236\u81ea\u52a8\u6321\uff08\u7247\u6bb5\u91cc\u6ca1\u8bb0 autoShift \u65f6\u7684\u515c\u5e95\uff09\u3002").define("force_auto_shift", true);
        SHOW_HUD = b.comment("\u663e\u793a\u5f55\u5236/\u56de\u653e\u7684 HUD\u3002").define("show_hud", true);
        NODE_RADIUS = b.comment("\u56de\u653e\u524d\uff0c\u8f66\u5fc5\u987b\u5f00\u5230\u8fd9\u4e2a\u8ddd\u79bb\u4ee5\u5185\uff08\u683c\uff09\uff0c\u624d\u4f1a\u5f00\u59cb\u590d\u523b\u30020 = \u4e0d\u9650\u5236\u3002").defineInRange("node_radius", 12, 0, 64);
        b.pop();
        SPEC = b.build();
    }
}

