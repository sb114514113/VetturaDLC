/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.event.ServerChatEvent
 */
package com.antaurora.vetturaopreplay;

import com.antaurora.vetturaopreplay.ClipBinding;
import com.antaurora.vetturaopreplay.PlaySessions;
import com.antaurora.vetturaopreplay.net.OpNet;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.ServerChatEvent;

public final class PlayerModes {
    public static final String TAKE_OVER = "\u6211\u8981\u63a5\u7ba1";
    public static final String SELF_DRIVE = "\u6211\u8981\u81ea\u5df1\u590d\u523b\u9a7e\u9a76";
    private static final Set<UUID> SELF = new HashSet<UUID>();

    private PlayerModes() {
    }

    public static boolean selfDrive(UUID id) {
        return SELF.contains(id);
    }

    public static void disarm(UUID id) {
        SELF.remove(id);
    }

    public static void takeOver(ServerPlayer player) {
        if (player == null) {
            return;
        }
        boolean stopped = PlaySessions.stopForPlayer(player, "\u4f60\u63a5\u7ba1\u4e86\uff0c\u590d\u523b\u7ed3\u675f");
        if (SELF.remove(player.m_20148_())) {
            PlayerModes.note(player, "\u5df2\u9000\u51fa\u81ea\u5df1\u590d\u523b\u9a7e\u9a76\u6a21\u5f0f", ChatFormatting.GRAY);
            OpNet.toPlayer(player, (Object)new OpNet.ModeState(false));
        }
        if (!stopped) {
            PlayerModes.note(player, "\u73b0\u5728\u6ca1\u6709\u5728\u590d\u523b\u7684\u8f66\u8981\u63a5\u7ba1", ChatFormatting.GRAY);
        }
    }

    public static void toggleSelf(ServerPlayer player) {
        if (player != null) {
            PlayerModes.setSelf(player, !PlayerModes.selfDrive(player.m_20148_()));
        }
    }

    public static void setSelf(ServerPlayer player, boolean on) {
        if (player == null) {
            return;
        }
        if (on) {
            if (!ClipBinding.gripping((Player)player)) {
                PlayerModes.note(player, "\u5148\u5750\u8fdb\u9a7e\u9a76\u4f4d\uff0c\u53f3\u952e\u63e1\u4f4f\u65b9\u5411\u76d8\uff08HUD \u663e\u793a\u300c\u677e\u5f00\u65b9\u5411\u76d8\u300d\uff09\uff0c\u518d\u5f00\u8fd9\u4e2a", ChatFormatting.RED);
                OpNet.toPlayer(player, (Object)new OpNet.ModeState(PlayerModes.selfDrive(player.m_20148_())));
                return;
            }
            SELF.add(player.m_20148_());
            PlayerModes.note(player, "\u5df2\u8fdb\u5165\u81ea\u5df1\u590d\u523b\u9a7e\u9a76\u6a21\u5f0f\uff1a\u53ef\u4ee5\u5750\u5728\u9a7e\u9a76\u4f4d\u653e\uff0c\u677e\u624b\u5c31\u505c", ChatFormatting.GOLD);
        } else {
            SELF.remove(player.m_20148_());
            PlayerModes.note(player, "\u5df2\u9000\u51fa\u81ea\u5df1\u590d\u523b\u9a7e\u9a76\u6a21\u5f0f", ChatFormatting.GRAY);
        }
        OpNet.toPlayer(player, (Object)new OpNet.ModeState(PlayerModes.selfDrive(player.m_20148_())));
    }

    public static boolean onChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        if (player == null) {
            return false;
        }
        String raw = event.getRawText() == null ? "" : event.getRawText();
        String text = raw.replaceAll("\\s+", "");
        if (text.equals(TAKE_OVER)) {
            event.setCanceled(true);
            PlayerModes.takeOver(player);
            return true;
        }
        if (text.equals(SELF_DRIVE)) {
            event.setCanceled(true);
            if (!ClipBinding.gripping((Player)player)) {
                PlayerModes.note(player, "\u5148\u5750\u8fdb\u9a7e\u9a76\u4f4d\uff0c\u53f3\u952e\u90a3\u4e2a\u65b9\u5411\u76d8\u628a\u8f66\u63e1\u4f4f\uff08HUD \u4f1a\u663e\u793a\u300c\u677e\u5f00\u65b9\u5411\u76d8\u300d\uff09\uff0c\u518d\u4e0b\u8fd9\u53e5", ChatFormatting.RED);
                return true;
            }
            SELF.add(player.m_20148_());
            PlayerModes.note(player, "\u5df2\u8fdb\u5165\u81ea\u5df1\u590d\u523b\u9a7e\u9a76\u6a21\u5f0f\uff1a\u590d\u523b\u65f6\u4f60\u53ef\u4ee5\u5750\u8fdb\u9a7e\u9a76\u4f4d\uff0c\u677e\u624b\u5c31\u505c\uff0c\u8fd9\u6bb5\u8dd1\u5b8c\u81ea\u52a8\u9000\u51fa", ChatFormatting.GOLD);
            OpNet.toPlayer(player, (Object)new OpNet.ModeState(true));
            return true;
        }
        return false;
    }

    private static void note(ServerPlayer player, String text, ChatFormatting color) {
        player.m_213846_((Component)Component.m_237113_((String)("[\u590d\u523b] " + text)).m_130940_(color));
    }
}

