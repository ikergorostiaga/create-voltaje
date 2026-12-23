package com.voltaje.defensa.nucleo;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.asalto.TitanEntity;
import com.voltaje.defensa.cuartel.SoldadoEntity;
import com.voltaje.defensa.senuelo.IrAlSenueloGoal;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** Enseña a los enemigos de las oleadas a ir al núcleo, y avisa al núcleo cuando mueren. */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID)
public class NucleoEventos {

    /** También al volver a cargar el mundo: los objetivos de los monstruos no se guardan. */
    @SubscribeEvent
    public static void alAparecer(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof PathfinderMob m))
            return;
        // al Coloso no le engaña un holograma
        if (m instanceof Enemy && !(m instanceof ColosoEntity || m instanceof TitanEntity))
            m.goalSelector.addGoal(1, new IrAlSenueloGoal(m));
        // el gusano y el Titán se mueven a su manera
        if (m instanceof GusanoEntity || m instanceof TitanEntity)
            return;
        if (m.getPersistentData().contains(Oleadas.ETIQUETA)) {
            // los soldados robot también les llaman la atención
            if (m instanceof net.minecraft.world.entity.monster.Monster && !(m instanceof MedicoEntity || m instanceof SaboteadorEntity || m instanceof net.minecraft.world.entity.monster.Creeper))
                m.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(m, SoldadoEntity.class, 10, true, false, s -> s.distanceToSqr(m) < 12 * 12));
            m.goalSelector.addGoal(3, new IrAlNucleoGoal(m, BlockPos.of(m.getPersistentData().getLong(Oleadas.ETIQUETA))));
        }
    }

    /** La burbuja de los Escuderos para las balas de las torretas y las flechas que vienen de fuera. */
    @SubscribeEvent
    public static void alRecibirDano(LivingIncomingDamageEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide || !(e instanceof Enemy))
            return;
        DamageSource s = event.getSource();
        boolean flecha = s.is(DamageTypeTags.IS_PROJECTILE);
        if (!flecha && !s.is(Danos.TORRETA))
            return;
        for (EscuderoEntity x : e.level().getEntitiesOfClass(EscuderoEntity.class, e.getBoundingBox().inflate(EscuderoEntity.RADIO),
                y -> y.isAlive() && y.getEscudo() > 0 && y.distanceToSqr(e) < EscuderoEntity.RADIO * EscuderoEntity.RADIO)) {
            // el que dispara desde dentro de la burbuja, acierta
            if (flecha && s.getEntity() != null && s.getEntity().distanceToSqr(x) < EscuderoEntity.RADIO * EscuderoEntity.RADIO)
                continue;
            float pasa = x.absorber(event.getAmount());
            if (pasa <= 0) {
                event.setCanceled(true);
                return;
            }
            event.setAmount(pasa);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void alMorir(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide || !(event.getEntity() instanceof Mob m)
                || !m.getPersistentData().contains(Oleadas.ETIQUETA))
            return;
        BlockPos p = BlockPos.of(m.getPersistentData().getLong(Oleadas.ETIQUETA));
        if (m.level().isLoaded(p) && m.level().getBlockEntity(p) instanceof NucleoBlockEntity n)
            n.haCaido(m);
    }

    /** Las explosiones pegadas al núcleo (los zapadores) le quitan vida, aunque no lo rompan. */
    @SubscribeEvent
    public static void alExplotar(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide)
            return;
        var c = event.getExplosion().center();
        for (BlockPos p : NucleoBlockEntity.activos(event.getLevel()).toArray(new BlockPos[0]))
            if (p.getCenter().distanceToSqr(c) < 36 && event.getLevel().getBlockEntity(p) instanceof NucleoBlockEntity n && n.enCurso())
                n.danar(20);
    }
}
