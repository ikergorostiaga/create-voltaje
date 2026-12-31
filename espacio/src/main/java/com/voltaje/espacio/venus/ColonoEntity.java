package com.voltaje.espacio.venus;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.cohete.Logro;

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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

/** La gente de las ciudades flotantes. Cada uno tiene su oficio y vende lo suyo a cambio de cristales de bismuto. */
public class ColonoEntity extends AbstractVillager {

    public static final String[] OFICIOS = { "Botánica", "Ingeniero", "Química", "Piloto", "Mercader" };
    private static final String[] NOMBRES = { "Alba", "Bruno", "Carla", "Darío", "Elsa", "Fabio", "Greta", "Hugo", "Irene", "Joel", "Kira", "Leo", "Marta", "Nico", "Olga", "Pau", "Rita", "Saúl", "Tania", "Unai" };
    private static final EntityDataAccessor<Integer> OFICIO = SynchedEntityData.defineId(ColonoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> NOMBRE = SynchedEntityData.defineId(ColonoEntity.class, EntityDataSerializers.INT);

    private long repuesto = 0;

    public ColonoEntity(EntityType<? extends ColonoEntity> type, Level level) {
        super(type, level);
        if (getNavigation() instanceof GroundPathNavigation g)
            g.setCanOpenDoors(true);
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 24).add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 0.75));
        goalSelector.addGoal(3, new OpenDoorGoal(this, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.45));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(OFICIO, 0);
        b.define(NOMBRE, 0);
    }

    public int oficio() {
        return Math.floorMod(entityData.get(OFICIO), OFICIOS.length);
    }

    /** Cuál de las caras tiene. */
    public int cara() {
        return entityData.get(NOMBRE);
    }

    public void ser(int oficio) {
        entityData.set(OFICIO, Math.floorMod(oficio, OFICIOS.length));
        offers = null;
    }

    @Override
    public Component getName() {
        return hasCustomName() ? super.getName() : Component.literal(NOMBRES[Math.floorMod(cara(), NOMBRES.length)] + " · " + OFICIOS[oficio()]);
    }

    // ------------------------------------------------------------------ las tiendas

    private void vende(ItemLike que, int n, int precio) {
        offers.add(new MerchantOffer(new ItemCost(EspacioItems.CRISTAL_BISMUTO.get(), precio), new ItemStack(que, n), 12, 3, 0.05f));
    }

    private void compra(ItemLike que, int n, int paga) {
        offers.add(new MerchantOffer(new ItemCost(que, n), new ItemStack(EspacioItems.CRISTAL_BISMUTO.get(), paga), 16, 2, 0.05f));
    }

    @Override
    protected void updateTrades() {
        switch (oficio()) {
            case 0 -> {
                compra(EspacioItems.PLANCTON, 4, 1);
                vende(EspacioBlocks.VEJIGA, 2, 2);
                vende(EspacioBlocks.ALGA_AEREA, 4, 1);
                vende(Items.GOLDEN_CARROT, 4, 1);
                vende(Items.GLOW_BERRIES, 8, 1);
                vende(Items.HONEY_BOTTLE, 3, 1);
            }
            case 1 -> {
                compra(EspacioItems.CAPARAZON, 2, 3);
                vende(EspacioBlocks.CABRESTANTE, 1, 14);
                vende(EspacioBlocks.CORAZON_CIUDAD, 1, 40);
                vende(EspacioBlocks.CASCO_CIUDAD, 16, 2);
                vende(EspacioBlocks.SUELO_CIUDAD, 16, 2);
                vende(EspacioBlocks.CRISTAL_DORADO, 16, 2);
                vende(EspacioBlocks.LUZ_CIUDAD, 8, 2);
            }
            case 2 -> {
                compra(EspacioItems.AZUFRE, 12, 1);
                vende(EspacioItems.CAPSULA_FRIO, 2, 3);
                vende(EspacioItems.PLACA_TERMICA, 1, 10);
                vende(EspacioBlocks.CONDENSADOR, 1, 12);
                vende(Items.BLAZE_POWDER, 4, 2);
            }
            case 3 -> {
                vende(EspacioItems.GLOBO, 1, 24);
                vende(EspacioBlocks.LONA_GLOBO, 8, 2);
                vende(EspacioItems.BOMBONA, 1, 6);
                vende(Items.SADDLE, 1, 5);
                vende(Items.FIREWORK_ROCKET, 12, 1);
                vende(Items.ELYTRA, 1, 64);
            }
            default -> {
                compra(EspacioItems.OLIVINO, 2, 1);
                compra(Items.DIAMOND, 1, 5);
                compra(Items.BREAD, 12, 1);
                vende(Items.COOKED_BEEF, 6, 1);
                vende(Items.ENDER_PEARL, 2, 3);
                vende(Items.NAME_TAG, 1, 4);
                vende(Items.EXPERIENCE_BOTTLE, 6, 2);
            }
        }
    }

    @Override
    protected void rewardTradeXp(MerchantOffer o) {
        if (getTradingPlayer() instanceof ServerPlayer p)
            Logro.dar(p, "tendero_venus");
    }

    @Override
    public InteractionResult mobInteract(Player p, InteractionHand mano) {
        if (!isAlive() || isTrading() || p.isSecondaryUseActive() || p.getItemInHand(mano).is(Items.NAME_TAG))
            return super.mobInteract(p, mano);
        if (!level().isClientSide) {
            if (level().getGameTime() - repuesto > 12_000) {
                repuesto = level().getGameTime();
                getOffers().forEach(MerchantOffer::resetUses);
            }
            setTradingPlayer(p);
            openTradingScreen(p, getName(), 1);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel l, AgeableMob o) {
        return null;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // que no se alejen de su sitio (las ciudades tienen bordes) y que se curen solos
        if (!level().isClientSide) {
            if (!hasRestriction())
                restrictTo(blockPosition(), 9);
            if (tickCount % 80 == 0 && getHealth() < getMaxHealth())
                heal(1);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Oficio", oficio());
        tag.putInt("Nombre", cara());
        tag.putLong("Repuesto", repuesto);
        if (hasRestriction())
            tag.putLong("Casa", getRestrictCenter().asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(OFICIO, tag.getInt("Oficio"));
        entityData.set(NOMBRE, tag.contains("Nombre") ? tag.getInt("Nombre") : random.nextInt(NOMBRES.length));
        super.readAdditionalSaveData(tag);
        repuesto = tag.getLong("Repuesto");
        // al salir de una estructura, la casa guardada no vale: es la del sitio donde esté
        if (tag.contains("Casa")) {
            BlockPos c = BlockPos.of(tag.getLong("Casa"));
            if (c.distSqr(blockPosition()) < 40 * 40)
                restrictTo(c, 9);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isTrading() ? SoundEvents.WANDERING_TRADER_TRADE : null;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource s) {
        return SoundEvents.PLAYER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }

    @Override
    protected SoundEvent getTradeUpdatedSound(boolean bien) {
        return bien ? SoundEvents.NOTE_BLOCK_CHIME.value() : SoundEvents.NOTE_BLOCK_BASS.value();
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.NOTE_BLOCK_CHIME.value();
    }

    static ColonoEntity nuevo(ServerLevel l, int oficio) {
        ColonoEntity c = new ColonoEntity(EspacioRegistro.COLONO.get(), l);
        c.ser(oficio);
        c.entityData.set(NOMBRE, l.random.nextInt(NOMBRES.length));
        return c;
    }
}
