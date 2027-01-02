package com.voltaje.enjambre.ser;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.base.Colonia;
import com.voltaje.enjambre.base.EdificioBlockEntity;
import com.voltaje.enjambre.base.TronoBlockEntity;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Una cría de nuestra propia reina: nace sabiendo un oficio y trabaja para el nido, esté o no su dueño. */
public class HijaEntity extends CriaEntity {

    public static final int MINERA = 0, CONSTRUCTORA = 1, SOLDADO = 2, CASTAS = 3;
    private static final int CONSTRUIR = 4;
    private static final EntityDataAccessor<Integer> CASTA = SynchedEntityData.defineId(HijaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SUELDA = SynchedEntityData.defineId(HijaEntity.class, EntityDataSerializers.BOOLEAN);
    /** Hasta dónde se aleja de su reina. */
    public static final int LEJOS = 30;

    private BlockPos casa = BlockPos.ZERO;
    @Nullable
    private BlockPos tarea;
    private final List<ItemStack> bolsa = new ArrayList<>();
    private int muerde = 0, espera = 0, huerfana = 0, viajes = 0, suelda = 0;

    public HijaEntity(EntityType<? extends HijaEntity> t, Level l) {
        super(t, l);
    }

    public static AttributeSupplier.Builder atributos() {
        return CriaEntity.atributos().add(Attributes.MAX_HEALTH, 18).add(Attributes.ARMOR, 2);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(CASTA, MINERA);
        b.define(SUELDA, false);
    }

    public int casta() {
        return Math.floorMod(entityData.get(CASTA), CASTAS);
    }

    /** ¿Está soldando? */
    public boolean trabaja() {
        return entityData.get(SUELDA);
    }

    public void casta(int c) {
        entityData.set(CASTA, c);
        if (c == SOLDADO) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(44);
            getAttribute(Attributes.SCALE).setBaseValue(1.7);
            getAttribute(Attributes.ARMOR).setBaseValue(8);
            setHealth(44);
        } else if (c == CONSTRUCTORA)
            getAttribute(Attributes.SCALE).setBaseValue(1.2);
    }

    /** Lo que dibuja: las mismas herramientas que las otras crías, y el soplete de las constructoras. */
    @Override
    public int trabajo() {
        return switch (casta()) {
            case MINERA -> MINAR;
            case SOLDADO -> LUCHAR;
            default -> CONSTRUIR;
        };
    }

    public static HijaEntity nacer(ServerLevel l, TronoBlockEntity t, int casta) {
        HijaEntity e = new HijaEntity(EnjambreRegistro.HIJA.get(), l);
        Vec3 a = t.getBlockPos().getBottomCenter();
        double g = l.random.nextDouble() * Math.PI * 2;
        e.moveTo(a.x + Math.cos(g) * 1.3, a.y + 0.3, a.z + Math.sin(g) * 1.3, l.random.nextFloat() * 360, 0);
        e.casta(casta);
        e.casa = t.getBlockPos();
        e.duena(t.dueno, t.color);
        e.setDeltaMovement(Math.cos(g) * 0.2, 0.3, Math.sin(g) * 0.2);
        l.addFreshEntity(e);
        return e;
    }

    @Nullable
    private TronoBlockEntity trono() {
        return level().isLoaded(casa) && level().getBlockEntity(casa) instanceof TronoBlockEntity t && !t.isRemoved() ? t : null;
    }

    // ------------------------------------------------------------------ trabajar

    @Override
    protected void trabajar() {
        noPhysics = nube();
        if (espera > 0)
            espera--;
        if (suelda > 0 != trabaja())
            entityData.set(SUELDA, suelda > 0);
        suelda = Math.max(0, suelda - 1);
        ServerLevel l = (ServerLevel) level();
        if (!l.isLoaded(casa))
            return;
        TronoBlockEntity t = trono();
        NidoBlockEntity n = t == null ? null : t.nido();
        if (t == null) {
            // sin su reina se van deshaciendo
            if (++huerfana > 200 && huerfana % 20 == 0)
                hurt(damageSources().starve(), 3);
            return;
        }
        huerfana = 0;
        if (tickCount % 20 == getId() % 20) {
            t.presente(this);
            if (color() != t.color)
                color(t.color);
            if (n != null && getHealth() < getMaxHealth() && n.masa > 20) {
                n.masa -= 0.5f;
                heal(2);
            }
        }
        if (distanceToSqr(casa.getCenter()) > 70 * 70) {
            moveTo(casa.getX() + 0.5, casa.getY() + 1, casa.getZ() + 2.5, getYRot(), 0);
            tarea = null;
            return;
        }
        if (n == null) {
            pasear(l, t, null);
            return;
        }
        switch (casta()) {
            case MINERA -> minar(l, t, n);
            case CONSTRUCTORA -> construir(l, t, n);
            default -> guardar(l, t, n);
        }
    }

