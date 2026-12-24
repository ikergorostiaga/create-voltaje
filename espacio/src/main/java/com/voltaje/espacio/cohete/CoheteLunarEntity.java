package com.voltaje.espacio.cohete;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeBlocks;
import com.voltaje.cohete.PlataformaBlockEntity;
import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.luna.Luna;
import com.voltaje.espacio.oxigeno.Oxigeno;
import com.voltaje.hidrogeno.VoltajeFluidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * El cohete a la Luna, de dos plazas. Se llena de gasolina en la plataforma de lanzamiento de Voltaje; con la tecla de saltar
 * empieza la cuenta atrás. Sube hasta salir del mundo, aparece encima del otro y baja frenando solo: mientras baja se
 * elige dónde posarse. Lo lleva el servidor, menos la subida, que cada juego calcula por su cuenta para que vaya suave.
 */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public class CoheteLunarEntity extends Entity {

    public static final int TIERRA = 0, CUENTA = 1, SUBIENDO = 2, BAJANDO = 3;
    /** Lo que cabe en su depósito y lo que gasta cada viaje, en mB. */
    public static final int CAPACIDAD = 12_000, VIAJE = 5_000;
    /** Los ticks de la cuenta atrás, la altura a la que sale del mundo y desde la que empieza a bajar. */
    public static final int TICKS_CUENTA = 100, ESPACIO = 430, LLEGADA = 230;
    private static final double SUBE = 0.0065;
    private static final Vec3[] SITIOS = { new Vec3(0, 5.55, 0.33), new Vec3(0, 5.55, -0.5) };

    private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(CoheteLunarEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GASOLINA = SynchedEntityData.defineId(CoheteLunarEntity.class, EntityDataSerializers.INT);

    /** Ticks que lleva en este estado, y la altura a la que empezó. */
    public int ticks = 0;
    private double desde = 0, vx, vy, vz;
    /** La plataforma de la que salió, para volver a ella. */
    @Nullable
    private BlockPos base;
    private boolean suelta = false;
    private int pasosLerp;
    private double lerpX, lerpY, lerpZ;

    /** El depósito, para cubos, bidones y tuberías: solo se puede meter gasolina. */
    private final IFluidHandler deposito = new IFluidHandler() {
        public int getTanks() { return 1; }
        public FluidStack getFluidInTank(int t) { return getGasolina() > 0 ? new FluidStack(VoltajeFluidos.GASOLINA.quieto().get(), getGasolina()) : FluidStack.EMPTY; }
        public int getTankCapacity(int t) { return CAPACIDAD; }
        public boolean isFluidValid(int t, FluidStack f) { return f.getFluid().isSame(VoltajeFluidos.GASOLINA.quieto().get()); }
        public int fill(FluidStack f, FluidAction a) {
            int n = isFluidValid(0, f) && estado() == TIERRA ? Math.min(f.getAmount(), CAPACIDAD - getGasolina()) : 0;
            if (n > 0 && a.execute())
                setGasolina(getGasolina() + n);
            return n;
        }
        public FluidStack drain(FluidStack f, FluidAction a) { return FluidStack.EMPTY; }
        public FluidStack drain(int n, FluidAction a) { return FluidStack.EMPTY; }
    };

    public CoheteLunarEntity(EntityType<? extends CoheteLunarEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noCulling = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ESTADO, TIERRA);
        builder.define(GASOLINA, 0);
    }

    public int estado() {
        return entityData.get(ESTADO);
    }

    public boolean vuela() {
        return estado() == SUBIENDO || estado() == BAJANDO;
    }

    public int getGasolina() {
        return entityData.get(GASOLINA);
    }

    public void setGasolina(int mb) {
        entityData.set(GASOLINA, Mth.clamp(mb, 0, CAPACIDAD));
    }

    public IFluidHandler deposito() {
        return deposito;
    }

    private void pasarA(int estado) {
        entityData.set(ESTADO, estado);
        empezarEstado();
    }

    /** Para las escenas de ayuda. */
    public void demo(int estado) {
        pasarA(estado);
    }

    private void empezarEstado() {
        ticks = 0;
        desde = getY();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (dato.equals(ESTADO) && level().isClientSide)
            empezarEstado();
    }

    // ------------------------------------------------------------------ cada tick

    @Override
    public void tick() {
        super.tick();
        ticks++;
        if (level().isClientSide)
            cliente();
        else
            servidor((ServerLevel) level());
        for (Entity p : getPassengers())
            p.resetFallDistance();
    }

    private void cliente() {
        if (estado() == SUBIENDO)
            setPos(getX(), subida(ticks), getZ());
        else if (pasosLerp > 0) {
            double f = 1.0 / pasosLerp--;
            setPos(Mth.lerp(f, getX(), lerpX), Mth.lerp(f, getY(), lerpY), Mth.lerp(f, getZ(), lerpZ));
        }
        com.voltaje.espacio.client.CoheteCliente.efectos(this);
    }

    /** La altura a los t ticks de despegar: al principio casi no se mueve, y cada vez va más deprisa. */
    private double subida(double t) {
        return desde + SUBE * t * t;
    }

    /** Lo rápido que va hacia arriba o hacia abajo, en bloques por tick. */
    public double rapidez() {
        return estado() == SUBIENDO ? 2 * SUBE * ticks : getY() - yOld;
    }

    private void servidor(ServerLevel server) {
        switch (estado()) {
            case CUENTA -> cuenta(server);
            case SUBIENDO -> {
                setPos(getX(), subida(ticks), getZ());
                if (ticks < 50)
                    quemar(server);
                if (getY() >= ESPACIO)
                    viajar(server);
            }
            case BAJANDO -> bajar(server);
            default -> parado(server);
        }
        if (getY() < server.getMinBuildHeight() - 40)
            discard();
    }

    /** Posado: se asienta en el suelo y se llena de la plataforma. */
    private void parado(ServerLevel server) {
        BlockPos abajo = BlockPos.containing(getX(), getY() - 0.2, getZ());
        if (server.noCollision(this, getBoundingBox().move(0, -0.06, 0))) {
            vy = Math.max(vy - 0.03, -1);
            double y = getY();
            move(MoverType.SELF, new Vec3(0, vy, 0));
            if (getY() == y)
                vy = 0;
        } else
            vy = 0;
        if (getGasolina() < CAPACIDAD && server.getBlockEntity(abajo) instanceof PlataformaBlockEntity p && p.libre()) {
            int n = p.sacarGasolina(Math.min(120, CAPACIDAD - getGasolina()));
            if (n > 0) {
                setGasolina(getGasolina() + n);
                if (ticks % 10 == 0)
                    server.playSound(null, getX(), getY(), getZ(), SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.4f, 0.7f + getGasolina() / (float) CAPACIDAD);
            }
        }
    }

    // ------------------------------------------------------------------ despegar

    /** El jugador que va dentro le ha dado a la tecla de saltar. */
    public void despegar(Player p) {
        if (!(level() instanceof ServerLevel server) || estado() != TIERRA || getFirstPassenger() != p)
            return;
        String pega = pega(server);
        if (pega != null) {
            p.displayClientMessage(Component.literal(pega).withStyle(ChatFormatting.RED), true);
            return;
        }
        base = Luna.es(server) ? base : blockPosition();
        pasarA(CUENTA);
        server.playSound(null, getX(), getY(), getZ(), EspacioRegistro.SON_DESPEGUE.get(), SoundSource.NEUTRAL, 6, 1);
    }

    @Nullable
    private String pega(ServerLevel server) {
        boolean luna = Luna.es(server);
        if (!luna && server.dimension() != Level.OVERWORLD)
            return "Desde esta dimensión no se llega a la Luna";
        if (!luna && !enPlataforma(server))
            return "Para salir de la Tierra tiene que estar en una Plataforma de lanzamiento";
        // desde la Tierra se pide también la gasolina de la vuelta: así nadie se queda tirado allí
        int hace = luna ? VIAJE : 2 * VIAJE;
        if (getGasolina() < hace)
            return "Le falta gasolina: " + getGasolina() + " / " + hace + " mB" + (luna ? "" : " (ida y vuelta)");
        if (!server.canSeeSky(BlockPos.containing(getX(), getY() + getBbHeight() + 1, getZ())))
            return "Encima del cohete tiene que estar el cielo despejado";
        return null;
    }

    private boolean enPlataforma(ServerLevel server) {
        return server.getBlockEntity(BlockPos.containing(getX(), getY() - 0.2, getZ())) instanceof PlataformaBlockEntity p && p.libre();
    }

    private void cuenta(ServerLevel server) {
        if (getPassengers().isEmpty()) {
            pasarA(TIERRA);
            return;
        }
        int quedan = TICKS_CUENTA - ticks;
        if (quedan > 0 && quedan % 20 == 0) {
            server.playSound(null, getX(), getY(), getZ(), EspacioRegistro.SON_CUENTA.get(), SoundSource.NEUTRAL, 2, quedan <= 20 ? 1.5f : 1);
            for (ServerPlayer p : server.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(48)))
                p.displayClientMessage(Component.literal("Despegue en " + quedan / 20 + "...").withStyle(ChatFormatting.GOLD), true);
        }
        if (quedan <= 0) {
            pasarA(SUBIENDO);
            for (ServerPlayer p : server.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(48)))
                p.displayClientMessage(Component.literal("¡Despegue!").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
        }
    }

    /** El fuego de los motores quema a quien esté debajo. */
    private void quemar(ServerLevel server) {
        AABB zona = new AABB(getX() - 3, getY() - 6, getZ() - 3, getX() + 3, getY() + 0.5, getZ() + 3);
        for (LivingEntity v : server.getEntitiesOfClass(LivingEntity.class, zona, v -> v.getRootVehicle() != this)) {
            v.igniteForSeconds(4);
            v.hurt(damageSources().inFire(), 4);
        }
    }

    // ------------------------------------------------------------------ de un mundo al otro

    private void viajar(ServerLevel server) {
        boolean vuelta = Luna.es(server);
        ServerLevel destino = server.getServer().getLevel(vuelta ? Level.OVERWORLD : Luna.MUNDO);
        if (destino == null) {
            // no debería pasar nunca: si no está la Luna, baja por donde ha subido
            pasarA(BAJANDO);
            return;
        }
        double x = getX(), z = getZ();
        if (vuelta) {
            BlockPos b = base != null ? base : destino.getSharedSpawnPos();
            x = b.getX() + 0.5;
            z = b.getZ() + 0.5;
        }
        destino.getChunk(Mth.floor(x) >> 4, Mth.floor(z) >> 4);
        double y = suelo(destino, x, z) + LLEGADA;
        setGasolina(getGasolina() - VIAJE);
        suelta = true;
        List<Entity> van = List.copyOf(getPassengers());
        Entity nuevo = changeDimension(new DimensionTransition(destino, new Vec3(x, y, z), Vec3.ZERO, getYRot(), 0, DimensionTransition.DO_NOTHING));
        suelta = false;
        if (!(nuevo instanceof CoheteLunarEntity c)) {
            // otro mod no deja cambiar de dimensión: se queda aquí
            for (Entity p : van)
                p.startRiding(this, true);
            pasarA(BAJANDO);
            return;
        }
        c.suelta = false;
        c.base = base;
        c.pasarA(BAJANDO);
        c.vy = -1.4;
        for (Entity p : c.getPassengers())
            if (p instanceof ServerPlayer sp) {
                sp.displayClientMessage(Component.literal(vuelta ? "De vuelta en la Tierra" : "¡Bienvenido a la Luna!").withStyle(ChatFormatting.AQUA), true);
                if (!vuelta && !Oxigeno.trajeEntero(sp))
                    sp.sendSystemMessage(Component.literal("Ahí fuera no hay aire: sin el traje espacial entero, no salgas del cohete").withStyle(ChatFormatting.RED));
            }
    }

    /** El suelo más alto debajo del cohete. */
    private static double suelo(Level l, double x, double z) {
        int alto = l.getMinBuildHeight();
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -1; dz <= 1; dz++)
                alto = Math.max(alto, l.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x + dx), Mth.floor(z + dz)));
        return alto;
    }

    // ------------------------------------------------------------------ bajar

    private void bajar(ServerLevel server) {
        double h = getY() - suelo(server, getX(), getZ());
        boolean cargado = server.hasChunk(Mth.floor(getX()) >> 4, Mth.floor(getZ()) >> 4);
        // el piloto lo mueve hacia donde mira; cerca del suelo ya casi no
        double qx = 0, qz = 0;
        if (getFirstPassenger() instanceof LivingEntity p && h > 3) {
            Vec3 d = new Vec3(p.xxa, 0, p.zza);
            if (d.lengthSqr() > 0.01) {
                d = d.normalize().scale(Math.min(0.55, 0.1 + h * 0.02)).yRot(-p.getYRot() * Mth.DEG_TO_RAD);
                qx = d.x;
                qz = d.z;
            }
        }
        vx += (qx - vx) * 0.08;
        vz += (qz - vz) * 0.08;
        // cae cada vez más despacio, para llegar casi parado
        double quiere = -Math.min(1.7, 0.05 + Math.sqrt(2 * 0.011 * Math.max(0, h)));
        vy = cargado ? Mth.lerp(0.25, vy, quiere) : 0;
        if (h + vy <= 0.02) {
            setPos(getX(), getY() - h, getZ());
            posarse(server);
            return;
        }
        AABB luego = getBoundingBox().move(vx, vy, vz);
        // contra una pared (el borde de un cráter) no se mete: sube un poco por encima
        if (h < 30 && !server.noCollision(this, luego.deflate(0.1, 0.3, 0.1))) {
            vx *= -0.3;
            vz *= -0.3;
            vy = Math.max(vy, 0.05);
        }
        setPos(getX() + vx, getY() + vy, getZ() + vz);
        if (h < 7)
            quemar(server);
    }

    private void posarse(ServerLevel server) {
        vx = vy = vz = 0;
        pasarA(TIERRA);
        server.playSound(null, getX(), getY(), getZ(), EspacioRegistro.SON_ATERRIZAJE.get(), SoundSource.NEUTRAL, 3, 1);
        BlockState st = server.getBlockState(BlockPos.containing(getX(), getY() - 0.2, getZ()));
        for (int i = 0; i < 40; i++) {
            double a = i * Math.PI / 20;
            if (st.getRenderShape() != RenderShape.INVISIBLE)
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), getX() + Math.cos(a) * 1.6, getY() + 0.15, getZ() + Math.sin(a) * 1.6, 0, Math.cos(a), 0.35, Math.sin(a), 0.6);
        }
        for (Entity p : getPassengers())
            if (p instanceof ServerPlayer sp) {
                sp.displayClientMessage(Component.literal("Posado. Agáchate para salir").withStyle(ChatFormatting.GREEN), true);
                if (Luna.es(server))
                    Logro.dar(sp, "luna");
                else
                    Logro.dar(sp, "vuelta");
            }
    }

    // ------------------------------------------------------------------ subir, bajar y recogerlo

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (level().isClientSide)
            return InteractionResult.SUCCESS;
        if (!s.isEmpty() && FluidUtil.interactWithFluidHandler(p, mano, deposito))
            return InteractionResult.CONSUME;
        if (p.isShiftKeyDown()) {
            if (estado() != TIERRA || !getPassengers().isEmpty()) {
                p.displayClientMessage(Component.literal("Con gente dentro no se puede guardar").withStyle(ChatFormatting.RED), true);
                return InteractionResult.CONSUME;
            }
            p.getInventory().placeItemBackInInventory(comoObjeto());
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.4f, 1.4f);
            discard();
            return InteractionResult.CONSUME;
        }
        if (vuela() || !canAddPassenger(p))
            return InteractionResult.PASS;
        if (p.startRiding(this)) {
            if (!Luna.es(level()) && !Oxigeno.trajeEntero(p))
                p.sendSystemMessage(Component.literal("Ojo: en la Luna no hay aire. Llévate puesto el traje espacial entero").withStyle(ChatFormatting.GOLD));
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    public ItemStack comoObjeto() {
        ItemStack s = new ItemStack(EspacioItems.COHETE.get());
        if (getGasolina() > 0)
            s.set(EspacioRegistro.GASOLINA.get(), getGasolina());
        if (hasCustomName())
            s.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, getCustomName());
        return s;
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(EspacioItems.COHETE.get());
    }

    /** Solo lo rompe alguien en creativo (y el vacío). */
    @Override
    public boolean hurt(DamageSource fuente, float n) {
        if (level().isClientSide || isRemoved() || !(fuente.getEntity() instanceof Player p) || !p.isCreative() || vuela())
            return false;
        ejectPassengers();
        discard();
        return true;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return !vuela();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().size() < SITIOS.length;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions dimensions, float scale) {
        return SITIOS[Mth.clamp(getPassengers().indexOf(e), 0, SITIOS.length - 1)].yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    /** En vuelo nadie se baja. */
    @SubscribeEvent
    public static void alBajar(EntityMountEvent event) {
        if (event.isDismounting() && event.getEntityBeingMounted() instanceof CoheteLunarEntity c && c.vuela() && !c.suelta && !c.isRemoved() && !c.level().isClientSide
                && event.getEntityMounting().isAlive() && !(event.getEntityMounting() instanceof ServerPlayer sp && sp.hasDisconnected()))
            event.setCanceled(true);
    }

    /** Se baja por la escalerilla: al lado del cohete, en el suelo. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity e) {
        for (double r : new double[] { 1.9, 2.6 })
            for (int i = 0; i < 8; i++) {
                Vec3 lado = new Vec3(0, 0, r).yRot(-(getYRot() + i * 45) * Mth.DEG_TO_RAD);
                for (int y = 1; y >= -3; y--) {
                    Vec3 p = new Vec3(getX() + lado.x, Math.floor(getY()) + y, getZ() + lado.z);
                    AABB caja = e.getBoundingBox().move(p.subtract(e.position()));
                    if (level().noCollision(e, caja) && !level().noCollision(e, caja.move(0, -0.6, 0)))
                        return p;
                }
            }
        return new Vec3(getX(), getY() + getBbHeight() + 0.1, getZ());
    }

    @Override
    public boolean dismountsUnderwater() {
        return false;
    }

    // ------------------------------------------------------------------ red y guardado

    /** Subiendo, cada juego lo calcula solo. */
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int pasos) {
        if (estado() == SUBIENDO)
            return;
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        pasosLerp = Math.max(1, pasos);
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
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 320 * 320;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(3, 12, 3);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(ESTADO, Mth.clamp(tag.getInt("Estado"), TIERRA, BAJANDO));
        setGasolina(tag.getInt("Gasolina"));
        ticks = tag.getInt("Ticks");
        desde = tag.contains("Desde") ? tag.getDouble("Desde") : getY();
        base = tag.contains("Base") ? BlockPos.of(tag.getLong("Base")) : null;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Estado", estado());
        tag.putInt("Gasolina", getGasolina());
        tag.putInt("Ticks", ticks);
        tag.putDouble("Desde", desde);
        if (base != null)
            tag.putLong("Base", base.asLong());
    }

    /** El centro de la plataforma que tiene ese bloque (el centro o uno de los de alrededor), o null. */
    @Nullable
    public static BlockPos plataforma(Level level, BlockPos p) {
        if (level.getBlockEntity(p) instanceof PlataformaBlockEntity)
            return p;
        if (level.getBlockState(p).is(VoltajeBlocks.SUELO_PLATAFORMA.get()))
            for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, 0, -1), p.offset(1, 0, 1)))
                if (level.getBlockEntity(q) instanceof PlataformaBlockEntity)
                    return q.immutable();
        return null;
    }
}
