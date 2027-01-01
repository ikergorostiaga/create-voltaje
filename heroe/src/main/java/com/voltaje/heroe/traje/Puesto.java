package com.voltaje.heroe.traje;

import org.jetbrains.annotations.Nullable;

import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;

/** El traje que lleva puesto un jugador: cuál es, por dónde va el montaje y lo que está haciendo con él. No ocupa los huecos de la armadura. */
public class Puesto {

    /** De dónde vienen las piezas. */
    public static final int PLATAFORMA = 0, MALETA = 1, VOLANDO = 2, CIELO = 3;
    /** Los ticks de carga del unirrayo, y lo que dura como mucho. */
    public static final int CARGA = 22, CHORRO = 70;

    private ItemStack traje = ItemStack.EMPTY;
    public int fase = 0, como = MALETA;
    public boolean quitando = false;
    /** Volando a toda velocidad, con la visera abierta, con el escudo delante. */
    public boolean rapido = false, abierto = false, escudo = false, volando = false;
    /** El punto del que vienen las piezas cuando llegan volando. */
    public Vec3 origen = Vec3.ZERO;
    /** Los ticks que lleva con el unirrayo: hasta CARGA se está cargando. */
    public int unirrayo = 0;
    /** Lo que le falta a cada arma, los misiles que quedan por salir y los ticks que lleva la postura de aterrizar. */
    public int descansa = 0, misiles = 0, salva = 0, chorro = 0, aterriza = 0;
    public int[] blancos = {};
    /** Lo deprisa que bajaba en el tick de antes. */
    double caia = 0;
    /** El último tick en que echó fuego. */
    int echado = -10;
    /** Lo caliente que va el de chatarra, de 0 a 1, y si se ha pasado. */
    public float calor = 0;
    public boolean frito = false;
    /** De dónde salió, para volver allí. */
    @Nullable
    public BlockPos casa;
    boolean cambiado = false;
    int contada = -1, contado = -1;
    // lo del dibujo, que solo cambia en el juego de cada uno
    public float vuelo = 0, vueloAntes = 0, tumba = 0, tumbaAntes = 0, visera = 0, viseraAntes = 0, brazo = 0, brazoAntes = 0, ladeo = 0, ladeoAntes = 0, oculto = 0, ocultoAntes = 0;
    /** Los ticks que le quedan con el brazo levantado, y cuál es. */
    public int apunta = 0;
    public boolean izquierda = false;
    /** Ya ha sonado la barrera del sonido en este vuelo. */
    boolean boom = false;

    @Nullable
    public static Puesto si(@Nullable Entity e) {
        return e != null && e.hasData(HeroeRegistro.PUESTO.get()) ? e.getData(HeroeRegistro.PUESTO.get()) : null;
    }

    public static Puesto de(Player p) {
        return p.getData(HeroeRegistro.PUESTO.get());
    }

    /** El traje de ese jugador si lo lleva entero y funcionando. */
    @Nullable
    public static Puesto listo(@Nullable Entity e) {
        Puesto p = si(e);
        return p != null && p.listo() ? p : null;
    }

    // ------------------------------------------------------------------ el traje

    public ItemStack traje() {
        return traje;
    }

    public boolean lleva() {
        return !traje.isEmpty();
    }

    @Nullable
    public Modelo modelo() {
        return TrajeItem.modelo(traje);
    }

    public int total() {
        return como == PLATAFORMA ? 130 : como == MALETA ? 46 : 78;
    }

    public boolean listo() {
        return lleva() && !quitando && fase >= total();
    }

    /** Por dónde va el montaje, de 0 a 1. */
    public float montaje(float pt) {
        return lleva() ? Mth.clamp((fase + (quitando ? -3 * pt : fase < total() ? pt : 0)) / total(), 0, 1) : 0;
    }

    public int energia() {
        return lleva() ? ObjetoConEnergia.energia(traje) : 0;
    }

    public void energia(int fe) {
        Modelo m = modelo();
        if (m != null)
            ObjetoConEnergia.setEnergia(traje, Math.clamp(fe, 0, m.capacidad));
    }

    public boolean gastar(int fe) {
        if (energia() < fe)
            return false;
        energia(energia() - fe);
        return true;
    }

    public int chapa() {
        return TrajeItem.chapa(traje);
    }

