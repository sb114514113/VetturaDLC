/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 */
package com.antaurora.vetturaopreplay.client;

import com.antaurora.vetturaopreplay.Clip;
import com.antaurora.vetturaopreplay.client.ClientState;
import com.antaurora.vetturaopreplay.net.OpNet;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ClipScreen
extends Screen {
    private static final int PER_PAGE = 6;
    private int page;

    public ClipScreen() {
        super((Component)Component.m_237113_((String)"\u64cd\u4f5c\u590d\u523b"));
    }

    public static ClipScreen current() {
        ClipScreen s;
        Minecraft mc = Minecraft.m_91087_();
        Screen screen = mc.f_91080_;
        return screen instanceof ClipScreen ? (s = (ClipScreen)screen) : null;
    }

    protected void m_7856_() {
        this.refresh();
    }

    public void refresh() {
        int idx;
        this.m_169413_();
        List<OpNet.ClipList.Entry> clips = ClientState.clips;
        int pages = Math.max(1, (clips.size() + 6 - 1) / 6);
        if (this.page >= pages) {
            this.page = pages - 1;
        }
        int left = this.f_96543_ / 2 - 190;
        int top = 52;
        for (int i = 0; i < 6 && (idx = this.page * 6 + i) < clips.size(); ++i) {
            OpNet.ClipList.Entry e = clips.get(idx);
            int y = top + i * 24;
            this.m_142416_((GuiEventListener)Button.m_253074_((Component)Component.m_237113_((String)"\u25b6"), b -> this.play(e.id(), false)).m_252987_(left + 268, y, 22, 18).m_253136_());
            this.m_142416_((GuiEventListener)Button.m_253074_((Component)Component.m_237113_((String)"\u21bb"), b -> this.play(e.id(), true)).m_252987_(left + 294, y, 22, 18).m_253136_());
            this.m_142416_((GuiEventListener)Button.m_253074_((Component)Component.m_237113_((String)"\u2715"), b -> OpNet.toServer((Object)new OpNet.Delete(ClientState.targetVehicle, e.id()))).m_252987_(left + 320, y, 22, 18).m_253136_());
        }
        int bottom = this.f_96544_ - 34;
        this.m_142416_((GuiEventListener)Button.m_253074_((Component)Component.m_237113_((String)"\u25c0"), b -> {
            if (this.page > 0) {
                --this.page;
                this.refresh();
            }
        }).m_252987_(left, bottom, 22, 20).m_253136_());
        this.m_142416_((GuiEventListener)Button.m_253074_((Component)Component.m_237113_((String)"\u25b6"), b -> {
            if ((this.page + 1) * 6 < clips.size()) {
                ++this.page;
                this.refresh();
            }
        }).m_252987_(left + 28, bottom, 22, 20).m_253136_());
        this.m_142416_((GuiEventListener)Button.m_253074_((Component)Component.m_237113_((String)(ClientState.selfDrive ? "\u81ea\u5df1\u5f00\uff1a\u5f00" : "\u81ea\u5df1\u5f00\uff1a\u5173")), b -> OpNet.toServer((Object)new OpNet.SelfDrive(!ClientState.selfDrive))).m_252987_(left + 120, bottom, 84, 20).m_253136_());
        this.m_142416_((GuiEventListener)Button.m_253074_((Component)Component.m_237113_((String)"\u63a5\u7ba1"), b -> {
            OpNet.toServer((Object)new OpNet.StopPlay(ClientState.targetVehicle));
            this.m_7379_();
        }).m_252987_(left + 208, bottom, 44, 20).m_253136_());
        this.m_142416_((GuiEventListener)Button.m_253074_((Component)Component.m_237113_((String)"\u5237\u65b0"), b -> OpNet.toServer((Object)new OpNet.ListReq(ClientState.targetVehicle))).m_252987_(left + 90, bottom, 26, 20).m_253136_());
        this.m_142416_((GuiEventListener)Button.m_253074_((Component)Component.m_237113_((String)"\u5173\u95ed"), b -> this.m_7379_()).m_252987_(left + 300, bottom, 44, 20).m_253136_());
    }

    private void play(String id, boolean loop) {
        OpNet.toServer((Object)new OpNet.Play(ClientState.targetVehicle, id, loop));
        this.m_7379_();
        if (this.f_96541_ != null && this.f_96541_.f_91074_ != null) {
            this.f_96541_.f_91074_.m_5661_((Component)Component.m_237113_((String)(ClientState.selfDrive ? "[\u590d\u523b] \u81ea\u5df1\u590d\u523b\u9a7e\u9a76\uff1a\u5750\u5728\u9a7e\u9a76\u4f4d\u63e1\u7740\u76d8\u5c31\u884c\uff0c\u677e\u624b\u4f1a\u505c" : "[\u590d\u523b] \u5f00\u59cb\u590d\u523b\u2026\u9a7e\u9a76\u4f4d\u8981\u7a7a\u7740\uff0c\u522b\u7684\u5ea7\u4f4d\u968f\u610f")), true);
        }
    }

    public void m_88315_(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int idx;
        this.m_280273_(g);
        super.m_88315_(g, mouseX, mouseY, partialTick);
        boolean riding = this.f_96541_ != null && this.f_96541_.f_91074_ != null && ClientState.targetVehicle != null && this.f_96541_.f_91074_.m_20202_() != null && this.f_96541_.f_91074_.m_20202_().m_20148_().equals(ClientState.targetVehicle);
        String title = (String)(ClientState.targetName.isEmpty() ? "\u590d\u523b\u9a7e\u9a76" : "\u590d\u523b\u9a7e\u9a76 \u00b7 " + ClientState.targetName) + (riding ? "\uff08\u4f60\u6b63\u5750\u5728\u8f66\u91cc\uff09" : "");
        g.m_280653_(this.f_96547_, (Component)Component.m_237113_((String)title), this.f_96543_ / 2, 20, 0xFFFFFF);
        g.m_280653_(this.f_96547_, (Component)Component.m_237113_((String)"\u25b6 \u653e\u4e00\u6b21   \u21bb \u5faa\u73af   \u2715 \u5220\u9664   \u63a5\u7ba1\uff1d\u505c\u4e0b    \u81ea\u5df1\u5f00\uff1d\u53ef\u5750\u9a7e\u9a76\u4f4d\uff08\u677e\u624b\u5c31\u505c\uff09"), this.f_96543_ / 2, 34, 0xA0A0A0);
        List<OpNet.ClipList.Entry> clips = ClientState.clips;
        if (clips.isEmpty()) {
            g.m_280653_(this.f_96547_, (Component)Component.m_237113_((String)"\u8fd9\u53f0\u8f66\u8fd8\u6ca1\u6709\u7247\u6bb5\u3002\u5750\u8fdb\u9a7e\u9a76\u4f4d\u6309 F8 \u5f55\u4e00\u6bb5\u3002"), this.f_96543_ / 2, this.f_96544_ / 2, 0xCCCCCC);
            return;
        }
        int left = this.f_96543_ / 2 - 190;
        int top = 52;
        for (int i = 0; i < 6 && (idx = this.page * 6 + i) < clips.size(); ++i) {
            OpNet.ClipList.Entry e = clips.get(idx);
            int y = top + i * 24;
            g.m_280056_(this.f_96547_, e.name(), left, y + 5, 0xFFFFFF, false);
            String sub = Clip.clockOf(e.frames()) + " \u00b7 " + Math.round(e.distance()) + " \u683c";
            g.m_280056_(this.f_96547_, sub, left + 130, y + 5, 0x9E9E9E, false);
        }
    }

    public boolean m_7043_() {
        return false;
    }
}

