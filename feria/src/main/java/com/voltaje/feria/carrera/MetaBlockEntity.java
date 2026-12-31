package com.voltaje.feria.carrera;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.AparatoBlockEntity;
import com.voltaje.feria.FeriaBlocks;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.feria.LogrosFeria;
import com.voltaje.feria.gente.Atraccion;
import com.voltaje.feria.gente.VisitanteEntity;
import com.voltaje.feria.red.Red;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * La meta de un circuito. Primero se graba dando una vuelta en cualquier vehículo; después cronometra a todo el que pasa por debajo del arco y,
 * cuando se le pide, monta una carrera con rivales, semáforo, puestos y premios.
 */
public class MetaBlockEntity extends AparatoBlockEntity implements Atraccion {

    public static final int CAPACIDAD = 200_000, ENTRA = 4_000, GASTO = 40;
    public static final int RIVALES = 7, VUELTAS = 10, ESPERA = 200, MARCAS = 5;
    public static final String[] DIFICULTADES = { "Fácil", "Normal", "Difícil" };
    private static final double[] CORRE = { 0.74, 0.9, 1.06 }, AGARRA = { 0.030, 0.040, 0.054 };
    private static final String[] NOMBRES = { "Marta Rayo", "Curro Turbo", "Lola Chispa", "Nico Derrape", "Vera Voltio", "Tito Piñón", "Sara Quemarruedas", "Paco Rebufo", "Iris Neón", "Hugo Bujía" };
    private static final TicketType<BlockPos> CERCA = TicketType.create("voltaje_feria_meta", Comparator.comparingLong(BlockPos::asLong), 60);

    public enum Estado {
        LIBRE, ESPERA, GRABANDO, PARRILLA, CARRERA, FIN
    }

    /** La mejor vuelta de alguien. */
    public record Marca(String nombre, float ticks, String vehiculo) {
    }

    private String nombre = "Circuito";
    @Nullable
    private Trazada trazada;
    public int ancho = 9, vueltas = 3, rivales = 5, dificultad = 1;
    public boolean sola = false;
    private Estado estado = Estado.LIBRE;
    /** Lo que falta para la salida, o para que se recoja todo al acabar. */
    private int cuenta = 0, luces = 0, solaEn = 600;
    private final List<Marca> marcas = new ArrayList<>();
    private int[] fantasma = {};
    private String fantasmaTipo = "";
    private int fantasmaColor = 14;

    // mientras se graba
    @Nullable
    private UUID graba;
    private final List<Vec3> puntos = new ArrayList<>();
    private double llevaGrabado = 0;
    private int sentido = 0;

    // mientras se corre
    private final List<Corredor> corredores = new ArrayList<>();
    private final java.util.Map<UUID, Vec3> antes = new java.util.HashMap<>();
    private final java.util.Map<UUID, IntArrayList> rastros = new java.util.HashMap<>();
    private long reloj = 0, salida = 0, primeroEn = 0;

    /** El asfaltado que está haciendo, si está en ello. */
    @Nullable
    private Asfaltado obra;

    // lo que ve cada uno
    private float largoVisto = 0;
    private int curvasVistas = 0, obraVista = -1;
    private String falta = "";
    private List<String> tabla = new ArrayList<>();

