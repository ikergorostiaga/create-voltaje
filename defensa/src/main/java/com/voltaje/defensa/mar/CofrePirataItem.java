package com.voltaje.defensa.mar;

import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.ItemConTexto;
import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/** El cofre que sueltan los barcos piratas al hundirse: se abre en la mano y da su tesoro. */
public class CofrePirataItem extends ItemConTexto {

    /** data/voltaje_defensa/loot_table/cofre_pirata.json */
    public static final ResourceKey<LootTable> TESORO = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "cofre_pirata"));

    public CofrePirataItem(Properties p) {
        super(p, "El tesoro de un barco pirata", "Clic derecho para abrirlo");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (level instanceof ServerLevel server) {
            abrir(server, p);
            s.consume(1, p);
            p.getCooldowns().addCooldown(this, 12);
        }
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    private static void abrir(ServerLevel server, Player p) {
        LootParams params = new LootParams.Builder(server).withParameter(LootContextParams.ORIGIN, p.position()).withLuck(p.getLuck()).create(LootContextParamSets.CHEST);
        for (ItemStack x : server.getServer().reloadableRegistries().getLootTable(TESORO).getRandomItems(params))
            p.getInventory().placeItemBackInInventory(x);
        Vec3 d = p.getEyePosition().add(p.getLookAngle().scale(1.1)).add(0, -0.3, 0);
        server.sendParticles(ParticleTypes.WAX_ON, d.x, d.y, d.z, 24, 0.3, 0.25, 0.3, 0.6);
        server.sendParticles(ParticleTypes.FIREWORK, d.x, d.y, d.z, 10, 0.1, 0.1, 0.1, 0.08);
        server.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.CHEST_OPEN, SoundSource.PLAYERS, 1, 0.9f);
        server.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, 1.5f);
        server.playSound(null, p.getX(), p.getY(), p.getZ(), DefensaRegistro.SON_PIRATA.get(), SoundSource.PLAYERS, 0.5f, 1.2f);
    }
}
