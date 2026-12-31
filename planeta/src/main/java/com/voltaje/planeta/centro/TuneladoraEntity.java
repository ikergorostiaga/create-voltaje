package com.voltaje.planeta.centro;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.planeta.LogrosPlaneta;
import com.voltaje.planeta.PlanetaBlocks;
import com.voltaje.planeta.PlanetaItems;
import com.voltaje.planeta.PlanetaRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * La Tuneladora: dos plazas y una broca que se come la roca de tres en tres bloques. Dentro de un túnel se agarra a las paredes y va hacia
 * donde mira el que conduce, también hacia abajo; al aire libre rueda y se cae como todo, pero abre un paracaídas. La lava no le hace nada.
 * Es lo único que atraviesa la piedra base: por abajo del mundo se llega al Centro de la Tierra, y por el techo de allí se vuelve.
 */
public class TuneladoraEntity extends Entity implements IEnergyStorage {

    public static final int CAPACIDAD = 2_000_000, HUECOS = 54;
    /** Lo más que se puede inclinar. */
    public static final float TOPE = 78;
    /** La altura del centro, que es alrededor de lo que gira, y lo que hay del asiento a los ojos del que va sentado. */
    public static final float CENTRO = 1.45f;
    private static final double OJOS = 1.02;
    private static final int ANDAR = 25, BLOQUE = 220;
    private static final double RUEDA = 0.26, TUNEL = 0.17, NADA = 0.13;