    public MetaBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState s) {
        super(t, p, s, CAPACIDAD, ENTRA);
    }

    // ------------------------------------------------------------------ dónde está

    public Direction haciaPista() {
        return getBlockState().getValue(AparatoBlock.FRENTE);
    }

    /** El medio de la línea de meta, a ras de suelo. */
    public Vec3 medio() {
        Direction d = haciaPista();
        double k = (ancho + 1) / 2.0;
        return new Vec3(worldPosition.getX() + 0.5 + d.getStepX() * k, worldPosition.getY(), worldPosition.getZ() + 0.5 + d.getStepZ() * k);
    }

    /** Si al ir de un sitio a otro ha cruzado la línea: 1 en un sentido, -1 en el otro y 0 si no. Y en qué parte del camino. */
    private double[] cruza(Vec3 a, Vec3 b) {
        Direction d = haciaPista();
        Vec3 m = medio();
        double px = -d.getStepZ(), pz = d.getStepX(), wa = (a.x - m.x) * px + (a.z - m.z) * pz, wb = (b.x - m.x) * px + (b.z - m.z) * pz;
        if (wa < 0 == wb < 0 || Math.abs(wa - wb) > 12)
            return new double[] { 0, 0 };
        double f = wa / (wa - wb);
        Vec3 c = a.lerp(b, f);
        double u = (c.x - m.x) * d.getStepX() + (c.z - m.z) * d.getStepZ();
        return Math.abs(u) > ancho / 2.0 + 0.9 || Math.abs(c.y - worldPosition.getY()) > 6 ? new double[] { 0, 0 } : new double[] { wb > wa ? 1 : -1, f };
    }

    public static double suelo(Level l, double x, double y, double z) {
        for (int k = 1; k >= -3; k--) {
            BlockPos p = BlockPos.containing(x, y + k, z);
            VoxelShape s = l.getBlockState(p).getCollisionShape(l, p);
            if (!s.isEmpty() && p.getY() + s.max(Direction.Axis.Y) <= y + 1.35)
                return p.getY() + s.max(Direction.Axis.Y);
        }
        return y;
    }

    // ------------------------------------------------------------------ lo que se sabe

    public Estado fase() {
        return estado;
    }

    public int luces() {
        return luces;
    }

    public boolean hayCircuito() {
        return trazada != null || largoVisto > 0;
    }

    public float largo() {
        return trazada != null ? (float) trazada.largo() : largoVisto;
    }

    public int curvas() {
        return curvasVistas;
    }

    public List<Marca> marcas() {
        return marcas;
    }

    /** Cómo va la carrera, o cómo quedó la última. */
    public List<String> tabla() {
        return tabla;
    }

    /** De 0 a 100, o -1 si no está asfaltando. */
    public int asfaltando() {
        return obraVista;
    }

    public String falta() {
        return falta;
    }

    @Nullable
    public Trazada trazada() {
        return trazada;
    }

    List<Corredor> corredores() {
        return corredores;
    }

    public void llamar(String s) {
        nombre = s.isBlank() ? "Circuito" : s.substring(0, Math.min(24, s.length()));
        setChanged();
        sendData();
    }

    /** Para las escenas de ayuda y las fotos. */
    public void demo(Estado e, int luces, boolean circuito) {
        demo(true);
        estado = e;
        this.luces = luces;
        largoVisto = circuito ? 240 : 0;
    }

    /** Para las pruebas y las escenas: un circuito hecho, sin tener que dar la vuelta. */
    public void poner(@Nullable Trazada t) {
        trazada = t;
        contarCurvas();
        marcas.clear();
        fantasma = new int[0];
        setChanged();
        sendData();
    }

    private void contarCurvas() {
        curvasVistas = 0;
        if (trazada == null)
            return;
        double gira = 0;
        int signo = 0;
        for (double s = 0; s < trazada.largo(); s += 2) {
            double c = trazada.curva(s);
            int g = Math.abs(c) < 0.018 ? 0 : c > 0 ? 1 : -1;
            if (g != signo) {
                if (signo != 0 && gira > 0.45)
                    curvasVistas++;
                gira = 0;
                signo = g;
            }
            gira += Math.abs(c) * 2;
        }
        if (signo != 0 && gira > 0.45)
            curvasVistas++;
    }

    // ------------------------------------------------------------------ los ajustes

    public static final int GRABAR = 0, CARRERA = 1, LAPS = 2, CUANTOS = 3, NIVEL = 4, ANCHO = 5, ASFALTAR = 6, SOLA = 7, PEDIR = 8, BORRAR = 9;

    @Override
    public void ajustar(Player p, int campo, int valor) {
        switch (campo) {
            case PEDIR -> {
                if (p instanceof ServerPlayer s)
                    mandarCircuito(s);
                return;
            }
            case GRABAR -> {
                if (estado == Estado.ESPERA || estado == Estado.GRABANDO)
                    dejarDeGrabar(null);
                else if (estado == Estado.LIBRE) {
                    corredores.clear();
                    estado = Estado.ESPERA;
                    graba = p.getUUID();
                    puntos.clear();
                    avisar(p, "Súbete a un vehículo, cruza la meta y da una vuelta entera por donde quieras la pista", true);
                }
            }
            case CARRERA -> {
                if (estado == Estado.PARRILLA || estado == Estado.CARRERA)
                    acabar(true);
                else {
                    String no = preparar();
                    if (no != null)
                        avisar(p, no, false);
                }
            }
            case LAPS -> vueltas = Mth.clamp(valor, 1, VUELTAS);
            case CUANTOS -> rivales = Mth.clamp(valor, 0, RIVALES);
            case NIVEL -> dificultad = Mth.clamp(valor, 0, 2);
            case ANCHO -> {
                if (estado == Estado.LIBRE && obra == null)
                    ancho = Mth.clamp(valor | 1, 7, 15);
            }
            case SOLA -> {
                sola = valor != 0;
                solaEn = 100;
            }
            case ASFALTAR -> {
                if (obra != null)
                    obra = null;
                else if (trazada == null)
                    avisar(p, "Primero graba el circuito", false);
                else {
                    obra = new Asfaltado(trazada, ancho, p.hasInfiniteMaterials());
                    avisar(p, "Asfaltando: coge el asfalto y los pianos de los cofres que toquen la torre", true);
                }
                falta = "";
            }
            case BORRAR -> {
                marcas.clear();
                fantasma = new int[0];
            }
            default -> {
            }
        }
        setChanged();
        sendData();
    }

    private static void avisar(@Nullable Player p, String s, boolean bien) {
        if (p != null)
            p.displayClientMessage(Component.literal(s).withStyle(bien ? ChatFormatting.AQUA : ChatFormatting.GOLD), true);
    }

    private void avisarCerca(ServerLevel l, String s, ChatFormatting c) {
        for (ServerPlayer p : l.getPlayers(q -> q.distanceToSqr(worldPosition.getCenter()) < 64 * 64))
            p.displayClientMessage(Component.literal(s).withStyle(c), true);
    }

    private void suena(SoundEvent s, float v, float tono) {
        Vec3 m = medio();
        level.playSound(null, m.x, m.y + 3, m.z, s, SoundSource.BLOCKS, v, tono);
    }

    // ------------------------------------------------------------------ grabar la vuelta

    private void dejarDeGrabar(@Nullable String por) {
        if (graba != null && level instanceof ServerLevel l && por != null)
            avisar(l.getPlayerByUUID(graba), por, false);
        estado = Estado.LIBRE;
        graba = null;
        puntos.clear();
        sendData();
    }

    private void grabar(ServerLevel l) {
        ServerPlayer p = graba != null && l.getPlayerByUUID(graba) instanceof ServerPlayer x ? x : null;
        if (p == null) {
            dejarDeGrabar(null);
            return;
        }
        Entity v = p.getRootVehicle();
        if (v == p) {
            if (estado == Estado.GRABANDO)
                dejarDeGrabar("Te has bajado: la vuelta no se ha grabado");
            return;
        }
        if (estado == Estado.GRABANDO)
            cercaDeMi(l);
        Vec3 ahora = v.position(), era = antes.getOrDefault(p.getUUID(), ahora);
        double[] c = cruza(era, ahora);
        antes.put(p.getUUID(), ahora);
        if (estado == Estado.ESPERA) {
            if (c[0] == 0)
                return;
            sentido = (int) c[0];
            estado = Estado.GRABANDO;
            puntos.clear();
            puntos.add(era.lerp(ahora, c[1]));
            llevaGrabado = 0;
            suena(FeriaRegistro.SON_SEMAFORO.get(), 1, 1.5f);
            avisar(p, "Grabando el circuito: da la vuelta y vuelve a cruzar la meta", true);
            sendData();
            return;
        }
        if (c[0] == sentido && llevaGrabado > 40) {
            Trazada t = Trazada.de(puntos);
            if (t == null) {
                dejarDeGrabar("La vuelta es demasiado corta: por lo menos " + (int) Trazada.CORTO + " bloques");
                return;
            }
            poner(t);
            dejarDeGrabar(null);
            suena(FeriaRegistro.SON_FANFARRIA.get(), 1.4f, 1);
            avisar(p, "¡Circuito grabado! " + Math.round(t.largo()) + " bloques y " + curvasVistas + (curvasVistas == 1 ? " curva" : " curvas"), true);
            LogrosFeria.dar(p, "circuito");
            mandarCircuito(p);
            return;
        }
        Vec3 u = puntos.get(puntos.size() - 1);
        double d = u.distanceTo(ahora);
        if (d > 24) {
            dejarDeGrabar("Has dado un salto demasiado grande: la vuelta no se ha grabado");
            return;
        }
        if (d >= 0.8) {
            puntos.add(ahora);
            llevaGrabado += d;
        }
        if (llevaGrabado > Trazada.LARGO)
            dejarDeGrabar("El circuito es demasiado largo: como mucho " + (int) Trazada.LARGO + " bloques");
        else if (ticks % 20 == 0)
            avisar(p, "Grabando: " + Math.round(llevaGrabado) + " bloques. Vuelve a cruzar la meta para acabar", true);
    }

    // ------------------------------------------------------------------ la carrera

    /** Que siga funcionando aunque el que corre esté en la otra punta del circuito. */
    private void cercaDeMi(ServerLevel l) {
        if (ticks % 20 == 0) {
            ChunkPos c = new ChunkPos(worldPosition);
            l.getChunkSource().addRegionTicket(CERCA, c, 3, worldPosition);
        }
    }

    /** Por qué no se puede correr, o nada si ya está todo el mundo en la parrilla. */
    @Nullable
    public String preparar() {
        if (!(level instanceof ServerLevel l))
            return null;
        if (trazada == null)
            return "Primero graba el circuito dando una vuelta";
        if (estado != Estado.LIBRE)
            return "Espera a que acabe lo que está haciendo";
        if (fe() < 10_000)
            return "Hacen falta 10.000 FE para una carrera";
        estado = Estado.PARRILLA;
        cuenta = ESPERA + l.random.nextInt(30);
        luces = 0;
        corredores.clear();
        List<String> libres = new ArrayList<>(List.of(NOMBRES));
        List<Integer> tintes = new ArrayList<>(List.of(14, 11, 4, 5, 1, 9, 2, 0, 10, 6));
        for (int i = 0, hueco = 0; i < rivales && hueco < 20; hueco++) {
            double s = -5 - hueco * 4.6, lado = (hueco % 2 == 0 ? -1 : 1) * Math.min(3, ancho / 4.0);
            Vec3 p = trazada.en(s, lado);
            // el sitio ya lo tiene cogido un jugador
            if (!l.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(p, p).inflate(2.6, 3, 2.6), q -> q.getVehicle() != null).isEmpty())
                continue;
            Corredor c = new Corredor(libres.remove(l.random.nextInt(libres.size())), null, null);
            c.s = c.antes = s;
            c.lado = c.quiere = lado;
            c.rumbo = trazada.rumbo(s);
            c.altura = suelo(l, p.x, p.y, p.z);
            c.color = tintes.remove(l.random.nextInt(tintes.size()));
            c.puesto = 1 + l.random.nextInt(98);
            c.ritmo = 0.965 + l.random.nextDouble() * 0.07;
            corredores.add(c);
            sacar(l, c);
            i++;
        }
        suena(FeriaRegistro.SON_PITIDO.get(), 1.5f, 1);
        avisarCerca(l, "¡Carrera en 10 segundos! Colócate con tu vehículo detrás de la línea", ChatFormatting.YELLOW);
        setChanged();
        sendData();
        return null;
    }

    /** Pone en el mundo el bólido de un rival, con su piloto. */
    private void sacar(ServerLevel l, Corredor c) {
        BolidoEntity b = FeriaRegistro.BOLIDO.get().create(l);
        Vec3 p = c.sitio(trazada);
        b.rival(true);
        b.pintar(c.color);
        b.dorsal(c.puesto);
        b.setEnergia(BolidoEntity.CAPACIDAD);
        b.moveTo(p.x, p.y, p.z, c.rumbo, 0);
        l.addFreshEntity(b);
        VisitanteEntity v = FeriaRegistro.VISITANTE.get().create(l);
        v.moveTo(p.x, p.y, p.z, c.rumbo, 0);
        v.piloto();
        v.setCustomName(Component.literal(c.nombre));
        l.addFreshEntity(v);
        v.startRiding(b, true);
        c.vehiculo = b;
    }

    /** Los jugadores que están en un vehículo detrás de la línea se apuntan solos. */
    private void apuntar(ServerLevel l) {
        for (ServerPlayer p : l.getPlayers(q -> q.isPassenger() && q.distanceToSqr(medio()) < 70 * 70)) {
            Entity v = p.getRootVehicle();
            if (v.getControllingPassenger() != p || corredores.stream().anyMatch(c -> p.getUUID().equals(c.jugador)))
                continue;
            double[] b = trazada.busca(v.position(), -25, 35, 27);
            if (b[1] > ancho / 2.0 + 3)
                continue;
            Corredor c = new Corredor(p.getGameProfile().getName(), p.getUUID(), v);
            c.s = c.antes = b[0];
            corredores.add(c);
            mandarCircuito(p);
            p.level().playSound(null, p.blockPosition(), FeriaRegistro.SON_SEMAFORO.get(), SoundSource.BLOCKS, 0.6f, 1.6f);
        }
        corredores.removeIf(c -> !c.rival() && (c.enLinea(l) == null || c.vehiculo.isRemoved() || !c.vehiculo.hasPassenger(c.enLinea(l))));
    }

    private void parrilla(ServerLevel l) {
        apuntar(l);
        cuenta--;
        int n = cuenta >= 125 ? 0 : cuenta <= 0 ? 0 : Math.min(5, 1 + (125 - cuenta) / 20);
        if (n != luces) {
            luces = n;
            if (n > 0)
                suena(FeriaRegistro.SON_SEMAFORO.get(), 2, 1);
            sendData();
        }
        for (Corredor c : corredores)
            if (c.rival())
                colocar(l, c);
            else {
                seguirle(l, c);
                if (cuenta > 0 && luces > 0 && c.s > 0.8 && !c.adelantada) {
                    c.adelantada = true;
                    avisar(c.enLinea(l), "¡Salida anticipada! Cinco segundos de castigo", false);
                }
            }
        if (cuenta > 0)
            return;
        // ¡ya!
        estado = Estado.CARRERA;
        salida = reloj;
        primeroEn = 0;
        double base = corredores.stream().filter(c -> !c.rival()).mapToDouble(c -> Corredor.base(c.vehiculo)).max().orElse(BolidoEntity.VELOCIDAD);
        double[] perfil = trazada.velocidades(base * CORRE[dificultad], AGARRA[dificultad] * Math.max(0.35, base * base), 0.02, 0.05);
        for (Corredor c : corredores) {
            c.empezo = reloj;
            c.vuelta = 0;
            c.perfil = perfil;
            c.reflejos = 2 + l.random.nextInt(14 - dificultad * 4);
            rastros.remove(c.jugador);
        }
        suena(FeriaRegistro.SON_SEMAFORO.get(), 2.4f, 2);
        sendData();
    }

    /** Mueve el coche de un rival a donde le toca. Si por ahí no hay nadie cerca, corre sin que exista su coche. */
    private void colocar(ServerLevel l, Corredor c) {
        Vec3 p = trazada.en(c.s, c.lado);
        BlockPos bp = BlockPos.containing(p);
        if (!l.isPositionEntityTicking(bp)) {
            if (c.vehiculo instanceof BolidoEntity b && !b.isRemoved()) {
                b.getPassengers().forEach(Entity::discard);
                b.discard();
            }
            c.altura = p.y;
            return;
        }
        double y = suelo(l, p.x, p.y, p.z);
        // en los baches y los saltos no va pegado: sube deprisa y cae despacio
        c.altura = Math.abs(y - c.altura) > 6 ? y : y > c.altura ? Math.min(y, c.altura + 0.45) : Math.max(y, c.altura - 0.5);
        float quiere = trazada.rumbo(c.s + 1.5) + (float) Mth.clamp((c.quiere - c.lado) * c.v * 9, -14, 14);
        c.rumbo = Mth.rotLerp(0.4f, c.rumbo, quiere);
        if (c.vehiculo == null || c.vehiculo.isRemoved())
            sacar(l, c);
        ((BolidoEntity) c.vehiculo).llevar(new Vec3(p.x, c.altura, p.z), Mth.wrapDegrees(c.rumbo));
    }

    /** Dónde va un jugador por la pista. Dice si sigue corriendo. */
    private boolean seguirle(ServerLevel l, Corredor c) {
        ServerPlayer p = c.enLinea(l);
        if (p == null || c.vehiculo.isRemoved() || !c.vehiculo.hasPassenger(p))
            return false;
        Vec3 v = c.vehiculo.position();
        double corre = Math.max(0, c.s - c.antes);
        double[] b = trazada.busca(v, c.s, 10, 12 + corre * 4);
        c.antes = c.s;
        if (b[1] < ancho / 2.0 + 6) {
            c.s = b[0];
            Vec3 m = trazada.en(c.s, 0), d = trazada.en(c.s, 1).subtract(m);
            c.lado = (v.x - m.x) * d.x + (v.z - m.z) * d.z;
            c.fuera = 0;
        } else
            c.fuera++;
        c.v = c.s - c.antes;
        c.alReves = c.v < -0.04 ? c.alReves + 1 : 0;
        return true;
    }

    private void recolocar(Corredor c, ServerPlayer p) {
        Vec3 a = trazada.en(c.s, 0);
        c.vehiculo.setDeltaMovement(Vec3.ZERO);
        c.vehiculo.moveTo(a.x, suelo(level, a.x, a.y, a.z) + 0.1, a.z, trazada.rumbo(c.s), 0);
        p.connection.send(new ClientboundMoveVehiclePacket(c.vehiculo));
        c.fuera = 0;
        avisar(p, "De vuelta a la pista", true);
    }

    /** Si ha completado una vuelta la apunta. */
    private void vueltas(ServerLevel l, Corredor c) {
        double largo = trazada.largo();
        while (c.acabo == 0 && c.s >= largo * (c.vuelta + 1)) {
            double paso = Math.max(1e-6, c.s - c.antes), cuando = reloj - Mth.clamp((c.s - largo * (c.vuelta + 1)) / paso, 0, 1), dura = cuando - c.empezo;
            c.vuelta++;
            c.ultima = dura;
            boolean mejora = c.mejor == 0 || dura < c.mejor;
            if (mejora)
                c.mejor = dura;
            c.empezo = cuando;
            ServerPlayer p = c.enLinea(l);
            if (p != null) {
                IntArrayList r = rastros.remove(c.jugador);
                apuntarMarca(p, c, (float) dura, r);
                l.playSound(null, p.blockPosition(), FeriaRegistro.SON_SEMAFORO.get(), SoundSource.PLAYERS, 0.7f, mejora ? 1.8f : 1.4f);
            }
            if (estado == Estado.CARRERA && c.vuelta >= vueltas) {
                c.acabo = cuando - salida + (c.adelantada ? 100 : 0);
                if (primeroEn == 0) {
                    primeroEn = reloj;
                    cohetes(l);
                }
                if (p != null) {
                    int n = puesto(c);
                    suena(n == 1 ? FeriaRegistro.SON_FANFARRIA.get() : FeriaRegistro.SON_PITIDO.get(), 1.5f, 1);
                    avisar(p, "¡Meta! " + n + "º en " + tiempo(c.acabo), true);
                }
                sendData();
            }
        }
        if (!c.rival() && ticks % 2 == 0 && rastros.computeIfAbsent(c.jugador, k -> new IntArrayList()).size() < 24_000) {
            IntArrayList r = rastros.get(c.jugador);
            Vec3 v = c.vehiculo.position();
            r.add((int) Math.round((v.x - worldPosition.getX()) * 32));
            r.add((int) Math.round((v.y - worldPosition.getY()) * 32));
            r.add((int) Math.round((v.z - worldPosition.getZ()) * 32));
            r.add(Math.round(Mth.wrapDegrees(c.vehiculo.getYRot())));
        }
    }

    private void apuntarMarca(ServerPlayer p, Corredor c, float ticks, @Nullable IntArrayList rastro) {
        String quien = c.nombre;
        boolean record = marcas.isEmpty() || ticks < marcas.get(0).ticks();
        Marca suya = marcas.stream().filter(m -> m.nombre().equals(quien)).findFirst().orElse(null);
        if (suya != null && suya.ticks() <= ticks)
            return;
        marcas.remove(suya);
        marcas.add(new Marca(quien, ticks, c.vehiculo.getType().getDescription().getString()));
        marcas.sort(Comparator.comparingDouble(Marca::ticks));
        while (marcas.size() > MARCAS)
            marcas.remove(marcas.size() - 1);
        if (record) {
            if (rastro != null && rastro.size() > 40) {
                fantasma = rastro.toIntArray();
                fantasmaTipo = BuiltInRegistries.ENTITY_TYPE.getKey(c.vehiculo.getType()).toString();
                fantasmaColor = c.vehiculo instanceof BolidoEntity b ? b.color() : 14;
                for (Corredor o : corredores)
                    if (o.enLinea(p.serverLevel()) instanceof ServerPlayer q)
                        mandarCircuito(q);
            }
            p.displayClientMessage(Component.literal("¡Récord del circuito! " + tiempo(ticks)).withStyle(ChatFormatting.LIGHT_PURPLE), true);
            LogrosFeria.dar(p, "record");
        }
        setChanged();
        sendData();
    }

    /** En qué puesto va, o en cuál ha quedado. */
    int puesto(Corredor c) {
        int n = 1;
        for (Corredor o : corredores)
            if (o != c && delante(o, c))
                n++;
        return n;
    }

    private static boolean delante(Corredor a, Corredor b) {
        if (a.abandona != b.abandona)
            return b.abandona;
        if (a.acabo > 0 || b.acabo > 0)
            return a.acabo > 0 && (b.acabo == 0 || a.acabo < b.acabo);
        return a.s > b.s;
    }

    private void correr(ServerLevel l) {
        if (!gastar(GASTO)) {
            avisarCerca(l, "Carrera suspendida: la torre se ha quedado sin energía", ChatFormatting.RED);
            acabar(true);
            return;
        }
        long va = reloj - salida;
        double jugador = corredores.stream().filter(c -> !c.rival() && !c.abandona).mapToDouble(c -> c.s).max().orElse(Double.NaN);
        for (Corredor c : corredores) {
            if (c.rival()) {
                if (va >= c.reflejos) {
                    double era = c.ritmo;
                    // si el jugador se queda muy atrás aflojan un poco, y si se escapa aprietan
                    if (!Double.isNaN(jugador))
                        c.ritmo *= jugador < c.s - 50 ? 0.94 : jugador > c.s + 50 ? 1.04 : 1;
                    c.conducir(trazada, corredores, ancho, l.random);
                    c.ritmo = era;
                }
                colocar(l, c);
            } else if (!c.abandona) {
                if (!seguirle(l, c)) {
                    if (c.acabo == 0)
                        c.abandona = true;
                    continue;
                }
                if (c.fuera == 30)
                    avisar(c.enLinea(l), "Fuera de la pista: vuelve por donde te has salido", false);
                if (c.fuera > 110)
                    recolocar(c, c.enLinea(l));
            }
            if (!c.abandona)
                vueltas(l, c);
        }
        if (ticks % 10 == 0)
            escribirTabla();
        boolean hayJugadores = corredores.stream().anyMatch(c -> !c.rival()), quedan = corredores.stream().anyMatch(c -> !c.rival() && !c.abandona && c.acabo == 0),
                todos = corredores.stream().allMatch(c -> c.abandona || c.acabo > 0);
        if (corredores.isEmpty() || todos || hayJugadores && !quedan && (primeroEn > 0 || corredores.stream().allMatch(c -> c.rival() || c.abandona))
                || primeroEn > 0 && reloj - primeroEn > 3_600)
            premios(l);
    }

    private void escribirTabla() {
        List<Corredor> r = new ArrayList<>(corredores);
        r.sort(Comparator.comparingInt(this::puesto));
        tabla = new ArrayList<>();
        for (Corredor c : r)
            tabla.add(c.nombre + (c.abandona ? "  abandona" : c.acabo > 0 ? "  " + tiempo(c.acabo) : estado == Estado.CARRERA ? "  vuelta " + Math.min(vueltas, c.vuelta + 1) : ""));
    }

    private void premios(ServerLevel l) {
        escribirTabla();
        List<Corredor> r = new ArrayList<>(corredores);
        r.sort(Comparator.comparingInt(this::puesto));
        boolean seria = r.size() >= 3 && r.stream().anyMatch(Corredor::rival);
        for (int i = 0; i < r.size(); i++) {
            Corredor c = r.get(i);
            ServerPlayer p = c.enLinea(l);
            if (p == null || c.acabo == 0)
                continue;
            LogrosFeria.dar(p, "carrera");
            if (i >= 3 || !seria)
                continue;
            // más premio cuanto más difícil, más rivales y más larga
            double k = (1 + dificultad) * (r.size() - 1) / 5.0 * Math.min(3, trazada.largo() * vueltas / 600);
            int n = Math.max(1, (int) Math.round(k * (i == 0 ? 6 : i == 1 ? 3 : 1.5)));
            p.getInventory().placeItemBackInInventory(new ItemStack((i == 0 ? FeriaBlocks.COPA_ORO : i == 1 ? FeriaBlocks.COPA_PLATA : FeriaBlocks.COPA_BRONCE).get()));
            p.getInventory().placeItemBackInInventory(new ItemStack(Items.EMERALD, Math.min(64, n)));
            p.displayClientMessage(Component.literal((i == 0 ? "¡Has ganado! " : "¡" + (i + 1) + "º! ") + "Te llevas la copa y " + n + (n == 1 ? " esmeralda" : " esmeraldas")).withStyle(ChatFormatting.GOLD), true);
            if (i == 0) {
                LogrosFeria.dar(p, "ganador");
                if (dificultad == 2)
                    LogrosFeria.dar(p, "leyenda");
            }
        }
        estado = Estado.FIN;
        cuenta = 160;
        mandarATodos(l);
        sendData();
    }

    /** Recoge a los rivales y vuelve a las vueltas libres. */
    private void acabar(boolean deGolpe) {
        for (Corredor c : corredores)
            if (c.vehiculo instanceof BolidoEntity b && b.rival() && !b.isRemoved())
                b.desaparecer();
        if (level instanceof ServerLevel l)
            for (Corredor c : corredores)
                if (c.enLinea(l) instanceof ServerPlayer p)
                    PacketDistributor.sendToPlayer(p, Red.Marcador.nada(worldPosition));
        corredores.clear();
        rastros.clear();
        estado = Estado.LIBRE;
        luces = 0;
        solaEn = 2_400;
        sendData();
    }

    void recoger() {
        acabar(true);
    }

    private void cohetes(ServerLevel l) {
        Vec3 m = medio();
        Direction d = haciaPista();
        for (int i = -1; i <= 1; i++) {
            ItemStack s = new ItemStack(Items.FIREWORK_ROCKET);
            s.set(net.minecraft.core.component.DataComponents.FIREWORKS, new Fireworks(1, List.of(new FireworkExplosion(i == 0 ? FireworkExplosion.Shape.LARGE_BALL : FireworkExplosion.Shape.BURST,
                    it.unimi.dsi.fastutil.ints.IntList.of(DyeColor.byId(l.random.nextInt(15) + 1).getFireworkColor(), DyeColor.YELLOW.getFireworkColor()), it.unimi.dsi.fastutil.ints.IntList.of(), true, i == 0))));
            l.addFreshEntity(new FireworkRocketEntity(l, m.x + d.getStepX() * i * ancho / 2.0, m.y + 6.4, m.z + d.getStepZ() * i * ancho / 2.0, s));
        }
    }

    // ------------------------------------------------------------------ las vueltas libres

    /** Cronometra a todo el que cruza la meta, aunque no haya carrera. */
    private void libres(ServerLevel l) {
        if (trazada == null || fe() < GASTO)
            return;
        for (ServerPlayer p : l.getPlayers(q -> q.isPassenger() && q.distanceToSqr(medio()) < 48 * 48)) {
            Entity v = p.getRootVehicle();
            Vec3 ahora = v.position(), era = antes.put(p.getUUID(), ahora);
            if (era == null || v.getControllingPassenger() != p || corredores.stream().anyMatch(c -> p.getUUID().equals(c.jugador)))
                continue;
            double[] c = cruza(era, ahora);
            if (c[0] == 0)
                continue;
            Vec3 d = trazada.en(1, 0).subtract(trazada.en(-1, 0));
            if (d.x * (ahora.x - era.x) + d.z * (ahora.z - era.z) <= 0)
                continue;
            Corredor k = new Corredor(p.getGameProfile().getName(), p.getUUID(), v);
            k.antes = 0;
            k.s = (1 - c[1]) * ahora.distanceTo(era);
            k.empezo = reloj - (1 - c[1]);
            corredores.add(k);
            rastros.remove(k.jugador);
            mandarCircuito(p);
            suena(FeriaRegistro.SON_SEMAFORO.get(), 0.8f, 1.5f);
        }
        if (corredores.isEmpty())
            return;
        gastar(GASTO);
        for (Corredor c : List.copyOf(corredores)) {
            boolean va = seguirle(l, c);
            if (!va || c.fuera > 80 || c.alReves > 60) {
                corredores.remove(c);
                rastros.remove(c.jugador);
                if (c.enLinea(l) instanceof ServerPlayer p) {
                    PacketDistributor.sendToPlayer(p, Red.Marcador.nada(worldPosition));
                    if (va)
                        avisar(p, "Vuelta anulada", false);
                }
            } else
                vueltas(l, c);
        }
    }

    // ------------------------------------------------------------------ cada tick

    @Override
    protected boolean trabajar(ServerLevel l) {
        reloj++;
        if (estado != Estado.LIBRE || !corredores.isEmpty())
            cercaDeMi(l);
        if (obra != null) {
            obra.trabajar(l, this);
            obraVista = obra.hecho();
            if (obra.acabada()) {
                obra = null;
                falta = "";
                suena(FeriaRegistro.SON_FANFARRIA.get(), 1, 1.2f);
            }
        } else
            obraVista = -1;
        switch (estado) {
            case LIBRE -> {
                libres(l);
                if (sola && trazada != null && corredores.isEmpty() && --solaEn <= 0) {
                    solaEn = 200;
                    preparar();
                }
            }
            case ESPERA, GRABANDO -> grabar(l);
            case PARRILLA -> {
                if (!gastar(GASTO))
                    acabar(true);
                else
                    parrilla(l);
            }
            case CARRERA -> correr(l);
            case FIN -> {
                for (Corredor c : corredores)
                    if (c.rival()) {
                        c.conducir(trazada, corredores, ancho, l.random);
                        colocar(l, c);
                    }
                if (--cuenta <= 0)
                    acabar(false);
            }
        }
        if (ticks % 2 == 0)
            mandarATodos(l);
        return estado != Estado.LIBRE || obra != null || !corredores.isEmpty() || trazada != null && fe() >= GASTO;
    }

    boolean pagar(int fe) {
        return gastar(fe);
    }

    void falta(String s) {
        falta = s;
    }

    // ------------------------------------------------------------------ lo que se le manda al que corre

    private void mandarCircuito(ServerPlayer p) {
        PacketDistributor.sendToPlayer(p, new Red.Circuito(worldPosition, trazada == null ? new int[0] : trazada.guardar(worldPosition), fantasma, fantasmaTipo, fantasmaColor, nombre));
    }

    private void mandarATodos(ServerLevel l) {
        if (corredores.isEmpty() || trazada == null)
            return;
        int n = corredores.size();
        int[] sitios = new int[n * 2];
        for (int i = 0; i < n; i++) {
            Corredor c = corredores.get(i);
            sitios[i * 2] = (int) Math.round(Mth.positiveModulo(c.s, trazada.largo()) * 8);
            sitios[i * 2 + 1] = c.rival() ? DyeColor.byId(c.color).getTextureDiffuseColor() & 0xFFFFFF : Corredor.color(c.vehiculo) & 0xFFFFFF;
        }
        for (int i = 0; i < n; i++) {
            Corredor c = corredores.get(i);
            ServerPlayer p = c.enLinea(l);
            if (p == null || c.abandona)
                continue;
            int avisos = (c.fuera > 20 ? 1 : 0) | (c.alReves > 20 ? 2 : 0) | (c.adelantada ? 4 : 0) | (c.acabo > 0 ? 8 : 0);
            PacketDistributor.sendToPlayer(p, new Red.Marcador(worldPosition, new int[] { estado.ordinal(), luces, Math.min(vueltas, c.vuelta + 1), estado == Estado.LIBRE ? 0 : vueltas, puesto(c), n, estado == Estado.PARRILLA ? cuenta : (int) (reloj - c.empezo), (int) Math.round(c.ultima * 5),
                    (int) Math.round(c.mejor * 5), marcas.isEmpty() ? 0 : Math.round(marcas.get(0).ticks() * 5), avisos, c.acabo > 0 ? (int) Math.round(c.acabo * 5) : (int) (reloj - salida) * 5, i }, sitios));
        }
    }

    /** Minutos, segundos y décimas de segundo. */
    public static String tiempo(double ticks) {
        int c = (int) Math.round(ticks * 5);
        return String.format("%d:%02d.%02d", c / 6000, c / 100 % 60, c % 100);
    }

    // ------------------------------------------------------------------ los visitantes vienen a mirar

    @Override
    public Clase clase() {
        return Clase.CARRERAS;
    }

    @Override
    public boolean funciona() {
        return trazada != null && fe() >= GASTO;
    }

    @Override
    public float gusta() {
        return estado == Estado.CARRERA || estado == Estado.PARRILLA ? 8.5f : corredores.isEmpty() ? 4 : 7;
    }

    @Override
    public Vec3 cola() {
        Direction d = haciaPista().getOpposite(), k = d.getClockWise();
        double a = (level.random.nextDouble() - 0.5) * 7;
        return new Vec3(worldPosition.getX() + 0.5 + d.getStepX() * 1.8 + k.getStepX() * a, worldPosition.getY(), worldPosition.getZ() + 0.5 + d.getStepZ() * 1.8 + k.getStepZ() * a);
    }

    @Override
    public boolean subir(Entity e) {
        e.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, medio().add(0, 1, 0));
        return true;
    }

    @Override
    public int dura() {
        return 260;
    }

    // ------------------------------------------------------------------ guardar

    @Override
    public String nombre() {
        return nombre;
    }

    @Override
    protected String estado() {
        return switch (estado) {
            case LIBRE -> !hayCircuito() ? "Sin circuito" : fe() < GASTO ? "Sin energía" : "Vueltas libres";
            case ESPERA -> "Esperando la vuelta";
            case GRABANDO -> "Grabando";
            case PARRILLA -> "En la parrilla";
            case CARRERA -> "En carrera";
            case FIN -> "Meta";
        };
    }

    public String estadoVisto() {
        return estado();
    }

    @Override
    protected void info(List<Component> t) {
        if (hayCircuito())
            t.add(Component.literal("    Circuito de " + Math.round(largo()) + " bloques").withStyle(ChatFormatting.GRAY));
        if (!marcas.isEmpty())
            t.add(Component.literal("    Récord: " + tiempo(marcas.get(0).ticks()) + " (" + marcas.get(0).nombre() + ")").withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider r, boolean clientPacket) {
        super.write(tag, r, clientPacket);
        tag.putString("Nombre", nombre);
        tag.putIntArray("Ajustes", new int[] { ancho, vueltas, rivales, dificultad, sola ? 1 : 0 });
        ListTag l = new ListTag();
        for (Marca m : marcas) {
            CompoundTag c = new CompoundTag();
            c.putString("N", m.nombre());
            c.putFloat("T", m.ticks());
            c.putString("V", m.vehiculo());
            l.add(c);
        }
        tag.put("Marcas", l);
        if (clientPacket) {
            tag.putIntArray("Va", new int[] { estado.ordinal(), luces, curvasVistas, obraVista });
            tag.putFloat("Largo", trazada == null ? 0 : (float) trazada.largo());
            tag.putString("Falta", falta);
            ListTag t = new ListTag();
            tabla.forEach(s -> t.add(StringTag.valueOf(s)));
            tag.put("Tabla", t);
        } else {
            if (trazada != null)
                tag.putIntArray("Trazada", trazada.guardar(worldPosition));
            tag.putIntArray("Fantasma", fantasma);
            tag.putString("FantasmaTipo", fantasmaTipo);
            tag.putInt("FantasmaColor", fantasmaColor);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider r, boolean clientPacket) {
        super.read(tag, r, clientPacket);
        if (tag.contains("Nombre"))
            nombre = tag.getString("Nombre");
        int[] a = tag.getIntArray("Ajustes");
        if (a.length >= 5) {
            ancho = Mth.clamp(a[0] | 1, 7, 15);
            vueltas = Mth.clamp(a[1], 1, VUELTAS);
            rivales = Mth.clamp(a[2], 0, RIVALES);
            dificultad = Mth.clamp(a[3], 0, 2);
            sola = a[4] != 0;
        }
        marcas.clear();
        for (Tag t : tag.getList("Marcas", Tag.TAG_COMPOUND))
            marcas.add(new Marca(((CompoundTag) t).getString("N"), ((CompoundTag) t).getFloat("T"), ((CompoundTag) t).getString("V")));
        if (clientPacket) {
            int[] v = tag.getIntArray("Va");
            if (v.length >= 4) {
                estado = Estado.values()[Mth.clamp(v[0], 0, 5)];
                luces = v[1];
                curvasVistas = v[2];
                obraVista = v[3];
            }
            largoVisto = tag.getFloat("Largo");
            falta = tag.getString("Falta");
            tabla = new ArrayList<>();
            for (Tag t : tag.getList("Tabla", Tag.TAG_STRING))
                tabla.add(t.getAsString());
        } else {
            trazada = tag.contains("Trazada") ? Trazada.leer(tag.getIntArray("Trazada"), worldPosition) : null;
            contarCurvas();
            fantasma = tag.getIntArray("Fantasma");
            fantasmaTipo = tag.getString("FantasmaTipo");
            fantasmaColor = tag.contains("FantasmaColor") ? tag.getInt("FantasmaColor") : 14;
        }
    }
}
