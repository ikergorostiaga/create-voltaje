package com.voltaje.espacio.asteroides;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.cohete.Logro;
import com.voltaje.espacio.gravedad.Gravedad;
import com.voltaje.espacio.oxigeno.BombonaItem;
import com.voltaje.espacio.oxigeno.Oxigeno;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * La nave minera: una plaza con aire, dos láseres que pican de nueve en nueve bloques, una bodega que se lo traga todo y un escáner que ve
 * los minerales a través de la roca. Vuela donde se pesa poco; en la Tierra no levanta del suelo. La mueve el juego del que conduce; la
 * batería, el casco y lo que pica los lleva el servidor.
 */
public class NaveMineraEntity extends Entity implements IEnergyStorage {

    public static final int CAPACIDAD = 1_200_000, CASCO = 100, HUECOS = 54;
    /** Los segundos de aire que lleva. El hielo que pica se los va reponiendo. */
    public static final int AIRE = 1_200;
    /** Hasta dónde llegan los láseres. */
    public static final double ALCANCE = 28;
    private static final int GASTO = 40, LASER = 80, BLOQUE = 250, SOL = 30;
    private static final double RAPIDEZ = 0.62, SUBE = 0.36;
    /** Con más gravedad que esta no puede ni levantarse. */
    private static final double PESO = 0.55;

