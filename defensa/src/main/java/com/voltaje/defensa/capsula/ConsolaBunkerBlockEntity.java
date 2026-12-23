package com.voltaje.defensa.capsula;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Guarda lo que había antes de montar el búnker. Al plegarlo lo deja todo como estaba y devuelve la cápsula. */
public class ConsolaBunkerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, BloqueConBE.Usable {

    private static final int POR_TICK = 8;

    private final List<BlockState> antes = new ArrayList<>();
    /** Por dónde va al plegarse (-1: no se está plegando). */
    private int paso = -1;

    public ConsolaBunkerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    void recordar(List<BlockState> estados) {
        antes.clear();
        antes.addAll(estados);
        setChanged();
    }

    private Direction puerta() {
        return getBlockState().getValue(ConsolaBunkerBlock.FACING);
    }

    private BlockPos centro() {
        return worldPosition.relative(puerta(), 2).below();
    }

    @Override
    public void usar(Player p, boolean agachado) {
        if (paso >= 0)
            return;
        if (!agachado) {
            p.displayClientMessage(Component.literal("Agáchate y clic derecho para plegar el búnker").withStyle(ChatFormatting.AQUA), true);
            return;
        }
        if (antes.size() != PlanoBunker.casillas(centro(), puerta()).size()) {
            p.displayClientMessage(Component.literal("Esta consola no sabe a qué búnker pertenece").withStyle(ChatFormatting.RED), true);
            return;
        }
        paso = 0;
        level.playSound(null, worldPosition, DefensaRegistro.SON_CAPSULA.get(), SoundSource.BLOCKS, 1.5f, 0.75f);
        setChanged();
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        if (paso < 0) {
            // dentro se está a salvo: poco a poco te curas
            if (level.getGameTime() % 40 == 0)
                for (Player p : server.getEntitiesOfClass(Player.class, PlanoBunker.volumen(centro()).deflate(0.9, 0, 0.9), Player::isAlive)) {
                    p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, true, false, true));
                    p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, false, true));
                }
            return;
        }
        BlockPos centro = centro();
        List<PlanoBunker.Casilla> l = PlanoBunker.casillas(centro, puerta());
        for (int i = 0; i < POR_TICK && paso < l.size(); i++, paso++) {
            // al revés de como se montó; esta consola, la última
            int k = l.size() - 1 - paso;
            PlanoBunker.Casilla c = l.get(k);
            if (!c.pos().equals(worldPosition))
                deshacer(server, c, antes.get(k));
        }
        setChanged();
        if (paso < l.size())
            return;
        for (int k = 0; k < l.size(); k++)
            if (l.get(k).pos().equals(worldPosition)) {
                BlockState st = antes.get(k);
                Vec3 c = worldPosition.getCenter();
                server.setBlock(worldPosition, st, Block.UPDATE_ALL);
                ItemEntity it = new ItemEntity(server, centro.getX() + 0.5, c.y + 0.6, centro.getZ() + 0.5, new ItemStack(DefensaItems.CAPSULA_BUNKER.get()));
                it.setDeltaMovement(0, 0.25, 0);
                it.setGlowingTag(true);
                server.addFreshEntity(it);
                break;
            }
        desatascar(server, centro);
    }

    private void deshacer(ServerLevel server, PlanoBunker.Casilla c, BlockState antes) {
        BlockState hay = server.getBlockState(c.pos());
        // lo que haya puesto el jugador por dentro no se toca
        if (hay.getBlock() != c.estado().getBlock() && !(hay.isAir() || hay.canBeReplaced()))
            return;
        if (hay != antes)
            server.setBlock(c.pos(), antes, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        if (!c.estado().isAir() && server.random.nextInt(6) == 0)
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, c.pos().getX() + 0.5, c.pos().getY() + 0.5, c.pos().getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0.1);
    }

    /** Si el búnker estaba metido en la tierra, al volver esta saca hacia arriba a los que estuvieran dentro. */
    static void desatascar(ServerLevel server, BlockPos centro) {
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, PlanoBunker.volumen(centro)))
            for (int y = 0; y < 12 && !server.noCollision(e); y++)
                e.teleportTo(e.getX(), Math.floor(e.getY()) + 1, e.getZ());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Consola del búnker").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    Agachado y clic derecho: plegar").withStyle(ChatFormatting.GRAY));
        return true;
    }

    static ListTag guardar(List<BlockState> l) {
        ListTag t = new ListTag();
        for (BlockState s : l)
            t.add(NbtUtils.writeBlockState(s));
        return t;
    }

    static void cargar(List<BlockState> l, ListTag t, HolderLookup.Provider registros) {
        l.clear();
        var bloques = registros.lookupOrThrow(Registries.BLOCK);
        for (int i = 0; i < t.size(); i++)
            l.add(NbtUtils.readBlockState(bloques, t.getCompound(i)));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (clientPacket)
            return;
        tag.put("Antes", guardar(antes));
        tag.putInt("Paso", paso);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (clientPacket)
            return;
        cargar(antes, tag.getList("Antes", Tag.TAG_COMPOUND), registries);
        paso = tag.contains("Paso") ? tag.getInt("Paso") : -1;
    }
}
