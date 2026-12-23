package com.voltaje.defensa.torreta;

import com.voltaje.defensa.asalto.AsaltoEntity;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.proyectil.MisilEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Torreta antiaérea: lanza misiles que persiguen a los que vuelan (phantoms, ghasts, blazes, vex, wither...). */
public class AntiaereaBlockEntity extends TorretaBase {

    public AntiaereaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 100_000, 1);
    }

    public static boolean vuela(LivingEntity e) {
        return e.isAlive() && (e instanceof FlyingMob || e instanceof AsaltoEntity a && a.enParacaidas() || e instanceof Blaze || e instanceof Vex || e instanceof WitherBoss
                || e instanceof EnderDragon || e instanceof Player p && (p.isFallFlying() || p.getAbilities().flying));
    }

    @Override
    protected String nombre() {
        return "Torreta antiaérea";
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return stack.is(DefensaItems.MISIL.get());
    }

    @Override
    protected int radioBase() {
        return 48;
    }

    @Override
    protected int cadencia() {
        return 40;
    }

    @Override
    protected int fePorDisparo() {
        return 800;
    }

    @Override
    protected float danoBase() {
        return 20;
    }

    @Override
    public int disparos() {
        return enHueco();
    }

    @Override
    protected void gastarMunicion() {
        quitarDelHueco();
    }

    @Override
    protected boolean alcanza(LivingEntity e) {
        return vuela(e) && seVe(e);
    }

    @Override
    protected void disparar(ServerLevel level, LivingEntity e) {
        Vec3 b = boca(e);
        MisilEntity m = new MisilEntity(DefensaRegistro.MISIL.get(), level);
        m.lanzar(b, e, dano(), getDueno());
        level.addFreshEntity(m);
        level.sendParticles(ParticleTypes.CLOUD, b.x, b.y, b.z, 10, 0.2, 0.1, 0.2, 0.05);
        level.playSound(null, worldPosition, DefensaRegistro.SON_MISIL.get(), SoundSource.BLOCKS, 1.2f, 1f);
    }
}
