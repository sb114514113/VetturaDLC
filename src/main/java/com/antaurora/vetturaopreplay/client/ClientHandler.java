/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.antaurora.vettura.vehicle.PickupTruckEntity
 *  net.minecraft.client.Minecraft
 *  net.minecraft.world.entity.Entity
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.RenderGuiEvent$Post
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package com.antaurora.vetturaopreplay.client;

import com.antaurora.vettura.vehicle.PickupTruckEntity;
import com.antaurora.vetturaopreplay.client.ClientRec;
import com.antaurora.vetturaopreplay.client.ClientState;
import com.antaurora.vetturaopreplay.client.OpHud;
import com.antaurora.vetturaopreplay.client.OpKeys;
import com.antaurora.vetturaopreplay.net.OpNet;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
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

@Mod.EventBusSubscriber(modid="vetturadlc", value={Dist.CLIENT})
public final class ClientHandler {
    private ClientHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ == null) {
            return;
        }
        if (OpKeys.LIST.m_90859_()) {
            OpNet.toServer((Object)new OpNet.GuiReq());
        }
        if (OpKeys.RECORD.m_90859_()) {
            ClientRec.toggle();
        }
        if (OpKeys.ABORT.m_90859_()) {
            if (ClientRec.active()) {
                ClientRec.stop();
            } else {
                UUID abort = ClientState.targetVehicle;
                Entity entity = mc.f_91074_.m_20202_();
                if (entity instanceof PickupTruckEntity) {
                    PickupTruckEntity t = (PickupTruckEntity)entity;
                    abort = t.m_20148_();
                }
                if (abort != null) {
                    OpNet.toServer((Object)new OpNet.StopPlay(abort));
                }
            }
        }
        ClientRec.tick();
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        OpHud.render(event.getGuiGraphics());
    }
}

