package com.voltaje.infeccion.cura;

import java.util.List;

import com.voltaje.infeccion.AparatoBlockEntity;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.mal.Contagio;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** El arco de descontaminación: al pasar por debajo te rocía y te quita la infección que acabas de coger. Lo que ya está muy dentro, no. */
public class ArcoBlockEntity extends AparatoBlockEntity {

    public static final int GASTO = 200, HASTA = 40;
    private int alguien = 0;

    public ArcoBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState st) {
        super(t, p, st, 40_000, 1000);
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        if (ticks % 4 == 0) {
            List<LivingEntity> hay = l.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).expandTowards(0, 1.4, 0).inflate(0.1), LivingEntity::isAlive);
            alguien = hay.isEmpty() ? Math.max(0, alguien - 4) : 16;
            if (!hay.isEmpty() && fe() >= GASTO * 4) {
                for (LivingEntity e : hay) {
                    // hasta un cuarenta por ciento lo limpia entero; por encima ya es cosa de la cura
                    if (Contagio.nivel(e) <= HASTA)
                        Contagio.bajar(e, 1.2f, 0);
                    e.removeEffect(InfeccionRegistro.ESPORAS);
                    e.clearFire();
                }
                gastar(GASTO * 4);
            }
        }
        boolean va = alguien > 0 && fe() >= GASTO;
        if (va && ticks % 14 == 0)
            l.playSound(null, worldPosition, InfeccionRegistro.SON_ROCIO.get(), SoundSource.BLOCKS, 0.7f, 1.1f);
        return va;
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide && marcha)
            for (int i = 0; i < 6; i++) {
                double y = 0.3 + level.random.nextDouble() * 1.6, lado = level.random.nextBoolean() ? 1 : -1;
                boolean x = getBlockState().getValue(com.voltaje.infeccion.AparatoBlock.FRENTE).getAxis() == net.minecraft.core.Direction.Axis.Z;
                double dx = x ? lado * 0.62 : level.random.nextGaussian() * 0.15, dz = x ? level.random.nextGaussian() * 0.15 : lado * 0.62;
                level.addParticle(i % 3 == 0 ? ParticleTypes.SPLASH : ParticleTypes.CLOUD, worldPosition.getX() + 0.5 + dx, worldPosition.getY() + y, worldPosition.getZ() + 0.5 + dz, x ? -lado * 0.09 : 0, 0.01, x ? 0 : -lado * 0.09);
            }
    }

    @Override
    public String nombre() {
        return "Arco de descontaminación";
    }

    @Override
    protected String estado() {
        return marcha ? "Rociando" : fe() < GASTO ? "Sin energía" : "Listo";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    Quita la infección por debajo del " + HASTA + " %").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(1).expandTowards(0, 1.5, 0);
    }
}
