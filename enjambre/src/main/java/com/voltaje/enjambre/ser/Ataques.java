package com.voltaje.enjambre.ser;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Los ataques del cuerpo: los pinchos del suelo, el tentáculo que agarra y el brazo martillo. */
public final class Ataques {

    /** Un pincho que va a salir: dónde, dentro de cuántos ticks, cómo de grande y cuánto duele. */
    record Brote(double x, double y, double z, int cuando, float talla, float dano) {
    }

    private Ataques() {
    }

    public static void sonar(Entity e, SoundEvent s, float volumen, float tono) {
        e.level().playSound(null, e.getX(), e.getY() + 0.8, e.getZ(), s, SoundSource.PLAYERS, volumen, tono);
    }

    /** A quién le puede hacer daño. */
    public static boolean vale(LivingEntity quien, Entity x) {
        if (!(x instanceof LivingEntity v) || x == quien || !v.isAlive() || x instanceof ArmorStand || x.isSpectator() || x.isInvulnerable() || quien.isAlliedTo(x) || x == quien.getVehicle() || quien.hasPassenger(x))
            return false;
        if (x instanceof OwnableEntity m && quien.getUUID().equals(m.getOwnerUUID()))
            return false;
        return !(x instanceof Player otro) || !(quien instanceof Player yo) || yo.canHarmPlayer(otro) && !otro.isCreative();
    }

