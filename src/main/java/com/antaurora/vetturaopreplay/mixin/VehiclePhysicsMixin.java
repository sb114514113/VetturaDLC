/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.antaurora.vettura.vehicle.physics.VehicleInput
 *  com.antaurora.vettura.vehicle.physics.VehiclePhysics
 *  com.antaurora.vettura.vehicle.physics.VehicleWorld
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.antaurora.vetturaopreplay.mixin;

import com.antaurora.vettura.vehicle.physics.VehicleInput;
import com.antaurora.vettura.vehicle.physics.VehiclePhysics;
import com.antaurora.vettura.vehicle.physics.VehicleWorld;
import com.antaurora.vetturaopreplay.Hooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={VehiclePhysics.class}, remap=false)
public abstract class VehiclePhysicsMixin {
    @Inject(method={"tick"}, at={@At(value="RETURN")})
    private void vetturaOpReplay$afterStep(VehicleInput input, VehicleWorld world, CallbackInfo ci) {
        Hooks.afterStep((VehiclePhysics)this);
    }
}

