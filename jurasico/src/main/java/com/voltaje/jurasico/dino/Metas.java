package com.voltaje.jurasico.dino;

import java.util.EnumSet;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.jurasico.parque.Vallas;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Lo que hacen los dinosaurios cuando nadie los lleva. */
final class Metas {

    private Metas() {
    }

    static void poner(DinoEntity d, GoalSelector hace, GoalSelector contra) {
        boolean nada = d.especie().nada(), vuela = d.especie().vuela();
        if (!nada)
            hace.addGoal(1, new FloatGoal(d));
        hace.addGoal(2, new Quieto(d));
        hace.addGoal(3, new PanicGoal(d, 1.4) {
            @Override
            public boolean canUse() {
                return d.isBaby() && super.canUse();
            }
        });
        hace.addGoal(3, new Atacar(d));
        hace.addGoal(4, new Criar(d));
        hace.addGoal(5, new Seguir(d));
        hace.addGoal(6, new IrAComer(d));
        if (!nada)
            hace.addGoal(7, new Escapar(d));
        if (vuela)
            hace.addGoal(8, new Volar(d));
        hace.addGoal(9, nada ? new RandomSwimmingGoal(d, 0.8, 20) : new WaterAvoidingRandomStrollGoal(d, 0.65));
        hace.addGoal(10, new LookAtPlayerGoal(d, Player.class, 10));
        hace.addGoal(11, new RandomLookAroundGoal(d));

        contra.addGoal(1, new OwnerHurtByTargetGoal(d) {
            @Override
            public boolean canUse() {
                return !d.isBaby() && !d.porLibre() && super.canUse();
            }
        });
        contra.addGoal(2, new OwnerHurtTargetGoal(d) {
            @Override
            public boolean canUse() {
                return !d.isBaby() && !d.porLibre() && super.canUse();
            }
        });
        contra.addGoal(3, new HurtByTargetGoal(d) {
            @Override
            protected void alertOther(Mob otro, LivingEntity malo) {
                // solo avisa a los de su especie: la manada
                if (otro instanceof DinoEntity o && o.especie() == d.especie() && !o.isBaby() && o.canAttack(malo))
                    super.alertOther(otro, malo);
            }

            @Override
            public boolean canUse() {
                return !d.isBaby() && super.canUse();
            }
        }.setAlertOthers());
        if (d.especie().carnivoro())
            contra.addGoal(4, new NearestAttackableTargetGoal<>(d, LivingEntity.class, 15, true, false, d::presa));
    }

    /** Dormido no hace nada, y si le han dicho que se quede, no se mueve (pero mira). */
    private static class Quieto extends Goal {
        private final DinoEntity d;

        Quieto(DinoEntity d) {
            this.d = d;
            setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return d.dormido() || !d.porLibre() && d.orden() == DinoEntity.QUIETO && d.getTarget() == null && (d.onGround() || d.isInWater());
        }

        @Override
        public void start() {
            d.getNavigation().stop();
        }
    }

    private static class Atacar extends MeleeAttackGoal {
        private final DinoEntity d;

        Atacar(DinoEntity d) {
            super(d, d.especie().nada() ? 2.2 : 1.35, true);
            this.d = d;
        }

        @Override
        public boolean canUse() {
            return !d.dormido() && !d.isVehicle() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !d.dormido() && !d.isVehicle() && super.canContinueToUse();
        }
    }

    /** Los gigantes no pueden acercarse tanto como pide el juego: les basta con tocarse. */
    private static class Criar extends BreedGoal {
        private int juntos = 0;

        Criar(DinoEntity d) {
            super(d, 0.9);
        }

        @Override
        public void start() {
            juntos = 0;
        }

        @Override
        public void tick() {
            super.tick();
            if (partner != null && animal.isInLove() && animal.distanceTo(partner) < animal.getBbWidth() + 2.5 && ++juntos >= adjustedTickDelay(60))
                breed();
        }
    }

    private static class Seguir extends Goal {
        private final DinoEntity d;
        private int espera = 0;

        Seguir(DinoEntity d) {
            this.d = d;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private double lejos() {
            return 5 + d.getBbWidth() * 1.6;
        }

        private boolean vale(@Nullable LivingEntity o) {
            return o != null && !o.isSpectator() && !d.porLibre() && d.orden() == DinoEntity.SEGUIR && !d.isVehicle() && !d.isLeashed();
        }

        @Override
        public boolean canUse() {
            return vale(d.getOwner()) && d.distanceTo(d.getOwner()) > lejos();
        }

        @Override
        public boolean canContinueToUse() {
            return vale(d.getOwner()) && d.distanceTo(d.getOwner()) > lejos() * 0.6;
        }

        @Override
        public void tick() {
            LivingEntity o = d.getOwner();
            if (o == null)
                return;
            d.getLookControl().setLookAt(o, 10, d.getMaxHeadXRot());
            if (--espera > 0)
                return;
            espera = adjustedTickDelay(10);
            double l = d.distanceTo(o);
            if (l > 28 && !d.especie().nada() && o.onGround())
                d.tryToTeleportToOwner();
            else if (l > 28 && d.especie().nada() && o.isInWater())
                d.teleportTo(o.getX(), o.getY() - 1, o.getZ());
            else
                d.getNavigation().moveTo(o, l > 14 ? 1.5 : 1.1);
        }

        @Override
        public void stop() {
            d.getNavigation().stop();
        }
    }

