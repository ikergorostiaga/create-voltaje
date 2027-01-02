package com.voltaje.enjambre.base;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.voltaje.enjambre.EnjambreItems;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.CuerpoEventos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** El hormiguero: filas de crías diminutas que llevan cosas de un sitio a otro por el rastro que se les marca. */
public class HormigueroBlockEntity extends EdificioBlockEntity {

    public static final int FEROMONA = 0, QUITAR = 1, ACTIVA = 2, FILTRO = 3, VUELTA = 4;
    public static final int FE = 60, LEJOS = 48;
    /** En qué está una fila: andando, sin nada que llevar, sin sitio donde dejarlo, sin camino o sin el cofre. */
    public static final int ANDA = 0, VACIO = 1, LLENO = 2, CORTADO = 3, FALTA = 4;

    /** Una fila: de dónde a dónde, qué llevan y por dónde van. */
    public static final class Ruta {
        public final BlockPos de, a;
        public final Direction cara, caraA;
        public ItemStack filtro = ItemStack.EMPTY, muestraDe = ItemStack.EMPTY, muestraA = ItemStack.EMPTY;
        public long[] camino = {};
        public boolean activa = true;
        public int estado = ANDA;
        long ultima = 0;
        int mira = 0;
        /** Solo para el dibujo: qué pisan en cada sitio del camino. */
        public Direction[] pisa;

        public Ruta(BlockPos de, Direction cara, BlockPos a, Direction caraA) {
            this.de = de;
            this.cara = cara;
            this.a = a;
            this.caraA = caraA;
        }
    }

    /** Una hormiga: en qué fila va, cuándo ha salido, si va o vuelve y lo que lleva. */
    public static final class Hormiga {
        public Ruta ruta;
        public long sale;
        public boolean vuelve;
        public ItemStack lleva = ItemStack.EMPTY;
    }

    public final List<Ruta> rutas = new ArrayList<>();
    public final List<Hormiga> hormigas = new ArrayList<>();

    public HormigueroBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int maximo() {
        return 2 + 2 * Math.min(nivel, 4);
    }

    /** Cuántas cosas carga cada una y cuántos bloques anda cada tick. */
    public int carga() {
        return Math.min(64, 4 << nivel);
    }

    public float anda() {
        return 0.1f + 0.03f * nivel;
    }

    private int porFila() {
        return 3 + 2 * nivel;
    }

    /** Lo que tarda en ir de una punta a otra. */
    public int tarda(Ruta r) {
        return Math.max(10, Math.round(r.camino.length / anda()));
    }

    /** Cuántas cosas lleva una fila llena cada minuto. */
    public int porMinuto(Ruta r) {
        return Math.round(1_200f / separa(r) * (r.filtro.isEmpty() ? carga() : Math.min(carga(), r.filtro.getMaxStackSize())));
    }

    private int separa(Ruta r) {
        return Math.max(8, 2 * tarda(r) / porFila());
    }

    @Nullable
    private static IItemHandler en(Level l, BlockPos q, Direction cara) {
        return l.isLoaded(q) ? l.getCapability(Capabilities.ItemHandler.BLOCK, q, cara) : null;
    }

    private static ItemStack muestra(Level l, BlockPos q) {
        return new ItemStack(l.getBlockState(q).getBlock());
    }

    /** Apunta una fila nueva. Devuelve lo que va mal, o nada. */
    @Nullable
    public String nueva(ServerLevel l, BlockPos de, Direction cara, BlockPos a, Direction caraA) {
        if (rutas.size() >= maximo())
            return "llenas";
        if (de.equals(a))
            return "mismo";
        if (!cabe(de) || !cabe(a))
            return "lejos";
        Ruta r = new Ruta(de, cara, a, caraA);
        r.camino = Rastro.busca(l, de, a, worldPosition, LEJOS);
        if (r.camino.length == 0)
            return "sin_camino";
        r.muestraDe = muestra(l, de);
        r.muestraA = muestra(l, a);
        rutas.add(r);
        setChanged();
        sendData();
        return null;
    }

    public boolean cabe(BlockPos q) {
        return Math.abs(q.getX() - worldPosition.getX()) <= LEJOS && Math.abs(q.getY() - worldPosition.getY()) <= LEJOS && Math.abs(q.getZ() - worldPosition.getZ()) <= LEJOS;
    }

    private static boolean vale(Ruta r, ItemStack s) {
        return !s.isEmpty() && (r.filtro.isEmpty() || (r.filtro.getComponentsPatch().isEmpty() ? s.is(r.filtro.getItem()) : ItemStack.isSameItemSameComponents(s, r.filtro)));
    }

