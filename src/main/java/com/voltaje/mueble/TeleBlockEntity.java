package com.voltaje.mueble;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.Logros;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** El canal que tiene puesto una tele. Todas las de la misma pantalla llevan el mismo. */
public class TeleBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, BloqueConBE.Usable {

    /** Los que tienen dibujo propio (tele_0.png, tele_1.png...); el del tiempo pone además el tiempo que hace de verdad. */
    public static final String[] CANALES = { "Dibujos", "El tiempo", "Acuario", "Chimenea", "Paisajes", "Espacio" };
    public static final int TIEMPO = 1, ACUARIO = 2, CHIMENEA = 3;
    private static final int MAX = 144;

    private int canal = 0;
    private boolean conRedstone = false;
    /** Solo en el cliente: cuándo se encendió o cambió de canal (para la nieve). */
    private int reloj = 0, cambio = -100;

    public TeleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public int getCanal() {
        return canal;
    }

    public boolean encendida() {
        return getBlockState().getValue(BloqueConBE.ACTIVA);
    }

    public float reloj(float pt) {
        return reloj + pt;
    }

    /** Ticks desde el último cambio de canal. */
    public float edadCambio(float pt) {
        return reloj - cambio + pt;
    }

    private static boolean misma(Level level, BlockPos p, Direction f) {
        BlockState st = level.getBlockState(p);
        return st.getBlock() instanceof TeleBlock && st.getValue(TeleBlock.FACING) == f;
    }

    private Direction frente() {
        return getBlockState().getValue(TeleBlock.FACING);
    }

    private List<TeleBlockEntity> grupo() {
        List<TeleBlockEntity> res = new ArrayList<>();
        Direction f = frente(), d = TeleBlock.derecha(f);
        Set<BlockPos> vistos = new HashSet<>(Set.of(worldPosition));
        ArrayDeque<BlockPos> cola = new ArrayDeque<>(vistos);
        while (!cola.isEmpty() && res.size() < MAX) {
            BlockPos p = cola.poll();
            if (level.getBlockEntity(p) instanceof TeleBlockEntity t)
                res.add(t);
            for (Direction dir : new Direction[] { Direction.UP, Direction.DOWN, d, d.getOpposite() })
                if (vistos.add(p.relative(dir)) && misma(level, p.relative(dir), f))
                    cola.add(p.relative(dir));
        }
        return res;
    }

    /** Si es la de arriba a la izquierda, lo que mide la pantalla entera {ancho, alto}; si no, null (la dibuja otra). */
    @org.jetbrains.annotations.Nullable
    public int[] rectangulo() {
        if (level == null || !(getBlockState().getBlock() instanceof TeleBlock))
            return null;
        Direction f = frente(), d = TeleBlock.derecha(f);
        if (misma(level, worldPosition.relative(d.getOpposite()), f) || misma(level, worldPosition.above(), f))
            return null;
        int ancho = 1, alto = 1;
        while (ancho < 16 && misma(level, worldPosition.relative(d, ancho), f))
            ancho++;
        while (alto < 16 && misma(level, worldPosition.below(alto), f))
            alto++;
        return new int[] { ancho, alto };
    }

    @Override
    public void tick() {
        super.tick();
        reloj++;
        if (level == null || !level.isClientSide || !encendida() || rectangulo() == null)
            return;
        // lo que se oye, bajito
        if (canal == CHIMENEA && level.random.nextInt(30) == 0)
            level.playLocalSound(worldPosition, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.7f, 0.9f + level.random.nextFloat() * 0.2f, false);
        else if (canal == ACUARIO && level.random.nextInt(60) == 0)
            level.playLocalSound(worldPosition, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.25f, 1, false);
    }

    /** Clic derecho: el siguiente canal. Agachado: encender o apagar. */
    @Override
    public void usar(Player p, boolean agachado) {
        boolean on = encendida();
        if (agachado || !on)
            poner(!on, canal);
        else
            poner(true, (canal + 1) % CANALES.length);
        level.playSound(null, worldPosition, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.25f, 1.6f);
        p.displayClientMessage(Component.literal(on && agachado ? "Tele apagada" : "Canal " + (canal + 1) + ": " + CANALES[canal]).withStyle(on && agachado ? ChatFormatting.GRAY : ChatFormatting.AQUA), true);
        if (p instanceof ServerPlayer sp && !agachado)
            Logros.dar(sp, "tele");
    }

    private void poner(boolean on, int cual) {
        for (TeleBlockEntity t : grupo()) {
            t.canal = cual;
            BloqueConBE.activa(level, t.worldPosition, on);
            t.setChanged();
            t.sendData();
        }
    }

    /** Una señal la enciende, y al quitarla se apaga. */
    void mirarRedstone() {
        boolean r = level.hasNeighborSignal(worldPosition);
        if (r == conRedstone)
            return;
        conRedstone = r;
        poner(r, canal);
        setChanged();
    }

    /** Una pantalla que se agranda coge el canal de la que ya estaba. */
    @Override
    public void initialize() {
        super.initialize();
        if (level.isClientSide || encendida())
            return;
        for (TeleBlockEntity t : grupo())
            if (t != this && t.encendida()) {
                canal = t.canal;
                BloqueConBE.activa(level, worldPosition, true);
                sendData();
                return;
            }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Tele").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal(encendida() ? "    Canal " + (canal + 1) + ": " + CANALES[canal] : "    Apagada").withStyle(encendida() ? ChatFormatting.AQUA : ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Canal", canal);
        tag.putBoolean("Redstone", conRedstone);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        int c = Math.floorMod(tag.getInt("Canal"), CANALES.length);
        if (c != canal)
            cambio = reloj;
        canal = c;
        conRedstone = tag.getBoolean("Redstone");
    }
}
