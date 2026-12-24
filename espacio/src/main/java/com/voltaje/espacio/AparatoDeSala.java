package com.voltaje.espacio;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.oxigeno.Sala;

import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Lo común a las máquinas que llenan la habitación cerrada donde están ({@link Sala}), sea de aire o de gravedad: si está cerrada,
 * qué bloques le tocan a esta y por dónde se escapa. En el juego de cada jugador se sabe lo mismo.
 */
public abstract class AparatoDeSala extends AparatoBlockEntity implements Sala.Llenador {

    private static final int CADA = 10;

    protected final Sala.Clase clase;
    /** Si está en una habitación cerrada, cuántos bloques de aire tiene, cuántas máquinas la llenan y cuántos bloques pueden llenar. */
    private boolean cerrada = false;
    private int volumen = 0, activos = 0, capacidad = 0;
    /** Lo que llena esta, con la caja donde cabe. */
    private LongSet celdas = LongSets.EMPTY_SET;
    @Nullable
    private AABB caja;
    /** Los ticks que quedan desde que se ha abierto, y por dónde se escapa. */
    protected int escape = 0;
    @Nullable
    private BlockPos fuga;
    /** Solo en el juego de cada jugador: por dónde se acaba (el bloque de dentro y el lado), para dibujarlo. */
    private long[] borde = {};
    private byte[] ladoBorde = {};

    protected AparatoDeSala(BlockEntityType<?> type, BlockPos pos, BlockState state, int capacidad, int entra, Sala.Clase clase) {
        super(type, pos, state, capacidad, entra);
        this.clase = clase;
    }

    /** Las zonas donde se apunta lo que hace. */
    protected abstract Zonas zonas();

    /** Los ticks que aguanta la habitación desde que se abre. */
    protected int aguante() {
        return CADA;
    }

    /** Mientras se escapa. */
    protected void escapando(ServerLevel server) {
    }

    public boolean cerrada() {
        return cerrada;
    }

    public int volumen() {
        return volumen;
    }

    public int activos() {
        return activos;
    }

    /** Los bloques que se llenan entre todas las de la habitación. */
    public int lleno() {
        return Math.min(volumen, capacidad);
    }

    public LongSet celdas() {
        return celdas;
    }

    @Nullable
    public AABB caja() {
        return caja;
    }

    /** Los segundos que quedan si se acaba de abrir, o 0. */
    public int escape() {
        return (escape + 19) / 20;
    }

    @Nullable
    public BlockPos fuga() {
        return fuga;
    }

    /** Está al aire libre, y no en una base con un agujero. */
    public boolean fuera() {
        return fuga != null && fuga.distManhattan(worldPosition) <= 2;
    }

    /** En las escenas de ayuda no hay servidor que mire la habitación. */
    public void demoSala(boolean cerrada, LongSet celdas) {
        this.cerrada = cerrada;
        poner(celdas);
    }

    private void poner(LongSet nuevas) {
        if (nuevas.equals(celdas))
            return;
        celdas = nuevas;
        caja = Zonas.caja(nuevas);
        alCambiarSala();
    }

    /** Le tocan otros bloques. */
    protected void alCambiarSala() {
    }

    /** Mira cómo es la habitación y qué parte le toca. Si se ha abierto, aguanta un poco. */
    private void mirar(ServerLevel server) {
        Sala s = Sala.de(server, worldPosition, clase);
        boolean antes = cerrada;
        int habia = celdas.size();
        fuga = s.fuga();
        if (s.cerrada()) {
            cerrada = true;
            escape = 0;
            volumen = s.volumen();
            activos = s.activos();
            capacidad = s.capacidad();
            poner(s.celdas(worldPosition));
        } else if (cerrada) {
            escape = escape == 0 ? aguante() : escape - CADA;
            if (escape <= 0) {
                escape = 0;
                cerrada = false;
                volumen = activos = capacidad = 0;
                poner(LongSets.EMPTY_SET);
            } else if (marcha)
                escapando(server);
        }
        if (antes != cerrada || habia != celdas.size() || escape == aguante())
            sendData();
    }

