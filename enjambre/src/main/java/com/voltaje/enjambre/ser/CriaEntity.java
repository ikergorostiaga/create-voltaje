package com.voltaje.enjambre.ser;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.annotation.Nullable;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/** Una cría: un puñado de nanites con seis patas que hace el trabajo que le manden. Si no encuentra camino, se deshace en una nube y pasa por donde sea. */
public class CriaEntity extends PathfinderMob implements OwnableEntity {

    public static final int SEGUIR = 0, LUCHAR = 1, MINAR = 2, RECOGER = 3;
    public static final String[] TRABAJOS = { "seguir", "luchar", "minar", "recoger" };
    private static final EntityDataAccessor<Optional<UUID>> DUENO = SynchedEntityData.defineId(CriaEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> TRABAJO = SynchedEntityData.defineId(CriaEntity.class, EntityDataSerializers.INT), COLOR = SynchedEntityData.defineId(CriaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> NUBE = SynchedEntityData.defineId(CriaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<BlockPos>> MASCA = SynchedEntityData.defineId(CriaEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<ItemStack> LLEVA = SynchedEntityData.defineId(CriaEntity.class, EntityDataSerializers.ITEM_STACK);

    /** Solo en el servidor: su dueño, para no buscarlo a cada rato. */
    @Nullable
    private ServerPlayer amo;
    /** Donde estaba el dueño cuando le mandó el trabajo: busca por allí. */
    private BlockPos zona = BlockPos.ZERO;
    @Nullable
    private BlockPos veta;
    private double mejor = 999;
    private static final Direction[] SALIDAS = { Direction.UP, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.DOWN };
    private int atasco = 0, espera = 0, muerde = 0, cargas = 0, salida = 0;
    private float masa = 0;
    /** Está encima de otra. */
    private boolean junta = false;
    private final int[] materias = new int[Materia.TODAS.length];
    /** Cuánto camina, para mover las patas (solo para el dibujo). */
    public float anda = 0, andaAntes = 0, nubosa = 0, nubosaAntes = 0;

    public CriaEntity(EntityType<? extends CriaEntity> t, Level l) {
        super(t, l);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder atributos() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 14).add(Attributes.MOVEMENT_SPEED, 0.32).add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.SAFE_FALL_DISTANCE, 40);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(DUENO, Optional.empty());
        b.define(TRABAJO, SEGUIR);
        b.define(COLOR, Cuerpo.COLORES[0]);
        b.define(NUBE, false);
        b.define(MASCA, Optional.empty());
        b.define(LLEVA, ItemStack.EMPTY);
    }

    // ------------------------------------------------------------------ de quién es y qué hace

    public void nace(ServerPlayer p, Cuerpo c) {
        amo = p;
        entityData.set(DUENO, Optional.of(p.getUUID()));
        entityData.set(COLOR, c.color);
        mandar(SEGUIR);
    }

    /** Las de la reina son de quien sea su trono, esté conectado o no. */
    protected void duena(@Nullable UUID de, int color) {
        entityData.set(DUENO, Optional.ofNullable(de));
        entityData.set(COLOR, color);
    }

    /** ¿Es una de las de alguien, y no de la colmena rival? */
    public static boolean mansa(net.minecraft.world.entity.Entity e) {
        return e instanceof CriaEntity c && !(c instanceof Enemy);
    }

    @Nullable
    @Override
    public UUID getOwnerUUID() {
        return entityData.get(DUENO).orElse(null);
    }

    public boolean es(Player p) {
        return entityData.get(DUENO).map(p.getUUID()::equals).orElse(false);
    }

    public int trabajo() {
        return Math.floorMod(entityData.get(TRABAJO), TRABAJOS.length);
    }

    public int color() {
        return entityData.get(COLOR);
    }

    protected void color(int c) {
        entityData.set(COLOR, c);
    }

    public boolean nube() {
        return entityData.get(NUBE);
    }

    @Nullable
    public BlockPos masca() {
        return entityData.get(MASCA).orElse(null);
    }

    public ItemStack lleva() {
        return entityData.get(LLEVA);
    }

    /** En las escenas de ayuda no hay servidor que mande. */
    public void escena(int trabajo, boolean nube, @Nullable BlockPos masca, ItemStack lleva) {
        entityData.set(TRABAJO, trabajo);
        entityData.set(NUBE, nube);
        entityData.set(MASCA, Optional.ofNullable(masca));
        entityData.set(LLEVA, lleva);
    }

    public int cargas() {
        return cargas;
    }

    public void mandar(int que) {
        entityData.set(TRABAJO, que);
        zona = amo == null ? blockPosition() : amo.blockPosition();
        veta = null;
        muerde = 0;
        entityData.set(MASCA, Optional.empty());
        setTarget(null);
        mejor = 999;
        atasco = 0;
    }

    @Nullable
    protected ServerPlayer amo() {
        if (amo != null && !amo.isRemoved() && amo.level() == level())
            return amo;
        UUID u = entityData.get(DUENO).orElse(null);
        amo = u == null || getServer() == null ? null : getServer().getPlayerList().getPlayer(u);
        return amo != null && amo.level() == level() ? amo : null;
    }

    // ------------------------------------------------------------------ moverse

    private void nube(boolean si) {
        if (nube() == si)
            return;
        entityData.set(NUBE, si);
        noPhysics = si;
        setNoGravity(si);
        setDeltaMovement(Vec3.ZERO);
        if (!si)
            fallDistance = 0;
        else
            Ataques.sonar(this, EnjambreRegistro.SON_LIQUIDO.get(), 0.25f, 1.9f);
    }

    /** Va hacia allí, andando si puede y si no hecha una nube. Dice si ya ha llegado. */
    protected boolean ir(Vec3 a, double cerca, double prisa, boolean dentro) {
        double d = position().distanceTo(a);
        if (d <= cerca && (!nube() || dentro || level().noCollision(this))) {
            if (!dentro)
                nube(false);
            getNavigation().stop();
            mejor = 999;
            atasco = 0;
            salida = 0;
            return true;
        }
        getLookControl().setLookAt(a.x, a.y, a.z);
        if (nube()) {
            getNavigation().stop();
            // si va a salir de la nube, no se mete dentro de lo que busca (un nido, un cofre): apunta a un lado libre, primero por encima
            Direction s = SALIDAS[salida];
            Vec3 v = (dentro ? a : a.add(Vec3.atLowerCornerOf(s.getNormal()).scale(Math.min(1.35, cerca * 0.75)))).subtract(position());
            if (!dentro && v.length() < 0.05)
                salida = (salida + 1) % SALIDAS.length;
            v = v.length() < 0.34 ? v : v.normalize().scale(0.34);
            if (pasa(position().add(v)))
                setPos(position().add(v));
            return false;
        }
        if (tickCount % 8 == getId() % 8 || getNavigation().isDone())
            getNavigation().moveTo(a.x, a.y, a.z, prisa);
        if (d < mejor - 0.4) {
            mejor = d;
            atasco = 0;
        } else if (++atasco > 26) {
            atasco = 0;
            mejor = 999;
            nube(true);
        }
        return false;
    }

    /** Hecha una nube, ¿puede meterse por ahí? Las nuestras, siempre. */
    protected boolean pasa(Vec3 a) {
        return true;
    }

    @Override
    public void travel(Vec3 v) {
        if (!nube())
            super.travel(v);
    }

    // ------------------------------------------------------------------ trabajar

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        trabajar();
    }

    protected void trabajar() {
        if (espera > 0)
            espera--;
        noPhysics = nube();
        ServerPlayer p = amo();
        Cuerpo c = Cuerpo.alien(p);
        if (c == null) {
            // sin su dueño se queda quieta
            getNavigation().stop();
            if (nube() && level().noCollision(this))
                nube(false);
            return;
        }
        if (tickCount % 20 == 0) {
            if (color() != c.color)
                color(c.color);
            // la masa del dueño la va remendando
            if (getHealth() < getMaxHealth() && distanceToSqr(p) < 20 * 20 && c.masa > 30) {
                c.masa -= 1;
                heal(2);
            }
        }
        switch (trabajo()) {
            case LUCHAR -> {
                if (!luchar(p, c, 18))
                    seguir(p);
            }
            case MINAR -> minar((ServerLevel) level(), p, c);
            case RECOGER -> recoger(p, c);
            default -> {
                LivingEntity malo = p.getLastHurtByMob();
                if (malo == null || !malo.isAlive() || malo.distanceToSqr(p) > 14 * 14 || !Ataques.vale(p, malo) || p.tickCount - p.getLastHurtByMobTimestamp() > 200)
                    seguir(p);
                else
                    pegar(p, c, malo);
            }
        }
    }

    private void seguir(ServerPlayer p) {
        double d = distanceToSqr(p);
        if (d > 44 * 44) {
            moveTo(p.getX(), p.getY() + 0.2, p.getZ(), getYRot(), 0);
            nube(false);
            return;
        }
        // cada una a su sitio alrededor, para que no vayan todas encima
        double a = getId() * 2.4;
        if (tickCount % 15 == getId() % 15)
            junta = d <= 4 * 4 && !level().getEntitiesOfClass(CriaEntity.class, getBoundingBox().inflate(0.1, 0.5, 0.1), x -> x != this && x.distanceToSqr(this) < 0.55 * 0.55 && x.getId() > getId()).isEmpty();
        if (d > 4 * 4 || nube() || junta)
            ir(p.position().add(Math.cos(a) * 1.8, 0, Math.sin(a) * 1.8), 1.3, d > 9 * 9 ? 1.6 : 1.1, false);
        else
            getNavigation().stop();
    }

    private boolean luchar(ServerPlayer p, Cuerpo c, double lejos) {
        LivingEntity t = getTarget();
        if (t == null || !t.isAlive() || t.distanceToSqr(p) > (lejos + 6) * (lejos + 6)) {
            setTarget(null);
            if (tickCount % 10 != getId() % 10)
                return false;
            t = level().getNearestEntity(level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(lejos, 8, lejos), x -> x instanceof Enemy && Ataques.vale(p, x)), net.minecraft.world.entity.ai.targeting.TargetingConditions.forNonCombat().ignoreLineOfSight(), this, getX(),
                    getY(), getZ());
            if (t == null)
                return false;
            setTarget(t);
        }
        pegar(p, c, t);
        return true;
    }

