/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.antaurora.vettura.vehicle.PickupTruckEntity
 *  javax.annotation.Nullable
 *  net.minecraft.ChatFormatting
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.InteractionResultHolder
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.TooltipFlag
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$EntityInteract
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 */
package com.antaurora.vetturaremote;

import com.antaurora.vettura.vehicle.PickupTruckEntity;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class RemoteWheelItem
extends Item {
    public static final String TAG_VEHICLE = "Vehicle";
    public static final String TAG_DIM = "Dim";
    public static final String TAG_ON = "On";

    public RemoteWheelItem(Item.Properties properties) {
        super(properties);
    }

    public static boolean isRemote(ItemStack stack) {
        return stack.m_41720_() instanceof RemoteWheelItem;
    }

    public static boolean isOn(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        return tag != null && tag.m_128471_(TAG_ON);
    }

    @Nullable
    public static UUID linkedVehicle(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        if (tag == null || !tag.m_128403_(TAG_VEHICLE)) {
            return null;
        }
        return tag.m_128342_(TAG_VEHICLE);
    }

    public static void link(ItemStack stack, PickupTruckEntity truck) {
        CompoundTag tag = stack.m_41784_();
        tag.m_128362_(TAG_VEHICLE, truck.m_20148_());
        tag.m_128359_(TAG_DIM, truck.m_9236_().m_46472_().m_135782_().toString());
        tag.m_128379_(TAG_ON, true);
    }

    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (player.m_19907_(6.0, 0.0f, false).m_6662_() != HitResult.Type.MISS) {
            return InteractionResultHolder.m_19098_((Object)stack);
        }
        if (!level.f_46443_) {
            CompoundTag tag = stack.m_41784_();
            if (!tag.m_128403_(TAG_VEHICLE)) {
                player.m_5661_((Component)Component.m_237115_((String)"message.vettura_remote.not_linked").m_130940_(ChatFormatting.RED), true);
                return InteractionResultHolder.m_19100_((Object)stack);
            }
            boolean on = !tag.m_128471_(TAG_ON);
            tag.m_128379_(TAG_ON, on);
            player.m_5661_((Component)Component.m_237115_((String)(on ? "message.vettura_remote.on" : "message.vettura_remote.off")).m_130940_(on ? ChatFormatting.AQUA : ChatFormatting.GRAY), true);
        }
        return InteractionResultHolder.m_19092_((Object)stack, (boolean)level.f_46443_);
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        ItemStack stack = event.getItemStack();
        if (!RemoteWheelItem.isRemote(stack)) {
            return;
        }
        Entity entity = event.getTarget();
        if (!(entity instanceof PickupTruckEntity)) {
            return;
        }
        PickupTruckEntity truck = (PickupTruckEntity)entity;
        if (!event.getEntity().m_9236_().f_46443_) {
            RemoteWheelItem.link(stack, truck);
            event.getEntity().m_5661_((Component)Component.m_237110_((String)"message.vettura_remote.linked", (Object[])new Object[]{truck.m_7755_()}).m_130940_(ChatFormatting.AQUA), false);
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    public void m_7373_(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = stack.m_41783_();
        boolean linked = tag != null && tag.m_128403_(TAG_VEHICLE);
        tooltip.add((Component)Component.m_237115_((String)(linked ? "tooltip.vettura_remote.linked" : "tooltip.vettura_remote.unlinked")).m_130940_(linked ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        if (linked) {
            boolean on = tag.m_128471_(TAG_ON);
            tooltip.add((Component)Component.m_237115_((String)(on ? "tooltip.vettura_remote.power_on" : "tooltip.vettura_remote.power_off")).m_130940_(on ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY));
        }
        tooltip.add((Component)Component.m_237115_((String)"tooltip.vettura_remote.hint_link").m_130940_(ChatFormatting.DARK_GRAY));
        tooltip.add((Component)Component.m_237115_((String)"tooltip.vettura_remote.hint_toggle").m_130940_(ChatFormatting.DARK_GRAY));
        tooltip.add((Component)Component.m_237115_((String)"tooltip.vettura_remote.hint_keys").m_130940_(ChatFormatting.DARK_GRAY));
    }
}

