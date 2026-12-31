package com.voltaje.cocina.robot;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cocina.CocinaItems;
import com.voltaje.cocina.CocinaRegistro;
import com.voltaje.cocina.LogrosCocina;
import com.voltaje.cocina.fogon.Manos;
import com.voltaje.cocina.sala.CajaBlockEntity;
import com.voltaje.cocina.sala.CajaBlockEntity.Sitio;
import com.voltaje.cocina.sala.ClienteEntity;
import com.voltaje.cocina.sala.MesaBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/**
 * El robot camarero: una torre con ruedas, bandejas y cara de gato. Coge del pase el plato que alguien está esperando, se lo lleva, y de vuelta
 * recoge los platos vacíos. Con poca batería se va solo a cargar al pase.
 */
public class CamareroEntity extends PathfinderMob {

    public static final int CAPACIDAD = 60_000;
    /** Las caras de la pantalla. */
    public static final int DORMIDO = 0, FELIZ = 1, LLEVA = 2, MIMOS = 3, HAMBRE = 4;
    private static final int LIBRE = 0, AL_PASE = 1, A_LA_MESA = 2, A_RECOGER = 3, A_CASA = 4;

    private static final EntityDataAccessor<Integer> CARA = SynchedEntityData.defineId(CamareroEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> BANDEJA = SynchedEntityData.defineId(CamareroEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Integer> VACIOS = SynchedEntityData.defineId(CamareroEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(CamareroEntity.class, EntityDataSerializers.INT);

    @Nullable
    private BlockPos pase, mesa;
    @Nullable
    private ClienteEntity cliente;
    private int hace = LIBRE, tiempo = 0, energia = 0, mimos = 0;
    /** Lo que han girado las ruedas y lo que se inclina al arrancar (solo en el cliente). */
    public float rueda = 0, ruedaAntes = 0, inclina = 0, inclinaAntes = 0;

    public CamareroEntity(EntityType<? extends CamareroEntity> t, Level l) {
        super(t, l);
        setPersistenceRequired();
        setPathfindingMalus(PathType.WATER, -1);
        setPathfindingMalus(PathType.DANGER_FIRE, -1);
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.STEP_HEIGHT, 1).add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(CARA, FELIZ);
        b.define(BANDEJA, ItemStack.EMPTY);
        b.define(VACIOS, 0);
        b.define(COLOR, 0);
    }

    public int cara() {
        return entityData.get(CARA);
    }

    public ItemStack bandeja() {
        return entityData.get(BANDEJA);
    }

    public int vacios() {
        return entityData.get(VACIOS);
    }

    public int color() {
        return entityData.get(COLOR);
    }

    public void color(int c) {
        entityData.set(COLOR, c);
    }

    public int fe() {
        return energia;
    }

    public void cargar(int n) {
        energia = Math.min(CAPACIDAD, energia + n);
    }

    /** Para las escenas de ayuda y las fotos. */
    public void posar(int cara, ItemStack lleva, int vacios) {
        entityData.set(CARA, cara);
        entityData.set(BANDEJA, lleva);
        entityData.set(VACIOS, vacios);
    }

    // ------------------------------------------------------------------ el trabajo

    /** Los pases que tiene a mano, y cuándo los miró. */
    private final java.util.List<BlockPos> pases = new java.util.ArrayList<>();
    private int mirados = -1000;

    @Nullable
    private PaseBlockEntity elPase() {
        return pase != null && level().isLoaded(pase) && level().getBlockEntity(pase) instanceof PaseBlockEntity p ? p : null;
    }

    private void pasar(int que) {
        hace = que;
        tiempo = 0;
        getNavigation().stop();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel l))
            return;
        tiempo++;
        if (mimos > 0)
            mimos--;
        if (energia <= 0) {
            getNavigation().stop();
            entityData.set(CARA, DORMIDO);
            return;
        }
        energia = Math.max(0, energia - (hace == LIBRE ? 1 : 6));
        entityData.set(CARA, mimos > 0 ? MIMOS : energia < CAPACIDAD / 8 ? HAMBRE : hace == A_LA_MESA ? LLEVA : FELIZ);
        PaseBlockEntity p = elPase();
        if (p == null) {
            if (tickCount % 40 == 0)
                buscarPase(l);
            return;
        }
        switch (hace) {
            case LIBRE -> {
                if (tiempo % 10 == 0)
                    pensar(l, p);
            }
            case AL_PASE -> {
                if (cliente == null || !cliente.isAlive() || !cliente.esperando())
                    pasar(A_CASA);
                else if (llega(pase.getCenter(), 2.1)) {
                    for (int i = 0; i < PaseBlockEntity.CABEN; i++)
                        if (cliente.quiere(p.platos[i])) {
                            entityData.set(BANDEJA, p.coger(i));
                            playSound(CocinaRegistro.SON_ROBOT.get(), 0.7f, 1.2f);
                            pasar(A_LA_MESA);
                            return;
                        }
                    pasar(A_CASA);
                }
            }
            case A_LA_MESA -> {
                if (cliente == null || !cliente.isAlive() || !cliente.quiere(bandeja()))
                    pasar(A_CASA);
                else if (llega(cliente.position(), 2.2)) {
                    cliente.servir(bandeja(), null);
                    entityData.set(BANDEJA, ItemStack.EMPTY);
                    playSound(CocinaRegistro.SON_ROBOT.get(), 0.8f, 1.5f);
                    for (ServerPlayer j : l.getPlayers(q -> q.distanceToSqr(this) < 400))
                        LogrosCocina.dar(j, "camarero");
                    pasar(LIBRE);
                }
            }
            case A_RECOGER -> {
                if (mesa == null || !(l.getBlockEntity(mesa) instanceof MesaBlockEntity m) || m.sucios() == 0)
                    pasar(LIBRE);
                else if (llega(mesa.getCenter(), 2.2)) {
                    entityData.set(VACIOS, vacios() + m.limpiar());
                    pasar(LIBRE);
                }
            }
            case A_CASA -> {
                if (llega(pase.getCenter(), 2)) {
                    if (!bandeja().isEmpty() && p.dejar(bandeja()))
                        entityData.set(BANDEJA, ItemStack.EMPTY);
                    if (vacios() > 0) {
                        p.limpios += vacios();
                        entityData.set(VACIOS, 0);
                        p.cambia();
                    }
                    pasar(LIBRE);
                }
            }
            default -> {
            }
        }
    }