    private void pegar(ServerPlayer p, Cuerpo c, LivingEntity t) {
        if (!ir(t.position(), 1.2 + t.getBbWidth() / 2, 1.5, false) || espera > 0)
            return;
        espera = 13;
        Vec3 d = t.position().subtract(position());
        d = d.horizontalDistance() < 0.1 ? Vec3.ZERO : new Vec3(d.x, 0, d.z).normalize();
        setDeltaMovement(d.x * 0.35, 0.3, d.z * 0.35);
        t.invulnerableTime = 0;
        if (t.hurt(damageSources().mobAttack(this), 3 + 1.5f * c.nivel(Habilidad.FILO)))
            Ataques.sonar(this, EnjambreRegistro.SON_DOLOR.get(), 0.4f, 1.7f);
        if (!t.isAlive()) {
            // lo que mata alimenta al enjambre
            Evolucion.recibir(p, c, new Alimento.Da(Math.min(20, t.getMaxHealth() * 0.3f), Materia.ORGANICO, 2), 1);
            Logros.dar(p, "cria_lucha");
        }
    }

    // ------------------------------------------------------------------ minar

    private boolean ocupada(BlockPos q) {
        return !level().getEntitiesOfClass(CriaEntity.class, getBoundingBox().inflate(28), x -> x != this && q.equals(x.veta)).isEmpty();
    }

