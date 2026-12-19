package com.voltaje.granja;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.gui.MaquinaConGui;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Base de las máquinas que trabajan en un área (granjas, excavadora...): tienen energía,
 * unos huecos de entrada (semillas, cubos, comida...) y unos de salida que se vacían solos
 * en los cofres o tubos que tengan pegados. Con redstone se paran.
 */
public abstract class MaquinaGranja extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia, MaquinaConGui {

    protected final MotorEnergyStorage energy;
    protected final ItemStackHandler items;
    protected final int entradas, salidas;
    protected boolean trabajando = false;
    /** Mejoras instaladas (v0.11): cada una de 0 al máximo de la configuración. */
    protected int mejVelocidad = 0, mejArea = 0, mejEficiencia = 0;
    private int syncTimer = 0, vaciarTimer = 0;

    /** Lo que ven los embudos, tolvas y tubos: meten en las entradas y sacan de las salidas. */
    private final IItemHandler vistaExterior = new IItemHandler() {
        public int getSlots() { return items.getSlots(); }
        public ItemStack getStackInSlot(int slot) { return items.getStackInSlot(slot); }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return exteriorPuedeMeter(slot) ? items.insertItem(slot, stack, simulate) : stack;
        }
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot >= entradas ? items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
        public int getSlotLimit(int slot) { return items.getSlotLimit(slot); }
        public boolean isItemValid(int slot, ItemStack stack) { return exteriorPuedeMeter(slot) && items.isItemValid(slot, stack); }
    };

    protected MaquinaGranja(BlockEntityType<?> type, BlockPos pos, BlockState state, int capacidad, int entradas, int salidas) {
        super(type, pos, state);
        this.energy = new MotorEnergyStorage(capacidad, Math.max(1000, capacidad / 10));
        this.entradas = entradas;
        this.salidas = salidas;
        this.items = new ItemStackHandler(entradas + salidas) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot >= MaquinaGranja.this.entradas || (valeParaEntrada(stack) && valeParaHueco(slot, stack));
            }

            @Override
            public int getSlotLimit(int slot) {
                return limiteHueco(slot);
            }

            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
                alCambiarHueco(slot);
            }
        };
    }

    /** Si está trabajando ahora (la tableta lo enseña). */
    public boolean estaTrabajando() {
        return trabajando;
    }

    /** En qué huecos pueden meter cosas los embudos, tolvas y tubos (por defecto, en las entradas). */
    protected boolean exteriorPuedeMeter(int slot) {
        return slot < entradas;
    }

    /** Cuántos objetos caben en cada hueco. */
    protected int limiteHueco(int slot) {
        return 64;
    }

    protected void alCambiarHueco(int slot) {
    }

    /** Cuando un jugador hace clic derecho en la máquina (antes de abrir su pantalla). */
    public void alAbrir(net.minecraft.world.entity.player.Player player) {
    }

    /** Si ese objeto puede ir en ese hueco de entrada en concreto (por defecto, en cualquiera). */
    protected boolean valeParaHueco(int slot, ItemStack stack) {
        return true;
    }

    /** Qué se puede meter en los huecos de entrada. */
    protected boolean valeParaEntrada(ItemStack stack) {
        return true;
    }

    /** El trabajo de cada tick (solo en el servidor, y solo si no hay señal de redstone). */
    protected abstract void trabajar(ServerLevel level);

    /** Nombre para las gafas. */
    protected abstract String nombre();

    /** Líneas extra para las gafas. */
    protected void info(List<Component> tooltip) {
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public IItemHandler getItemHandler() {
        return vistaExterior;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        boolean antes = trabajando;
        if (level.hasNeighborSignal(worldPosition))
            trabajando = false;
        else
            for (int i = 0; i <= mejVelocidad; i++)
                trabajar(server);
        if (++vaciarTimer >= 10) {
            vaciarTimer = 0;
            vaciarSalidas();
        }
        if (antes != trabajando) {
            BlockState st = getBlockState();
            if (st.hasProperty(MaquinaGranjaBlock.ACTIVA) && st.getValue(MaquinaGranjaBlock.ACTIVA) != trabajando)
                level.setBlock(worldPosition, st.setValue(MaquinaGranjaBlock.ACTIVA, trabajando), Block.UPDATE_ALL);
        }
        if (++syncTimer >= 10) {
            syncTimer = 0;
            sendData();
        }
    }

    // ------------------------------------------------------------------ ayudas

    /** Gasta energía si hay bastante. */
    protected boolean gastar(int fe) {
        fe = conEficiencia(fe);
        if (energy.getEnergyStored() < fe)
            return false;
        energy.consume(fe);
        setChanged();
        return true;
    }

    protected boolean tieneEnergia(int fe) {
        return energy.getEnergyStored() >= conEficiencia(fe);
    }

    /** Lo que gasta de verdad con las mejoras de eficiencia puestas. */
    protected int conEficiencia(int fe) {
        int ahorro = Math.min(90, mejEficiencia * VoltajeConfig.get(VoltajeConfig.MEJORA_EFICIENCIA));
        return (int) ((long) fe * (100 - ahorro) / 100);
    }

    // ------------------------------------------------------------------ mejoras

    /** Si esta máquina admite ese tipo de mejora. */
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return true;
    }

    /** Bloques de radio que suman las mejoras de área. */
    protected int extraArea() {
        return mejArea * VoltajeConfig.get(VoltajeConfig.MEJORA_AREA);
    }

    public int mejoras(com.voltaje.item.MejoraItem.Tipo tipo) {
        return switch (tipo) {
            case VELOCIDAD -> mejVelocidad;
            case AREA -> mejArea;
            case EFICIENCIA -> mejEficiencia;
        };
    }

    /** Pone una mejora. Devuelve un mensaje para el jugador. */
    public Component instalarMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        if (!aceptaMejora(tipo))
            return Component.literal("Esta máquina no usa mejoras de " + tipo.nombre).withStyle(ChatFormatting.RED);
        int max = VoltajeConfig.get(VoltajeConfig.MEJORAS_MAXIMO);
        int ahora = mejoras(tipo);
        if (ahora >= max)
            return Component.literal("Ya tiene el máximo de mejoras de " + tipo.nombre + " (" + max + ")").withStyle(ChatFormatting.RED);
        switch (tipo) {
            case VELOCIDAD -> mejVelocidad++;
            case AREA -> mejArea++;
            case EFICIENCIA -> mejEficiencia++;
        }
        setChanged();
        sendData();
        return Component.literal("Mejora de " + tipo.nombre + " puesta (" + (ahora + 1) + "/" + max + ")").withStyle(ChatFormatting.GREEN);
    }

    /** El cuadrado de trabajo alrededor de la máquina, de {@code abajo} a {@code arriba} bloques en altura. */
    protected AABB area(int abajo, int arriba) {
        int r = radio();
        return new AABB(worldPosition.getX() - r, worldPosition.getY() - abajo, worldPosition.getZ() - r,
                worldPosition.getX() + r + 1, worldPosition.getY() + arriba + 1, worldPosition.getZ() + r + 1);
    }

    protected int radio() {
        return radioBase() + extraArea();
    }

    protected int radioBase() {
        return VoltajeConfig.get(VoltajeConfig.GRANJA_RADIO);
    }

    /** Si queda algún hueco de salida vacío (para no trabajar si no hay dónde guardar). */
    protected boolean hayHueco() {
        for (int i = entradas; i < entradas + salidas; i++)
            if (items.getStackInSlot(i).isEmpty())
                return true;
        return false;
    }

    /** Guarda en las salidas. Lo que no quepa sale por encima de la máquina. */
    protected void guardar(ItemStack stack) {
        ItemStack resto = stack.copy();
        for (int i = entradas; i < entradas + salidas && !resto.isEmpty(); i++)
            resto = items.insertItem(i, resto, false);
        if (!resto.isEmpty() && level != null)
            Block.popResource(level, worldPosition.above(), resto);
    }

    /** Mete en las salidas lo que quepa y devuelve lo que sobra (sin tirarlo). */
    protected ItemStack meterEnSalidas(ItemStack stack) {
        ItemStack resto = stack.copy();
        for (int i = entradas; i < entradas + salidas && !resto.isEmpty(); i++)
            resto = items.insertItem(i, resto, false);
        return resto;
    }

    /** Quita de la lista un objeto de ese tipo (la semilla que se vuelve a plantar). */
    protected static boolean quitarUno(List<ItemStack> drops, net.minecraft.world.item.Item item) {
        for (ItemStack s : drops)
            if (s.is(item) && !s.isEmpty()) {
                s.shrink(1);
                return true;
            }
        return false;
    }

    protected void guardar(List<ItemStack> stacks) {
        for (ItemStack s : stacks)
            if (!s.isEmpty())
                guardar(s);
    }

    /** Busca en las entradas un objeto que cumpla la condición y gasta uno. */
    protected boolean gastarEntrada(java.util.function.Predicate<ItemStack> cual) {
        for (int i = 0; i < entradas; i++) {
            ItemStack s = items.getStackInSlot(i);
            if (!s.isEmpty() && cual.test(s)) {
                items.extractItem(i, 1, false);
                return true;
            }
        }
        return false;
    }

    protected ItemStack buscarEntrada(java.util.function.Predicate<ItemStack> cual) {
        for (int i = 0; i < entradas; i++) {
            ItemStack s = items.getStackInSlot(i);
            if (!s.isEmpty() && cual.test(s))
                return s;
        }
        return ItemStack.EMPTY;
    }

    /** Si toda esa lista cabría en las salidas a la vez (sin meter nada). */
    protected boolean caben(List<ItemStack> lista) {
        ItemStack[] copia = new ItemStack[salidas];
        for (int k = 0; k < salidas; k++)
            copia[k] = items.getStackInSlot(entradas + k).copy();
        for (ItemStack s : lista) {
            int quedan = s.getCount();
            for (int k = 0; k < salidas && quedan > 0; k++) {
                int max = Math.min(s.getMaxStackSize(), limiteHueco(entradas + k));
                if (copia[k].isEmpty()) {
                    int n = Math.min(max, quedan);
                    copia[k] = s.copyWithCount(n);
                    quedan -= n;
                } else if (ItemStack.isSameItemSameComponents(copia[k], s) && copia[k].getCount() < max) {
                    int n = Math.min(max - copia[k].getCount(), quedan);
                    copia[k].grow(n);
                    quedan -= n;
                }
            }
            if (quedan > 0)
                return false;
        }
        return true;
    }

    /** Mete lo de las salidas en los cofres, tubos o máquinas pegados. */
    private void vaciarSalidas() {
        for (Direction d : Direction.values()) {
            IItemHandler dest = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(d), d.getOpposite());
            if (dest == null || dest == vistaExterior)
                continue;
            if (level.getBlockEntity(worldPosition.relative(d)) instanceof MaquinaGranja)
                continue;
            for (int i = entradas; i < entradas + salidas; i++) {
                ItemStack s = items.getStackInSlot(i);
                if (s.isEmpty())
                    continue;
                ItemStack resto = ItemHandlerHelper.insertItemStacked(dest, s.copy(), false);
                items.setStackInSlot(i, resto);
            }
        }
    }

    public void soltarContenido() {
        if (level == null)
            return;
        soltarMejoras();
        for (int i = 0; i < items.getSlots(); i++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    items.getStackInSlot(i));
    }

    /** Devuelve las mejoras puestas al romper la máquina. */
    protected void soltarMejoras() {
        if (level == null)
            return;
        for (com.voltaje.item.MejoraItem.Tipo t : com.voltaje.item.MejoraItem.Tipo.values()) {
            int n = mejoras(t);
            if (n > 0)
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                        new ItemStack(t.item(), n));
        }
        mejVelocidad = mejArea = mejEficiencia = 0;
    }

    // ------------------------------------------------------------------ pantalla y gafas

    @Override
    public int getEnergiaGui() {
        return energy.getEnergyStored();
    }

    @Override
    public int getCapacidadGui() {
        return energy.getMaxEnergyStored();
    }

    @Override
    public IItemHandlerModifiable getItemsGui() {
        return items;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    " + nombre()).withStyle(ChatFormatting.WHITE));
        if (level != null && level.hasNeighborSignal(worldPosition))
            tooltip.add(Component.literal("    Apagada por redstone").withStyle(ChatFormatting.RED));
        else if (trabajando)
            tooltip.add(Component.literal("    Trabajando").withStyle(ChatFormatting.GREEN));
        else
            tooltip.add(Component.literal("    Esperando").withStyle(ChatFormatting.DARK_GRAY));
        info(tooltip);
        if (mejVelocidad + mejArea + mejEficiencia > 0) {
            StringBuilder sb = new StringBuilder("    Mejoras:");
            if (mejVelocidad > 0) sb.append(" velocidad x").append(mejVelocidad);
            if (mejArea > 0) sb.append(" área x").append(mejArea);
            if (mejEficiencia > 0) sb.append(" eficiencia x").append(mejEficiencia);
            tooltip.add(Component.literal(sb.toString()).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putBoolean("Trabajando", trabajando);
        tag.putInt("MejVelocidad", mejVelocidad);
        tag.putInt("MejArea", mejArea);
        tag.putInt("MejEficiencia", mejEficiencia);
        if (!clientPacket)
            tag.put("Items", items.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        trabajando = tag.getBoolean("Trabajando");
        mejVelocidad = tag.getInt("MejVelocidad");
        mejArea = tag.getInt("MejArea");
        mejEficiencia = tag.getInt("MejEficiencia");
        if (!clientPacket && tag.contains("Items"))
            items.deserializeNBT(registries, tag.getCompound("Items"));
    }
}