    /** Coge de un sitio lo que quepa en el otro. */
    private ItemStack coger(Ruta r, IItemHandler de, IItemHandler a) {
        boolean habia = false;
        for (int i = 0; i < de.getSlots(); i++) {
            if (!vale(r, de.getStackInSlot(i)))
                continue;
            ItemStack s = de.extractItem(i, carga(), true);
            if (s.isEmpty())
                continue;
            habia = true;
            int n = s.getCount() - ItemHandlerHelper.insertItem(a, s, true).getCount();
            if (n > 0) {
                r.estado = ANDA;
                return de.extractItem(i, n, false);
            }
        }
        r.estado = habia ? LLENO : VACIO;
        return ItemStack.EMPTY;
    }

    private void perder(ServerLevel l, ItemStack s, BlockPos donde) {
        if (s.isEmpty())
            return;
        NidoBlockEntity n = nido();
        ItemStack r = n == null ? s : n.almacen.mete(s, false);
        if (!r.isEmpty())
            Containers.dropItemStack(l, donde.getX() + 0.5, donde.getY() + 1, donde.getZ() + 0.5, r);
    }

    @Override
    protected boolean trabajar(ServerLevel l, NidoBlockEntity n) {
        long ya = l.getGameTime();
        boolean cambia = false;
        // las que llegan
        for (int i = hormigas.size() - 1; i >= 0; i--) {
            Hormiga h = hormigas.get(i);
            if (ya - h.sale < tarda(h.ruta))
                continue;
            cambia = true;
            BlockPos q = h.vuelve ? h.ruta.de : h.ruta.a;
            IItemHandler c = en(l, q, h.vuelve ? h.ruta.cara : h.ruta.caraA);
            if (!h.lleva.isEmpty() && c != null)
                h.lleva = ItemHandlerHelper.insertItemStacked(c, h.lleva, false);
            if (h.vuelve) {
                perder(l, h.lleva, q);
                hormigas.remove(i);
            } else {
                h.vuelve = true;
                h.sale = ya;
                if (dueno != null && l.getServer().getPlayerList().getPlayer(dueno) instanceof ServerPlayer p)
                    Logros.dar(p, "hormigas");
            }
        }
        // y las que salen
        for (Ruta r : rutas) {
            if (!r.activa || ya - r.ultima < separa(r))
                continue;
            if (++r.mira % 8 == 1 && !Rastro.sirve(l, r.camino)) {
                r.camino = l.isLoaded(r.de) && l.isLoaded(r.a) ? Rastro.busca(l, r.de, r.a, worldPosition, LEJOS) : new long[0];
                recoger(l, r);
                cambia = true;
            }
            r.ultima = ya;
            IItemHandler de = en(l, r.de, r.cara), a = en(l, r.a, r.caraA);
            int antes = r.estado, van = 0;
            for (Hormiga h : hormigas)
                if (h.ruta == r)
                    van++;
            if (r.camino.length == 0)
                r.estado = CORTADO;
            else if (de == null || a == null)
                r.estado = FALTA;
            else if (van <= porFila() && gastar(n, FE)) {
                ItemStack s = coger(r, de, a);
                // si no hay nada que llevar, un par de ellas siguen yendo a mirar
                if (!s.isEmpty() || van < 2) {
                    Hormiga h = new Hormiga();
                    h.ruta = r;
                    h.sale = ya;
                    h.lleva = s;
                    hormigas.add(h);
                    cambia = true;
                }
            }
            cambia |= antes != r.estado;
        }
        if (cambia) {
            setChanged();
            sendData();
        }
        return !hormigas.isEmpty();
    }

    /** Devuelve lo que llevaran las de esa fila. */
    private void recoger(ServerLevel l, Ruta r) {
        for (int i = hormigas.size() - 1; i >= 0; i--)
            if (hormigas.get(i).ruta == r)
                perder(l, hormigas.remove(i).lleva, r.de);
    }

