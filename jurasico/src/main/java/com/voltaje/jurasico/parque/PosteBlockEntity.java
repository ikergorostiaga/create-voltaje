package com.voltaje.jurasico.parque;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.jurasico.JurasicoBlocks;
import com.voltaje.jurasico.JurasicoRegistro;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** El pie del poste: guarda la energía, la reparte con los postes vecinos y manda en los tramos que salen hacia el este y hacia el sur. */
public class PosteBlockEntity extends SmartBlockEntity implements TieneEnergia, IHaveGoggleInformation {

    /** Los tramos de los que se encarga: los otros dos son del poste del otro lado. */
    static final Direction[] LADOS = { Direction.EAST, Direction.SOUTH };
    /** A cuántos bloques, como mucho, está el siguiente. */
    static final int LEJOS = 9;
    /** FE por tick de cada tramo. */
    public static final int GASTA = 4;
    /** Cables para arreglar un tramo roto. */
    private static final int ARREGLO = 2;

    private final MotorEnergyStorage energia = new MotorEnergyStorage(40_000, 2_000);
    private final int[] largo = new int[2];
    private final boolean[] roto = new boolean[2];
    private boolean viva = false;
    private int espera = 0;

    public PosteBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState st) {
        super(t, p, st);
        setLazyTickRate(20);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> l) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energia;
    }

    private static int i(Direction d) {
        return d == Direction.EAST ? 0 : 1;
    }

    /** A cuántos bloques está el poste de ese lado, o 0 si no hay. */
    int largo(Direction d) {
        return largo[i(d)];
    }

    boolean roto(Direction d) {
        return roto[i(d)];
    }

    boolean viva() {
        return viva;
    }

    boolean algoRoto() {
        return roto[0] || roto[1] || vecino(Direction.WEST) != null && vecino(Direction.WEST).roto[0] || vecino(Direction.NORTH) != null && vecino(Direction.NORTH).roto[1];
    }

    /** El poste con el que está unido por ese lado. */
    @Nullable
    private PosteBlockEntity vecino(Direction d) {
        if (level == null)
            return null;
        if (d == Direction.EAST || d == Direction.SOUTH)
            return largo(d) > 0 && level.getBlockEntity(worldPosition.relative(d, largo(d))) instanceof PosteBlockEntity e ? e : null;
        for (int n = 1; n <= LEJOS; n++)
            if (level.isLoaded(worldPosition.relative(d, n)) && level.getBlockEntity(worldPosition.relative(d, n)) instanceof PosteBlockEntity e)
                return e.largo(d.getOpposite()) == n ? e : null;
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel sl) || ++espera < 20)
            return;
        espera = 0;
        Vallas.apuntarPoste(sl, worldPosition);
        int tramos = 0;
        for (Direction d : LADOS) {
            tender(sl, d);
            if (largo(d) > 1 && !roto(d))
                tramos++;
            PosteBlockEntity e = vecino(d);
            if (e != null)
                repartir(e);
        }
        int pide = Math.max(1, tramos) * GASTA * 20;
        boolean puede = energia.getEnergyStored() >= pide;
        if (puede)
            energia.consume(pide);
        if (puede != viva)
            cambiar(sl, puede);
        else
            for (Direction d : LADOS)
                pintar(sl, d);
        setChanged();
        sendData();
    }

    /** La energía va de unos postes a otros por el propio cable. */
    private void repartir(PosteBlockEntity e) {
        int dif = (energia.getEnergyStored() - e.energia.getEnergyStored()) / 2;
        PosteBlockEntity de = dif > 0 ? this : e, a = dif > 0 ? e : this;
        dif = Math.abs(dif);
        if (dif < 20)
            return;
        de.energia.consume(dif);
        a.energia.setEnergy(a.energia.getEnergyStored() + dif);
    }

    private void cambiar(ServerLevel sl, boolean si) {
        viva = si;
        for (int k = 0; k < PosteBlock.ALTO; k++) {
            BlockState st = sl.getBlockState(worldPosition.above(k));
            if (st.getBlock() instanceof PosteBlock)
                sl.setBlock(worldPosition.above(k), st.setValue(PosteBlock.VIVA, si), Block.UPDATE_CLIENTS);
        }
        for (Direction d : LADOS)
            pintar(sl, d);
        BlockPos luz = worldPosition.above(PosteBlock.ALTO - 1);
        sl.playSound(null, luz, si ? SoundEvents.BEACON_ACTIVATE : JurasicoRegistro.SON_ALARMA.get(), SoundSource.BLOCKS, si ? 0.6f : 1.6f, si ? 1.6f : 1);
        if (!si)
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, luz.getX() + 0.5, luz.getY() + 0.8, luz.getZ() + 0.5, 20, 0.2, 0.2, 0.2, 0.2);
    }

    /** Busca el siguiente poste y, si está el camino libre, tiende los cables. */
    private void tender(ServerLevel sl, Direction d) {
        int n = 0;
        for (int k = 1; k <= LEJOS && n == 0; k++) {
            BlockPos q = worldPosition.relative(d, k);
            if (!sl.isLoaded(q))
                return;
            BlockState st = sl.getBlockState(q);
            if (st.getBlock() instanceof PosteBlock && st.getValue(PosteBlock.PARTE) == 0)
                n = k;
            else if (!libre(st, d) && !roto(d))
                break;
        }
        if (n > 1)
            for (int k = 1; k < n; k++)
                for (int y = 0; y < PosteBlock.ALTO; y++)
                    if (!libre(sl.getBlockState(worldPosition.relative(d, k).above(y)), d)) {
                        n = 0;
                        k = LEJOS;
                        break;
                    }
        if (n != largo(d)) {
            quitar(sl, d);
            largo[i(d)] = n;
            roto[i(d)] = false;
            if (n > 1)
                poner(sl, d);
            return;
        }
        if (n < 2 || roto(d))
            return;
        // si falta algún cable, el tramo está cortado
        for (int k = 1; k < n; k++)
            for (int y = 0; y < PosteBlock.ALTO; y++)
                if (!(sl.getBlockState(worldPosition.relative(d, k).above(y)).getBlock() instanceof CableVallaBlock)) {
                    romper(d);
                    return;
                }
    }

    private static boolean libre(BlockState st, Direction d) {
        return st.getBlock() instanceof CableVallaBlock ? st.getValue(CableVallaBlock.EJE) == d.getAxis() : st.canBeReplaced() && st.getFluidState().isEmpty();
    }

    private void poner(ServerLevel sl, Direction d) {
        BlockState c = JurasicoBlocks.CABLE_VALLA.getDefaultState().setValue(CableVallaBlock.EJE, d.getAxis()).setValue(CableVallaBlock.VIVA, viva);
        for (int k = 1; k < largo(d); k++)
            for (int y = 0; y < PosteBlock.ALTO; y++)
                sl.setBlock(worldPosition.relative(d, k).above(y), c, Block.UPDATE_ALL);
        sl.playSound(null, worldPosition.relative(d, largo(d) / 2), SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1.4f, 0.8f);
    }

    private void pintar(ServerLevel sl, Direction d) {
        for (int k = 1; k < largo(d); k++)
            for (int y = 0; y < PosteBlock.ALTO; y++) {
                BlockPos q = worldPosition.relative(d, k).above(y);
                BlockState st = sl.getBlockState(q);
                if (st.getBlock() instanceof CableVallaBlock && st.getValue(CableVallaBlock.VIVA) != viva)
                    sl.setBlock(q, st.setValue(CableVallaBlock.VIVA, viva), Block.UPDATE_CLIENTS);
            }
    }

    private void quitar(ServerLevel sl, Direction d) {
        for (int k = 1; k < largo(d); k++)
            for (int y = 0; y < PosteBlock.ALTO; y++) {
                BlockPos q = worldPosition.relative(d, k).above(y);
                if (sl.getBlockState(q).getBlock() instanceof CableVallaBlock)
                    sl.setBlock(q, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
    }

    /** Se cae el tramo: lo ha roto un dinosaurio, una explosión o alguien. */
    void romper(Direction d) {
        if (!(level instanceof ServerLevel sl) || roto(d))
            return;
        roto[i(d)] = true;
        quitar(sl, d);
        BlockPos m = worldPosition.relative(d, Math.max(1, largo(d) / 2)).above(2);
        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, m.getX() + 0.5, m.getY() + 0.5, m.getZ() + 0.5, 60, 1.4, 1.2, 1.4, 0.4);
        sl.playSound(null, m, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 2.5f, 0.5f);
        sl.playSound(null, m, JurasicoRegistro.SON_ALARMA.get(), SoundSource.BLOCKS, 3, 1);
        setChanged();
        sendData();
    }

    void quitarTodo() {
        if (!(level instanceof ServerLevel sl))
            return;
        for (Direction d : LADOS)
            quitar(sl, d);
        for (Direction d : new Direction[] { Direction.WEST, Direction.NORTH }) {
            PosteBlockEntity e = vecino(d);
            if (e != null) {
                e.quitar(sl, d.getOpposite());
                e.largo[i(d.getOpposite())] = 0;
                e.roto[i(d.getOpposite())] = false;
            }
        }
    }

    static boolean arregla(ItemStack s) {
        return s.is(Items.CHAIN) || s.is(com.voltaje.VoltajeBlocks.CABLE.asItem());
    }

    public void arreglar(ItemStack s, Player p) {
        if (!(level instanceof ServerLevel sl))
            return;
        if (s.getCount() < ARREGLO && !p.isCreative()) {
            p.displayClientMessage(Component.literal("Hacen falta " + ARREGLO + " para arreglar el tramo").withStyle(ChatFormatting.RED), true);
            return;
        }
        PosteBlockEntity o = vecino(Direction.WEST), n = vecino(Direction.NORTH);
        PosteBlockEntity[] quien = { this, this, o, n };
        Direction[] cual = { Direction.EAST, Direction.SOUTH, Direction.EAST, Direction.SOUTH };
        for (int k = 0; k < 4; k++)
            if (quien[k] != null && quien[k].roto(cual[k])) {
                quien[k].roto[i(cual[k])] = false;
                quien[k].poner(sl, cual[k]);
                quien[k].setChanged();
                s.consume(ARREGLO, p);
                p.displayClientMessage(Component.literal("Tramo arreglado").withStyle(ChatFormatting.GREEN), true);
                return;
            }
    }

    MutableComponent estado() {
        return algoRoto() ? Component.literal("Hay un tramo roto: arréglalo con cable de cobre o cadena").withStyle(ChatFormatting.RED)
                : viva ? Component.literal("Con corriente").withStyle(ChatFormatting.GREEN) : Component.literal("Sin corriente: los dinosaurios se pueden escapar").withStyle(ChatFormatting.RED);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> t, boolean agachado) {
        t.add(Component.literal("    Poste de contención").withStyle(ChatFormatting.WHITE));
        t.add(Component.literal("    ").append(estado()));
        t.add(Component.literal("    Energía: " + energia.getEnergyStored() + " / " + energia.getMaxEnergyStored() + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.write(t, reg, cliente);
        t.putInt("Energy", energia.getEnergyStored());
        t.putBoolean("Viva", viva);
        t.putInt("LargoE", largo[0]);
        t.putInt("LargoS", largo[1]);
        t.putBoolean("RotoE", roto[0]);
        t.putBoolean("RotoS", roto[1]);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.read(t, reg, cliente);
        energia.setEnergy(t.getInt("Energy"));
        viva = t.getBoolean("Viva");
        largo[0] = t.getInt("LargoE");
        largo[1] = t.getInt("LargoS");
        roto[0] = t.getBoolean("RotoE");
        roto[1] = t.getBoolean("RotoS");
    }
}
