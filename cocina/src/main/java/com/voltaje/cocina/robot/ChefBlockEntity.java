package com.voltaje.cocina.robot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cocina.AparatoBlockEntity;
import com.voltaje.cocina.CocinaRegistro;
import com.voltaje.cocina.LogrosCocina;
import com.voltaje.cocina.carta.Corte;
import com.voltaje.cocina.carta.Ing;
import com.voltaje.cocina.carta.Plato;
import com.voltaje.cocina.carta.Receta;
import com.voltaje.cocina.sala.CajaBlockEntity;
import com.voltaje.cocina.sala.CajaBlockEntity.Pedido;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * El robot cocinero: dos brazos encima de una encimera. Coge los ingredientes de los cofres y las neveras de al lado (los corta y los cocina él) y
 * deja el plato en el pase. Puede hacer siempre lo mismo o lo que vayan pidiendo. Le sale todo bien hecho, pero perfecto solo te sale a ti.
 */
public class ChefBlockEntity extends AparatoBlockEntity {

    public static final int CAPACIDAD = 200_000, ENTRA = 4_000, GASTO = 120, LEJOS = 3, LEJOS_PASE = 6;
    /** Lo que hace: nada, lo que pidan, o el plato de ese número. */
    public static final int PARADO = -2, PEDIDOS = -1;

    public int modo = PARADO;
    /** El plato que tiene entre manos, o -1. */
    public int haciendo = -1;
    public int avance = 0, total = 1;
    private String falta = "";
    private ItemStack listo = ItemStack.EMPTY;