    /** ¿Es mineral, y la garra del dueño lo saca? */
    private static boolean mineral(ServerLevel l, BlockPos q, Cuerpo c) {
        BlockState st = l.getBlockState(q);
        return st.is(Tags.Blocks.ORES) && Devorar.comestible(l, q, st) && Absorber.puede(st, c.nivel(Habilidad.GARRA));
    }

    private void minar(ServerLevel l, ServerPlayer p, Cuerpo c) {
        if (cargas >= 4 || cargas > 0 && veta == null && muerde == 0) {
            if (entregar(l, p, c))
                mejor = 999;
            return;
        }
        if (veta == null || !mineral(l, veta, c)) {
            veta = null;
            muerde = 0;
            entityData.set(MASCA, Optional.empty());
            if (tickCount % 20 != getId() % 20) {
                getNavigation().stop();
                return;
            }
            veta = BlockPos.findClosestMatch(zona, 14, 10, q -> mineral(l, q, c) && !ocupada(q)).map(BlockPos::immutable).orElse(null);
            if (veta == null) {
                if (cargas > 0)
                    return;
                mandar(SEGUIR);
                Cuerpo.decir(p, "Una cría ha vuelto: por aquí cerca no queda mineral que podamos sacar");
            }
            return;
        }
        Vec3 a = Vec3.atBottomCenterOf(veta).add(0, 0.2, 0);
        if (!ir(a, nube() ? 0.7 : 1.7, 1.3, true))
            return;
        if (masca() == null)
            entityData.set(MASCA, Optional.of(veta));
        getLookControl().setLookAt(a);
        if (tickCount % 12 == 0)
            Ataques.sonar(this, EnjambreRegistro.SON_ABSORBER.get(), 0.25f, 1.5f + random.nextFloat() * 0.3f);
        BlockState st = l.getBlockState(veta);
        if (++muerde < Math.clamp(Absorber.tiempo(l, veta, st, c, 1) * 2L, 24, 110))
            return;
        muerde = 0;
        Alimento.Da d = Alimento.de(st);
        masa += d.masa();
        if (d.materia() != null)
            materias[d.materia().ordinal()] += d.cuanta();
        l.removeBlock(veta, false);
        Red.devorado(l, this, List.of(veta), List.of(Block.getId(st)));
        Ataques.sonar(this, EnjambreRegistro.SON_DEVORAR.get(), 0.4f, 1.5f);
        cargas++;
        // el resto de la veta, lo primero
        BlockPos q = veta;
        veta = null;
        for (BlockPos x : BlockPos.betweenClosed(q.offset(-1, -1, -1), q.offset(1, 1, 1)))
            if (mineral(l, x, c) && !ocupada(x)) {
                veta = x.immutable();
                break;
            }
        entityData.set(MASCA, Optional.empty());
    }