    public boolean tiene(Modulo m) {
        return TrajeItem.tiene(traje, m);
    }

    // ------------------------------------------------------------------ ponérselo y quitárselo

    public void poner(ServerPlayer p, ItemStack s, int como, @Nullable Vec3 origen) {
        traje = s;
        this.como = como;
        this.origen = origen == null ? p.position() : origen;
        fase = 0;
        quitando = rapido = abierto = escudo = frito = false;
        unirrayo = descansa = misiles = salva = chorro = aterriza = 0;
        calor = 0;
        casa = null;
        cambiado = true;
        TrajeEventos.empieza(p, this);
    }

    public void quitar(ServerPlayer p) {
        if (!lleva() || quitando)
            return;
        quitando = true;
        fase = Math.min(fase, total());
        rapido = escudo = false;
        unirrayo = salva = 0;
        cambiado = true;
        TrajeEventos.acaba(p, this);
    }

    /** Ya se ha desmontado: vuelve a su sitio, o al inventario. */
    void guardar(ServerPlayer p) {
        ItemStack s = suelta();
        if (p.level() instanceof ServerLevel l) {
            BlockPos bajo = p.getOnPos();
            for (BlockPos q : new BlockPos[] { bajo, p.blockPosition(), como == VOLANDO || como == CIELO ? casa : null }) {
                BlockEntity b = q == null ? null : l.getChunkAt(q).getBlockEntity(q);
                if (b instanceof GuardaTraje g && g.meterTraje(s))
                    return;
            }
        }
        if (!p.getInventory().add(s))
            p.drop(s, false);
    }

    /** Lo deja sin traje y devuelve el que llevaba. */
    public ItemStack suelta() {
        ItemStack s = traje;
        traje = ItemStack.EMPTY;
        fase = 0;
        quitando = rapido = abierto = escudo = volando = false;
        unirrayo = salva = aterriza = 0;
        cambiado = true;
        return s;
    }

    public void avisar() {
        cambiado = true;
    }

    // ------------------------------------------------------------------ guardarlo y mandarlo

    public CompoundTag guardar(HolderLookup.Provider r) {
        CompoundTag t = new CompoundTag();
        if (lleva())
            t.put("Traje", traje.save(r));
        t.putInt("Fase", fase);
        t.putInt("Como", como);
        t.putByte("Si", (byte) ((quitando ? 1 : 0) | (rapido ? 2 : 0) | (abierto ? 4 : 0) | (escudo ? 8 : 0) | (frito ? 16 : 0) | (volando ? 32 : 0)));
        t.putDouble("X", origen.x);
        t.putDouble("Y", origen.y);
        t.putDouble("Z", origen.z);
        t.putInt("Unirrayo", unirrayo);
        t.putInt("Aterriza", aterriza);
        t.putFloat("Calor", calor);
        if (casa != null)
            t.putLong("Casa", casa.asLong());
        return t;
    }

    public void leer(CompoundTag t, HolderLookup.Provider r) {
        traje = t.contains("Traje") ? ItemStack.parseOptional(r, t.getCompound("Traje")) : ItemStack.EMPTY;
        fase = t.getInt("Fase");
        como = t.getInt("Como");
        int si = t.getByte("Si");
        quitando = (si & 1) != 0;
        rapido = (si & 2) != 0;
        abierto = (si & 4) != 0;
        escudo = (si & 8) != 0;
        frito = (si & 16) != 0;
        volando = (si & 32) != 0;
        origen = new Vec3(t.getDouble("X"), t.getDouble("Y"), t.getDouble("Z"));
        unirrayo = t.getInt("Unirrayo");
        aterriza = t.getInt("Aterriza");
        calor = t.getFloat("Calor");
        casa = t.contains("Casa") ? BlockPos.of(t.getLong("Casa")) : null;
    }

    public static final IAttachmentSerializer<CompoundTag, Puesto> GUARDAR = new IAttachmentSerializer<>() {
        @Override
        public Puesto read(IAttachmentHolder dueno, CompoundTag t, HolderLookup.Provider r) {
            Puesto p = new Puesto();
            p.leer(t, r);
            p.unirrayo = p.aterriza = 0;
            p.rapido = false;
            return p;
        }

        @Override
        @Nullable
        public CompoundTag write(Puesto p, HolderLookup.Provider r) {
            return p.lleva() ? p.guardar(r) : null;
        }
    };
}
