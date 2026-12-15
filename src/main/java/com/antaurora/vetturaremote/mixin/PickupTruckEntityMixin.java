/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.antaurora.vettura.vehicle.PickupTruckEntity
 *  com.antaurora.vettura.vehicle.physics.VehiclePhysics
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.antaurora.vetturaremote.mixin;

import com.antaurora.vettura.vehicle.PickupTruckEntity;
import com.antaurora.vettura.vehicle.physics.VehiclePhysics;
import com.antaurora.vetturaremote.RemoteControlServer;
import com.antaurora.vetturaremote.RemoteHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PickupTruckEntity.class}, remap=false)
public abstract class PickupTruckEntityMixin {
    @Inject(method={"m_8119_"}, at={@At(value="HEAD")})
    private void vetturaRemote$head(CallbackInfo ci) {
        VehiclePhysics physics;
        PickupTruckEntity self = (PickupTruckEntity)this;
        RemoteHooks.enter(self);
        if (!self.m_9236_().f_46443_ && RemoteControlServer.active(self) && (physics = self.devPhysics()) != null && physics.asleep) {
            physics.wake();
        }
    }

    @Inject(method={"m_8119_"}, at={@At(value="RETURN")})
    private void vetturaRemote$end(CallbackInfo ci) {
        RemoteHooks.exit();
    }
}