    private static final EntityDataAccessor<Integer> ENERGIA = SynchedEntityData.defineId(TuneladoraEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CARGA = SynchedEntityData.defineId(TuneladoraEntity.class, EntityDataSerializers.INT);
    /** Si la broca está mordiendo roca ahora mismo. */
    private static final EntityDataAccessor<Boolean> MUERDE = SynchedEntityData.defineId(TuneladoraEntity.class, EntityDataSerializers.BOOLEAN);
    /** Si el que conduce aprieta hacia delante. */
    private static final EntityDataAccessor<Boolean> GAS = SynchedEntityData.defineId(TuneladoraEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CARBONADO = SynchedEntityData.defineId(TuneladoraEntity.class, EntityDataSerializers.BOOLEAN);

    private final SimpleContainer bodega = new SimpleContainer(HUECOS);
    private double vx, vy, vz;
    private int pasosLerp = 0, quieta = 0;
    private double lerpX, lerpY, lerpZ, lerpYaw, lerpPitch;
    private double xAntes, yAntes, zAntes;
    /** Lo que le queda de fuerza a la broca en este tick: con lo que no gasta va juntando para lo más duro. */
    private float fuerza = 0;
    private int descansa = 0;
    private boolean viajando = false;

    // lo que se ve
    private double xVisto, yVisto, zVisto;
    public float broca, brocaAntes, cadena, cadenaAntes, tela, telaAntes;
    private float gira = 0, rapidez = 0;
    private boolean enEscena = false, telaEscena = false;

    public TuneladoraEntity(EntityType<? extends TuneladoraEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(ENERGIA, 0);
        b.define(CARGA, 0);
        b.define(MUERDE, false);
        b.define(GAS, false);
        b.define(CARBONADO, false);
    }

    // ------------------------------------------------------------------ batería, broca y bodega

    public int getEnergia() {
        return entityData.get(ENERGIA);
    }

    public void setEnergia(int fe) {
        entityData.set(ENERGIA, Mth.clamp(fe, 0, CAPACIDAD));
    }

    public int getCarga() {
        return entityData.get(CARGA);
    }

    public boolean muerde() {
        return entityData.get(MUERDE);
    }

    public boolean gas() {
        return entityData.get(GAS) && getEnergia() > 0;
    }

    /** Si lleva la broca de carbonado: abre cinco por cinco y va más deprisa. */
    public boolean carbonado() {
        return entityData.get(CARBONADO);
    }

    public void ponerCarbonado(boolean si) {
        entityData.set(CARBONADO, si);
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

    // ------------------------------------------------------------------ los de dentro

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().size() < 2;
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
        // los dos delante, uno al lado del otro. Al inclinarse, los ojos giran con la máquina alrededor de su centro
        double lado = getPassengers().indexOf(e) == 1 ? -0.42 : 0.42;
        Vec3 ojos = new Vec3(lado, 1.05, -0.2).xRot(-getXRot() * Mth.DEG_TO_RAD).yRot(-getYRot() * Mth.DEG_TO_RAD);
        return ojos.add(0, CENTRO - OJOS, 0);
    }

    @Override
    protected void positionRider(Entity e, MoveFunction poner) {
        super.positionRider(e, poner);
        if (e instanceof LivingEntity v)
            v.setYBodyRot(getYRot());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity v) {
        for (Vec3 d : new Vec3[] { new Vec3(2.1, 0.1, 0), new Vec3(-2.1, 0.1, 0), new Vec3(0, 0.1, -2.3), new Vec3(0, 0.1, 2.6), new Vec3(0, getBbHeight() + 0.05, 0) }) {
            Vec3 p = position().add(d.yRot(-getYRot() * Mth.DEG_TO_RAD));
            AABB b = v.getDimensions(v.getPose()).makeBoundingBox(p);
            if (level().noCollision(v, b) && !level().containsAnyLiquid(b))
                return p;
        }
        return position().add(0, 0.2, 0);
    }

    @Override
    protected void removePassenger(Entity e) {
        super.removePassenger(e);
        if (!level().isClientSide && getPassengers().isEmpty())
            entityData.set(GAS, false);
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        boolean cliente = level().isClientSide;
        ItemStack s = p.getItemInHand(mano);
        if (s.is(PlanetaItems.BROCA.get()) && !carbonado()) {
            if (!cliente) {
                ponerCarbonado(true);
                if (!p.isCreative())
                    s.shrink(1);
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.SMITHING_TABLE_USE, SoundSource.PLAYERS, 1, 0.8f);
                p.displayClientMessage(Component.literal("Broca de carbonado puesta: ahora abre túneles de cinco por cinco").withStyle(ChatFormatting.GREEN), true);
                if (p instanceof ServerPlayer j)
                    LogrosPlaneta.dar(j, "broca");
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (p.isSecondaryUseActive()) {
            if (!cliente)
                p.openMenu(new SimpleMenuProvider((id, inv, q) -> ChestMenu.sixRows(id, inv, bodega), Component.literal("Bodega de la tuneladora")));
            return InteractionResult.sidedSuccess(cliente);
        }
        if (!canAddPassenger(p) || hasPassenger(p))
            return InteractionResult.PASS;
        if (!cliente) {
            if (getPassengers().isEmpty())
                p.setYRot(getYRot());
            p.startRiding(this);
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.NEUTRAL, 0.7f, 0.9f);
            if (getEnergia() <= 0)
                p.displayClientMessage(Component.literal("Sin batería: acércala a un Poste de carga").withStyle(ChatFormatting.GOLD), true);
        }
        return InteractionResult.sidedSuccess(cliente);
    }

    @Override
    public boolean hurt(DamageSource source, float n) {
        if (isInvulnerableTo(source) || level().isClientSide || isRemoved())
            return false;
        if (source.getEntity() instanceof Player p && !isVehicle()) {
            ItemStack s = objeto();
            if (!p.getInventory().add(s))
                spawnAtLocation(s);
            discard();
        }
        return source.getEntity() instanceof Player;
    }

    /** Guardada, con todo lo que lleva. */
    private ItemStack objeto() {
        ItemStack s = PlanetaItems.TUNELADORA.asStack();
        ObjetoConEnergia.setEnergia(s, getEnergia());
        if (carbonado())
            s.set(PlanetaRegistro.CON_BROCA.get(), true);
        if (getCarga() > 0)
            s.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(cosas()));
        if (hasCustomName())
            s.set(DataComponents.CUSTOM_NAME, getCustomName());
        return s;
    }

    @Override
    public ItemStack getPickResult() {
        return PlanetaItems.TUNELADORA.asStack();
    }

    @Override
    public void remove(RemovalReason por) {
        if (!level().isClientSide && por == RemovalReason.KILLED)
            for (ItemStack s : List.copyOf(bodega.getItems()))
                if (!s.isEmpty())
                    spawnAtLocation(s);
        super.remove(por);
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    // ------------------------------------------------------------------ andar

    @Override
    public void tick() {
        super.tick();
        if (isControlledByLocalInstance()) {
            pasosLerp = 0;
            conducir();
        } else if (!level().isClientSide) {
            if (!isVehicle())
                andar(0, 0, 0, false);
        } else if (pasosLerp > 0)
            lerpPositionAndRotationStep(pasosLerp--, lerpX, lerpY, lerpZ, lerpYaw, lerpPitch);
        if (level() instanceof ServerLevel server)
            servidor(server);
        else
            ver();
    }

    /** Si tiene roca donde agarrarse: por los lados, por arriba o por delante. Entonces no se cae. */
    public boolean agarrada() {
        AABB b = getBoundingBox();
        return choca(b.inflate(0.45, -0.3, 0)) && choca(b.inflate(0, -0.3, 0.45)) || choca(b.move(0, 0.5, 0)) || Math.abs(getXRot()) > 12 && choca(b.inflate(0.45, -0.2, 0.45));
    }

    private boolean choca(AABB b) {
        return !level().noCollision(this, b);
    }

    public boolean enLava() {
        return level().getFluidState(BlockPos.containing(getX(), getY() + 0.9, getZ())).is(FluidTags.LAVA) || level().getFluidState(BlockPos.containing(getX(), getY() + 0.9, getZ())).is(FluidTags.WATER);
    }

    private void conducir() {
        LivingEntity piloto = getControllingPassenger();
        if (piloto == null)
            return;
        boolean anda = getEnergia() > 0, nada = enLava(), sujeta = agarrada();
        setYRot(getYRot() + Mth.clamp(Mth.wrapDegrees(piloto.getYRot() - getYRot()) * 0.16f, -4, 4) * (anda ? 1 : 0));
        // hacia arriba o hacia abajo solo puede ir si está dentro de la roca, nadando en la lava, o empezando a bajar
        float quiere = sujeta || nada || piloto.getXRot() > 8 && onGround() ? Mth.clamp(piloto.getXRot(), -TOPE, TOPE) : 0;
        if (Math.abs(quiere) < 8)
            quiere = 0;
        setXRot(getXRot() + Mth.clamp((quiere - getXRot()) * 0.14f, -2.6f, 2.6f));
        double z = anda ? piloto.zza < 0 ? piloto.zza * 0.6 : piloto.zza : 0;
        Vec3 d = Vec3.directionFromRotation(getXRot(), getYRot()).scale(z * (nada ? NADA : sujeta || getXRot() > 6 ? carbonado() ? RUEDA : TUNEL : RUEDA));
        andar(d.x, d.y, d.z, nada || sujeta || getXRot() > 6 && z > 0 && onGround());
    }

    /** firme: no pesa, porque está agarrada a la roca o flotando. */
    private void andar(double qx, double qy, double qz, boolean firme) {
        if (!firme && enLava()) {
            firme = true;
            qy = 0.05;
        }
        vx += (qx - vx) * 0.22;
        vz += (qz - vz) * 0.22;
        if (firme)
            vy += (qy - vy) * 0.3;
        else
            // al caer desde muy alto, el paracaídas
            vy = onGround() ? -0.08 : Math.max(tela > 0.3f || lejosDelSuelo() ? -0.30 : -1.2, vy - 0.05);
        if (Math.abs(vx) + Math.abs(vy) + Math.abs(vz) < 0.002)
            vx = vy = vz = 0;
        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision) {
            vx *= 0.4;
            vz *= 0.4;
        }
        if (verticalCollision)
            vy = 0;
    }

    /** Si hay más de siete bloques de aire debajo. */
    public boolean lejosDelSuelo() {
        return !onGround() && level().noCollision(this, getBoundingBox().expandTowards(0, -7, 0)) && !level().containsAnyLiquid(getBoundingBox().expandTowards(0, -7, 0));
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

    private void servidor(ServerLevel l) {
        double dx = getX() - xAntes, dy = getY() - yAntes, dz = getZ() - zAntes;
        xAntes = getX();
        yAntes = getY();
        zAntes = getZ();
        LivingEntity piloto = getControllingPassenger();
        if (piloto != null && tickCount % 2 == 0)
            entityData.set(GAS, piloto.zza > 0);
        if (isVehicle() && dx * dx + dy * dy + dz * dz > 0.0004)
            setEnergia(getEnergia() - ANDAR);
        boolean muerde = gas() && taladrar(l, piloto instanceof ServerPlayer p ? p : null) > 0;
        descansa = muerde ? 8 : Math.max(0, descansa - 1);
        if (muerde() != descansa > 0)
            entityData.set(MUERDE, descansa > 0);
        if (tickCount % 4 == 0 && isVehicle())
            aspirar(l);
        for (Entity e : getPassengers()) {
            e.clearFire();
            if (e instanceof LivingEntity v) {
                v.setAirSupply(v.getMaxAirSupply());
                // los faros
                if (tickCount % 40 == 0 && getEnergia() > 0)
                    v.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, false));
            }
        }
        if (tickCount % 20 == 0)
            contar();
        if (!viajando)
            mirarViaje(l);
    }

