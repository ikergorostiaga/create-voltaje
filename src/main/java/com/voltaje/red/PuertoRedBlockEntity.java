package com.voltaje.red;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.tubo.TuboBlock;
import com.voltaje.tubo.TuboRed;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
 * Importador y exportador de la red de almacenamiento.
 * <ul>
 * <li>Importador: mete en la red lo que hay en el inventario que tiene delante (todo, o solo lo que coincida con las
 * muestras de sus 9 huecos).</li>
 * <li>Exportador: mantiene en el inventario de delante la cantidad elegida de cada muestra (por ejemplo, 64 de carbón
 * en un horno), sacándola de la red.</li>
 * </ul>
 * Las muestras son objetos de verdad (uno por hueco) que solo sirven para decir qué.
 */
public class PuertoRedBlockEntity extends MaquinaGranja {

    public static final int[] CANTIDADES = { 1, 4, 8, 16, 32, 64, 128, 256, 512, 1024, 4096 };

    private int cantidadIdx = 5;
    private int timer = 0;
    @Nullable
    private BlockPos terminal;
    private int buscarTimer = 0;
    /** Para las gafas: 0 todo bien, 1 sin inventario delante, 2 sin red, 3 red sin energía. */
    private int estado = 0;
    private boolean muestrasCliente = false;

