package com.voltaje.feria.montana;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.AparatoBlockEntity;
import com.voltaje.feria.FeriaItems;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.feria.LogrosFeria;
import com.voltaje.feria.gente.Atraccion;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * La estación de una montaña rusa. Guarda la vía que ha diseñado el jugador y mueve el tren por ella: el servidor lleva la cuenta de verdad, y el
 * juego de cada uno hace la misma por su lado para que se vea sin tirones.
 */
public class EstacionBlockEntity extends AparatoBlockEntity implements Atraccion {

    public static final int CAPACIDAD = 400_000, ENTRA = 8_000, MAX_TRAMOS = 160, LEJOS = 80, ALTO = 90, MAX_VAGONES = 5;
    public static final int GASTO_CADENA = 90, GASTO_IMPULSO = 400, GASTO = 12;
    /** Lo que se espera antes de salir desde que se sube el primero, en ticks. */
    public static final int ESPERA = 160;
    private static final TicketType<ChunkPos> SUELTA = TicketType.create("voltaje_feria_tren", java.util.Comparator.comparingLong(ChunkPos::toLong), 60);

    private final List<Tramo> tramos = new ArrayList<>();
    private Via via;
    private Ficha ficha;
    public Tren tren = new Tren(3);
    /** El color de la vía, de los apoyos y del tren (los dieciséis tintes). */
    public int colorVia = 14, colorApoyos = 0, colorTren = 11;
    private String nombre = "Montaña rusa";
    private int vagones = 3, cuenta = 0, quieto = 0, version = 0, desdeAviso = 0;
    private boolean luz = true, vacio = false;
    private VagonEntity[] coches = new VagonEntity[0];
    /** Por dónde iba el tren en el tick de antes (para dibujarlo entre medias). */
    public double sAntes = Tren.PARADA;

