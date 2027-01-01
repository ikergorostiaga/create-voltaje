package com.voltaje.enjambre.ser;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Copiar criaturas: aprenderlas, ponerse su forma y usar lo que saben hacer. */
public final class Formas {

    /** La masa que cuesta cambiar. */
    public static final int COSTE = 8;
    /** Los que están embistiendo: los ticks que les quedan y a quiénes han dado ya. */
    private static final Map<ServerPlayer, Embestida> EMBISTEN = new WeakHashMap<>();
    /** Mientras explota hecho un creeper, a él no le hace nada. */
    static ServerPlayer explota;

    private static final class Embestida {
        int quedan = 12;
        final Set<Integer> dados = new HashSet<>();
    }

    private Formas() {
    }

    // ------------------------------------------------------------------ aprender

    /** Se queda con cómo es esa criatura, si es la primera vez. */
    public static boolean aprender(ServerPlayer p, Cuerpo c, LivingEntity v, boolean avisa) {
        if (!c.sabe(Habilidad.COPIA))
            return false;
        Forma f = Forma.de(v.getType(), p.level());
        if (f == null || c.criaturas.contains(f.id)) {
            if (avisa)
                Cuerpo.decir(p, f == null ? "Eso es demasiado para nosotros" : "Eso ya sabemos serlo");
            return false;
        }
        c.criaturas.add(f.id);
        c.avisar();
        Cuerpo.decir(p, Component.literal("Ya sabemos ser: ").append(f.nombre()).append(". Mantén la C y elige las criaturas"));
        Ataques.sonar(p, EnjambreRegistro.SON_APRENDER.get(), 0.9f, 0.8f);
        Logros.dar(p, "copiar");
        if (c.criaturas.size() >= 10)
            Logros.dar(p, "zoo");
        return true;
    }

    /** Las muy grandes piden el segundo nivel. */
    public static boolean grande(Forma f) {
        return f.tipo.getDimensions().width() > 1.45f || f.tipo.getDimensions().height() > 2.95f;
    }

    // ------------------------------------------------------------------ cambiar

    public static boolean convertir(ServerPlayer p, Cuerpo c, String id) {
        if (id.isEmpty() || id.equals(c.criatura)) {
            volver(p, c);
            return true;
        }
        Forma f = Forma.de(id, p.level());
        if (f == null || !c.criaturas.contains(id) || !c.sabe(Habilidad.COPIA) || !c.formado() || p.isPassenger() || c.golpe > 0)
            return false;
        if (grande(f) && c.nivel(Habilidad.COPIA) < 2) {
            Cuerpo.decir(p, "Es muy grande. Hay que mejorar Copiar criaturas");
            return false;
        }
        if (c.masa < COSTE + 6 && !p.hasInfiniteMaterials()) {
            Cuerpo.decir(p, "No nos queda masa para eso. Absorbe algo");
            return false;
        }
        if (!Liquido.cabe(p, f.medida)) {
            Cuerpo.decir(p, "Aquí no cabe");
            return false;
        }
        Ataques.soltar(p, c);
        c.liquido = c.titan = false;
        c.criatura = id;
        if (!p.hasInfiniteMaterials())
            c.masa -= COSTE;
        cambiado(p, c);
        Logros.dar(p, "criatura");
        if (f.sabe(Forma.VUELA))
            Logros.dar(p, "volar");
        return true;
    }

    public static void volver(ServerPlayer p, Cuerpo c) {
        if (c.criatura.isEmpty())
            return;
        c.criatura = "";
        cambiado(p, c);
    }

    private static void cambiado(ServerPlayer p, Cuerpo c) {
        c.cambia = 0;
        c.enfriaForma = 10;
        EMBISTEN.remove(p);
        c.medir(p);
        CuerpoEventos.fuerza(p, c);
        aterrizar(p);
        Red.efecto(p.serverLevel(), Red.SALPICA, p, p.position().add(0, 0.3, 0), 0.6f, c.color);
        Ataques.sonar(p, EnjambreRegistro.SON_TRANSFORMAR.get(), 1, 0.95f + p.getRandom().nextFloat() * 0.1f);
        c.avisar();
    }

    /** Si ya no puede volar, que no se quede flotando. */
    private static void aterrizar(ServerPlayer p) {
        if (p.getAbilities().flying && !p.mayFly() && !p.isCreative() && !p.isSpectator()) {
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
        }
    }

