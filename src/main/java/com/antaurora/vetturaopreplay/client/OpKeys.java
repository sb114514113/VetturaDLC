/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  net.minecraft.client.KeyMapping
 *  net.minecraftforge.client.settings.IKeyConflictContext
 *  net.minecraftforge.client.settings.KeyConflictContext
 */
package com.antaurora.vetturaopreplay.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;

public final class OpKeys {
    public static final String CATEGORY = "key.categories.vettura_opreplay";
    public static final KeyMapping RECORD = new KeyMapping("key.vettura_opreplay.record", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 297, "key.categories.vettura_opreplay");
    public static final KeyMapping LIST = new KeyMapping("key.vettura_opreplay.list", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 298, "key.categories.vettura_opreplay");
    public static final KeyMapping ABORT = new KeyMapping("key.vettura_opreplay.abort", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 296, "key.categories.vettura_opreplay");
    public static final KeyMapping[] ALL = new KeyMapping[]{RECORD, LIST, ABORT};

    private OpKeys() {
    }
}

