package com.voltaje.cromo.ciudad;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.LogrosCromo;
import com.voltaje.cromo.cuerpo.Armas;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * El aerocoche. El de un jugador lo mueve el juego de quien conduce. El del tráfico, el taxi y el coche patrulla los lleva el servidor: siguen
 * su carril, bajan a recogerte o sueltan agentes. Al del tráfico que se para delante de ti se le puede echar al conductor.
 */
public class AerococheEntity extends Entity implements IEnergyStorage {

    public static final int DEPORTIVO = 0, BERLINA = 1, FURGON = 2;
    /** Quién lo lleva. */
    public static final int LIBRE = 0, TRAFICO = 1, TAXI = 2, POLICIA = 3, EXPUESTO = 4;
    public static final String[] MODELOS = { "Deportivo", "Berlina", "Furgón" };
    public static final int CAPACIDAD = 500_000, HUECOS = 27, VIDA = 60;
    private static final int GASTO = 24;
    private static final double[] RAPIDEZ = { 1.45, 1.1, 0.95 };
    private static final double SUBE = 0.62;
    /** Lo que le cabe por delante y por detrás, desde el centro. */
    public static final float LARGO = 2.1f;

    private static final EntityDataAccessor<Integer> ENERGIA = SynchedEntityData.defineId(AerococheEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MODELO = SynchedEntityData.defineId(AerococheEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(AerococheEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MODO = SynchedEntityData.defineId(AerococheEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SALUD = SynchedEntityData.defineId(AerococheEntity.class, EntityDataSerializers.INT);
    /** Si es de otro: cogerlo es robarlo. */
    private static final EntityDataAccessor<Boolean> AJENO = SynchedEntityData.defineId(AerococheEntity.class, EntityDataSerializers.BOOLEAN);
    /** El taxi: 1 mientras salta de un sitio a otro, para que la pantalla se quede en negro. */
    private static final EntityDataAccessor<Boolean> SALTO = SynchedEntityData.defineId(AerococheEntity.class, EntityDataSerializers.BOOLEAN);

    private final SimpleContainer maletero = new SimpleContainer(HUECOS);
    private double vx, vy, vz;
    private int pasosLerp = 0;
    private double lerpX, lerpY, lerpZ, lerpYaw, lerpPitch;

    // el tráfico: hacia dónde va, por qué línea y lo que lleva parado
    private Direction hacia = Direction.SOUTH;
    private double carril = 0, altura = 0, marcha = 0, crucero = 0.5;
    private int parado = 0, atasco = 0;

    // la policía
    @Nullable
    private UUID persigue;
    private int agentes = 0, faena = 0;
    private boolean duros = false;

    // el taxi
    @Nullable
    Viaje viaje;

    // lo que se ve
    private double xVisto, yVisto, zVisto;
    private float yawVisto, ladeo, ladeoAntes, morro, morroAntes, rapidez;
    public int sacude = 0;

    public AerococheEntity(EntityType<? extends AerococheEntity> type, Level level) {
        super(type, level);
        blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(ENERGIA, 0);
        b.define(MODELO, 0);
        b.define(COLOR, DyeColor.WHITE.getId());
        b.define(MODO, LIBRE);
        b.define(SALUD, VIDA);
        b.define(AJENO, false);
        b.define(SALTO, false);
    }

    // ------------------------------------------------------------------ cómo es

    public int modelo() {
        return Mth.clamp(entityData.get(MODELO), 0, 2);
    }

    public DyeColor color() {
        return DyeColor.byId(entityData.get(COLOR));
    }

    public int modo() {
        return entityData.get(MODO);
    }

    public boolean ajeno() {
        return entityData.get(AJENO);
    }

    public boolean salta() {
        return entityData.get(SALTO);
    }

    void saltando(boolean si) {
        entityData.set(SALTO, si);
    }

    public int salud() {
        return entityData.get(SALUD);
    }

    public AerococheEntity de(int modelo, DyeColor color) {
        entityData.set(MODELO, Mth.clamp(modelo, 0, 2));
        entityData.set(COLOR, color.getId());
        return this;
    }

    /** Uno de escaparate, para los tutoriales: cargado y en el modo que se pida. */
    public AerococheEntity muestra(int modelo, DyeColor color, int modo) {
        de(modelo, color);
        entityData.set(MODO, modo);
        setEnergia(CAPACIDAD);
        setNoGravity(true);
        return this;
    }

    /** Uno de la calle, con su dueño en casa. */
    public AerococheEntity aparcado(int modelo, DyeColor color, boolean ajeno) {
        de(modelo, color);
        entityData.set(AJENO, ajeno);
        setEnergia(CAPACIDAD / 2 + random.nextInt(CAPACIDAD / 2));
        return this;
    }

    /** Uno del tráfico, que sigue ese carril. */
    public AerococheEntity trafico(Direction hacia, double carril, double altura, double crucero) {
        entityData.set(MODO, TRAFICO);
        this.hacia = hacia;
        this.carril = carril;
        this.altura = altura;
        this.crucero = crucero;
        marcha = crucero;
        noPhysics = true;
        setYRot(hacia.toYRot());
        return this;
    }

    public AerococheEntity taxi(Viaje v) {
        entityData.set(MODO, TAXI);
        entityData.set(MODELO, BERLINA);
        entityData.set(COLOR, DyeColor.YELLOW.getId());
        viaje = v;
        noPhysics = true;
        return this;
    }

    public AerococheEntity policia(ServerPlayer a, int cuantos, boolean duros) {
        entityData.set(MODO, POLICIA);
        entityData.set(MODELO, BERLINA);
        entityData.set(COLOR, DyeColor.WHITE.getId());
        persigue = a.getUUID();
        agentes = cuantos;
        this.duros = duros;
        noPhysics = true;
        return this;
    }

    /** Los agentes que aún lleva dentro. */
    public int agentes() {
        return agentes;
    }

    /** Si el coche patrulla aún no se ha dado la vuelta. */
    public boolean trabajando() {
        return persigue != null && faena < 700;
    }

    /** Si va encendido: con alguien dentro y batería, o los que lleva el servidor. */
    public boolean encendido() {
        return modo() == LIBRE ? isVehicle() && getEnergia() > 0 : modo() != EXPUESTO;
    }

    // ------------------------------------------------------------------ batería y maletero

    public int getEnergia() {
        return entityData.get(ENERGIA);
    }

    public void setEnergia(int fe) {
        entityData.set(ENERGIA, Mth.clamp(fe, 0, CAPACIDAD));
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
            l.set(i, maletero.getItem(i));
        return l;
    }

    /** Al ponerlo desde el objeto. */
    public void llenar(@Nullable ItemContainerContents c) {
        if (c == null)
            return;
        NonNullList<ItemStack> l = NonNullList.withSize(HUECOS, ItemStack.EMPTY);
        c.copyInto(l);
        for (int i = 0; i < HUECOS; i++)
            maletero.setItem(i, l.get(i));
    }

    // ------------------------------------------------------------------ los de dentro

    public int plazas() {
        return modelo() == BERLINA ? 4 : 2;
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return modo() == LIBRE && getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().size() < plazas() && (modo() == LIBRE || modo() == TAXI);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return modo() != TRAFICO || altura < Ciudad.CALLE + 4;
    }

    @Override
    public float maxUpStep() {
        return 1.1f;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions d, float escala) {
        int n = Math.max(0, getPassengers().indexOf(e));
        // el del volante va a la izquierda; en el taxi ahí va el taxista, y el primer cliente a su lado, que es donde se ve la ciudad
        if (modo() == TAXI)
            n = n == 0 ? 1 : n == 1 ? 3 : 2;
        double x = n % 2 == 0 ? 0.42 : -0.42, z = n < 2 ? new double[] { 0.05, 0.32, 0.62 }[modelo()] : -0.62, y = modelo() == DEPORTIVO ? 0.28 : 0.42;
        return new Vec3(x, y, z).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected void positionRider(Entity e, MoveFunction poner) {
        super.positionRider(e, poner);
        if (e instanceof LivingEntity v && !(e instanceof Player))
            v.setYBodyRot(getYRot());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity v) {
        for (Vec3 d : new Vec3[] { new Vec3(1.7, 0.2, 0), new Vec3(-1.7, 0.2, 0), new Vec3(1.7, -0.6, 0), new Vec3(0, 0.2, -2.8), new Vec3(0, 0.2, 2.8), new Vec3(0, getBbHeight() + 0.1, 0) }) {
            Vec3 p = position().add(d.yRot(-getYRot() * Mth.DEG_TO_RAD));
            if (level().noCollision(v, v.getDimensions(v.getPose()).makeBoundingBox(p)))
                return p;
        }
        return position().add(0, getBbHeight() + 0.1, 0);
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        boolean cliente = level().isClientSide;
        ItemStack s = p.getItemInHand(mano);
        switch (modo()) {
            case EXPUESTO -> {
                if (!cliente)
                    p.displayClientMessage(Component.literal("Está de exposición: háblalo con el vendedor").withStyle(ChatFormatting.AQUA), true);
                return InteractionResult.sidedSuccess(cliente);
            }
            case POLICIA -> {
                return InteractionResult.PASS;
            }
            case TAXI -> {
                if (!cliente && viaje != null && !hasPassenger(p) && canAddPassenger(p) && viaje.espera(this)) {
                    p.setYRot(getYRot());
                    p.startRiding(this);
                    level().playSound(null, getX(), getY(), getZ(), CromoRegistro.SON_PUERTA_COCHE.get(), SoundSource.NEUTRAL, 0.8f, 1);
                }
                return InteractionResult.sidedSuccess(cliente);
            }
            case TRAFICO -> {
                if (!cliente && p instanceof ServerPlayer sp)
                    robar(sp);
                return InteractionResult.sidedSuccess(cliente);
            }
            default -> {
            }
        }
        if (s.getItem() instanceof DyeItem t && !ajeno()) {
            if (!cliente && t.getDyeColor() != color()) {
                entityData.set(COLOR, t.getDyeColor().getId());
                s.consume(1, p);
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.DYE_USE, SoundSource.PLAYERS, 1, 1);
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (s.is(net.minecraft.world.item.Items.IRON_INGOT) && salud() < VIDA) {
            if (!cliente) {
                entityData.set(SALUD, Math.min(VIDA, salud() + 15));
                s.consume(1, p);
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.5f, 1.5f);
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (p.isSecondaryUseActive() && modelo() == FURGON) {
            if (!cliente)
                p.openMenu(new SimpleMenuProvider((id, inv, q) -> ChestMenu.threeRows(id, inv, maletero), Component.literal("Maletero")));
            return InteractionResult.sidedSuccess(cliente);
        }
        if (p.isSecondaryUseActive() || hasPassenger(p) || !canAddPassenger(p))
            return InteractionResult.PASS;
        if (!cliente) {
            if (ajeno() && p instanceof ServerPlayer sp) {
                entityData.set(AJENO, false);
                Busqueda.delito(sp, 1, "Robar un aerocoche");
                LogrosCromo.dar(sp, "robar_coche");
            }
            subir(p);
        }
        return InteractionResult.sidedSuccess(cliente);
    }

    private void subir(Player p) {
        p.setYRot(getYRot());
        p.startRiding(this);
        level().playSound(null, getX(), getY(), getZ(), CromoRegistro.SON_PUERTA_COCHE.get(), SoundSource.NEUTRAL, 0.8f, 1);
        if (getEnergia() <= 0)
            p.displayClientMessage(Component.literal("Sin batería: acércalo a un Poste de carga").withStyle(ChatFormatting.GOLD), true);
    }

    /** Fuera el conductor: si va despacio, o si lo pillas en el aire desde otro coche. */
    private void robar(ServerPlayer p) {
        if (marcha > 0.22 && !p.isPassenger()) {
            p.displayClientMessage(Component.literal("Va demasiado deprisa: ponte delante para que pare").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        CiudadanoEntity c = CromoRegistro.CIUDADANO.get().create(level());
        Vec3 lado = new Vec3(1.8, 0.1, 0).yRot(-getYRot() * Mth.DEG_TO_RAD).add(position());
        c.moveTo(lado.x, lado.y, lado.z, getYRot() + 90, 0);
        c.setDeltaMovement(lado.subtract(position()).scale(0.15).add(0, 0.2, 0));
        level().addFreshEntity(c);
        c.setLastHurtByMob(p);
        c.asustar(260);
        c.playSound(SoundEvents.PLAYER_HURT, 1, 1.1f);
        entityData.set(MODO, LIBRE);
        noPhysics = false;
        setEnergia(CAPACIDAD / 2 + random.nextInt(CAPACIDAD / 2));
        if (p.isPassenger())
            p.stopRiding();
        subir(p);
        Busqueda.delito(p, 1, "Robar un aerocoche");
        LogrosCromo.dar(p, "robar_coche");
    }

    @Override
    public boolean hurt(DamageSource por, float n) {
        if (isInvulnerableTo(por) || level().isClientSide || isRemoved() || modo() == EXPUESTO || modo() == TAXI)
            return false;
        // el suyo, vacío y de un manotazo: a la mochila
        if (por.getDirectEntity() instanceof Player p && modo() == LIBRE && !isVehicle()) {
            if (ajeno()) {
                p.displayClientMessage(Component.literal("No es tuyo. De momento").withStyle(ChatFormatting.GRAY), true);
                return false;
            }
            ItemStack s = objeto();
            if (!p.getInventory().add(s))
                spawnAtLocation(s);
            discard();
            return true;
        }
        if (por.getEntity() != null && (por.getEntity() == getControllingPassenger() || modo() == POLICIA && por.getEntity() instanceof AgenteEntity))
            return false;
        entityData.set(SALUD, Math.max(0, salud() - Math.max(1, Math.round(n))));
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_GOLEM_DAMAGE, SoundSource.NEUTRAL, 0.9f, 1.2f);
        if (por.getEntity() instanceof ServerPlayer p && modo() == POLICIA && Ficha.de(p).buscado < 2)
            Busqueda.delito(p, 2, "Atacar a la policía");
        if (salud() <= 0)
            reventar(por.getEntity());
        return true;
    }

    /** Una explosión de las que no rompen bloques. */
    private void reventar(@Nullable Entity por) {
        ejectPassengers();
        Encargos.roto(this);
        ServerLevel server = (ServerLevel) level();
        server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 0.6, getZ(), 1, 0, 0, 0, 0);
        server.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.6, getZ(), 60, 1, 0.5, 1, 0.15);
        server.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.8, getZ(), 40, 1, 0.6, 1, 0.05);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 3, 0.9f);
        for (LivingEntity x : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4)))
            x.hurt(damageSources().explosion(this, por), Math.max(2, 12 - distanceTo(x) * 2.2f));
        if (modo() == POLICIA && por instanceof ServerPlayer p)
            Busqueda.delito(p, 1, "Derribar un coche patrulla");
        for (ItemStack s : List.copyOf(maletero.getItems()))
            if (!s.isEmpty())
                spawnAtLocation(s);
        spawnAtLocation(new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 4 + random.nextInt(6)));
        discard();
    }

    /** Guardado, con todo lo que lleva. */
    private ItemStack objeto() {
        ItemStack s = CiudadItems.coche(modelo(), color(), getEnergia());
        if (!maletero.isEmpty())
            s.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(cosas()));
        if (hasCustomName())
            s.set(DataComponents.CUSTOM_NAME, getCustomName());
        return s;
    }

