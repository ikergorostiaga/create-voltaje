package com.voltaje.cromo.ciber;

import java.util.List;

import com.voltaje.VoltajeComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.voltaje.cromo.CromoRegistro;

/** Un programa en la mano. Solo existe dentro de la red: fuera se deshace. */
public class ProgramaItem extends Item {

    public final Programa programa;

    public ProgramaItem(Properties p, Programa programa) {
        super(p.stacksTo(1));
        this.programa = programa;
    }

    public static int nivel(ItemStack s) {
        return s.getOrDefault(VoltajeComponents.MODO.get(), 0);
    }

    public static ItemStack de(Programa p, int nivel) {
        ItemStack s = CiberItems.PROGRAMAS.get(p).asStack();
        s.set(VoltajeComponents.MODO.get(), nivel);
        if (p == Programa.FILO)
            s.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                    .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, p.fuerza(nivel) - 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -1.8, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(com.voltaje.cromo.VoltajeCromo.rl("filo_datos"), 0.8, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                    .build().withTooltip(false));
        return s;
    }

    @Override
    public void inventoryTick(ItemStack s, Level level, Entity e, int casilla, boolean enMano) {
        if (!level.isClientSide && e instanceof ServerPlayer p && level.getGameTime() % 20 == 0 && !p.isCreative() && !Ciber.es(level) && !Conexion.de(p).dentro)
            s.setCount(0);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (programa == Programa.FILO)
            return InteractionResultHolder.pass(s);
        if (level.isClientSide)
            return InteractionResultHolder.consume(s);
        Conexion c = Conexion.de(p);
        if (programa == Programa.PARCHE && p.getHealth() >= p.getMaxHealth())
            return InteractionResultHolder.fail(s);
        // fuera de una partida (en creativo) funciona sin gastar
        if (c.dentro && c.memoria < programa.memoria) {
            p.displayClientMessage(Component.literal("Te falta memoria").withStyle(ChatFormatting.RED), true);
            level.playSound(null, p.blockPosition(), CromoRegistro.SON_CODIGO_MAL.get(), SoundSource.PLAYERS, 0.4f, 1.3f);
            return InteractionResultHolder.fail(s);
        }
        int fuerza = programa.fuerza(nivel(s));
        boolean hecho = switch (programa) {
            case PULSO -> PulsoEntity.disparar(p, null, fuerza, 0);
            case SALTO -> saltar((ServerLevel) level, p, fuerza);
            case PARCHE -> parchear((ServerLevel) level, p, fuerza);
            default -> false;
        };
        if (!hecho)
            return InteractionResultHolder.fail(s);
        c.memoria = Math.max(0, c.memoria - programa.memoria);
        p.getCooldowns().addCooldown(this, programa.espera);
        return InteractionResultHolder.consume(s);
    }

    /** Aparece más adelante, en el último sitio en que quepa. No atraviesa los muros de fuego. */
    private static boolean saltar(ServerLevel level, Player p, int largo) {
        Vec3 mira = p.getLookAngle(), de = p.position(), hasta = null;
        for (double d = 1; d <= largo; d += 0.5) {
            Vec3 v = de.add(mira.scale(d));
            AABB c = p.getDimensions(p.getPose()).makeBoundingBox(v);
            if (!level.noCollision(p, c)) {
                // un escalón se sube
                v = v.add(0, 1.02, 0);
                if (!level.noCollision(p, c.move(0, 1.02, 0)))
                    break;
            }
            hasta = v;
        }
        if (hasta == null)
            return false;
        for (int i = 0; i <= 12; i++) {
            Vec3 v = de.lerp(hasta, i / 12.0);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, v.x, v.y + 0.9, v.z, 3, 0.15, 0.4, 0.15, 0.02);
        }
        p.teleportTo(hasta.x, hasta.y, hasta.z);
        p.setDeltaMovement(mira.x * 0.35, Math.max(0.12, mira.y * 0.35), mira.z * 0.35);
        p.hurtMarked = true;
        p.fallDistance = 0;
        level.playSound(null, p.blockPosition(), CromoRegistro.SON_PAQUETE.get(), SoundSource.PLAYERS, 0.8f, 1);
        return true;
    }

    private static boolean parchear(ServerLevel level, Player p, int vida) {
        p.heal(vida);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1, p.getZ(), 14, 0.4, 0.6, 0.4, 0.1);
        level.playSound(null, p.blockPosition(), CromoRegistro.SON_PARCHE.get(), SoundSource.PLAYERS, 0.8f, 1);
        return true;
    }

    @Override
    public boolean canAttackBlock(BlockState st, Level level, BlockPos pos, Player p) {
        return p.isCreative();
    }

    @Override
    public boolean hurtEnemy(ItemStack s, LivingEntity blanco, LivingEntity quien) {
        if (programa == Programa.FILO && quien.level() instanceof ServerLevel server)
            server.playSound(null, blanco.blockPosition(), CromoRegistro.SON_KATANA.get(), SoundSource.PLAYERS, 0.5f, 1.5f);
        return true;
    }

    @Override
    public boolean isFoil(ItemStack s) {
        return nivel(s) == Programa.NIVELES - 1;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack a, ItemStack b, boolean cambia) {
        return cambia;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag flag) {
        int n = nivel(s);
        t.add(Component.literal("Nivel " + (n + 1) + ": " + programa.efecto(n)).withStyle(ChatFormatting.AQUA));
        if (programa.memoria > 0)
            t.add(Component.literal("Gasta " + programa.memoria + " de memoria").withStyle(ChatFormatting.DARK_AQUA));
        t.add(Component.literal("Solo existe dentro de la red").withStyle(ChatFormatting.DARK_GRAY));
    }
}
