package com.voltaje.yunque;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Yunque eléctrico: pone los encantamientos de un libro en una herramienta, arma, armadura u otro libro, como un yunque
 * pero sin gastar experiencia y sin el "¡Demasiado caro!". Dos niveles iguales suben uno (hasta el máximo), y los
 * encantamientos que no casan (o que no valen para ese objeto) se quedan sin poner.
 * Huecos: 0 el objeto, 1 el libro encantado, 2 el resultado.
 */
public class YunqueBlockEntity extends MaquinaGranja {

    private int progreso = 0;
    /** Lo que se ve en las gafas: 0 nada, 1 trabajando, 2 no se puede poner nada de ese libro. */
    private int estado = 0;

    public YunqueBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 100_000, 2, 1);
    }

    @Override
    protected boolean valeParaHueco(int slot, ItemStack stack) {
        if (slot == 1)
            return stack.is(Items.ENCHANTED_BOOK);
        return !stack.is(Items.BOOK) && (stack.is(Items.ENCHANTED_BOOK) || stack.isEnchantable() || stack.isEnchanted()
                || stack.getMaxStackSize() == 1);
    }

    @Override
    protected int limiteHueco(int slot) {
        return 1;
    }

    /** El objeto con los encantamientos del libro puestos, o vacío si no se puede poner ninguno. */
    public static ItemStack combinar(ItemStack obj, ItemStack libro) {
        if (obj.isEmpty() || !libro.is(Items.ENCHANTED_BOOK))
            return ItemStack.EMPTY;
        boolean esLibro = obj.is(Items.ENCHANTED_BOOK);
        ItemEnchantments.Mutable m = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(obj));
        boolean cambia = false;
        for (Object2IntMap.Entry<Holder<Enchantment>> e : EnchantmentHelper.getEnchantmentsForCrafting(libro).entrySet()) {
            Holder<Enchantment> h = e.getKey();
            int nivel = e.getIntValue();
            if (!esLibro && !h.value().canEnchant(obj))
                continue;
            boolean casa = true;
            for (Holder<Enchantment> otro : m.keySet())
                if (!otro.equals(h) && !Enchantment.areCompatible(otro, h)) {
                    casa = false;
                    break;
                }
            if (!casa)
                continue;
            int ahora = m.getLevel(h);
            int nuevo = ahora == nivel ? Math.min(nivel + 1, h.value().getMaxLevel()) : Math.max(ahora, nivel);
            if (nuevo != ahora) {
                m.set(h, nuevo);
                cambia = true;
            }
        }
        if (!cambia)
            return ItemStack.EMPTY;
        ItemStack r = obj.copy();
        EnchantmentHelper.setEnchantments(r, m.toImmutable());
        r.set(DataComponents.REPAIR_COST, 0);
        return r;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        trabajando = false;
        ItemStack obj = items.getStackInSlot(0), libro = items.getStackInSlot(1);
        if (obj.isEmpty() || libro.isEmpty() || !items.getStackInSlot(2).isEmpty()) {
            progreso = 0;
            estado = 0;
            return;
        }
        ItemStack r = combinar(obj, libro);
        if (r.isEmpty()) {
            progreso = 0;
            estado = 2;
            return;
        }
        estado = 1;
        if (!gastar(VoltajeConfig.get(VoltajeConfig.YUNQUE_FE)))
            return;
        trabajando = true;
        if (level.getGameTime() % 5 == 0)
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05,
                    worldPosition.getZ() + 0.5, 4, 0.25, 0.05, 0.25, 0.05);
        if (level.getGameTime() % 15 == 0)
            level.playSound(null, worldPosition, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.15f, 1.6f);
        if (++progreso < VoltajeConfig.get(VoltajeConfig.YUNQUE_TICKS))
            return;
        progreso = 0;
        items.setStackInSlot(2, r);
        items.setStackInSlot(0, ItemStack.EMPTY);
        items.setStackInSlot(1, ItemStack.EMPTY);
        setChanged();
        level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.6f, 1.2f);
        level.playSound(null, worldPosition, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.6f, 1.2f);
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return VoltajeConfig.get(VoltajeConfig.YUNQUE_TICKS);
    }

    @Override
    protected String nombre() {
        return "Yunque eléctrico";
    }

    @Override
    protected void info(List<Component> tooltip) {
        if (estado == 1)
            tooltip.add(Component.literal("    Poniendo el libro...").withStyle(ChatFormatting.LIGHT_PURPLE));
        else if (estado == 2)
            tooltip.add(Component.literal("    Ese libro no se puede poner en ese objeto").withStyle(ChatFormatting.RED));
        else
            tooltip.add(Component.literal("    Pon un objeto y un libro encantado").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Progreso", progreso);
        if (clientPacket)
            tag.putInt("Estado", estado);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        progreso = tag.getInt("Progreso");
        if (clientPacket)
            estado = tag.getInt("Estado");
    }
}