    /** Va a por la comida del suelo o a un comedero; los herbívoros, si no hay nada mejor, pastan. */
    private static class IrAComer extends Goal {
        private final DinoEntity d;
        @Nullable
        private ItemEntity suelto;
        @Nullable
        private BlockPos sitio;
        private int espera = 0, tarda = 0;

        IrAComer(DinoEntity d) {
            this.d = d;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (d.dormido() || d.isVehicle() || d.saciado() > 85 || --espera > 0)
                return false;
            espera = 60 + d.getRandom().nextInt(40);
            List<ItemEntity> l = d.level().getEntitiesOfClass(ItemEntity.class, d.getBoundingBox().inflate(14, 5, 14), i -> i.isAlive() && d.isFood(i.getItem()));
            suelto = l.stream().min(java.util.Comparator.comparingDouble(d::distanceToSqr)).orElse(null);
            sitio = suelto != null ? null : Vallas.comedero(d.level(), d.blockPosition(), 24, d);
            if (suelto == null && sitio == null && d.especie().dieta == Dieta.PLANTAS && d.saciado() < 60)
                sitio = pasto();
            // la hierba está en cualquier parte: si no llega pronto, busca otra
            tarda = suelto != null || Vallas.hayComedero(d.level(), sitio) ? 300 : 120;
            return suelto != null || sitio != null;
        }

        @Nullable
        private BlockPos pasto() {
            for (int i = 0, caminos = 0; i < 12 && caminos < 3; i++) {
                BlockPos p = d.blockPosition().offset(d.getRandom().nextInt(17) - 8, d.getRandom().nextInt(5) - 3, d.getRandom().nextInt(17) - 8);
                if (d.level().getBlockState(p).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK) && d.level().getBlockState(p.above()).canBeReplaced() || d.level().getBlockState(p).is(BlockTags.LEAVES)) {
                    // que pueda llegar andando: si está en un recinto, la de dentro
                    caminos++;
                    var camino = d.getNavigation().createPath(p, 2);
                    if (camino != null && camino.canReach())
                        return p;
                }
            }
            return null;
        }

        @Override
        public boolean canContinueToUse() {
            return !d.dormido() && !d.isVehicle() && --tarda > 0 && d.getTarget() == null && (suelto != null ? suelto.isAlive() && d.isFood(suelto.getItem()) : sitio != null);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            // se lo puede haber llevado otro dinosaurio, un jugador o una tolva
            if (suelto != null && (!suelto.isAlive() || !d.isFood(suelto.getItem()))) {
                tarda = 0;
                return;
            }
            Vec3 a = suelto != null ? suelto.position() : sitio.getCenter();
            d.getLookControl().setLookAt(a.x, a.y, a.z);
            if (tarda % 15 == 0)
                d.getNavigation().moveTo(a.x, a.y, a.z, 1);
            if (d.getBoundingBox().inflate(1.6, 1.5, 1.6).contains(a) || d.getBoundingBox().inflate(1.2).intersects(new net.minecraft.world.phys.AABB(BlockPos.containing(a)))) {
                if (suelto != null) {
                    d.comer(suelto.getItem());
                    if (suelto.getItem().isEmpty())
                        suelto.discard();
                } else if (!Vallas.servir(d.level(), sitio, d)) {
                    d.gestoATodos(DinoEntity.COMER);
                    d.playSound(net.minecraft.sounds.SoundEvents.GRASS_BREAK, 1, 0.8f);
                    d.ponerSaciado(d.saciado() + 8);
                }
                tarda = 0;
            }
        }

        @Override
        public void stop() {
            suelto = null;
            sitio = null;
            d.getNavigation().stop();
        }
    }

    /** Si una valla cercana se ha quedado sin corriente, va a ella y la rompe. Ya fuera, está suelto. */
    private static class Escapar extends Goal {
        private final DinoEntity d;
        @Nullable
        private BlockPos valla;
        private int espera = 0, tarda = 0, golpes = 0;

