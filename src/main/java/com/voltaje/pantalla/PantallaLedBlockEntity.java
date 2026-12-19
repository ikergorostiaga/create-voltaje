package com.voltaje.pantalla;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Lo que muestra una pantalla LED: el texto, su color y la velocidad a la que se desliza (0 = quieto). */
public class PantallaLedBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int MAX_TEXTO = 64, MAX_GRUPO = 256;
    public static final String[] VELOCIDADES = { "Quieto", "Lento", "Normal", "Rápido" };

    private String texto = "";
    private int color = DyeColor.ORANGE.getTextColor();
    private int velocidad = 2;

    public PantallaLedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public String getTexto() {
        return texto;
    }

    public int getColor() {
        return color;
    }

    public int getVelocidad() {
        return velocidad;
    }

    public void aplicar(String t, int c, int v) {
        texto = t.length() > MAX_TEXTO ? t.substring(0, MAX_TEXTO) : t;
        color = c & 0xFFFFFF;
        velocidad = Math.max(0, Math.min(3, v));
        setChanged();
        sendData();
        if (level != null)
            BloqueConBE.activa(level, worldPosition, !texto.isBlank());
    }

    /** Hacia dónde está "la derecha" para quien mira la pantalla de frente. */
    public static Direction derecha(Direction facing) {
        return facing.getCounterClockWise();
    }

    static boolean misma(Level level, BlockPos p, Direction facing) {
        BlockState st = level.getBlockState(p);
        return st.getBlock() instanceof PantallaLedBlock && st.getValue(PantallaLedBlock.FACING) == facing;
    }

    /** Todas las pantallas que se tocan con esta en el mismo plano y mirando al mismo lado. */
    public static List<BlockPos> grupo(Level level, BlockPos pos) {
        List<BlockPos> res = new ArrayList<>();
        BlockState st = level.getBlockState(pos);
        if (!(st.getBlock() instanceof PantallaLedBlock))
            return res;
        Direction f = st.getValue(PantallaLedBlock.FACING), d = derecha(f);
        Direction[] vecinos = { Direction.UP, Direction.DOWN, d, d.getOpposite() };
        Set<BlockPos> vistos = new HashSet<>();
        ArrayDeque<BlockPos> cola = new ArrayDeque<>();
        cola.add(pos.immutable());
        vistos.add(pos.immutable());
        while (!cola.isEmpty() && res.size() < MAX_GRUPO) {
            BlockPos p = cola.poll();
            res.add(p);
            for (Direction dir : vecinos) {
                BlockPos q = p.relative(dir);
                if (vistos.add(q) && misma(level, q, f))
                    cola.add(q);
            }
        }
        return res;
    }

    /**
     * Si esta pantalla es la esquina de arriba a la izquierda de su grupo, el tamaño del rectángulo que dibuja
     * {ancho, alto}; si no, null (la dibuja otra).
     */
    public int[] rectangulo() {
        if (level == null)
            return null;
        BlockState st = getBlockState();
        if (!(st.getBlock() instanceof PantallaLedBlock))
            return null;
        Direction f = st.getValue(PantallaLedBlock.FACING), d = derecha(f);
        if (misma(level, worldPosition.relative(d.getOpposite()), f) || misma(level, worldPosition.above(), f))
            return null;
        int ancho = 1, alto = 1;
        while (ancho < 32 && misma(level, worldPosition.relative(d, ancho), f))
            ancho++;
        while (alto < 32 && misma(level, worldPosition.below(alto), f))
            alto++;
        return new int[] { ancho, alto };
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Pantalla LED").withStyle(ChatFormatting.WHITE));
        if (texto.isBlank())
            tooltip.add(Component.literal("    Sin texto: clic derecho para escribir").withStyle(ChatFormatting.GRAY));
        else {
            tooltip.add(Component.literal("    \"" + texto + "\"").withStyle(s -> s.withColor(color)));
            tooltip.add(Component.literal("    Movimiento: " + VELOCIDADES[velocidad]).withStyle(ChatFormatting.GRAY));
        }
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putString("Texto", texto);
        tag.putInt("Color", color);
        tag.putInt("Velocidad", velocidad);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        texto = tag.getString("Texto");
        color = tag.contains("Color") ? tag.getInt("Color") : DyeColor.ORANGE.getTextColor();
        velocidad = tag.contains("Velocidad") ? tag.getInt("Velocidad") : 2;
    }
}
