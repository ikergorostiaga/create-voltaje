package com.voltaje.tesla;

import java.util.Comparator;
import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.VoltajeConfig;
import com.voltaje.gui.HuecoDeCarga;
import com.voltaje.gui.MaquinaConGui;
import net.minecraft.world.Containers;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class TeslaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, MaquinaConGui {

    public static final int CAPACITY = 100_000;
    public static final int MAX_INPUT = 10_000;
    /** Ticks entre rayo y rayo (20 = 1 segundo). */
    public static final int ZAP_COOLDOWN = 20;
    /** Cada cuántos ticks carga los objetos de los jugadores. */
    public static final int CHARGE_INTERVAL = 5;

    private final TeslaEnergy energy = new TeslaEnergy(CAPACITY, MAX_INPUT);
    private int cooldown = 0;
    private int chargeTimer = 0;
    private int syncTimer = 0;
    private int zaps = 0;
    private final HuecoDeCarga carga = new HuecoDeCarga(this::setChanged);

    public TeslaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    private boolean isDisabled() {
        return level != null && level.hasNeighborSignal(worldPosition);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        if (++syncTimer >= 10) {
            syncTimer = 0;
            sendData();
        }
        carga.cargar(Math.min(energy.getEnergyStored(), 10_000), energy::consume);
        if (isDisabled())
            return;

        int range = VoltajeConfig.get(VoltajeConfig.TESLA_RANGE);
        Vec3 top = Vec3.atCenterOf(worldPosition).add(0, 0.5, 0);
        AABB area = new AABB(worldPosition).inflate(range);

        // 1. Rayos a los monstruos
        if (cooldown > 0)
            cooldown--;
        int zapCost = VoltajeConfig.get(VoltajeConfig.TESLA_FE_PER_ZAP);
        if (cooldown == 0 && energy.getEnergyStored() >= zapCost) {
            LivingEntity target = server.getEntitiesOfClass(LivingEntity.class, area,
                            e -> e instanceof Enemy && e.isAlive() && e.distanceToSqr(top) <= range * range)
                    .stream()
                    .min(Comparator.comparingDouble(e -> e.distanceToSqr(top)))
                    .orElse(null);
            if (target != null) {
                energy.consume(zapCost);
                cooldown = ZAP_COOLDOWN;
                zaps++;
                target.hurt(server.damageSources().lightningBolt(), (float) VoltajeConfig.get(VoltajeConfig.TESLA_DAMAGE));
                drawArc(server, top, target.position().add(0, target.getBbHeight() / 2, 0));
                server.playSound(null, worldPosition, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.BLOCKS, 0.4f, 1.6f);
                setChanged();
            }
        }

        // 2. Cargar los objetos eléctricos de los jugadores cercanos
        if (++chargeTimer >= CHARGE_INTERVAL) {
            chargeTimer = 0;
            int perItem = VoltajeConfig.get(VoltajeConfig.TESLA_CHARGE_PER_TICK) * CHARGE_INTERVAL;
            if (perItem > 0 && energy.getEnergyStored() > 0) {
                for (Player player : server.getEntitiesOfClass(Player.class, area,
                        p -> p.distanceToSqr(top) <= range * range)) {
                    boolean charged = false;
                    for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                        ItemStack stack = player.getInventory().getItem(i);
                        if (stack.isEmpty())
                            continue;
                        IEnergyStorage item = stack.getCapability(Capabilities.EnergyStorage.ITEM);
                        if (item == null || !item.canReceive())
                            continue;
                        int given = item.receiveEnergy(Math.min(perItem, energy.getEnergyStored()), false);
                        energy.consume(given);
                        charged |= given > 0;
                    }
                    if (charged && server.random.nextInt(4) == 0)
                        drawArc(server, top, player.position().add(0, 1, 0));
                }
                setChanged();
            }
        }
    }

    // --- Pantalla ---
    @Override
    public int getEnergiaGui() {
        return energy.getEnergyStored();
    }

    @Override
    public int getCapacidadGui() {
        return energy.getMaxEnergyStored();
    }

    @Override
    public IItemHandlerModifiable getItemsGui() {
        return carga;
    }

    public void dropContents() {
        if (level != null)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    carga.getStackInSlot(0));
    }

    /** Dibuja un rayo de chispas en zigzag entre dos puntos. */
    private static void drawArc(ServerLevel level, Vec3 from, Vec3 to) {
        int steps = (int) Math.max(4, from.distanceTo(to) * 4);
        for (int i = 0; i <= steps; i++) {
            Vec3 p = from.lerp(to, i / (double) steps);
            double j = (i == 0 || i == steps) ? 0 : 0.15;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    p.x + (level.random.nextDouble() - 0.5) * j,
                    p.y + (level.random.nextDouble() - 0.5) * j,
                    p.z + (level.random.nextDouble() - 0.5) * j,
                    1, 0, 0, 0, 0);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Bobina Tesla").withStyle(ChatFormatting.WHITE));
        if (isDisabled())
            tooltip.add(Component.literal("    Apagada por redstone").withStyle(ChatFormatting.RED));
        tooltip.add(Component.literal("    Rayos lanzados: " + zaps).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACITY + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Energy", energy.getEnergyStored());
        compound.putInt("Zaps", zaps);
        compound.put("Carga", carga.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        energy.setEnergy(compound.getInt("Energy"));
        zaps = compound.getInt("Zaps");
        if (compound.contains("Carga"))
            carga.deserializeNBT(registries, compound.getCompound("Carga"));
    }

    public static class TeslaEnergy extends EnergyStorage {
        public TeslaEnergy(int capacity, int maxReceive) {
            super(capacity, maxReceive, 0);
        }

        public void consume(int amount) {
            energy = Math.max(0, energy - amount);
        }

        public void setEnergy(int amount) {
            energy = Math.max(0, Math.min(capacity, amount));
        }
    }
}
