package com.voltaje.planeta.centro;

import java.util.List;

import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.planeta.LogrosPlaneta;
import com.voltaje.planeta.PlanetaBlocks;
import com.voltaje.planeta.PlanetaRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** El Guante de la Tierra: un puñetazo al suelo saca una fila de púas de roca; agachado, levanta un muro que aguanta unos segundos. */
public class GuanteItem extends Item implements ObjetoConEnergia {

    public static final int PUAS = 6_000, MURO = 9_000;

    public GuanteItem(Properties p) {
        super(p.stacksTo(1).fireResistant());
    }

    @Override
    public int getCapacidad() {
        return 300_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 5_000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        boolean muro = p.isSecondaryUseActive();
        int cuesta = muro ? MURO : PUAS, hay = ObjetoConEnergia.energia(s);
        if (!p.isCreative() && hay < cuesta) {
            if (!level.isClientSide)
                p.displayClientMessage(Component.literal("Al guante no le queda energía").withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(s);
        }
        if (level instanceof ServerLevel l) {
            boolean bien = muro ? muro(l, p) : puas(l, p);
            if (!bien) {
                p.displayClientMessage(Component.literal(muro ? "Aquí no hay suelo para levantar un muro" : "Tienes que estar cerca del suelo").withStyle(ChatFormatting.GOLD), true);
                return InteractionResultHolder.fail(s);
            }
            if (!p.isCreative())
                ObjetoConEnergia.setEnergia(s, hay - cuesta);
            l.playSound(null, p.getX(), p.getY(), p.getZ(), PlanetaRegistro.SON_CRUJIDO.get(), SoundSource.PLAYERS, 1.6f, muro ? 0.8f : 1.2f);
            if (p instanceof ServerPlayer j)
                LogrosPlaneta.dar(j, "guante");
        }
        p.getCooldowns().addCooldown(this, muro ? 60 : 24);
        p.swing(mano, true);
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    /** Dos filas de púas que se alejan, cada vez más grandes. */
    public static boolean puas(ServerLevel l, Player p) {
        Vec3 d = Vec3.directionFromRotation(0, p.getYRot());
        int n = 0;
        for (int i = 0; i < 13; i++) {
            Vec3 q = p.position().add(d.scale(1.8 + i * 1.05)).add(d.yRot(Mth90).scale((l.random.nextDouble() - 0.5) * 0.9));
            if (PuaEntity.sacar(l, p, q, 4, 0.7f + i * 0.05f + l.random.nextFloat() * 0.25f, 13, i))
                n++;
        }
        return n > 0;
    }

    private static final float Mth90 = (float) (Math.PI / 2);

    /** Un muro de siete por cuatro delante del jugador, atravesado a donde mira. Solo ocupa el aire. */
    public static boolean muro(ServerLevel l, Player p) {
        Vec3 d = Vec3.directionFromRotation(0, p.getYRot()), lado = d.yRot(Mth90), c = p.position().add(d.scale(3));
        BlockState roca = PlanetaBlocks.ROCA_ALZADA.getDefaultState();
        int n = 0;
        for (int i = -6; i <= 6; i++) {
            BlockPos b = BlockPos.containing(c.add(lado.scale(i * 0.5)).add(d.scale(-Math.abs(i) * 0.09)));
            // el suelo de esa columna
            int baja = 0;
            while (baja < 5 && l.getBlockState(b.below()).getCollisionShape(l, b.below()).isEmpty()) {
                b = b.below();
                baja++;
            }
            if (baja == 5)
                continue;
            int alto = Math.abs(i) > 4 ? 3 : 4;
            for (int y = 0; y < alto; y++) {
                BlockPos q = b.above(y);
                BlockState hay = l.getBlockState(q);
                if (!hay.isAir() || !l.mayInteract(p, q))
                    continue;
                l.setBlock(q, roca, Block.UPDATE_CLIENTS);
                l.scheduleTick(q, PlanetaBlocks.ROCA_ALZADA.get(), 200 + (alto - y) * 4 + l.random.nextInt(8));
                if (y % 2 == 0)
                    l.levelEvent(2001, q, Block.getId(roca));
                n++;
            }
        }
        return n > 0;
    }

    @Override
    public boolean isBarVisible(ItemStack s) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack s) {
        return barWidth(s);
    }

    @Override
    public int getBarColor(ItemStack s) {
        return barColor(s);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        energyTooltip(s, t);
        t.add(Component.literal("Clic derecho: una fila de púas de roca").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Agachado y clic derecho: un muro que aguanta diez segundos").withStyle(ChatFormatting.GRAY));
    }
}
