package com.voltaje.viaje;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.Logros;
import com.voltaje.TieneEnergia;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;
import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.network.PacketDistributor;

/** Una estación: su nombre, su batería y la compuerta por la que entran y salen los que viajan. */
public class EstacionTuboBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia, BloqueConBE.Usable {

    public static final int MAX_NOMBRE = 24, POR_BLOQUE = 15, MINIMO = 200;
    private static final String[] NOMBRES = { "Casa", "Mina", "Granja", "Taller", "Puerto", "Aldea", "Torre", "Bosque" };

    private final MotorEnergyStorage energy = new MotorEnergyStorage(100_000, 5_000);
    private String nombre = "Estación";
    /** Ticks que le quedan abierta, y cuánto lo está (de 0 a 1; solo en el cliente). */
    private int abierta = 0;
    private float puerta, puertaAntes;

    public EstacionTuboBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public String getNombre() {
        return nombre;
    }

    public void nombrar(String n) {
        n = n.replaceAll("[\\p{Cntrl}§]", "").strip();
        nombre = n.isEmpty() ? "Estación" : n.length() > MAX_NOMBRE ? n.substring(0, MAX_NOMBRE) : n;
        setChanged();
        sendData();
    }

    /** El que tenga el objeto (de un yunque) o uno cualquiera, para que no se llamen todas igual. */
    void nombrePorDefecto(ItemStack stack) {
        Component c = stack.get(DataComponents.CUSTOM_NAME);
        nombrar(c != null ? c.getString() : NOMBRES[level.random.nextInt(NOMBRES.length)] + " " + (1 + level.random.nextInt(99)));
    }

    public Direction frente() {
        return getBlockState().getValue(EstacionTuboBlock.FACING);
    }

    /** De 0 (cerrada) a 1 (abierta). */
    public float puerta(float pt) {
        return Mth.lerp(pt, puertaAntes, puerta);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            puertaAntes = puerta;
            if (abierta > 0)
                abierta--;
            puerta = Mth.clamp(puerta + (abierta > 0 ? 0.25f : -0.12f), 0, 1);
            return;
        }
        if (level.getGameTime() % 20 == 0) {
            BloqueConBE.activa(level, worldPosition, energy.getEnergyStored() >= MINIMO);
            sendData();
        }
    }

    /** Abre la compuerta un momento, con el soplido del aire. */
    public void soplar(boolean sale) {
        if (!(level instanceof ServerLevel server))
            return;
        level.blockEvent(worldPosition, getBlockState().getBlock(), 1, 0);
        server.playSound(null, worldPosition, sale ? VoltajeSonidos.TUBO_SALIDA.get() : VoltajeSonidos.TUBO_LLEGADA.get(), SoundSource.BLOCKS, 1.4f, 1f);
        Vec3 d = Vec3.atLowerCornerOf(frente().getNormal()), c = worldPosition.getCenter().add(d.scale(0.7));
        server.sendParticles(ParticleTypes.CLOUD, c.x, c.y, c.z, 14, 0.2, 0.2, 0.2, 0.08);
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id != 1)
            return super.triggerEvent(id, param);
        abierta = 16;
        return true;
    }

    public static int coste(int bloques) {
        return Math.max(MINIMO, bloques * POR_BLOQUE);
    }

    /** Clic derecho: la lista de destinos. */
    @Override
    public void usar(Player p, boolean agachado) {
        if (p instanceof ServerPlayer sp && !sp.isPassenger())
            PacketDistributor.sendToPlayer(sp, new EstacionPayload(worldPosition, nombre, energy.getEnergyStored(), RutaTubo.destinos(level, worldPosition).stream()
                    .map(d -> new EstacionPayload.Linea(d.pos(), d.nombre(), d.bloques())).toList()));
    }

    /** Dónde aparece el que sale por aquí, o null si no cabe. */
    @org.jetbrains.annotations.Nullable
    public BlockPos salida() {
        BlockPos p = worldPosition.relative(frente());
        for (BlockPos q : frente() == Direction.DOWN ? new BlockPos[] { p.below() } : new BlockPos[] { p, p.below() })
            if (libre(q) && libre(q.above()))
                return q;
        return null;
    }

    private boolean libre(BlockPos p) {
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty();
    }

    public void viajar(ServerPlayer p, BlockPos a) {
        if (!(level instanceof ServerLevel server) || p.isPassenger() || p.isSpectator())
            return;
        RutaTubo.Destino d = RutaTubo.destinos(level, worldPosition).stream().filter(x -> x.pos().equals(a)).findFirst().orElse(null);
        String fallo = null;
        if (d == null || !(level.getBlockEntity(a) instanceof EstacionTuboBlockEntity fin))
            fallo = "Ya no se puede llegar a esa estación";
        else if (fin.salida() == null)
            fallo = "La salida de " + d.nombre() + " está tapada";
        else if (energy.getEnergyStored() < coste(d.bloques()) && !p.isCreative())
            fallo = "Falta energía: hacen falta " + coste(d.bloques()) + " FE";
        if (fallo != null) {
            p.displayClientMessage(Component.literal(fallo).withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!p.isCreative())
            energy.consume(coste(d.bloques()));
        ViajeroEntity v = new ViajeroEntity(server, d.camino());
        server.addFreshEntity(v);
        p.startRiding(v, true);
        soplar(true);
        if (d.bloques() >= 100)
            Logros.dar(p, "tubo_viaje");
        setChanged();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Estación: " + nombre).withStyle(ChatFormatting.WHITE));
        boolean on = energy.getEnergyStored() >= MINIMO;
        tooltip.add(Component.literal(on ? "    Lista para viajar" : "    Sin energía").withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putString("Nombre", nombre);
        tag.putInt("Energy", energy.getEnergyStored());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Nombre"))
            nombre = tag.getString("Nombre");
        energy.setEnergy(tag.getInt("Energy"));
    }
}
