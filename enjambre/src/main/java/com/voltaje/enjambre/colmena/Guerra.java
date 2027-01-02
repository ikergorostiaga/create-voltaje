package com.voltaje.enjambre.colmena;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import javax.annotation.Nullable;

import com.voltaje.enjambre.EnjambreBlocks;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Alimento;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Evolucion;
import com.voltaje.enjambre.ser.Materia;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** La guerra de colmenas, desde el lado de un nido: cuándo atacan, quiénes vienen, los brotes que van plantando y lo que mandan las colmenas conquistadas. */
public final class Guerra {

    /** Lo que se avisa antes, lo que tarda el primer ataque desde que se encuentra la otra colmena, lo que pasa entre uno y otro y lo que duran como mucho. */
    private static final int AVISO = 1_200, PRIMERO = 14_400, ENTRE = 26_000, DURA = 6_000, TRIBUTO = 1_200;
    private static final int BROTES = 3, CERCA = 96;

    private final NidoBlockEntity nido;
    public int falta = PRIMERO, van = 0, quedan = 0;
    public boolean ataca = false;
    private int dura = 0, total = 0, solo = 0, cobra = 0;
    private final Set<UUID> tropa = new HashSet<>();
    public final List<BlockPos> brotes = new ArrayList<>();
    private final ServerBossEvent barra = new ServerBossEvent(Component.empty(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);

    public Guerra(NidoBlockEntity nido) {
        this.nido = nido;
    }

    public void cerrar() {
        barra.removeAllPlayers();
    }

    /** El jugador de mentira de las pruebas, que no está en la lista de los conectados. */
    @Nullable
    public static ServerPlayer ensayo = null;

    @Nullable
    private ServerPlayer dueno(ServerLevel l) {
        if (ensayo != null && ensayo.getUUID().equals(nido.dueno))
            return ensayo;
        return nido.dueno == null ? null : l.getServer().getPlayerList().getPlayer(nido.dueno);
    }

    /** ¿Hay una colmena viva que sepa de nosotros? */
    private static boolean rival(ServerLevel l, ServerPlayer p) {
        Cuerpo c = Cuerpo.alien(p);
        return c != null && c.colmena != null && Colmena.enemiga(l, c.colmena);
    }

    /** Cada segundo. */
    public void tick(ServerLevel l) {
        ServerPlayer p = dueno(l);
        if (p != null && (cobra += 20) >= TRIBUTO) {
            cobra = 0;
            tributo(l, p);
        }
        if (brotes.removeIf(q -> l.isLoaded(q) && !l.getBlockState(q).is(EnjambreBlocks.BROTE.get())))
            nido.sendData();
        boolean aqui = p != null && p.level() == l && p.isAlive() && p.distanceToSqr(nido.getBlockPos().getCenter()) < CERCA * CERCA;
        if (ataca) {
            seguir(l, aqui ? p : null);
            return;
        }
        if (!aqui || !l.getGameRules().getBoolean(EnjambreRegistro.GUERRA) || l.getDifficulty() == Difficulty.PEACEFUL || !rival(l, p)) {
            cerrar();
            return;
        }
        falta -= 20;
        if (falta > AVISO)
            return;
        if (falta > AVISO - 20 || !barra.getPlayers().contains(p)) {
            Cuerpo.decir(p, "La otra colmena viene a por nuestro nido. Preparémonos");
            l.playSound(null, p.blockPosition(), EnjambreRegistro.SON_ALARMA.get(), net.minecraft.sounds.SoundSource.HOSTILE, 0.8f, 0.7f);
            barra.addPlayer(p);
        }
        barra.setName(Component.translatable("guerra.voltaje_enjambre.llega", String.format("%d:%02d", Math.max(0, falta) / 1_200, Math.max(0, falta) / 20 % 60)));
        barra.setProgress(Mth.clamp(1 - (float) falta / AVISO, 0, 1));
        if (falta <= 0)
            empezar(l, p);
    }

    /** El suelo de ese sitio, si está cargado. */
    @Nullable
    private static BlockPos suelo(ServerLevel l, double x, double z) {
        BlockPos q = BlockPos.containing(x, 0, z);
        return l.hasChunkAt(q) ? l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, q) : null;
    }

