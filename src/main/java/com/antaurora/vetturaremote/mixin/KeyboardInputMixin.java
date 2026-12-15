/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.player.Input
 *  net.minecraft.client.player.KeyboardInput
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.antaurora.vetturaremote.mixin;

import com.antaurora.vetturaremote.client.RemoteClient;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={KeyboardInput.class}, remap=false)
public abstract class KeyboardInputMixin {
    @Inject(method={"m_214106_"}, at={@At(value="TAIL")})
    private void vetturaRemote$hijack(boolean movingSlowly, float movementMultiplier, CallbackInfo ci) {
        if (!RemoteClient.hijack()) {
            return;
        }
        Input self = (Input)this;
        self.f_108566_ = 0.0f;
        self.f_108570_ = false;
        self.f_108571_ = false;
        if (RemoteClient.stealsPedals()) {
            self.f_108567_ = 0.0f;
            self.f_108568_ = false;
            self.f_108569_ = false;
        }
    }
}

