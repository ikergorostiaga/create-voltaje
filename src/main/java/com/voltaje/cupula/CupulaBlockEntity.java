package com.voltaje.cupula;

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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Cúpula de fuerza: el generador con amplificadores alrededor crea una burbuja que echa a los monstruos y
 * para las flechas y bolas de fuego que vienen de fuera. Cada amplificador la hace 2 bloques más grande.
 */
public class CupulaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, BloqueConBE.Usable {

    private final MotorEnergyStorage energy = new MotorEnergyStorage(1_000_000, 50_000);
    private boolean activa = false;
    private int radio = 0, amplificadores = 0, timer = 0;
    /** Para que la burbuja crezca poco a poco al encenderse (solo en el cliente). */
    public float tamano, tamanoAntes;

    public CupulaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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

    public int radio() {
        return radio;
    }

    private void comprobar() {
        int n = 0;
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -1; dz <= 1; dz++)
                if ((dx != 0 || dz != 0) && level.getBlockState(worldPosition.offset(dx, 0, dz)).is(VoltajeBlocks.AMPLIFICADOR_CUPULA.get()))
                    n++;
        amplificadores = n;
        radio = VoltajeConfig.get(VoltajeConfig.CUPULA_RADIO_BASE) + 2 * n;
    }

    private int gasto() {
        return radio * VoltajeConfig.get(VoltajeConfig.CUPULA_FE_POR_BLOQUE);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            tamanoAntes = tamano;
            tamano = activa ? Math.min(1f, tamano + 0.04f) : Math.max(0f, tamano - 0.08f);
            return;
        }
        timer++;
        if (timer % 20 == 1)
            comprobar();
        boolean antes = activa;
        activa = !level.hasNeighborSignal(worldPosition) && energy.getEnergyStored() >= gasto();
        if (activa) {
            energy.consume(gasto());
            proteger((ServerLevel) level);
        }
        if (antes != activa) {
            BloqueConBE.activa(level, worldPosition, activa);
            level.playSound(null, worldPosition, activa ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE,
                    SoundSource.BLOCKS, 1f, 1.4f);
            sendData();
        }
        if (timer % 20 == 0)
            sendData();
        setChanged();
    }

    private void proteger(ServerLevel server) {
        Vec3 c = Vec3.atCenterOf(worldPosition);
        double r = radio;
        AABB zona = new AABB(c, c).inflate(r + 3);
        // monstruos: fuera de la burbuja
        if (timer % 2 == 0)
            for (Mob m : level.getEntitiesOfClass(Mob.class, zona, m -> m instanceof Enemy && m.isAlive())) {
                Vec3 d = m.position().subtract(c);
                double dist = d.length();
                if (dist > r + 1)
                    continue;
                Vec3 fuera = dist < 0.01 ? new Vec3(1, 0, 0) : d.scale(1 / dist);
                m.setDeltaMovement(m.getDeltaMovement().scale(0.2).add(fuera.x * 0.7, 0.25, fuera.z * 0.7));
                m.hurtMarked = true;
                if (timer % 20 == 0) {
                    m.hurt(level.damageSources().magic(), 1f);
                    server.sendParticles(ParticleTypes.ELECTRIC_SPARK, m.getX(), m.getY() + 1, m.getZ(), 6, 0.3, 0.5, 0.3, 0.05);
                }
            }
        // proyectiles que vienen de fuera (no los de los jugadores)
        for (Projectile p : level.getEntitiesOfClass(Projectile.class, zona)) {
            Entity dueno = p.getOwner();
            if (dueno instanceof Player)
                continue;
            double dist = p.position().distanceTo(c);
            if (dist <= r + 1.5 && dist >= r - 2.5) {
                server.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY(), p.getZ(), 5, 0.1, 0.1, 0.1, 0.02);
                level.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.BLOCKS, 0.6f, 1.5f);
                p.discard();
            }
        }
    }

    @Override
    public void usar(Player player, boolean agachado) {
        comprobar();
        player.displayClientMessage(Component.literal("Cúpula de fuerza: " + amplificadores + " amplificadores, radio " + radio
                + " bloques, gasta " + gasto() + " FE/t"), true);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Cúpula de fuerza").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    Radio: " + radio + " bloques (" + amplificadores + " amplificadores)").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal(activa ? "    Encendida: " + gasto() + " FE/t" : "    Apagada (necesita " + gasto() + " FE/t)")
                .withStyle(activa ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        if (clientPacket) {
            tag.putBoolean("Activa", activa);
            tag.putInt("Radio", radio);
            tag.putInt("Amplificadores", amplificadores);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        if (clientPacket) {
            activa = tag.getBoolean("Activa");
            radio = tag.getInt("Radio");
            amplificadores = tag.getInt("Amplificadores");
        }
    }
}
