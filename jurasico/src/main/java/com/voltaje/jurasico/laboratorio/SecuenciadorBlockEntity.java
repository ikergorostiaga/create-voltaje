package com.voltaje.jurasico.laboratorio;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.genetica.Adn;
import com.voltaje.jurasico.JurasicoItems;
import com.voltaje.jurasico.JurasicoRegistro;
import com.voltaje.jurasico.dino.Especie;
import com.voltaje.jurasico.item.AdnDinoItem;
import com.voltaje.jurasico.item.HuevoItem;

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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Junta trozos de ADN del mismo dinosaurio hasta tenerlo entero. Los huecos se pueden rellenar con el de un animal de ahora. */
public class SecuenciadorBlockEntity extends MaquinaJurasica {

    public static final int LEE = 60, MONTA = 160, GASTA = 60;
    /** Lo que tapa cada muestra de relleno, y cuánto se puede rellenar como mucho. */
    public static final int RELLENA = 6, RELLENO_MAX = 40;
    private static final List<Hueco> HUECOS = List.of(new Hueco(14, 34, false), new Hueco(14, 62, false), new Hueco(14, 90, false), new Hueco(202, 62, true));

    @Nullable
    private Especie especie;
    private int genoma = 0, relleno = 0, lleva = 0;

    public SecuenciadorBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState st) {
        super(t, p, st, 300_000, 3, 1);
    }

    @Override
    public List<Hueco> huecos() {
        return HUECOS;
    }

    @Override
    protected boolean valeParaHueco(int i, ItemStack s) {
        return switch (i) {
            case 0 -> s.is(JurasicoItems.ADN.get()) && AdnDinoItem.especie(s) != null && (especie == null || AdnDinoItem.especie(s) == especie);
            case 1 -> Adn.bicho(s) != null;
            default -> esHuevo(s);
        };
    }

    public static boolean esHuevo(ItemStack s) {
        return s.is(Items.EGG) || s.is(Items.TURTLE_EGG) || s.is(Items.SNIFFER_EGG);
    }

    @Nullable
    public Especie especie() {
        return especie;
    }

    /** Lo que hay de ADN de verdad y lo que se ha rellenado, de 0 a 100. */
    public int genoma() {
        return genoma;
    }

    public int relleno() {
        return relleno;
    }

    private boolean entero() {
        return genoma + relleno >= 100;
    }

    /** 0 nada, 1 leer una muestra, 2 rellenar, 3 montar el huevo. */
    private int toca() {
        ItemStack a = items.getStackInSlot(0);
        if (especie != null && entero())
            return !items.getStackInSlot(2).isEmpty() && items.getStackInSlot(3).isEmpty() ? 3 : 0;
        if (!a.isEmpty() && (especie == null || AdnDinoItem.especie(a) == especie))
            return 1;
        return especie != null && relleno < RELLENO_MAX && genoma + RELLENO_MAX >= 60 && !items.getStackInSlot(1).isEmpty() ? 2 : 0;
    }

    @Override
    protected void trabajar(ServerLevel sl) {
        int toca = toca();
        if (toca == 0 || !gastar(GASTA)) {
            trabajando = false;
            if (toca == 0)
                lleva = 0;
            return;
        }
        trabajando = true;
        if (lleva % 40 == 0)
            sl.playSound(null, worldPosition, JurasicoRegistro.SON_SECUENCIA.get(), SoundSource.BLOCKS, 0.5f, toca == 3 ? 1.3f : 1);
        if (++lleva < (toca == 3 ? MONTA : LEE))
            return;
        lleva = 0;
        switch (toca) {
            case 1 -> {
                ItemStack s = items.extractItem(0, 1, false);
                especie = AdnDinoItem.especie(s);
                genoma = Math.min(100, genoma + AdnDinoItem.genoma(s));
            }
            case 2 -> {
                items.extractItem(1, 1, false);
                relleno = Math.min(RELLENO_MAX, relleno + RELLENA);
            }
            default -> {
                items.extractItem(2, 1, false);
                items.setStackInSlot(3, HuevoItem.de(especie, sl.random.nextInt(3)));
                especie = null;
                genoma = relleno = 0;
                sl.playSound(null, worldPosition, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.8f, 1.2f);
            }
        }
        setChanged();
        sendData();
    }

    @Override
    public void boton(Player p, int id) {
        if (id != VACIAR)
            return;
        especie = null;
        genoma = relleno = lleva = 0;
        setChanged();
        sendData();
    }

    @Override
    public float hecho() {
        return lleva / (float) (especie != null && entero() ? MONTA : LEE);
    }

    @Override
    public String estado() {
        if (toca() != 0)
            return trabajando ? toca() == 3 ? "Montando el huevo" : "Leyendo ADN" : "Falta energía";
        if (especie == null)
            return "Pon ADN de dinosaurio";
        return !entero() ? "Falta más ADN de este" : !items.getStackInSlot(3).isEmpty() ? "Recoge el huevo" : "¡Entero! Pon un huevo";
    }

    @Override
    protected String nombre() {
        return "Secuenciador de ADN";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    " + estado()).withStyle(ChatFormatting.AQUA));
        if (especie != null)
            t.add(Component.literal("    ").append(especie.nombre()).append(": " + Math.min(100, genoma + relleno) + " %").withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.write(t, reg, cliente);
        if (especie != null)
            t.putString("Especie", especie.id);
        t.putInt("Genoma", genoma);
        t.putInt("Relleno", relleno);
        t.putInt("Lleva", lleva);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.read(t, reg, cliente);
        especie = null;
        for (Especie e : Especie.values())
            if (e.id.equals(t.getString("Especie")))
                especie = e;
        genoma = t.getInt("Genoma");
        relleno = t.getInt("Relleno");
        lleva = t.getInt("Lleva");
    }

    public void demo(Especie e, int cuanto) {
        especie = e;
        genoma = cuanto;
        trabajando = true;
    }
}
