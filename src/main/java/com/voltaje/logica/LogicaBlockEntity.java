package com.voltaje.logica;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * El cerebro del controlador lógico. Cada 4 ticks mide el bloque de detrás y mira sus reglas; la salida es la fuerza
 * más alta de las reglas que se cumplen (0 si no se cumple ninguna).
 */
public class LogicaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    /** Lo que se puede medir. Los porcentajes van de 0 a 100; la redstone de 0 a 15; el día es 100 y la noche 0. */
    public enum Medida {
        ENERGIA("Energía", "%"),
        OBJETOS("Objetos", "%"),
        FLUIDO("Fluido", "%"),
        REDSTONE("Redstone", ""),
        DIA("Día", "");

        public final String nombre, unidad;

        Medida(String nombre, String unidad) {
            this.nombre = nombre;
            this.unidad = unidad;
        }

        public int maximo() {
            return this == REDSTONE ? 15 : 100;
        }
    }

    public static final int REGLAS = 4;

    /** Una regla: "si [medida] [< o >] [valor], da [fuerza]". */
    public static class Regla {
        public boolean activa;
        public int medida;
        public boolean mayor;
        public int valor;
        public int fuerza = 15;

        CompoundTag guardar() {
            CompoundTag t = new CompoundTag();
            t.putBoolean("Activa", activa);
            t.putInt("Medida", medida);
            t.putBoolean("Mayor", mayor);
            t.putInt("Valor", valor);
            t.putInt("Fuerza", fuerza);
            return t;
        }

        void cargar(CompoundTag t) {
            activa = t.getBoolean("Activa");
            medida = Mth.clamp(t.getInt("Medida"), 0, Medida.values().length - 1);
            mayor = t.getBoolean("Mayor");
            valor = t.getInt("Valor");
            fuerza = t.contains("Fuerza") ? Mth.clamp(t.getInt("Fuerza"), 1, 15) : 15;
        }

        public Medida que() {
            return Medida.values()[medida];
        }

        public boolean cumple(int[] medidas) {
            if (!activa)
                return false;
            int v = medidas[medida];
            if (v < 0)
                return false;
            return mayor ? v > valor : v < valor;
        }
    }

    public final Regla[] reglas = new Regla[REGLAS];
    /** Las medidas de ahora (-1 = ese bloque no tiene eso). */
    public final int[] medidas = new int[Medida.values().length];
    private int salida = 0;
    private String mirando = "";

    public LogicaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        for (int i = 0; i < REGLAS; i++)
            reglas[i] = new Regla();
        // Una regla de ejemplo ya puesta: si la energía baja del 20 %, da señal
        reglas[0].activa = true;
        reglas[0].medida = Medida.ENERGIA.ordinal();
        reglas[0].mayor = false;
        reglas[0].valor = 20;
        reglas[0].fuerza = 15;
        java.util.Arrays.fill(medidas, -1);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public int getSalida() {
        return salida;
    }

    public String getMirando() {
        return mirando;
    }

    private Direction detras() {
        return getBlockState().getValue(LogicaBlock.FACING).getOpposite();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || (level.getGameTime() + worldPosition.asLong()) % 4 != 0)
            return;
        int[] antes = medidas.clone();
        String antesMirando = mirando;
        medir();
        int nueva = 0;
        for (Regla r : reglas)
            if (r.cumple(medidas))
                nueva = Math.max(nueva, r.fuerza);
        boolean cambiaSalida = nueva != salida;
        salida = nueva;
        if (cambiaSalida) {
            BlockState st = getBlockState();
            if (st.getValue(LogicaBlock.ENCENDIDA) != (salida > 0))
                level.setBlock(worldPosition, st.setValue(LogicaBlock.ENCENDIDA, salida > 0), Block.UPDATE_ALL);
            Direction delante = st.getValue(LogicaBlock.FACING);
            level.updateNeighborsAt(worldPosition, st.getBlock());
            level.updateNeighborsAt(worldPosition.relative(delante), st.getBlock());
        }
        if (cambiaSalida || !java.util.Arrays.equals(antes, medidas) || !antesMirando.equals(mirando))
            sendData();
    }

    private void medir() {
        Direction atras = detras();
        BlockPos p = worldPosition.relative(atras);
        Direction cara = atras.getOpposite();
        BlockState st = level.getBlockState(p);
        mirando = st.isAir() ? "" : st.getBlock().getName().getString();

        IEnergyStorage e = level.getCapability(Capabilities.EnergyStorage.BLOCK, p, cara);
        if (e == null)
            e = level.getCapability(Capabilities.EnergyStorage.BLOCK, p, null);
        medidas[Medida.ENERGIA.ordinal()] = e != null && e.getMaxEnergyStored() > 0
                ? (int) Math.floor(100.0 * e.getEnergyStored() / e.getMaxEnergyStored()) : -1;

        IItemHandler items = level.getCapability(Capabilities.ItemHandler.BLOCK, p, cara);
        if (items == null)
            items = level.getCapability(Capabilities.ItemHandler.BLOCK, p, null);
        if (items != null && items.getSlots() > 0) {
            double lleno = 0;
            for (int i = 0; i < items.getSlots(); i++) {
                ItemStack s = items.getStackInSlot(i);
                if (!s.isEmpty())
                    lleno += s.getCount() / (double) Math.min(items.getSlotLimit(i), s.getMaxStackSize());
            }
            medidas[Medida.OBJETOS.ordinal()] = (int) Math.floor(100.0 * lleno / items.getSlots());
        } else
            medidas[Medida.OBJETOS.ordinal()] = -1;

        IFluidHandler fl = level.getCapability(Capabilities.FluidHandler.BLOCK, p, cara);
        if (fl == null)
            fl = level.getCapability(Capabilities.FluidHandler.BLOCK, p, null);
        if (fl != null && fl.getTanks() > 0) {
            long hay = 0, cabe = 0;
            for (int i = 0; i < fl.getTanks(); i++) {
                hay += fl.getFluidInTank(i).getAmount();
                cabe += fl.getTankCapacity(i);
            }
            medidas[Medida.FLUIDO.ordinal()] = cabe > 0 ? (int) Math.floor(100.0 * hay / cabe) : -1;
        } else
            medidas[Medida.FLUIDO.ordinal()] = -1;

        medidas[Medida.REDSTONE.ordinal()] = level.getSignal(p, atras);
        medidas[Medida.DIA.ordinal()] = level.isDay() ? 100 : 0;
    }

    /** Lo que manda la pantalla: cambia un dato de una regla. */
    public void cambiar(int regla, int campo, int valor) {
        if (regla < 0 || regla >= REGLAS)
            return;
        Regla r = reglas[regla];
        switch (campo) {
            case 0 -> r.activa = valor != 0;
            case 1 -> {
                r.medida = Math.floorMod(valor, Medida.values().length);
                r.valor = Math.min(r.valor, r.que().maximo());
            }
            case 2 -> r.mayor = valor != 0;
            case 3 -> r.valor = Mth.clamp(valor, 0, r.que().maximo());
            case 4 -> r.fuerza = Mth.clamp(valor, 1, 15);
            default -> {
                return;
            }
        }
        setChanged();
        sendData();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        ListTag lista = new ListTag();
        for (Regla r : reglas)
            lista.add(r.guardar());
        tag.put("Reglas", lista);
        tag.putInt("Salida", salida);
        if (clientPacket) {
            tag.putIntArray("Medidas", medidas);
            tag.putString("Mirando", mirando);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Reglas")) {
            ListTag lista = tag.getList("Reglas", Tag.TAG_COMPOUND);
            for (int i = 0; i < REGLAS && i < lista.size(); i++)
                reglas[i].cargar(lista.getCompound(i));
        }
        salida = tag.getInt("Salida");
        if (clientPacket) {
            int[] m = tag.getIntArray("Medidas");
            for (int i = 0; i < medidas.length && i < m.length; i++)
                medidas[i] = m[i];
            mirando = tag.getString("Mirando");
        }
    }

    public static String texto(Medida m, int v) {
        if (v < 0)
            return "—";
        if (m == Medida.DIA)
            return v > 0 ? "día" : "noche";
        return v + m.unidad;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Controlador lógico"));
        tooltip.add(Component.literal(mirando.isEmpty() ? "    No mira ningún bloque" : "    Mirando: " + mirando)
                .withStyle(ChatFormatting.GRAY));
        for (Medida m : Medida.values())
            if (medidas[m.ordinal()] >= 0 && m != Medida.DIA)
                tooltip.add(Component.literal("    " + m.nombre + ": " + texto(m, medidas[m.ordinal()])).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    Salida: " + salida).withStyle(salida > 0 ? ChatFormatting.RED : ChatFormatting.DARK_GRAY));
        return true;
    }
}
