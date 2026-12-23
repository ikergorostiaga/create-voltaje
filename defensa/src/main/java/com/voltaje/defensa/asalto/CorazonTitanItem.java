package com.voltaje.defensa.asalto;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.ItemConTexto;
import com.voltaje.defensa.arma.OndaPayload;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** El Corazón del Titán: el que lo derrota se queda con su pisotón. */
public class CorazonTitanItem extends ItemConTexto {

    private static final double RADIO = 10;
    private static final float DANO = 30;
    private static final int ESPERA = 240;

    public CorazonTitanItem(Properties p) {
        super(p, "Lo suelta el Titán", "Clic derecho: un pisotón que barre a los enemigos a 10 bloques", "Se recarga solo en 12 segundos");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (level instanceof ServerLevel server) {
            Vec3 c = p.position();
            TitanEntity.onda(server, c, RADIO);
            server.playSound(null, c.x, c.y, c.z, DefensaRegistro.SON_TITAN.get(), SoundSource.PLAYERS, 1.2f, 1.3f);
            PacketDistributor.sendToPlayersNear(server, null, c.x, c.y, c.z, 48, new OndaPayload(c));
            for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, RADIO * 2, 8, RADIO * 2), x -> x instanceof Enemy && x.isAlive())) {
                double d = e.position().subtract(c).horizontalDistance();
                if (d > RADIO)
                    continue;
                Danos.disparo(server, e, (float) (DANO * (1 - 0.5 * d / RADIO)), p);
                Vec3 fuera = e.position().subtract(c).multiply(1, 0, 1).normalize();
                e.setDeltaMovement(fuera.x * 1.1, 0.7, fuera.z * 1.1);
                e.hurtMarked = true;
            }
            p.getCooldowns().addCooldown(this, ESPERA);
        }
        p.swing(mano);
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }
}
