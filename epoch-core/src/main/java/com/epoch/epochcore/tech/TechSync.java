package com.epoch.epochcore.tech;

import com.epoch.epochcore.EpochCore;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server to client: everything the HUD and the skill tree show. Sent every second and after each change. */
public record TechSync(double intel, List<String> techs, String nation, double rate, List<String> nationTechs,
                       String researching, double progress) implements CustomPacketPayload {

    public static final Type<TechSync> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(EpochCore.MODID, "tech_sync"));
    public static final StreamCodec<FriendlyByteBuf, TechSync> CODEC = StreamCodec.of(
            (buf, s) -> {
                buf.writeDouble(s.intel);
                buf.writeCollection(s.techs, FriendlyByteBuf::writeUtf);
                buf.writeUtf(s.nation);
                buf.writeDouble(s.rate);
                buf.writeCollection(s.nationTechs, FriendlyByteBuf::writeUtf);
                buf.writeUtf(s.researching);
                buf.writeDouble(s.progress);
            },
            buf -> new TechSync(buf.readDouble(), buf.readList(FriendlyByteBuf::readUtf), buf.readUtf(), buf.readDouble(),
                    buf.readList(FriendlyByteBuf::readUtf), buf.readUtf(), buf.readDouble()));

    /** What the client has until the first sync arrives (and outside a world). */
    public static final TechSync EMPTY = new TechSync(0, List.of(), "", 0, List.of(), "", 0);

    /** Client side: the last sync received. */
    public static TechSync client = EMPTY;

    @Override
    public Type<TechSync> type() {
        return TYPE;
    }

    /** Client to server: the player clicked a tech node (learn a player tech or research a country tech). */
    public record Start(String tech) implements CustomPacketPayload {
        public static final Type<Start> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(EpochCore.MODID, "tech_start"));
        public static final StreamCodec<FriendlyByteBuf, Start> CODEC =
                ByteBufCodecs.STRING_UTF8.<FriendlyByteBuf>cast().map(Start::new, Start::tech);

        @Override
        public Type<Start> type() {
            return TYPE;
        }
    }
}
