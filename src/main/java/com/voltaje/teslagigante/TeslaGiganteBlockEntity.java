package com.voltaje.teslagigante;

import java.util.Comparator;
import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeConfig;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Bobina Tesla gigante: base + espiras apiladas encima + toroide arriba del todo. Cuantas más espiras, más
 * alcance. Lanza rayos a los monstruos y carga los objetos de los jugadores que estén cerca.
 */
public class TeslaGiganteBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, BloqueConBE.Usable {

    private final MotorEnergyStorage energy = new MotorEnergyStorage(2_000_000, 100_000);
    private boolean formado = false, activa = false;
    private int espiras = 0, radio = 0, timer = 0;
    private String fallo = "";

    public TeslaGiganteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public boolean activa() {
        return activa;
    }

    /** Altura del toroide sobre la base. */
    public int alturaToroide() {
        return espiras + 1;
    }

    public int radio() {
        return radio;
    }

    private void comprobar() {
        int n = 0;
        BlockPos p = worldPosition.above();
        while (n < 16 && level.getBlockState(p).is(VoltajeBlocks.ESPIRA_TESLA.get())) {
            n++;
            p = p.above();
        }
        int min = VoltajeConfig.get(VoltajeConfig.TESLA_G_MIN_ESPIRAS);
        boolean ok;
        if (n < min) {
            fallo = "Necesita al menos " + min + " espiras encima (tiene " + n + ")";
            ok = false;
        } else if (!level.getBlockState(p).is(VoltajeBlocks.TOROIDE_TESLA.get())) {
            fallo = "Falta el toroide encima de las espiras";
            ok = false;
        } else {
            fallo = "";
            ok = true;
        }
        espiras = ok ? Math.min(n, 8) : n;
        radio = ok ? VoltajeConfig.get(VoltajeConfig.TESLA_G_RADIO_BASE) + 4 * espiras : 0;
        formado = ok;
    }

    private void encender(boolean si) {
        BloqueConBE.activa(level, worldPosition, si);
        for (int i = 1; i <= espiras + 1; i++) {
            BlockPos p = worldPosition.above(i);
            BlockState st = level.getBlockState(p);
            if (st.hasProperty(BloqueConBE.ACTIVA) && st.getValue(BloqueConBE.ACTIVA) != si)
                level.setBlock(p, st.setValue(BloqueConBE.ACTIVA, si), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        timer++;
        if (timer % 20 == 1)
            comprobar();
        boolean antes = activa;
        activa = formado && !level.hasNeighborSignal(worldPosition) && energy.getEnergyStored() > 0;
        if (activa && timer % 20 == 0)
            rayos(server);
        if (activa && timer % 10 == 5)
            cargar();
        if (antes != activa) {
            encender(activa);
            sendData();
        }
        if (timer % 20 == 0)
            sendData();
        setChanged();
    }

    private Vec3 punta() {
        return Vec3.atCenterOf(worldPosition.above(alturaToroide())).add(0, 0.3, 0);
    }

    private void rayos(ServerLevel server) {
        int coste = VoltajeConfig.get(VoltajeConfig.TESLA_G_FE_RAYO);
        Vec3 desde = punta();
        List<Mob> mobs = level.getEntitiesOfClass(Mob.class, new AABB(desde, desde).inflate(radio),
                m -> m instanceof Enemy && m.isAlive() && m.distanceToSqr(desde) <= (double) radio * radio);
        mobs.sort(Comparator.comparingDouble(m -> m.distanceToSqr(desde)));
        int n = 0;
        for (Mob m : mobs) {
            if (n >= 3 || energy.getEnergyStored() < coste)
                break;
            energy.consume(coste);
            m.hurt(level.damageSources().lightningBolt(), VoltajeConfig.get(VoltajeConfig.TESLA_G_DANO));
            Vec3 hasta = m.position().add(0, m.getBbHeight() / 2, 0);
            Vec3 paso = hasta.subtract(desde);
            int puntos = (int) Math.max(6, paso.length() * 3);
            for (int i = 0; i <= puntos; i++) {
                double t = i / (double) puntos;
                Vec3 q = desde.add(paso.scale(t)).add((level.random.nextDouble() - 0.5) * 0.4, (level.random.nextDouble() - 0.5) * 0.4,
                        (level.random.nextDouble() - 0.5) * 0.4);
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, q.x, q.y, q.z, 1, 0, 0, 0, 0);
            }
            n++;
        }
        if (n > 0)
            level.playSound(null, worldPosition.above(alturaToroide()), com.voltaje.sonido.VoltajeSonidos.CHISPAZO.get(), SoundSource.BLOCKS, 1.2f, 0.7f + level.random.nextFloat() * 0.3f);
    }

    private void cargar() {
        int porJugador = VoltajeConfig.get(VoltajeConfig.TESLA_G_CARGA);
        Vec3 desde = punta();
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(desde, desde).inflate(radio),
                pl -> pl.distanceToSqr(desde) <= (double) radio * radio)) {
            int queda = Math.min(porJugador, energy.getEnergyStored());
            for (int i = 0; i < p.getInventory().getContainerSize() && queda > 0; i++) {
                ItemStack s = p.getInventory().getItem(i);
                if (s.isEmpty())
                    continue;
                IEnergyStorage e = s.getCapability(Capabilities.EnergyStorage.ITEM);
                if (e == null || !e.canReceive())
                    continue;
                int dado = e.receiveEnergy(queda, false);
                energy.consume(dado);
                queda -= dado;
            }
        }
    }

    @Override
    public void usar(Player player, boolean agachado) {
        comprobar();
        player.displayClientMessage(Component.literal(formado ? "Bobina Tesla gigante: " + espiras + " espiras, alcance " + radio + " bloques"
                : "Bobina Tesla gigante sin montar: " + fallo), true);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Bobina Tesla gigante").withStyle(ChatFormatting.WHITE));
        if (!formado)
            tooltip.add(Component.literal("    " + (fallo.isEmpty() ? "Sin montar" : fallo)).withStyle(ChatFormatting.RED));
        else {
            tooltip.add(Component.literal("    " + espiras + " espiras: alcance " + radio + " bloques").withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.literal(activa ? "    En marcha" : "    Parada").withStyle(activa ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
        }
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        if (clientPacket) {
            tag.putBoolean("Formado", formado);
            tag.putBoolean("Activa", activa);
            tag.putInt("Espiras", espiras);
            tag.putInt("Radio", radio);
            tag.putString("Fallo", fallo);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        if (clientPacket) {
            formado = tag.getBoolean("Formado");
            activa = tag.getBoolean("Activa");
            espiras = tag.getInt("Espiras");
            radio = tag.getInt("Radio");
            fallo = tag.getString("Fallo");
        }
    }
}