    private void pensar(ServerLevel l, PaseBlockEntity p) {
        boolean cerca = distanceToSqr(pase.getCenter()) < 6;
        // primero, no quedarse tirado
        if (energia < CAPACIDAD / 8 || cerca && energia < CAPACIDAD / 2 && p.fe() > 1000) {
            if (!cerca)
                pasar(A_CASA);
            return;
        }
        if (tickCount - mirados > 200 || pases.isEmpty())
            buscarPase(l);
        CajaBlockEntity c = PaseBlockEntity.caja(l, pase, PaseBlockEntity.LEJOS);
        if (c != null && bandeja().isEmpty()) {
            ClienteEntity mejor = null;
            BlockPos donde = null;
            for (ClienteEntity x : c.clientes()) {
                if (!x.esperando() || mejor != null && x.paciencia() >= mejor.paciencia() || otro(l, x))
                    continue;
                BlockPos tiene = dondeHay(l, x);
                if (tiene != null) {
                    mejor = x;
                    donde = tiene;
                }
            }
            if (mejor != null) {
                cliente = mejor;
                pase = donde;
                pasar(AL_PASE);
                return;
            }
            if (vacios() < 12)
                for (Sitio s : c.losSitios())
                    if (l.getBlockEntity(s.mesa()) instanceof MesaBlockEntity m && m.sucios() > 0 && !otroRecoge(l, s.mesa())) {
                        mesa = s.mesa();
                        pasar(A_RECOGER);
                        return;
                    }
        }
        if (!cerca || vacios() > 0 || !bandeja().isEmpty())
            pasar(A_CASA);
    }

    private boolean otro(ServerLevel l, ClienteEntity x) {
        return !l.getEntitiesOfClass(CamareroEntity.class, getBoundingBox().inflate(40), o -> o != this && o.cliente == x && (o.hace == AL_PASE || o.hace == A_LA_MESA)).isEmpty();
    }

    private boolean otroRecoge(ServerLevel l, BlockPos m) {
        return !l.getEntitiesOfClass(CamareroEntity.class, getBoundingBox().inflate(40), o -> o != this && o.hace == A_RECOGER && m.equals(o.mesa)).isEmpty();
    }

    /** Vale cualquier pase de por aquí, no solo el suyo: el que esté más cerca y tenga lo que ha pedido. */
    @Nullable
    private BlockPos dondeHay(ServerLevel l, ClienteEntity x) {
        for (BlockPos q : pases)
            if (l.isLoaded(q) && l.getBlockEntity(q) instanceof PaseBlockEntity p)
                for (ItemStack s : p.platos)
                    if (x.quiere(s))
                        return q;
        return null;
    }

    private void buscarPase(ServerLevel l) {
        pases.clear();
        for (BlockPos q : BlockPos.betweenClosed(blockPosition().offset(-14, -3, -14), blockPosition().offset(14, 3, 14)))
            if (l.getBlockState(q).getBlock() instanceof PaseBlock)
                pases.add(q.immutable());
        pases.sort(java.util.Comparator.comparingDouble(q -> q.distSqr(blockPosition())));
        mirados = tickCount;
        if (elPase() == null)
            pase = pases.isEmpty() ? null : pases.get(0);
    }

