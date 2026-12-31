package com.voltaje.cocina.fogon;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cocina.AparatoBlockEntity;
import com.voltaje.cocina.CocinaItems;
import com.voltaje.cocina.CocinaRegistro;
import com.voltaje.cocina.LogrosCocina;
import com.voltaje.cocina.carta.Corte;
import com.voltaje.cocina.carta.Ing;
import com.voltaje.cocina.carta.Puesto;
import com.voltaje.cocina.carta.Receta;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lo que está al fuego. Con los ingredientes de una receta se pone a cocinar solo; hay un rato en el que está en su punto, y si te despistas
 * se pasa y al final se quema.
 */
public class FuegoBlockEntity extends AparatoBlockEntity {

    public static final int CAPACIDAD = 40_000, ENTRA = 1_000;
    /** Desde que está hecho: hasta cuándo sale perfecto, hasta cuándo sale bien, y cuándo se quema. */
    public static final int PERFECTO = 120, BIEN = 220, QUEMA = 340;

    /** Lo que lleva encima la cocina: nada, la sartén o la olla. */
    public int util = 0;
    public final List<ItemStack> dentro = new ArrayList<>();
    @Nullable
    public Receta receta;
    public int avance = 0;
    private boolean chef = false;

    public FuegoBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState s) {
        super(t, p, s, CAPACIDAD, ENTRA);
    }

    @Nullable
    private Puesto fijo() {
        return getBlockState().getBlock() instanceof FuegoBlock f ? f.fijo : null;
    }

    /** En qué se está cocinando, o null si es la cocina y no tiene nada encima. */
    @Nullable
    public Puesto puesto() {
        Puesto f = fijo();
        return f != null ? f : util == 1 ? Puesto.SARTEN : util == 2 ? Puesto.OLLA : null;
    }

    public boolean hecho() {
        return receta != null && avance >= receta.tarda();
    }

    public boolean quemado() {
        return receta != null && avance >= receta.tarda() + QUEMA;
    }

    /** De 3 (en su punto) a 1 (un poco pasado). */
    public int estrellas() {
        int pasa = receta == null ? 0 : avance - receta.tarda();
        return pasa <= PERFECTO ? 3 : pasa <= BIEN ? 2 : 1;
    }

    private void suena(SoundEvent e, float v, float t) {
        level.playSound(null, worldPosition, e, SoundSource.BLOCKS, v, t);
    }

    private void cambia() {
        setChanged();
        sendData();
    }

    // ------------------------------------------------------------------ con las manos

    private static boolean utensilio(ItemStack s) {
        return s.is(CocinaItems.SARTEN.get()) || s.is(CocinaItems.OLLA.get());
    }

    boolean interesa(ItemStack s) {
        if (s.is(CocinaItems.PLATO.get()) || fijo() == null && utensilio(s))
            return true;
        Puesto p = puesto();
        return Receta.TODAS.stream().anyMatch(r -> r.puesto().fuego() && (p == null || r.puesto() == p) && r.lleva().stream().anyMatch(i -> i.vale(s))) || Corte.de(s) != null;
    }

    void con(Player p, ItemStack mano) {
        if (utensilio(mano)) {
            if (receta != null || !dentro.isEmpty()) {
                Manos.di(p, "Saca antes lo que hay", ChatFormatting.YELLOW);
                return;
            }
            int nuevo = mano.is(CocinaItems.SARTEN.get()) ? 1 : 2, viejo = util;
            Manos.uno(p, mano);
            util = nuevo;
            if (viejo != 0)
                Manos.dar(p, utensilio(viejo));
            suena(SoundEvents.ARMOR_EQUIP_IRON.value(), 0.8f, 0.8f);
            cambia();
            return;
        }
        Puesto aqui = puesto();
        if (aqui == null) {
            Manos.di(p, "Pon antes una sartén o una olla", ChatFormatting.YELLOW);
            return;
        }
        if (receta != null) {
            sacar(p, mano);
            return;
        }
        if (mano.is(CocinaItems.PLATO.get())) {
            Manos.di(p, dentro.isEmpty() ? "Todavía no hay nada" : "Falta: " + falta(), ChatFormatting.YELLOW);
            return;
        }
        List<ItemStack> con = new ArrayList<>(dentro);
        con.add(mano.copyWithCount(1));
        if (Receta.posibles(aqui, con).isEmpty()) {
            Corte c = Corte.de(mano);
            Manos.di(p, c != null ? "Eso va cortado: pásalo antes por la encimera" : dentro.isEmpty() ? "Eso no se hace en: " + aqui.nombre.toLowerCase(Locale.ROOT) : "Eso no pega con lo que hay dentro", ChatFormatting.YELLOW);
            return;
        }
        meter(Manos.uno(p, mano));
        if (receta != null && fe() < aqui.gasto)
            Manos.di(p, "No tiene energía", ChatFormatting.RED);
    }

    /** Echa un ingrediente; si ya están todos, empieza. */
    public void meter(ItemStack s) {
        dentro.add(s);
        Puesto aqui = puesto();
        suena(aqui == Puesto.OLLA ? SoundEvents.GENERIC_SPLASH : aqui == Puesto.HORNO ? SoundEvents.WOOD_PLACE : CocinaRegistro.SON_SARTEN.get(), aqui == Puesto.OLLA ? 0.3f : 0.7f, 1.2f);
        receta = Receta.completa(aqui, dentro);
        avance = 0;
        if (receta != null)
            for (ItemStack x : dentro)
                if (x.hasCraftingRemainingItem())
                    Block.popResource(level, worldPosition.above(), x.getCraftingRemainingItem());
        cambia();
    }

    private void sacar(Player p, ItemStack mano) {
        if (quemado()) {
            tirar(p);
            return;
        }
        if (!hecho()) {
            Manos.di(p, "Todavía está crudo", ChatFormatting.YELLOW);
            return;
        }
        boolean plato = receta.plato() != null;
        if (plato && !mano.is(CocinaItems.PLATO.get())) {
            Manos.di(p, "¡Ya está! Cógelo con un plato", ChatFormatting.GREEN);
            return;
        }
        if (plato)
            Manos.uno(p, mano);
        int n = estrellas();
        Receta r = receta;
        Manos.dar(p, sacar());
        Manos.di(p, "★".repeat(n) + "☆".repeat(3 - n) + (n == 3 ? "  ¡En su punto!" : n == 2 ? "  Bien hecho" : "  Un poco pasado"), n == 3 ? ChatFormatting.GOLD : ChatFormatting.YELLOW);
        if (p instanceof ServerPlayer s) {
            if (plato)
                LogrosCocina.hecho(s, r.plato(), n);
            s.giveExperiencePoints(n);
        }
    }

    /** Lo que ha salido, y se queda vacío. */
    public ItemStack sacar() {
        ItemStack s = quemado() ? new ItemStack(CocinaItems.QUEMADO.get()) : receta.salida(estrellas());
        dentro.clear();
        receta = null;
        avance = 0;
        suena(CocinaRegistro.SON_PLATO.get(), 0.9f, 1);
        cambia();
        return s;
    }

    private void tirar(Player p) {
        Manos.dar(p, sacar());
        Manos.di(p, "Se ha quemado...", ChatFormatting.RED);
        if (p instanceof ServerPlayer s)
            LogrosCocina.dar(s, "quemado");
    }

    /** Clic con la mano vacía. */
    void vacia(Player p) {
        if (quemado())
            tirar(p);
        else if (receta != null)
            sacar(p, ItemStack.EMPTY);
        else if (!dentro.isEmpty()) {
            Manos.dar(p, dentro.remove(dentro.size() - 1));
            suena(SoundEvents.ITEM_FRAME_REMOVE_ITEM, 0.7f, 1);
            cambia();
        } else if (util != 0 && p.isShiftKeyDown()) {
            Manos.dar(p, utensilio(util));
            util = 0;
            cambia();
        } else
            Manos.di(p, puesto() == null ? "Pon encima una sartén o una olla" : "Echa los ingredientes uno a uno. Las recetas están en el Recetario", ChatFormatting.GRAY);
    }

    private static ItemStack utensilio(int util) {
        return util == 1 ? CocinaItems.SARTEN.asStack() : CocinaItems.OLLA.asStack();
    }

    void soltar() {
        if (receta == null)
            dentro.forEach(s -> Block.popResource(level, worldPosition, s));
        else if (hecho() && !quemado() && receta.plato() == null)
            Block.popResource(level, worldPosition, receta.salida(estrellas()));
        dentro.clear();
        if (util != 0)
            Block.popResource(level, worldPosition, utensilio(util));
    }

    /** Lo que falta para la receta que mejor va. */
    public String falta() {
        List<Ing> mejor = null;
        for (Receta r : puesto() == null ? List.<Receta>of() : Receta.posibles(puesto(), dentro)) {
            List<Ing> f = r.falta(dentro);
            if (mejor == null || f.size() < mejor.size())
                mejor = f;
        }
        return mejor == null ? "" : mejor.stream().map(i -> i.muestra().getHoverName().getString().toLowerCase(Locale.ROOT)).collect(Collectors.joining(", "));
    }

    // ------------------------------------------------------------------ el fuego

    @Override
    protected boolean trabajar(ServerLevel l) {
        Puesto p = puesto();
        if (receta == null || p == null || quemado() || !gastar(p.gasto))
            return false;
        if (ticks % 20 == 0)
            chef = Manos.hayChef(l, worldPosition);
        // el chef sabe cuándo hay que bajar el fuego
        if (hecho() && chef && ticks % 2 == 0)
            return true;
        avance++;
        int pasa = avance - receta.tarda();
        if (avance % 12 == 1)
            suena(p == Puesto.OLLA ? CocinaRegistro.SON_HIERVE.get() : CocinaRegistro.SON_FRIE.get(), p == Puesto.HORNO ? 0.2f : 0.5f, 0.9f + l.random.nextFloat() * 0.2f);
        if (pasa == 0) {
            suena(CocinaRegistro.SON_TIMBRE.get(), 1, 1);
            cambia();
        } else if (pasa > BIEN && pasa % 12 == 0)
            suena(SoundEvents.NOTE_BLOCK_BIT.value(), 0.6f, 1.6f);
        if (pasa > BIEN && pasa % 4 == 0)
            l.sendParticles(ParticleTypes.LARGE_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.25, worldPosition.getZ() + 0.5, 2, 0.12, 0.05, 0.12, 0.01);
        if (pasa == QUEMA) {
            suena(SoundEvents.FIRE_EXTINGUISH, 0.8f, 0.8f);
            l.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.2, worldPosition.getZ() + 0.5, 12, 0.2, 0.1, 0.2, 0.02);
            cambia();
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || !level.isClientSide || isVirtual())
            return;
        if (marcha && receta != null)
            avance++;
        com.voltaje.cocina.client.Humos.fuego(this);
    }

    // ------------------------------------------------------------------ lo demás

    @Override
    public String nombre() {
        Puesto p = fijo();
        return p == Puesto.FREIDORA ? "Freidora" : p == Puesto.HORNO ? "Horno de pizza" : "Cocina eléctrica";
    }

    @Override
    protected String estado() {
        return quemado() ? "Quemado" : hecho() ? "¡Listo!" : receta != null ? marcha ? "Cocinando" : "Sin energía" : "Apagada";
    }

    @Override
    protected void info(List<Component> t) {
        if (receta != null)
            t.add(Component.literal("    " + new ItemStack(Ing.objeto(receta.id())).getHoverName().getString() + (hecho() ? "" : ": " + Math.max(0, receta.tarda() - avance) / 20 + " s")).withStyle(ChatFormatting.GREEN));
        else if (!dentro.isEmpty())
            t.add(Component.literal("    Falta: " + falta()).withStyle(ChatFormatting.GOLD));
        else if (puesto() == null)
            t.add(Component.literal("    Pon encima una sartén o una olla").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider r, boolean cliente) {
        super.write(tag, r, cliente);
        tag.putInt("Util", util);
        tag.putInt("Avance", avance);
        tag.putString("Receta", receta == null ? "" : receta.id());
        tag.put("Dentro", EncimeraBlockEntity.guardar(dentro, r));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider r, boolean cliente) {
        super.read(tag, r, cliente);
        util = tag.getInt("Util");
        avance = tag.getInt("Avance");
        receta = Receta.de(tag.getString("Receta"));
        EncimeraBlockEntity.leer(dentro, tag.getList("Dentro", Tag.TAG_COMPOUND), r);
    }
}
