package com.voltaje.infeccion.cura;

import java.util.List;

import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.InfeccionRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** La centrifugadora: hace girar las muestras a toda velocidad y separa los anticuerpos. */
public class CentrifugadoraBlockEntity extends ConCesta {

    public static final int TARDA = 160, GASTO = 60;
    private int hecho = 0;
    /** El giro del rotor, en grados, para el dibujo. */
    public float giro = 0, giroAntes = 0;

    public CentrifugadoraBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState st) {
        super(t, p, st, 60_000, 1000, 2, 1, 64);
    }

    @Override
    protected boolean vale(int hueco, ItemStack s) {
        return s.is(InfeccionItems.MUESTRA.get());
    }

    public float avance() {
        return hecho / (float) TARDA;
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        ItemStack sale = InfeccionItems.ANTICUERPOS.asStack(2);
        if (cesta.ver(0).isEmpty() || !cesta.cabe(1, sale) || !gastar(GASTO)) {
            hecho = Math.max(0, hecho - 2);
            return false;
        }
        if (ticks % 40 == 0)
            l.playSound(null, worldPosition, InfeccionRegistro.SON_CENTRIFUGA.get(), SoundSource.BLOCKS, 0.6f, 1);
        if (++hecho >= TARDA) {
            hecho = 0;
            cesta.gastar(0, 1);
            cesta.dejar(1, sale);
            l.playSound(null, worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.8f, 1.5f);
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        giroAntes = giro;
        giro += fuerza * fuerza * 47;
        if (giro > 3600) {
            giro -= 3600;
            giroAntes -= 3600;
        }
    }

    @Override
    public String nombre() {
        return "Centrifugadora";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    Muestras: " + cesta.ver(0).getCount() + ", anticuerpos: " + cesta.ver(1).getCount()).withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean red) {
        super.write(t, r, red);
        t.putInt("Hecho", hecho);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean red) {
        super.read(t, r, red);
        hecho = t.getInt("Hecho");
    }
}