    @Override
    public void tick() {
        if (level instanceof ServerLevel server && ticks % CADA == 0)
            mirar(server);
        super.tick();
        if (level != null && marcha && cerrada && enSala())
            zonas().apuntar(level, worldPosition, celdas, caja, valor());
    }

    /** Si ahora llena la habitación (y no otra cosa). */
    protected boolean enSala() {
        return true;
    }

    /** Lo que se apunta en la zona. */
    protected double valor() {
        return 1;
    }

    @Override
    protected int cadaCuanto() {
        return 10 + celdas.size() / 100;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide)
            Sala.olvidar(level);
    }

    @Override
    public void alRomper() {
        zonas().quitar(level, worldPosition);
        if (!level.isClientSide)
            Sala.olvidar(level);
    }

    // ------------------------------------------------------------------ en el juego de cada jugador

    /** Los sitios por donde podría seguir y no sigue: una puerta abierta, o la parte sin llenar. */
    protected void mirarBorde() {
        LongArrayList b = new LongArrayList();
        ByteArrayList l = new ByteArrayList();
        BlockPos.MutableBlockPos de = new BlockPos.MutableBlockPos(), a = new BlockPos.MutableBlockPos();
        for (LongIterator it = celdas.iterator(); it.hasNext();) {
            long c = it.nextLong();
            de.set(c);
            for (Direction d : Direction.values())
                if (!celdas.contains(BlockPos.offset(c, d)) && Sala.pasa(level, de, a.setWithOffset(de, d), d) && !zonas().conBloque(level, a.asLong())) {
                    b.add(c);
                    l.add((byte) d.ordinal());
                }
        }
        borde = b.toLongArray();
        ladoBorde = l.toByteArray();
    }

    public long[] borde() {
        return borde;
    }

    public byte[] ladoBorde() {
        return ladoBorde;
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("Cerrada", cerrada);
        tag.putInt("Volumen", volumen);
        tag.putInt("Activos", activos);
        tag.putInt("Capacidad", capacidad);
        tag.putInt("Llena", celdas.size());
        if (!clientPacket)
            return;
        tag.putInt("Escape", escape);
        if (fuga != null)
            tag.putLong("Fuga", fuga.asLong());
        tag.putLongArray("Celdas", tiras());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (!clientPacket)
            return;
        cerrada = tag.getBoolean("Cerrada");
        volumen = tag.getInt("Volumen");
        activos = tag.getInt("Activos");
        capacidad = tag.getInt("Capacidad");
        escape = tag.getInt("Escape");
        fuga = tag.contains("Fuga") ? BlockPos.of(tag.getLong("Fuga")) : null;
        if (tag.contains("Celdas"))
            poner(deTiras(tag.getLongArray("Celdas")));
    }

    /** Los bloques en tiras de oeste a este, para mandarlos con pocos números: donde empieza cada una y lo que mide. */
    private long[] tiras() {
        LongArrayList l = new LongArrayList();
        for (LongIterator it = celdas.iterator(); it.hasNext();) {
            long c = it.nextLong();
            if (celdas.contains(BlockPos.offset(c, Direction.WEST)))
                continue;
            int n = 1;
            for (long v = BlockPos.offset(c, Direction.EAST); celdas.contains(v); v = BlockPos.offset(v, Direction.EAST))
                n++;
            l.add(c);
            l.add(n);
        }
        return l.toLongArray();
    }

    private static LongSet deTiras(long[] t) {
        LongOpenHashSet s = new LongOpenHashSet();
        for (int i = 0; i + 1 < t.length; i += 2) {
            long c = t[i];
            for (long n = Math.min(t[i + 1], Sala.MAX - s.size()); n > 0; n--) {
                s.add(c);
                c = BlockPos.offset(c, Direction.EAST);
            }
        }
        return s;
    }
}
