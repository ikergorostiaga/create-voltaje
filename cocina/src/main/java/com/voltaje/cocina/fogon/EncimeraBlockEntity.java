package com.voltaje.cocina.fogon;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.cocina.CocinaItems;
import com.voltaje.cocina.CocinaRegistro;
import com.voltaje.cocina.LogrosCocina;
import com.voltaje.cocina.carta.Corte;
import com.voltaje.cocina.carta.Ing;
import com.voltaje.cocina.carta.PlatoItem;
import com.voltaje.cocina.carta.Puesto;
import com.voltaje.cocina.carta.Receta;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Lo que hay encima de la tabla: algo que se está cortando, o los ingredientes de un plato que se está montando. */
public class EncimeraBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CABEN = 5;

    public final List<ItemStack> encima = new ArrayList<>();
    public int golpes = 0;
    /** El tick del último golpe, para que la tabla salte (solo en el cliente). */
    public long ultimo = -100;

    public EncimeraBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState s) {
        super(t, p, s);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> b) {
    }

    /** Lo que hay que cortar, si solo hay eso. */
    @Nullable
    public Corte corte() {
        return encima.size() == 1 ? Corte.de(encima.get(0)) : null;
    }

    @Nullable
    public Receta receta() {
        return Receta.completa(Puesto.ENCIMERA, encima);
    }

    boolean interesa(ItemStack s) {
        return s.is(CocinaItems.CUCHILLO.get()) || s.is(CocinaItems.PLATO.get()) || Corte.de(s) != null || cabe(s) || Receta.TODAS.stream().anyMatch(r -> r.puesto() == Puesto.ENCIMERA && r.lleva().stream().anyMatch(i -> i.vale(s)));
    }

    private boolean cabe(ItemStack s) {
        List<ItemStack> con = new ArrayList<>(encima);
        con.add(s);
        return con.size() <= CABEN && !Receta.posibles(Puesto.ENCIMERA, con).isEmpty();
    }

    private void suena(net.minecraft.sounds.SoundEvent e, float v, float t) {
        level.playSound(null, worldPosition, e, SoundSource.BLOCKS, v, t);
    }

    /** Clic con algo en la mano. */
    void con(Player p, ItemStack mano) {
        if (mano.is(CocinaItems.CUCHILLO.get())) {
            cortar(p, mano);
            return;
        }
        if (mano.is(CocinaItems.PLATO.get())) {
            emplatar(p, mano);
            return;
        }
        if (encima.isEmpty() ? cabe(mano) || Corte.de(mano) != null : cabe(mano)) {
            encima.add(Manos.uno(p, mano));
            golpes = 0;
            suena(SoundEvents.ITEM_FRAME_ADD_ITEM, 0.7f, 1.1f);
            if (receta() != null)
                Manos.di(p, "Ya está todo: cógelo con un plato", ChatFormatting.GREEN);
            cambia();
        } else if (corte() != null)
            Manos.di(p, "Primero corta lo que hay, con el cuchillo", ChatFormatting.YELLOW);
        else if (Corte.de(mano) != null)
            Manos.di(p, "Eso va cortado: córtalo en una tabla vacía", ChatFormatting.YELLOW);
        else
            Manos.di(p, "Eso no pega con lo que hay puesto", ChatFormatting.YELLOW);
    }

    private void cortar(Player p, ItemStack cuchillo) {
        Corte c = corte();
        if (c == null) {
            Manos.di(p, encima.isEmpty() ? "Pon algo encima de la tabla" : "Eso no se corta", ChatFormatting.YELLOW);
            return;
        }
        if (golpe(c)) {
            Manos.dar(p, c.salida());
            cuchillo.hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
            if (p instanceof ServerPlayer s)
                LogrosCocina.dar(s, "corte");
        }
    }

    /** Un golpe de cuchillo. Dice si ya está cortado, y entonces deja la tabla vacía. */
    public boolean golpe(Corte c) {
        if (level instanceof ServerLevel l)
            l.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, encima.get(0)), worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5, 6, 0.15, 0.05, 0.15, 0.05);
        suena(CocinaRegistro.SON_CORTE.get(), 0.9f, 0.9f + level.random.nextFloat() * 0.25f);
        golpes++;
        boolean ya = golpes >= c.golpes();
        if (ya) {
            encima.clear();
            golpes = 0;
        }
        cambia();
        return ya;
    }

    private void emplatar(Player p, ItemStack platos) {
        Receta r = receta();
        if (r == null) {
            Manos.di(p, encima.isEmpty() ? "Aquí se montan los platos fríos: pon los ingredientes uno a uno" : corte() != null && Receta.posibles(Puesto.ENCIMERA, encima).isEmpty() ? "Primero corta lo que hay, con el cuchillo" : "Falta: " + falta(),
                    ChatFormatting.YELLOW);
            return;
        }
        Manos.uno(p, platos);
        ItemStack s = r.salida(estrellas());
        encima.clear();
        suena(CocinaRegistro.SON_PLATO.get(), 0.9f, 1.1f);
        Manos.dar(p, s);
        if (p instanceof ServerPlayer j && r.plato() != null)
            LogrosCocina.hecho(j, r.plato(), PlatoItem.estrellas(s));
        cambia();
    }

    /** El plato sale tan bueno como lo peor que lleve dentro. */
    public int estrellas() {
        int n = 3;
        for (ItemStack s : encima)
            if (s.has(CocinaRegistro.ESTRELLAS.get()))
                n = Math.min(n, PlatoItem.estrellas(s));
        return n;
    }

    /** Lo que falta para el plato que mejor va. */
    public String falta() {
        List<Ing> mejor = null;
        for (Receta r : Receta.posibles(Puesto.ENCIMERA, encima)) {
            List<Ing> f = r.falta(encima);
            if (mejor == null || f.size() < mejor.size())
                mejor = f;
        }
        return mejor == null ? "" : mejor.stream().map(i -> i.muestra().getHoverName().getString().toLowerCase(java.util.Locale.ROOT)).collect(Collectors.joining(", "));
    }

    /** Clic con la mano vacía: se recoge lo último que se puso. */
    void quitar(Player p) {
        if (encima.isEmpty())
            return;
        Manos.dar(p, encima.remove(encima.size() - 1));
        golpes = 0;
        suena(SoundEvents.ITEM_FRAME_REMOVE_ITEM, 0.7f, 1);
        cambia();
    }

    void soltar() {
        encima.forEach(s -> Block.popResource(level, worldPosition, s));
        encima.clear();
    }

    public void cambia() {
        setChanged();
        sendData();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> t, boolean agachado) {
        if (encima.isEmpty())
            return false;
        Corte c = corte();
        Receta r = receta();
        t.add(Component.literal("    Encimera").withStyle(ChatFormatting.WHITE));
        if (r != null)
            t.add(Component.literal("    " + new ItemStack(Ing.objeto(r.id())).getHoverName().getString() + ": cógelo con un plato").withStyle(ChatFormatting.GREEN));
        else if (c != null)
            t.add(Component.literal("    Dale con el cuchillo: " + golpes + " / " + c.golpes()).withStyle(ChatFormatting.AQUA));
        else
            t.add(Component.literal("    Falta: " + falta()).withStyle(ChatFormatting.GOLD));
        return true;
    }

    static ListTag guardar(List<ItemStack> l, HolderLookup.Provider r) {
        ListTag t = new ListTag();
        for (ItemStack s : l)
            if (!s.isEmpty())
                t.add(s.save(r));
        return t;
    }

    static void leer(List<ItemStack> l, ListTag t, HolderLookup.Provider r) {
        l.clear();
        for (Tag x : t)
            ItemStack.parse(r, x).ifPresent(l::add);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider r, boolean cliente) {
        super.write(tag, r, cliente);
        tag.put("Encima", guardar(encima, r));
        tag.putInt("Golpes", golpes);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider r, boolean cliente) {
        super.read(tag, r, cliente);
        leer(encima, tag.getList("Encima", Tag.TAG_COMPOUND), r);
        int antes = golpes;
        golpes = tag.getInt("Golpes");
        if (cliente && golpes > antes && level != null)
            ultimo = level.getGameTime();
    }
}
