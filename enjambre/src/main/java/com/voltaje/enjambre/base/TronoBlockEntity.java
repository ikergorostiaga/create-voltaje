package com.voltaje.enjambre.base;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.annotation.Nullable;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.HijaEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

/** El trono: aquí se sienta nuestra propia reina, que pone crías con oficio hasta tener las que se le piden. */
public class TronoBlockEntity extends EdificioBlockEntity {

    /** Lo que se pide desde la pantalla: una más o una menos de una casta (casta * 2, y 1 más si es para sumar). */
    public static final int QUIERE = 0;
    /** La masa que cuesta cada una, lo que tarda en ponerla y la energía por tick. */
    public static final int[] MASA = { 20, 20, 35 };
    private static final int FE = 40, BUSCA = 400, GUARDA = 48;

    private record Ficha(int casta, long visto) {
    }

    public final int[] quiere = { 2, 1, 2 }, hay = new int[HijaEntity.CASTAS];
    private final Map<UUID, Ficha> hijas = new HashMap<>();
    /** La que está poniendo ahora, o -1, y cuánto le lleva. */
    public int pone = -1, avance = 0, puestas = 0;
    /** Solo para el dibujo: los ticks desde la última que ha puesto. */
    public int puso = 99;
    public float gira = 0, giraAntes = 0;
    private int vistas = -1;
    // las vetas que han visto las mineras, de la más cercana a la más lejana
    private final java.util.ArrayDeque<BlockPos> vetas = new java.util.ArrayDeque<>();
    @Nullable
    private Iterator<BlockPos> mira;
    private int descansa = 0;

    public TronoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int maximo() {
        return 3 + 2 * nivel;
    }

    public int tarda() {
        return Math.max(60, 320 - 50 * nivel);
    }

    private static int suma(int[] n) {
        int s = 0;
        for (int i : n)
            s += i;
        return s;
    }

    public int total() {
        return suma(hay);
    }

    public int pedidas() {
        return suma(quiere);
    }

    // ------------------------------------------------------------------ las hijas

    public void presente(HijaEntity e) {
        if (level == null)
            return;
        Ficha f = hijas.put(e.getUUID(), new Ficha(e.casta(), level.getGameTime()));
        if (f == null)
            contar();
    }

    public void baja(UUID u) {
        if (hijas.remove(u) != null)
            contar();
    }

    /** Una minera ha traído algo. */
    public void entrega() {
        if (dueno != null && level != null && level.getServer().getPlayerList().getPlayer(dueno) instanceof ServerPlayer p)
            Logros.dar(p, "hija_mina");
    }

    /** La base se va: las que estén por aquí se meten dentro. Dice cuántas de cada casta. */
    public int[] recoger(ServerLevel l) {
        int[] n = new int[HijaEntity.CASTAS];
        for (UUID u : List.copyOf(hijas.keySet()))
            if (l.getEntity(u) instanceof HijaEntity e && e.isAlive()) {
                n[Math.floorMod(e.casta(), n.length)]++;
                NidoBlockEntity k = nido();
                if (k != null)
                    e.vaciar().forEach(k::recibe);
                Red.efecto(l, Red.SALPICA, e, e.position(), 0.4f, color);
                e.discard();
            }
        hijas.clear();
        return n;
    }

    /** Y al plantarse vuelven a salir. */
    public void sacar(ServerLevel l, int[] n) {
        hijas.clear();
        for (int i = 0; i < Math.min(n.length, HijaEntity.CASTAS); i++)
            for (int j = 0; j < n[i]; j++)
                presente(HijaEntity.nacer(l, this, i));
    }

    private void contar() {
        java.util.Arrays.fill(hay, 0);
        for (Ficha f : hijas.values())
            hay[Math.floorMod(f.casta, hay.length)]++;
        setChanged();
        sendData();
    }

    /** Una veta para quien la pida. Las que ya no están se olvidan. */
    @Nullable
    public BlockPos veta(ServerLevel l) {
        while (!vetas.isEmpty()) {
            BlockPos q = vetas.poll();
            if (l.isLoaded(q) && l.getBlockState(q).is(Tags.Blocks.ORES))
                return q;
        }
        return null;
    }

    private void mirar(ServerLevel l) {
        if (hay[HijaEntity.MINERA] == 0 || vetas.size() >= GUARDA || --descansa > 0)
            return;
        if (mira == null)
            mira = BlockPos.withinManhattan(worldPosition.below(8), 22, 30, 22).iterator();
        for (int i = 0; i < BUSCA && vetas.size() < GUARDA; i++) {
            if (!mira.hasNext()) {
                mira = null;
                descansa = 1_200;
                return;
            }
            BlockPos q = mira.next();
            if (!l.isOutsideBuildHeight(q) && l.isLoaded(q) && l.getBlockState(q).is(Tags.Blocks.ORES))
                vetas.add(q.immutable());
        }
    }

    // ------------------------------------------------------------------ poner

