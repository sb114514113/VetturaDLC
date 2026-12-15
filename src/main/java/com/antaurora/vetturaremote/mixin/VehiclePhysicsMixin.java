/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.antaurora.vettura.vehicle.physics.VehicleInput
 *  com.antaurora.vettura.vehicle.physics.VehiclePhysics
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 */
package com.antaurora.vetturaremote.mixin;

import com.antaurora.vettura.vehicle.physics.VehicleInput;
import com.antaurora.vettura.vehicle.physics.VehiclePhysics;
import com.antaurora.vetturaremote.RemoteHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={VehiclePhysics.class}, remap=false)
public abstract class VehiclePhysicsMixin {
    @ModifyVariable(method={"tick"}, at=@At(value="HEAD"), argsOnly=true, index=1)
    private VehicleInput vetturaRemote$override(VehicleInput input) {
        return RemoteHooks.apply(input);
    }
}