    /** Da una vuelta por el manto. */
    private void pasear(ServerLevel l, TronoBlockEntity t, @Nullable NidoBlockEntity n) {
        if (tarea == null || tickCount % 160 == getId() % 160) {
            BlockPos q = n == null ? null : n.colonia.alguna(random);
            tarea = q != null && q.distSqr(casa) < LEJOS * LEJOS ? q : casa.offset(random.nextInt(9) - 4, 0, random.nextInt(9) - 4);
        }
        ir(tarea.getBottomCenter(), 1.6, 0.9, false);
    }

    // --- minera

    private void minar(ServerLevel l, TronoBlockEntity t, NidoBlockEntity n) {
        if (viajes >= 3 || viajes > 0 && tarea == null) {
            if (!ir(n.getBlockPos().getBottomCenter().add(0, 0.3, 0), 2.3, 1.4, false))
                return;
            bolsa.forEach(n::recibe);
            bolsa.clear();
            viajes = 0;
            tarea = null;
            escena(MINAR, nube(), null, ItemStack.EMPTY);
            n.getLevel().playSound(null, n.getBlockPos(), EnjambreRegistro.SON_ABSORBER.get(), net.minecraft.sounds.SoundSource.BLOCKS, 0.4f, 1.3f);
            t.entrega();
            return;
        }
        if (tarea == null || !l.getBlockState(tarea).is(net.neoforged.neoforge.common.Tags.Blocks.ORES)) {
            muerde = 0;
            tarea = t.veta(l);
            escena(MINAR, nube(), null, lleva());
            if (tarea == null) {
                if (viajes == 0)
                    ir(casa.getBottomCenter().add((getId() % 5 - 2) * 1.3, 0, (getId() % 7 - 3) * 1.1), 2, 0.9, false);
                return;
            }
        }
        Vec3 a = Vec3.atBottomCenterOf(tarea).add(0, 0.2, 0);
        if (!ir(a, nube() ? 0.7 : 1.7, 1.3, true))
            return;
        if (masca() == null)
            escena(MINAR, nube(), tarea, lleva());
        getLookControl().setLookAt(a);
        if (tickCount % 12 == 0)
            Ataques.sonar(this, EnjambreRegistro.SON_ABSORBER.get(), 0.2f, 1.5f + random.nextFloat() * 0.3f);
        if (++muerde < 44)
            return;
        muerde = 0;
        BlockState st = l.getBlockState(tarea);
        List<ItemStack> da = Block.getDrops(st, l, tarea, null, this, new ItemStack(Items.NETHERITE_PICKAXE));
        // deja roca en su sitio, como el extractor: la mina no se cae a trozos
        l.setBlockAndUpdate(tarea, (tarea.getY() < 0 ? Blocks.DEEPSLATE : l.dimension() == Level.NETHER ? Blocks.NETHERRACK : Blocks.STONE).defaultBlockState());
        Red.devorado(l, this, List.of(tarea), List.of(Block.getId(st)));
        bolsa.addAll(da);
        viajes++;
        escena(MINAR, nube(), null, da.isEmpty() ? ItemStack.EMPTY : da.get(0).copyWithCount(1));
        tarea = null;
        if (viajes < 3)
            tarea = t.veta(l);
    }

    // --- constructora

    private void construir(ServerLevel l, TronoBlockEntity t, NidoBlockEntity n) {
        BlockPos obra = n.obrando();
        if (obra != null) {
            // se pone cerca de la pieza que toca, y la sueldan entre todas
            Vec3 c = n.getBlockPos().getBottomCenter(), d = new Vec3(obra.getX() + 0.5 - c.x, 0, obra.getZ() + 0.5 - c.z);
            double r = d.horizontalDistance();
            Vec3 a = c.add(r < 0.1 ? Vec3.ZERO : d.normalize().scale(Math.max(0, r - 2.5))).add(Math.cos(getId() * 2.4) * 1.5, 0, Math.sin(getId() * 2.4) * 1.5);
            ir(a, 2.5, 1.5, false);
            if (distanceToSqr(obra.getCenter()) < 15 * 15) {
                n.ayudar();
                soldar(l, obra);
            }
            return;
        }
        // un edificio a medio crecer
        if (tickCount % 20 == getId() % 20 && (tarea == null || !(l.getBlockEntity(tarea) instanceof EdificioBlockEntity))) {
            for (EdificioBlockEntity e : n.colonia.edificios)
                if (!e.listo()) {
                    tarea = e.getBlockPos();
                    break;
                }
        }
        if (tarea != null && l.getBlockEntity(tarea) instanceof EdificioBlockEntity e && !e.listo()) {
            if (ir(tarea.getBottomCenter(), 2.6, 1.5, false)) {
                e.crecido++;
                soldar(l, tarea);
            }
            return;
        }
        // y si no, lleva el manto más lejos
        if (tarea == null || muerde == 0) {
            if (tickCount % 30 != getId() % 30)
                return;
            BlockPos q = n.masa > 40 ? n.colonia.borde(l, Math.min(n.colonia.lejos(), LEJOS)) : null;
            if (q == null) {
                pasear(l, t, n);
                return;
            }
            tarea = q;
            muerde = 1;
        }
        if (!ir(tarea.getBottomCenter(), 1.8, 1.2, false))
            return;
        soldar(l, tarea);
        if (++muerde < 24)
            return;
        muerde = 0;
        if (Colonia.pon(l, tarea)) {
            n.ganar(-0.5f);
            n.colonia.pronto();
        }
        tarea = null;
    }