    @Override
    public ItemStack getPickResult() {
        return CiudadItems.coche(modelo(), color(), CAPACIDAD);
    }

    // ------------------------------------------------------------------ cada tick

    @Override
    public void tick() {
        super.tick();
        // sin nadie al volante, isControlledByLocalInstance también dice que sí en el servidor
        if (getControllingPassenger() != null && isControlledByLocalInstance()) {
            pasosLerp = 0;
            conducir();
        } else if (!level().isClientSide) {
            switch (modo()) {
                case LIBRE -> {
                    if (getControllingPassenger() == null)
                        volar(0, 0, 0, false);
                }
                case TRAFICO -> circular((ServerLevel) level());
                case TAXI -> {
                    if (viaje == null || !viaje.tick(this))
                        discard();
                }
                case POLICIA -> patrullar((ServerLevel) level());
                default -> {
                }
            }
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
        boolean anda = getEnergia() > 0;
        setYRot(getYRot() + Mth.clamp(Mth.wrapDegrees(piloto.getYRot() - getYRot()) * 0.2f, -7.5f, 7.5f) * (anda ? 1 : 0.1f));
        if (!anda) {
            volar(0, 0, 0, false);
            return;
        }
        int sube = level().isClientSide ? com.voltaje.cromo.client.ciudad.AerococheCliente.vertical(piloto) : 0;
        Vec3 d = new Vec3(piloto.xxa * 0.4, 0, piloto.zza < 0 ? piloto.zza * 0.45 : piloto.zza).yRot(-getYRot() * Mth.DEG_TO_RAD).scale(RAPIDEZ[modelo()]);
        volar(d.x, sube * SUBE, d.z, true);
    }

    /** Con alguien al volante se queda en el aire; sin nadie, baja despacio hasta el suelo. */
    private void volar(double qx, double qy, double qz, boolean motores) {
        double f = motores ? 0.07 : 0.06;
        vx += (qx - vx) * f;
        vz += (qz - vz) * f;
        vy += ((motores ? qy : isVehicle() && getEnergia() <= 0 ? -0.7 : -0.32) - vy) * (motores ? 0.13 : 0.08);
        if (onGround() && !motores) {
            vx *= 0.6;
            vz *= 0.6;
        }
        if (Math.abs(vx) + Math.abs(vz) < 0.002)
            vx = vz = 0;
        if (motores && Math.abs(vy) < 0.002)
            vy = 0;
        double antes = Math.sqrt(vx * vx + vz * vz);
        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision) {
            if (antes > 0.55 && level().isClientSide)
                com.voltaje.cromo.client.ciudad.AerococheCliente.choque(this, (float) antes);
            Vec3 m = getDeltaMovement();
            vx = m.x == 0 ? -vx * 0.25 : vx * 0.9;
            vz = m.z == 0 ? -vz * 0.25 : vz * 0.9;
        }
        if (verticalCollision)
            vy = 0;
    }

