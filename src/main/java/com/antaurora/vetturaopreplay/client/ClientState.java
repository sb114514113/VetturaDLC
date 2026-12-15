/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 */
package com.antaurora.vetturaopreplay.client;

import com.antaurora.vetturaopreplay.client.ClipScreen;
import com.antaurora.vetturaopreplay.net.OpNet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class ClientState {
    public static volatile OpNet.Status status;
    public static volatile long statusAt;
    public static volatile List<OpNet.ClipList.Entry> clips;
    public static volatile boolean selfDrive;
    public static volatile UUID targetVehicle;
    public static volatile String targetName;

    private ClientState() {
    }

    public static void onStatus(OpNet.Status s) {
        status = s;
        statusAt = System.currentTimeMillis();
    }

    public static void onOpenGui(UUID vehicle, String name) {
        targetVehicle = vehicle;
        targetName = name == null ? "" : name;
        clips = new ArrayList<OpNet.ClipList.Entry>();
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91080_ == null || mc.f_91080_ instanceof ClipScreen) {
            mc.m_91152_((Screen)new ClipScreen());
        }
    }

    public static void onMode(boolean self) {
        selfDrive = self;
        ClipScreen s = ClipScreen.current();
        if (s != null) {
            s.refresh();
        }
    }

    public static void onList(List<OpNet.ClipList.Entry> entries) {
        clips = entries == null ? new ArrayList<OpNet.ClipList.Entry>() : new ArrayList<OpNet.ClipList.Entry>(entries);
        ClipScreen s = ClipScreen.current();
        if (s != null) {
            s.refresh();
        }
    }

    public static OpNet.Status live() {
        OpNet.Status s = status;
        if (s == null || System.currentTimeMillis() - statusAt > 2000L) {
            return null;
        }
        return s;
    }

    static {
        clips = new ArrayList<OpNet.ClipList.Entry>();
        targetName = "";
    }
}

