package com.voltaje.desencantador;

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
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Desencantador: pasa los encantamientos de una herramienta, arma o armadura a libros, uno por libro y sin perder
 * niveles. También separa los libros que tienen varios encantamientos. Cuando el objeto se queda sin encantamientos
 * (o el libro con uno solo) pasa a su hueco de salida.
 * Huecos: 0 el objeto, 1 libros normales, 2-5 libros encantados que salen, 6 el objeto ya limpio.
 */
public class DesencantadorBlockEntity extends MaquinaGranja {

    private int progreso = 0;
    /** Lo que se ve en las gafas (en el juego del jugador no se ven los huecos). */
    private ItemStack objCliente = ItemStack.EMPTY;
    private boolean sinLibros = false;

    public DesencantadorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 100_000, 2, 5);
    }

    private static ItemEnchantments encantamientos(ItemStack s) {
        return EnchantmentHelper.getEnchantmentsForCrafting(s);
    }

    @Override
    protected boolean valeParaHueco(int slot, ItemStack stack) {
        if (slot == 0)
            return !encantamientos(stack).isEmpty();
        return stack.is(Items.BOOK);
    }

    @Override
    protected int limiteHueco(int slot) {
        return slot == 0 || slot == 6 ? 1 : 64;
    }

    private boolean hayHuecoLibro() {
        for (int i = 2; i <= 5; i++)
            if (items.getStackInSlot(i).isEmpty())
                return true;
        return false;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        ItemStack obj = items.getStackInSlot(0);
        trabajando = false;
        if (obj.isEmpty()) {
            progreso = 0;
            return;
        }
        ItemEnchantments en = encantamientos(obj);
        boolean libro = obj.is(Items.ENCHANTED_BOOK);
        if (en.isEmpty() || (libro && en.size() == 1)) {
            // Ya no hay nada que sacar: al hueco de salida
            progreso = 0;
            if (items.getStackInSlot(6).isEmpty()) {
                items.setStackInSlot(6, obj.copy());
                items.setStackInSlot(0, ItemStack.EMPTY);
            }
            return;
        }
        if (items.getStackInSlot(1).isEmpty() || !hayHuecoLibro())
            return;
        if (!gastar(VoltajeConfig.get(VoltajeConfig.DESENCANTADOR_FE)))
            return;
        trabajando = true;
        if (level.getGameTime() % 4 == 0)
            level.sendParticles(ParticleTypes.ENCHANT, worldPosition.getX() + 0.5, worldPosition.getY() + 1.3, worldPosition.getZ() + 0.5,
                    3, 0.3, 0.2, 0.3, 0.6);
        if (++progreso < VoltajeConfig.get(VoltajeConfig.DESENCANTADOR_TICKS))
            return;
        progreso = 0;

        Object2IntMap.Entry<Holder<Enchantment>> primero = en.entrySet().iterator().next();
        Holder<Enchantment> h = primero.getKey();
        ItemStack nuevo = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(h, primero.getIntValue()));
        ItemStack resto = nuevo;
        for (int i = 2; i <= 5 && !resto.isEmpty(); i++)
            resto = items.insertItem(i, resto, false);
        if (!resto.isEmpty())
            return;
        items.extractItem(1, 1, false);
        ItemStack copia = obj.copy();
        EnchantmentHelper.updateEnchantments(copia, m -> m.removeIf(x -> x.equals(h)));
        copia.set(DataComponents.REPAIR_COST, 0);
        items.setStackInSlot(0, copia);
        setChanged();
        level.playSound(null, worldPosition, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.6f, 1.3f);
        level.playSound(null, worldPosition, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.3f, 1.4f);
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return VoltajeConfig.get(VoltajeConfig.DESENCANTADOR_TICKS);
    }

    @Override
    protected String nombre() {
        return "Desencantador";
    }

    @Override
    protected void info(List<Component> tooltip) {
        ItemStack obj = objCliente;
        if (!obj.isEmpty())
            tooltip.add(Component.literal("    Sacando de: ").append(obj.getHoverName())
                    .append(" (" + encantamientos(obj).size() + " encantamientos)").withStyle(ChatFormatting.LIGHT_PURPLE));
        else if (sinLibros)
            tooltip.add(Component.literal("    Necesita libros").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Progreso", progreso);
        if (clientPacket) {
            tag.put("Obj", items.getStackInSlot(0).saveOptional(registries));
            tag.putBoolean("SinLibros", items.getStackInSlot(1).isEmpty());
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        progreso = tag.getInt("Progreso");
        if (clientPacket) {
            objCliente = ItemStack.parseOptional(registries, tag.getCompound("Obj"));
            sinLibros = tag.getBoolean("SinLibros");
        }
    }
}
