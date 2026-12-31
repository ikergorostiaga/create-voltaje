package com.voltaje.cromo.ciudad;

import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoItems;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.LogrosCromo;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.Hueco;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.item.ImplanteItem;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Un vecino de la ciudad: el que pasea por la acera, el que vende detrás de un mostrador, el jefe que da trabajo o el cliente de un encargo. */
public class CiudadanoEntity extends AbstractVillager {

    public static final int PASEANTE = 0, FIDEOS = 1, ARMERIA = 2, ELECTRONICA = 3, TIENDA = 4, CONCESIONARIO = 5, EMPENOS = 6, RECREATIVOS = 7, RECEPCION = 8, JEFE_NEON = 9, JEFE_OXIDO = 10, CLIENTE = 11;
    /** Cuántas caras distintas hay por la calle. */
    public static final int CARAS = 12;
    private static final String[] PIELES = { "", "fideero", "armero", "tecnico", "tendera", "vendedor", "prestamista", "recreativos", "recepcion", "contacto_neon", "contacto_oxido", "" };
    private static final String[] NOMBRES = { "Vecino", "Fideero", "Armero", "Técnica", "Tendera", "Vendedor de aerocoches", "Prestamista", "Encargado de los recreativos", "Recepcionista", "Kira, de los Neones", "Tuerca, de los Oxidados", "Cliente" };
    private static final String[][] FRASES = {
            { "Llueve otra vez. Llueve siempre.", "¿Has visto el precio de los fideos?", "Mi vecino se ha cambiado los dos brazos. Los dos.", "No mires a los agentes a los ojos.", "Dicen que arriba del todo se ve el sol.",
                    "Tengo prisa.", "¿Tú eres de aquí? No tienes pinta.", "Se me ha olvidado el paraguas en la otra punta.", "El taxi me ha cobrado ocho créditos. ¡Ocho!", "Anoche hubo tiros en el Desguace." },
            { "Hoy el caldo ha salido bueno. Hoy sí." }, { "Aquí no se apunta a nadie. Todavía." }, { "Si pita, es que funciona." }, { "Abierto las veinticuatro horas. Yo también, por desgracia." }, { "Este acelera de cero a denuncia en tres segundos." },
            { "No pregunto de dónde sale. Tú tampoco." }, { "La máquina del fondo se traga las monedas." }, { "¿Tiene cita? ¿No? Pues ahí tiene la puerta." }, { "¿Buscas trabajo? Los Neones pagan bien." }, { "Los Oxidados siempre tienen algo que mover." }, { "¿Eres tú el que tenía que venir?" } };

