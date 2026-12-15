/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 */
package com.antaurora.vetturaopreplay.client;

import com.antaurora.vetturaopreplay.Clip;
import com.antaurora.vetturaopreplay.OpConfig;
import com.antaurora.vetturaopreplay.client.ClientState;
import com.antaurora.vetturaopreplay.net.OpNet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class OpHud {
    private OpHud() {
    }

    public static void render(GuiGraphics g) {
        if (!OpConfig.showHud()) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91066_.f_92062_ || mc.f_91074_ == null) {
            return;
        }
        OpNet.Status s = ClientState.live();
        if (s == null) {
            return;
        }
        int x = 6;
        int y = 6;
        if (s.phase() == 1) {
            String line = "\u25cf \u5f55\u5236\u4e2d  " + Clip.clockOf(s.recTicks()) + "   " + Math.round(s.distance()) + " \u683c";
            g.m_280056_(mc.f_91062_, line, x, y, 0xFF5555, true);
            return;
        }
        if (s.phase() == 2) {
            String head = (s.loop() ? "\u21bb " : "\u25b6 ") + s.name();
            g.m_280056_(mc.f_91062_, head, x, y, 16769154, true);
            String line = Clip.clockOf(s.idx()) + " / " + Clip.clockOf(s.frames()) + "    " + Math.round(s.speed()) + " km/h    \u504f\u79bb " + String.format("%.1f", Float.valueOf(s.drift())) + " \u683c";
            g.m_280056_(mc.f_91062_, line, x, y + 10, 0xEEEEEE, true);
        }
    }
}