    private void soldar(ServerLevel l, BlockPos q) {
        getLookControl().setLookAt(q.getCenter());
        if (tickCount % 5 == getId() % 5)
            l.sendParticles(EnjambreRegistro.CHISPA.get(), q.getX() + 0.5, q.getY() + 0.3, q.getZ() + 0.5, 3, 0.25, 0.15, 0.25, 0.04);
        if (tickCount % 3 == 0) {
            // el chorro de nanites que va de ella a la pieza
            Vec3 a = position().add(0, 0.35, 0), b = q.getCenter().subtract(a);
            double k = (tickCount % 12) / 12.0;
            l.sendParticles(EnjambreRegistro.CHISPA.get(), a.x + b.x * k, a.y + b.y * k, a.z + b.z * k, 2, 0.05, 0.05, 0.05, 0.005);
        }
        suelda = 8;
    }

    // --- soldado

    private boolean enemigo(LivingEntity v) {
        return v instanceof Enemy && v.isAlive() && !v.isInvulnerable() && Cuerpo.alien(v) == null;
    }

    private void guardar(ServerLevel l, TronoBlockEntity t, NidoBlockEntity n) {
        LivingEntity v = getTarget();
        if (v == null || !enemigo(v) || v.distanceToSqr(casa.getCenter()) > (LEJOS + 10) * (LEJOS + 10)) {
            v = null;
            if (tickCount % 10 == getId() % 10)
                v = l.getNearestEntity(l.getEntitiesOfClass(LivingEntity.class, new AABB(n.getBlockPos()).inflate(LEJOS, 12, LEJOS), this::enemigo), net.minecraft.world.entity.ai.targeting.TargetingConditions.forNonCombat().ignoreLineOfSight(), this, getX(), getY(), getZ());
            setTarget(v);
            setAggressive(v != null);
        }
        if (v == null) {
            pasear(l, t, n);
            return;
        }
        if (!ir(v.position(), 1.5 + v.getBbWidth() / 2, 1.5, false) || espera > 0)
            return;
        espera = 16;
        Vec3 d = v.position().subtract(position());
        d = d.horizontalDistance() < 0.1 ? Vec3.ZERO : new Vec3(d.x, 0, d.z).normalize();
        setDeltaMovement(d.x * 0.45, 0.32, d.z * 0.45);
        v.invulnerableTime = 0;
        if (v.hurt(damageSources().mobAttack(this), 5 + 1.5f * n.nivel))
            Ataques.sonar(this, EnjambreRegistro.SON_DOLOR.get(), 0.5f, 1.1f);
        if (!v.isAlive())
            n.ganar(Math.min(12, v.getMaxHealth() * 0.2f));
    }

    // ------------------------------------------------------------------ lo demás

    /** Qué está haciendo, para las pruebas. */
    public String cuenta() {
        return "viajes " + viajes + ", tarea " + tarea + ", bolsa " + bolsa + ", en " + blockPosition() + (nube() ? " nube" : "");
    }

    /** Lo que llevaba encima, que se queda quien la recoge. */
    public List<ItemStack> vaciar() {
        List<ItemStack> l = new ArrayList<>(bolsa);
        bolsa.clear();
        return l;
    }

    @Override
    public void die(DamageSource s) {
        super.die(s);
        if (!(level() instanceof ServerLevel))
            return;
        for (ItemStack x : bolsa)
            spawnAtLocation(x);
        bolsa.clear();
        TronoBlockEntity t = trono();
        if (t != null)
            t.baja(getUUID());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("Casta", casta());
        t.putLong("Casa", casa.asLong());
        t.putInt("Viajes", viajes);
        ListTag l = new ListTag();
        HolderLookup.Provider r = registryAccess();
        for (ItemStack s : bolsa)
            if (!s.isEmpty())
                l.add(s.save(r));
        t.put("Bolsa", l);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        float v = t.getFloat("Health");
        casta(t.getInt("Casta"));
        if (v > 0)
            setHealth(v);
        casa = BlockPos.of(t.getLong("Casa"));
        viajes = t.getInt("Viajes");
        bolsa.clear();
        for (Tag x : t.getList("Bolsa", Tag.TAG_COMPOUND))
            ItemStack.parse(registryAccess(), x).ifPresent(bolsa::add);
    }
}
