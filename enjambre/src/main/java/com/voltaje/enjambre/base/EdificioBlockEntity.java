package com.voltaje.enjambre.base;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import javax.annotation.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Lo que tienen en común los edificios del nido: crecen, tiran de la energía y de la despensa del nido por el manto, y mandan bultos por su vena. */
public abstract class EdificioBlockEntity extends SmartBlockEntity implements BloqueConBE.Usable, IHaveGoggleInformation {

    public static final int CRECER = 120;

    /** Algo que va por la vena. */
    public static final class Bulto {
        public final int color;
        public final boolean sale;
        public float va = 0;

        Bulto(int color, boolean sale) {
            this.color = color;
            this.sale = sale;
        }
    }

    @Nullable
    public UUID dueno;
    public String nombre = "";
    public int color = Cuerpo.COLORES[0], crecido = 0, ticks = 0, nivel = 1;
    @Nullable
    protected BlockPos nido;
    /** De aquí al nido, baldosa a baldosa. */
    public long[] camino = {};
    public boolean trabaja = false, sinEnergia = false, parado = false;
    /** Solo para el dibujo: cuánto se mueve, y lo que va por la vena. */
    public float ritmo = 0, ritmoAntes = 0;
    public final List<Bulto> bultos = new ArrayList<>();
    public int[] luces = {};

