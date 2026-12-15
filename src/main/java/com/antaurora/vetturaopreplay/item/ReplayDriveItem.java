/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResultHolder
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.TooltipFlag
 *  net.minecraft.world.level.Level
 *  org.jetbrains.annotations.Nullable
 */
package com.antaurora.vetturaopreplay.item;

import com.antaurora.vetturaopreplay.ClipBinding;
import com.antaurora.vetturaopreplay.PlaySessions;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class ReplayDriveItem
extends Item {
    public ReplayDriveItem(Item.Properties properties) {
        super(properties);
    }

    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (!level.f_46443_ && player instanceof ServerPlayer) {
            ServerPlayer sp = (ServerPlayer)player;
            if (player.m_6144_()) {
                PlaySessions.quickPlay(sp, stack);
            } else {
                PlaySessions.openGui(sp, stack);
            }
            return InteractionResultHolder.m_19090_((Object)stack);
        }
        return InteractionResultHolder.m_19092_((Object)stack, (boolean)level.f_46443_);
    }

    public void m_7373_(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        UUID bound = ClipBinding.bound(stack);
        if (bound == null) {
            tooltip.add((Component)Component.m_237113_((String)"\u672a\u7ed1\u5b9a \u00b7 \u53f3\u952e\u4e00\u53f0\u8f66\u5c31\u5f52\u5b83").m_130940_(ChatFormatting.YELLOW));
        } else {
            tooltip.add((Component)Component.m_237113_((String)("\u5df2\u7ed1\u5b9a\uff1a" + ClipBinding.boundName(stack))).m_130940_(ChatFormatting.GOLD));
            tooltip.add((Component)Component.m_237113_((String)"\u53ea\u653e\u8fd9\u4e00\u53f0\u8f66\u5f55\u7684\u7247\u6bb5").m_130940_(ChatFormatting.DARK_GRAY));
        }
        tooltip.add((Component)Component.m_237113_((String)"\u53f3\u952e\u8f66\u8f86\uff1a\u6253\u5f00\u8fd9\u53f0\u8f66\u7684\u590d\u523b\u754c\u9762").m_130940_(ChatFormatting.GRAY));
        tooltip.add((Component)Component.m_237113_((String)"\u6f5c\u884c\u53f3\u952e\uff1a\u76f4\u63a5\u653e\u79bb\u5b83\u6700\u8fd1\u7684\u8282\u70b9").m_130940_(ChatFormatting.GRAY));
        tooltip.add((Component)Component.m_237113_((String)"\u8f66\u8981\u5148\u5f00\u56de\u8282\u70b9\u9644\u8fd1\uff0c\u9a7e\u9a76\u4f4d\u7559\u7a7a").m_130940_(ChatFormatting.DARK_GRAY));
    }
}

