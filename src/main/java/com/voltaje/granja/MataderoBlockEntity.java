package com.voltaje.granja;

import java.util.List;

import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/**
 * Matadero de monstruos: golpea a los monstruos que tiene encima (como si fuera un jugador, así sueltan
 * todo y dan experiencia), recoge lo que sueltan y guarda la experiencia. Clic derecho: te la da.
 */
public class MataderoBlockEntity extends MaquinaGranja {

    private int timer = 0;
    private int experiencia = 0;

    public MataderoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 50_000, 0, 9);
    }

    private AABB zona() {
        int r = VoltajeConfig.get(VoltajeConfig.MATADERO_RADIO) + extraArea();
        return new AABB(worldPosition.getX() - r, worldPosition.getY() + 1, worldPosition.getZ() - r,
                worldPosition.getX() + r + 1, worldPosition.getY() + 4, worldPosition.getZ() + r + 1);
    }

    @Override
    protected void trabajar(ServerLevel level) {
        AABB zona = zona();
        // Recoger lo que hay por el suelo y la experiencia
        if (level.getGameTime() % 5 == 0) {
            for (ItemEntity it : level.getEntitiesOfClass(ItemEntity.class, zona, ItemEntity::isAlive)) {
                ItemStack resto = meterEnSalidas(it.getItem());
                if (resto.isEmpty())
                    it.discard();
                else
                    it.setItem(resto);
            }
            for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, zona.inflate(1), ExperienceOrb::isAlive)) {
                experiencia += orb.getValue();
                orb.discard();
                setChanged();
            }
        }
        // La experiencia pasa sola a un banco de experiencia pegado
        if (experiencia > 0 && level.getGameTime() % 20 == 0)
            for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values())
                if (level.getBlockEntity(worldPosition.relative(d)) instanceof com.voltaje.xp.BancoXpBlockEntity banco) {
                    experiencia = banco.meterXp(experiencia);
                    setChanged();
                    if (experiencia <= 0)
                        break;
                }
        if (++timer < 10)
            return;
        timer = 0;
        int fe = VoltajeConfig.get(VoltajeConfig.MATADERO_FE_POR_GOLPE);
        List<LivingEntity> bichos = level.getEntitiesOfClass(LivingEntity.class, zona,
                e -> e instanceof Enemy && e.isAlive() && !e.getType().is(Tags.EntityTypes.BOSSES));
        trabajando = !bichos.isEmpty() && tieneEnergia(fe);
        if (!trabajando)
            return;
        FakePlayer jugador = FakePlayerFactory.getMinecraft(level);
        jugador.setPos(worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5);
        float dano = (float) VoltajeConfig.get(VoltajeConfig.MATADERO_DANO);
        boolean golpe = false;
        for (LivingEntity e : bichos) {
            if (!gastar(fe))
                break;
            e.invulnerableTime = 0;
            e.hurt(level.damageSources().playerAttack(jugador), dano);
            golpe = true;
        }
        if (golpe)
            level.playSound(null, worldPosition, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.BLOCKS, 0.5f, 1.3f);
    }

    @Override
    public void alAbrir(Player player) {
        if (experiencia > 0) {
            player.giveExperiencePoints(experiencia);
            experiencia = 0;
            setChanged();
            player.level().playSound(null, worldPosition, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.6f, 1f);
        }
    }

    @Override
    protected String nombre() {
        return "Matadero de monstruos";
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Experiencia guardada: " + experiencia + " (clic derecho para cogerla)")
                .withStyle(ChatFormatting.GREEN));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Experiencia", experiencia);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        experiencia = tag.getInt("Experiencia");
    }
}