    static void tick(ServerPlayer p, Cuerpo c) {
        if (c.cambia < 999)
            c.cambia++;
        if (c.enfriaForma > 0)
            c.enfriaForma--;
        embestir(p, c);
        Forma f = c.forma(p.level());
        if (f == null)
            return;
        boolean vuela = f.sabe(Forma.VUELA) && p.getAbilities().flying;
        if (!p.hasInfiniteMaterials())
            c.masa = Math.max(0, c.masa - (vuela ? 0.045f : 0.008f));
        if (f.sabe(Forma.PLANEA | Forma.SIN_CAIDA))
            p.fallDistance = 0;
        if (f.sabe(Forma.IGNIFUGA))
            p.clearFire();
        if (f.sabe(Forma.VE) && p.tickCount % 20 == 0)
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, false));
        if (c.masa < 5) {
            Cuerpo.decir(p, "No nos queda masa para mantener esta forma");
            volver(p, c);
        }
    }

    // ------------------------------------------------------------------ el botón derecho de cada una

    static boolean boton(ServerPlayer p, Cuerpo c) {
        Forma f = c.forma(p.level());
        if (f == null || c.enfriaForma > 0)
            return false;
        Forma.Boton b = f.boton;
        if (!p.hasInfiniteMaterials() && c.masa < b.masa + 1) {
            Cuerpo.decir(p, "No nos queda masa para eso. Absorbe algo");
            Ataques.sonar(p, EnjambreRegistro.SON_VACIO.get(), 0.7f, 1);
            return false;
        }
        if (!hacer(p, c, f, b))
            return false;
        if (!p.hasInfiniteMaterials())
            c.masa = Math.max(0, c.masa - b.masa);
        c.enfriaForma = b.espera;
        c.avisar();
        return true;
    }

    /** El ruido que hace esa criatura, si su sonido se llama como los de siempre. */
    private static void voz(ServerPlayer p, Forma f, String cual, float tono) {
        ResourceLocation r = ResourceLocation.parse(f.id);
        for (String s : new String[] { cual, "ambient", "say", "hurt" }) {
            var q = BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.fromNamespaceAndPath(r.getNamespace(), "entity." + r.getPath() + "." + s));
            if (q.isPresent()) {
                Ataques.sonar(p, q.get(), 1, tono);
                return;
            }
        }
    }

    private static boolean hacer(ServerPlayer p, Cuerpo c, Forma f, Forma.Boton b) {
        ServerLevel l = p.serverLevel();
        Vec3 ojo = p.getEyePosition(), mira = p.getLookAngle();
        float tono = 0.9f + p.getRandom().nextFloat() * 0.2f;
        switch (b) {
            case VOZ -> voz(p, f, "ambient", tono);
            case ECO -> {
                voz(p, f, "ambient", tono);
                int n = 0;
                for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(28), v -> v != p && v.isAlive())) {
                    v.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0, false, false));
                    n++;
                }
                Red.efecto(l, Red.ONDA, p, p.position(), 9, c.color);
            }
            case TELEPORTE -> {
                return teleporte(l, p);
            }
            case FUEGO -> {
                for (int i = -1; i <= 1; i++) {
                    SmallFireball x = new SmallFireball(l, p, mira.yRot(i * 0.09f).scale(1.2));
                    x.setPos(ojo.x + mira.x * 0.8, ojo.y - 0.2 + mira.y * 0.8, ojo.z + mira.z * 0.8);
                    l.addFreshEntity(x);
                }
                Ataques.sonar(p, SoundEvents.BLAZE_SHOOT, 1, tono);
            }
            case BOLA -> {
                LargeFireball x = new LargeFireball(l, p, mira.scale(1.2), 1);
                x.setPos(ojo.x + mira.x * 1.8, ojo.y - 0.3 + mira.y * 1.8, ojo.z + mira.z * 1.8);
                l.addFreshEntity(x);
                Ataques.sonar(p, SoundEvents.GHAST_SHOOT, 1, tono);
            }
            case EXPLOTA -> {
                explota = p;
                try {
                    l.explode(p, p.getX(), p.getY() + 0.6, p.getZ(), 4, Level.ExplosionInteraction.MOB);
                } finally {
                    explota = null;
                }
                c.criatura = "";
                c.forma = Cuerpo.FORMAR / 3;
                cambiado(p, c);
                Logros.dar(p, "explotar");
            }
            case SONICO -> {
                Vec3 fin = l.clip(new ClipContext(ojo, ojo.add(mira.scale(20)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
                int largo = (int) Math.ceil(fin.distanceTo(ojo));
                for (int i = 1; i <= largo; i++)
                    l.sendParticles(ParticleTypes.SONIC_BOOM, ojo.x + mira.x * i, ojo.y - 0.2 + mira.y * i, ojo.z + mira.z * i, 1, 0, 0, 0, 0);
                for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(ojo, fin).inflate(1.2), v -> Ataques.vale(p, v)))
                    if (v.getBoundingBox().inflate(0.7).clip(ojo, fin).isPresent()) {
                        v.invulnerableTime = 0;
                        v.hurt(l.damageSources().sonicBoom(p), 10 + f.pega * 0.4f);
                        v.push(mira.x * 1.6, 0.4, mira.z * 1.6);
                        v.hurtMarked = true;
                    }
                Ataques.sonar(p, SoundEvents.WARDEN_SONIC_BOOM, 1.2f, tono);
            }
            case EMBESTIDA -> {
                Vec3 d = Ataques.llano(p).scale(1.7);
                p.setDeltaMovement(d.x, 0.32, d.z);
                p.hurtMarked = true;
                EMBISTEN.put(p, new Embestida());
                voz(p, f, "angry", tono);
            }
            case LANZA -> {
                HitResult h = alcance(p, 4.5);
                if (!(h instanceof EntityHitResult e))
                    return false;
                LivingEntity v = (LivingEntity) e.getEntity();
                Ataques.herir(p, v, 7 + f.pega * 0.5f, Ataques.llano(p), 1, 0.95);
                p.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
                Ataques.sonar(p, SoundEvents.IRON_GOLEM_ATTACK, 1, tono);
            }
            case MORDISCO, VENENO -> {
                HitResult h = alcance(p, 3.8);
                if (!(h instanceof EntityHitResult e))
                    return false;
                LivingEntity v = (LivingEntity) e.getEntity();
                if (Ataques.herir(p, v, 5 + f.pega, Ataques.llano(p), 0.3, 0.1)) {
                    c.ganar(4);
                    if (b == Forma.Boton.VENENO)
                        v.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 1), p);
                }
                p.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
                Ataques.sonar(p, SoundEvents.FOX_BITE, 1, tono);
            }
            case TELA -> {
                HitResult h = alcance(p, 20);
                Vec3 a = h.getLocation();
                linea(l, p, a, new ItemStack(Items.COBWEB));
                for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(a, a).inflate(1.6), v -> Ataques.vale(p, v))) {
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 5), p);
                    v.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0), p);
                    v.setDeltaMovement(v.getDeltaMovement().multiply(0.1, 1, 0.1));
                }
                Ataques.sonar(p, SoundEvents.COBWEB_PLACE, 1, tono);
            }
            case HUEVO -> {
                ThrownEgg x = new ThrownEgg(l, p);
                x.setItem(new ItemStack(Items.EGG));
                x.shootFromRotation(p, p.getXRot(), p.getYRot(), 0, 1.5f, 1);
                l.addFreshEntity(x);
                Ataques.sonar(p, SoundEvents.CHICKEN_EGG, 1, tono);
            }
            case TINTA -> {
                l.sendParticles(f.id.contains("glow") ? ParticleTypes.GLOW_SQUID_INK : ParticleTypes.SQUID_INK, p.getX(), p.getY() + 0.5, p.getZ(), 90, 1.6, 1, 1.6, 0.12);
                for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(6), v -> Ataques.vale(p, v))) {
                    v.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 120, 0), p);
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 2), p);
                    if (v instanceof net.minecraft.world.entity.Mob m)
                        m.setTarget(null);
                }
                Ataques.sonar(p, SoundEvents.SQUID_SQUIRT, 1, tono);
            }
            case FLECHA -> {
                Arrow x = new Arrow(l, p, new ItemStack(Items.ARROW), null);
                x.shootFromRotation(p, p.getXRot(), p.getYRot(), 0, 2.4f, 1);
                x.setBaseDamage(3);
                x.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;
                l.addFreshEntity(x);
                Ataques.sonar(p, SoundEvents.SKELETON_SHOOT, 1, tono);
            }
            case PASTA -> {
                return pastar(l, p, c, f, tono);
            }
        }
        return true;
    }

    private static HitResult alcance(ServerPlayer p, double largo) {
        Vec3 ojo = p.getEyePosition();
        return Ataques.primero(p, ojo, ojo.add(p.getLookAngle().scale(largo)), e -> Ataques.vale(p, e), 0.4f);
    }

    private static void linea(ServerLevel l, ServerPlayer p, Vec3 a, ItemStack s) {
        Vec3 de = p.getEyePosition().add(0, -0.25, 0), d = a.subtract(de);
        int n = (int) Math.ceil(d.length() * 2);
        for (int i = 1; i <= n; i++) {
            Vec3 q = de.add(d.scale((double) i / n));
            l.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, s), q.x, q.y, q.z, 1, 0.03, 0.03, 0.03, 0);
        }
        l.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, s), a.x, a.y, a.z, 24, 0.6, 0.5, 0.6, 0.02);
    }

    private static boolean teleporte(ServerLevel l, ServerPlayer p) {
        Vec3 ojo = p.getEyePosition(), fin = ojo.add(p.getLookAngle().scale(40));
        BlockHitResult h = l.clip(new ClipContext(ojo, fin, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (h.getType() == HitResult.Type.MISS)
            return false;
        Vec3 a = h.getDirection() == Direction.UP ? h.getLocation() : Vec3.atBottomCenterOf(h.getBlockPos().relative(h.getDirection()));
        // si da contra una pared, sube al borde cuando está cerca
        for (double k = 0; k <= 2; k += 0.5) {
            Vec3 q = a.add(0, k, 0);
            if (!l.noCollision(p, p.getDimensions(p.getPose()).makeBoundingBox(q).deflate(0.01)))
                continue;
            l.sendParticles(ParticleTypes.PORTAL, p.getX(), p.getY() + 1.2, p.getZ(), 50, 0.3, 0.9, 0.3, 0.4);
            l.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1, 1);
            p.teleportTo(q.x, q.y, q.z);
            p.fallDistance = 0;
            l.sendParticles(ParticleTypes.PORTAL, q.x, q.y + 1.2, q.z, 50, 0.3, 0.9, 0.3, 0.4);
            l.playSound(null, q.x, q.y, q.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1, 1);
            return true;
        }
        return false;
    }

    /** Come hierba: del suelo de hierba queda tierra, como con las ovejas. */
    private static boolean pastar(ServerLevel l, ServerPlayer p, Cuerpo c, Forma f, float tono) {
        if (!(p.pick(4.5, 1, false) instanceof BlockHitResult h) || h.getType() != HitResult.Type.BLOCK || !p.mayBuild()) {
            voz(p, f, "ambient", tono);
            return true;
        }
        BlockPos q = h.getBlockPos();
        BlockState st = l.getBlockState(q);
        boolean suelo = st.is(Blocks.GRASS_BLOCK), mata = st.is(Blocks.SHORT_GRASS) || st.is(Blocks.TALL_GRASS) || st.is(Blocks.FERN) || st.is(BlockTags.FLOWERS) || st.is(BlockTags.LEAVES);
        if (!suelo && !mata || !l.mayInteract(p, q)) {
            voz(p, f, "ambient", tono);
            return true;
        }
        l.levelEvent(2001, q, net.minecraft.world.level.block.Block.getId(st));
        if (suelo)
            l.setBlockAndUpdate(q, Blocks.DIRT.defaultBlockState());
        else
            l.removeBlock(q, false);
        Evolucion.recibir(p, c, new Alimento.Da(5, Materia.ORGANICO, 1), 1);
        Ataques.sonar(p, SoundEvents.GENERIC_EAT, 0.8f, tono);
        return true;
    }

    private static void embestir(ServerPlayer p, Cuerpo c) {
        Embestida e = EMBISTEN.get(p);
        if (e == null)
            return;
        Forma f = c.forma(p.level());
        if (--e.quedan <= 0 || f == null) {
            EMBISTEN.remove(p);
            return;
        }
        for (LivingEntity v : p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(0.7, 0.3, 0.7), v -> Ataques.vale(p, v) && !e.dados.contains(v.getId()))) {
            e.dados.add(v.getId());
            Ataques.herir(p, v, 5 + f.pega, Ataques.llano(p), 1.5, 0.45);
            Ataques.sonar(p, SoundEvents.GOAT_RAM_IMPACT, 1, 1);
        }
    }
}
