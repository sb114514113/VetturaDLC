/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.antaurora.vettura.vehicle.PickupTruckEntity
 *  com.antaurora.vettura.vehicle.physics.VehicleInput
 */
package com.antaurora.vetturaremote;

import com.antaurora.vettura.vehicle.PickupTruckEntity;
import com.antaurora.vettura.vehicle.physics.VehicleInput;
import com.antaurora.vetturaremote.RemoteControlServer;

public final class RemoteHooks {
    private static final ThreadLocal<PickupTruckEntity> CURRENT = new ThreadLocal();

    private RemoteHooks() {
    }

    public static void enter(PickupTruckEntity truck) {
        CURRENT.set(truck);
    }

    public static void exit() {
        CURRENT.remove();
    }

    public static VehicleInput apply(VehicleInput original) {
        PickupTruckEntity truck = CURRENT.get();
        if (truck == null || truck.m_9236_().f_46443_) {
            return original;
        }
        return RemoteControlServer.input(truck, original);
    }
}

