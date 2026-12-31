package com.voltaje.cromo.ciber;

import java.util.Optional;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoRegistro;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** El cuerpo del que está conectado, dormido donde lo dejó. Si alguien le pega, su dueño vuelve de golpe. */
public class CuerpoRedEntity extends Mob {

    private static final EntityDataAccessor<Optional<UUID>> DUENO = SynchedEntityData.defineId(CuerpoRedEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> SILLON = SynchedEntityData.defineId(CuerpoRedEntity.class, EntityDataSerializers.BOOLEAN);

    public CuerpoRedEntity(EntityType<? extends CuerpoRedEntity> type, Level level) {
        super(type, level);
        setNoAi(true);
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes();
    }

    @Nullable
    public static CuerpoRedEntity dejar(ServerPlayer p, Vec3 donde, float yaw, boolean sillon) {
        ServerLevel level = p.serverLevel();
        CuerpoRedEntity c = CromoRegistro.CUERPO_RED.get().create(level);
        if (c == null)
            return null;
        c.entityData.set(DUENO, Optional.of(p.getUUID()));
        c.entityData.set(SILLON, sillon);
        c.moveTo(donde.x, donde.y, donde.z, yaw, 0);
        c.yBodyRot = c.yHeadRot = yaw;
        c.setCustomName(p.getName());
        for (EquipmentSlot s : EquipmentSlot.values())
            if (s.isArmor()) {
                c.setItemSlot(s, p.getItemBySlot(s).copy());
                c.setDropChance(s, 0);
            }
        level.addFreshEntity(c);
        return c;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(DUENO, Optional.empty());
        b.define(SILLON, false);
    }

    @Nullable
    public UUID dueno() {
        return entityData.get(DUENO).orElse(null);
    }

    /** Para las escenas de ayuda. */
    public void recostar() {
        entityData.set(SILLON, true);
    }

    /** Si está recostado en un sillón o tumbado en el suelo. */
    public boolean enSillon() {
        return entityData.get(SILLON);
    }

    @Override
    public void tick() {
        super.tick();
        // si su dueño ya no está conectado, sobra
        if (level() instanceof ServerLevel server && tickCount % 20 == 0 && dueno() != null
                && !(server.getServer().getPlayerList().getPlayer(dueno()) instanceof ServerPlayer p && Conexion.de(p).dentro && getUUID().equals(Conexion.de(p).cuerpo)))
            discard();
    }

    @Override
    public boolean hurt(DamageSource s, float dano) {
        if (level().isClientSide || isRemoved())
            return false;
        if (s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            discard();
            dano = 0;
        }
        if (dueno() != null)
            Sesiones.tocado(level().getServer(), dueno(), dano);
        hurtTime = hurtDuration = 10;
        level().broadcastDamageEvent(this, s);
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(net.minecraft.world.entity.Entity e) {
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }
}
