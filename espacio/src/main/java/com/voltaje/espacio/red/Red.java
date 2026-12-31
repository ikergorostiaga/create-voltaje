package com.voltaje.espacio.red;

import com.voltaje.espacio.asteroides.NaveMineraEntity;
import com.voltaje.espacio.Ajustable;
import com.voltaje.espacio.Nombrable;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.cohete.CoheteLunarEntity;
import com.voltaje.espacio.europa.BatiscafoEntity;
import com.voltaje.espacio.marte.TormentaMarciana;
import com.voltaje.espacio.pistola.Agarre;
import com.voltaje.espacio.venus.GondolaEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Los avisos entre el juego de cada jugador y el servidor: los botones de las máquinas, las teclas del cohete y la tormenta. */
public final class Red {

    private Red() {
    }

    /** Un ajuste de una máquina, desde su pantalla. */
    public record Ajuste(BlockPos pos, int campo, int valor) implements CustomPacketPayload {
        public static final Type<Ajuste> TYPE = new Type<>(VoltajeEspacio.rl("ajuste"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Ajuste> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Ajuste::pos,
                ByteBufCodecs.VAR_INT, Ajuste::campo, ByteBufCodecs.VAR_INT, Ajuste::valor, Ajuste::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** El nombre de una torre de carga. */
    public record Nombre(BlockPos pos, String nombre) implements CustomPacketPayload {
        public static final Type<Nombre> TYPE = new Type<>(VoltajeEspacio.rl("nombre"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Nombre> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Nombre::pos,
                ByteBufCodecs.stringUtf8(64), Nombre::nombre, Nombre::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Lo que dice el servidor de la tormenta de Marte: su fuerza y hacia dónde sopla. */
    public record Tormenta(float fuerza, float rumbo) implements CustomPacketPayload {
        public static final Type<Tormenta> TYPE = new Type<>(VoltajeEspacio.rl("tormenta"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Tormenta> CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, Tormenta::fuerza, ByteBufCodecs.FLOAT, Tormenta::rumbo, Tormenta::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** El piloto quiere despegar (paso 0) o cambiar de destino (1 o -1). */
    public record Despegue(int cohete, int paso) implements CustomPacketPayload {
        public static final Type<Despegue> TYPE = new Type<>(VoltajeEspacio.rl("despegue"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Despegue> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Despegue::cohete, ByteBufCodecs.INT, Despegue::paso, Despegue::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** El rayo de la pistola de gravedad: quién la lleva y qué tiene cogido. */
    public record Rayo(int jugador, int cosa) implements CustomPacketPayload {
        public static final Type<Rayo> TYPE = new Type<>(VoltajeEspacio.rl("rayo"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Rayo> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Rayo::jugador, ByteBufCodecs.VAR_INT, Rayo::cosa, Rayo::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Clic izquierdo con la pistola de gravedad cargada con algo. */
    public record Lanzar() implements CustomPacketPayload {
        public static final Type<Lanzar> TYPE = new Type<>(VoltajeEspacio.rl("lanzar"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Lanzar> CODEC = StreamCodec.unit(new Lanzar());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    private static final StreamCodec<io.netty.buffer.ByteBuf, Vec3> VECTOR = ByteBufCodecs.VECTOR3F.map(Vec3::new, Vec3::toVector3f);

    /** El piloto del batiscafo dispara o funde el hielo que le estorba. */
    public record Batiscafo(int cual, int que, Vec3 hacia) implements CustomPacketPayload {
        public static final Type<Batiscafo> TYPE = new Type<>(VoltajeEspacio.rl("batiscafo"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Batiscafo> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Batiscafo::cual, ByteBufCodecs.VAR_INT, Batiscafo::que, VECTOR, Batiscafo::hacia, Batiscafo::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** El piloto de la nave minera aprieta o suelta los láseres. */
    public record Gatillo(int cual, boolean si) implements CustomPacketPayload {
        public static final Type<Gatillo> TYPE = new Type<>(VoltajeEspacio.rl("gatillo"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Gatillo> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Gatillo::cual, ByteBufCodecs.BOOL, Gatillo::si, Gatillo::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Un empujón al vehículo que lleva este jugador: como lo mueve su juego, hay que mandárselo. */
    public record Empuja(Vec3 hacia) implements CustomPacketPayload {
        public static final Type<Empuja> TYPE = new Type<>(VoltajeEspacio.rl("empuja"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Empuja> CODEC = StreamCodec.composite(VECTOR, Empuja::hacia, Empuja::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Lo que se ha calentado este jugador en Venus. */
    public record Calor(float cuanto) implements CustomPacketPayload {
        public static final Type<Calor> TYPE = new Type<>(VoltajeEspacio.rl("calor"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Calor> CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, Calor::cuanto, Calor::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Alguien mueve la palanca de la góndola en la que va. */
    public record Palanca(int cual) implements CustomPacketPayload {
        public static final Type<Palanca> TYPE = new Type<>(VoltajeEspacio.rl("palanca"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Palanca> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Palanca::cual, Palanca::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void empujar(ServerPlayer p, Vec3 hacia) {
        PacketDistributor.sendToPlayer(p, new Empuja(hacia));
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        event.registrar("6").playToServer(Ajuste.TYPE, Ajuste.CODEC, Red::ajustar)
                .playToServer(Despegue.TYPE, Despegue.CODEC, Red::despegar).playToServer(Nombre.TYPE, Nombre.CODEC, Red::nombrar)
                .playToServer(Lanzar.TYPE, Lanzar.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Agarre.lanzar((ServerPlayer) ctx.player())))
                .playToServer(Batiscafo.TYPE, Batiscafo.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player().getVehicle() instanceof BatiscafoEntity b && b.getId() == msg.cual())
                        b.pedir((ServerPlayer) ctx.player(), msg.que(), msg.hacia());
                }))
                .playToServer(Gatillo.TYPE, Gatillo.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player().getVehicle() instanceof NaveMineraEntity n && n.getId() == msg.cual())
                        n.disparar((ServerPlayer) ctx.player(), msg.si());
                }))
                .playToServer(Palanca.TYPE, Palanca.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player().getVehicle() instanceof GondolaEntity g && g.getId() == msg.cual())
                        g.palanca(ctx.player());
                }))
                .playToClient(Calor.TYPE, Calor.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.espacio.venus.Calor.ver(msg.cuanto())))
                .playToClient(Empuja.TYPE, Empuja.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player().getVehicle() != null)
                        ctx.player().getVehicle().push(msg.hacia().x, msg.hacia().y, msg.hacia().z);
                }))
                .playToClient(Rayo.TYPE, Rayo.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.espacio.client.RayoGravedad.ver(msg.jugador(), msg.cosa())))
                .playToClient(Tormenta.TYPE, Tormenta.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> TormentaMarciana.ver(msg.fuerza(), msg.rumbo())));
    }

    private static void ajustar(Ajuste msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var p = ctx.player();
            if (p.level().isLoaded(msg.pos()) && p.distanceToSqr(msg.pos().getCenter()) < 100 && p.level().getBlockEntity(msg.pos()) instanceof Ajustable a)
                a.ajustar(p, msg.campo(), msg.valor());
        });
    }

    private static void despegar(Despegue msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().getVehicle() instanceof CoheteLunarEntity c && c.getId() == msg.cohete())
                if (msg.paso() == 0)
                    c.despegar(ctx.player());
                else
                    c.elegirDestino(ctx.player(), Integer.signum(msg.paso()));
        });
    }

    private static void nombrar(Nombre msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var p = ctx.player();
            if (p.level().isLoaded(msg.pos()) && p.distanceToSqr(msg.pos().getCenter()) < 100 && p.level().getBlockEntity(msg.pos()) instanceof Nombrable n)
                n.nombrar(msg.nombre());
        });
    }
}