    @Override
    protected boolean trabajar(ServerLevel l, NidoBlockEntity n) {
        long ya = l.getGameTime();
        if (ticks % 100 == 0 && hijas.values().removeIf(f -> ya - f.visto > 1_200))
            contar();
        mirar(l);
        if (pone < 0) {
            if (ticks % 20 != 0 || total() >= maximo())
                return false;
            // la casta de la que más falte
            int mejor = 0;
            for (int i = 0; i < hay.length; i++)
                if (quiere[i] - hay[i] > mejor && n.masa > MASA[i] + 15) {
                    mejor = quiere[i] - hay[i];
                    pone = i;
                }
            if (pone < 0)
                return false;
            n.masa -= MASA[pone];
            avance = 0;
            sendData();
            return true;
        }
        if (!gastar(n, FE))
            return false;
        if (++avance < tarda())
            return true;
        HijaEntity e = HijaEntity.nacer(l, this, pone);
        presente(e);
        puestas++;
        pone = -1;
        avance = 0;
        l.playSound(null, worldPosition, EnjambreRegistro.SON_CRIA.get(), SoundSource.BLOCKS, 1, 0.8f);
        if (dueno != null && l.getServer().getPlayerList().getPlayer(dueno) instanceof ServerPlayer p) {
            Logros.dar(p, "hija");
            if (hay[0] > 0 && hay[1] > 0 && hay[2] > 0)
                Logros.dar(p, "corte");
        }
        sendData();
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide)
            return;
        puso++;
        if (vistas >= 0 && vistas != puestas)
            puso = 0;
        vistas = puestas;
        if (pone >= 0 && trabaja)
            avance = Math.min(avance + 1, tarda());
        // mira a quien se le acerca, y si no hay nadie pasea la vista
        giraAntes = gira;
        net.minecraft.world.entity.player.Player p = isVirtual() ? null : level.getNearestPlayer(worldPosition.getX() + 0.5, worldPosition.getY(), worldPosition.getZ() + 0.5, 12, false);
        float a = p == null ? 0.6f * net.minecraft.util.Mth.sin(ticks * 0.013f) : (float) Math.atan2(p.getX() - worldPosition.getX() - 0.5, p.getZ() - worldPosition.getZ() - 0.5);
        gira += net.minecraft.util.Mth.clamp((float) Math.IEEEremainder(a - gira, Math.PI * 2), -0.07f, 0.07f);
    }

    @Override
    public void pedir(ServerPlayer p, int que, int dato, ItemStack cosa) {
        int c = dato >> 1;
        if (que != QUIERE || c < 0 || c >= quiere.length)
            return;
        if ((dato & 1) == 0)
            quiere[c] = Math.max(0, quiere[c] - 1);
        else if (pedidas() < maximo())
            quiere[c]++;
        setChanged();
        sendData();
    }

    @Override
    public net.minecraft.world.phys.AABB caja() {
        return super.caja().minmax(new net.minecraft.world.phys.AABB(worldPosition).inflate(1, 0, 1).expandTowards(0, 3.6, 0));
    }

    @Override
    public Component informe() {
        return Component.translatable(pone >= 0 ? "trono.voltaje_enjambre.pone" + pone : "trono.voltaje_enjambre.tiene", total(), maximo());
    }

    @Override
    protected void gafas(List<Component> t) {
        t.add(Component.literal("    ").append(informe().copy().withStyle(pone >= 0 ? ChatFormatting.AQUA : ChatFormatting.GRAY)));
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        t.putIntArray("Quiere", quiere);
        t.putInt("Pone", pone);
        t.putInt("Avance", avance);
        if (cliente) {
            t.putIntArray("Hay", hay);
            t.putInt("Puestas", puestas);
            return;
        }
        ListTag l = new ListTag();
        hijas.forEach((u, f) -> {
            CompoundTag k = new CompoundTag();
            k.putUUID("Quien", u);
            k.putInt("Casta", f.casta);
            k.putLong("Visto", f.visto);
            l.add(k);
        });
        t.put("Hijas", l);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        int[] q = t.getIntArray("Quiere");
        System.arraycopy(q, 0, quiere, 0, Math.min(q.length, quiere.length));
        pone = t.contains("Pone") ? t.getInt("Pone") : -1;
        avance = t.getInt("Avance");
        if (cliente) {
            int[] h = t.getIntArray("Hay");
            System.arraycopy(h, 0, hay, 0, Math.min(h.length, hay.length));
            puestas = t.getInt("Puestas");
            return;
        }
        hijas.clear();
        for (Tag x : t.getList("Hijas", Tag.TAG_COMPOUND)) {
            CompoundTag k = (CompoundTag) x;
            hijas.put(k.getUUID("Quien"), new Ficha(k.getInt("Casta"), k.getLong("Visto")));
        }
        java.util.Arrays.fill(hay, 0);
        for (Ficha f : hijas.values())
            hay[Math.floorMod(f.casta, hay.length)]++;
    }
}
