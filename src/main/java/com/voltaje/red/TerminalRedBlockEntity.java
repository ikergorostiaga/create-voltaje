package com.voltaje.red;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.voltaje.VoltajeConfig;
import com.voltaje.almacen.AlmacenBlockEntity;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.tubo.ModoTubo;
import com.voltaje.tubo.TuboBlock;
import com.voltaje.tubo.TuboRed;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.Object2LongLinkedOpenCustomHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Terminal de la red de almacenamiento: junta en una sola pantalla todo lo que hay en los cofres, barriles, almacenes
 * eléctricos... que tenga pegados, directamente o a través de tubos de objetos. Desde ella se saca y se mete en
 * cualquiera de ellos, y tiene una mesa de crafteo que coge los ingredientes de la red.
 */
public class TerminalRedBlockEntity extends MaquinaGranja {

    /** Para juntar objetos iguales (mismo objeto y mismos datos) aunque estén en cofres distintos. */
    public static final Hash.Strategy<ItemStack> IGUALES = new Hash.Strategy<>() {
        public int hashCode(ItemStack s) {
            return s == null ? 0 : ItemStack.hashItemAndComponents(s);
        }

        public boolean equals(ItemStack a, ItemStack b) {
            return a == b || (a != null && b != null && ItemStack.isSameItemSameComponents(a, b));
        }
    };

    /** Lo que ven los tubos: nada. Así se enganchan a la terminal pero no le meten cosas. */
    private static final IItemHandler NADA = new IItemHandler() {
        public int getSlots() { return 0; }
        public ItemStack getStackInSlot(int slot) { return ItemStack.EMPTY; }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
        public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        public int getSlotLimit(int slot) { return 0; }
        public boolean isItemValid(int slot, ItemStack stack) { return false; }
    };

    private List<IItemHandler> cache;
    private List<BlockPos> cachePos;
    private long cacheTick = -1;
    /** Cuántos inventarios tiene la red (para las gafas; se calcula en el servidor). */
    private int conectados = 0;