    @Override
    public void push(double x, double y, double z) {
        if (modo() == LIBRE) {
            vx += x;
            vy += y;
            vz += z;
        }
    }

    @Override
    public boolean causeFallDamage(float altura, float cuanto, DamageSource por) {
        return false;
    }

    // ------------------------------------------------------------------ el tráfico

    /** Por su carril, sin salirse. Si hay algo delante, frena; en los cruces de la calle a veces tuerce a la derecha. */
    private void circular(ServerLevel level) {
        if (tickCount % 20 == 0 && level.getNearestPlayer(this, 128) == null) {
            discard();
            return;
        }
        boolean calle = altura < Ciudad.CALLE + 4;
        if (tickCount % 3 == 0)
            parado = libre(level, calle) ? 0 : parado + 3;
        // si lleva mucho parado por otro coche, se cuela
        double quiere = parado > 0 ? 0 : crucero;
        marcha += Mth.clamp(quiere - marcha, -0.06, 0.012);
        if (parado == 90 && random.nextInt(2) == 0)
            level.playSound(null, getX(), getY(), getZ(), CromoRegistro.SON_CLAXON.get(), SoundSource.NEUTRAL, 1, 0.9f + random.nextFloat() * 0.2f);
        double x = getX(), z = getZ();
        double ax = hacia.getStepX() * marcha, az = hacia.getStepZ() * marcha;
        if (calle && marcha > 0.05 && atasco-- <= 0)
            torcer(x, z, x + ax, z + az);
        x += hacia.getStepX() * marcha;
        z += hacia.getStepZ() * marcha;
        // a su línea
        if (hacia.getAxis() == Direction.Axis.Z)
            x += Mth.clamp(carril - x, -0.25, 0.25);
        else
            z += Mth.clamp(carril - z, -0.25, 0.25);
        double y = getY() + Mth.clamp(altura + (calle ? 0 : 0.25 * Mth.sin((tickCount + getId() * 31) * 0.04f)) - getY(), -0.2, 0.2);
        setPos(x, y, z);
        setYRot(Mth.approachDegrees(getYRot(), hacia.toYRot(), 9));
        setDeltaMovement(ax, 0, az);
    }

