package com.voltaje.comerciante;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeConfig;
import com.voltaje.clonadora.JaulaItem;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Comerciante automático: con un aldeano atrapado en una jaula (hueco de arriba), hace solo el trato que elijas en
 * su pantalla, una y otra vez, con lo que le metas en los huecos de pago (a mano, con tolvas o con tubos). Lo que
 * compra sale por los huecos de la derecha y de ahí al cofre de al lado. Sirve también el comerciante errante.
 * Huecos: 0 la jaula, 1-6 el pago, 7-12 lo comprado.
 */
public class ComercianteBlockEntity extends MaquinaGranja {

    @Nullable
    private MerchantOffers ofertas;
    private int elegido = 0;
    private int progreso = 0;
    private boolean recargar = true;
    /** Para la pantalla y las gafas: la clave de traducción del oficio y el nivel del aldeano. */
    private String oficio = "";
    private int nivelAldeano = 0;

    public ComercianteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 50_000, 7, 6);
    }

    public static boolean esComerciante(ItemStack s) {
        if (!(s.getItem() instanceof JaulaItem))
            return false;
        EntityType<?> t = JaulaItem.bicho(s);
        return t == EntityType.VILLAGER || t == EntityType.WANDERING_TRADER;
    }

    @Override
    protected boolean valeParaHueco(int slot, ItemStack stack) {
        return slot == 0 ? esComerciante(stack) : !(stack.getItem() instanceof JaulaItem);
    }

    @Override
    protected boolean exteriorPuedeMeter(int slot) {
        return slot >= 1 && slot < entradas;
    }

    @Override
    protected int limiteHueco(int slot) {
        return slot == 0 ? 1 : 64;
    }

    @Override
    protected void alCambiarHueco(int slot) {
        if (slot == 0)
            recargar = true;
    }

    /** Lee el aldeano de la jaula y sus tratos. Si no tenía tratos todavía, se los inventa y los guarda en la jaula. */
    private void cargarAldeano(ServerLevel level) {
        ofertas = null;
        oficio = "";
        nivelAldeano = 0;
        ItemStack jaula = items.getStackInSlot(0);
        if (!esComerciante(jaula))
            return;
        EntityType<?> tipo = JaulaItem.bicho(jaula);
        Entity e = tipo.create(level);
        if (!(e instanceof AbstractVillager av))
            return;
        CompoundTag datos = JaulaItem.datos(jaula);
        if (!datos.isEmpty())
            e.load(datos);
        boolean nuevos = !datos.contains("Offers");
        MerchantOffers o = av.getOffers();
        ofertas = o.copy();
        if (av instanceof Villager v) {
            ResourceLocation id = BuiltInRegistries.VILLAGER_PROFESSION.getKey(v.getVillagerData().getProfession());
            oficio = "minecraft".equals(id.getNamespace()) ? "entity.minecraft.villager." + id.getPath()
                    : "entity." + id.getNamespace() + ".villager." + id.getPath();
            nivelAldeano = v.getVillagerData().getLevel();
        } else {
            oficio = tipo.getDescriptionId();
        }
        if (nuevos && !o.isEmpty()) {
            CompoundTag guardar = new CompoundTag();
            e.saveWithoutId(guardar);
            for (String k : new String[] { "Pos", "Motion", "Rotation", "UUID", "Brain" })
                guardar.remove(k);
            JaulaItem.ponerDatos(jaula, guardar);
        }
        e.discard();
        elegido = ofertas.isEmpty() ? 0 : Math.floorMod(elegido, ofertas.size());
        setChanged();
        sendData();
    }

    @Nullable
    public MerchantOffers ofertas() {
        return ofertas;
    }

    public int elegido() {
        return elegido;
    }

    public Component nombreAldeano() {
        if (oficio.isEmpty())
            return Component.literal("Sin aldeano");
        Component c = Component.translatable(oficio);
        return nivelAldeano > 0 ? c.copy().append(" (nivel " + nivelAldeano + ")") : c;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (recargar) {
            recargar = false;
            cargarAldeano(level);
        }
        trabajando = false;
        if (ofertas == null || ofertas.isEmpty()) {
            progreso = 0;
            return;
        }
        elegido = Math.floorMod(elegido, ofertas.size());
        MerchantOffer of = ofertas.get(elegido);
        int necesitaA = of.getCostA().getCount();
        ItemStack costeB = of.getCostB();
        if (contar(of.getItemCostA()) < necesitaA
                || (!costeB.isEmpty() && of.getItemCostB().map(c -> contar(c) < costeB.getCount()).orElse(false))) {
            progreso = 0;
            return;
        }
        ItemStack sale = of.assemble();
        if (sale.isEmpty() || !cabe(sale))
            return;
        if (!gastar(VoltajeConfig.get(VoltajeConfig.COMERCIANTE_FE)))
            return;
        trabajando = true;
        if (++progreso < VoltajeConfig.get(VoltajeConfig.COMERCIANTE_TICKS))
            return;
        progreso = 0;
        quitar(of.getItemCostA(), necesitaA);
        if (!costeB.isEmpty())
            of.getItemCostB().ifPresent(c -> quitar(c, costeB.getCount()));
        guardar(sale);
        level.playSound(null, worldPosition, tipoSonido(), SoundSource.BLOCKS, 0.5f, 1f);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5,
                5, 0.3, 0.2, 0.3, 0);
    }

    private net.minecraft.sounds.SoundEvent tipoSonido() {
        return EntityType.WANDERING_TRADER.getDescriptionId().equals(oficio) ? SoundEvents.WANDERING_TRADER_YES : SoundEvents.VILLAGER_YES;
    }

    private int contar(ItemCost coste) {
        int n = 0;
        for (int i = 1; i < entradas; i++) {
            ItemStack s = items.getStackInSlot(i);
            if (!s.isEmpty() && coste.test(s))
                n += s.getCount();
        }
        return n;
    }

    private void quitar(ItemCost coste, int n) {
        for (int i = 1; i < entradas && n > 0; i++) {
            ItemStack s = items.getStackInSlot(i);
            if (!s.isEmpty() && coste.test(s))
                n -= items.extractItem(i, n, false).getCount();
        }
    }

    /** Si lo comprado cabe en las salidas. */
    private boolean cabe(ItemStack stack) {
        ItemStack resto = stack.copy();
        for (int i = entradas; i < entradas + salidas && !resto.isEmpty(); i++)
            resto = items.insertItem(i, resto, true);
        return resto.isEmpty();
    }

    /** Botones: 0 trato anterior, 1 trato siguiente. */
    @Override
    public void botonGui(Player player, int id) {
        if (ofertas == null || ofertas.isEmpty())
            return;
        elegido = Math.floorMod(elegido + (id == 0 ? -1 : 1), ofertas.size());
        progreso = 0;
        setChanged();
        sendData();
    }

    @Override
    public int getExtraGui(int i) {
        return i == 0 ? elegido : ofertas == null ? 0 : ofertas.size();
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return VoltajeConfig.get(VoltajeConfig.COMERCIANTE_TICKS);
    }

    @Override
    protected String nombre() {
        return "Comerciante automático";
    }

    @Override
    protected void info(List<Component> tooltip) {
        if (ofertas == null) {
            tooltip.add(Component.literal("    Pon un aldeano en una jaula").withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltip.add(Component.literal("    ").append(nombreAldeano()).withStyle(ChatFormatting.GREEN));
        if (ofertas.isEmpty())
            tooltip.add(Component.literal("    Este aldeano no tiene tratos (¿tiene oficio?)").withStyle(ChatFormatting.RED));
        else {
            MerchantOffer of = ofertas.get(Math.floorMod(elegido, ofertas.size()));
            ItemStack b = of.getCostB();
            Component c = Component.literal("    " + of.getCostA().getCount() + " ").append(of.getCostA().getHoverName());
            if (!b.isEmpty())
                c = c.copy().append(" + " + b.getCount() + " ").append(b.getHoverName());
            tooltip.add(c.copy().append(" → " + of.getResult().getCount() + " ").append(of.getResult().getHoverName())
                    .withStyle(ChatFormatting.AQUA));
        }
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Elegido", elegido);
        tag.putInt("Progreso", progreso);
        if (clientPacket) {
            tag.putString("Oficio", oficio);
            tag.putInt("NivelAldeano", nivelAldeano);
            if (ofertas != null)
                MerchantOffers.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), ofertas).result()
                        .ifPresent(t -> tag.put("Ofertas", t));
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        elegido = tag.getInt("Elegido");
        progreso = tag.getInt("Progreso");
        if (clientPacket) {
            oficio = tag.getString("Oficio");
            nivelAldeano = tag.getInt("NivelAldeano");
            ofertas = tag.contains("Ofertas")
                    ? MerchantOffers.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get("Ofertas")).result().orElse(null)
                    : null;
        } else
            recargar = true;
    }
}