    private double hacia(ServerPlayer p, RandomSource r) {
        Cuerpo c = Cuerpo.alien(p);
        BlockPos o = nido.getBlockPos();
        return c == null || c.colmena == null ? r.nextDouble() * Math.PI * 2 : Math.atan2(c.colmena.getZ() - o.getZ(), c.colmena.getX() - o.getX());
    }

    /** Sale la tropa: de los brotes que haya y del lado por donde queda su colmena. Dice cuántos vienen. */
    public int empezar(ServerLevel l, ServerPlayer p) {
        return empezar(l, p, hacia(p, l.random));
    }

    /** Y por ese lado, en radianes. */
    public int empezar(ServerLevel l, ServerPlayer p, double a) {
        RandomSource r = l.random;
        BlockPos o = nido.getBlockPos();
        List<BlockPos> de = new ArrayList<>();
        for (BlockPos q : brotes)
            if (l.isLoaded(q))
                de.add(q);
        for (int i = 0; i < 12 && de.size() < brotes.size() + 3; i++) {
            double b = a + (r.nextDouble() - 0.5) * 1.1, d = 30 + r.nextInt(12) - i;
            BlockPos q = suelo(l, o.getX() + Math.cos(b) * d, o.getZ() + Math.sin(b) * d);
            if (q != null)
                de.add(q);
        }
        if (de.isEmpty())
            return 0;
        int n = Math.min(22, 5 + 2 * van + 2 * brotes.size()), brutas = van < 1 ? 0 : Math.min(5, 1 + van / 2);
        tropa.clear();
        for (int i = 0; i < n; i++) {
            BlockPos q = de.get(i % de.size()), s = suelo(l, q.getX() + r.nextInt(7) - 3, q.getZ() + r.nextInt(7) - 3);
            RivalEntity e = RivalEntity.invadir(l, (s == null ? q : s).getBottomCenter(), o, i < brutas);
            tropa.add(e.getUUID());
        }
        for (BlockPos q : de)
            Red.efecto(l, Red.ONDA, p, q.getBottomCenter(), 3, RivalEntity.ROJO);
        ataca = true;
        total = quedan = n;
        dura = solo = 0;
        barra.addPlayer(p);
        Cuerpo.decir(p, brutas > 0 ? "¡Ya están aquí! Y las grandes rompen los muros" : "¡Ya están aquí! Van a por el nido");
        l.playSound(null, o, EnjambreRegistro.SON_REINA.get(), net.minecraft.sounds.SoundSource.HOSTILE, 2, 0.9f);
        nido.sendData();
        return n;
    }

    private void seguir(ServerLevel l, @Nullable ServerPlayer p) {
        int vivos = 0;
        for (UUID u : tropa)
            if (l.getEntity(u) instanceof RivalEntity e && e.isAlive())
                vivos++;
        solo = p == null ? solo + 20 : 0;
        dura += 20;
        if (p != null)
            barra.addPlayer(p);
        barra.setName(Component.translatable("guerra.voltaje_enjambre.quedan", vivos));
        barra.setProgress(Mth.clamp((float) vivos / Math.max(1, total), 0, 1));
        if (vivos != quedan) {
            quedan = vivos;
            nido.sendData();
        }
        if (solo > 600 || dura > DURA) {
            // se ha ido, o no acaban nunca: se marchan
            retirar(l);
            fin(l, ENTRE / 2);
        } else if (nido.masa < 1) {
            if (p != null)
                Cuerpo.decir(p, "Nos han dejado el nido seco. Hay que volver a llenarlo");
            retirar(l);
            if (p != null)
                sembrar(l, p);
            fin(l, ENTRE);
        } else if (vivos == 0 && p != null)
            ganar(l, p);
    }

    private void retirar(ServerLevel l) {
        for (UUID u : tropa)
            if (l.getEntity(u) instanceof RivalEntity e) {
                Red.efecto(l, Red.SALPICA, e, e.position(), 0.6f, RivalEntity.ROJO);
                e.discard();
            }
    }

    private void fin(ServerLevel l, int luego) {
        ataca = false;
        tropa.clear();
        quedan = total = 0;
        falta = luego + l.random.nextInt(6_000);
        cerrar();
        nido.sendData();
    }