    /** Si puede seguir: ni gente ni coches delante. */
    private boolean libre(ServerLevel level, boolean calle) {
        double d = calle ? 5 + marcha * 6 : 7 + marcha * 8;
        AABB caja = new AABB(getX() - 1, getY() - 0.4, getZ() - 1, getX() + 1, getY() + 1.8, getZ() + 1).move(hacia.getStepX() * (LARGO + d / 2), 0, hacia.getStepZ() * (LARGO + d / 2))
                .inflate(Math.abs(hacia.getStepX()) * d / 2, 0, Math.abs(hacia.getStepZ()) * d / 2);
        for (Entity e : level.getEntities(this, caja, e -> e instanceof LivingEntity v && v.isAlive() && !v.isSpectator() || e instanceof AerococheEntity || e instanceof com.voltaje.cromo.moto.MotoEntity))
            if (!(e instanceof AerococheEntity c && c.modo() == TRAFICO && (c.getId() > getId() || parado > 60) && c.hacia.getAxis() != hacia.getAxis()))
                return false;
        return true;
    }

    private void torcer(double x, double z, double nx, double nz) {
        // el carril de la derecha de la calle que cruza: los que van al oeste y al sur, por el 5; los otros, por el 9,5
        Direction der = hacia.getClockWise();
        double linea = der == Direction.WEST || der == Direction.SOUTH ? 5 : 9.5;
        double a = hacia.getAxis() == Direction.Axis.Z ? z : x, b = hacia.getAxis() == Direction.Axis.Z ? nz : nx;
        double cruce = Math.floor((hacia.getAxisDirection() == Direction.AxisDirection.POSITIVE ? b : a) / Plano.MANZANA) * Plano.MANZANA + linea;
        if ((a - cruce) * (b - cruce) > 0 || a == cruce || random.nextInt(3) != 0) {
            if ((a - cruce) * (b - cruce) <= 0)
                atasco = 30;
            return;
        }
        atasco = 30;
        hacia = der;
        carril = cruce;
        marcha *= 0.6;
    }