    private static final EntityDataAccessor<Integer> OFICIO = SynchedEntityData.defineId(CiudadanoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CARA = SynchedEntityData.defineId(CiudadanoEntity.class, EntityDataSerializers.INT);
    /** Los ticks de susto que le quedan. */
    private int susto = 0;
    @Nullable
    private UUID sigue;
    @Nullable
    private BlockPos casa;
    private long repuesto = 0;
    private int hablado = 0;
    /** La última esquina a la que ha ido, para no dar la vuelta. */
    @Nullable
    private BlockPos rumbo;
    private int giro = 1;
    /** El cliente que ya ha acabado: se va como uno más, aunque lo hubieran puesto para quedarse. */
    private boolean libre = false;

    public CiudadanoEntity(EntityType<? extends CiudadanoEntity> type, Level level) {
        super(type, level);
        giro = random.nextBoolean() ? 1 : -1;
        if (!level.isClientSide)
            entityData.set(CARA, random.nextInt(CARAS));
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.36).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.STEP_HEIGHT, 1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(OFICIO, 0);
        b.define(CARA, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        goalSelector.addGoal(1, new Huir());
        goalSelector.addGoal(2, new Seguir());
        goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 0.7) {
            @Override
            public boolean canUse() {
                return quieto() && super.canUse();
            }
        });
        goalSelector.addGoal(5, new Pasear());
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6, 0.01f));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    public int oficio() {
        return entityData.get(OFICIO);
    }

    public CiudadanoEntity de(int oficio) {
        entityData.set(OFICIO, Mth.clamp(oficio, 0, CLIENTE));
        return this;
    }

    /** El nombre de su textura. */
    public String piel() {
        String s = PIELES[oficio()];
        return s.isEmpty() ? "ciudadano_" + entityData.get(CARA) : s;
    }

    public int cara() {
        return entityData.get(CARA);
    }

    /** Los que tienen su sitio y no salen de él. */
    private boolean quieto() {
        return !libre && sigue == null && (oficio() != PASEANTE || isPersistenceRequired());
    }

    private boolean vende() {
        int o = oficio();
        return o >= FIDEOS && o <= RECREATIVOS;
    }

    @Override
    protected Component getTypeName() {
        return Component.literal(NOMBRES[oficio()]);
    }

    /** Se lo dice a uno. */
    public void decir(Player p, String texto) {
        p.displayClientMessage(Component.literal("«" + texto + "»"), true);
        playSound(random.nextBoolean() ? SoundEvents.WANDERING_TRADER_YES : SoundEvents.WANDERING_TRADER_AMBIENT, 0.6f, 0.9f + random.nextFloat() * 0.3f);
    }

    public void seguir(@Nullable Player p) {
        sigue = p == null ? null : p.getUUID();
        if (p != null)
            casa = null;
    }

    /** Ha acabado: vuelve a ser uno más de los que pasean. */
    public void irse() {
        libre = true;
        entityData.set(OFICIO, PASEANTE);
        casa = null;
        clearRestriction();
    }

    public void asustar(int ticks) {
        if (sigue == null)
            susto = Math.max(susto, ticks);
    }

    // ------------------------------------------------------------------ hablar y comprar

    @Override
    public InteractionResult mobInteract(Player p, InteractionHand mano) {
        if (!isAlive() || isTrading() || mano != InteractionHand.MAIN_HAND)
            return InteractionResult.PASS;
        int o = oficio();
        if (o == JEFE_NEON || o == JEFE_OXIDO) {
            if (level().isClientSide)
                com.voltaje.cromo.client.ciudad.PantallaTelefono.abrir(o - JEFE_NEON);
            else
                decir(p, FRASES[o][0]);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (level().isClientSide)
            return InteractionResult.SUCCESS;
        if (p instanceof ServerPlayer sp && Encargos.hablar(sp, this))
            return InteractionResult.CONSUME;
        if (susto > 0) {
            decir(p, "¡No me hagas nada!");
            return InteractionResult.CONSUME;
        }
        if (vende() && !getOffers().isEmpty()) {
            decir(p, FRASES[o][0]);
            setTradingPlayer(p);
            openTradingScreen(p, getDisplayName(), 1);
            return InteractionResult.CONSUME;
        }
        decir(p, FRASES[o][random.nextInt(FRASES[o].length)]);
        getNavigation().stop();
        getLookControl().setLookAt(p);
        return InteractionResult.CONSUME;
    }

    private void vende(ItemStack s, int creditos, int usos) {
        getOffers().add(new MerchantOffer(new ItemCost(CiudadItems.CREDITO.get(), Math.min(64, creditos)), creditos > 64 ? Optional.of(new ItemCost(CiudadItems.CREDITO.get(), Math.min(64, creditos - 64))) : Optional.empty(), s, usos, 3, 0));
    }

    private void compra(ItemLike que, int n, int creditos, int usos) {
        getOffers().add(new MerchantOffer(new ItemCost(que, n), CiudadItems.CREDITO.asStack(creditos), usos, 3, 0));
    }

    @Override
    protected void updateTrades() {
        switch (oficio()) {
            case FIDEOS -> {
                vende(CiudadItems.FIDEOS.asStack(), 3, 16);
                vende(new ItemStack(Items.RABBIT_STEW), 4, 8);
                vende(CiudadItems.REFRESCO.asStack(), 1, 24);
                vende(new ItemStack(Items.GOLDEN_CARROT, 4), 6, 8);
                compra(Items.DRIED_KELP, 32, 2, 8);
            }
            case ARMERIA -> {
                vende(CromoItems.pistolaLlena(), 48, 2);
                vende(CromoItems.KATANA.asStack(), 44, 2);
                vende(CromoItems.INHIBIDOR.asStack(2), 14, 8);
                vende(new ItemStack(Items.ARROW, 32), 5, 12);
                vende(new ItemStack(Items.GOLDEN_APPLE), 14, 4);
                compra(CromoItems.PLACA_CROMO.get(), 2, 10, 12);
            }
            case ELECTRONICA -> {
                vende(CiudadItems.TELEFONO.asStack(), 12, 4);
                vende(CromoItems.CHIP_NEURAL.asStack(), 18, 6);
                vende(CromoItems.FIRMWARE_RARO.asStack(), 90, 2);
                vende(CromoItems.inyectorLleno(), 46, 2);
                for (CiudadBlocks.Neon n : new CiudadBlocks.Neon[] { CiudadBlocks.Neon.CIAN, CiudadBlocks.Neon.ROSA, CiudadBlocks.Neon.MORADO })
                    vende(CiudadBlocks.LUZ.get(n).asStack(16), 5, 12);
                vende(CiudadBlocks.ANUNCIO.asStack(), 16, 4);
                compra(Items.REDSTONE, 32, 4, 12);
            }
            case TIENDA -> {
                vende(CiudadItems.REFRESCO.asStack(3), 2, 24);
                vende(CiudadItems.PARAGUAS.asStack(), 9, 4);
                vende(new ItemStack(Items.COOKED_CHICKEN, 6), 5, 12);
                vende(new ItemStack(Items.MILK_BUCKET), 4, 6);
                vende(new ItemStack(Items.EXPERIENCE_BOTTLE, 4), 10, 8);
                vende(new ItemStack(Items.TORCH, 32), 3, 12);
            }
            case CONCESIONARIO -> {
                vende(CiudadItems.coche(AerococheEntity.BERLINA, color(), AerococheEntity.CAPACIDAD), 90, 1);
                vende(CiudadItems.coche(AerococheEntity.FURGON, color(), AerococheEntity.CAPACIDAD), 100, 1);
                vende(CiudadItems.coche(AerococheEntity.DEPORTIVO, color(), AerococheEntity.CAPACIDAD), 128, 1);
                vende(CromoItems.motoLlena(), 84, 2);
            }
            case EMPENOS -> {
                compra(CiudadItems.CHIP_DATOS.get(), 1, 22, 16);
                compra(Items.DIAMOND, 1, 14, 16);
                compra(Items.GOLD_INGOT, 4, 6, 16);
                compra(Items.NETHERITE_SCRAP, 1, 40, 8);
                compra(CromoItems.CHASIS.get(), 1, 10, 12);
                Implante i = Implante.values()[random.nextInt(Implante.values().length)];
                vende(ImplanteItem.con(i, Calidad.RARO), 100, 1);
                vende(new ItemStack(Items.SPYGLASS), 6, 4);
            }
            case RECREATIVOS -> {
                vende(CiudadItems.REFRESCO.asStack(), 1, 24);
                vende(new ItemStack(Items.FIREWORK_ROCKET, 8), 4, 12);
                vende(new ItemStack(Items.MUSIC_DISC_OTHERSIDE), 40, 1);
            }
            default -> {
            }
        }
    }

    private DyeColor color() {
        return new DyeColor[] { DyeColor.WHITE, DyeColor.RED, DyeColor.CYAN, DyeColor.MAGENTA, DyeColor.YELLOW, DyeColor.BLACK, DyeColor.LIME, DyeColor.BLUE }[random.nextInt(8)];
    }

    @Override
    protected void rewardTradeXp(MerchantOffer oferta) {
        if (oferta.getResult().is(CiudadItems.AEROCOCHE.get()) && getTradingPlayer() instanceof ServerPlayer p)
            LogrosCromo.dar(p, "aerocoche");
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    // ------------------------------------------------------------------ cada tick

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (hablado == 0) {
            hablado = 1;
            vestir();
        }
        if (susto > 0)
            susto--;
        if (quieto()) {
            if (casa == null)
                casa = blockPosition();
            restrictTo(casa, oficio() == CLIENTE ? 1 : 2);
            long ahora = level().getGameTime();
            if (offers != null && !isTrading() && ahora >= repuesto) {
                offers = null;
                repuesto = ahora + 24_000;
            }
        }
        // los que solo pasean desaparecen lejos de la gente
        if (tickCount % 40 == 0 && (libre || !isPersistenceRequired()) && !isPassenger() && level().getNearestPlayer(this, 84) == null)
            discard();
    }

    /** Lo que lleva encima cada uno: un paraguas, unos fideos, el teléfono... y algo de cromo. */
    private void vestir() {
        if (oficio() == PASEANTE && getMainHandItem().isEmpty()) {
            float r = random.nextFloat();
            if (r < 0.3f)
                setItemSlot(EquipmentSlot.MAINHAND, CiudadItems.PARAGUAS.asStack());
            else if (r < 0.42f)
                setItemSlot(EquipmentSlot.MAINHAND, CiudadItems.TELEFONO.asStack());
            else if (r < 0.52f)
                setItemSlot(EquipmentSlot.MAINHAND, CiudadItems.REFRESCO.asStack());
            else if (r < 0.58f)
                setItemSlot(EquipmentSlot.MAINHAND, CiudadItems.FIDEOS.asStack());
        }
        setDropChance(EquipmentSlot.MAINHAND, 0.1f);
        if (random.nextInt(3) != 0)
            return;
        Cuerpo c = Cuerpo.de(this);
        switch (random.nextInt(4)) {
            case 0 -> c.poner(Hueco.OJO_DERECHO, new Cuerpo.Puesto(Implante.OJO_NOCTURNO, Calidad.COMUN));
            case 1 -> c.poner(Hueco.PIERNAS, new Cuerpo.Puesto(Implante.PIERNAS_RESORTE, Calidad.COMUN));
            case 2 -> c.poner(Hueco.BRAZOS, new Cuerpo.Puesto(Implante.BRAZOS_GORILA, Calidad.COMUN));
            default -> c.poner(Hueco.PIEL_DENTRO, new Cuerpo.Puesto(Implante.PIEL_BLINDADA, Calidad.COMUN));
        }
        c.avisar();
    }

    @Override
    public boolean hurt(DamageSource por, float n) {
        boolean si = super.hurt(por, n);
        if (si && level() instanceof ServerLevel server && por.getEntity() instanceof LivingEntity malo && malo != this) {
            asustar(200);
            // los de alrededor salen corriendo
            for (CiudadanoEntity c : server.getEntitiesOfClass(CiudadanoEntity.class, getBoundingBox().inflate(16)))
                c.asustar(120 + random.nextInt(60));
            if (malo instanceof ServerPlayer p && Ciudad.es(level()) && Ficha.de(p).buscado == 0)
                Busqueda.delito(p, 1, "Agresión");
        }
        return si;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel server, DamageSource por, boolean porJugador) {
        super.dropCustomDeathLoot(server, por, porJugador);
        if (porJugador)
            spawnAtLocation(CiudadItems.CREDITO.asStack(1 + random.nextInt(5)));
    }

    /** Corre lejos de lo que lo ha asustado. */
    private class Huir extends Goal {
        Huir() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return susto > 0 && !isPassenger();
        }

        @Override
        public boolean canContinueToUse() {
            return susto > 0;
        }

        @Override
        public void tick() {
            if (!getNavigation().isDone())
                return;
            LivingEntity malo = getLastHurtByMob() != null ? getLastHurtByMob() : level().getNearestPlayer(CiudadanoEntity.this, 24);
            Vec3 v = malo == null ? DefaultRandomPos.getPos(CiudadanoEntity.this, 14, 3) : DefaultRandomPos.getPosAway(CiudadanoEntity.this, 16, 3, malo.position());
            if (v != null)
                getNavigation().moveTo(v.x, v.y, v.z, 1.35);
        }
    }

    /** El cliente de una escolta va detrás de quien lo lleva, y se sube a su coche si hay sitio. */
    private class Seguir extends Goal {
        Seguir() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Nullable
        private Player quien() {
            return sigue == null ? null : level().getPlayerByUUID(sigue);
        }

        @Override
        public boolean canUse() {
            return quien() != null;
        }

        @Override
        public void tick() {
            Player p = quien();
            if (p == null)
                return;
            getLookControl().setLookAt(p);
            Entity v = p.getVehicle();
            if (isPassenger()) {
                if (getVehicle() != v)
                    stopRiding();
                return;
            }
            double d = distanceToSqr(p);
            if (v instanceof AerococheEntity && d < 36 && startRiding(v))
                return;
            if (d > 9 && tickCount % 8 == 0)
                getNavigation().moveTo(p, d > 100 ? 1.5 : 1.15);
            else if (d < 6)
                getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
    }

    /** Da la vuelta a la manzana por la acera, y a veces cruza por el paso de cebra. */
    private class Pasear extends Goal {
        private int parado = 0, falla = 0;

        Pasear() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return !quieto() && !isPassenger() && susto == 0 && Ciudad.es(level());
        }

        @Override
        public void stop() {
            getNavigation().stop();
            rumbo = null;
        }

        @Override
        public void tick() {
            if (parado > 0) {
                parado--;
                return;
            }
            if (rumbo != null && blockPosition().distManhattan(rumbo) > 2 && !getNavigation().isDone() && falla < 600) {
                falla++;
                // de vez en cuando se para a mirar un anuncio
                if (random.nextInt(900) == 0) {
                    parado = 40 + random.nextInt(80);
                    getNavigation().stop();
                }
                return;
            }
            falla = 0;
            rumbo = siguiente();
            if (!getNavigation().moveTo(rumbo.getX() + 0.5, rumbo.getY(), rumbo.getZ() + 0.5, 0.72 + (getId() % 5) * 0.05)) {
                parado = 30;
                giro = -giro;
            }
        }
    }

    /** Las esquinas de la acera que rodea cada solar: por el oeste y el norte es de su manzana, y por el este y el sur, de las siguientes. */
    private BlockPos siguiente() {
        int m = Plano.MANZANA;
        int i = Mth.floor((getX() - 12) / m), j = Mth.floor((getZ() - 12) / m);
        BlockPos[] e = { new BlockPos(i * m + 12, Ciudad.CALLE, j * m + 12), new BlockPos(i * m + m + 1, Ciudad.CALLE, j * m + 12), new BlockPos(i * m + m + 1, Ciudad.CALLE, j * m + m + 1), new BlockPos(i * m + 12, Ciudad.CALLE, j * m + m + 1) };
        int cual = 0;
        for (int k = 1; k < 4; k++)
            if (blockPosition().distManhattan(e[k]) < blockPosition().distManhattan(e[cual]))
                cual = k;
        // recién llegado a una esquina, a veces cruza
        if (rumbo != null && blockPosition().distManhattan(e[cual]) < 4 && random.nextInt(4) == 0) {
            boolean aLoAncho = random.nextBoolean();
            int dx = aLoAncho ? (cual == 0 || cual == 3 ? -11 : 11) : 0, dz = aLoAncho ? 0 : cual < 2 ? -11 : 11;
            return e[cual].offset(dx, 0, dz);
        }
        // si está a mitad de una acera, a la esquina que le toca por su sentido
        BlockPos a = e[Math.floorMod(cual + giro, 4)];
        if (rumbo == null && blockPosition().distManhattan(e[cual]) > 4 && random.nextBoolean())
            a = e[cual];
        return a;
    }

    // ------------------------------------------------------------------ lo de siempre

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("Oficio", oficio());
        t.putInt("Cara", entityData.get(CARA));
        t.putInt("Hablado", hablado);
        t.putBoolean("Libre", libre);
        t.putLong("Repuesto", repuesto);
        if (sigue != null)
            t.putUUID("Sigue", sigue);
        if (casa != null)
            t.putLong("Casa", casa.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        de(t.getInt("Oficio"));
        if (t.contains("Cara"))
            entityData.set(CARA, Mth.clamp(t.getInt("Cara"), 0, CARAS - 1));
        hablado = t.getInt("Hablado");
        libre = t.getBoolean("Libre");
        repuesto = t.getLong("Repuesto");
        sigue = t.hasUUID("Sigue") ? t.getUUID("Sigue") : null;
        casa = t.contains("Casa") ? BlockPos.of(t.getLong("Casa")) : null;
    }

    @Override
    @Nullable
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otro) {
        return null;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource por) {
        return SoundEvents.PLAYER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return CromoRegistro.SON_CAJERO.get();
    }

    @Override
    protected SoundEvent getTradeUpdatedSound(boolean si) {
        return si ? SoundEvents.WANDERING_TRADER_YES : SoundEvents.WANDERING_TRADER_NO;
    }
}
