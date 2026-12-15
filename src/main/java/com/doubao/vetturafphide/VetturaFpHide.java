/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.fml.ModLoadingContext
 *  net.minecraftforge.fml.common.Mod
 *  net.minecraftforge.fml.config.IConfigSpec
 *  net.minecraftforge.fml.config.ModConfig$Type
 *  net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.doubao.vetturafphide;

import com.doubao.vetturafphide.config.HideConfig;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// === VetturaDLC 合并补丁 / merge patch ===
// 中文：本文件相对原始 mod 只做了合并所需的最小改动 —— 去掉独立 @Mod 注解（改由 com.vetturadlc.VetturaDLC 统一引导）、
//      并给配置文件指定独立文件名，避免同 mod 下多个 COMMON 配置互相覆盖。
// EN   : Minimal changes needed for the merge: the standalone @Mod annotation is removed (bootstrapped by
//       com.vetturadlc.VetturaDLC), and each config gets an explicit file name so the COMMON configs
//       of the bundled modules no longer collide.

public final class VetturaFpHide {
    public static final String MOD_ID = "vetturafphide";
    public static final Logger LOGGER = LoggerFactory.getLogger((String)"VetturaFPHide");

    public VetturaFpHide() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(HideConfig::onConfigEvent);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, (IConfigSpec)HideConfig.SPEC, "vetturadlc-fphide-client.toml");
        LOGGER.info("[VetturaFPHide] loaded - first-person hands are hidden while seated in a Vettura vehicle");
    }
}

