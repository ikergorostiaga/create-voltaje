package com.voltaje.cromo.red;

import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.cuerpo.Armas;
import com.voltaje.cromo.cuerpo.Cerebro;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.CuerpoEventos;
import com.voltaje.cromo.cuerpo.Hueco;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.sillon.AsientoSillonEntity;
import com.voltaje.cromo.sillon.SillonBlockEntity;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** De un jugador al servidor: un botón de la pantalla del cuerpo o una de las teclas de los implantes. */
public record OrdenPayload(int accion, int a, int b) implements CustomPacketPayload {

    /** INSTALAR: hueco del cuerpo y casilla del inventario. QUITAR e INTERRUPTOR: hueco. PARED: el lado, o 0 al soltarse. */
    public static final int INSTALAR = 0, QUITAR = 1, INTERRUPTOR = 2, CAMUFLAJE = 3, SUPERSALTO = 4, PARED = 5, LEVANTARSE = 6;
    /** Los brazos y el cerebro. ESPECIAL: el clic derecho, con el número de a quién mira (o -1). */
    public static final int AL_AIRE = 7, ESPECIAL = 8, MISILES = 9, LENTO = 10, FURIA = 11, HACKEO = 12;
    /** El que conduce la moto de neón pulsa (1) o suelta (0) el turbo. */
    public static final int TURBO = 13;
    /** El teléfono: FICHA pide los datos, TAXI a dónde, ENCARGO cuál coge, DEJAR el que lleva y MULTA la paga. CHOQUE: la velocidad por cien. */
    public static final int FICHA = 14, TAXI = 15, ENCARGO = 16, DEJAR = 17, MULTA = 18, CHOQUE = 19;

    public static final Type<OrdenPayload> TYPE = new Type<>(VoltajeCromo.rl("orden"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OrdenPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, OrdenPayload::accion, ByteBufCodecs.INT, OrdenPayload::a, ByteBufCodecs.VAR_INT, OrdenPayload::b, OrdenPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void manejar(OrdenPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer p) || !p.isAlive() || p.isSpectator())
                return;
            Cuerpo c = Cuerpo.de(p);
            SillonBlockEntity sillon = p.getVehicle() instanceof AsientoSillonEntity a ? a.sillon() : null;
            Hueco h = Hueco.de(msg.a());
            switch (msg.accion()) {
                case INSTALAR -> {
                    if (sillon != null && h != null)
                        sillon.instalar(p, h, msg.b());
                }
                case QUITAR -> {
                    if (sillon != null && h != null)
                        sillon.quitar(p, h);
                }
                case INTERRUPTOR -> {
                    Cuerpo.Puesto x = h == null ? null : c.en(h);
                    if (x == null || !x.implante.interruptor)
                        return;
                    x.encendido = !x.encendido;
                    p.level().playSound(null, p.blockPosition(), x.encendido ? CromoRegistro.SON_ENCENDER.get() : CromoRegistro.SON_APAGAR.get(), SoundSource.PLAYERS, 0.4f, 1);
                    CuerpoEventos.repasar(p, c);
                }
                case CAMUFLAJE -> CuerpoEventos.camuflar(p);
                case SUPERSALTO -> CuerpoEventos.supersalto(p);
                case PARED -> {
                    int lado = c.activo(Implante.PIERNAS_TITANIO) == null || msg.a() < 0 || msg.a() > Cuerpo.PARED_FRENTE ? Cuerpo.PARED_NO : msg.a();
                    if (lado != c.pared) {
                        c.pared = lado;
                        c.avisar();
                    }
                }
                case AL_AIRE -> Armas.alAire(p);
                case ESPECIAL -> Armas.especial(p, msg.a());
                case MISILES -> Armas.misiles(p);
                case LENTO -> Cerebro.acelerar(p);
                case FURIA -> Cerebro.enfurecer(p);
                case HACKEO -> Cerebro.hackear(p);
                case TURBO -> {
                    if (p.getVehicle() instanceof com.voltaje.cromo.moto.MotoEntity m && m.getControllingPassenger() == p)
                        m.pedirTurbo(msg.a() == 1);
                }
                case LEVANTARSE -> {
                    if (sillon != null)
                        p.stopRiding();
                }
                case FICHA -> com.voltaje.cromo.ciudad.Encargos.pedir(p);
                case TAXI -> com.voltaje.cromo.ciudad.Viaje.pedir(p, msg.a());
                case ENCARGO -> com.voltaje.cromo.ciudad.Encargos.aceptar(p, msg.a());
                case DEJAR -> com.voltaje.cromo.ciudad.Encargos.fallar(p, "Lo has dejado");
                case MULTA -> com.voltaje.cromo.ciudad.Busqueda.multa(p);
                case CHOQUE -> {
                    if (p.getVehicle() instanceof com.voltaje.cromo.ciudad.AerococheEntity x && x.getControllingPassenger() == p)
                        x.golpe(msg.a() / 100f);
                }
                default -> {
                }
            }
        });
    }
}
