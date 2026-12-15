/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.antaurora.vettura.vehicle.PickupTruckEntity
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 */
package com.antaurora.vetturaopreplay;

import com.antaurora.vettura.vehicle.PickupTruckEntity;
import com.antaurora.vetturaopreplay.item.ReplayDriveItem;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class ClipBinding {
    private static final String KEY_ID = "Vehicle";
    private static final String KEY_NAME = "VehicleName";

    private ClipBinding() {
    }

    public static UUID bound(ItemStack stack) {
        if (stack == null || stack.m_41619_() || !stack.m_41782_()) {
            return null;
        }
        CompoundTag tag = stack.m_41783_();
        if (tag == null || !tag.m_128403_(KEY_ID)) {
            return null;
        }
        return tag.m_128342_(KEY_ID);
    }

    public static void bind(ItemStack stack, PickupTruckEntity truck) {
        CompoundTag tag = stack.m_41784_();
        tag.m_128362_(KEY_ID, truck.m_20148_());
        tag.m_128359_(KEY_NAME, truck.m_7755_().getString());
    }

    public static void unbind(ItemStack stack) {
        CompoundTag tag;
        if (stack.m_41782_() && (tag = stack.m_41783_()) != null) {
            tag.m_128473_(KEY_ID);
            tag.m_128473_(KEY_NAME);
        }
    }

    public static String boundName(ItemStack stack) {
        if (stack == null || !stack.m_41782_()) {
            return "";
        }
        CompoundTag tag = stack.m_41783_();
        return tag != null && tag.m_128441_(KEY_NAME) ? tag.m_128461_(KEY_NAME) : "";
    }

    public static ItemStack heldReplayItem(Player player) {
        if (player == null) {
            return null;
        }
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack s = player.m_21120_(hand);
            if (!(s.m_41720_() instanceof ReplayDriveItem)) continue;
            return s;
        }
        return null;
    }

    public static boolean gripping(Player player) {
        if (player == null) {
            return false;
        }
        Entity entity = player.m_20202_();
        if (!(entity instanceof PickupTruckEntity)) {
            return false;
        }
        PickupTruckEntity truck = (PickupTruckEntity)entity;
        return truck.seatOf((Entity)player) == 0 && truck.wheelHeld();
    }
}

