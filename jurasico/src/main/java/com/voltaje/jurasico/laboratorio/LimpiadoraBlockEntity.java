package com.voltaje.jurasico.laboratorio;

import java.util.List;

import com.voltaje.jurasico.JurasicoItems;
import com.voltaje.jurasico.JurasicoRegistro;
import com.voltaje.jurasico.dino.Especie;
import com.voltaje.jurasico.item.AdnDinoItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Limpia los fósiles con cepillos y aire: salen huesos y, casi siempre, un poco de ADN. */
public class LimpiadoraBlockEntity extends MaquinaJurasica {

    public static final int TARDA = 140, GASTA = 40;
    private static final Especie[] TIERRA = { Especie.TREX, Especie.RAPTOR, Especie.RAPTOR, Especie.DILOFOSAURIO, Especie.DILOFOSAURIO, Especie.TRICERATOPS, Especie.TRICERATOPS,
            Especie.ESTEGOSAURIO, Especie.ESTEGOSAURIO, Especie.ANQUILOSAURIO, Especie.ANQUILOSAURIO, Especie.BRAQUIOSAURIO };
    private static final List<Hueco> HUECOS = new java.util.ArrayList<>();

    static {
        HUECOS.add(new Hueco(14, 62, false));
        for (int f = 0; f < 2; f++)
            for (int c = 0; c < 3; c++)
                HUECOS.add(new Hueco(166 + c * 18, 53 + f * 18, true));
    }

    private int lleva = 0;

    public LimpiadoraBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState st) {
        super(t, p, st, 200_000, 1, 6);
    }

    @Override
    public List<Hueco> huecos() {
        return HUECOS;
    }

    @Override
    protected boolean valeParaEntrada(ItemStack s) {
        return s.is(JurasicoItems.FOSIL.get()) || s.is(JurasicoItems.FOSIL_MARINO.get()) || s.is(JurasicoItems.AMBAR.get());
    }

    @Override
    protected void trabajar(ServerLevel sl) {
        ItemStack s = items.getStackInSlot(0);
        if (s.isEmpty() || !hayHueco()) {
            lleva = 0;
            trabajando = false;
            return;
        }
        if (!gastar(GASTA)) {
            trabajando = false;
            return;
        }
        trabajando = true;
        if (lleva % 25 == 0)
            sl.playSound(null, worldPosition, JurasicoRegistro.SON_CEPILLO.get(), SoundSource.BLOCKS, 0.6f, 0.9f + sl.random.nextFloat() * 0.2f);
        if (++lleva < TARDA)
            return;
        lleva = 0;
        ItemStack fosil = items.extractItem(0, 1, false);
        guardar(sacar(fosil, sl.random));
    }

    /** Lo que sale de cada uno: el ámbar guarda el ADN mucho mejor, y es de cualquiera. */
    public static List<ItemStack> sacar(ItemStack fosil, RandomSource r) {
        List<ItemStack> l = new java.util.ArrayList<>();
        if (fosil.is(JurasicoItems.AMBAR.get()))
            l.add(AdnDinoItem.de(Especie.values()[r.nextInt(Especie.values().length)], 30 + r.nextInt(26)));
        else {
            boolean mar = fosil.is(JurasicoItems.FOSIL_MARINO.get());
            if (r.nextInt(100) < 80)
                l.add(AdnDinoItem.de(mar ? r.nextInt(5) < 3 ? Especie.MOSASAURIO : Especie.PTERANODON : TIERRA[r.nextInt(TIERRA.length)], 12 + r.nextInt(19)));
            l.add(new ItemStack(r.nextBoolean() ? Items.BONE : Items.BONE_MEAL, 1 + r.nextInt(3)));
        }
        if (r.nextInt(3) == 0)
            l.add(new ItemStack(Items.GRAVEL));
        return l;
    }

    @Override
    public float hecho() {
        return lleva / (float) TARDA;
    }

    @Override
    public String estado() {
        return trabajando ? "Limpiando" : items.getStackInSlot(0).isEmpty() ? "Pon un fósil o ámbar" : tieneEnergia(GASTA) ? "No hay sitio" : "Falta energía";
    }

    @Override
    protected String nombre() {
        return "Limpiadora de fósiles";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    " + estado()).withStyle(ChatFormatting.AQUA));
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.write(t, reg, cliente);
        t.putInt("Lleva", lleva);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.read(t, reg, cliente);
        lleva = t.getInt("Lleva");
    }

    public void demo(ItemStack s, float cuanto) {
        items.setStackInSlot(0, s);
        lleva = (int) (cuanto * TARDA);
        trabajando = true;
    }
}
