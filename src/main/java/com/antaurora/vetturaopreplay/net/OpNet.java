/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.network.NetworkEvent$Context
 *  net.minecraftforge.network.NetworkRegistry$ChannelBuilder
 *  net.minecraftforge.network.PacketDistributor
 *  net.minecraftforge.network.simple.SimpleChannel
 */
package com.antaurora.vetturaopreplay.net;

import com.antaurora.vetturaopreplay.Clip;
import com.antaurora.vetturaopreplay.PlaySessions;
import com.antaurora.vetturaopreplay.PlayerModes;
import com.antaurora.vetturaopreplay.RecSessions;
import com.antaurora.vetturaopreplay.client.ClientPlay;
import com.antaurora.vetturaopreplay.client.ClientState;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class OpNet {
    private static final String PROTOCOL = "5";
    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder.named((ResourceLocation)new ResourceLocation("vettura_opreplay", "main")).networkProtocolVersion(() -> "5").clientAcceptedVersions("5"::equals).serverAcceptedVersions("5"::equals).simpleChannel();

    private OpNet() {
    }

    public static void register() {
        int i = 0;
        CHANNEL.messageBuilder(RecStart.class, i++).encoder(RecStart::encode).decoder(RecStart::decode).consumerMainThread(RecStart::handle).add();
        CHANNEL.messageBuilder(RecSample.class, i++).encoder(RecSample::encode).decoder(RecSample::decode).consumerMainThread(RecSample::handle).add();
        CHANNEL.messageBuilder(RecStop.class, i++).encoder(RecStop::encode).decoder(RecStop::decode).consumerMainThread(RecStop::handle).add();
        CHANNEL.messageBuilder(ListReq.class, i++).encoder(ListReq::encode).decoder(ListReq::decode).consumerMainThread(ListReq::handle).add();
        CHANNEL.messageBuilder(Play.class, i++).encoder(Play::encode).decoder(Play::decode).consumerMainThread(Play::handle).add();
        CHANNEL.messageBuilder(StopPlay.class, i++).encoder(StopPlay::encode).decoder(StopPlay::decode).consumerMainThread(StopPlay::handle).add();
        CHANNEL.messageBuilder(ClipList.class, i++).encoder(ClipList::encode).decoder(ClipList::decode).consumerMainThread(ClipList::handle).add();
        CHANNEL.messageBuilder(Status.class, i++).encoder(Status::encode).decoder(Status::decode).consumerMainThread(Status::handle).add();
        CHANNEL.messageBuilder(Delete.class, i++).encoder(Delete::encode).decoder(Delete::decode).consumerMainThread(Delete::handle).add();
        CHANNEL.messageBuilder(OpenGui.class, i++).encoder(OpenGui::encode).decoder(OpenGui::decode).consumerMainThread(OpenGui::handle).add();
        CHANNEL.messageBuilder(GuiReq.class, i++).encoder(GuiReq::encode).decoder(GuiReq::decode).consumerMainThread(GuiReq::handle).add();
        CHANNEL.messageBuilder(SelfDrive.class, i++).encoder(SelfDrive::encode).decoder(SelfDrive::decode).consumerMainThread(SelfDrive::handle).add();
        CHANNEL.messageBuilder(ModeState.class, i++).encoder(ModeState::encode).decoder(ModeState::decode).consumerMainThread(ModeState::handle).add();
        CHANNEL.messageBuilder(PlayMeta.class, i++).encoder(PlayMeta::encode).decoder(PlayMeta::decode).consumerMainThread(PlayMeta::handle).add();
        CHANNEL.messageBuilder(FrameChunk.class, i++).encoder(FrameChunk::encode).decoder(FrameChunk::decode).consumerMainThread(FrameChunk::handle).add();
        CHANNEL.messageBuilder(FrameReq.class, i++).encoder(FrameReq::encode).decoder(FrameReq::decode).consumerMainThread(FrameReq::handle).add();
        CHANNEL.messageBuilder(PlayEnd.class, i++).encoder(PlayEnd::encode).decoder(PlayEnd::decode).consumerMainThread(PlayEnd::handle).add();
        CHANNEL.messageBuilder(PlayDone.class, i++).encoder(PlayDone::encode).decoder(PlayDone::decode).consumerMainThread(PlayDone::handle).add();
    }

    public static void toServer(Object msg) {
        CHANNEL.sendToServer(msg);
    }

    public static void toPlayer(ServerPlayer player, Object msg) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }

    public record RecStart(UUID vehicle, double x, double y, double z, float yaw, int wheels) {
        public static void encode(RecStart m, FriendlyByteBuf buf) {
            buf.m_130077_(m.vehicle);
            buf.writeDouble(m.x);
            buf.writeDouble(m.y);
            buf.writeDouble(m.z);
            buf.writeFloat(m.yaw);
            buf.m_130130_(m.wheels);
        }

        public static RecStart decode(FriendlyByteBuf buf) {
            return new RecStart(buf.m_130259_(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.m_130242_());
        }

        public static void handle(RecStart m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> RecSessions.start(ctx.getSender(), m));
            ctx.setPacketHandled(true);
        }
    }

    public record RecSample(byte[] frame) {
        public static void encode(RecSample m, FriendlyByteBuf buf) {
            buf.m_130087_(m.frame);
        }

        public static RecSample decode(FriendlyByteBuf buf) {
            return new RecSample(buf.m_130101_(8192));
        }

        public static void handle(RecSample m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> RecSessions.sample(ctx.getSender(), m.frame));
            ctx.setPacketHandled(true);
        }
    }

    public record RecStop() {
        public static void encode(RecStop m, FriendlyByteBuf buf) {
        }

        public static RecStop decode(FriendlyByteBuf buf) {
            return new RecStop();
        }

        public static void handle(RecStop m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> RecSessions.stop(ctx.getSender()));
            ctx.setPacketHandled(true);
        }
    }

    public record ListReq(UUID vehicle) {
        public static void encode(ListReq m, FriendlyByteBuf buf) {
            buf.m_130077_(m.vehicle);
        }

        public static ListReq decode(FriendlyByteBuf buf) {
            return new ListReq(buf.m_130259_());
        }

        public static void handle(ListReq m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> RecSessions.sendList(ctx.getSender(), m.vehicle()));
            ctx.setPacketHandled(true);
        }
    }

    public record Play(UUID vehicle, String id, boolean loop) {
        public static void encode(Play m, FriendlyByteBuf buf) {
            buf.m_130077_(m.vehicle);
            buf.m_130072_(m.id, 128);
            buf.writeBoolean(m.loop);
        }

        public static Play decode(FriendlyByteBuf buf) {
            return new Play(buf.m_130259_(), buf.m_130136_(128), buf.readBoolean());
        }

        public static void handle(Play m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> PlaySessions.startOnVehicle(ctx.getSender(), m.vehicle(), m.id(), m.loop()));
            ctx.setPacketHandled(true);
        }
    }

    public record StopPlay(UUID vehicle) {
        public static void encode(StopPlay m, FriendlyByteBuf buf) {
            buf.m_130077_(m.vehicle);
        }

        public static StopPlay decode(FriendlyByteBuf buf) {
            return new StopPlay(buf.m_130259_());
        }

        public static void handle(StopPlay m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> PlaySessions.stopOnVehicle(ctx.getSender(), m.vehicle()));
            ctx.setPacketHandled(true);
        }
    }

    public record ClipList(List<Entry> entries) {
        public static ClipList of(List<Clip> clips) {
            ArrayList<Entry> out = new ArrayList<Entry>();
            for (Clip c : clips) {
                if (out.size() >= 200) break;
                out.add(new Entry(c.id, c.name, c.frames, (float)c.distance, c.vehicle, c.created));
            }
            return new ClipList(out);
        }

        public static void encode(ClipList m, FriendlyByteBuf buf) {
            buf.m_130130_(m.entries.size());
            for (Entry e : m.entries) {
                buf.m_130072_(e.id, 128);
                buf.m_130072_(e.name, 128);
                buf.m_130130_(e.frames);
                buf.writeFloat(e.distance);
                buf.m_130072_(e.vehicle, 128);
                buf.writeLong(e.created);
            }
        }

        public static ClipList decode(FriendlyByteBuf buf) {
            int n = buf.m_130242_();
            ArrayList<Entry> out = new ArrayList<Entry>(Math.max(0, Math.min(n, 256)));
            for (int i = 0; i < n; ++i) {
                out.add(new Entry(buf.m_130136_(128), buf.m_130136_(128), buf.m_130242_(), buf.readFloat(), buf.m_130136_(128), buf.readLong()));
            }
            return new ClipList(out);
        }

        public static void handle(ClipList m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> ClientState.onList(m.entries));
            ctx.setPacketHandled(true);
        }

        public record Entry(String id, String name, int frames, float distance, String vehicle, long created) {
        }
    }

    public record Status(int entityId, int phase, String name, int idx, int frames, boolean loop, float speed, float drift, float distance, int recTicks) {
        public static final int PHASE_NONE = 0;
        public static final int PHASE_REC = 1;
        public static final int PHASE_PLAY = 2;

        public static void encode(Status m, FriendlyByteBuf buf) {
            buf.m_130130_(m.entityId);
            buf.writeByte(m.phase);
            buf.m_130072_(m.name, 128);
            buf.m_130130_(m.idx);
            buf.m_130130_(m.frames);
            buf.writeBoolean(m.loop);
            buf.writeFloat(m.speed);
            buf.writeFloat(m.drift);
            buf.writeFloat(m.distance);
            buf.m_130130_(m.recTicks);
        }

        public static Status decode(FriendlyByteBuf buf) {
            return new Status(buf.m_130242_(), buf.readByte(), buf.m_130136_(128), buf.m_130242_(), buf.m_130242_(), buf.readBoolean(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.m_130242_());
        }

        public static void handle(Status m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> ClientState.onStatus(m));
            ctx.setPacketHandled(true);
        }
    }

    public record Delete(UUID vehicle, String id) {
        public static void encode(Delete m, FriendlyByteBuf buf) {
            buf.m_130077_(m.vehicle);
            buf.m_130072_(m.id, 128);
        }

        public static Delete decode(FriendlyByteBuf buf) {
            return new Delete(buf.m_130259_(), buf.m_130136_(128));
        }

        public static void handle(Delete m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> RecSessions.delete(ctx.getSender(), m.vehicle(), m.id()));
            ctx.setPacketHandled(true);
        }
    }

    public record OpenGui(UUID vehicle, String name) {
        public static void encode(OpenGui m, FriendlyByteBuf buf) {
            buf.m_130077_(m.vehicle);
            buf.m_130072_(m.name, 64);
        }

        public static OpenGui decode(FriendlyByteBuf buf) {
            return new OpenGui(buf.m_130259_(), buf.m_130136_(64));
        }

        public static void handle(OpenGui m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> ClientState.onOpenGui(m.vehicle(), m.name()));
            ctx.setPacketHandled(true);
        }
    }

    public record GuiReq() {
        public static void encode(GuiReq m, FriendlyByteBuf buf) {
        }

        public static GuiReq decode(FriendlyByteBuf buf) {
            return new GuiReq();
        }

        public static void handle(GuiReq m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> PlaySessions.openGui(ctx.getSender(), null));
            ctx.setPacketHandled(true);
        }
    }

    public record SelfDrive(boolean on) {
        public static void encode(SelfDrive m, FriendlyByteBuf buf) {
            buf.writeBoolean(m.on);
        }

        public static SelfDrive decode(FriendlyByteBuf buf) {
            return new SelfDrive(buf.readBoolean());
        }

        public static void handle(SelfDrive m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> PlayerModes.setSelf(ctx.getSender(), m.on()));
            ctx.setPacketHandled(true);
        }
    }

    public record ModeState(boolean self) {
        public static void encode(ModeState m, FriendlyByteBuf buf) {
            buf.writeBoolean(m.self);
        }

        public static ModeState decode(FriendlyByteBuf buf) {
            return new ModeState(buf.readBoolean());
        }

        public static void handle(ModeState m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> ClientState.onMode(m.self()));
            ctx.setPacketHandled(true);
        }
    }

    public record PlayMeta(long playId, int entityId, int wheels, int frames, int from, String name) {
        public static void encode(PlayMeta m, FriendlyByteBuf buf) {
            buf.writeLong(m.playId);
            buf.m_130130_(m.entityId);
            buf.m_130130_(m.wheels);
            buf.m_130130_(m.frames);
            buf.m_130130_(m.from);
            buf.m_130072_(m.name, 128);
        }

        public static PlayMeta decode(FriendlyByteBuf buf) {
            return new PlayMeta(buf.readLong(), buf.m_130242_(), buf.m_130242_(), buf.m_130242_(), buf.m_130242_(), buf.m_130136_(128));
        }

        public static void handle(PlayMeta m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> ClientPlay.onMeta(m));
            ctx.setPacketHandled(true);
        }
    }

    public record FrameChunk(long playId, int from, int count, byte[] data) {
        public static void encode(FrameChunk m, FriendlyByteBuf buf) {
            buf.writeLong(m.playId);
            buf.m_130130_(m.from);
            buf.m_130130_(m.count);
            buf.m_130087_(m.data);
        }

        public static FrameChunk decode(FriendlyByteBuf buf) {
            return new FrameChunk(buf.readLong(), buf.m_130242_(), buf.m_130242_(), buf.m_130101_(65536));
        }

        public static void handle(FrameChunk m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> ClientPlay.onChunk(m));
            ctx.setPacketHandled(true);
        }
    }

    public record FrameReq(long playId, int from) {
        public static void encode(FrameReq m, FriendlyByteBuf buf) {
            buf.writeLong(m.playId);
            buf.m_130130_(m.from);
        }

        public static FrameReq decode(FriendlyByteBuf buf) {
            return new FrameReq(buf.readLong(), buf.m_130242_());
        }

        public static void handle(FrameReq m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> PlaySessions.onFrameReq(ctx.getSender(), m.playId(), m.from()));
            ctx.setPacketHandled(true);
        }
    }

    public record PlayEnd(long playId) {
        public static void encode(PlayEnd m, FriendlyByteBuf buf) {
            buf.writeLong(m.playId);
        }

        public static PlayEnd decode(FriendlyByteBuf buf) {
            return new PlayEnd(buf.readLong());
        }

        public static void handle(PlayEnd m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> ClientPlay.onEnd(m.playId()));
            ctx.setPacketHandled(true);
        }
    }

    public record PlayDone(long playId) {
        public static void encode(PlayDone m, FriendlyByteBuf buf) {
            buf.writeLong(m.playId);
        }

        public static PlayDone decode(FriendlyByteBuf buf) {
            return new PlayDone(buf.readLong());
        }

        public static void handle(PlayDone m, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> PlaySessions.onPlayDone(ctx.getSender(), m.playId()));
            ctx.setPacketHandled(true);
        }
    }
}

