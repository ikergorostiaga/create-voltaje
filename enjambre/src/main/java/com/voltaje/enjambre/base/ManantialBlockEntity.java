package com.voltaje.enjambre.base;

import java.util.List;
import java.util.Locale;

import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.hidrogeno.VoltajeFluidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** El manantial: bebe de debajo de la tierra y llena los tanques y tuberías que tenga pegados. */
public class ManantialBlockEntity extends EdificioBlockEntity {

    public static final int CABE = 16 * FluidType.BUCKET_VOLUME, LIQUIDO = 0, CADA = 10;

    /** Lo que sabe sacar: cuánto cada medio segundo al primer nivel, y lo que gasta. */
    public enum Liquido {
        AGUA(0x3F76E4, 1, 1_000, 100), LAVA(0xFF7A1E, 1, 200, 1_500), PETROLEO(0x3A3028, 2, 100, 1_500);

        public static final Liquido[] TODOS = values();
        public final int color, nivel, cuanto, fe;

        Liquido(int color, int nivel, int cuanto, int fe) {
            this.color = color;
            this.nivel = nivel;
            this.cuanto = cuanto;
            this.fe = fe;
        }

        public Fluid fluido() {
            return switch (this) {
                case AGUA -> Fluids.WATER;
                case LAVA -> Fluids.LAVA;
                case PETROLEO -> VoltajeFluidos.PETROLEO.quieto().get();
            };
        }

        public Component texto() {
            return Component.translatable("liquido.voltaje_enjambre." + name().toLowerCase(Locale.ROOT));
        }
    }

    public Liquido liquido = Liquido.AGUA;
    public final FluidTank tanque = new FluidTank(CABE) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    /** Por los tubos solo sale. */
    public final IFluidHandler tubos = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int i) {
            return tanque.getFluid();
        }

        @Override
        public int getTankCapacity(int i) {
            return CABE;
        }

        @Override
        public boolean isFluidValid(int i, FluidStack s) {
            return false;
        }

        @Override
        public int fill(FluidStack s, FluidAction a) {
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack s, FluidAction a) {
            return tanque.drain(s, a);
        }

        @Override
        public FluidStack drain(int n, FluidAction a) {
            return tanque.drain(n, a);
        }
    };
    /** Lo que se ve de lleno, que va poco a poco (solo para el dibujo). */
    public float lleno = 0, llenoAntes = 0;

    public ManantialBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Lo que saca cada vez con este nido. */
    public int cuanto() {
        return Math.round(liquido.cuanto * (1 + 0.5f * (nivel - 1)));
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide) {
            llenoAntes = lleno;
            lleno = net.minecraft.util.Mth.lerp(0.1f, lleno, (float) tanque.getFluidAmount() / CABE);
            return;
        }
        if (ticks % 4 == 0 && !tanque.isEmpty())
            repartir();
    }

    private void repartir() {
        for (Direction d : Direction.values()) {
            BlockPos q = worldPosition.relative(d);
            if (!level.isLoaded(q) || level.getBlockEntity(q) instanceof EdificioBlockEntity)
                continue;
            IFluidHandler h = level.getCapability(Capabilities.FluidHandler.BLOCK, q, d.getOpposite());
            if (h != null)
                FluidUtil.tryFluidTransfer(h, tanque, 2_000, true);
        }
    }

    @Override
    protected boolean trabajar(ServerLevel l, NidoBlockEntity n) {
        if (nivel < liquido.nivel || tanque.getSpace() <= 0) {
            sinEnergia = false;
            return false;
        }
        if (ticks % CADA != 0)
            return trabaja;
        if (!gastar(n, liquido.fe))
            return false;
        tanque.fill(new FluidStack(liquido.fluido(), cuanto()), IFluidHandler.FluidAction.EXECUTE);
        return true;
    }

    @Override
    public void pedir(ServerPlayer p, int que, int dato, ItemStack cosa) {
        Liquido q = Liquido.TODOS[Math.clamp(dato, 0, Liquido.TODOS.length - 1)];
        if (que != LIQUIDO || q == liquido || nivel < q.nivel)
            return;
        liquido = q;
        tanque.setFluid(FluidStack.EMPTY);
        setChanged();
        sendData();
    }

    @Override
    public Component informe() {
        return Component.translatable(trabaja ? "manantial.voltaje_enjambre.informe" : "manantial.voltaje_enjambre.lleno", liquido.texto(), Math.round(cuanto() * 1_200f / CADA / 1_000));
    }

    @Override
    protected void gafas(List<Component> t) {
        t.add(Component.literal("    ").append(liquido.texto().copy().withStyle(ChatFormatting.AQUA)).append(Component.literal(": " + tanque.getFluidAmount() / 1000f + " / " + CABE / 1000 + " cubos").withStyle(ChatFormatting.AQUA)));
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        t.putInt("Liquido", liquido.ordinal());
        t.put("Tanque", tanque.writeToNBT(r, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        liquido = Liquido.TODOS[Math.clamp(t.getInt("Liquido"), 0, Liquido.TODOS.length - 1)];
        tanque.readFromNBT(r, t.getCompound("Tanque"));
    }
}
