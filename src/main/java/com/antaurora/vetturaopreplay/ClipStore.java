/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.world.level.storage.LevelResource
 */
package com.antaurora.vetturaopreplay;

import com.antaurora.vetturaopreplay.Clip;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

public final class ClipStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private ClipStore() {
    }

    public static Path dir(MinecraftServer server) {
        Path p = server.m_129843_(LevelResource.f_78182_).resolve("vettura_opreplay");
        try {
            Files.createDirectories(p, new FileAttribute[0]);
        }
        catch (IOException iOException) {
            // empty catch block
        }
        return p;
    }

    public static List<Clip> list(MinecraftServer server) {
        ArrayList<Clip> out = new ArrayList<Clip>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(ClipStore.dir(server), "*.json");){
            for (Path p : ds) {
                Clip c2 = ClipStore.load(p);
                if (c2 == null || c2.frames <= 0) continue;
                out.add(c2);
            }
        }
        catch (IOException iOException) {
            // empty catch block
        }
        out.sort(Comparator.comparingLong(c -> c.created).reversed());
        return out;
    }

    public static Clip nearest(MinecraftServer server, String dim, double x, double z) {
        Clip best = null;
        double bd = Double.MAX_VALUE;
        for (Clip c : ClipStore.list(server)) {
            double dz;
            double dx;
            double d;
            if (!c.dim.isEmpty() && !c.dim.equals(dim) || !((d = (dx = c.x - x) * dx + (dz = c.z - z) * dz) < bd)) continue;
            bd = d;
            best = c;
        }
        return best;
    }

    public static Clip byId(MinecraftServer server, String id) {
        for (Clip c : ClipStore.list(server)) {
            if (!c.id.equals(id)) continue;
            return c;
        }
        return null;
    }

    public static Clip load(Path p) {
        Clip clip;
        block8: {
            BufferedReader r = Files.newBufferedReader(p, StandardCharsets.UTF_8);
            try {
                JsonObject o = JsonParser.parseReader((Reader)r).getAsJsonObject();
                Clip c = Clip.fromJson(o);
                c.file = p;
                clip = c;
                if (r == null) break block8;
            }
            catch (Throwable throwable) {
                try {
                    if (r != null) {
                        try {
                            ((Reader)r).close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (Exception e) {
                    return null;
                }
            }
            ((Reader)r).close();
        }
        return clip;
    }

    public static Path save(MinecraftServer server, Clip c) {
        Path path;
        block9: {
            if (c.id == null || c.id.isEmpty()) {
                c.id = "clip-" + c.created;
            }
            Path p = ClipStore.dir(server).resolve(c.id + ".json");
            BufferedWriter w = Files.newBufferedWriter(p, StandardCharsets.UTF_8, new OpenOption[0]);
            try {
                GSON.toJson((JsonElement)c.toJson(), (Appendable)w);
                c.file = p;
                path = p;
                if (w == null) break block9;
            }
            catch (Throwable throwable) {
                try {
                    if (w != null) {
                        try {
                            ((Writer)w).close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (Exception e) {
                    return null;
                }
            }
            ((Writer)w).close();
        }
        return path;
    }

    public static boolean delete(MinecraftServer server, String id) {
        Clip c = ClipStore.byId(server, id);
        if (c == null || c.file == null) {
            return false;
        }
        try {
            return Files.deleteIfExists(c.file);
        }
        catch (IOException e) {
            return false;
        }
    }
}

