package com.voltaje.foco;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * El foco: mientras tiene energía calcula hasta dónde llega el haz (hasta el primer bloque sólido) y pone luz
 * invisible al final (y a la mitad si es largo). Al apagarse o romperse quita esa luz.
 */
public class FocoBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    public static final int BLANCO = 0xFFF4DC, ROJO = 0xFF3A24;

    private final MotorEnergyStorage energy = new MotorEnergyStorage(50_000, 2_000);
    private final List<BlockPos> luces = new ArrayList<>();
    private int largo = 0;
    private int color = BLANCO;
    private boolean encendido = false;
    private int timer = 0;
    /** Ticks que le quedan de alarma general (botón del pánico de Voltaje: Defensa). */
    private int alarma = 0;

    public FocoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public int getLargo() {
        return encendido ? largo : 0;
    }

    public int getColor() {
        return alarma > 0 ? ROJO : color;
    }

    /** Lo enciende en rojo durante un rato, aunque esté apagado por redstone o sin energía. Con 0 vuelve a lo suyo. */
    public void alarma(int ticks) {
        boolean cambia = ticks > 0 != alarma > 0;
        alarma = ticks;
        setChanged();
        if (cambia)
            sendData();
    }

    public void setColor(int c) {
        color = c & 0xFFFFFF;
        setChanged();
        sendData();
    }

    public Direction direccion() {
        BlockState st = getBlockState();
        return st.hasProperty(FocoBlock.FACING) ? st.getValue(FocoBlock.FACING) : Direction.UP;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel))
            return;
        int fe = VoltajeConfig.get(VoltajeConfig.FOCO_FE);
        boolean general = alarma > 0;
        if (general && --alarma == 0)
            sendData();
        boolean ahora = general || !level.hasNeighborSignal(worldPosition) && energy.getEnergyStored() >= Math.max(fe, 1);
        if (ahora && fe > 0) {
            energy.consume(fe);
            setChanged();
        }
        if (ahora != encendido) {
            encendido = ahora;
            BloqueConBE.activa(level, worldPosition, encendido);
            if (!encendido)
                quitarLuces();
            timer = 0;
            sendData();
        }
        if (!encendido || --timer > 0)
            return;
        timer = 10;
        Direction d = direccion();
        int max = VoltajeConfig.get(VoltajeConfig.FOCO_ALCANCE);
        int n = 0;
        while (n < max) {
            BlockPos p = worldPosition.relative(d, n + 1);
            BlockState st = level.getBlockState(p);
            if (!level.isLoaded(p) || st.canOcclude() && st.isSolidRender(level, p))
                break;
            n++;
        }
        List<BlockPos> quiero = new ArrayList<>();
        if (n >= 2)
            quiero.add(worldPosition.relative(d, n));
        if (n >= 12)
            quiero.add(worldPosition.relative(d, n / 2));
        // quita las luces que ya no tocan y pone las nuevas (solo en aire)
        for (BlockPos p : new ArrayList<>(luces))
            if (!quiero.contains(p)) {
                quitar(p);
                luces.remove(p);
            }
        for (BlockPos p : quiero)
            if (!luces.contains(p) && level.getBlockState(p).isAir()) {
                level.setBlock(p, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15), Block.UPDATE_ALL);
                luces.add(p.immutable());
            }
        if (n != largo) {
            largo = n;
            sendData();
        }
        setChanged();
    }

    private void quitar(BlockPos p) {
        if (level != null && level.getBlockState(p).is(Blocks.LIGHT))
            level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
    }

    /** Quita toda la luz invisible que ha puesto este foco. */
    public void quitarLuces() {
        if (level == null || level.isClientSide)
            return;
        for (BlockPos p : luces)
            quitar(p);
        luces.clear();
        setChanged();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Foco").withStyle(ChatFormatting.WHITE));
        if (encendido)
            tooltip.add(Component.literal("    Encendido: el haz llega a " + largo + " bloques").withStyle(ChatFormatting.GREEN));
        else if (level != null && level.hasNeighborSignal(worldPosition))
            tooltip.add(Component.literal("    Apagado por redstone").withStyle(ChatFormatting.RED));
        else
            tooltip.add(Component.literal("    Sin energía").withStyle(ChatFormatting.RED));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Largo", largo);
        tag.putInt("Color", color);
        tag.putInt("Alarma", alarma);
        tag.putBoolean("Encendido", encendido);
        if (!clientPacket)
            tag.putLongArray("Luces", luces.stream().mapToLong(BlockPos::asLong).toArray());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        largo = tag.getInt("Largo");
        color = tag.contains("Color") ? tag.getInt("Color") : BLANCO;
        alarma = tag.getInt("Alarma");
        encendido = tag.getBoolean("Encendido");
        if (!clientPacket && tag.contains("Luces")) {
            luces.clear();
            for (long l : tag.getLongArray("Luces"))
                luces.add(BlockPos.of(l));
        }
    }
}