    private boolean llega(Vec3 a, double cerca) {
        if (a.subtract(position()).horizontalDistance() < cerca && Math.abs(a.y - getY()) < 2.5) {
            getNavigation().stop();
            return true;
        }
        if (tiempo % 15 == 1 || getNavigation().isDone() && tiempo % 5 == 0)
            getNavigation().moveTo(a.x, a.y, a.z, 1);
        // atascado: se rinde y vuelve a pensar
        if (tiempo > 600) {
            if (hace == A_CASA)
                teleportTo(pase.getX() + 0.5, pase.getY(), pase.getZ() + 1.5);
            else
                pasar(A_CASA);
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide)
            return;
        ruedaAntes = rueda;
        inclinaAntes = inclina;
        float v = (float) Math.hypot(getX() - xo, getZ() - zo);
        rueda += v * 220;
        inclina += (Mth.clamp(v * 30, 0, 6) - inclina) * 0.25f;
    }

    // ------------------------------------------------------------------ con las personas

    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand mano) {
        if (mano != InteractionHand.MAIN_HAND)
            return InteractionResult.PASS;
        if (level().isClientSide)
            return InteractionResult.SUCCESS;
        ItemStack s = p.getItemInHand(mano);
        if (s.getItem() instanceof net.minecraft.world.item.DyeItem t) {
            if (color() != t.getDyeColor().getId()) {
                color(t.getDyeColor().getId());
                s.consume(1, p);
            }
        } else if (p.isShiftKeyDown())
            guardar(p);
        else {
            mimos = 50;
            playSound(CocinaRegistro.SON_ROBOT.get(), 0.9f, 1.8f);
            ((ServerLevel) level()).sendParticles(ParticleTypes.HEART, getX(), getY() + 1.6, getZ(), 3, 0.3, 0.2, 0.3, 0);
            Manos.di(p, (pase == null ? "Ponme cerca de un pase, miau" : energia <= 0 ? "Sin batería" : "Miau. Batería: " + energia * 100 / CAPACIDAD + " %") + " · Agachado: recogerlo", ChatFormatting.AQUA);
        }
        return InteractionResult.CONSUME;
    }

    private void guardar(Player p) {
        Manos.dar(p, objeto());
        soltarCarga();
        discard();
    }

    private void soltarCarga() {
        if (!bandeja().isEmpty())
            spawnAtLocation(bandeja());
        if (vacios() > 0)
            spawnAtLocation(new ItemStack(CocinaItems.PLATO.get(), vacios()));
        entityData.set(BANDEJA, ItemStack.EMPTY);
        entityData.set(VACIOS, 0);
    }

    public ItemStack objeto() {
        ItemStack s = CocinaItems.CAMARERO.asStack();
        s.set(CocinaRegistro.ENERGIA.get(), energia);
        s.set(CocinaRegistro.COLOR.get(), color());
        return s;
    }

    public void de(ItemStack s) {
        energia = s.getOrDefault(CocinaRegistro.ENERGIA.get(), 0);
        color(s.getOrDefault(CocinaRegistro.COLOR.get(), 0));
    }

    /** De un golpe de un jugador se recoge, como los vehículos. */
    @Override
    public boolean hurt(DamageSource d, float n) {
        if (d.getEntity() instanceof Player p && !level().isClientSide && isAlive()) {
            if (!p.hasInfiniteMaterials())
                spawnAtLocation(objeto());
            soltarCarga();
            playSound(SoundEvents.ITEM_PICKUP, 0.6f, 0.8f);
            discard();
            return true;
        }
        return super.hurt(d, n);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel l, DamageSource d, boolean jugador) {
        spawnAtLocation(objeto());
        soltarCarga();
    }

    @Override
    @Nullable
    public ItemStack getPickResult() {
        return CocinaItems.CAMARERO.asStack();
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected void playStepSound(BlockPos p, BlockState st) {
        if (tickCount % 6 == 0)
            playSound(CocinaRegistro.SON_RUEDAS.get(), 0.18f, 1);
    }

    @Override
    @Nullable
    protected SoundEvent getHurtSound(DamageSource d) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    @Nullable
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
    }

    @Override
    public boolean canAttack(LivingEntity e) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("Energia", energia);
        t.putInt("Color", color());
        t.putInt("Vacios", vacios());
        if (!bandeja().isEmpty())
            t.put("Bandeja", bandeja().save(registryAccess()));
        if (pase != null)
            t.put("Pase", NbtUtils.writeBlockPos(pase));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        energia = t.getInt("Energia");
        color(t.getInt("Color"));
        entityData.set(VACIOS, t.getInt("Vacios"));
        entityData.set(BANDEJA, ItemStack.parseOptional(registryAccess(), t.getCompound("Bandeja")));
        pase = NbtUtils.readBlockPos(t, "Pase").orElse(null);
    }

    @Override
    protected Component getTypeName() {
        return Component.translatable("item.voltaje_cocina.robot_camarero");
    }
}