    private static final EntityDataAccessor<Integer> ENERGIA = SynchedEntityData.defineId(NaveMineraEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> VIDA = SynchedEntityData.defineId(NaveMineraEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> OXIGENO = SynchedEntityData.defineId(NaveMineraEntity.class, EntityDataSerializers.INT);
    /** Cuántos huecos de la bodega están ocupados: lo enseña la pantalla. */
    private static final EntityDataAccessor<Integer> CARGA = SynchedEntityData.defineId(NaveMineraEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> TIRA = SynchedEntityData.defineId(NaveMineraEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> GOLPE = SynchedEntityData.defineId(NaveMineraEntity.class, EntityDataSerializers.INT);

    private final SimpleContainer bodega = new SimpleContainer(HUECOS);
    private double vx, vy, vz;
    private int pasosLerp = 0;
    private double lerpX, lerpY, lerpZ, lerpYaw, lerpPitch;
    private double xAntes, yAntes, zAntes;
    @Nullable
    private BlockPos blanco;
    private float avance = 0;

    // lo que se ve
    private double xVisto, yVisto, zVisto;
    /** Por dónde se inclina, y a qué altura quedan los ojos del piloto con la nave recta, en bloques desde el suelo. */
    public static final float CENTRO = 0.95f, OJOS = 1.64f;
    private float yawVisto, ladeo, ladeoAntes, empuje, empujeAntes, rapidez;
    public int sacude = 0;

    public NaveMineraEntity(EntityType<? extends NaveMineraEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(ENERGIA, 0);
        b.define(VIDA, CASCO);
        b.define(OXIGENO, AIRE);
        b.define(CARGA, 0);
        b.define(TIRA, false);
        b.define(GOLPE, 0);
    }

    // ------------------------------------------------------------------ batería, casco, aire y bodega

    public int getEnergia() {
        return entityData.get(ENERGIA);
    }

    public void setEnergia(int fe) {
        entityData.set(ENERGIA, Mth.clamp(fe, 0, CAPACIDAD));
    }

    public int getVida() {
        return entityData.get(VIDA);
    }

    public void setVida(int v) {
        entityData.set(VIDA, Mth.clamp(v, 0, CASCO));
    }

    public int getAire() {
        return entityData.get(OXIGENO);
    }

    public void setAire(int s) {
        entityData.set(OXIGENO, Mth.clamp(s, 0, AIRE));
    }

    public int getCarga() {
        return entityData.get(CARGA);
    }

    /** Si los láseres están encendidos. */
    public boolean tira() {
        return entityData.get(TIRA) && isVehicle() && !roto() && getEnergia() > 0;
    }

    public boolean roto() {
        return getVida() <= 0;
    }

    public boolean conAire() {
        return !roto() && getAire() > 0;
    }

    public SimpleContainer bodega() {
        return bodega;
    }

    private boolean gastar(int fe) {
        if (getEnergia() < fe)
            return false;
        setEnergia(getEnergia() - fe);
        return true;
    }

    /** Un disparo o una piedra: el casco lo aguanta por el de dentro. */
    public void golpear(float n) {
        if (level().isClientSide || roto())
            return;
        setVida(getVida() - Math.max(1, Math.round(n * 0.6f)));
        entityData.set(GOLPE, entityData.get(GOLPE) + 1);
        level().playSound(null, getX(), getY(), getZ(), roto() ? SoundEvents.GLASS_BREAK : SoundEvents.IRON_GOLEM_DAMAGE, SoundSource.NEUTRAL, 1.2f, 0.8f);
        if (roto())
            for (Entity e : getPassengers())
                if (e instanceof Player p)
                    p.displayClientMessage(Component.literal("¡El casco se ha roto y se va el aire! Arréglalo con lingotes de titanio").withStyle(ChatFormatting.RED), true);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (GOLPE.equals(dato) && level().isClientSide)
            sacude = 10;
    }

    @Override
    public int receiveEnergy(int fe, boolean simular) {
        int entra = Math.max(0, Math.min(fe, CAPACIDAD - getEnergia()));
        if (!simular && entra > 0)
            setEnergia(getEnergia() + entra);
        return entra;
    }

    @Override
    public int extractEnergy(int fe, boolean simular) {
        return 0;
    }

    @Override
    public int getEnergyStored() {
        return getEnergia();
    }

    @Override
    public int getMaxEnergyStored() {
        return CAPACIDAD;
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return true;
    }

    private NonNullList<ItemStack> cosas() {
        NonNullList<ItemStack> l = NonNullList.withSize(HUECOS, ItemStack.EMPTY);
        for (int i = 0; i < HUECOS; i++)
            l.set(i, bodega.getItem(i));
        return l;
    }

    /** Al ponerla desde el objeto. */
    public void llenar(@Nullable ItemContainerContents c) {
        if (c == null)
            return;
        NonNullList<ItemStack> l = NonNullList.withSize(HUECOS, ItemStack.EMPTY);
        c.copyInto(l);
        for (int i = 0; i < HUECOS; i++)
            bodega.setItem(i, l.get(i));
        contar();
    }

    private void contar() {
        int n = 0;
        for (int i = 0; i < HUECOS; i++)
            if (!bodega.getItem(i).isEmpty())
                n++;
        if (n != getCarga())
            entityData.set(CARGA, n);
    }

    // ------------------------------------------------------------------ el de dentro

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().isEmpty();
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public float maxUpStep() {
        return 1.1f;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions d, float escala) {
        // la nave se inclina por su centro y el piloto con ella: si no, al mirar hacia abajo el asiento le pasa por delante de los ojos
        return new Vec3(0, OJOS - CENTRO, 0.02).zRot(-ladeo * Mth.DEG_TO_RAD).xRot(-getXRot() * Mth.DEG_TO_RAD).add(0, CENTRO - OJOS + 0.62, 0).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected void positionRider(Entity e, MoveFunction poner) {
        super.positionRider(e, poner);
        if (e instanceof LivingEntity v)
            v.setYBodyRot(getYRot());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity v) {
        for (Vec3 d : new Vec3[] { new Vec3(2.1, 0.2, 0), new Vec3(-2.1, 0.2, 0), new Vec3(0, 0.2, 2.6), new Vec3(0, getBbHeight() + 0.1, 0) }) {
            Vec3 p = position().add(d.yRot(-getYRot() * Mth.DEG_TO_RAD));
            if (level().noCollision(v, v.getDimensions(v.getPose()).makeBoundingBox(p)))
                return p;
        }
        return position().add(0, getBbHeight() + 0.1, 0);
    }

    @Override
    protected void removePassenger(Entity e) {
        super.removePassenger(e);
        if (!level().isClientSide)
            entityData.set(TIRA, false);
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        boolean cliente = level().isClientSide;
        ItemStack s = p.getItemInHand(mano);
        if (s.is(EspacioItems.LINGOTE_TITANIO.get()) && getVida() < CASCO) {
            if (!cliente) {
                setVida(getVida() + 25);
                if (!p.isCreative())
                    s.shrink(1);
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.6f, 1.4f);
                p.displayClientMessage(Component.literal("Casco: " + getVida() + "%").withStyle(ChatFormatting.GREEN), true);
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (s.getItem() instanceof BombonaItem && Oxigeno.aire(s) > 0 && getAire() < AIRE) {
            if (!cliente) {
                int n = Math.min(Oxigeno.aire(s), AIRE - getAire());
                setAire(getAire() + n);
                if (!p.isCreative())
                    Oxigeno.poner(s, Oxigeno.aire(s) - n);
                level().playSound(null, getX(), getY(), getZ(), EspacioRegistro.SON_AIRE.get(), SoundSource.PLAYERS, 0.9f, 1.1f);
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (p.isSecondaryUseActive()) {
            if (!cliente)
                p.openMenu(new SimpleMenuProvider((id, inv, q) -> ChestMenu.sixRows(id, inv, bodega), Component.literal("Bodega de la nave")));
            return InteractionResult.sidedSuccess(cliente);
        }
        if (!canAddPassenger(p) || hasPassenger(p))
            return InteractionResult.PASS;
        if (!cliente) {
            p.setYRot(getYRot());
            p.startRiding(this);
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.NEUTRAL, 0.6f, 1.3f);
            if (getEnergia() <= 0)
                p.displayClientMessage(Component.literal("Sin batería: déjala al sol o acércala a un Poste de carga").withStyle(ChatFormatting.GOLD), true);
            else if (pesa())
                p.displayClientMessage(Component.literal("Aquí pesa demasiado para volar: es para los asteroides, la órbita y las lunas").withStyle(ChatFormatting.GOLD), true);
        }
        return InteractionResult.sidedSuccess(cliente);
    }

    @Override
    public boolean hurt(DamageSource source, float n) {
        if (isInvulnerableTo(source) || level().isClientSide || isRemoved())
            return false;
        if (source.getEntity() instanceof Player p) {
            if (isVehicle())
                return false;
            ItemStack s = objeto();
            if (!p.getInventory().add(s))
                spawnAtLocation(s);
            discard();
            return true;
        }
        if (source.getEntity() instanceof LivingEntity)
            golpear(n);
        return true;
    }

    /** Guardada, con todo lo que lleva. */
    private ItemStack objeto() {
        ItemStack s = EspacioItems.NAVE_MINERA.asStack();
        ObjetoConEnergia.setEnergia(s, getEnergia());
        s.set(EspacioRegistro.OXIGENO.get(), getAire());
        if (getVida() < CASCO)
            s.set(EspacioRegistro.CASCO_ROTO.get(), CASCO - getVida());
        if (getCarga() > 0)
            s.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(cosas()));
        if (hasCustomName())
            s.set(DataComponents.CUSTOM_NAME, getCustomName());
        return s;
    }

    @Override
    public ItemStack getPickResult() {
        return EspacioItems.NAVE_MINERA.asStack();
    }

    @Override
    public void remove(RemovalReason por) {
        if (!level().isClientSide && por == RemovalReason.KILLED)
            for (ItemStack s : List.copyOf(bodega.getItems()))
                if (!s.isEmpty())
                    spawnAtLocation(s);
        super.remove(por);
    }

    // ------------------------------------------------------------------ volar

    /** Si aquí hay demasiada gravedad para ella. */
    public boolean pesa() {
        return Gravedad.en(level(), position()) > PESO;
    }

    @Override
    public void tick() {
        super.tick();
        if (isControlledByLocalInstance()) {
            pasosLerp = 0;
            conducir();
        } else if (!level().isClientSide) {
            if (!isVehicle())
                volar(0, 0, 0, false);
        } else if (pasosLerp > 0)
            lerpPositionAndRotationStep(pasosLerp--, lerpX, lerpY, lerpZ, lerpYaw, lerpPitch);
        if (level() instanceof ServerLevel server)
            servidor(server);
        else
            ver();
    }

    private void conducir() {
        LivingEntity piloto = getControllingPassenger();
        if (piloto == null)
            return;
        boolean anda = getEnergia() > 0 && !roto();
        setYRot(getYRot() + Mth.clamp(Mth.wrapDegrees(piloto.getYRot() - getYRot()) * 0.22f, -7, 7) * (anda ? 1 : 0.15f));
        setXRot(getXRot() + Mth.clamp((Mth.clamp(piloto.getXRot(), -60, 78) * (onGround() ? 0 : 1) - getXRot()) * 0.16f, -5, 5));
        if (!anda || pesa()) {
            volar(0, 0, 0, false);
            return;
        }
        int sube = level().isClientSide ? com.voltaje.espacio.client.NaveMineraCliente.vertical(piloto) : 0;
        // hacia donde se mira, también hacia arriba y hacia abajo; los láseres encendidos la frenan un poco
        Vec3 d = piloto.getLookAngle().scale((piloto.zza < 0 ? piloto.zza * 0.6 : piloto.zza) * RAPIDEZ)
                .add(new Vec3(piloto.xxa * 0.55 * RAPIDEZ, sube * SUBE, 0).yRot(-getYRot() * Mth.DEG_TO_RAD)).scale(tira() ? 0.4 : 1);
        volar(d.x, d.y, d.z, true);
    }

    /** En el vacío no hay nada que la pare: coge velocidad y la pierde despacio. */
    private void volar(double qx, double qy, double qz, boolean motores) {
        double g = Gravedad.en(level(), position()), f = motores ? 0.075 : isVehicle() ? 0.02 : 0.05;
        vx += (qx - vx) * f;
        vz += (qz - vz) * f;
        if (motores || g == 0)
            vy += (qy - vy) * f;
        else
            vy = onGround() ? -0.04 : Math.max(-1.6, vy - 0.08 * g);
        if (onGround() && !motores) {
            vx *= 0.7;
            vz *= 0.7;
        }
        if (Math.abs(vx) + Math.abs(vy) + Math.abs(vz) < 0.002)
            vx = vy = vz = 0;
        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision) {
            vx *= 0.3;
            vz *= 0.3;
        }
        if (verticalCollision)
            vy = 0;
    }

    @Override
    public void push(double x, double y, double z) {
        vx += x;
        vy += y;
        vz += z;
    }

    @Override
    public boolean causeFallDamage(float altura, float cuanto, DamageSource por) {
        return false;
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int pasos) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpYaw = yRot;
        lerpPitch = xRot;
        pasosLerp = 4;
    }

    @Override
    public double lerpTargetX() {
        return pasosLerp > 0 ? lerpX : getX();
    }

    @Override
    public double lerpTargetY() {
        return pasosLerp > 0 ? lerpY : getY();
    }

    @Override
    public double lerpTargetZ() {
        return pasosLerp > 0 ? lerpZ : getZ();
    }

    @Override
    public float lerpTargetYRot() {
        return pasosLerp > 0 ? (float) lerpYaw : getYRot();
    }

    @Override
    public float lerpTargetXRot() {
        return pasosLerp > 0 ? (float) lerpPitch : getXRot();
    }

    // ------------------------------------------------------------------ lo que lleva el servidor

    private void servidor(ServerLevel server) {
        double dx = getX() - xAntes, dy = getY() - yAntes, dz = getZ() - zAntes;
        xAntes = getX();
        yAntes = getY();
        zAntes = getZ();
        if (isVehicle() && dx * dx + dy * dy + dz * dz > 0.0004)
            setEnergia(getEnergia() - (Gravedad.en(server, position()) > 0 ? GASTO * 3 : GASTO));
        if (tira() && getFirstPassenger() instanceof LivingEntity v)
            picar(server, v);
        else
            parar(server);
        if (tickCount % 4 == 0 && isVehicle())
            aspirar(server);
        if (tickCount % 20 != 0)
            return;
        contar();
        if (getEnergia() < CAPACIDAD && server.canSeeSky(blockPosition().above(2)))
            setEnergia(getEnergia() + SOL * 20);
        if (Oxigeno.hayAire(server, position().add(0, 1.3, 0)))
            setAire(getAire() + 20);
        else if (getFirstPassenger() instanceof LivingEntity v && !(v instanceof Player j && j.isCreative()) && !roto())
            setAire(getAire() - 1);
        for (Entity e : getPassengers()) {
            if (e instanceof LivingEntity v && conAire())
                v.setAirSupply(v.getMaxAirSupply());
        }
    }

    /** El que conduce aprieta o suelta el gatillo. */
    public void disparar(ServerPlayer p, boolean si) {
        if (getFirstPassenger() == p)
            entityData.set(TIRA, si);
    }

    /** De dónde sale cada láser: 1 el de la izquierda, -1 el de la derecha. */
    public Vec3 boca(int lado, float pt) {
        return getPosition(pt).add(0, 0.62, 0).add(new Vec3(lado, -0.03, 1.6).xRot(-getXRot() * Mth.DEG_TO_RAD).yRot(-getYRot() * Mth.DEG_TO_RAD));
    }

    /** Lo primero que hay donde mira el que conduce. */
    public HitResult apunta(LivingEntity piloto, float pt) {
        Vec3 ojo = piloto.getEyePosition(pt), fin = ojo.add(piloto.getViewVector(pt).scale(ALCANCE));
        BlockHitResult b = level().clip(new ClipContext(ojo, fin, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, piloto));
        if (b.getType() != HitResult.Type.MISS)
            fin = b.getLocation();
        EntityHitResult e = ProjectileUtil.getEntityHitResult(level(), piloto, ojo, fin, new AABB(ojo, fin).inflate(1), q -> q != this && q.isPickable() && !q.isSpectator() && q.getVehicle() != this);
        return e != null ? e : b;
    }

    private void parar(ServerLevel server) {
        if (blanco != null)
            server.destroyBlockProgress(getId(), blanco, -1);
        blanco = null;
        avance = 0;
    }

    private void picar(ServerLevel server, LivingEntity v) {
        ServerPlayer p = v instanceof ServerPlayer q ? q : null;
        gastar(LASER);
        HitResult r = apunta(v, 1);
        if (r instanceof EntityHitResult e) {
            parar(server);
            if (tickCount % 5 == 0 && e.getEntity().hurt(p != null ? server.damageSources().playerAttack(p) : server.damageSources().mobAttack(v), 6))
                e.getEntity().igniteForSeconds(2);
            return;
        }
        if (r.getType() == HitResult.Type.MISS) {
            parar(server);
            return;
        }
        BlockHitResult b = (BlockHitResult) r;
        BlockPos q = b.getBlockPos();
        if (!q.equals(blanco)) {
            parar(server);
            blanco = q.immutable();
        }
        BlockState st = server.getBlockState(q);
        float dura = st.getDestroySpeed(server, q);
        if (dura < 0 || st.hasBlockEntity())
            return;
        avance += 0.62f / Math.max(0.6f, dura);
        if (tickCount % 3 == 0)
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), b.getLocation().x, b.getLocation().y, b.getLocation().z, 5, 0.3, 0.3, 0.3, 0.1);
        if (avance < 1) {
            server.destroyBlockProgress(getId(), q, (int) (avance * 10));
            return;
        }
        parar(server);
        romper(server, p, q, b.getDirection(), Math.max(4, dura * 1.3f));
    }

    /** Nueve bloques de una vez, en el plano que ha tocado. Lo que cae va a la bodega. Las máquinas y los cofres no los toca. */
    public int romper(ServerLevel server, @Nullable ServerPlayer p, BlockPos centro, Direction cara, float tope) {
        int n = 0;
        ItemStack pico = new ItemStack(Items.NETHERITE_PICKAXE);
        for (int a = -1; a <= 1; a++)
            for (int c = -1; c <= 1; c++) {
                BlockPos q = switch (cara.getAxis()) {
                    case X -> centro.offset(0, a, c);
                    case Y -> centro.offset(a, 0, c);
                    default -> centro.offset(a, c, 0);
                };
                BlockState st = server.getBlockState(q);
                float dura = st.getDestroySpeed(server, q);
                if (st.isAir() || dura < 0 || dura > tope || st.hasBlockEntity() || !st.getFluidState().isEmpty())
                    continue;
                if (p != null && (!server.mayInteract(p, q) || NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(server, q, st, p)).isCanceled()))
                    continue;
                if (!gastar(BLOQUE))
                    return n;
                for (ItemStack s : Block.getDrops(st, server, q, null, p, pico))
                    guardar(server, s, q.getCenter());
                if (st.is(EspacioBlocks.HIELO_COMETA.get()) || st.is(BlockTags.ICE))
                    setAire(getAire() + 15);
                server.levelEvent(2001, q, Block.getId(st));
                server.removeBlock(q, false);
                n++;
            }
        contar();
        if (n > 0 && p != null && Asteroides.es(server))
            Logro.dar(p, "nave_minera");
        return n;
    }

    private void guardar(ServerLevel server, ItemStack s, Vec3 donde) {
        ItemStack sobra = bodega.addItem(s);
        if (sobra.isEmpty())
            return;
        ItemEntity e = new ItemEntity(server, donde.x, donde.y, donde.z, sobra);
        e.setPickUpDelay(20);
        server.addFreshEntity(e);
        if (getFirstPassenger() instanceof Player p)
            p.displayClientMessage(Component.literal("La bodega está llena").withStyle(ChatFormatting.GOLD), true);
    }

    /** El rayo tractor: lo que flota alrededor va a la bodega. */
    private void aspirar(ServerLevel server) {
        for (ItemEntity e : server.getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(6), e -> e.isAlive() && !e.hasPickUpDelay())) {
            Vec3 d = getBoundingBox().getCenter().subtract(e.position());
            if (!bodega.canAddItem(e.getItem()))
                continue;
            if (d.lengthSqr() > 5) {
                e.setDeltaMovement(d.normalize().scale(0.55));
                e.hurtMarked = true;
                continue;
            }
            ItemStack sobra = bodega.addItem(e.getItem());
            server.playSound(null, getX(), getY(), getZ(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.25f, 0.8f + random.nextFloat() * 0.5f);
            if (sobra.isEmpty())
                e.discard();
            else
                e.setItem(sobra);
        }
    }

    // ------------------------------------------------------------------ lo que se ve

    private void ver() {
        if (tickCount <= 1) {
            xVisto = getX();
            yVisto = getY();
            zVisto = getZ();
            yawVisto = getYRot();
        }
        double dx = getX() - xVisto, dy = getY() - yVisto, dz = getZ() - zVisto;
        float gira = Mth.wrapDegrees(getYRot() - yawVisto);
        xVisto = getX();
        yVisto = getY();
        zVisto = getZ();
        yawVisto = getYRot();
        ladeoAntes = ladeo;
        empujeAntes = empuje;
        if (sacude > 0)
            sacude--;
        double v = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (v > 5)
            return;
        rapidez = (float) v;
        ladeo += (Mth.clamp(gira * 3, -22, 22) - ladeo) * 0.12f;
        boolean anda = isVehicle() && getEnergia() > 0 && !roto() && !pesa();
        empuje += ((anda ? 0.25f + (float) Math.min(1, v / RAPIDEZ) : 0) - empuje) * 0.2f;
        com.voltaje.espacio.client.NaveMineraCliente.efectos(this, dx, dy, dz);
    }

    public float ladeo(float pt) {
        return Mth.lerp(pt, ladeoAntes, ladeo);
    }

    /** Lo fuerte que tiran los motores, de 0 a 1,25. */
    public float empuje(float pt) {
        return Mth.lerp(pt, empujeAntes, empuje);
    }

    public float rapidez() {
        return rapidez;
    }

    public boolean faros() {
        return isVehicle() && getEnergia() > 0;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return tira() ? getBoundingBox().inflate(ALCANCE) : getBoundingBox().inflate(4, 2, 4);
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Energia", getEnergia());
        tag.putInt("Casco", getVida());
        tag.putInt("Aire", getAire());
        tag.putBoolean("Pica", entityData.get(TIRA));
        ContainerHelper.saveAllItems(tag, cosas(), registryAccess());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setEnergia(tag.getInt("Energia"));
        setVida(tag.contains("Casco") ? tag.getInt("Casco") : CASCO);
        setAire(tag.contains("Aire") ? tag.getInt("Aire") : AIRE);
        entityData.set(TIRA, tag.getBoolean("Pica"));
        NonNullList<ItemStack> l = NonNullList.withSize(HUECOS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, l, registryAccess());
        for (int i = 0; i < HUECOS; i++)
            bodega.setItem(i, l.get(i));
        contar();
    }
}
