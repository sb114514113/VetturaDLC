/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.RenderGuiEvent$Post
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.antaurora.vetturaremote.client;

import com.antaurora.vetturaremote.client.RemoteClient;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

// === VetturaDLC 合并补丁 / merge patch ===
// 中文：本文件相对原始 mod 只做了合并所需的最小改动 —— 去掉独立 @Mod 注解（改由 com.vetturadlc.VetturaDLC 统一引导）、
//      并给配置文件指定独立文件名，避免同 mod 下多个 COMMON 配置互相覆盖。
// EN   : Minimal changes needed for the merge: the standalone @Mod annotation is removed (bootstrapped by
//       com.vetturadlc.VetturaDLC), and each config gets an explicit file name so the COMMON configs
//       of the bundled modules no longer collide.

@Mod.EventBusSubscriber(modid="vetturadlc", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientEvents {
    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            RemoteClient.tick();
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (!RemoteClient.isActive()) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ == null || mc.f_91080_ != null || mc.f_91066_.f_92062_) {
            return;
        }
        int width = event.getGuiGraphics().m_280182_();
        int height = event.getGuiGraphics().m_280206_();
        int cx = width / 2;
        int top = height - 66;
        float partial = mc.m_91296_();
        event.getGuiGraphics().m_280509_(cx - 74, top, cx + 74, top + 32, 0x70101010);
        event.getGuiGraphics().m_280509_(cx - 74, top, cx + 74, top + 1, 1616248831);
        event.getGuiGraphics().m_280614_(mc.f_91062_, (Component)Component.m_237115_((String)"hud.vettura_remote.active"), cx - 68, top + 5, -11141121, false);
        MutableComponent gear = Component.m_237110_((String)"hud.vettura_remote.gear", (Object[])new Object[]{RemoteClient.gearLabel()});
        int gearWidth = mc.f_91062_.m_92852_((FormattedText)gear);
        event.getGuiGraphics().m_280614_(mc.f_91062_, (Component)gear, cx + 68 - gearWidth, top + 5, -14275, false);
        int trackY = top + 20;
        event.getGuiGraphics().m_280509_(cx - 60, trackY, cx + 61, trackY + 3, -14013910);
        int knob = cx + (int)(RemoteClient.steer(partial) * 60.0f);
        event.getGuiGraphics().m_280509_(knob - 3, trackY - 4, knob + 4, trackY + 7, -14275);
        if (RemoteClient.handbrake()) {
            MutableComponent brake = Component.m_237115_((String)"hud.vettura_remote.handbrake");
            event.getGuiGraphics().m_280614_(mc.f_91062_, (Component)brake, cx - 68, top + 15, -43691, false);
        }
        int throttle = (int)(RemoteClient.throttle() * 16.0f);
        int brake = (int)(RemoteClient.brake() * 16.0f);
        event.getGuiGraphics().m_280509_(cx - 68, top + 26, cx - 68 + throttle, top + 28, -10035866);
        event.getGuiGraphics().m_280509_(cx + 68 - brake, top + 26, cx + 68, top + 28, -2072480);
    }
}