    private void ganar(ServerLevel l, ServerPlayer p) {
        van++;
        nido.ganar(30 + 10 * Math.min(10, van));
        Cuerpo c = Cuerpo.alien(p);
        if (c != null) {
            Evolucion.recibir(p, c, new Alimento.Da(15, Materia.ACERO, 4 + 2 * Math.min(8, van)), 1);
            Evolucion.recibir(p, c, new Alimento.Da(0, Materia.ORGANICO, 12), 1);
        }
        Cuerpo.decir(p, "No ha quedado ni una. Nos hemos comido lo que traían");
        Red.efecto(l, Red.ONDA, p, nido.getBlockPos().getBottomCenter(), 6, nido.color);
        l.playSound(null, nido.getBlockPos(), EnjambreRegistro.SON_TITAN.get(), net.minecraft.sounds.SoundSource.PLAYERS, 1, 1.2f);
        Logros.dar(p, "asalto");
        if (van >= 5)
            Logros.dar(p, "asalto5");
        // después de cada ataque intentan quedarse más cerca
        sembrar(l, p);
        fin(l, ENTRE);
    }

    /** Planta un brote de los suyos entre su colmena y el nido, fuera de nuestro manto. */
    @Nullable
    public BlockPos sembrar(ServerLevel l, ServerPlayer p) {
        if (brotes.size() >= BROTES)
            return null;
        RandomSource r = l.random;
        BlockPos o = nido.getBlockPos();
        double a = hacia(p, r);
        for (int i = 0; i < 30; i++) {
            double b = a + (r.nextDouble() - 0.5) * (1 + i * 0.1), d = 38 + r.nextInt(24) - i * 0.4;
            BlockPos q = suelo(l, o.getX() + Math.cos(b) * d, o.getZ() + Math.sin(b) * d);
            if (q == null || nido.colonia.tiene(q) || !l.getBlockState(q.below()).isFaceSturdy(l, q.below(), net.minecraft.core.Direction.UP) || !l.getBlockState(q.below()).getFluidState().isEmpty())
                continue;
            BlockState st = l.getBlockState(q);
            if (!st.isAir() && !st.canBeReplaced() || brotes.stream().anyMatch(x -> x.distSqr(q) < 14 * 14))
                continue;
            l.setBlockAndUpdate(q, EnjambreBlocks.BROTE.getDefaultState());
            brotes.add(q);
            l.playSound(null, q, EnjambreRegistro.SON_NIDO.get(), net.minecraft.sounds.SoundSource.HOSTILE, 1.5f, 0.6f);
            Cuerpo.decir(p, "Han plantado un brote en X " + q.getX() + ", Z " + q.getZ() + ". Mientras viva, vendrán más");
            nido.sendData();
            return q;
        }
        return null;
    }

    /** Lo que mandan las colmenas que ya son nuestras. */
    private void tributo(ServerLevel l, ServerPlayer p) {
        int n = Colmena.nuestras(p);
        if (n == 0)
            return;
        nido.ganar(12 * n);
        nido.meter(40_000 * n);
        ItemStack[] da = { new ItemStack(Items.RAW_IRON, 8), new ItemStack(Items.RAW_COPPER, 10), new ItemStack(Items.RAW_GOLD, 4), new ItemStack(Items.REDSTONE, 12), new ItemStack(Items.QUARTZ, 8), new ItemStack(Items.DIAMOND, 1) };
        for (int i = 0; i < n; i++)
            nido.recibe(da[l.random.nextInt(da.length)].copy());
    }

    // ------------------------------------------------------------------ guardarse

    public CompoundTag guardar() {
        CompoundTag t = new CompoundTag();
        t.putInt("Falta", falta);
        t.putInt("Van", van);
        t.putInt("Quedan", quedan);
        t.putInt("Total", total);
        t.putBoolean("Ataca", ataca);
        t.putLongArray("Brotes", brotes.stream().mapToLong(BlockPos::asLong).toArray());
        ListTag l = new ListTag();
        for (UUID u : tropa)
            l.add(NbtUtils.createUUID(u));
        t.put("Tropa", l);
        return t;
    }

    public void leer(CompoundTag t) {
        falta = t.contains("Falta") ? t.getInt("Falta") : PRIMERO;
        van = t.getInt("Van");
        quedan = t.getInt("Quedan");
        total = t.getInt("Total");
        ataca = t.getBoolean("Ataca");
        brotes.clear();
        for (long k : t.getLongArray("Brotes"))
            brotes.add(BlockPos.of(k));
        tropa.clear();
        for (Tag x : t.getList("Tropa", Tag.TAG_INT_ARRAY))
            tropa.add(NbtUtils.loadUUID((IntArrayTag) x));
    }
}