    @Override
    public void pedir(ServerPlayer p, int que, int dato, ItemStack cosa) {
        if (que == FEROMONA) {
            if (rutas.size() < maximo())
                CuerpoEventos.dar(p, FeromonaItem.para(worldPosition));
            return;
        }
        if (dato < 0 || dato >= rutas.size())
            return;
        Ruta r = rutas.get(dato);
        switch (que) {
            case QUITAR -> {
                recoger((ServerLevel) level, r);
                rutas.remove(r);
            }
            case ACTIVA -> r.activa = !r.activa;
            case FILTRO -> r.filtro = cosa.isEmpty() ? ItemStack.EMPTY : cosa.copyWithCount(1);
            case VUELTA -> {
                // la misma fila, pero al revés
                recoger((ServerLevel) level, r);
                Ruta v = new Ruta(r.a, r.caraA, r.de, r.cara);
                v.filtro = r.filtro;
                v.muestraDe = r.muestraA;
                v.muestraA = r.muestraDe;
                v.activa = r.activa;
                v.camino = r.camino.clone();
                for (int i = 0, j = v.camino.length - 1; i < j; i++, j--) {
                    long t = v.camino[i];
                    v.camino[i] = v.camino[j];
                    v.camino[j] = t;
                }
                rutas.set(dato, v);
            }
            default -> {
            }
        }
        setChanged();
        sendData();
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level instanceof ServerLevel l)
            for (Hormiga h : hormigas)
                perder(l, h.lleva, worldPosition);
        hormigas.clear();
    }

    @Override
    public Component informe() {
        return Component.translatable(rutas.isEmpty() ? "hormiguero.voltaje_enjambre.sin_filas" : "hormiguero.voltaje_enjambre.filas", rutas.size(), maximo());
    }

    @Override
    protected void gafas(List<Component> t) {
        t.add(Component.literal("    ").append(informe().copy().withStyle(ChatFormatting.AQUA)));
    }

    @Override
    public AABB caja() {
        AABB a = super.caja();
        for (Ruta r : rutas)
            for (long k : r.camino)
                a = a.minmax(new AABB(BlockPos.of(k)));
        return a;
    }

    private static CompoundTag pila(ItemStack s, HolderLookup.Provider r) {
        return s.isEmpty() ? new CompoundTag() : (CompoundTag) s.save(r);
    }

    private static ItemStack pila(CompoundTag t, String que, HolderLookup.Provider r) {
        return ItemStack.parseOptional(r, t.getCompound(que));
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        ListTag l = new ListTag(), v = new ListTag();
        for (Ruta x : rutas) {
            CompoundTag q = new CompoundTag();
            q.putLong("De", x.de.asLong());
            q.putLong("A", x.a.asLong());
            q.putByte("Cara", (byte) x.cara.ordinal());
            q.putByte("CaraA", (byte) x.caraA.ordinal());
            q.put("Filtro", pila(x.filtro, r));
            q.put("MuestraDe", pila(x.muestraDe, r));
            q.put("MuestraA", pila(x.muestraA, r));
            q.putLongArray("Camino", x.camino);
            q.putBoolean("Activa", x.activa);
            q.putInt("Estado", x.estado);
            l.add(q);
        }
        for (Hormiga h : hormigas) {
            CompoundTag q = new CompoundTag();
            q.putInt("Fila", rutas.indexOf(h.ruta));
            q.putLong("Sale", h.sale);
            q.putBoolean("Vuelve", h.vuelve);
            q.put("Lleva", pila(h.lleva, r));
            v.add(q);
        }
        t.put("Filas", l);
        t.put("Hormigas", v);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        List<Ruta> antes = List.copyOf(rutas);
        rutas.clear();
        hormigas.clear();
        ListTag l = t.getList("Filas", Tag.TAG_COMPOUND), v = t.getList("Hormigas", Tag.TAG_COMPOUND);
        for (int i = 0; i < l.size(); i++) {
            CompoundTag q = l.getCompound(i);
            Ruta x = new Ruta(BlockPos.of(q.getLong("De")), Direction.from3DDataValue(q.getByte("Cara")), BlockPos.of(q.getLong("A")), Direction.from3DDataValue(q.getByte("CaraA")));
            x.filtro = pila(q, "Filtro", r);
            x.muestraDe = pila(q, "MuestraDe", r);
            x.muestraA = pila(q, "MuestraA", r);
            x.camino = q.getLongArray("Camino");
            x.activa = q.getBoolean("Activa");
            x.estado = q.getInt("Estado");
            if (i < antes.size() && java.util.Arrays.equals(antes.get(i).camino, x.camino))
                x.pisa = antes.get(i).pisa;
            rutas.add(x);
        }
        for (Tag k : v) {
            CompoundTag q = (CompoundTag) k;
            int fila = q.getInt("Fila");
            if (fila < 0 || fila >= rutas.size())
                continue;
            Hormiga h = new Hormiga();
            h.ruta = rutas.get(fila);
            h.sale = q.getLong("Sale");
            h.vuelve = q.getBoolean("Vuelve");
            h.lleva = pila(q, "Lleva", r);
            hormigas.add(h);
        }
        if (cliente && rutas.size() != antes.size())
            invalidateRenderBoundingBox();
    }
}