    public EstacionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACIDAD, ENTRA);
    }

    // ------------------------------------------------------------------ la vía

    public List<Tramo> tramos() {
        return Collections.unmodifiableList(tramos);
    }

    /** Sube cada vez que cambia algo que se dibuja: la vía, los colores... */
    public int version() {
        return version;
    }

    public Direction frente() {
        return getBlockState().getValue(AparatoBlock.FRENTE);
    }

    /** Hacia dónde sale el tren, en grados. */
    public float giro() {
        return frente().getClockWise().toYRot();
    }

    /** El centro de la estación, a la altura de los raíles: la vía se mide desde ahí. */
    public Vec3 origen() {
        Direction d = frente().getOpposite();
        return new Vec3(worldPosition.getX() + 0.5 + d.getStepX() * 3, worldPosition.getY() + 0.45, worldPosition.getZ() + 0.5 + d.getStepZ() * 3);
    }

    public Via via() {
        if (via == null)
            via = new Via(giro(), tramos);
        return via;
    }

    public Ficha ficha() {
        if (ficha == null)
            ficha = Ficha.de(via(), vagones);
        return ficha;
    }

    public boolean cerrada() {
        return via().cerrada;
    }

    private void cambiada() {
        via = null;
        ficha = null;
        version++;
        setChanged();
    }

    /** Para las escenas de ayuda y las pruebas: pone esa vía de golpe, sin mirar si cabe. */
    public void demo(List<Tramo> l) {
        tramos.clear();
        tramos.addAll(l);
        cambiada();
        sendData();
    }

    /** El punto de la vía, ya en el mundo. */
    public Via.Punto enMundo(double s) {
        Via.Punto p = via().en(s);
        return new Via.Punto(p.p().add(origen()), p.f(), p.u(), p.motor());
    }

    /** Por qué no se puede poner esa pieza ahora, o nada si se puede. */
    @Nullable
    public String pega(Tramo t, boolean excavar) {
        if (via().cerrada)
            return "El circuito ya está cerrado";
        if (tramos.size() >= MAX_TRAMOS)
            return "No caben más piezas en esta montaña";
        if (!Via.cabe(via().fin, t.pieza()))
            return t.pieza().llana() ? "Esa pieza se pone con la vía en llano" : "Más empinada no se puede";
        List<Tramo> l = new ArrayList<>(tramos);
        l.add(t);
        return pega(new Via(giro(), l), l.size(), excavar);
    }

    /** Mira si la vía cabe de verdad en el mundo, desde esa pieza hasta el final. Con la primera se mira también el hueco de la estación. */
    @Nullable
    public String pega(Via v, int pieza, boolean excavar) {
        Vec3 o = origen();
        int de = v.empieza[pieza], a = v.puntos() - 1;
        if (level == null)
            return null;
        if (v.cerrada && !v.razonable(v.empieza[v.empieza.length - 2]))
            return "Desde ahí el cierre queda demasiado retorcido: acércate a la entrada de la estación";
        for (int i = de; i <= a; i++) {
            Vec3 p = v.punto(i).p();
            if (p.x * p.x + p.z * p.z > LEJOS * LEJOS)
                return "Se aleja demasiado de la estación";
            if (p.y > ALTO || p.y + o.y > level.getMaxBuildHeight() - 4)
                return "Más alta no se puede";
            if (p.y + o.y < level.getMinBuildHeight() + 2)
                return "Más abajo no se puede";
        }
        // que no se cruce consigo misma
        for (int i = de; i <= a; i += 3)
            for (int j = 0; j < de - 24; j += 3) {
                if (v.cerrada && v.largo() - v.distancia(i) + v.distancia(j) < 6)
                    continue;
                if (v.punto(i).p().distanceToSqr(v.punto(j).p()) < 2.4 * 2.4)
                    return "Choca con otro trozo de la vía";
            }
        if (!excavar && !estorba(v, pieza == 1 ? 0 : de, a).isEmpty())
            return "Hay bloques en medio: quítalos o enciende Excavar";
        return null;
    }

    /** Los bloques macizos por los que pasaría el tren. */
    private List<BlockPos> estorba(Via v, int de, int a) {
        java.util.Set<BlockPos> r = new java.util.LinkedHashSet<>();
        Vec3 o = origen();
        for (int i = de; i <= a; i += 2) {
            Via.Punto p = v.punto(i);
            for (double alto : new double[] { 0.35, 1.2, 2 })
                for (double lado : new double[] { -0.8, 0, 0.8 }) {
                    BlockPos b = BlockPos.containing(p.en(lado, alto, 0).add(o));
                    if (!r.contains(b) && !level.getBlockState(b).getCollisionShape(level, b).isEmpty())
                        r.add(b);
                }
        }
        return new ArrayList<>(r);
    }

    public static final int PONER = 0, QUITAR = 1, VACIAR = 2, MODELO = 3, CAMBIAR = 4;

    /** Lo que se pide desde la pantalla del constructor. */
    public void obra(ServerPlayer p, int que, int valor, boolean excavar) {
        if (tren.estado != Tren.EMBARCA) {
            avisar(p, "Espera a que vuelva el tren", false);
            return;
        }
        switch (que) {
            case PONER -> {
                Tramo t = Tramo.de(valor);
                String pega = pega(t, excavar);
                if (pega == null && !cobrar(p, t.pieza().cuesta))
                    pega = "Te faltan tramos de vía (cuesta " + t.pieza().cuesta + ")";
                if (pega != null) {
                    avisar(p, pega, false);
                    return;
                }
                tramos.add(t);
                cambiada();
                puesta(p, tramos.size(), excavar);
                if (t.pieza() == Pieza.CIERRE)
                    alCerrar(p);
            }
            case QUITAR -> {
                if (tramos.isEmpty())
                    return;
                Tramo t = tramos.remove(tramos.size() - 1);
                devolver(p, t.pieza().cuesta);
                cambiada();
                level.playSound(null, worldPosition, FeriaRegistro.SON_QUITA.get(), SoundSource.BLOCKS, 0.8f, 1);
            }
            case VACIAR -> {
                devolver(p, tramos.stream().mapToInt(t -> t.pieza().cuesta).sum());
                tramos.clear();
                cambiada();
                level.playSound(null, worldPosition, FeriaRegistro.SON_QUITA.get(), SoundSource.BLOCKS, 1, 0.7f);
            }
            case MODELO -> {
                Modelo m = Modelo.values()[Math.floorMod(valor, Modelo.values().length)];
                int ya = tramos.stream().mapToInt(t -> t.pieza().cuesta).sum();
                Via v = new Via(giro(), m.tramos());
                String pega = pega(v, 1, excavar);
                if (pega == null && !p.hasInfiniteMaterials() && contar(p) + ya < m.cuesta())
                    pega = "Hacen falta " + m.cuesta() + " tramos de vía";
                if (pega != null) {
                    avisar(p, pega, false);
                    return;
                }
                devolver(p, ya);
                cobrar(p, m.cuesta());
                tramos.clear();
                tramos.addAll(m.tramos());
                if (nombre.equals("Montaña rusa") || java.util.Arrays.stream(Modelo.values()).anyMatch(x -> x.nombre.equals(nombre)))
                    nombre = m.nombre;
                cambiada();
                puesta(p, 1, excavar);
                alCerrar(p);
            }
            case CAMBIAR -> {
                if (tramos.isEmpty())
                    return;
                Tramo t = tramos.get(tramos.size() - 1);
                tramos.set(tramos.size() - 1, new Tramo(t.pieza(), Motor.de(valor)));
                cambiada();
            }
            default -> {
            }
        }
        sendData();
    }

    private void puesta(@Nullable ServerPlayer p, int desde, boolean excavar) {
        Via v = via();
        int de = v.empieza[desde], a = v.puntos() - 1;
        if (excavar) {
            int n = 0;
            for (BlockPos b : estorba(v, desde == 1 ? 0 : de, a)) {
                float d = level.getBlockState(b).getDestroySpeed(level, b);
                if (d >= 0 && d < 60 && level.getBlockEntity(b) == null && n++ < 4000)
                    level.destroyBlock(b, n < 200, p);
            }
        }
        Vec3 o = origen(), fin = v.punto((de + a) / 2).p().add(o);
        level.playSound(null, BlockPos.containing(fin), FeriaRegistro.SON_PIEZA.get(), SoundSource.BLOCKS, 1.6f, 0.9f + level.random.nextFloat() * 0.2f);
        if (level instanceof ServerLevel l)
            for (int i = de; i <= a; i += 6) {
                Vec3 q = v.punto(i).p().add(o);
                l.sendParticles(ParticleTypes.CLOUD, q.x, q.y, q.z, 1, 0.2, 0.1, 0.2, 0.01);
            }
    }

    private void alCerrar(ServerPlayer p) {
        Ficha f = ficha();
        LogrosFeria.dar(p, "montana");
        level.playSound(null, worldPosition, FeriaRegistro.SON_FANFARRIA.get(), SoundSource.BLOCKS, 2, 1);
        if (!f.completa())
            avisar(p, "Circuito cerrado, pero el tren no da la vuelta entera", false);
        else {
            avisar(p, "¡Circuito cerrado! Emoción " + String.format("%.1f", f.emocion()).replace('.', ',') + " de 10", true);
            if (f.emocion() >= 8)
                LogrosFeria.dar(p, "emocion");
            if (f.vueltas() >= 2)
                LogrosFeria.dar(p, "boca_abajo");
        }
    }

    private static void avisar(Player p, String que, boolean bien) {
        p.displayClientMessage(Component.literal(que).withStyle(bien ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }

    private static int contar(Player p) {
        return p.getInventory().countItem(FeriaItems.TRAMO.get());
    }

    private static boolean cobrar(Player p, int n) {
        if (p.hasInfiniteMaterials())
            return true;
        if (contar(p) < n)
            return false;
        p.getInventory().clearOrCountMatchingItems(s -> s.is(FeriaItems.TRAMO.get()), n, p.inventoryMenu.getCraftSlots());
        return true;
    }

    private static void devolver(Player p, int n) {
        if (p.hasInfiniteMaterials())
            return;
        while (n > 0) {
            int k = Math.min(64, n);
            p.getInventory().placeItemBackInInventory(new ItemStack(FeriaItems.TRAMO.get(), k));
            n -= k;
        }
    }

    /** Al romper la estación, los tramos caen al suelo. */
    public void alRomper() {
        int n = tramos.stream().mapToInt(t -> t.pieza().cuesta).sum();
        while (n > 0) {
            int k = Math.min(64, n);
            Block.popResource(level, worldPosition, new ItemStack(FeriaItems.TRAMO.get(), k));
            n -= k;
        }
        for (VagonEntity v : coches)
            if (v != null)
                v.discard();
    }

    // ------------------------------------------------------------------ los ajustes

    public static final int VIA = 0, APOYOS = 1, TREN = 2, VAGONES = 3, SALIR = 4, REMOLCAR = 5;

    @Override
    public void ajustar(Player p, int campo, int valor) {
        switch (campo) {
            case VIA -> colorVia = Mth.clamp(valor, 0, 15);
            case APOYOS -> colorApoyos = Mth.clamp(valor, 0, 15);
            case TREN -> colorTren = Mth.clamp(valor, 0, 15);
            case VAGONES -> {
                if (tren.estado != Tren.EMBARCA)
                    return;
                vagones = Mth.clamp(valor, 1, MAX_VAGONES);
                ficha = null;
            }
            case SALIR -> {
                if (tren.estado == Tren.EMBARCA)
                    salir(true);
            }
            case REMOLCAR -> remolcar();
            default -> {
            }
        }
        version++;
        setChanged();
        sendData();
    }

    public void llamar(String n) {
        nombre = n.isBlank() ? "Montaña rusa" : n.substring(0, Math.min(24, n.length()));
        setChanged();
        sendData();
    }

    @Override
    public String nombre() {
        return nombre;
    }

    public int vagones() {
        return vagones;
    }

    /** Los ticks que faltan para salir, o 0 si no hay cuenta atrás. */
    public int cuenta() {
        return cuenta;
    }

    public boolean conLuz() {
        return luz;
    }

    // ------------------------------------------------------------------ el tren

    /** Si se puede subir al tren. */
    public boolean abierta() {
        return tren.estado == Tren.EMBARCA;
    }

    public boolean lista() {
        return cerrada() && ficha().completa() && fe() > 2000;
    }

    public void salir(boolean aunqueVacio) {
        if (!lista() || tren.estado != Tren.EMBARCA || !aunqueVacio && !hayGente())
            return;
        vacio = !hayGente();
        cuenta = 0;
        quieto = 0;
        tren.salir();
        level.playSound(null, BlockPos.containing(origen()), FeriaRegistro.SON_SALIDA.get(), SoundSource.BLOCKS, 2, 1);
        sendData();
    }

    /** Trae el tren de vuelta a la estación, esté donde esté. */
    public void remolcar() {
        tren.volver();
        cuenta = 0;
        quieto = 0;
        sendData();
    }

    private boolean hayGente() {
        for (VagonEntity v : coches)
            if (v != null && !v.getPassengers().isEmpty())
                return true;
        return false;
    }

    public List<Entity> gente() {
        List<Entity> r = new ArrayList<>();
        for (VagonEntity v : coches)
            if (v != null)
                r.addAll(v.getPassengers());
        return r;
    }

    private void vagonesAlDia(ServerLevel l) {
        if (tren.vagones != vagones) {
            if (tren.estado != Tren.EMBARCA)
                return;
            tren = new Tren(vagones);
        }
        if (coches.length != vagones) {
            for (int i = vagones; i < coches.length; i++)
                if (coches[i] != null)
                    coches[i].discard();
            coches = java.util.Arrays.copyOf(coches, vagones);
        }
        for (int i = 0; i < vagones; i++)
            if (coches[i] == null || coches[i].isRemoved()) {
                Vec3 p = enMundo(tren.vagon(i)).p();
                if (!l.isLoaded(BlockPos.containing(p)))
                    continue;
                VagonEntity v = FeriaRegistro.VAGON.get().create(l);
                v.poner(worldPosition, i);
                v.setPos(p);
                l.addFreshEntity(v);
                coches[i] = v;
            }
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        vagonesAlDia(l);
        if (tren.estado == Tren.EMBARCA) {
            if (hayGente() && lista()) {
                if (cuenta == 0)
                    cuenta = ESPERA;
                else if (--cuenta <= 1)
                    salir(false);
                else if (cuenta % 20 == 0 && cuenta <= 60)
                    l.playSound(null, worldPosition, FeriaRegistro.SON_PITIDO.get(), SoundSource.BLOCKS, 1, 1);
            } else if (cuenta != 0) {
                cuenta = 0;
                sendData();
            }
            return false;
        }
        luz = fe() > GASTO_IMPULSO;
        double antes = tren.v;
        int estaba = tren.estado;
        tren.tick(via(), luz);
        gastar(Math.min(fe(), GASTO + (tren.cadena ? GASTO_CADENA : 0) + (tren.impulso ? GASTO_IMPULSO : 0)));
        if (tren.estado != estaba)
            sendData();
        // las zonas por las que pasa tienen que estar despiertas aunque no haya nadie cerca
        if (level.getGameTime() % 20 == 0)
            for (double s : new double[] { tren.s, tren.s + tren.v * 40 }) {
                ChunkPos c = new ChunkPos(BlockPos.containing(enMundo(s).p()));
                l.getChunkSource().addRegionTicket(SUELTA, c, 3, c);
            }
        // atascado: si no se mueve en diez segundos, o se ha vuelto a la estación marcha atrás
        quieto = Math.abs(tren.v) < 0.012 ? quieto + 1 : 0;
        if (tren.estado == Tren.VIAJE && (quieto > 200 || tren.s < Tren.PARADA - 0.5)) {
            for (Entity e : gente())
                if (e instanceof ServerPlayer p)
                    avisar(p, luz ? "El tren se ha quedado sin fuerza. Lo remolcamos a la estación" : "¡Se ha ido la luz! Remolcamos el tren a la estación", false);
            remolcar();
            return false;
        }
        if (tren.estado == Tren.EMBARCA)
            alLlegar(l);
        else
            sentir(l, antes);
        return tren.estado != Tren.EMBARCA;
    }

    /** Los gritos en las bajadas, y los logros del que va montado. */
    private void sentir(ServerLevel l, double antes) {
        if (vacio || --desdeAviso > 0)
            return;
        Via.Punto p = enMundo(tren.vagon(0));
        if (p.f().y < -0.45f && tren.v > 0.55) {
            desdeAviso = 70;
            for (Entity e : gente())
                if (e instanceof LivingEntity && !(e instanceof Player))
                    l.playSound(null, e.getX(), e.getY(), e.getZ(), FeriaRegistro.SON_GRITO.get(), SoundSource.NEUTRAL, 1.6f, 0.85f + l.random.nextFloat() * 0.5f);
        }
    }

    private void alLlegar(ServerLevel l) {
        l.playSound(null, BlockPos.containing(origen()), FeriaRegistro.SON_LLEGADA.get(), SoundSource.BLOCKS, 1.6f, 1);
        Ficha f = ficha();
        for (Entity e : gente()) {
            if (e instanceof ServerPlayer p) {
                LogrosFeria.dar(p, "viaje");
                if (Ficha.kmh(f.maxima()) >= 90)
                    LogrosFeria.dar(p, "rapido");
            } else if (e instanceof com.voltaje.feria.gente.VisitanteEntity v)
                v.probada(this, f.emocion(), f.mareo());
        }
        sendData();
    }

    // ------------------------------------------------------------------ para los visitantes

    @Override
    public Clase clase() {
        return Clase.MONTANA;
    }

    @Override
    public boolean funciona() {
        return lista();
    }

    @Override
    public float gusta() {
        return ficha().emocion();
    }

    @Override
    public Vec3 cola() {
        Direction d = frente().getOpposite();
        return new Vec3(worldPosition.getX() + 0.5 + d.getStepX() * 1.4, worldPosition.getY(), worldPosition.getZ() + 0.5 + d.getStepZ() * 1.4);
    }

    @Override
    public boolean subir(Entity e) {
        if (!abierta() || !lista())
            return false;
        // deja el primer vagón para los jugadores mientras haya otro sitio
        for (int i = coches.length - 1; i >= 0; i--)
            if (coches[i] != null && coches[i].getPassengers().size() < 2 && e.distanceToSqr(coches[i]) < 300)
                return e.startRiding(coches[i]);
        return false;
    }

    // ------------------------------------------------------------------ en el juego de cada uno

    @Override
    public void tick() {
        super.tick();
        if (level == null || !level.isClientSide)
            return;
        sAntes = tren.s;
        if (tren.vagones != vagones)
            tren = new Tren(vagones);
        if (isVirtual() && tren.estado == Tren.EMBARCA && marcha)
            tren.salir();
        tren.tick(via(), luz);
        if (cuenta > 1)
            cuenta--;
        com.voltaje.feria.client.MontanaCliente.conocer(this);
    }

    @Override
    protected void info(List<Component> t) {
        if (!cerrada())
            t.add(Component.literal("    La vía no está cerrada (" + tramos.size() + " piezas)").withStyle(ChatFormatting.GRAY));
        else if (!ficha().completa())
            t.add(Component.literal("    El tren no da la vuelta entera").withStyle(ChatFormatting.RED));
        else
            t.add(Component.literal("    Emoción: " + String.format("%.1f", ficha().emocion()).replace('.', ',') + " / 10").withStyle(ChatFormatting.LIGHT_PURPLE));
        if (tren.estado != Tren.EMBARCA)
            t.add(Component.literal("    El tren va a " + Ficha.kmh(tren.v) + " km/h").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected String estado() {
        return !cerrada() ? "En obras" : fe() <= 2000 ? "Sin energía" : tren.estado != Tren.EMBARCA ? "En marcha" : cuenta > 0 ? "Sale ya" : "Lista";
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(12, 8, 12);
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider r, boolean clientPacket) {
        super.write(tag, r, clientPacket);
        tag.putIntArray("Tramos", tramos.stream().mapToInt(Tramo::numero).toArray());
        tag.putByteArray("Colores", new byte[] { (byte) colorVia, (byte) colorApoyos, (byte) colorTren, (byte) vagones });
        tag.putString("Nombre", nombre);
        if (clientPacket) {
            tag.putDouble("S", tren.s);
            tag.putDouble("V", tren.v);
            tag.putInt("Tren", tren.estado);
            tag.putInt("Cuenta", cuenta);
            tag.putBoolean("Luz", luz);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider r, boolean clientPacket) {
        super.read(tag, r, clientPacket);
        int[] t = tag.getIntArray("Tramos");
        boolean igual = t.length == tramos.size();
        for (int i = 0; igual && i < t.length; i++)
            igual = tramos.get(i).numero() == t[i];
        if (!igual) {
            tramos.clear();
            for (int n : t)
                tramos.add(Tramo.de(n));
            cambiada();
        }
        byte[] c = tag.getByteArray("Colores");
        if (c.length == 4 && (c[0] != colorVia || c[1] != colorApoyos || c[2] != colorTren || c[3] != vagones)) {
            colorVia = c[0];
            colorApoyos = c[1];
            colorTren = c[2];
            if (vagones != c[3])
                ficha = null;
            vagones = Mth.clamp(c[3], 1, MAX_VAGONES);
            version++;
        }
        if (tag.contains("Nombre"))
            nombre = tag.getString("Nombre");
        if (!clientPacket)
            return;
        cuenta = tag.getInt("Cuenta");
        luz = tag.getBoolean("Luz");
        double s = tag.getDouble("S"), v = tag.getDouble("V");
        int e = tag.getInt("Tren");
        if (tren.vagones != vagones)
            tren = new Tren(vagones);
        // si las dos cuentas casi coinciden, no se toca: así no hay tirones
        double error = Math.abs(s - tren.s);
        if (e != tren.estado || error > Math.abs(v) * 4 + 0.4) {
            tren.s = s;
            tren.v = v;
            tren.estado = e;
            if (error > 6)
                sAntes = s;
        } else if (error > Math.abs(v) * 1.6 + 0.05) {
            tren.s += (s - tren.s) * 0.2;
            tren.v += (v - tren.v) * 0.3;
        }
    }
}
