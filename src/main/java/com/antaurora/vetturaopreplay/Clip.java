/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 */
package com.antaurora.vetturaopreplay;

import com.antaurora.vetturaopreplay.Snapshot;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;

public final class Clip {
    public static final int VERSION = 5;
    public int version = 5;
    public String id = "";
    public String name = "";
    public String vehicle = "";
    public String uid = "";
    public String dim = "";
    public int wheels;
    public double x;
    public double y;
    public double z;
    public float yaw;
    public double distance;
    public int frames;
    public long created;
    public byte[] data = new byte[0];
    public transient Path file;

    public static Clip fromJson(JsonObject o) {
        Clip c = new Clip();
        c.version = o.has("version") ? o.get("version").getAsInt() : 5;
        c.id = o.has("id") ? o.get("id").getAsString() : "";
        c.name = o.has("name") ? o.get("name").getAsString() : "\u672a\u547d\u540d";
        c.vehicle = o.has("vehicle") ? o.get("vehicle").getAsString() : "";
        c.uid = o.has("uid") ? o.get("uid").getAsString() : "";
        c.dim = o.has("dim") ? o.get("dim").getAsString() : "";
        c.wheels = o.has("wheels") ? o.get("wheels").getAsInt() : 0;
        c.x = o.has("x") ? o.get("x").getAsDouble() : 0.0;
        c.y = o.has("y") ? o.get("y").getAsDouble() : 0.0;
        c.z = o.has("z") ? o.get("z").getAsDouble() : 0.0;
        c.yaw = o.has("yaw") ? o.get("yaw").getAsFloat() : 0.0f;
        c.distance = o.has("distance") ? o.get("distance").getAsDouble() : 0.0;
        c.frames = o.has("frames") ? o.get("frames").getAsInt() : 0;
        c.created = o.has("created") ? o.get("created").getAsLong() : 0L;
        byte[] byArray = c.data = o.has("data") && !o.get("data").getAsString().isEmpty() ? Base64.getDecoder().decode(o.get("data").getAsString()) : new byte[]{};
        if (c.id.isEmpty()) {
            c.id = "clip-" + c.created;
        }
        if (c.wheels > 0) {
            int fit = c.data.length / Snapshot.bytes(c.wheels);
            if (c.frames > fit) {
                c.frames = fit;
            }
        } else {
            c.frames = 0;
        }
        return c;
    }

    public JsonObject toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("version", (Number)5);
        o.addProperty("id", this.id);
        o.addProperty("name", this.name);
        o.addProperty("vehicle", this.vehicle);
        o.addProperty("uid", this.uid);
        o.addProperty("dim", this.dim);
        o.addProperty("wheels", (Number)this.wheels);
        o.addProperty("x", (Number)this.x);
        o.addProperty("y", (Number)this.y);
        o.addProperty("z", (Number)this.z);
        o.addProperty("yaw", (Number)Float.valueOf(this.yaw));
        o.addProperty("distance", (Number)this.distance);
        o.addProperty("frames", (Number)this.frames);
        o.addProperty("created", (Number)this.created);
        o.addProperty("data", Base64.getEncoder().encodeToString(this.data));
        return o;
    }

    public Snapshot snapshot(int i) {
        if (this.wheels <= 0 || i < 0 || i >= this.frames) {
            return null;
        }
        return Snapshot.decode(this.data, i * Snapshot.bytes(this.wheels), this.wheels);
    }

    public double seconds() {
        return (double)this.frames / 20.0;
    }

    public String vehicleShort() {
        int i = this.vehicle.indexOf(58);
        return i >= 0 ? this.vehicle.substring(i + 1) : this.vehicle;
    }

    public String clock() {
        return Clip.clockOf(this.frames);
    }

    public static String defaultName(long millis) {
        return new SimpleDateFormat("MM-dd HH:mm").format(new Date(millis)) + " \u9a7e\u9a76";
    }

    public static String clockOf(int ticks) {
        int total = ticks / 20;
        return String.format("%d:%02d", total / 60, total % 60);
    }
}

