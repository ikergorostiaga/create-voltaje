package com.voltaje.enjambre.red;

import java.util.List;

import com.voltaje.enjambre.VoltajeEnjambre;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Ordenes;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Lo que el juego de cada jugador le pide al servidor, y lo que el servidor les cuenta a los que están cerca. */
public final class Red {

    private static final StreamCodec<RegistryFriendlyByteBuf, Vec3> SITIO = StreamCodec.of((b, v) -> b.writeVec3(v), b -> b.readVec3());

    private Red() {
    }

    /** Una tecla o un botón (ver {@link Ordenes}). */
    public record Orden(int que, int dato) implements CustomPacketPayload {
        public static final Type<Orden> TYPE = new Type<>(VoltajeEnjambre.rl("orden"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Orden> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Orden::que, ByteBufCodecs.VAR_INT, Orden::dato, Orden::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Todo lo que se ve del cuerpo de alguien. */
    public record Estado(int quien, CompoundTag que) implements CustomPacketPayload {
        public static final Type<Estado> TYPE = new Type<>(VoltajeEnjambre.rl("estado"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Estado> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Estado::quien, ByteBufCodecs.TRUSTED_COMPOUND_TAG, Estado::que, Estado::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** La masa propia, que cambia a cada rato. */
    public record Masa(float masa) implements CustomPacketPayload {
        public static final Type<Masa> TYPE = new Type<>(VoltajeEnjambre.rl("masa"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Masa> CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, Masa::masa, Masa::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** ¿Humano o alien? Abre la pantalla para elegir. */
    public record Elegir(boolean si) implements CustomPacketPayload {
        public static final Type<Elegir> TYPE = new Type<>(VoltajeEnjambre.rl("elegir"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Elegir> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Elegir::si, Elegir::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static final int PINCHO = 0, LATIGO = 1, MARTILLO = 2, SALPICA = 3, TRAGA = 4, IMPACTO = 5, REVIENTA = 6, ONDA = 7, RAYO = 8, PISA = 9;

    /** Un dibujo: de quién sale, dónde y con cuánta fuerza. El color es el de la luz del cuerpo. */
    public record Efecto(int que, int quien, Vec3 a, float fuerza, int color) implements CustomPacketPayload {
        public static final Type<Efecto> TYPE = new Type<>(VoltajeEnjambre.rl("efecto"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Efecto> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Efecto::que, ByteBufCodecs.VAR_INT, Efecto::quien, SITIO, Efecto::a, ByteBufCodecs.FLOAT, Efecto::fuerza, ByteBufCodecs.INT,
                Efecto::color, Efecto::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Los bloques que se acaba de comer alguien. */
    public record Devorado(int quien, List<BlockPos> donde, List<Integer> que) implements CustomPacketPayload {
        public static final Type<Devorado> TYPE = new Type<>(VoltajeEnjambre.rl("devorado"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Devorado> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Devorado::quien, BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()), Devorado::donde,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Devorado::que, Devorado::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Lo que dice el enjambre por dentro. */
    public record Voz(Component que) implements CustomPacketPayload {
        public static final Type<Voz> TYPE = new Type<>(VoltajeEnjambre.rl("voz"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Voz> CODEC = StreamCodec.composite(ComponentSerialization.STREAM_CODEC, Voz::que, Voz::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Abre la pantalla de un nido. */
    public record AbreNido(BlockPos donde) implements CustomPacketPayload {
        public static final Type<AbreNido> TYPE = new Type<>(VoltajeEnjambre.rl("abre_nido"));
        public static final StreamCodec<RegistryFriendlyByteBuf, AbreNido> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, AbreNido::donde, AbreNido::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Un botón de la pantalla de un nido. */
    public record PideNido(BlockPos donde, int que) implements CustomPacketPayload {
        public static final Type<PideNido> TYPE = new Type<>(VoltajeEnjambre.rl("pide_nido"));
        public static final StreamCodec<RegistryFriendlyByteBuf, PideNido> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, PideNido::donde, ByteBufCodecs.VAR_INT, PideNido::que, PideNido::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Algo que va por la vena de un edificio. */
    public record Bulto(BlockPos donde, int color, boolean sale) implements CustomPacketPayload {
        public static final Type<Bulto> TYPE = new Type<>(VoltajeEnjambre.rl("bulto"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Bulto> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Bulto::donde, ByteBufCodecs.INT, Bulto::color, ByteBufCodecs.BOOL, Bulto::sale, Bulto::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Un botón de la base: del nido (sus edificios y su despensa) o de uno de los edificios. */
    public record PideBase(BlockPos donde, int que, int dato, ItemStack cosa) implements CustomPacketPayload {
        public static final Type<PideBase> TYPE = new Type<>(VoltajeEnjambre.rl("pide_base"));
        public static final StreamCodec<RegistryFriendlyByteBuf, PideBase> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, PideBase::donde, ByteBufCodecs.VAR_INT, PideBase::que, ByteBufCodecs.VAR_INT, PideBase::dato,
                ItemStack.OPTIONAL_STREAM_CODEC, PideBase::cosa, PideBase::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Lo que hay en la despensa de un nido y en su red. */
    public record Base(BlockPos donde, CompoundTag que, List<ItemStack> cosas, List<Integer> cuantas) implements CustomPacketPayload {
        public static final Type<Base> TYPE = new Type<>(VoltajeEnjambre.rl("base"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Base> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Base::donde, ByteBufCodecs.TRUSTED_COMPOUND_TAG, Base::que, ItemStack.OPTIONAL_LIST_STREAM_CODEC, Base::cosas,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Base::cuantas, Base::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void bulto(ServerLevel l, BlockPos q, int color, boolean sale) {
        PacketDistributor.sendToPlayersTrackingChunk(l, new net.minecraft.world.level.ChunkPos(q), new Bulto(q, color, sale));
    }

    public static void base(ServerPlayer p, BlockPos q, CompoundTag que, List<ItemStack> cosas, List<Integer> cuantas) {
        if (p.connection != null)
            PacketDistributor.sendToPlayer(p, new Base(q, que, cosas, cuantas));
    }

    private static void pedirBase(ServerPlayer p, PideBase m) {
        if (Cuerpo.alien(p) == null || !p.level().isLoaded(m.donde()))
            return;
        var be = p.level().getBlockEntity(m.donde());
        if (be instanceof com.voltaje.enjambre.nido.NidoBlockEntity n)
            n.pedir(p, Cuerpo.de(p), m.que(), m.dato(), m.cosa());
        else if (be instanceof com.voltaje.enjambre.base.EdificioBlockEntity e && e.es(p) && e.alcance(p))
            if (m.que() == com.voltaje.enjambre.base.EdificioBlockEntity.PARAR)
                e.parar();
            else
                e.pedir(p, m.que(), m.dato(), m.cosa());
    }

    public static void nido(ServerPlayer p, BlockPos q) {
        if (p.connection != null)
            PacketDistributor.sendToPlayer(p, new AbreNido(q));
    }

    public static void contar(ServerPlayer p, Cuerpo c) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new Estado(p.getId(), c.guardar(true)));
    }

    public static void contar(ServerPlayer de, Cuerpo c, ServerPlayer a) {
        PacketDistributor.sendToPlayer(a, new Estado(de.getId(), c.guardar(true)));
    }

    public static void masa(ServerPlayer p, float m) {
        if (p.connection != null)
            PacketDistributor.sendToPlayer(p, new Masa(m));
    }

    public static void elegir(ServerPlayer p) {
        PacketDistributor.sendToPlayer(p, new Elegir(true));
    }

    public static void efecto(ServerLevel l, int que, @javax.annotation.Nullable Entity quien, Vec3 a, float fuerza, int color) {
        PacketDistributor.sendToPlayersNear(l, null, a.x, a.y, a.z, 96, new Efecto(que, quien == null ? -1 : quien.getId(), a, fuerza, color));
    }

    public static void devorado(ServerLevel l, Entity quien, List<BlockPos> donde, List<Integer> que) {
        PacketDistributor.sendToPlayersNear(l, null, quien.getX(), quien.getY(), quien.getZ(), 64, new Devorado(quien.getId(), donde, que));
    }

    public static void decir(Player p, Component que) {
        if (p instanceof ServerPlayer sp && sp.connection != null)
            PacketDistributor.sendToPlayer(sp, new Voz(que));
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToServer(Orden.TYPE, Orden.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer p)
                        Ordenes.cumplir(p, msg.que(), msg.dato());
                }))
                .playToServer(PideNido.TYPE, PideNido.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer p && Cuerpo.alien(p) != null && p.level().isLoaded(msg.donde()) && p.level().getBlockEntity(msg.donde()) instanceof com.voltaje.enjambre.nido.NidoBlockEntity n)
                        n.pedir(p, Cuerpo.de(p), msg.que());
                }))
                .playToServer(PideBase.TYPE, PideBase.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer p)
                        pedirBase(p, msg);
                }))
                .playToClient(Base.TYPE, Base.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.enjambre.client.PantallasEnjambre.base(msg)))
                .playToClient(Bulto.TYPE, Bulto.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player().level().getBlockEntity(msg.donde()) instanceof com.voltaje.enjambre.base.EdificioBlockEntity e)
                        e.llega(msg.color(), msg.sale());
                }))
                .playToClient(AbreNido.TYPE, AbreNido.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.enjambre.client.PantallasEnjambre.nido(msg.donde())))
                .playToClient(Estado.TYPE, Estado.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player().level().getEntity(msg.quien()) instanceof Player p)
                        Cuerpo.de(p).leer(msg.que());
                }))
                .playToClient(Masa.TYPE, Masa.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cuerpo.de(ctx.player()).masa = msg.masa()))
                .playToClient(Elegir.TYPE, Elegir.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.enjambre.client.PantallasEnjambre.elegir()))
                .playToClient(Voz.TYPE, Voz.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.enjambre.client.EnjambreHud.voz(msg.que().getString())))
                .playToClient(Devorado.TYPE, Devorado.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.enjambre.client.EfectosCliente.devorado(msg)))
                .playToClient(Efecto.TYPE, Efecto.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.enjambre.client.EfectosCliente.nuevo(msg)));
    }
}
