package com.voltaje.almacen;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Almacén eléctrico: guarda muchos objetos de muchos tipos. Los tubos, tolvas y embudos meten y sacan
 * como en un cofre, y su pantalla deja buscar y sacar lo que quieras. Necesita energía para funcionar.
 * Al romperlo se guarda todo dentro del objeto.
 */
public class AlmacenBlockEntity extends MaquinaGranja {

    /** Un tipo de objeto guardado y cuántos hay. */
    public static final class Hueco {
        public final ItemStack tipo;
        public int cantidad;

        Hueco(ItemStack tipo, int cantidad) {
            this.tipo = tipo.copyWithCount(1);
            this.cantidad = cantidad;
        }
    }

    private final List<Hueco> contenido = new ArrayList<>();

    private final IItemHandler vista = new IItemHandler() {
        public int getSlots() {
            return contenido.size() + 1;
        }

        public ItemStack getStackInSlot(int slot) {
            if (slot >= contenido.size())
                return ItemStack.EMPTY;
            Hueco h = contenido.get(slot);
            return h.tipo.copyWithCount(Math.min(h.cantidad, h.tipo.getMaxStackSize()));
        }

        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return encendido() ? meter(stack, simulate) : stack;
        }

        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (!encendido() || slot >= contenido.size())
                return ItemStack.EMPTY;
            return sacar(contenido.get(slot).tipo, amount, simulate);
        }

        public int getSlotLimit(int slot) {
            return porTipo();
        }

        public boolean isItemValid(int slot, ItemStack stack) {
            return true;
        }
    };

    public AlmacenBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 20_000, 0, 0);
    }

    public static int porTipo() {
        return VoltajeConfig.get(VoltajeConfig.ALMACEN_POR_TIPO);
    }

    public static int tipos() {
        return VoltajeConfig.get(VoltajeConfig.ALMACEN_TIPOS);
    }

    public List<Hueco> contenido() {
        return contenido;
    }

    public boolean encendido() {
        return energy.getEnergyStored() >= Math.max(1, VoltajeConfig.get(VoltajeConfig.ALMACEN_FE_PER_TICK));
    }

    @Override
    public IItemHandler getItemHandler() {
        return vista;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        int fe = VoltajeConfig.get(VoltajeConfig.ALMACEN_FE_PER_TICK);
        trabajando = gastar(fe) || fe <= 0;
    }

    private Hueco buscar(ItemStack stack) {
        for (Hueco h : contenido)
            if (ItemStack.isSameItemSameComponents(h.tipo, stack))
                return h;
        return null;
    }

    /** Mete lo que quepa y devuelve lo que sobra. */
    public ItemStack meter(ItemStack stack, boolean simulate) {
        if (stack.isEmpty())
            return ItemStack.EMPTY;
        Hueco h = buscar(stack);
        if (h == null) {
            if (contenido.size() >= tipos())
                return stack;
            int n = Math.min(stack.getCount(), porTipo());
            if (!simulate) {
                contenido.add(new Hueco(stack, n));
                cambio();
            }
            return stack.copyWithCount(stack.getCount() - n);
        }
        int n = Math.min(stack.getCount(), porTipo() - h.cantidad);
        if (n <= 0)
            return stack;
        if (!simulate) {
            h.cantidad += n;
            cambio();
        }
        return stack.copyWithCount(stack.getCount() - n);
    }

    /** Saca hasta {@code max} objetos de ese tipo. */
    public ItemStack sacar(ItemStack tipo, int max, boolean simulate) {
        Hueco h = buscar(tipo);
        if (h == null || max <= 0)
            return ItemStack.EMPTY;
        int n = Math.min(max, Math.min(h.cantidad, h.tipo.getMaxStackSize()));
        ItemStack out = h.tipo.copyWithCount(n);
        if (!simulate) {
            h.cantidad -= n;
            if (h.cantidad <= 0)
                contenido.remove(h);
            cambio();
        }
        return out;
    }

    private void cambio() {
        setChanged();
    }

    public int total() {
        int t = 0;
        for (Hueco h : contenido)
            t += h.cantidad;
        return t;
    }

    @Override
    public void soltarContenido() {
        // No se tira nada: todo se queda guardado en el objeto (ver collectImplicitComponents)
    }

    @Override
    protected String nombre() {
        return "Almacén eléctrico";
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Objetos: " + total() + " (" + contenido.size() + " / " + tipos() + " tipos)")
                .withStyle(ChatFormatting.GRAY));
    }

    private ListTag guardarLista(HolderLookup.Provider registries) {
        ListTag lista = new ListTag();
        for (Hueco h : contenido) {
            CompoundTag t = new CompoundTag();
            t.put("Item", h.tipo.save(registries));
            t.putInt("N", h.cantidad);
            lista.add(t);
        }
        return lista;
    }

    private void leerLista(ListTag lista, HolderLookup.Provider registries) {
        contenido.clear();
        for (int i = 0; i < lista.size(); i++) {
            CompoundTag t = lista.getCompound(i);
            ItemStack s = ItemStack.parseOptional(registries, t.getCompound("Item"));
            if (!s.isEmpty() && t.getInt("N") > 0)
                contenido.add(new Hueco(s, t.getInt("N")));
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Almacen", guardarLista(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Almacen", Tag.TAG_LIST))
            leerLista(tag.getList("Almacen", Tag.TAG_COMPOUND), registries);
    }

    /** Al romperlo, todo lo guardado se va con el objeto (ver la loot table). */
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (level == null || contenido.isEmpty())
            return;
        CompoundTag tag = new CompoundTag();
        tag.put("Almacen", guardarLista(level.registryAccess()));
        tag.putInt("Energy", energy.getEnergyStored());
        BlockEntity.addEntityType(tag, getType());
        components.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return false;
    }
}
