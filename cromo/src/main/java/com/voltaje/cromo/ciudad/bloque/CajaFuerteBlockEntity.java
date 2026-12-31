package com.voltaje.cromo.ciudad.bloque;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.ciudad.Busqueda;
import com.voltaje.cromo.ciudad.CiudadItems;
import com.voltaje.cromo.ciudad.Encargos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Lo que lleva forzada la caja, quién la fuerza y cuándo se vuelve a llenar. */
public class CajaFuerteBlockEntity extends BlockEntity {

    /** Diez segundos al lado, y tres días hasta que la vuelven a llenar. */
    public static final int TARDA = 200;
    private static final long LLENA = 72_000;

    private int va = 0;
    private long vacia = -1;
    @Nullable
    private UUID quien;

    public CajaFuerteBlockEntity(BlockEntityType<?> tipo, BlockPos pos, BlockState st) {
        super(tipo, pos, st);
    }

    public boolean vacia() {
        return vacia >= 0;
    }

    void forzar(ServerPlayer p) {
        if (vacia()) {
            p.displayClientMessage(Component.literal("Ya la han vaciado. Tardarán en volver a llenarla").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (va > 0)
            return;
        va = 1;
        quien = p.getUUID();
        p.serverLevel().playSound(null, worldPosition, CromoRegistro.SON_ALARMA.get(), SoundSource.BLOCKS, 3, 0.9f);
        Busqueda.delito(p, 2, "Forzar una caja fuerte");
        Encargos.alarma(p, worldPosition);
    }

    void tick(ServerLevel level) {
        if (vacia >= 0 && (level.getGameTime() - vacia > LLENA || level.getGameTime() < vacia)) {
            vacia = -1;
            level.setBlockAndUpdate(worldPosition, getBlockState().setValue(CajaFuerteBlock.ABIERTA, false));
            setChanged();
        }
        if (va <= 0)
            return;
        Player p = quien == null ? null : level.getPlayerByUUID(quien);
        double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 1, z = worldPosition.getZ() + 0.5;
        if (!(p instanceof ServerPlayer sp) || !p.isAlive() || p.distanceToSqr(x, y, z) > 25) {
            if (p != null)
                p.displayClientMessage(Component.literal("Te has alejado: hay que empezar otra vez").withStyle(ChatFormatting.RED), true);
            va = 0;
            return;
        }
        va++;
        Direction d = getBlockState().getValue(CajaFuerteBlock.FACING);
        if (va % 4 == 0)
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x + d.getStepX() * 0.55, y, z + d.getStepZ() * 0.55, 3, 0.15, 0.2, 0.15, 0.1);
        if (va % 20 == 0) {
            int lleno = va * 20 / TARDA;
            p.displayClientMessage(Component.literal("Forzando la caja  ").withStyle(ChatFormatting.YELLOW).append(Component.literal("█".repeat(lleno)).withStyle(ChatFormatting.GREEN))
                    .append(Component.literal("█".repeat(Math.max(0, 20 - lleno))).withStyle(ChatFormatting.DARK_GRAY)), true);
            level.playSound(null, worldPosition, CromoRegistro.SON_FORZAR.get(), SoundSource.BLOCKS, 0.8f, 0.9f + va / (float) TARDA * 0.4f);
        }
        if (va >= TARDA)
            abrir(level, sp, d);
    }

    private void abrir(ServerLevel level, ServerPlayer p, Direction d) {
        va = 0;
        vacia = level.getGameTime();
        level.setBlockAndUpdate(worldPosition, getBlockState().setValue(CajaFuerteBlock.ABIERTA, true));
        setChanged();
        level.playSound(null, worldPosition, CromoRegistro.SON_CAJA.get(), SoundSource.BLOCKS, 1.2f, 1);
        int n = 40 + level.random.nextInt(41);
        for (; n > 0; n -= 10)
            soltar(level, d, CiudadItems.CREDITO.asStack(Math.min(10, n)));
        var tabla = level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, com.voltaje.cromo.VoltajeCromo.rl("chests/caja_fuerte")));
        tabla.getRandomItems(new net.minecraft.world.level.storage.loot.LootParams.Builder(level).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, worldPosition.getCenter())
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST), s -> soltar(level, d, s));
        com.voltaje.cromo.LogrosCromo.dar(p, "caja_fuerte");
        Encargos.caja(p, worldPosition);
    }

    private void soltar(ServerLevel level, Direction d, net.minecraft.world.item.ItemStack s) {
        ItemEntity e = new ItemEntity(level, worldPosition.getX() + 0.5 + d.getStepX() * 0.9, worldPosition.getY() + 0.8, worldPosition.getZ() + 0.5 + d.getStepZ() * 0.9, s);
        e.setDeltaMovement(d.getStepX() * 0.12 + level.random.nextGaussian() * 0.04, 0.15, d.getStepZ() * 0.12 + level.random.nextGaussian() * 0.04);
        level.addFreshEntity(e);
    }

    @Override
    protected void saveAdditional(CompoundTag t, HolderLookup.Provider reg) {
        super.saveAdditional(t, reg);
        t.putLong("Vacia", vacia);
    }

    @Override
    protected void loadAdditional(CompoundTag t, HolderLookup.Provider reg) {
        super.loadAdditional(t, reg);
        vacia = t.contains("Vacia") ? t.getLong("Vacia") : -1;
    }
}