    // ------------------------------------------------------------------ la policía

    private void patrullar(ServerLevel level) {
        ServerPlayer p = persigue == null ? null : level.getServer().getPlayerList().getPlayer(persigue);
        boolean sigue = p != null && p.level() == level && p.isAlive() && Ficha.de(p).buscado > 0 && faena < 700;
        if (!sigue) {
            // se va por donde ha venido
            persigue = null;
            faena++;
            hacia(getX() + 40 * Math.cos(getId()), getY() + 30, getZ() + 40 * Math.sin(getId()), 0.9);
            if (faena > 900 || level.getNearestPlayer(this, 90) == null)
                discard();
            return;
        }
        Vec3 calzada = Busqueda.calzada(p.getX(), p.getZ());
        double suelo = Math.max(Ciudad.CALLE, p.getY() - 3);
        double lejos = Math.sqrt((getX() - calzada.x) * (getX() - calzada.x) + (getZ() - calzada.z) * (getZ() - calzada.z));
        if (agentes > 0) {
            // por encima de los tejados hasta que está cerca, y entonces baja a la calle
            double techo = lejos > 16 ? Math.max(level.getHeight(Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ()) + 6, Math.min(getY(), p.getY() + 40)) : Ciudad.CALLE + 1.5;
            hacia(calzada.x, techo, calzada.z, lejos > 16 ? 1.1 : 0.8);
            if (lejos < 5 && getY() < Ciudad.CALLE + 3.5 && tickCount % 8 == 0)
                soltar(level, p);
        } else {
            // da vueltas por encima, con el foco puesto
            faena++;
            double a = tickCount * 0.035 + getId();
            hacia(p.getX() + Math.cos(a) * 7, Math.max(suelo + 12, p.getY() + 9), p.getZ() + Math.sin(a) * 7, 0.7);
        }
        if (tickCount % 70 == 0)
            level.playSound(null, getX(), getY(), getZ(), CromoRegistro.SON_SIRENA.get(), SoundSource.HOSTILE, 1.6f, 1);
    }