    /** Los bloques que tiene delante, hasta donde llega la punta. */
    private List<BlockPos> delante() {
        Vec3 d = Vec3.directionFromRotation(getXRot(), getYRot());
        AABB b = getBoundingBox().deflate(0.02);
        // si va llana, el suelo no lo toca
        b = new AABB(b.minX, b.minY + (getXRot() > 6 ? 0 : 0.12), b.minZ, b.maxX, b.maxY, b.maxZ);
        if (carbonado())
            b = new AABB(b.minX - 1, b.minY, b.minZ - 1, b.maxX + 1, b.maxY + 2, b.maxZ + 1);
        List<BlockPos> l = new ArrayList<>();
        for (int i = 1; i <= 3; i++)
            for (BlockPos p : BlockPos.betweenClosed(caja(b.move(d.scale(i * 0.55)), true), caja(b.move(d.scale(i * 0.55)), false)))
                if (!l.contains(p))
                    l.add(p.immutable());
        return l;
    }

    private static BlockPos caja(AABB b, boolean menor) {
        return menor ? BlockPos.containing(b.minX, b.minY, b.minZ) : BlockPos.containing(b.maxX, b.maxY, b.maxZ);
    }

    /** Un tick de broca. Dice cuántos bloques ha roto o está mordiendo. */
    public int taladrar(ServerLevel l, @Nullable ServerPlayer p) {
        float tope = carbonado() ? 9 : 2.8f;
        fuerza = Math.min(fuerza + tope, 60);
        int n = 0;
        ItemStack pico = new ItemStack(Items.NETHERITE_PICKAXE);
        for (BlockPos q : delante()) {
            BlockState st = l.getBlockState(q);
            if (st.isAir() || !st.getFluidState().isEmpty() && st.getCollisionShape(l, q).isEmpty())
                continue;
            boolean base = st.is(Blocks.BEDROCK) && Centro.sePasa(l, q);
            float dura = base ? 12 : st.getDestroySpeed(l, q);
            if (dura < 0 || dura > 55 || st.hasBlockEntity())
                continue;
            if (p != null && (!l.mayInteract(p, q) || NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(l, q, st, p)).isCanceled()))
                continue;
            n++;
            if (tickCount % 3 == 0 && random.nextInt(4) == 0)
                l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), q.getX() + 0.5, q.getY() + 0.5, q.getZ() + 0.5, 4, 0.4, 0.4, 0.4, 0.1);
            if (fuerza < Math.max(0.2f, dura))
                break;
            if (!gastar(BLOQUE))
                return 0;
            fuerza -= Math.max(0.2f, dura);
            if (!base)
                for (ItemStack s : Block.getDrops(st, l, q, null, p, pico))
                    guardar(l, s, q.getCenter());
            if (random.nextInt(4) == 0)
                l.levelEvent(2001, q, Block.getId(st));
            l.setBlock(q, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        return n;
    }

    /** Lo que sale va a la bodega. La piedra y la tierra, cuando ya no caben, se quedan por el camino. */
    private void guardar(ServerLevel l, ItemStack s, Vec3 donde) {
        ItemStack sobra = bodega.addItem(s);
        if (sobra.isEmpty() || sobra.is(net.neoforged.neoforge.common.Tags.Items.COBBLESTONES) || sobra.is(net.neoforged.neoforge.common.Tags.Items.STONES) || sobra.is(PlanetaBlocks.ROCA.asItem()))
            return;
        ItemEntity e = new ItemEntity(l, donde.x, donde.y, donde.z, sobra);
        e.setPickUpDelay(20);
        l.addFreshEntity(e);
        if (getFirstPassenger() instanceof Player p)
            p.displayClientMessage(Component.literal("La bodega está llena").withStyle(ChatFormatting.GOLD), true);
    }

    private void aspirar(ServerLevel l) {
        for (ItemEntity e : l.getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(1.5), e -> e.isAlive() && !e.hasPickUpDelay())) {
            ItemStack sobra = bodega.addItem(e.getItem());
            if (sobra.isEmpty())
                e.discard();
            else
                e.setItem(sobra);
        }
    }

    // ------------------------------------------------------------------ de un mundo al otro

    private void mirarViaje(ServerLevel l) {
        ResourceKey<Level> va;
        double y;
        if (l.dimension() == Level.OVERWORLD && getY() <= l.getMinBuildHeight() + 1.35) {
            va = Centro.MUNDO;
            y = Centro.LLEGADA;
        } else if (l.dimension() == Centro.MUNDO && getY() + getBbHeight() >= Centro.ALTO - 1.35) {
            va = Level.OVERWORLD;
            y = l.getServer().overworld().getMinBuildHeight() + 2.05;
        } else
            return;
        // una criatura sola no la conduce hasta allí
        if (!isVehicle())
            return;
        ServerLevel destino = l.getServer().getLevel(va);
        if (destino == null)
            return;
        BlockPos b = BlockPos.containing(getX(), y, getZ());
        destino.getChunk(b);
        Centro.hueco(destino, b, carbonado() ? 3 : 2, 4);
        viajando = true;
        List<Entity> van = List.copyOf(getPassengers());
        Entity nuevo = changeDimension(new DimensionTransition(destino, new Vec3(b.getX() + 0.5, y, b.getZ() + 0.5), Vec3.ZERO, getYRot(), getXRot(), DimensionTransition.DO_NOTHING));
        if (!(nuevo instanceof TuneladoraEntity t)) {
            viajando = false;
            for (Entity e : van)
                e.startRiding(this, true);
            return;
        }
        for (Entity e : t.getPassengers())
            if (e instanceof ServerPlayer p) {
                p.displayClientMessage(Component.literal(va == Centro.MUNDO ? "El Centro de la Tierra" : "De vuelta arriba").withStyle(ChatFormatting.GOLD), true);
                if (va == Centro.MUNDO)
                    LogrosPlaneta.dar(p, "centro");
            }
    }

    // ------------------------------------------------------------------ lo que se ve

    private void ver() {
        if (tickCount <= 1) {
            xVisto = getX();
            yVisto = getY();
            zVisto = getZ();
        }
        double dx = getX() - xVisto, dy = getY() - yVisto, dz = getZ() - zVisto;
        xVisto = getX();
        yVisto = getY();
        zVisto = getZ();
        brocaAntes = broca;
        cadenaAntes = cadena;
        telaAntes = tela;
        double v = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (v > 5)
            return;
        rapidez = (float) v;
        gira += ((gas() ? muerde() ? 26 : 38 : 0) - gira) * 0.09f;
        broca += gira;
        Vec3 d = Vec3.directionFromRotation(0, getYRot());
        cadena += (float) (dx * d.x + dz * d.z + dy * (getXRot() < 0 ? 1 : -1) * (Math.abs(getXRot()) > 6 ? 1 : 0));
        quieta = enEscena ? telaEscena ? 1 : 0 : dy < -0.2 && lejosDelSuelo() ? 12 : Math.max(0, quieta - 1);
        tela += ((quieta > 0 ? 1 : 0) - tela) * 0.16f;
        com.voltaje.planeta.client.TuneladoraCliente.efectos(this);
    }

    /** Lo deprisa que va, en bloques por tick. */
    public float rapidez() {
        return rapidez;
    }

    public float giraBroca() {
        return gira;
    }

    public boolean faros() {
        return isVehicle() && getEnergia() > 0;
    }

    /** Para las escenas de ayuda. */
    public void demo(boolean muerde, boolean tela) {
        enEscena = true;
        telaEscena = tela;
        entityData.set(GAS, muerde);
        entityData.set(MUERDE, muerde);
        setEnergia(CAPACIDAD);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(4, 8, 4);
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Energia", getEnergia());
        tag.putBoolean("Carbonado", carbonado());
        ContainerHelper.saveAllItems(tag, cosas(), registryAccess());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setEnergia(tag.getInt("Energia"));
        ponerCarbonado(tag.getBoolean("Carbonado"));
        NonNullList<ItemStack> l = NonNullList.withSize(HUECOS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, l, registryAccess());
        for (int i = 0; i < HUECOS; i++)
            bodega.setItem(i, l.get(i));
        contar();
    }
}
