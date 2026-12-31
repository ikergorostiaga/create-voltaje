package com.voltaje.infeccion.cura;

import java.util.List;

import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.LogrosInfeccion;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** El biorreactor: un tanque de cristal en el que se cultiva la cura. Con la fórmula puesta sabe hacer la cura, la vacuna y la concentrada. */
public class BiorreactorBlockEntity extends ConCesta {

    /** El botón de elegir lo que hace. */
    public static final int ELEGIR = 0;
    public static final int GASTO = 120, FORMULA = 4, SALE = 5;

    private Mezcla mezcla = Mezcla.ANTIVIRAL;
    private int hecho = 0;
    /** El color del líquido, que cambia poco a poco. */
    public float rojo = 0.8f, verde = 0.6f, azul = 0.2f;
    /** Hasta dónde llega el líquido, de 0 a 1: sube según se va echando lo que pide. */
    public float nivel = 0.15f, nivelAntes = 0.15f;

    public BiorreactorBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState st) {
        super(t, p, st, 100_000, 2000, 6, 1, 16);
    }

    @Override
    protected boolean vale(int hueco, ItemStack s) {
        if (hueco == FORMULA)
            return s.is(InfeccionItems.FORMULA.get()) && cesta.ver(FORMULA).isEmpty();
        if (!Mezcla.usa(s))
            return false;
        // cada cosa en un hueco nada más
        for (int i = 0; i < 4; i++)
            if (i != hueco && cesta.ver(i).is(s.getItem()))
                return false;
        return true;
    }

    public Mezcla mezcla() {
        return mezcla;
    }

    public float avance() {
        return hecho / (float) mezcla.tarda;
    }

    public boolean formula() {
        return !cesta.ver(FORMULA).isEmpty();
    }

    /** Cuántos tiene de eso. */
    public int hay(Mezcla.Parte p) {
        for (int i = 0; i < 4; i++)
            if (cesta.ver(i).is(p.que().get()))
                return cesta.ver(i).getCount();
        return 0;
    }

    /** Lo que le falta para empezar, o null si está todo. */
    public String falta() {
        if (mezcla.formula && !formula())
            return "Falta la fórmula del microscopio";
        for (Mezcla.Parte p : mezcla.partes)
            if (hay(p) < p.cuantos())
                return "Falta: " + p.pila().getHoverName().getString();
        if (!cesta.cabe(SALE, mezcla.sale()))
            return "Saca lo que ya está hecho";
        return fe() < GASTO ? "Sin energía" : null;
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        if (falta() != null || !gastar(GASTO)) {
            hecho = Math.max(0, hecho - 1);
            return false;
        }
        if (ticks % 50 == 0)
            l.playSound(null, worldPosition, InfeccionRegistro.SON_BURBUJAS.get(), SoundSource.BLOCKS, 0.7f, 1);
        if (++hecho >= mezcla.tarda) {
            hecho = 0;
            for (Mezcla.Parte p : mezcla.partes)
                for (int i = 0; i < 4; i++)
                    if (cesta.ver(i).is(p.que().get())) {
                        cesta.gastar(i, p.cuantos());
                        break;
                    }
            cesta.dejar(SALE, mezcla.sale());
            l.playSound(null, worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1, 0.8f);
            if (mezcla == Mezcla.CURA)
                for (ServerPlayer p : l.getPlayers(p -> p.blockPosition().distSqr(worldPosition) < 400))
                    LogrosInfeccion.dar(p, "cura");
        }
        return true;
    }

    @Override
    public void ajustar(Player p, int campo, int valor) {
        if (campo == METER) {
            // de lo que se elija, solo lo que hace falta: para unas cuantas tandas
            for (int i = 0; i < p.getInventory().items.size(); i++) {
                ItemStack s = p.getInventory().items.get(i);
                boolean sirve = s.is(InfeccionItems.FORMULA.get()) && !formula();
                for (Mezcla.Parte x : mezcla.partes)
                    sirve |= s.is(x.que().get());
                if (sirve && !s.isEmpty())
                    cesta.meter(s);
            }
        } else
            super.ajustar(p, campo, valor);
        if (campo == ELEGIR && valor != mezcla.ordinal()) {
            mezcla = Mezcla.de(valor);
            hecho = 0;
            // lo que ya no pinta nada, se lo devuelve
            for (int i = 0; i < 4; i++) {
                ItemStack s = cesta.ver(i);
                if (!s.isEmpty() && mezcla.partes.stream().noneMatch(x -> s.is(x.que().get())))
                    cesta.sacar(p, i, i + 1);
            }
            setChanged();
            sendData();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide) {
            int c = mezcla.color;
            rojo += ((c >> 16 & 255) / 255f - rojo) * 0.05f;
            verde += ((c >> 8 & 255) / 255f - verde) * 0.05f;
            azul += ((c & 255) / 255f - azul) * 0.05f;
            nivelAntes = nivel;
            float tiene = 0;
            for (Mezcla.Parte x : mezcla.partes)
                tiene += Math.min(1, hay(x) / (float) x.cuantos());
            nivel += ((marcha ? 0.7f + 0.3f * avance() : 0.12f + 0.5f * tiene / mezcla.partes.size()) - nivel) * 0.06f;
        }
    }

    public void demoMezcla(Mezcla m) {
        mezcla = m;
    }

    @Override
    public String nombre() {
        return "Biorreactor";
    }

    @Override
    protected void info(List<Component> t) {
        String f = falta();
        t.add(Component.literal("    Hace: " + mezcla.nombre).withStyle(ChatFormatting.GRAY));
        if (f != null)
            t.add(Component.literal("    " + f).withStyle(ChatFormatting.GOLD));
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).expandTowards(0, 1, 0);
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean red) {
        super.write(t, r, red);
        t.putInt("Mezcla", mezcla.ordinal());
        t.putInt("Hecho", hecho);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean red) {
        super.read(t, r, red);
        mezcla = Mezcla.de(t.getInt("Mezcla"));
        hecho = t.getInt("Hecho");
    }
}