    public PuertoRedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 20_000, 9, 0);
    }

    public boolean exporta() {
        return getBlockState().is(VoltajeBlocks.EXPORTADOR_RED.get());
    }

    public int cantidad() {
        return CANTIDADES[Math.floorMod(cantidadIdx, CANTIDADES.length)];
    }

    @Override
    protected boolean exteriorPuedeMeter(int slot) {
        return false;
    }

    @Override
    protected int limiteHueco(int slot) {
        return 1;
    }

    private Direction frente() {
        BlockState st = getBlockState();
        return st.hasProperty(PuertoRedBlock.FACING) ? st.getValue(PuertoRedBlock.FACING) : Direction.NORTH;
    }

    /** La terminal de la red a la que está conectado (por detrás o por los lados, pegada o por tubos). */
    @Nullable
    private TerminalRedBlockEntity terminal(ServerLevel level) {
        if (terminal != null && buscarTimer++ < 40 && level.getBlockEntity(terminal) instanceof TerminalRedBlockEntity t)
            return t;
        buscarTimer = 0;
        terminal = null;
        Direction frente = frente();
        for (Direction d : Direction.values()) {
            if (d == frente)
                continue;
            BlockPos n = worldPosition.relative(d);
            BlockEntity be = level.getBlockEntity(n);
            if (be instanceof TerminalRedBlockEntity t) {
                terminal = n;
                return t;
            }
            if (level.getBlockState(n).getBlock() instanceof TuboBlock)
                for (BlockPos tubo : TuboRed.get(level, n))
                    for (Direction c : Direction.values())
                        if (level.getBlockEntity(tubo.relative(c)) instanceof TerminalRedBlockEntity t) {
                            terminal = tubo.relative(c).immutable();
                            return t;
                        }
        }
        return null;
    }

    private boolean hayMuestras() {
        for (int i = 0; i < entradas; i++)
            if (!items.getStackInSlot(i).isEmpty())
                return true;
        return false;
    }

    private boolean coincide(ItemStack s) {
        for (int i = 0; i < entradas; i++)
            if (ItemStack.isSameItem(items.getStackInSlot(i), s))
                return true;
        return false;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (++timer < 10)
            return;
        timer = 0;
        trabajando = false;
        Direction frente = frente();
        IItemHandler destino = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(frente), frente.getOpposite());
        if (destino == null || level.getBlockEntity(worldPosition.relative(frente)) instanceof TerminalRedBlockEntity) {
            estado = 1;
            return;
        }
        TerminalRedBlockEntity red = terminal(level);
        if (red == null) {
            estado = 2;
            return;
        }
        if (!red.encendida()) {
            estado = 3;
            return;
        }
        estado = 0;
        int max = VoltajeConfig.get(VoltajeConfig.PUERTO_RED_POR_VEZ);
        int fe = VoltajeConfig.get(VoltajeConfig.PUERTO_RED_FE);
        int movidos = exporta() ? exportar(red, destino, max, fe) : importar(red, destino, max, fe);
        trabajando = movidos > 0;
    }

    private int importar(TerminalRedBlockEntity red, IItemHandler destino, int max, int fe) {
        boolean filtrar = hayMuestras();
        int movidos = 0;
        for (int i = 0; i < destino.getSlots() && movidos < max; i++) {
            ItemStack s = destino.getStackInSlot(i);
            if (s.isEmpty() || (filtrar && !coincide(s)))
                continue;
            int n = Math.min(max - movidos, s.getCount());
            if (fe > 0)
                n = Math.min(n, energy.getEnergyStored() / Math.max(1, conEficiencia(fe)));
            if (n <= 0)
                break;
            ItemStack sacado = destino.extractItem(i, n, false);
            if (sacado.isEmpty())
                continue;
            int antes = sacado.getCount();
            ItemStack resto = red.meter(sacado);
            if (!resto.isEmpty()) {
                resto = destino.insertItem(i, resto, false);
                if (!resto.isEmpty())
                    resto = ItemHandlerHelper.insertItemStacked(destino, resto, false);
                if (!resto.isEmpty())
                    Block.popResource(level, worldPosition.relative(frente()), resto);
            }
            int hechos = antes - resto.getCount();
            if (hechos <= 0)
                break; // la red está llena
            movidos += hechos;
            gastar(fe * hechos);
        }
        return movidos;
    }

    private int exportar(TerminalRedBlockEntity red, IItemHandler destino, int max, int fe) {
        int movidos = 0;
        int quiero = cantidad();
        for (int m = 0; m < entradas && movidos < max; m++) {
            ItemStack muestra = items.getStackInSlot(m);
            if (muestra.isEmpty())
                continue;
            int hay = 0;
            for (int i = 0; i < destino.getSlots(); i++) {
                ItemStack s = destino.getStackInSlot(i);
                if (ItemStack.isSameItem(s, muestra))
                    hay += s.getCount();
            }
            int falta = Math.min(quiero - hay, max - movidos);
            if (fe > 0)
                falta = Math.min(falta, energy.getEnergyStored() / Math.max(1, conEficiencia(fe)));
            if (falta <= 0)
                continue;
            ItemStack s = red.sacarQue(x -> ItemStack.isSameItem(x, muestra), falta);
            if (s.isEmpty())
                continue;
            int antes = s.getCount();
            ItemStack resto = ItemHandlerHelper.insertItemStacked(destino, s, false);
            int hechos = antes - resto.getCount();
            if (!resto.isEmpty()) {
                resto = red.meter(resto);
                if (!resto.isEmpty())
                    Block.popResource(level, worldPosition.relative(frente()), resto);
            }
            movidos += hechos;
            gastar(fe * hechos);
        }
        return movidos;
    }

    /** Botones del exportador: 0 menos, 1 más. */
    @Override
    public void botonGui(Player player, int id) {
        cantidadIdx = Math.max(0, Math.min(CANTIDADES.length - 1, cantidadIdx + (id == 0 ? -1 : 1)));
        setChanged();
        sendData();
    }

    @Override
    public int getExtraGui(int i) {
        return i == 0 ? cantidad() : 0;
    }

    @Override
    protected String nombre() {
        return exporta() ? "Exportador de la red" : "Importador de la red";
    }

    @Override
    protected void info(List<Component> tooltip) {
        switch (estado) {
            case 1 -> tooltip.add(Component.literal("    Pon la boca pegada a un cofre, horno...").withStyle(ChatFormatting.RED));
            case 2 -> tooltip.add(Component.literal("    Sin red: conéctalo a la terminal (pegado o con tubos)").withStyle(ChatFormatting.RED));
            case 3 -> tooltip.add(Component.literal("    La terminal no tiene energía").withStyle(ChatFormatting.RED));
            default -> {
            }
        }
        if (exporta())
            tooltip.add(Component.literal("    Mantiene " + cantidad() + " de cada muestra").withStyle(ChatFormatting.AQUA));
        else if (!muestrasCliente)
            tooltip.add(Component.literal("    Mete todo en la red").withStyle(ChatFormatting.AQUA));
        else
            tooltip.add(Component.literal("    Mete en la red solo lo de las muestras").withStyle(ChatFormatting.AQUA));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo == com.voltaje.item.MejoraItem.Tipo.VELOCIDAD;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Cantidad", cantidadIdx);
        tag.putInt("Estado", estado);
        if (clientPacket)
            tag.putBoolean("Muestras", hayMuestras());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        cantidadIdx = tag.contains("Cantidad") ? tag.getInt("Cantidad") : 5;
        estado = tag.getInt("Estado");
        if (clientPacket)
            muestrasCliente = tag.getBoolean("Muestras");
    }
}
