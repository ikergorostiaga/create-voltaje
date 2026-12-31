package com.voltaje.planeta.centro;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.planeta.PlanetaBlocks;
import com.voltaje.planeta.PlanetaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Una púa que sale del suelo de golpe, aguanta un momento y se vuelve a hundir. Las del escorpión son de cristal; las del guante, de roca. */
public class PuaEntity extends Entity {

    public static final int DURA = 34, SALE = 4;
    /** 0 a 3, de cristal de ese color; 4, de roca. */
    private static final EntityDataAccessor<Integer> TIPO = SynchedEntityData.defineId(PuaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> TALLA = SynchedEntityData.defineId(PuaEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> ESPERA = SynchedEntityData.defineId(PuaEntity.class, EntityDataSerializers.INT);

    private float dano = 6;
    @Nullable
    private UUID dueno;

    public PuaEntity(EntityType<? extends PuaEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /** La saca en ese sitio (buscando el suelo cerca). Dice si había dónde. */
    public static boolean sacar(ServerLevel l, @Nullable LivingEntity de, Vec3 donde, int tipo, float talla, float dano, int espera) {
        BlockPos.MutableBlockPos p = BlockPos.containing(donde).above(3).mutable();
        for (int i = 0; i < 8; i++, p.move(0, -1, 0)) {
            BlockState st = l.getBlockState(p);
            if (st.getCollisionShape(l, p).isEmpty() || !l.getBlockState(p.above()).getCollisionShape(l, p.above()).isEmpty())
                continue;
            PuaEntity e = PlanetaRegistro.PUA.get().create(l);
            if (e == null)
                return false;
            e.moveTo(donde.x, p.getY() + st.getCollisionShape(l, p).max(net.minecraft.core.Direction.Axis.Y), donde.z, l.random.nextFloat() * 360, (l.random.nextFloat() - 0.5f) * 34);
            e.entityData.set(TIPO, tipo);
            e.entityData.set(TALLA, talla);
            e.entityData.set(ESPERA, espera);
            e.dano = dano;
            e.dueno = de == null ? null : de.getUUID();
            l.addFreshEntity(e);
            return true;
        }
        return false;
    }

    /** Para las escenas de ayuda. */
    public void demo(int tipo, float talla, int espera) {
        entityData.set(TIPO, tipo);
        entityData.set(TALLA, talla);
        entityData.set(ESPERA, espera);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(TIPO, 0);
        b.define(TALLA, 1f);
        b.define(ESPERA, 0);
    }

    public int tipo() {
        return entityData.get(TIPO);
    }

    public float talla() {
        return entityData.get(TALLA);
    }

    /** De 0 (dentro del suelo) a 1 (fuera del todo). */
    public float fuera(float pt) {
        float t = tickCount + pt - entityData.get(ESPERA);
        if (t < 0)
            return 0;
        float sube = Mth.clamp(t / SALE, 0, 1), baja = Mth.clamp((t - DURA + 9) / 9, 0, 1);
        return (1 - (1 - sube) * (1 - sube)) * (1 - baja * baja);
    }

    private BlockState bloque() {
        return tipo() == 4 ? PlanetaBlocks.ROCA.getDefaultState() : PlanetaBlocks.CRISTALES.get(Mth.clamp(tipo(), 0, 3)).getDefaultState();
    }

    @Override
    public void tick() {
        super.tick();
        int t = tickCount - entityData.get(ESPERA);
        if (t < 0) {
            if (level().isClientSide && tipo() != 4)
                level().addParticle(ParticleTypes.CRIT, getX() + random.nextGaussian() * 0.3, getY() + 0.1, getZ() + random.nextGaussian() * 0.3, 0, 0.2, 0);
            return;
        }
        if (t == 0 && level().isClientSide)
            for (int i = 0; i < 12; i++)
                level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, bloque()), getX() + random.nextGaussian() * 0.4, getY() + 0.2, getZ() + random.nextGaussian() * 0.4, random.nextGaussian() * 0.1, 0.3, random.nextGaussian() * 0.1);
        if (!(level() instanceof ServerLevel l)) {
            if (t > DURA)
                discard();
            return;
        }
        if (t == 0)
            playSound(tipo() == 4 ? SoundEvents.DEEPSLATE_BREAK : SoundEvents.AMETHYST_CLUSTER_BREAK, 1.2f, 0.6f + random.nextFloat() * 0.3f);
        if (t == 2) {
            Entity de = dueno == null ? null : l.getEntity(dueno);
            DamageSource por = de instanceof Player p ? damageSources().playerAttack(p) : de instanceof LivingEntity v ? damageSources().mobAttack(v) : damageSources().generic();
            float k = talla();
            for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.5 * k, 0, 0.5 * k).expandTowards(0, 1.6 * k, 0), v -> v != de && v.isAlive() && !suyo(de, v)))
                if (v.hurt(por, dano)) {
                    v.setDeltaMovement(v.getDeltaMovement().add(0, 0.55 * (1 - v.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE)), 0));
                    v.hurtMarked = true;
                }
        }
        if (t > DURA)
            discard();
    }

    /** Las mascotas del que la saca, y el que comparte su mismo bando, no se tocan. */
    private static boolean suyo(@Nullable Entity de, LivingEntity v) {
        return de != null && (v.isAlliedTo(de) || v instanceof OwnableEntity o && de.getUUID().equals(o.getOwnerUUID()) || v instanceof TamableAnimal t && t.isTame() && de instanceof Player);
    }

    @Override
    public boolean hurt(DamageSource s, float n) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Tipo", tipo());
        tag.putFloat("Talla", talla());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(TIPO, tag.getInt("Tipo"));
        entityData.set(TALLA, tag.contains("Talla") ? tag.getFloat("Talla") : 1);
    }
}
