/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.KeyMapping
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.RegisterKeyMappingsEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
 */
package com.antaurora.vetturaopreplay.client;

import com.antaurora.vetturaopreplay.Hooks;
import com.antaurora.vetturaopreplay.client.ClientPlay;
import com.antaurora.vetturaopreplay.client.ClientRec;
import com.antaurora.vetturaopreplay.client.OpKeys;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

// === VetturaDLC 合并补丁 / merge patch ===
// 中文：本文件相对原始 mod 只做了合并所需的最小改动 —— 去掉独立 @Mod 注解（改由 com.vetturadlc.VetturaDLC 统一引导）、
//      并给配置文件指定独立文件名，避免同 mod 下多个 COMMON 配置互相覆盖。
// EN   : Minimal changes needed for the merge: the standalone @Mod annotation is removed (bootstrapped by
//       com.vetturadlc.VetturaDLC), and each config gets an explicit file name so the COMMON configs
//       of the bundled modules no longer collide.

@Mod.EventBusSubscriber(modid="vetturadlc", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    private ClientSetup() {
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        Hooks.capture = ClientRec::capture;
        Hooks.playApply = ClientPlay::apply;
    }

    @SubscribeEvent
    public static void keyMappings(RegisterKeyMappingsEvent event) {
        for (KeyMapping k : OpKeys.ALL) {
            event.register(k);
        }
    }
}

