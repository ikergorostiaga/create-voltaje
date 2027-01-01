package com.voltaje.heroe.traje;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.heroe.Logros;
import com.voltaje.heroe.red.Red;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** El traje vacío, que se mueve solo: sigue a su dueño o se queda de guardia, y dispara a los monstruos con su propia energía. */
public class CentinelaEntity extends EnTrajeEntity implements OwnableEntity {

    public static final int FE_TICK = 6, FE_RAYO = 500;

    @Nullable
    private UUID dueno;
    /** El sitio que guarda, o nada si va con su dueño. */
    @Nullable
    private Vec3 guarda;
    private int recarga = 0, misiles = 0, salva = 0;

    public CentinelaEntity(EntityType<? extends CentinelaEntity> t, Level l) {
        super(t, l);
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.32).add(Attributes.ARMOR, 16).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.ATTACK_DAMAGE, 6);
    }

    /** El dueño da un paso atrás y el traje se queda de pie, solo. */
    public static void salir(ServerPlayer p, Puesto x) {
        ServerLevel l = p.serverLevel();
        CentinelaEntity c = HeroeRegistro.CENTINELA.get().create(l);
        if (c == null)
            return;
        ItemStack s = x.suelta();
        TrajeEventos.fuerza(p, x);
        c.empezar(p, s);
        c.moveTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
        l.addFreshEntity(c);
        Vec3 atras = Vec3.directionFromRotation(0, p.getYRot()).scale(-1);
        p.setDeltaMovement(atras.x * 0.45, 0.25, atras.z * 0.45);
        p.hurtMarked = true;
        Armas.sonar(c, HeroeRegistro.SON_QUITAR.get(), 1, 1.2f);
        p.displayClientMessage(Component.literal("Centinela activado: te sigue. Agachado y clic derecho para que vigile un sitio").withStyle(ChatFormatting.AQUA), true);
        Logros.dar(p, "centinela");
    }

    public void empezar(Player p, ItemStack s) {
        dueno = p.getUUID();
        traje(s);
        Modelo m = modelo();
        getAttribute(Attributes.SCALE).setBaseValue(m.talla);
        setCustomName(Component.literal("Centinela de " + p.getGameProfile().getName()));
    }

    @Nullable
    public static CentinelaEntity de(Player p, double lejos) {
        return p.level().getEntitiesOfClass(CentinelaEntity.class, p.getBoundingBox().inflate(lejos), c -> c.isAlive() && p.getUUID().equals(c.dueno)).stream().min(java.util.Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
    }

    /** Se lo lleva su dueño: deja de existir y devuelve el traje. */
    public ItemStack recoger() {
        ItemStack s = traje().copy();
        discard();
        return s;
    }

    public void cambiar(Player p) {
        guarda = guarda == null ? position() : null;
        p.displayClientMessage(Component.literal(guarda == null ? "El centinela te sigue" : "El centinela vigila este sitio").withStyle(ChatFormatting.AQUA), true);
        Armas.sonar(this, HeroeRegistro.SON_VISERA.get(), 0.8f, 1);
    }

    @Nullable
    public Vec3 guarda() {
        return guarda;
    }

    @Override
    @Nullable
    public UUID getOwnerUUID() {
        return dueno;
    }

    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand mano) {
        if (!p.getUUID().equals(dueno))
            return InteractionResult.PASS;
        if (p instanceof ServerPlayer sp && mano == InteractionHand.MAIN_HAND) {
            if (p.isShiftKeyDown())
                cambiar(p);
            else if (!Puesto.de(p).lleva()) {
                Vec3 de = position();
                Puesto.de(p).poner(sp, recoger(), Puesto.VOLANDO, de);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    // ------------------------------------------------------------------ lo que hace

    private boolean gastar(int fe) {
        ItemStack s = traje();
        int hay = ObjetoConEnergia.energia(s);
        if (hay < fe)
            return false;
        // se cambia el mismo objeto: así no se manda a todos en cada tick
        ObjetoConEnergia.setEnergia(s, hay - fe);
        return true;
    }

    public int energia() {
        return ObjetoConEnergia.energia(traje());
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel l = (ServerLevel) level();
        if (recarga > 0)
            recarga--;
        if (misiles > 0)
            misiles--;
        boolean va = gastar(esta(VUELA) ? FE_TICK * 2 : FE_TICK);
        esta(APAGADO, !va);
        if (!va) {
            esta(VUELA, false);
            getNavigation().stop();
            return;
        }
        Player p = l.getPlayerByUUID(dueno == null ? new UUID(0, 0) : dueno);
        LivingEntity t = getTarget();
        if (tickCount % 10 == 0 || t != null && !t.isAlive()) {
            t = buscar(l, p);
            setTarget(t);
        }
        Vec3 base = guarda != null ? guarda : p != null ? p.position() : position();
        if (t != null)
            luchar(l, t, base);
        else if (guarda != null)
            volver(guarda, 0.8);
        else if (p != null) {
            // a su espalda, un poco a la derecha
            Vec3 f = Vec3.directionFromRotation(0, p.getYRot());
            volver(p.position().add(f.scale(-2.2)).add(-f.z * 1.4, 0, f.x * 1.4), p.isSprinting() || distanceTo(p) > 12 ? 1.4 : 0.9);
            if (distanceToSqr(p) > 80 * 80)
                teleportTo(p.getX(), p.getY() + 12, p.getZ());
        } else
            posarse();
    }

    private void volver(Vec3 a, double vel) {
        double d = position().distanceTo(a), alto = a.y - getY();
        if (d > 7 || Math.abs(alto) > 2.2 && d > 2.5 || esta(VUELA) && d > 2.5)
            volarA(a.add(0, d > 7 ? 1.5 : 0.1, 0), vel * 0.5);
        else if (esta(VUELA))
            posarse();
        else if (d > 2)
            getNavigation().moveTo(a.x, a.y, a.z, 1.1);
        else
            getNavigation().stop();
    }

    @Nullable
    private LivingEntity buscar(ServerLevel l, @Nullable Player p) {
        if (p != null && guarda == null) {
            for (LivingEntity e : new LivingEntity[] { p.getLastHurtByMob(), p.getLastHurtMob() })
                if (e != null && e.isAlive() && Armas.vale(this, e) && !(e instanceof Player) && distanceToSqr(e) < 40 * 40)
                    return e;
        }
        Vec3 c = guarda != null ? guarda : p != null ? p.position() : position();
        return l.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(c, c).inflate(22, 14, 22), e -> e instanceof Enemy && Armas.vale(this, e) && hasLineOfSight(e)
                && (!(e instanceof net.minecraft.world.entity.NeutralMob) || e instanceof Mob m && m.getTarget() != null && (m.getTarget() == p || m.getTarget() == this))).stream()
                .min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
    }

    private void luchar(ServerLevel l, LivingEntity t, Vec3 base) {
        // flota a unos siete bloques, dando vueltas
        double a = tickCount * 0.03 + getId();
        Vec3 sitio = t.position().add(Math.cos(a) * 7, 3.2, Math.sin(a) * 7);
        if (sitio.distanceTo(base) > 26)
            sitio = base.add(0, 3, 0);
        volarA(sitio, 0.45);
        esta(RAPIDO, false);
        mirarA(t.getBoundingBox().getCenter(), 30);
        if (!hasLineOfSight(t))
            return;
        Modelo m = modelo();
        if (recarga <= 0 && gastar(FE_RAYO)) {
            recarga = 14;
            if (m == Modelo.CHATARRA && distanceTo(t) < 9)
                t.igniteForSeconds(4);
            dispararA(t, m.rayo * 0.8f, random.nextInt(5) == 0 ? 0.8f : 0.3f, 0.02);
        }
        if (misiles <= 0 && TrajeItem.tiene(traje(), Modulo.MISILES) && gastar(Armas.FE_MISILES)) {
            misiles = 200;
            salva = 6;
        }
        if (salva > 0 && tickCount % 2 == 0)
            MisilEntity.lanzar(l, this, t, 8, --salva);
    }

    // ------------------------------------------------------------------ los golpes

    @Override
    public boolean hurt(DamageSource s, float n) {
        if (s.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return super.hurt(s, n);
        Entity quien = s.getEntity();
        if (level().isClientSide || isInvulnerableTo(s) || invulnerableTime > 10 || quien != null && quien.getUUID().equals(dueno) || s.is(DamageTypeTags.IS_FIRE) || s.is(DamageTypeTags.IS_FALL))
            return false;
        ItemStack t = traje().copy();
        TrajeItem.chapa(t, TrajeItem.chapa(t) - Math.max(1, Math.round(n)));
        traje(t);
        invulnerableTime = 20;
        hurtTime = hurtDuration = 10;
        level().broadcastDamageEvent(this, s);
        playSound(HeroeRegistro.SON_GOLPE.get(), 0.8f, 1.3f);
        if (quien instanceof LivingEntity e && Armas.vale(this, e))
            setTarget(e);
        if (TrajeItem.chapa(t) <= 0) {
            ServerLevel l = (ServerLevel) level();
            l.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 1, getZ(), 3, 0.3, 0.5, 0.3, 0);
            l.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 20, 0.4, 0.6, 0.4, 0.05);
            playSound(HeroeRegistro.SON_ROTO.get(), 1.4f, 1);
            spawnAtLocation(t);
            if (dueno != null && l.getPlayerByUUID(dueno) instanceof Player p)
                Red.decir(p, "Han destrozado a tu centinela", 0xFF6A4A);
            discard();
        }
        return true;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel l, DamageSource s, boolean jugador) {
        super.dropCustomDeathLoot(l, s, jugador);
        if (!traje().isEmpty())
            spawnAtLocation(traje().copy());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        if (dueno != null)
            t.putUUID("Dueno", dueno);
        if (guarda != null) {
            t.putDouble("GX", guarda.x);
            t.putDouble("GY", guarda.y);
            t.putDouble("GZ", guarda.z);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        dueno = t.hasUUID("Dueno") ? t.getUUID("Dueno") : null;
        guarda = t.contains("GX") ? new Vec3(t.getDouble("GX"), t.getDouble("GY"), t.getDouble("GZ")) : null;
    }
}