    public TerminalRedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 50_000, 0, 0);
    }

    @Override
    public IItemHandler getItemHandler() {
        return NADA;
    }

    public boolean encendida() {
        int fe = VoltajeConfig.get(VoltajeConfig.RED_FE_PER_TICK);
        return fe <= 0 || energy.getEnergyStored() >= fe;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        int fe = VoltajeConfig.get(VoltajeConfig.RED_FE_PER_TICK);
        trabajando = fe <= 0 || gastar(fe);
        if (level.getGameTime() % 20 == 0)
            conectados = inventarios().size();
    }

    /** Todos los inventarios de la red (como mucho se calcula una vez por tick). */
    public List<IItemHandler> inventarios() {
        if (level == null)
            return List.of();
        long t = level.getGameTime();
        if (cache != null && cacheTick == t)
            return cache;
        Map<BlockPos, IItemHandler> mapa = new LinkedHashMap<>();
        for (Direction d : Direction.values()) {
            BlockPos n = worldPosition.relative(d);
            BlockState st = level.getBlockState(n);
            if (st.getBlock() instanceof TuboBlock) {
                Set<BlockPos> red = TuboRed.get(level, n);
                for (BlockPos tubo : red) {
                    BlockState ts = level.getBlockState(tubo);
                    if (!(ts.getBlock() instanceof TuboBlock))
                        continue;
                    for (Direction c : Direction.values()) {
                        if (ts.getValue(TuboBlock.PROPS.get(c)) == ModoTubo.NADA)
                            continue;
                        BlockPos inv = tubo.relative(c);
                        if (!(level.getBlockState(inv).getBlock() instanceof TuboBlock))
                            anadir(mapa, inv, c.getOpposite());
                    }
                }
            } else {
                anadir(mapa, n, d.getOpposite());
            }
        }
        cache = new ArrayList<>(mapa.values());
        cachePos = new ArrayList<>(mapa.keySet());
        cacheTick = t;
        return cache;
    }

    /** Dónde está cada uno de los {@link #inventarios()}, en el mismo orden. */
    public List<BlockPos> posiciones() {
        inventarios();
        return cachePos;
    }

    private void anadir(Map<BlockPos, IItemHandler> mapa, BlockPos p, Direction cara) {
        if (p.equals(worldPosition) || mapa.containsKey(p) || !level.isLoaded(p))
            return;
        BlockEntity be = level.getBlockEntity(p);
        // Las máquinas no son almacenes (no queremos sacarle el carbón al generador), salvo el almacén eléctrico
        if (be instanceof TerminalRedBlockEntity || (be instanceof MaquinaGranja && !(be instanceof AlmacenBlockEntity)))
            return;
        IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, p, cara);
        if (h != null && h.getSlots() > 0)
            mapa.put(p.immutable(), h);
    }

    /** Dónde está ese objeto: los inventarios de la red que lo tienen. */
    public List<BlockPos> dondeEsta(ItemStack tipo) {
        List<IItemHandler> invs = inventarios();
        List<BlockPos> res = new ArrayList<>();
        for (int i = 0; i < invs.size() && i < cachePos.size(); i++)
            if (contiene(invs.get(i), tipo))
                res.add(cachePos.get(i));
        return res;
    }

    /** Todo lo que hay en la red, junto por tipos, en el orden en que se encuentra. */
    public Object2LongLinkedOpenCustomHashMap<ItemStack> contenido() {
        Object2LongLinkedOpenCustomHashMap<ItemStack> m = new Object2LongLinkedOpenCustomHashMap<>(IGUALES);
        for (IItemHandler h : inventarios())
            for (int i = 0; i < h.getSlots(); i++) {
                ItemStack s = h.getStackInSlot(i);
                if (s.isEmpty())
                    continue;
                ItemStack clave = s.copyWithCount(1);
                m.addTo(clave, s.getCount());
            }
        return m;
    }

    /** Saca hasta {@code max} (como mucho un montón) de ese tipo de los inventarios de la red. */
    public ItemStack sacar(ItemStack tipo, int max) {
        if (tipo.isEmpty() || max <= 0)
            return ItemStack.EMPTY;
        int falta = Math.min(max, tipo.getMaxStackSize());
        ItemStack out = ItemStack.EMPTY;
        for (IItemHandler h : inventarios()) {
            for (int i = 0; i < h.getSlots() && falta > 0; i++) {
                if (!ItemStack.isSameItemSameComponents(h.getStackInSlot(i), tipo))
                    continue;
                ItemStack got = h.extractItem(i, falta, false);
                if (got.isEmpty())
                    continue;
                if (out.isEmpty())
                    out = got;
                else
                    out.grow(got.getCount());
                falta -= got.getCount();
            }
            if (falta <= 0)
                break;
        }
        return out;
    }

    /**
     * Saca hasta {@code max} objetos (todos del mismo tipo, como mucho un montón) del primero que cumpla la condición.
     * Lo usan el autocrafteo (los ingredientes pueden ser "cualquier tablón") y el exportador.
     */
    public ItemStack sacarQue(java.util.function.Predicate<ItemStack> cual, int max) {
        ItemStack out = ItemStack.EMPTY;
        int falta = max;
        for (IItemHandler h : inventarios()) {
            for (int i = 0; i < h.getSlots() && falta > 0; i++) {
                ItemStack s = h.getStackInSlot(i);
                if (s.isEmpty() || !cual.test(s) || (!out.isEmpty() && !ItemStack.isSameItemSameComponents(s, out)))
                    continue;
                ItemStack got = h.extractItem(i, Math.min(falta, s.getMaxStackSize()), false);
                if (got.isEmpty())
                    continue;
                if (out.isEmpty()) {
                    out = got;
                    falta = Math.min(falta, got.getMaxStackSize());
                } else
                    out.grow(got.getCount());
                falta = Math.min(max, out.getMaxStackSize()) - out.getCount();
            }
            if (falta <= 0)
                break;
        }
        return out;
    }

    /** Gasta energía de la terminal (el autocrafteo). */
    public boolean gastarFe(int fe) {
        return fe <= 0 || gastar(fe);
    }

    /** Mete en la red lo que quepa (primero donde ya hay de lo mismo) y devuelve lo que sobra. */
    public ItemStack meter(ItemStack stack) {
        if (stack.isEmpty())
            return ItemStack.EMPTY;
        ItemStack resto = stack.copy();
        List<IItemHandler> invs = inventarios();
        for (IItemHandler h : invs) {
            if (!contiene(h, resto))
                continue;
            resto = ItemHandlerHelper.insertItemStacked(h, resto, false);
            if (resto.isEmpty())
                return ItemStack.EMPTY;
        }
        for (IItemHandler h : invs) {
            resto = ItemHandlerHelper.insertItemStacked(h, resto, false);
            if (resto.isEmpty())
                return ItemStack.EMPTY;
        }
        return resto;
    }

    private static boolean contiene(IItemHandler h, ItemStack tipo) {
        for (int i = 0; i < h.getSlots(); i++)
            if (ItemStack.isSameItemSameComponents(h.getStackInSlot(i), tipo))
                return true;
        return false;
    }

    @Override
    protected String nombre() {
        return "Terminal de almacenamiento";
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Inventarios conectados: " + conectados).withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Conectados", conectados);
    }

    @Override
    protected void read(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        conectados = tag.getInt("Conectados");
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return false;
    }
}