    private void soltar(ServerLevel level, ServerPlayer p) {
        AgenteEntity a = CromoRegistro.AGENTE.get().create(level);
        a.de(duros && agentes % 2 == 0 ? AgenteEntity.ANTIDISTURBIOS : AgenteEntity.PATRULLA);
        double lado = agentes % 2 == 0 ? 1.9 : -1.9;
        Vec3 s = new Vec3(lado, -0.6, 0).yRot(-getYRot() * Mth.DEG_TO_RAD).add(position());
        a.moveTo(s.x, Math.max(Ciudad.CALLE, s.y), s.z, getYRot(), 0);
        agentes--;
        level.addFreshEntity(a);
        if (!p.isCreative())
            a.setTarget(p);
        level.playSound(null, getX(), getY(), getZ(), CromoRegistro.SON_PUERTA_COCHE.get(), SoundSource.HOSTILE, 1, 1.1f);
    }

    /** Se mueve hacia ese punto, frenando al llegar. Para los que lleva el servidor. */
    void hacia(double x, double y, double z, double maximo) {
        Vec3 v = new Vec3(x - getX(), y - getY(), z - getZ());
        double d = v.length(), r = Math.min(maximo, d * 0.12);
        Vec3 m = getDeltaMovement().lerp(d < 0.01 ? Vec3.ZERO : v.scale(r / d), 0.12);
        setDeltaMovement(m);
        setPos(getX() + m.x, getY() + m.y, getZ() + m.z);
        if (m.x * m.x + m.z * m.z > 0.01)
            setYRot(Mth.approachDegrees(getYRot(), (float) Math.toDegrees(Math.atan2(-m.x, m.z)), 6));
    }