    static boolean herir(ServerPlayer p, LivingEntity v, float dano, Vec3 hacia, double empuja, double sube) {
        v.invulnerableTime = 0;
        if (!v.hurt(p.damageSources().playerAttack(p), dano))
            return false;
        v.knockback(empuja, -hacia.x, -hacia.z);
        double aguanta = 1 - v.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE);
        v.setDeltaMovement(v.getDeltaMovement().add(0, sube * aguanta, 0));
        v.hurtMarked = true;
        return true;
    }

    /** Lo primero que toca una línea: un bicho o la pared. */
    static HitResult primero(LivingEntity e, Vec3 de, Vec3 a, Predicate<Entity> vale, float gordo) {
        BlockHitResult pared = e.level().clip(new ClipContext(de, a, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e));
        Vec3 fin = pared.getType() == HitResult.Type.MISS ? a : pared.getLocation();
        var t = ProjectileUtil.getEntityHitResult(e.level(), e, de, fin, new AABB(de, fin).inflate(1.5), vale, gordo);
        return t != null ? t : pared;
    }

    /** Hacia dónde mira, en llano. */
    static Vec3 llano(LivingEntity e) {
        return Vec3.directionFromRotation(0, e.getYRot());
    }

    // ------------------------------------------------------------------ el botón

    public static boolean usar(ServerPlayer p, Cuerpo c) {
        Ataque a = Ataque.TODOS[c.ataque];
        if (c.nucleo > 0 || c.calambre > 0)
            return false;
        // hecho un charco sale de golpe, y con la forma de una criatura hace lo suyo
        if (c.liquido)
            return Liquido.emerger(p, c);
        if (c.titan)
            return Titan.boton(p, c);
        if (!c.criatura.isEmpty())
            return p.getMainHandItem().isEmpty() && !p.isPassenger() && p.isAlive() && Formas.boton(p, c);
        // con algo cogido, el mismo botón lo lanza
        if (c.presa >= 0) {
            lanzar(p, c);
            return true;
        }
        if (!c.formado() || !p.isAlive() || p.isSpectator() || p.isPassenger() || !p.getMainHandItem().isEmpty() || !c.sabe(a.habilidad) || c.enfria[a.ordinal()] > 0 || c.golpe > 0)
            return false;
        if (!p.hasInfiniteMaterials() && !c.gastar(a.masa)) {
            Cuerpo.decir(p, "No nos queda masa para eso. Absorbe algo");
            sonar(p, EnjambreRegistro.SON_VACIO.get(), 0.7f, 1);
            return false;
        }
        boolean va = switch (a) {
            case PINCHOS -> pinchos(p, c);
            case TENTACULO -> tentaculo(p, c);
            case MARTILLO -> {
                c.golpe = 1;
                sonar(p, EnjambreRegistro.SON_FORMAR.get(), 0.5f, 1.6f);
                yield true;
            }
            case NUBE -> nube(p, c);
        };
        if (!va) {
            c.ganar(a.masa);
            return false;
        }
        c.enfria[a.ordinal()] = a.espera;
        c.avisar();
        return true;
    }

    static void tick(ServerPlayer p, Cuerpo c) {
        ServerLevel l = p.serverLevel();
        for (int i = 0; i < c.enfria.length; i++)
            if (c.enfria[i] > 0)
                c.enfria[i]--;
        int tocados = 0;
        for (Iterator<Brote> i = c.brotes.iterator(); i.hasNext();) {
            Brote b = i.next();
            if (b.cuando <= p.tickCount) {
                i.remove();
                tocados += brotar(l, p, c, b);
            }
        }
        if (tocados > 0 && (c.pinchados += tocados) >= 3)
            Logros.dar(p, "pinchos");
        if (c.brotes.isEmpty())
            c.pinchados = 0;
        if (c.golpe > 0) {
            if (c.golpe == Cuerpo.PEGA && c.titan)
                Titan.golpear(p, c, p.position().add(llano(p).scale(6)), 6.5, 30, false);
            else if (c.golpe == Cuerpo.PEGA)
                martillazo(l, p, c);
            if (++c.golpe > Cuerpo.GOLPE) {
                c.golpe = 0;
                c.avisar();
            }
        }
        if (c.presa >= 0)
            sujetar(l, p, c);
        else if (c.agarre != null)
            tirar(p, c);
    }

    // ------------------------------------------------------------------ los pinchos

    private static boolean pinchos(ServerPlayer p, Cuerpo c) {
        int n = c.nivel(Habilidad.PINCHOS);
        Vec3 d = llano(p);
        int filas = n >= 2 ? 1 : 0, largo = n >= 2 ? 11 : 8;
        c.pinchados = 0;
        for (int f = -filas; f <= filas; f++) {
            Vec3 v = d.yRot(f * 0.36f);
            double y = p.getY();
            for (int i = 0; i < largo; i++) {
                Vec3 q = p.position().add(v.scale(1.6 + i * 1.05));
                Double s = suelo(p.serverLevel(), q.x, y, q.z);
                // si hay un muro o un barranco, hasta ahí llega
                if (s == null)
                    break;
                y = s;
                c.brotes.add(new Brote(q.x, y, q.z, p.tickCount + 1 + i, 0.75f + 0.09f * i, n >= 2 ? 13 : 8));
            }
        }
        sonar(p, EnjambreRegistro.SON_PINCHO.get(), 0.8f, 0.7f);
        return !c.brotes.isEmpty();
    }

    /** La altura del suelo cerca de esa altura, o nada si no lo hay. */
    @Nullable
    public static Double suelo(ServerLevel l, double x, double y, double z) {
        for (int k = 2; k >= -4; k--) {
            BlockPos q = BlockPos.containing(x, y + k, z);
            var f = l.getBlockState(q).getCollisionShape(l, q);
            if (f.isEmpty())
                continue;
            double alto = q.getY() + f.max(net.minecraft.core.Direction.Axis.Y);
            return k == 2 || alto > y + 1.6 ? null : alto;
        }
        return null;
    }

    private static int brotar(ServerLevel l, ServerPlayer p, Cuerpo c, Brote b) {
        Red.efecto(l, Red.PINCHO, p, new Vec3(b.x, b.y, b.z), b.talla, c.color);
        BlockState bajo = l.getBlockState(BlockPos.containing(b.x, b.y - 0.2, b.z));
        if (!bajo.isAir())
            l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, bajo), b.x, b.y + 0.1, b.z, 8, 0.3, 0.1, 0.3, 0.1);
        l.playSound(null, b.x, b.y, b.z, EnjambreRegistro.SON_PINCHO.get(), SoundSource.PLAYERS, 0.7f, 0.9f + l.random.nextFloat() * 0.4f);
        int n = 0;
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(b.x - 0.8, b.y - 0.5, b.z - 0.8, b.x + 0.8, b.y + 2.2 * b.talla, b.z + 0.8), v -> vale(p, v)))
            if (v.hurtTime < 8 && herir(p, v, b.dano, llano(p), 0.25, 0.42))
                n++;
        return n;
    }

    // ------------------------------------------------------------------ el tentáculo

    private static boolean tentaculo(ServerPlayer p, Cuerpo c) {
        int n = c.nivel(Habilidad.TENTACULO);
        double largo = n >= 2 ? 22 : 14;
        Vec3 ojo = p.getEyePosition(), fin = ojo.add(p.getLookAngle().scale(largo));
        HitResult h = primero(p, ojo, fin, e -> vale(p, e), 0.55f);
        sonar(p, EnjambreRegistro.SON_TENTACULO.get(), 0.9f, 1);
        if (h instanceof net.minecraft.world.phys.EntityHitResult e) {
            LivingEntity v = (LivingEntity) e.getEntity();
            herir(p, v, n >= 2 ? 6 : 3, Vec3.ZERO, 0, 0);
            c.presa = v.getId();
            c.presaTicks = n >= 2 ? 90 : 55;
            Logros.dar(p, "tentaculo");
            return true;
        }
        if (n >= 2 && h.getType() == HitResult.Type.BLOCK) {
            c.agarre = h.getLocation();
            c.presaTicks = 40;
            return true;
        }
        Red.efecto(p.serverLevel(), Red.LATIGO, p, h.getLocation(), 1, c.color);
        return true;
    }

    /** A los muy grandes no los mueve: entonces se acerca él. */
    private static boolean enorme(LivingEntity v) {
        return v.getBbWidth() > 3 || v.getMaxHealth() > 160;
    }

    private static void sujetar(ServerLevel l, ServerPlayer p, Cuerpo c) {
        if (!(l.getEntity(c.presa) instanceof LivingEntity v) || !v.isAlive() || --c.presaTicks <= 0 || v.distanceToSqr(p) > 32 * 32) {
            soltar(p, c);
            return;
        }
        double t = p.getScale();
        if (enorme(v)) {
            Vec3 d = v.getBoundingBox().getCenter().subtract(p.position());
            if (d.length() < v.getBbWidth() / 2 + 2)
                soltar(p, c);
            else {
                mover(p, d.normalize().scale(1.1));
                c.presaTicks = Math.min(c.presaTicks, 30);
            }
            return;
        }
        // lo trae y lo deja colgando delante
        Vec3 meta = p.getEyePosition().add(p.getLookAngle().scale(1.6 + v.getBbWidth() + t)).add(0, -v.getBbHeight() * 0.5, 0), d = meta.subtract(v.position());
        Vec3 paso = d.scale(0.4);
        v.setDeltaMovement(paso.length() > 1.5 ? paso.normalize().scale(1.5) : paso);
        v.hurtMarked = true;
        v.fallDistance = 0;
        if (v instanceof net.minecraft.world.entity.Mob m)
            m.getNavigation().stop();
        if (c.presaTicks % 12 == 0)
            herir(p, v, c.nivel(Habilidad.TENTACULO) >= 2 ? 4 : 2, Vec3.ZERO, 0, 0);
    }

    static void soltar(ServerPlayer p, Cuerpo c) {
        c.presa = -1;
        c.agarre = null;
        c.presaTicks = 0;
        c.avisar();
    }

    static void lanzar(ServerPlayer p, Cuerpo c) {
        if (p.serverLevel().getEntity(c.presa) instanceof LivingEntity v && v.isAlive() && !enorme(v)) {
            Vec3 d = p.getLookAngle();
            v.invulnerableTime = 0;
            v.hurt(p.damageSources().playerAttack(p), 5);
            v.setDeltaMovement(d.x * 2, d.y * 1.5 + 0.35, d.z * 2);
            v.hurtMarked = true;
            sonar(p, EnjambreRegistro.SON_TENTACULO.get(), 1, 0.7f);
            Logros.dar(p, "lanzar");
        }
        soltar(p, c);
    }

    private static void tirar(ServerPlayer p, Cuerpo c) {
        Vec3 d = c.agarre.subtract(p.getEyePosition());
        if (--c.presaTicks <= 0 || d.length() < 1.6 || p.isShiftKeyDown()) {
            soltar(p, c);
            return;
        }
        mover(p, d.normalize().scale(Math.min(1.35, 0.35 + d.length() * 0.12)).add(0, 0.08, 0));
    }

    private static void mover(ServerPlayer p, Vec3 v) {
        p.setDeltaMovement(p.getDeltaMovement().lerp(v, 0.5));
        p.hurtMarked = true;
        p.fallDistance = 0;
    }

    // ------------------------------------------------------------------ la nube

    /** Suelta una nube (o tres) a por lo que mira, o a por lo más cercano que tenga delante. */
    private static boolean nube(ServerPlayer p, Cuerpo c) {
        ServerLevel l = p.serverLevel();
        Vec3 ojo = p.getEyePosition(), mira = p.getLookAngle();
        List<LivingEntity> a = new ArrayList<>();
        if (primero(p, ojo, ojo.add(mira.scale(32)), e -> vale(p, e), 0.8f) instanceof net.minecraft.world.phys.EntityHitResult e)
            a.add((LivingEntity) e.getEntity());
        int n = c.nivel(Habilidad.NUBE) >= 3 ? 3 : 1;
        if (a.size() < n)
            l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(20), v -> v instanceof net.minecraft.world.entity.monster.Enemy && vale(p, v) && !a.contains(v) && p.hasLineOfSight(v)
                    && v.getBoundingBox().getCenter().subtract(ojo).normalize().dot(mira) > 0.35).stream().sorted((x, y) -> Double.compare(x.distanceToSqr(p), y.distanceToSqr(p))).limit(n - a.size()).forEach(a::add);
        a.removeIf(v -> NubeEntity.cubierto(l, v));
        if (a.isEmpty()) {
            Cuerpo.decir(p, "No vemos a nadie a quien comernos");
            return false;
        }
        Vec3 lado = llano(p).yRot((float) Math.PI / 2);
        for (int i = 0; i < a.size(); i++)
            NubeEntity.soltar(p, c, a.get(i), lado.scale(i == 0 ? 0.25 : i == 1 ? -0.6 : 0.6).add(0, 0.35, 0));
        sonar(p, EnjambreRegistro.SON_NUBE.get(), 1, 1);
        return true;
    }

    // ------------------------------------------------------------------ el martillo

    private static void martillazo(ServerLevel l, ServerPlayer p, Cuerpo c) {
        boolean gordo = c.nivel(Habilidad.MARTILLO) >= 2;
        Vec3 q = p.position().add(llano(p).scale(2.4 * p.getScale()));
        double radio = gordo ? 5.5 : 3.6;
        float dano = gordo ? 24 : 13;
        int n = 0;
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(q, q).inflate(radio, 2.5, radio), v -> vale(p, v))) {
            Vec3 d = v.position().subtract(q);
            double lejos = d.horizontalDistance() - v.getBbWidth() / 2;
            if (lejos > radio)
                continue;
            float k = (float) Math.clamp(1 - Math.max(0, lejos - 1) / radio * 0.7, 0.3, 1);
            if (herir(p, v, dano * k, d.horizontalDistance() < 0.1 ? llano(p) : d.normalize(), 1.2 * k, 0.55 * k))
                n++;
        }
        Red.efecto(l, Red.MARTILLO, p, q, (float) radio, c.color);
        BlockState bajo = l.getBlockState(BlockPos.containing(q.x, p.getY() - 0.2, q.z));
        if (!bajo.isAir())
            l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, bajo), q.x, p.getY() + 0.1, q.z, 70, radio * 0.4, 0.1, radio * 0.4, 0.3);
        sonar(p, EnjambreRegistro.SON_MARTILLO.get(), 1.2f, gordo ? 0.85f : 1);
        if (gordo)
            for (int i = 0; i < 14; i++) {
                double a = Math.PI * 2 * i / 14, x = q.x + Math.cos(a) * 3.6, z = q.z + Math.sin(a) * 3.6;
                Double s = suelo(l, x, p.getY(), z);
                if (s != null)
                    c.brotes.add(new Brote(x, s, z, p.tickCount + 3, 1.1f, 8));
            }
        if (n >= 3)
            Logros.dar(p, "martillo");
    }
}
