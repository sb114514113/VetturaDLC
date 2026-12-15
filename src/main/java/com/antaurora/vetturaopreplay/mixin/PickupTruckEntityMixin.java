/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.antaurora.vettura.vehicle.PickupTruckEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.antaurora.vetturaopreplay.mixin;

import com.antaurora.vettura.vehicle.PickupTruckEntity;
import com.antaurora.vetturaopreplay.Hooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PickupTruckEntity.class}, remap=false)
public abstract class PickupTruckEntityMixin {
    @Inject(method={"m_8119_"}, at={@At(value="HEAD")})
    private void vetturaOpReplay$head(CallbackInfo ci) {
        Hooks.head((PickupTruckEntity)this);
    }

    @Inject(method={"m_8119_"}, at={@At(value="RETURN")})
    private void vetturaOpReplay$tail(CallbackInfo ci) {
        Hooks.tail((PickupTruckEntity)this);
    }
}