    // ------------------------------------------------------------------ en el servidor

    private double xAntes, yAntes, zAntes;

    private void servidor(ServerLevel server) {
        double dx = getX() - xAntes, dy = getY() - yAntes, dz = getZ() - zAntes, v = Math.sqrt(dx * dx + dz * dz);
        xAntes = getX();
        yAntes = getY();
        zAntes = getZ();
        if (modo() != LIBRE || !(getControllingPassenger() instanceof Player p) || tickCount < 3 || v > 8)
            return;
        if (getEnergia() > 0 && !p.isCreative())
            setEnergia(getEnergia() - (int) (GASTO * (0.35 + 0.65 * Math.min(1, (v + Math.abs(dy)) / 0.8))));
        resetFallDistance();
        // lo que pille por delante
        if (v > 0.35 && tickCount % 2 == 0) {
            Vec3 u = new Vec3(dx / v, 0, dz / v);
            for (LivingEntity x : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.2, 0, 0.2).expandTowards(u.scale(1.2)), x -> !hasPassenger(x) && x.getVehicle() == null && Armas.vale(p, x))) {
                if (x.invulnerableTime > 10 || !x.hurt(damageSources().playerAttack(p), (float) (4 + v * 10)))
                    continue;
                x.setDeltaMovement(u.x * (0.8 + v), 0.45 + v * 0.25, u.z * (0.8 + v));
                x.hurtMarked = true;
                server.playSound(null, x.blockPosition(), CromoRegistro.SON_GORILA.get(), SoundSource.NEUTRAL, 0.9f, 1.1f);
            }
        }
    }

    /** Un golpe contra una pared, que avisa quien conduce: daña al coche y a los de dentro. */
    public void golpe(float v) {
        if (level().isClientSide || modo() != LIBRE || sacude > 0)
            return;
        sacude = 10;
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_GOLEM_HURT, SoundSource.NEUTRAL, 1.2f, 0.7f);
        ((ServerLevel) level()).sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 0.6, getZ(), 24, 1, 0.3, 1, 0.3);
        Entity de = getControllingPassenger();
        if (de instanceof Player p && p.isCreative())
            return;
        entityData.set(SALUD, Math.max(0, salud() - Math.round(Mth.clamp(v, 0, 2) * 5)));
        if (salud() <= 0)
            reventar(null);
    }

    // ------------------------------------------------------------------ lo que se ve

    private void ver() {
        float v = (float) Math.sqrt((getX() - xVisto) * (getX() - xVisto) + (getZ() - zVisto) * (getZ() - zVisto));
        if (v > 6)
            v = 0;
        float gira = Mth.wrapDegrees(getYRot() - yawVisto), sube = (float) (getY() - yVisto), antes = rapidez;
        xVisto = getX();
        yVisto = getY();
        zVisto = getZ();
        yawVisto = getYRot();
        rapidez += (v - rapidez) * 0.3f;
        ladeoAntes = ladeo;
        morroAntes = morro;
        boolean aire = !onGround() && encendido();
        ladeo += ((aire ? Mth.clamp(gira * 3.2f, -24, 24) : 0) - ladeo) * 0.15f;
        morro += ((aire ? Mth.clamp((rapidez - antes) * 60 - sube * 9, -14, 14) : 0) - morro) * 0.14f;
        if (sacude > 0)
            sacude--;
        if (encendido())
            com.voltaje.cromo.client.ciudad.AerococheCliente.efectos(this);
    }

    public float ladeo(float pt) {
        return Mth.lerp(pt, ladeoAntes, ladeo);
    }

    /** Positivo, con el morro hacia abajo. */
    public float morro(float pt) {
        return Mth.lerp(pt, morroAntes, morro);
    }

    public float rapidez() {
        return rapidez;
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int pasos) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpYaw = yRot;
        lerpPitch = xRot;
        pasosLerp = Math.max(3, pasos);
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
    public float lerpTargetXRot() {
        return pasosLerp > 0 ? (float) lerpPitch : getXRot();
    }

    @Override
    public float lerpTargetYRot() {
        return pasosLerp > 0 ? (float) lerpYaw : getYRot();
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(3);
    }

    // ------------------------------------------------------------------ guardar

    /** Los del tráfico y los patrulla no se guardan: siempre salen otros. */
    @Override
    public boolean shouldBeSaved() {
        return modo() != TRAFICO && modo() != POLICIA && modo() != TAXI && super.shouldBeSaved();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
        t.putInt("Energia", getEnergia());
        t.putInt("Modelo", modelo());
        t.putInt("Color", color().getId());
        t.putInt("Salud", salud());
        t.putBoolean("Expuesto", modo() == EXPUESTO);
        t.putBoolean("Ajeno", ajeno());
        ContainerHelper.saveAllItems(t, cosas(), registryAccess());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
        entityData.set(MODELO, Mth.clamp(t.getInt("Modelo"), 0, 2));
        entityData.set(COLOR, t.getInt("Color"));
        entityData.set(SALUD, t.contains("Salud") ? t.getInt("Salud") : VIDA);
        entityData.set(AJENO, t.getBoolean("Ajeno"));
        entityData.set(MODO, t.getBoolean("Expuesto") ? EXPUESTO : LIBRE);
        setEnergia(t.contains("Energia") ? t.getInt("Energia") : CAPACIDAD * 3 / 4);
        NonNullList<ItemStack> l = NonNullList.withSize(HUECOS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(t, l, registryAccess());
        for (int i = 0; i < HUECOS; i++)
            maletero.setItem(i, l.get(i));
    }
}
