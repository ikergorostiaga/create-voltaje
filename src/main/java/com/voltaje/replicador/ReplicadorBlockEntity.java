package com.voltaje.replicador;

import java.util.List;

import com.voltaje.Voltaje;
import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.item.MejoraItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Replicador: copia el objeto que tenga en su hueco de muestra (que no se gasta) a cambio de muchísima energía.
 * Cuanto más raro el objeto, más cuesta. Copia solo el objeto "limpio" (sin encantamientos ni contenido).
 */
public class ReplicadorBlockEntity extends MaquinaGranja {

    public static final TagKey<Item> NO_REPLICABLE = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "no_replicable"));

    private long pagado = 0;
    private Item copiando = null;

    public ReplicadorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 1_000_000, 1, 1);
    }

    /** FE que cuesta una copia de ese objeto. */
    public static long coste(ItemStack s) {
        long base = VoltajeConfig.get(VoltajeConfig.REPLICADOR_FE_BASE);
        int mult = switch (s.getRarity()) {
            case COMMON -> 1;
            case UNCOMMON -> 4;
            case RARE -> 10;
            case EPIC -> 40;
        };
        return base * mult;
    }

    private long costeReal(ItemStack s) {
        return conEficiencia((int) Math.min(Integer.MAX_VALUE, coste(s)));
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return !stack.is(NO_REPLICABLE);
    }

    @Override
    protected int limiteHueco(int slot) {
        return slot == 0 ? 1 : 64;
    }

    @Override
    protected String nombre() {
        return "Replicador";
    }

    @Override
    public boolean aceptaMejora(MejoraItem.Tipo tipo) {
        return tipo != MejoraItem.Tipo.AREA;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        ItemStack muestra = items.getStackInSlot(0);
        ItemStack salida = items.getStackInSlot(1);
        if (muestra.isEmpty() || muestra.is(NO_REPLICABLE)) {
            trabajando = false;
            pagado = 0;
            copiando = null;
            return;
        }
        if (copiando != muestra.getItem()) {
            copiando = muestra.getItem();
            pagado = 0;
        }
        boolean cabe = salida.isEmpty() || (salida.is(copiando) && salida.getCount() < salida.getMaxStackSize()
                && ItemStack.isSameItemSameComponents(salida, new ItemStack(copiando)));
        long coste = costeReal(muestra);
        if (!cabe) {
            trabajando = false;
            return;
        }
        int quiere = (int) Math.min(coste - pagado, VoltajeConfig.get(VoltajeConfig.REPLICADOR_FE_PER_TICK));
        int hay = Math.min(quiere, energy.getEnergyStored());
        trabajando = hay > 0;
        if (hay <= 0)
            return;
        energy.consume(hay);
        pagado += hay;
        setChanged();
        if (level.random.nextInt(6) == 0)
            level.sendParticles(ParticleTypes.PORTAL, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                    worldPosition.getZ() + 0.5, 3, 0.25, 0.2, 0.25, 0.3);
        if (pagado < coste)
            return;
        pagado = 0;
        if (salida.isEmpty())
            items.setStackInSlot(1, new ItemStack(copiando));
        else
            salida.grow(1);
        level.playSound(null, worldPosition, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.4f, 1.6f);
        level.sendParticles(ParticleTypes.END_ROD, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1,
                worldPosition.getZ() + 0.5, 12, 0.2, 0.2, 0.2, 0.05);
    }

    @Override
    public int getProgresoGui() {
        ItemStack m = items.getStackInSlot(0);
        if (m.isEmpty())
            return 0;
        return (int) Math.min(1000, pagado * 1000 / Math.max(1, costeReal(m)));
    }

    @Override
    public int getProgresoMaxGui() {
        return 1000;
    }

    @Override
    protected void info(List<Component> tooltip) {
        ItemStack m = items.getStackInSlot(0);
        if (m.isEmpty()) {
            tooltip.add(Component.literal("    Pon un objeto en el hueco de muestra").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        if (m.is(NO_REPLICABLE)) {
            tooltip.add(Component.literal("    Ese objeto no se puede copiar").withStyle(ChatFormatting.RED));
            return;
        }
        long c = costeReal(m);
        tooltip.add(Component.literal("    Copiando: ").append(m.getHoverName()).withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.literal("    Progreso: " + pagado * 100 / Math.max(1, c) + "% de " + c + " FE").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Pagado", pagado);
        if (clientPacket)
            tag.put("Muestra", items.getStackInSlot(0).saveOptional(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        pagado = tag.getLong("Pagado");
        if (clientPacket)
            items.setStackInSlot(0, ItemStack.parseOptional(registries, tag.getCompound("Muestra")));
        else {
            ItemStack m = items.getStackInSlot(0);
            copiando = m.isEmpty() ? null : m.getItem();
        }
    }
}
