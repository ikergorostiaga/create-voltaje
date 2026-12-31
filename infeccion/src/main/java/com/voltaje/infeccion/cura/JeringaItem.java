package com.voltaje.infeccion.cura;

import java.util.List;

import com.voltaje.infeccion.bicho.Mutado;
import com.voltaje.infeccion.mal.Contagio;
import com.voltaje.infeccion.mal.Enfermedad;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Una inyección: el antiviral, la cura, la vacuna o la concentrada. En uno mismo se mantiene pulsado; en otro, clic derecho. */
public class JeringaItem extends Item implements ConBicho {

    public enum Dosis {
        /** Baja 30 y para la enfermedad cinco minutos. */
        ANTIVIRAL(30, 0),
        /** Cura del todo y protege diez minutos. */
        CURA(100, 12_000),
        /** Protege tres días, pero hay que ponérsela sano o casi. */
        VACUNA(40, 72_000),
        /** Para el corazón. En una persona también cura. */
        CONCENTRADA(200, 24_000);

        /** Lo que cura a un infectado (con 100 vuelve a ser quien era), y los ticks que protege. */
        public final int fuerza, inmune;

        Dosis(int fuerza, int inmune) {
            this.fuerza = fuerza;
            this.inmune = inmune;
        }
    }

    public static final int TARDA = 22;
    public final Dosis dosis;

    public JeringaItem(Properties p, Dosis dosis) {
        super(p);
        this.dosis = dosis;
    }

    /** Se la pone a alguien. Dice si ha servido de algo. */
    public static boolean poner(ServerLevel l, LivingEntity e, Dosis d) {
        if (e instanceof Mutado m)
            return m.recibirCura(l, d.fuerza);
        Contagio c = Contagio.si(e);
        float n = c == null ? 0 : c.nivel;
        switch (d) {
            case ANTIVIRAL -> {
                if (n <= 0)
                    return false;
                c.nivel = Math.max(0, n - 30);
                c.freno = 6000;
                Enfermedad.avisar(e);
            }
            case VACUNA -> {
                if (n >= 25)
                    return false;
                Contagio.curar(e, d.inmune);
            }
            default -> Contagio.curar(e, d.inmune);
        }
        l.playSound(null, e.blockPosition(), SoundEvents.BEE_STING, SoundSource.PLAYERS, 0.7f, 1.5f);
        l.playSound(null, e.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.35f, 1.7f);
        l.sendParticles(ParticleTypes.GLOW, e.getX(), e.getY(0.6), e.getZ(), 18, 0.4, 0.5, 0.4, 0.02);
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        p.startUsingItem(mano);
        return InteractionResultHolder.consume(p.getItemInHand(mano));
    }

    @Override
    public int getUseDuration(ItemStack s, LivingEntity e) {
        return TARDA;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack s) {
        return UseAnim.BLOCK;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack s, Level level, LivingEntity e) {
        if (level instanceof ServerLevel l) {
            if (poner(l, e, dosis)) {
                s.consume(1, e);
                decir(e, switch (dosis) {
                    case ANTIVIRAL -> "La enfermedad se para cinco minutos";
                    case VACUNA -> "Estás vacunado para tres días";
                    default -> "Estás curado";
                }, ChatFormatting.AQUA);
            } else
                decir(e, dosis == Dosis.VACUNA ? "Estás demasiado enfermo para la vacuna: primero la cura" : "No estás enfermo", ChatFormatting.GOLD);
        }
        return s;
    }

    private static void decir(LivingEntity e, String que, ChatFormatting color) {
        if (e instanceof Player p)
            p.displayClientMessage(Component.literal(que).withStyle(color), true);
    }

    @Override
    public InteractionResult usarEn(ItemStack s, Player p, LivingEntity e) {
        if (!e.isAlive() || !(e instanceof Mutado) && !(e instanceof Player) && !e.getType().is(Enfermedad.CONTAGIABLE))
            return InteractionResult.PASS;
        if (p.level() instanceof ServerLevel l) {
            if (!poner(l, e, dosis))
                return InteractionResult.FAIL;
            s.consume(1, p);
        }
        p.getCooldowns().addCooldown(this, 10);
        return InteractionResult.sidedSuccess(p.level().isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        String[] dice = switch (dosis) {
            case ANTIVIRAL -> new String[] { "Baja la infección y la para cinco minutos", "Mantén pulsado para ponértelo" };
            case CURA -> new String[] { "Te cura del todo y te protege diez minutos", "A un infectado lo devuelve a la normalidad" };
            case VACUNA -> new String[] { "Tres días sin poder contagiarte", "Solo sirve si estás sano o casi" };
            case CONCENTRADA -> new String[] { "Clic derecho en el Corazón mutante:", "acaba con toda la infección" };
        };
        for (String d : dice)
            t.add(Component.literal(d).withStyle(ChatFormatting.GRAY));
    }
}
