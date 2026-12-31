package com.voltaje.cromo.ciber;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** El sillón de inmersión: te duerme, te mete en la red y gasta energía hasta que vuelves. */
public class SillonRedBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    public static final int CAPACIDAD = 1_000_000, ENTRADA = 20_000, FE_TICK = 150;

    private final MotorEnergyStorage energia = new MotorEnergyStorage(CAPACIDAD, ENTRADA);
    /** Quién está conectado desde aquí, y los ticks que hace que no se sabe de él. */
    @Nullable
    private UUID quien;
    private int sinNoticias = 0, reloj = 0, contado = -1;
    private String nombre = "";
    /** Para el dibujo. */
    public int ticks = 0;
    public float gira = 0, giraAntes = 0, brillo = 0, brilloAntes = 0;

    public SillonRedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energia;
    }

    public int fe() {
        return energia.getEnergyStored();
    }

    public boolean ocupado() {
        return quien != null;
    }

    public Direction hacia() {
        return getBlockState().getValue(SillonRedBlock.FACING);
    }

    /** Donde queda sentado el cuerpo. */
    public Vec3 sitio() {
        Direction d = hacia();
        return Vec3.atBottomCenterOf(worldPosition).add(d.getStepX() * 0.62, 0.42, d.getStepZ() * 0.62);
    }

    public void abrir(ServerPlayer p) {
        if (ocupado()) {
            p.displayClientMessage(Component.literal(nombre + " está conectado: no lo toques").withStyle(ChatFormatting.GOLD), true);
            return;
        }
        CiberPayload.panel(p, worldPosition, fe(), CAPACIDAD, false);
    }

    /** Paga la conexión y lo duerme. */
    public void conectar(ServerPlayer p, int nivel, @Nullable Sesion amigo) {
        int cuesta = Sesiones.FE_CONEXION * (nivel + 1);
        String pega = ocupado() ? "El sillón está ocupado" : fe() < cuesta ? "Al sillón le falta energía: " + cuesta + " FE" : null;
        if (pega != null) {
            p.displayClientMessage(Component.literal(pega).withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!Sesiones.conectar(p, this, nivel, amigo))
            return;
        energia.consume(cuesta);
        quien = p.getUUID();
        nombre = p.getGameProfile().getName();
        sinNoticias = 0;
        notifyUpdate();
    }

    /** Lo de cada tick mientras está dentro. Dice que no si ya no le queda. */
    public boolean gastar(ServerPlayer p) {
        sinNoticias = 0;
        if (!p.getUUID().equals(quien)) {
            quien = p.getUUID();
            nombre = p.getGameProfile().getName();
            notifyUpdate();
        }
        if (fe() < FE_TICK)
            return false;
        energia.consume(FE_TICK);
        return true;
    }

    public void alRomper() {
        // el que esté dentro se entera en el siguiente tick, al ver que ya no hay sillón
    }

    @Override
    public void tick() {
        super.tick();
        ticks++;
        if (!(level instanceof ServerLevel)) {
            brilloAntes = brillo;
            brillo += ((ocupado() ? 1 : fe() > 0 ? 0.25f : 0) - brillo) * 0.08f;
            giraAntes = gira;
            gira += brillo * 9;
            return;
        }
        // mientras se duerme todavía no avisa: se le da un margen
        if (quien != null && ++sinNoticias > Sesiones.ENTRADA + 20) {
            quien = null;
            nombre = "";
            notifyUpdate();
        }
        if (++reloj % 10 == 0 && contado != fe()) {
            contado = fe();
            setChanged();
            sendData();
        }
    }

    /** Para las escenas de ayuda y las fotos. */
    public void demo(boolean encendido) {
        quien = encendido ? new UUID(0, 1) : null;
        energia.setEnergy(CAPACIDAD);
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(2);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> t, boolean agachado) {
        t.add(Component.literal("    Sillón de inmersión").withStyle(ChatFormatting.WHITE));
        t.add(Component.literal("    " + (ocupado() ? "Conectado: " + nombre : "Libre")).withStyle(ocupado() ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        t.add(Component.literal("    Energía: " + fe() + " / " + CAPACIDAD + " FE").withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("    Conectado gasta: " + FE_TICK + " FE/t").withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registros, boolean cliente) {
        super.write(tag, registros, cliente);
        tag.putInt("Energia", fe());
        if (cliente && quien != null) {
            tag.putUUID("Quien", quien);
            tag.putString("Nombre", nombre);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registros, boolean cliente) {
        super.read(tag, registros, cliente);
        energia.setEnergy(tag.getInt("Energia"));
        if (cliente) {
            quien = tag.hasUUID("Quien") ? tag.getUUID("Quien") : null;
            nombre = tag.getString("Nombre");
        }
    }
}