        Escapar(DinoEntity d) {
            this.d = d;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (d.dormido() || d.isVehicle() || d.isBaby() || !d.porLibre() || d.suelto() || --espera > 0)
                return false;
            espera = 60 + d.getRandom().nextInt(60);
            valla = Vallas.muerta(d.level(), d.blockPosition(), 28);
            tarda = 500;
            golpes = 0;
            return valla != null;
        }

        @Override
        public boolean canContinueToUse() {
            return !d.dormido() && !d.isVehicle() && valla != null && --tarda > 0 && Vallas.sigueMuerta(d.level(), valla);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Vec3 a = valla.getCenter();
            d.getLookControl().setLookAt(a.x, a.y, a.z);
            if (tarda % 20 == 0)
                d.getNavigation().moveTo(a.x, a.y, a.z, 1.2);
            if (d.getBoundingBox().inflate(1.8, 3, 1.8).contains(a) && tarda % 25 == 0) {
                d.gestoATodos(DinoEntity.MORDER);
                d.playSound(net.minecraft.sounds.SoundEvents.CHAIN_BREAK, 2, 0.6f);
                if (++golpes >= 3) {
                    Vallas.reventar(d.level(), valla);
                    d.ponerSuelto(true);
                    Entity o = d.getOwner();
                    if (o instanceof Player p)
                        p.displayClientMessage(net.minecraft.network.chat.Component.empty().append(d.getDisplayName()).append(" se ha escapado").withStyle(net.minecraft.ChatFormatting.RED), true);
                    Vec3 v = a.subtract(d.position()).multiply(1, 0, 1).normalize().scale(14).add(d.position());
                    d.getNavigation().moveTo(v.x, v.y, v.z, 1.3);
                }
            }
        }

        @Override
        public void stop() {
            valla = null;
        }
    }

    /** El pteranodon da vueltas por encima de su sitio, y cada tanto baja a descansar. */
    private static class Volar extends Goal {
        private final DinoEntity d;
        private int quedan = 0, espera = 100;
        private double angulo, radio, alto;
        private Vec3 centro = Vec3.ZERO;

        Volar(DinoEntity d) {
            this.d = d;
            setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
        }

        private boolean puede() {
            return !d.dormido() && !d.isVehicle() && !d.isLeashed() && !d.isInWater() && d.crecido() > 40;
        }

        @Override
        public boolean canUse() {
            if (!puede() || --espera > 0)
                return false;
            if (!d.porLibre() || !d.level().canSeeSky(d.blockPosition().above()))
                return false;
            return true;
        }

        @Override
        public void start() {
            quedan = 500 + d.getRandom().nextInt(600);
            BlockPos c = d.casa() != null ? d.casa() : d.blockPosition();
            centro = new Vec3(c.getX(), d.level().getHeight(Heightmap.Types.MOTION_BLOCKING, c.getX(), c.getZ()), c.getZ());
            angulo = d.getRandom().nextDouble() * Mth.TWO_PI;
            radio = 9 + d.getRandom().nextInt(9);
            alto = 11 + d.getRandom().nextInt(9);
            d.volar(true);
            d.setDeltaMovement(d.getDeltaMovement().add(0, 0.5, 0));
        }

        @Override
        public boolean canContinueToUse() {
            return puede() && d.volando();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            boolean baja = --quedan < 0 || !d.porLibre();
            angulo += 0.42 / radio;
            Vec3 a = centro.add(Math.cos(angulo) * radio, baja ? -2 : alto + Math.sin(angulo * 3) * 2, Math.sin(angulo) * radio);
            if (!d.porLibre() && d.getOwner() != null)
                a = d.getOwner().position().add(2, 0, 2);
            Vec3 v = a.subtract(d.position());
            Vec3 quiero = v.length() < 0.1 ? Vec3.ZERO : v.normalize().scale(Math.min(0.42, v.length() * 0.2));
            if (baja)
                quiero = new Vec3(quiero.x, Math.max(quiero.y, -0.22), quiero.z);
            if (d.horizontalCollision)
                quiero = quiero.add(0, 0.35, 0);
            d.setDeltaMovement(d.getDeltaMovement().lerp(quiero, 0.12));
            Vec3 m = d.getDeltaMovement();
            if (m.horizontalDistanceSqr() > 0.002) {
                float y = (float) (Mth.atan2(m.z, m.x) * Mth.RAD_TO_DEG) - 90;
                d.setYRot(Mth.approachDegrees(d.getYRot(), y, 7));
                d.yBodyRot = d.yHeadRot = d.getYRot();
                d.setXRot((float) Mth.clamp(-m.y * 80, -35, 35));
            }
        }

        @Override
        public void stop() {
            d.volar(false);
            d.setXRot(0);
            espera = 300 + d.getRandom().nextInt(700);
        }
    }
}
