package com.voltaje.infeccion.foco;

import com.voltaje.generador.BloqueConBE;
import com.voltaje.infeccion.InfeccionBlockEntities;
import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.LogrosInfeccion;
import com.voltaje.infeccion.bicho.PacienteCeroEntity;
import com.voltaje.infeccion.red.Red;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * El corazón mutante: de él sale toda la infección. Dormido no hace nada (así está en el laboratorio). Romperlo no sirve, porque vuelve a
 * salir: hay que inyectarle la cura concentrada.
 */
public class CorazonBlock extends BloqueConBE<CorazonBlockEntity> {

    public static final BooleanProperty DORMIDO = BooleanProperty.create("dormido");

    public CorazonBlock(Properties p) {
        super(p, CorazonBlockEntity.class, () -> InfeccionBlockEntities.CORAZON.get(), box(1, 0, 1, 15, 15, 15));
        registerDefaultState(defaultBlockState().setValue(DORMIDO, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        super.createBlockStateDefinition(b);
        b.add(DORMIDO);
    }

    @Override
    protected RenderShape getRenderShape(BlockState st) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level l, BlockPos p, Player j, InteractionHand m, BlockHitResult h) {
        if (!s.is(InfeccionItems.CONCENTRADA.get()))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (l instanceof ServerLevel server && inyectar(server, p, j))
            s.consume(1, j);
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }

    /** Con la llave no se arranca. */
    @Override
    public net.minecraft.world.InteractionResult onSneakWrenched(BlockState st, net.minecraft.world.item.context.UseOnContext c) {
        return net.minecraft.world.InteractionResult.PASS;
    }

    /** La cura entra en el corazón. Si es pequeño, se muere; si ha crecido, se defiende. */
    public static boolean inyectar(ServerLevel l, BlockPos p, Player j) {
        Focos fs = Focos.de(l);
        Foco f = fs.en(p);
        if (f == null) {
            // uno dormido (el del laboratorio) se muere sin más
            l.destroyBlock(p, false);
            if (j instanceof ServerPlayer s)
                LogrosInfeccion.dar(s, "corazon");
            return true;
        }
        if (f.defiende) {
            j.displayClientMessage(Component.literal("Primero hay que acabar con el Paciente Cero").withStyle(ChatFormatting.RED), true);
            return false;
        }
        l.playSound(null, p, SoundEvents.WARDEN_HURT, SoundSource.HOSTILE, 4, 0.5f);
        l.sendParticles(ParticleTypes.GLOW, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 60, 0.7, 0.7, 0.7, 0.1);
        for (ServerPlayer q : l.getPlayers(q -> q.blockPosition().distSqr(p) < 3600))
            LogrosInfeccion.dar(q, "corazon");
        if (f.etapa() < 3) {
            f.morir(l);
        } else {
            f.defiende = true;
            PacienteCeroEntity c = InfeccionRegistro.CERO.get().create(l);
            c.moveTo(p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, j.getYRot() + 180, 0);
            c.yBodyRot = c.yHeadRot = c.getYRot();
            c.deCorazon(p);
            c.setPersistenceRequired();
            l.addFreshEntity(c);
            Red.temblar(l, p.getCenter(), 1.3f, 50, 60);
            for (ServerPlayer q : l.getPlayers(q -> q.blockPosition().distSqr(p) < 3600))
                q.displayClientMessage(Component.literal("¡El corazón se defiende! Échale cura para que se le abra el pecho").withStyle(ChatFormatting.RED), true);
        }
        fs.setDirty();
        return true;
    }

    /** Despierta: empieza un foco aquí mismo. */
    public static void despertar(ServerLevel l, BlockPos p) {
        BlockState st = l.getBlockState(p);
        boolean encerrado = st.getBlock() instanceof CorazonBlock && st.getValue(DORMIDO);
        if (encerrado)
            l.setBlockAndUpdate(p, st.setValue(DORMIDO, false));
        Foco f = Focos.de(l).empezar(l, p);
        f.laboratorio = encerrado;
        f.crecerDeGolpe(l, 40);
        l.playSound(null, p, InfeccionRegistro.SON_RUGIDO.get(), SoundSource.HOSTILE, 4, 0.7f);
        l.playSound(null, p, InfeccionRegistro.SON_LATIDO.get(), SoundSource.HOSTILE, 4, 0.8f);
        Red.temblar(l, p.getCenter(), 1, 40, 40);
    }
}