    /** Lleva lo que tiene al nido, si hay uno cerca; si no, al dueño. */
    private boolean entregar(ServerLevel l, ServerPlayer p, Cuerpo c) {
        NidoBlockEntity n = NidoBlockEntity.cerca(l, blockPosition(), p, 48);
        boolean alNido = n != null && (distanceToSqr(n.getBlockPos().getCenter()) < distanceToSqr(p) || distanceToSqr(p) > 40 * 40);
        Vec3 a = alNido ? n.getBlockPos().getBottomCenter().add(0, 0.3, 0) : p.position();
        if (!ir(a, alNido ? 2.2 : 1.6, 1.5, false))
            return false;
        if (alNido)
            n.ganar(masa);
        for (Materia m : Materia.TODAS)
            if (materias[m.ordinal()] > 0) {
                Evolucion.recibir(p, c, new Alimento.Da(0, m, materias[m.ordinal()]), 1);
                materias[m.ordinal()] = 0;
            }
        if (!alNido)
            c.ganar(masa);
        c.avisar();
        masa = 0;
        cargas = 0;
        Red.efecto(l, Red.TRAGA, alNido ? this : p, position(), 0.4f, color());
        Ataques.sonar(this, EnjambreRegistro.SON_ABSORBER.get(), 0.5f, 1.2f);
        Logros.dar(p, "cria_mina");
        return true;
    }

    // ------------------------------------------------------------------ recoger

