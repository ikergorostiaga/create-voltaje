package com.voltaje.cocina.robot;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cocina.AparatoBlockEntity;
import com.voltaje.cocina.CocinaItems;
import com.voltaje.cocina.CocinaRegistro;
import com.voltaje.cocina.carta.PlatoItem;
import com.voltaje.cocina.fogon.Manos;
import com.voltaje.cocina.sala.CajaBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** El pase: la repisa con lámparas de calor donde la cocina deja los platos y de donde los coge el robot camarero, que se carga aquí. */
public class PaseBlockEntity extends AparatoBlockEntity {

    public static final int CAPACIDAD = 100_000, ENTRA = 2_000, GASTO = 5, CABEN = 6, LEJOS = 24;

    public final ItemStack[] platos = new ItemStack[CABEN];
    /** Los platos vacíos que ha recogido el robot. */
    public int limpios = 0;

    public PaseBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState s) {
        super(t, p, s, CAPACIDAD, ENTRA);
        java.util.Arrays.fill(platos, ItemStack.EMPTY);
    }

    void cambia() {
        setChanged();
        sendData();
    }

    /** Deja un plato en un hueco libre. Dice si cabía. */
    public boolean dejar(ItemStack s) {
        for (int i = 0; i < CABEN; i++)
            if (platos[i].isEmpty()) {
                platos[i] = s.copyWithCount(1);
                level.playSound(null, worldPosition, CocinaRegistro.SON_PLATO.get(), SoundSource.BLOCKS, 0.7f, 1.1f);
                cambia();
                return true;
            }
        return false;
    }

    public boolean cabe() {
        for (ItemStack s : platos)
            if (s.isEmpty())
                return true;
        return false;
    }

    public ItemStack coger(int i) {
        ItemStack s = platos[i];
        platos[i] = ItemStack.EMPTY;
        cambia();
        return s;
    }

    void con(Player p, ItemStack mano) {
        if (mano.is(CocinaItems.PLATO.get())) {
            // los platos vacíos también se guardan aquí: los usa el robot cocinero
            int n = p.hasInfiniteMaterials() ? 16 : mano.getCount();
            limpios += n;
            if (!p.hasInfiniteMaterials())
                mano.shrink(n);
            level.playSound(null, worldPosition, CocinaRegistro.SON_PLATO.get(), SoundSource.BLOCKS, 0.7f, 1.3f);
            Manos.di(p, "Platos vacíos en el pase: " + limpios, ChatFormatting.GRAY);
            cambia();
        } else if (cabe())
            dejar(Manos.uno(p, mano));
        else
            Manos.di(p, "El pase está lleno", ChatFormatting.YELLOW);
    }

    /** Con la mano vacía: el último plato; agachado, los platos vacíos. */
    void usar(Player p) {
        if (!p.isShiftKeyDown())
            for (int i = CABEN - 1; i >= 0; i--)
                if (!platos[i].isEmpty()) {
                    Manos.dar(p, coger(i));
                    level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.7f, 1);
                    return;
                }
        if (limpios > 0) {
            int n = Math.min(16, limpios);
            limpios -= n;
            Manos.dar(p, new ItemStack(CocinaItems.PLATO.get(), n));
            cambia();
        } else
            Manos.di(p, "Deja aquí los platos hechos: el Robot camarero los lleva a las mesas", ChatFormatting.GRAY);
    }

    @Nullable
    public static CajaBlockEntity caja(ServerLevel l, BlockPos aqui, int lejos) {
        CajaBlockEntity mejor = null;
        double d = lejos * lejos;
        for (CajaBlockEntity c : com.voltaje.cocina.sala.Restaurantes.cerca(l, aqui, lejos)) {
            double q = c.getBlockPos().distSqr(aqui);
            if (q <= d) {
                d = q;
                mejor = c;
            }
        }
        return mejor;
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        boolean va = gastar(GASTO);
        if (va)
            for (CamareroEntity c : l.getEntitiesOfClass(CamareroEntity.class, new AABB(worldPosition).inflate(2.2, 1.5, 2.2), c -> c.isAlive() && c.fe() < CamareroEntity.CAPACIDAD)) {
                int n = Math.min(250, Math.min(fe(), CamareroEntity.CAPACIDAD - c.fe()));
                if (n > 0 && gastar(n))
                    c.cargar(n);
            }
        return va;
    }

    void soltar() {
        for (ItemStack s : platos)
            if (!s.isEmpty())
                Block.popResource(level, worldPosition, s);
        while (limpios > 0) {
            int n = Math.min(16, limpios);
            Block.popResource(level, worldPosition, new ItemStack(CocinaItems.PLATO.get(), n));
            limpios -= n;
        }
    }

    @Override
    public String nombre() {
        return "Pase";
    }

    @Override
    protected String estado() {
        return marcha ? "Caliente" : "Sin energía";
    }

    @Override
    protected void info(List<Component> t) {
        int n = 0;
        for (ItemStack s : platos)
            if (s.getItem() instanceof PlatoItem)
                n++;
        t.add(Component.literal("    Platos hechos: " + n + " / " + CABEN).withStyle(ChatFormatting.GREEN));
        t.add(Component.literal("    Platos vacíos: " + limpios).withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider r, boolean cliente) {
        super.write(tag, r, cliente);
        for (int i = 0; i < CABEN; i++)
            tag.put("Plato" + i, platos[i].saveOptional(r));
        tag.putInt("Limpios", limpios);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider r, boolean cliente) {
        super.read(tag, r, cliente);
        for (int i = 0; i < CABEN; i++)
            platos[i] = ItemStack.parseOptional(r, tag.getCompound("Plato" + i));
        limpios = tag.getInt("Limpios");
    }
}
