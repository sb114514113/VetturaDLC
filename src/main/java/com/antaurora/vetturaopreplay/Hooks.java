/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.antaurora.vettura.vehicle.PickupTruckEntity
 *  com.antaurora.vettura.vehicle.physics.VehiclePhysics
 */
package com.antaurora.vetturaopreplay;

import com.antaurora.vettura.vehicle.PickupTruckEntity;
import com.antaurora.vettura.vehicle.physics.VehiclePhysics;
import com.antaurora.vetturaopreplay.PlaySessions;
import com.antaurora.vetturaopreplay.Snapshot;
import java.util.function.BiConsumer;

public final class Hooks {
    private static final ThreadLocal<PickupTruckEntity> CURRENT = new ThreadLocal();
    public static volatile BiConsumer<PickupTruckEntity, Snapshot> capture;
    public static volatile PlayApply playApply;

    private Hooks() {
    }

    public static void head(PickupTruckEntity truck) {
        CURRENT.set(truck);
        if (!truck.m_9236_().m_5776_()) {
            PlaySessions.beforeVehicleTick(truck);
        }
    }

    public static void tail(PickupTruckEntity truck) {
        try {
            if (!truck.m_9236_().m_5776_()) {
                PlaySessions.afterVehicleTick(truck);
            }
        }
        finally {
            CURRENT.remove();
        }
    }

    public static void afterStep(VehiclePhysics physics) {
        PickupTruckEntity truck = CURRENT.get();
        if (truck == null) {
            return;
        }
        if (truck.m_9236_().m_5776_()) {
            PlayApply a = playApply;
            if (a != null && a.apply(truck, physics)) {
                return;
            }
            BiConsumer<PickupTruckEntity, Snapshot> c = capture;
            if (c != null) {
                c.accept(truck, Snapshot.of(truck, physics));
            }
            return;
        }
        PlaySessions.afterStep(truck, physics);
    }

    public static interface PlayApply {
        public boolean apply(PickupTruckEntity var1, VehiclePhysics var2);
    }
}

