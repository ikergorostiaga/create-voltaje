package com.voltaje.espacio.oxigeno;

import java.util.List;

import com.voltaje.espacio.AparatoBlockEntity;
import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Generador de oxígeno: con energía y agua (o hielo) hace una burbuja donde se respira, y dentro se llenan los trajes y las bombonas. */
public class GeneradorOxigenoBlockEntity extends AparatoBlockEntity {

    public static final int TANQUE = 8_000, MIN = 4, MAX = 20, TICKS_MB = 8;

    private final FluidTank agua = new FluidTank(TANQUE, f -> f.getFluid().is(FluidTags.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final ItemStackHandler hielo = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack s) {
            return derretir(s) > 0;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final IFluidHandler entrada = new IFluidHandler() {
        public int getTanks() { return 1; }
        public FluidStack getFluidInTank(int t) { return agua.getFluid(); }
        public int getTankCapacity(int t) { return TANQUE; }
        public boolean isFluidValid(int t, FluidStack f) { return agua.isFluidValid(f); }
        public int fill(FluidStack f, FluidAction a) { return agua.fill(f, a); }
        public FluidStack drain(FluidStack f, FluidAction a) { return FluidStack.EMPTY; }
        public FluidStack drain(int n, FluidAction a) { return FluidStack.EMPTY; }
    };
    private int radio = 10;
    /** Si se dibuja la burbuja. */
    private boolean visible = true;

    public GeneradorOxigenoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 200_000, 2_000);
    }

    /** Los mB de agua que da ese hielo al derretirse, o 0 si no es hielo. */
    public static int derretir(ItemStack s) {
        if (s.is(EspacioBlocks.HIELO_LUNAR.asItem()) || s.is(Items.ICE))
            return 1_000;
        return s.is(Items.PACKED_ICE) ? 4_000 : s.is(Items.SNOW_BLOCK) ? 250 : 0;
    }

    public IFluidHandler fluidos() {
        return entrada;
    }

    public IItemHandler objetos() {
        return hielo;
    }

    public int agua() {
        return agua.getFluidAmount();
    }

    public ItemStack hielo() {
        return hielo.getStackInSlot(0);
    }

    public int radio() {
        return radio;
    }

    public boolean visible() {
        return visible;
    }

    public int gasto() {
        return 10 + radio * radio * 3 / 10;
    }

    @Override
    protected boolean trabajar(ServerLevel server) {
        int mb = derretir(hielo());
        if (mb > 0 && agua.getSpace() >= mb) {
            hielo.extractItem(0, 1, false);
            agua.fill(new FluidStack(Fluids.WATER, mb), IFluidHandler.FluidAction.EXECUTE);
            server.playSound(null, worldPosition, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 0.3f, 1.6f);
        }
        // una fuente de agua pegada lo mantiene lleno
        if (agua.getSpace() > 0 && ticks % 20 == 0)
            for (Direction d : Direction.values())
                if (server.getFluidState(worldPosition.relative(d)).isSourceOfType(Fluids.WATER))
                    agua.fill(new FluidStack(Fluids.WATER, 200), IFluidHandler.FluidAction.EXECUTE);
        if (agua.isEmpty() || !gastar(gasto()))
            return false;
        if (ticks % TICKS_MB == 0)
            agua.drain(1, IFluidHandler.FluidAction.EXECUTE);
        VoltajeSonidos.cada(server, worldPosition, EspacioRegistro.SON_AIRE, 100, 0.25f, 0.8f);
        if (ticks % 10 == 0)
            for (Player p : server.getEntitiesOfClass(Player.class, new AABB(worldPosition).inflate(radio)))
                if (p.position().distanceToSqr(worldPosition.getCenter()) < radio * radio && Oxigeno.rellenar(p, 5) && ticks % 40 == 0)
                    server.playSound(null, p.getX(), p.getY(), p.getZ(), EspacioRegistro.SON_AIRE.get(), SoundSource.PLAYERS, 0.3f, 1.5f);
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && marcha)
            Oxigeno.ZONAS.apuntar(level, worldPosition, radio + 0.5, 1);
    }

    @Override
    protected void alCambiar(boolean encendida) {
        level.playSound(null, worldPosition, EspacioRegistro.SON_AIRE.get(), SoundSource.BLOCKS, 1, encendida ? 0.7f : 0.45f);
        if (!encendida)
            Oxigeno.ZONAS.quitar(level, worldPosition);
    }

    @Override
    public void ajustar(Player p, int campo, int valor) {
        if (campo == 0)
            visible = valor != 0;
        else
            radio = Mth.clamp(valor, MIN, MAX);
        setChanged();
        sendData();
    }

    @Override
    public boolean darle(Player p, InteractionHand mano, ItemStack stack) {
        if (derretir(stack) > 0) {
            if (!level.isClientSide) {
                ItemStack resto = hielo.insertItem(0, stack.copy(), false);
                if (!p.isCreative())
                    p.setItemInHand(mano, resto);
                sendData();
            }
            return true;
        }
        if (FluidUtil.getFluidHandler(stack.copyWithCount(1)).isPresent()) {
            if (!level.isClientSide && FluidUtil.interactWithFluidHandler(p, mano, entrada))
                sendData();
            return true;
        }
        return false;
    }

    @Override
    public void alRomper() {
        Oxigeno.ZONAS.quitar(level, worldPosition);
        Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), hielo());
    }

    @Override
    public String nombre() {
        return "Generador de oxígeno";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    Agua: " + agua() + " / " + TANQUE + " mB   Hielo: " + hielo().getCount()).withStyle(ChatFormatting.BLUE));
        t.add(Component.literal("    Burbuja de " + radio + " bloques. Gasta " + gasto() + " FE/t").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Agua", agua.writeToNBT(registries, new CompoundTag()));
        tag.put("Hielo", hielo.serializeNBT(registries));
        tag.putInt("Radio", radio);
        tag.putBoolean("Oculta", !visible);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        agua.readFromNBT(registries, tag.getCompound("Agua"));
        if (tag.contains("Hielo"))
            hielo.deserializeNBT(registries, tag.getCompound("Hielo"));
        if (tag.contains("Radio"))
            radio = Mth.clamp(tag.getInt("Radio"), MIN, MAX);
        visible = !tag.getBoolean("Oculta");
    }
}
