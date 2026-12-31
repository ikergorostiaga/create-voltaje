package com.voltaje.cocina.sala;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cocina.CocinaRegistro;
import com.voltaje.cocina.LogrosCocina;
import com.voltaje.cocina.CocinaItems;
import com.voltaje.cocina.carta.Plato;
import com.voltaje.cocina.carta.PlatoItem;
import com.voltaje.cocina.fogon.Manos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/** Un cliente: entra, se sienta, pide algo de la carta, espera lo que aguanta, come, paga y se marcha. */
public class ClienteEntity extends PathfinderMob {

    /** Las pieles de los clientes; la última es la del crítico. */
    public static final int CARAS = 12, CRITICO = 12;
    private static final int LLEGA = 0, PIENSA = 1, ESPERA = 2, COME = 3, SE_VA = 4;
    /** El bocadillo que lleva encima de la cabeza (PIDE enseña el plato). */
    public static final int NADA = 0, PENSANDO = 1, PIDE = 2, CONTENTO = 3, ENCANTADO = 4, ENFADADO = 5;
    private static final int COMER = 170;

    private static final EntityDataAccessor<Integer> CARA = SynchedEntityData.defineId(ClienteEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GLOBO = SynchedEntityData.defineId(ClienteEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PEDIDO = SynchedEntityData.defineId(ClienteEntity.class, EntityDataSerializers.INT);
    /** Lo que le queda de paciencia, de 0 a 100. */
    private static final EntityDataAccessor<Integer> PACIENCIA = SynchedEntityData.defineId(ClienteEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> COMIENDO = SynchedEntityData.defineId(ClienteEntity.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private BlockPos caja, silla, mesa;
    private int hace = LLEGA, tiempo = 0, aguanta = 2400, espera = 0;
    private int estrellas = 0;
    @Nullable
    private ServerPlayer quien;

    public ClienteEntity(EntityType<? extends ClienteEntity> t, Level l) {
        super(t, l);
        setPathfindingMalus(PathType.DANGER_OTHER, 8);
        setPersistenceRequired();
        if (!l.isClientSide)
            entityData.set(CARA, random.nextInt(CARAS));
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.32).add(Attributes.FOLLOW_RANGE, 64).add(Attributes.STEP_HEIGHT, 1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(CARA, 0);
        b.define(GLOBO, 0);
        b.define(PEDIDO, 0);
        b.define(PACIENCIA, 100);
        b.define(COMIENDO, false);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6, 0.02f));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    // ------------------------------------------------------------------ lo que se ve

    public int cara() {
        return entityData.get(CARA);
    }

    public void cara(int c) {
        entityData.set(CARA, c);
    }

    public boolean critico() {
        return cara() == CRITICO;
    }

    public int globo() {
        return entityData.get(GLOBO);
    }

    public Plato pedido() {
        return Plato.num(entityData.get(PEDIDO));
    }

    public float paciencia() {
        return entityData.get(PACIENCIA) / 100f;
    }

    public boolean comiendo() {
        return entityData.get(COMIENDO);
    }

    @Nullable
    public BlockPos silla() {
        return silla;
    }

    @Nullable
    public BlockPos mesa() {
        return mesa;
    }

    public boolean de(BlockPos c) {
        return c.equals(caja);
    }

    public boolean esperando() {
        return hace == ESPERA;
    }

    public boolean yendose() {
        return hace == SE_VA;
    }

    /** Para las escenas de ayuda y las fotos: sentado y con su pedido. */
    public void posar(int cara, int globo, Plato p, int paciencia, boolean come) {
        cara(cara);
        entityData.set(GLOBO, globo);
        entityData.set(PEDIDO, p.ordinal());
        entityData.set(PACIENCIA, paciencia);
        entityData.set(COMIENDO, come);
    }

    // ------------------------------------------------------------------ la comida

    public void entra(BlockPos caja, BlockPos silla, BlockPos mesa) {
        this.caja = caja;
        this.silla = silla;
        this.mesa = mesa;
    }

    @Nullable
    private CajaBlockEntity caja() {
        return caja != null && level().isLoaded(caja) && level().getBlockEntity(caja) instanceof CajaBlockEntity c ? c : null;
    }

    @Nullable
    private MesaBlockEntity laMesa() {
        return mesa != null && level().getBlockEntity(mesa) instanceof MesaBlockEntity m ? m : null;
    }

    private int lado() {
        return MesaBlockEntity.lado(mesa, silla);
    }

    private void pasar(int que) {
        hace = que;
        tiempo = 0;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        tiempo++;
        CajaBlockEntity c = caja();
        if (hace != SE_VA && (c == null || silla == null || laMesa() == null || !(level().getBlockState(silla).getBlock() instanceof SillaBlock))) {
            irse(NADA);
            return;
        }
        switch (hace) {
            case LLEGA -> {
                if (tiempo > 1200 || !c.abierta() && tiempo > 100) {
                    irse(ENFADADO);
                    return;
                }
                if (andar(Vec3.atBottomCenterOf(silla), 1.7)) {
                    if (!SillaBlock.sentar(level(), silla, this)) {
                        // se la han quitado: que la caja le busque otra
                        if (tiempo % 40 == 0 && !c.recolocar(this))
                            irse(ENFADADO);
                        return;
                    }
                    entityData.set(GLOBO, PENSANDO);
                    pasar(PIENSA);
                }
            }
            case PIENSA -> {
                if (tiempo < 50)
                    return;
                Plato p = c.elegir(random, critico());
                if (p == null) {
                    c.opinar(1, "«¡No hay nada en la carta!»");
                    irse(ENFADADO);
                    return;
                }
                entityData.set(PEDIDO, p.ordinal());
                entityData.set(GLOBO, PIDE);
                aguanta = Math.round((1800 + p.lleva.size() * 260 + p.tarda) * c.calma() * (critico() ? 1.25f : 1));
                espera = 0;
                playSound(CocinaRegistro.SON_PEDIDO.get(), 0.9f, critico() ? 0.8f : 1.1f);
                pasar(ESPERA);
            }
            case ESPERA -> {
                if (!isPassenger() && tiempo % 20 == 0)
                    SillaBlock.sentar(level(), silla, this);
                // con el restaurante sin luz nadie pierde la paciencia más deprisa, pero tampoco se queda para siempre
                espera++;
                int q = Mth.clamp(100 - espera * 100 / aguanta, 0, 100);
                if (q != entityData.get(PACIENCIA))
                    entityData.set(PACIENCIA, q);
                if (q == 25 && espera % 40 == 0)
                    playSound(SoundEvents.VILLAGER_NO, 0.6f, 1);
                if (q <= 0) {
                    c.plantado(this);
                    irse(ENFADADO);
                }
            }
            case COME -> {
                if (tiempo % 5 == 0 && tiempo < COMER - 20) {
                    ItemStack s = laMesa().platos[lado()];
                    if (!s.isEmpty() && level() instanceof ServerLevel l)
                        l.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, s), getX() + getLookAngle().x * 0.35, getEyeY() - 0.2, getZ() + getLookAngle().z * 0.35, 3, 0.06, 0.04, 0.06, 0.03);
                    if (tiempo % 10 == 0)
                        playSound(SoundEvents.GENERIC_EAT, 0.5f, 0.9f + random.nextFloat() * 0.3f);
                }
                if (tiempo >= COMER)
                    acabar(c);
            }
            case SE_VA -> {
                if (tiempo == 60)
                    entityData.set(GLOBO, NADA);
                if (tiempo % 40 == 1 && !isPassenger()) {
                    Vec3 d = position().subtract(caja == null ? position().add(1, 0, 0) : caja.getCenter()).multiply(1, 0, 1).normalize().scale(16);
                    Vec3 v = salida == null ? position().add(d) : salida;
                    getNavigation().moveTo(v.x, v.y, v.z, 1);
                }
                if (tiempo > 400 || tiempo > 60 && salida != null && distanceToSqr(salida) < 9 || tiempo > 160 && level().getNearestPlayer(this, 14) == null)
                    esfumarse();
            }
            default -> {
            }
        }
    }

    /** Por donde entró, que es por donde sale. */
    @Nullable
    private Vec3 salida;

    public void salida(Vec3 v) {
        salida = v;
    }

    /** ¿Es lo que ha pedido? */
    public boolean quiere(ItemStack s) {
        return hace == ESPERA && s.getItem() instanceof PlatoItem p && p.plato == pedido();
    }

    /** Le ponen el plato en la mesa. */
    public void servir(ItemStack plato, @Nullable Player p) {
        MesaBlockEntity m = laMesa();
        if (m == null)
            return;
        estrellas = PlatoItem.estrellas(plato);
        if (!m.libre(lado()) && p != null)
            Manos.dar(p, new ItemStack(CocinaItems.PLATO.get()));
        m.poner(lado(), plato);
        quien = p instanceof ServerPlayer s ? s : null;
        entityData.set(GLOBO, NADA);
        entityData.set(COMIENDO, true);
        playSound(CocinaRegistro.SON_PLATO.get(), 0.9f, 1);
        if (quien != null)
            LogrosCocina.dar(quien, "cliente");
        pasar(COME);
    }

    private void acabar(CajaBlockEntity c) {
        MesaBlockEntity m = laMesa();
        entityData.set(COMIENDO, false);
        if (m != null)
            m.poner(lado(), new ItemStack(CocinaItems.PLATO.get()));
        c.pagar(this, pedido(), estrellas, paciencia(), quien);
        irse(estrellas >= 3 || estrellas == 2 && paciencia() > 0.5f ? ENCANTADO : CONTENTO);
    }

    private void irse(int globo) {
        entityData.set(GLOBO, globo);
        entityData.set(COMIENDO, false);
        stopRiding();
        pasar(SE_VA);
    }

    private void esfumarse() {
        if (level() instanceof ServerLevel l && level().getNearestPlayer(this, 30) != null)
            l.sendParticles(ParticleTypes.POOF, getX(), getY(0.5), getZ(), 10, 0.3, 0.5, 0.3, 0.02);
        discard();
    }

    private boolean andar(Vec3 a, double cerca) {
        if (distanceToSqr(a) < cerca * cerca) {
            getNavigation().stop();
            return true;
        }
        if (tiempo % 20 == 1 || getNavigation().isDone() && tiempo % 5 == 0)
            getNavigation().moveTo(a.x, a.y, a.z, 1);
        // si no encuentra por dónde, no se queda ahí para siempre
        if (tiempo > 400 && getNavigation().isDone())
            teleportTo(a.x, a.y + 0.6, a.z);
        return false;
    }

    // ------------------------------------------------------------------ lo demás

    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand mano) {
        if (mano != InteractionHand.MAIN_HAND)
            return InteractionResult.PASS;
        if (level().isClientSide)
            return InteractionResult.SUCCESS;
        ItemStack s = p.getItemInHand(mano);
        if (quiere(s))
            servir(Manos.uno(p, s), p);
        else if (hace == ESPERA)
            Manos.di(p, "«" + (critico() ? "Soy crítico gastronómico. Tráigame " : "Yo quería ") + pedido().nombre.toLowerCase(java.util.Locale.ROOT) + "»", ChatFormatting.WHITE);
        else
            Manos.di(p, hace == COME ? "«Mmm...»" : hace == PIENSA ? "«Déjame pensar...»" : hace == LLEGA ? "«¡Qué hambre traigo!»" : "«¡Hasta otra!»", ChatFormatting.WHITE);
        return InteractionResult.CONSUME;
    }

    @Override
    protected Component getTypeName() {
        return Component.literal(critico() ? "Crítico gastronómico" : "Cliente");
    }

    @Override
    public boolean hurt(DamageSource d, float n) {
        boolean si = super.hurt(d, n);
        if (si && isAlive() && hace != SE_VA && d.getEntity() instanceof Player) {
            CajaBlockEntity c = caja();
            if (c != null)
                c.opinar(0, "«¡Aquí pegan a los clientes!»");
            irse(ENFADADO);
        }
        return si;
    }

    @Override
    @Nullable
    protected SoundEvent getHurtSound(DamageSource d) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    @Nullable
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }
}