    public ChefBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState s) {
        super(t, p, s, CAPACIDAD, ENTRA);
    }

    public String falta() {
        return falta;
    }

    public ItemStack listo() {
        return listo;
    }

    @Nullable
    public Plato plato() {
        return haciendo < 0 ? null : Plato.num(haciendo);
    }

    /** Para las escenas de ayuda y las fotos. */
    public void demo(Plato p, int avance) {
        demo(true);
        haciendo = p.ordinal();
        total = 200;
        this.avance = avance;
    }

    public static final int MODO = 0;

    @Override
    public void ajustar(Player p, int campo, int valor) {
        if (campo == MODO)
            modo = Mth.clamp(valor, PARADO, Plato.TODOS.length - 1);
        falta = "";
        setChanged();
        sendData();
    }

    // ------------------------------------------------------------------ la despensa

    /** Un hueco de un cofre o de una nevera, con lo que ya se ha apartado de él. */
    private static final class Hueco {
        final IItemHandler de;
        final int num;
        int apartado = 0;

        Hueco(IItemHandler de, int num) {
            this.de = de;
            this.num = num;
        }
    }

    private List<Hueco> despensa(ServerLevel l) {
        List<Hueco> hay = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-LEJOS, -1, -LEJOS), worldPosition.offset(LEJOS, 2, LEJOS))) {
            BlockEntity b = l.getBlockEntity(p);
            if (b == null || b == this || b instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity)
                continue;
            IItemHandler h = l.getCapability(Capabilities.ItemHandler.BLOCK, p.immutable(), null);
            if (h != null)
                for (int i = 0; i < h.getSlots(); i++)
                    if (!h.getStackInSlot(i).isEmpty())
                        hay.add(new Hueco(h, i));
        }
        return hay;
    }

    /** Aparta ese ingrediente, o de lo que se saca: el tomate entero si no hay rodajas, la carne picada si no hay hamburguesas... */
    private static boolean apartar(Ing i, List<Hueco> hay, List<Hueco> usa) {
        for (Hueco h : hay) {
            ItemStack s = h.de.getStackInSlot(h.num);
            if (i.vale(s) && s.getCount() > h.apartado && !h.de.extractItem(h.num, 1, true).isEmpty()) {
                h.apartado++;
                usa.add(h);
                return true;
            }
        }
        for (Corte c : Corte.TODOS)
            if (c.sale().equals(i.id()) && apartar(c.entra(), hay, usa))
                return true;
        Receta r = Receta.de(i.id());
        if (r != null && r.plato() == null) {
            for (Ing q : r.lleva())
                if (!apartar(q, hay, usa))
                    return false;
            return true;
        }
        return false;
    }

    @Nullable
    private PaseBlockEntity pase(ServerLevel l) {
        PaseBlockEntity mejor = null;
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-LEJOS_PASE, -2, -LEJOS_PASE), worldPosition.offset(LEJOS_PASE, 2, LEJOS_PASE)))
            if (l.getBlockEntity(p) instanceof PaseBlockEntity b && (mejor == null || p.distSqr(worldPosition) < mejor.getBlockPos().distSqr(worldPosition)))
                mejor = b;
        return mejor;
    }

    /** Lo que toca hacer ahora, por orden. */
    private List<Plato> toca(ServerLevel l, @Nullable PaseBlockEntity pase) {
        if (modo >= 0)
            return List.of(Plato.num(modo));
        CajaBlockEntity c = PaseBlockEntity.caja(l, worldPosition, PaseBlockEntity.LEJOS);
        List<Plato> l2 = new ArrayList<>();
        if (c == null)
            return l2;
        for (Pedido p : c.pedidos())
            l2.add(p.plato());
        // lo que ya está hecho no hace falta repetirlo
        if (pase != null)
            for (ItemStack s : pase.platos)
                if (s.getItem() instanceof com.voltaje.cocina.carta.PlatoItem i)
                    l2.remove(i.plato);
        // ni lo que tiene entre manos otro robot cocinero
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-8, -2, -8), worldPosition.offset(8, 2, 8)))
            if (l.getBlockEntity(p) instanceof ChefBlockEntity o && o != this && o.plato() != null)
                l2.remove(o.plato());
        return l2;
    }

    private void empezar(ServerLevel l) {
        PaseBlockEntity pase = pase(l);
        String antes = falta;
        falta = "";
        if (pase == null)
            falta = "Pon un pase a menos de " + LEJOS_PASE + " bloques";
        else if (!pase.cabe())
            falta = "El pase está lleno";
        else {
            List<Plato> toca = toca(l, pase);
            for (Plato p : toca) {
                List<Hueco> hay = despensa(l), usa = new ArrayList<>();
                List<String> no = new ArrayList<>();
                for (Ing i : p.lleva)
                    if (!apartar(i, hay, usa))
                        no.add(i.muestra().getHoverName().getString().toLowerCase(Locale.ROOT));
                boolean plato = pase.limpios > 0 || apartar(new Ing("plato"), hay, usa);
                if (!plato)
                    no.add("plato");
                if (!no.isEmpty()) {
                    if (falta.isEmpty())
                        falta = p.nombre + ": falta " + String.join(", ", no);
                    continue;
                }
                falta = "";
                boolean delPase = pase.limpios > 0;
                for (Hueco h : usa) {
                    ItemStack s = h.de.extractItem(h.num, 1, false);
                    if (s.hasCraftingRemainingItem()) {
                        ItemStack queda = ItemHandlerHelper.insertItem(h.de, s.getCraftingRemainingItem(), false);
                        if (!queda.isEmpty())
                            Block.popResource(l, worldPosition.above(), queda);
                    }
                }
                if (delPase) {
                    pase.limpios--;
                    pase.cambia();
                }
                haciendo = p.ordinal();
                avance = 0;
                total = 120 + p.lleva.size() * 30 + p.tarda / 2;
                sendData();
                return;
            }
        }
        if (!antes.equals(falta))
            sendData();
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        if (!listo.isEmpty()) {
            if (ticks % 10 == 0) {
                PaseBlockEntity p = pase(l);
                if (p != null && p.dejar(listo)) {
                    listo = ItemStack.EMPTY;
                    for (ServerPlayer j : l.getPlayers(q -> q.distanceToSqr(worldPosition.getCenter()) < 400))
                        LogrosCocina.dar(j, "robot");
                    sendData();
                }
            }
            return false;
        }
        if (haciendo < 0) {
            if (modo != PARADO && ticks % 20 == 0 && fe() >= GASTO * 20)
                empezar(l);
            return false;
        }
        if (!gastar(GASTO))
            return false;
        avance++;
        Plato p = plato();
        if (avance % 9 == 0) {
            // primero corta y luego remueve
            boolean corta = avance < total * 0.45f;
            l.playSound(null, worldPosition, corta ? CocinaRegistro.SON_CORTE.get() : CocinaRegistro.SON_FRIE.get(), SoundSource.BLOCKS, corta ? 0.5f : 0.35f, 1.2f);
            if (corta)
                l.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, p.lleva.get(avance / 27 % p.lleva.size()).muestra()), worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5, 4, 0.15, 0.05, 0.15, 0.04);
        }
        if (avance % 30 == 1)
            l.playSound(null, worldPosition, CocinaRegistro.SON_SERVO.get(), SoundSource.BLOCKS, 0.4f, 0.9f + l.random.nextFloat() * 0.3f);
        if (avance >= total) {
            haciendo = -1;
            avance = 0;
            listo = p.hecho(2);
            l.playSound(null, worldPosition, CocinaRegistro.SON_TIMBRE.get(), SoundSource.BLOCKS, 0.7f, 1.3f);
            sendData();
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && level.isClientSide && marcha && haciendo >= 0 && !isVirtual())
            avance++;
    }

    public void alRomper() {
        if (!listo.isEmpty())
            Block.popResource(level, worldPosition, listo);
    }

    @Override
    public String nombre() {
        return "Robot cocinero";
    }

    @Override
    protected String estado() {
        return marcha ? "Cocinando" : modo == PARADO ? "Parado" : fe() < GASTO * 20 ? "Sin energía" : !listo.isEmpty() ? "El pase está lleno" : falta.isEmpty() ? "Esperando pedidos" : "Le falta algo";
    }

    @Override
    protected void info(List<Component> t) {
        if (haciendo >= 0)
            t.add(Component.literal("    " + plato().nombre + ": " + Math.min(99, avance * 100 / total) + " %").withStyle(ChatFormatting.GREEN));
        else if (!falta.isEmpty())
            t.add(Component.literal("    " + falta).withStyle(ChatFormatting.GOLD));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider r, boolean cliente) {
        super.write(tag, r, cliente);
        tag.putIntArray("Chef", new int[] { modo, haciendo, avance, total });
        tag.putString("Falta", falta);
        tag.put("Listo", listo.saveOptional(r));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider r, boolean cliente) {
        super.read(tag, r, cliente);
        int[] c = tag.getIntArray("Chef");
        if (c.length == 4) {
            modo = Mth.clamp(c[0], PARADO, Plato.TODOS.length - 1);
            haciendo = Mth.clamp(c[1], -1, Plato.TODOS.length - 1);
            avance = c[2];
            total = Math.max(1, c[3]);
        }
        falta = tag.getString("Falta");
        listo = ItemStack.parseOptional(r, tag.getCompound("Listo"));
    }
}
