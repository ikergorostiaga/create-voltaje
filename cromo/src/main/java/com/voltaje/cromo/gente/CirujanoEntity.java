package com.voltaje.cromo.gente;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoItems;
import com.voltaje.cromo.LogrosCromo;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.Hueco;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.item.ImplanteItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

/** El cirujano de la clínica clandestina: vende implantes y lo que haga falta. Cada tres días cambia de mercancía. */
public class CirujanoEntity extends AbstractVillager {

    private static final int DIA = 24_000;
    private static final String[] SALUDOS = { "Pasa, pasa. Túmbate y no toques nada.", "¿Factura? Aquí no se dice esa palabra.", "Lo tengo todo. Casi todo sin estrenar.", "Tranquilo, las manos me tiemblan solo por las mañanas.",
            "¿Un ojo? ¿Dos? Al tercero invita la casa.", "Si te ha seguido alguien, sal por donde has venido." };
    private long cambio = 0, repuesto = 0;
    @Nullable
    private BlockPos casa;
    private int saludo = 0;

    public CirujanoEntity(EntityType<? extends CirujanoEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 60).add(Attributes.MOVEMENT_SPEED, 0.4).add(Attributes.ARMOR, 6).add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 0.7));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 7));
        goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.45, 0.0005f));
    }

    // ------------------------------------------------------------------ la tienda

    private static ItemCost vale(ItemLike que, int n) {
        return new ItemCost(que, n);
    }

    private static void vende(MerchantOffers l, ItemStack s, int esmeraldas, int usos) {
        // más de 64 esmeraldas no caben en una casilla: el resto, en otra
        l.add(new MerchantOffer(vale(Items.EMERALD, Math.min(64, esmeraldas)), esmeraldas > 64 ? Optional.of(vale(Items.EMERALD, esmeraldas - 64)) : Optional.empty(), s, usos, 5, 0));
    }

    private static void compra(MerchantOffers l, ItemLike que, int n, int esmeraldas, int usos) {
        l.add(new MerchantOffer(vale(que, n), new ItemStack(Items.EMERALD, esmeraldas), usos, 3, 0));
    }

    @Override
    protected void updateTrades() {
        MerchantOffers l = getOffers();
        compra(l, CromoItems.PLACA_CROMO.get(), 4, 3, 16);
        compra(l, CromoItems.CHIP_NEURAL.get(), 1, 4, 12);
        // los implantes que le sobran a la gente
        vende(l, CromoItems.INHIBIDOR.asStack(2), 5, 12);
        vende(l, CromoItems.inyectorLleno(), 14, 2);
        vende(l, CromoItems.CONTRATO.asStack(), 10, 3);
        List<Implante> hay = new ArrayList<>(List.of(Implante.values()));
        java.util.Collections.shuffle(hay, new java.util.Random(random.nextLong()));
        for (int i = 0; i < 6; i++) {
            Calidad q = i < 3 ? Calidad.COMUN : i < 5 ? Calidad.RARO : Calidad.LEGENDARIO;
            int base = 14 + hay.get(i).coste(Calidad.COMUN);
            vende(l, ImplanteItem.con(hay.get(i), q), Math.min(128, Math.round(base * new float[] { 1, 2, 4.2f }[q.ordinal()])), 1);
        }
        vende(l, CromoItems.FIRMWARE_RARO.asStack(), 26, 2);
        vende(l, CromoItems.CONTACTO.asStack(), 6, 4);
    }

    @Override
    public InteractionResult mobInteract(Player p, InteractionHand hand) {
        if (!isAlive() || isTrading() || p.isSecondaryUseActive() && !p.getItemInHand(hand).isEmpty())
            return super.mobInteract(p, hand);
        if (!level().isClientSide && !getOffers().isEmpty()) {
            if (level().getGameTime() - saludo > 400 || saludo == 0) {
                saludo = (int) level().getGameTime();
                p.displayClientMessage(Component.literal(SALUDOS[random.nextInt(SALUDOS.length)]), true);
            }
            LogrosCromo.dar(p, "clinica");
            setTradingPlayer(p);
            openTradingScreen(p, getDisplayName(), 1);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    protected void rewardTradeXp(MerchantOffer oferta) {
        if (oferta.shouldRewardExp())
            level().addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(level(), getX(), getY() + 0.5, getZ(), 3 + random.nextInt(4)));
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    // ------------------------------------------------------------------ cada tick

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (casa == null) {
            casa = blockPosition();
            lucir();
        }
        restrictTo(casa, 4);
        long ahora = level().getGameTime();
        if (cambio == 0) {
            cambio = ahora + 3 * DIA;
            repuesto = ahora + DIA / 2;
        }
        if (isTrading() || offers == null)
            return;
        if (ahora >= cambio) {
            // mercancía nueva
            offers = null;
            cambio = ahora + 3 * DIA;
            repuesto = ahora + DIA / 2;
            aviso();
        } else if (ahora >= repuesto) {
            offers.forEach(MerchantOffer::resetUses);
            repuesto = ahora + DIA / 2;
        }
    }

    private void aviso() {
        if (level() instanceof ServerLevel server)
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1.4, getZ(), 8, 0.4, 0.5, 0.4, 0);
    }

    /** Él también lleva lo suyo. */
    private void lucir() {
        Cuerpo c = Cuerpo.de(this);
        c.poner(Hueco.OJO_DERECHO, new Cuerpo.Puesto(Implante.OJO_TACTICO, Calidad.LEGENDARIO));
        c.poner(Hueco.PIEL_DENTRO, new Cuerpo.Puesto(Implante.PIEL_BLINDADA, Calidad.COMUN));
        c.ponerEnergia(c.capacidad());
        c.avisar();
    }

    /** Si le pegan, el portero se entera. */
    @Override
    public boolean hurt(DamageSource source, float cuanto) {
        if (level() instanceof ServerLevel server && source.getEntity() instanceof LivingEntity malo && malo != this)
            for (PandilleroEntity p : server.getEntitiesOfClass(PandilleroEntity.class, getBoundingBox().inflate(20)))
                if (p.getBanda() == PandilleroEntity.PORTERO && malo != p && !(malo instanceof Player j && j.isCreative()))
                    p.setTarget(malo);
        return super.hurt(source, cuanto);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("Cambio", cambio);
        tag.putLong("Repuesto", repuesto);
        if (casa != null)
            tag.putLong("Casa", casa.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        cambio = tag.getLong("Cambio");
        repuesto = tag.getLong("Repuesto");
        casa = tag.contains("Casa") ? BlockPos.of(tag.getLong("Casa")) : null;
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
    protected SoundEvent getAmbientSound() {
        return isTrading() ? SoundEvents.WANDERING_TRADER_TRADE : SoundEvents.WANDERING_TRADER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PLAYER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.WANDERING_TRADER_YES;
    }

    @Override
    protected SoundEvent getTradeUpdatedSound(boolean si) {
        return si ? SoundEvents.WANDERING_TRADER_YES : SoundEvents.WANDERING_TRADER_NO;
    }
}