    private void recoger(ServerPlayer p, Cuerpo c) {
        if (!lleva().isEmpty()) {
            if (!ir(p.position(), 1.5, 1.5, false))
                return;
            ItemStack s = lleva().copy();
            entityData.set(LLEVA, ItemStack.EMPTY);
            CuerpoEventos.dar(p, s);
            level().playSound(null, getX(), getY(), getZ(), net.minecraft.sounds.SoundEvents.ITEM_PICKUP, net.minecraft.sounds.SoundSource.PLAYERS, 0.3f, 1.6f);
            Logros.dar(p, "cria_recoge");
            return;
        }
        ItemEntity mejorCosa = null;
        double cerca = 999;
        for (ItemEntity x : level().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(18, 10, 18), x -> x.isAlive() && !x.getItem().isEmpty() && (x.getOwner() != p || x.tickCount > 100))) {
            // cada cría prefiere una distinta
            double d = x.distanceTo(this) + Math.floorMod(x.getId() * 7 + getId() * 13, 5);
            if (d < cerca) {
                cerca = d;
                mejorCosa = x;
            }
        }
        if (mejorCosa == null) {
            seguir(p);
            return;
        }
        if (ir(mejorCosa.position(), 1, 1.5, false)) {
            entityData.set(LLEVA, mejorCosa.getItem().copy());
            mejorCosa.discard();
        }
    }

    // ------------------------------------------------------------------ lo demás

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide)
            return;
        andaAntes = anda;
        anda += (float) Math.min(0.5, Math.sqrt((getX() - xo) * (getX() - xo) + (getZ() - zo) * (getZ() - zo)) * 1.6);
        nubosaAntes = nubosa;
        nubosa = net.minecraft.util.Mth.approach(nubosa, nube() ? 1 : 0, 0.14f);
    }

    /** Lo que vale si se vuelve a meter en el cuerpo. */
    public float vale() {
        return Crias.MASA * 0.75f * getHealth() / getMaxHealth();
    }

    @Override
    public boolean hurt(DamageSource s, float n) {
        if (s.is(DamageTypes.DROWN) || s.is(DamageTypes.IN_WALL) || s.is(DamageTypes.CRAMMING) || s.getEntity() instanceof CriaEntity x && x.getClass() == getClass() || s.getEntity() instanceof Player p && es(p))
            return false;
        return super.hurt(s, s.is(DamageTypeTags.IS_LIGHTNING) ? n * 2 : nube() ? n * 0.4f : n);
    }

    @Override
    public void die(DamageSource s) {
        super.die(s);
        if (!(level() instanceof ServerLevel l))
            return;
        Red.efecto(l, Red.SALPICA, this, position().add(0, 0.2, 0), 0.7f, color());
        if (!lleva().isEmpty())
            spawnAtLocation(lleva().copy());
        ServerPlayer p = amo();
        if (p != null && getClass() == CriaEntity.class)
            Cuerpo.decir(p, "Hemos perdido una cría");
    }

    @Override
    protected void tickDeath() {
        deathTime += 2;
        if (deathTime >= 12 && !level().isClientSide && !isRemoved()) {
            level().broadcastEntityEvent(this, (byte) 60);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    protected boolean canRide(net.minecraft.world.entity.Entity e) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return !nube() && super.isPushable();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return EnjambreRegistro.SON_DOLOR.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return EnjambreRegistro.SON_VACIO.get();
    }

    @Override
    public float getVoicePitch() {
        return 1.7f + 0.2f * random.nextFloat();
    }

    @Override
    protected float getSoundVolume() {
        return 0.5f;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        entityData.get(DUENO).ifPresent(u -> t.putUUID("Dueno", u));
        t.putInt("Trabajo", trabajo());
        t.putInt("Color", color());
        t.putBoolean("Nube", nube());
        t.putLong("Zona", zona.asLong());
        t.putFloat("Carga", masa);
        t.putInt("Cargas", cargas);
        t.putIntArray("Materias", materias);
        HolderLookup.Provider r = registryAccess();
        if (!lleva().isEmpty())
            t.put("Lleva", lleva().save(r));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        entityData.set(DUENO, t.hasUUID("Dueno") ? Optional.of(t.getUUID("Dueno")) : Optional.empty());
        entityData.set(TRABAJO, t.getInt("Trabajo"));
        if (t.contains("Color"))
            entityData.set(COLOR, t.getInt("Color"));
        zona = t.contains("Zona") ? BlockPos.of(t.getLong("Zona")) : blockPosition();
        masa = t.getFloat("Carga");
        cargas = t.getInt("Cargas");
        int[] m = t.getIntArray("Materias");
        for (int i = 0; i < Math.min(m.length, materias.length); i++)
            materias[i] = m[i];
        entityData.set(LLEVA, ItemStack.parseOptional(registryAccess(), t.getCompound("Lleva")));
        nube(t.getBoolean("Nube"));
    }
}