    protected EdificioBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> l) {
    }

    public Edificio que() {
        return ((EdificioBlock<?>) getBlockState().getBlock()).que();
    }

    public boolean es(Player p) {
        return dueno == null || p.getUUID().equals(dueno);
    }

    public boolean listo() {
        return crecido >= CRECER;
    }

    public boolean unido() {
        return camino.length > 0;
    }

    void plantar(ServerPlayer p) {
        dueno = p.getUUID();
        nombre = p.getGameProfile().getName();
        NidoBlockEntity n = NidoBlockEntity.de((ServerLevel) level, worldPosition);
        if (n != null) {
            color = n.color;
            n.colonia.pronto();
        }
        level.playSound(null, worldPosition, EnjambreRegistro.SON_NIDO.get(), SoundSource.BLOCKS, 1, 1.3f);
        sendData();
    }

    // ------------------------------------------------------------------ la red

    /** El nido del que cuelga, si sigue ahí. */
    @Nullable
    public NidoBlockEntity nido() {
        return nido != null && level != null && level.isLoaded(nido) && level.getBlockEntity(nido) instanceof NidoBlockEntity n && !n.isRemoved() && n.colonia.tiene(worldPosition) ? n : null;
    }

    void conectar(NidoBlockEntity n, long[] por) {
        boolean nuevo = !n.getBlockPos().equals(nido) || !Arrays.equals(por, camino) || color != n.color || nivel != n.nivel;
        nido = n.getBlockPos();
        camino = por;
        color = n.color;
        nivel = n.nivel;
        if (dueno == null) {
            dueno = n.dueno;
            nombre = n.nombre;
        }
        if (nuevo) {
            setChanged();
            sendData();
        }
    }

    void soltar(NidoBlockEntity n) {
        if (n.getBlockPos().equals(nido)) {
            nido = null;
            camino = new long[0];
            sendData();
        }
    }

    /** Un bulto que se ve ir por la vena: del edificio al nido, o del nido al edificio. */
    public void bulto(int tinta, boolean sale) {
        if (level instanceof ServerLevel l)
            Red.bulto(l, worldPosition, tinta, sale);
    }

    /** Ha salido un bulto: a dibujarlo (solo en el juego de cada uno). */
    public void llega(int tinta, boolean sale) {
        if (bultos.size() < 24)
            bultos.add(new Bulto(tinta, sale));
    }

    /** Gasta esa energía del nido, si la tiene. */
    protected boolean gastar(NidoBlockEntity n, int fe) {
        sinEnergia = !n.gastar(fe);
        return !sinEnergia;
    }

    // ------------------------------------------------------------------ vivir

    /** Lo que hace cada tick cuando ya ha crecido y está unido al nido. Devuelve si está trabajando. */
    protected abstract boolean trabajar(ServerLevel l, NidoBlockEntity n);

    @Override
    public void tick() {
        super.tick();
        ticks++;
        if (level.isClientSide) {
            if (crecido < CRECER)
                crecido++;
            ritmoAntes = ritmo;
            ritmo = Mth.approach(ritmo, trabaja ? 1 : 0, 0.05f);
            bultos.removeIf(b -> (b.va += 0.34f) > camino.length + 1);
            return;
        }
        ServerLevel l = (ServerLevel) level;
        NidoBlockEntity n = nido();
        if (n == null && unido() && ticks % 40 == 0 && (nido == null || level.isLoaded(nido))) {
            camino = new long[0];
            nido = null;
            sendData();
        }
        boolean antes = trabaja, secoAntes = sinEnergia;
        if (crecido < CRECER) {
            trabaja = false;
            crecer(l);
        } else
            trabaja = n != null && !parado && trabajar(l, n);
        if (antes != trabaja || secoAntes != sinEnergia || ticks % 20 == 0) {
            BloqueConBE.activa(level, worldPosition, trabaja);
            sendData();
        }
    }

    private void crecer(ServerLevel l) {
        crecido++;
        if (crecido % 24 == 1)
            l.playSound(null, worldPosition, EnjambreRegistro.SON_DEVORAR.get(), SoundSource.BLOCKS, 0.7f, 0.7f + crecido / 200f);
        if (crecido < CRECER)
            return;
        l.playSound(null, worldPosition, EnjambreRegistro.SON_NIDO.get(), SoundSource.BLOCKS, 1, 1.1f);
        if (dueno != null && l.getServer().getPlayerList().getPlayer(dueno) instanceof ServerPlayer p) {
            Red.efecto(l, Red.ONDA, p, worldPosition.getBottomCenter(), 2.5f, color);
            Logros.dar(p, "edificio");
            Logros.dar(p, que() == Edificio.TENTACULO ? "planta_tentaculo" : que().id());
        }
        setChanged();
    }

    @Override
    public void usar(Player p, boolean agachado) {
        if (!(p instanceof ServerPlayer sp))
            return;
        if (Cuerpo.alien(p) == null || !es(p)) {
            p.displayClientMessage(Component.literal(Cuerpo.alien(p) == null ? "Se encoge al tocarlo. No parece para humanos" : "No es nuestro: obedece al nido de " + nombre).withStyle(ChatFormatting.DARK_AQUA), true);
            return;
        }
        sendData();
        Red.nido(sp, worldPosition);
    }

    /** Lo que se le puede pedir a cualquiera: que pare o que siga. */
    public static final int PARAR = 100;

    /** ¿Está ese jugador junto a él, o junto a su nido, que también sirve para mandarle? */
    public boolean alcance(Player p) {
        return p.distanceToSqr(worldPosition.getCenter()) < 10 * 10 || nido != null && unido() && p.distanceToSqr(nido.getCenter()) < 10 * 10;
    }

    public void parar() {
        parado = !parado;
        setChanged();
        sendData();
    }

    /** Un botón de su pantalla. */
    public abstract void pedir(ServerPlayer p, int que, int dato, ItemStack cosa);

    // ------------------------------------------------------------------ lo que se ve

    /** Lo que pone cuando algo va mal, o nada. */
    @Nullable
    public Component pega() {
        if (!listo())
            return Component.translatable("edificio.voltaje_enjambre.creciendo", crecido * 100 / CRECER);
        if (!unido())
            return Component.translatable("edificio.voltaje_enjambre.suelto");
        if (parado)
            return Component.translatable("edificio.voltaje_enjambre.parado");
        return sinEnergia ? Component.translatable("edificio.voltaje_enjambre.sin_energia") : null;
    }

    /** En una línea, lo que está haciendo y a qué ritmo. Es lo que sale en el mapa de la base. */
    public abstract Component informe();

    protected abstract void gafas(List<Component> t);

    @Override
    public boolean addToGoggleTooltip(List<Component> t, boolean agachado) {
        t.add(Component.literal("    ").append(que().texto().copy().withStyle(ChatFormatting.WHITE)));
        Component p = pega();
        if (p != null)
            t.add(Component.literal("    ").append(p.copy().withStyle(listo() ? ChatFormatting.RED : ChatFormatting.AQUA)));
        if (listo())
            gafas(t);
        return true;
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return caja();
    }

    /** El sitio de la vena: lo que ocupa todo lo que dibuja. */
    public AABB caja() {
        AABB a = new AABB(worldPosition).inflate(2, 0, 2).expandTowards(0, 3, 0);
        for (long k : camino)
            a = a.minmax(new AABB(BlockPos.of(k)));
        return a;
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        t.putInt("Crecido", crecido);
        t.putInt("Color", color);
        t.putInt("Nivel", nivel);
        t.putString("Nombre", nombre);
        if (dueno != null)
            t.putUUID("Dueno", dueno);
        if (nido != null)
            t.putLong("Nido", nido.asLong());
        t.putLongArray("Camino", camino);
        t.putBoolean("Trabaja", trabaja);
        t.putBoolean("Seco", sinEnergia);
        t.putBoolean("Parado", parado);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        crecido = t.getInt("Crecido");
        color = t.contains("Color") ? t.getInt("Color") : Cuerpo.COLORES[0];
        nivel = Math.max(1, t.getInt("Nivel"));
        nombre = t.getString("Nombre");
        dueno = t.hasUUID("Dueno") ? t.getUUID("Dueno") : null;
        nido = t.contains("Nido") ? BlockPos.of(t.getLong("Nido")) : null;
        long[] por = t.getLongArray("Camino");
        if (!Arrays.equals(por, camino)) {
            camino = por;
            luces = new int[0];
            if (cliente)
                invalidateRenderBoundingBox();
        }
        trabaja = t.getBoolean("Trabaja");
        sinEnergia = t.getBoolean("Seco");
        parado = t.getBoolean("Parado");
    }
}
