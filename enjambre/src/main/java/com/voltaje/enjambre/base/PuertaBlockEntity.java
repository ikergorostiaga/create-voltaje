package com.voltaje.enjambre.base;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import javax.annotation.Nullable;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.ser.CriaEntity;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Lo que sabe una puerta viva: de quién es, si hace caso sola o la han dejado fija, y cuánto se ha apartado. */
public class PuertaBlockEntity extends SmartBlockEntity {

    public static final int SOLA = 0, ABIERTA = 1, CERRADA = 2;
    private static final int MAXIMO = 64;

    @Nullable
    public UUID dueno;
    public int color = Cuerpo.COLORES[0], modo = SOLA;
    private long hasta = 0;
    private int ticks = 0;
    /** Solo para el dibujo: cuánto se ha abierto, y cuántas puertas le quedan hasta cada borde (izquierda, derecha, abajo y arriba). */
    public float abre = 0, abreAntes = 0;
    public final int[] bordes = new int[4];

    public PuertaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> l) {
    }

    public void plantar(ServerPlayer p) {
        Cuerpo c = Cuerpo.alien(p);
        dueno = p.getUUID();
        color = c == null ? color : c.color;
        // si se une a otras, hace lo que ellas
        for (PuertaBlockEntity e : todas())
            if (e != this) {
                modo = e.modo;
                break;
            }
        sendData();
    }

    public Direction.Axis eje() {
        return getBlockState().getValue(PuertaBlock.EJE);
    }

    private boolean mia(BlockPos q) {
        BlockState st = level.getBlockState(q);
        return st.getBlock() instanceof PuertaBlock && st.getValue(PuertaBlock.EJE) == eje();
    }

    /** Todas las que forman la misma puerta que esta. */
    public List<PuertaBlockEntity> todas() {
        List<PuertaBlockEntity> l = new ArrayList<>();
        Set<BlockPos> vistas = new HashSet<>(Set.of(worldPosition));
        ArrayDeque<BlockPos> cola = new ArrayDeque<>(vistas);
        while (!cola.isEmpty() && l.size() < MAXIMO) {
            BlockPos q = cola.poll();
            if (level.getBlockEntity(q) instanceof PuertaBlockEntity e)
                l.add(e);
            for (Direction d : Direction.values())
                if (d.getAxis() != eje() && vistas.add(q.relative(d)) && level.isLoaded(q.relative(d)) && mia(q.relative(d)))
                    cola.add(q.relative(d));
        }
        return l;
    }

    private boolean amigo(LivingEntity v) {
        return v.isAlive() && !v.isSpectator() && (v instanceof Player p ? p.getUUID().equals(dueno) : v instanceof CriaEntity c && dueno != null && dueno.equals(c.getOwnerUUID()));
    }

    private boolean llega() {
        return !level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(2.4, 1.5, 2.4), this::amigo).isEmpty();
    }

    /** Hay alguien justo en medio: que no se le cierre encima. */
    private boolean pillado() {
        return getBlockState().getValue(PuertaBlock.ABIERTA) && !level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition), LivingEntity::isAlive).isEmpty();
    }

    /** Con un clic pasa de ir sola a quedarse abierta, y luego cerrada. */
    public void cambiar(Player p) {
        if (!p.getUUID().equals(dueno)) {
            p.displayClientMessage(Component.translatable("puerta.voltaje_enjambre.ajena").withStyle(ChatFormatting.DARK_AQUA), true);
            return;
        }
        int m = (modo + 1) % 3;
        for (PuertaBlockEntity e : todas()) {
            e.modo = m;
            e.hasta = 0;
            e.setChanged();
            e.sendData();
        }
        p.displayClientMessage(Component.translatable("puerta.voltaje_enjambre.modo" + m).withStyle(ChatFormatting.AQUA), true);
    }

    @Override
    public void tick() {
        super.tick();
        ticks++;
        if (level.isClientSide) {
            abreAntes = abre;
            abre = Mth.approach(abre, getBlockState().getValue(PuertaBlock.ABIERTA) ? 1 : 0, 0.09f);
            if (ticks % 20 == 1)
                medir();
            return;
        }
        if ((ticks + worldPosition.hashCode()) % 4 != 0)
            return;
        long ya = level.getGameTime();
        if (modo == ABIERTA || modo == SOLA && ya + 4 >= hasta && llega() || pillado()) {
            boolean suena = !getBlockState().getValue(PuertaBlock.ABIERTA);
            for (PuertaBlockEntity e : todas()) {
                e.hasta = ya + 14;
                e.pon(true);
            }
            if (suena) {
                level.playSound(null, worldPosition, EnjambreRegistro.SON_LIQUIDO.get(), SoundSource.BLOCKS, 0.6f, 1.2f);
                if (dueno != null && level.getServer().getPlayerList().getPlayer(dueno) instanceof ServerPlayer p)
                    Logros.dar(p, "puerta");
            }
        } else if (ya >= hasta && getBlockState().getValue(PuertaBlock.ABIERTA)) {
            boolean suena = true;
            for (PuertaBlockEntity e : todas())
                suena &= e == this || e.getBlockState().getValue(PuertaBlock.ABIERTA);
            pon(false);
            if (suena)
                level.playSound(null, worldPosition, EnjambreRegistro.SON_LIQUIDO.get(), SoundSource.BLOCKS, 0.5f, 0.8f);
        }
    }

    private void pon(boolean si) {
        BlockState st = getBlockState();
        if (st.getValue(PuertaBlock.ABIERTA) != si)
            level.setBlock(worldPosition, st.setValue(PuertaBlock.ABIERTA, si), Block.UPDATE_CLIENTS);
    }

    /** Cuántas puertas hay hasta cada borde, para saber hacia dónde apartarse. */
    private void medir() {
        Direction der = eje() == Direction.Axis.Z ? Direction.EAST : Direction.SOUTH;
        Direction[] d = { der.getOpposite(), der, Direction.DOWN, Direction.UP };
        for (int i = 0; i < 4; i++) {
            int n = 0;
            while (n < 8 && mia(worldPosition.relative(d[i], n + 1)))
                n++;
            bordes[i] = n;
        }
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(1);
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        if (dueno != null)
            t.putUUID("Dueno", dueno);
        t.putInt("Color", color);
        t.putInt("Modo", modo);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        dueno = t.hasUUID("Dueno") ? t.getUUID("Dueno") : null;
        color = t.contains("Color") ? t.getInt("Color") : Cuerpo.COLORES[0];
        modo = t.getInt("Modo");
    }
}
