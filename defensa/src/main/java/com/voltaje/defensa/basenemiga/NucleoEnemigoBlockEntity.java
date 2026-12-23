package com.voltaje.defensa.basenemiga;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaLogros;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.asalto.AsaltoEntity;
import com.voltaje.defensa.asalto.ComandanteEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * El núcleo de una base enemiga: la guarnición está ahí desde el principio (viene con la base) y se pone en marcha cuando te acercas.
 * Hay que acabar con todos y luego apagarlo con clic derecho: da el botín y las torretas de la base se ponen de tu parte.
 */
public class NucleoEnemigoBlockEntity extends SmartBlockEntity implements BloqueConBE.Usable {

    private static final ResourceKey<LootTable> BOTIN = ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "base_enemiga/nucleo"));
    /** Desde dónde se dan cuenta de que estás, y hasta dónde llega la base. */
    private static final double DESPIERTA = 34, BASE = 30;
    private static final int CADA_REFUERZO = 45, REFUERZOS = 3;

    /** Tranquila; dando la alarma; sin nadie que la defienda; tuya. */
    public static final int DORMIDO = 0, EN_GUERRA = 1, VENCIDO = 2, TUYO = 3;

    private int estado = DORMIDO, quedan = 0, total = 0, segundos = 0, refuerzos = 0, sinNadie = 0, reloj = 0;
    private final ServerBossEvent barra = new ServerBossEvent(Component.translatable("structure.voltaje_defensa.base_enemiga"),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);

    public NucleoEnemigoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public int getEstado() {
        return estado;
    }

    public float tiempo(float pt) {
        return reloj + pt;
    }

    @Override
    public void tick() {
        super.tick();
        reloj++;
        if (!(level instanceof ServerLevel server) || reloj % 20 != 0 || estado == TUYO)
            return;
        List<ServerPlayer> cerca = server.getPlayers(p -> !p.isSpectator() && p.distanceToSqr(worldPosition.getCenter()) < 60 * 60);
        boolean ataca = cerca.stream().anyMatch(p -> !p.isCreative() && p.distanceToSqr(worldPosition.getCenter()) < DESPIERTA * DESPIERTA);
        if (estado == DORMIDO) {
            // que no se vayan de paseo mientras no viene nadie
            if (reloj % 100 == 20)
                adoptar(server);
            if (ataca && server.getDifficulty() != Difficulty.PEACEFUL)
                alarma(server, cerca);
            return;
        }
        if (estado == EN_GUERRA)
            guerra(server, cerca);
        for (ServerPlayer p : List.copyOf(barra.getPlayers()))
            if (!cerca.contains(p) || estado != EN_GUERRA)
                barra.removePlayer(p);
    }

    private List<AsaltoEntity> guarnicion(ServerLevel server) {
        return server.getEntitiesOfClass(AsaltoEntity.class, new AABB(worldPosition).inflate(BASE + 26, 40, BASE + 26),
                a -> a.isAlive() && worldPosition.equals(a.casa()));
    }

    /** Los que venían con la base son suyos. */
    private void adoptar(ServerLevel server) {
        for (AsaltoEntity a : server.getEntitiesOfClass(AsaltoEntity.class, new AABB(worldPosition).inflate(BASE, 24, BASE), a -> a.isAlive() && a.casa() == null))
            a.guardar(worldPosition);
    }

    private void alarma(ServerLevel server, List<ServerPlayer> cerca) {
        adoptar(server);
        estado = EN_GUERRA;
        segundos = 0;
        total = quedan = Math.max(1, guarnicion(server).size());
        server.playSound(null, worldPosition, DefensaRegistro.SON_ALARMA.get(), SoundSource.HOSTILE, 3f, 0.8f);
        for (ServerPlayer p : cerca)
            p.sendSystemMessage(Component.literal("¡Base enemiga! Acaba con todos los que la defienden y apaga su núcleo.").withStyle(ChatFormatting.RED));
        setChanged();
        sendData();
    }

    private void guerra(ServerLevel server, List<ServerPlayer> cerca) {
        List<AsaltoEntity> l = guarnicion(server);
        quedan = l.size();
        if (cerca.isEmpty())
            return;
        segundos++;
        // si se le va el Comandante, ya no hay quien pida refuerzos
        if (segundos % CADA_REFUERZO == 0 && refuerzos < REFUERZOS && l.stream().anyMatch(a -> a instanceof ComandanteEntity)) {
            refuerzos++;
            refuerzo(server);
        }
        total = Math.max(total, quedan);
        barra.setName(Component.literal("Base enemiga: quedan " + quedan));
        barra.setProgress(Math.min(1, quedan / (float) total));
        cerca.forEach(barra::addPlayer);
        sinNadie = quedan == 0 ? sinNadie + 1 : 0;
        if (sinNadie < 3)
            return;
        estado = VENCIDO;
        server.playSound(null, worldPosition, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2f, 0.7f);
        for (ServerPlayer p : cerca)
            p.sendSystemMessage(Component.literal("Ya no queda nadie. Apaga el núcleo enemigo (clic derecho) para quedarte con la base.").withStyle(ChatFormatting.GREEN));
        setChanged();
        sendData();
    }

    private void refuerzo(ServerLevel server) {
        server.playSound(null, worldPosition, DefensaRegistro.SON_CUERNO.get(), SoundSource.HOSTILE, 3f, 1.2f);
        for (int i = 0; i < 2; i++) {
            AsaltoEntity a = DefensaRegistro.ASALTO.get().create(server);
            if (a == null)
                return;
            double x = worldPosition.getX() + 0.5 + level.random.nextGaussian() * 6, z = worldPosition.getZ() + 0.5 + level.random.nextGaussian() * 6;
            a.moveTo(x, server.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) x, (int) z) + 22 + i * 4, z, level.random.nextFloat() * 360, 0);
            a.setPersistenceRequired();
            a.guardar(worldPosition);
            if (server.addFreshEntity(a))
                a.abrirParacaidas();
        }
    }

    @Override
    public void usar(Player p, boolean agachado) {
        if (!(level instanceof ServerLevel server) || estado == TUYO)
            return;
        if (estado != VENCIDO) {
            p.displayClientMessage(Component.literal(estado == EN_GUERRA ? "Aún quedan " + quedan + " defendiéndolo" : "El núcleo enemigo no responde").withStyle(ChatFormatting.RED), true);
            server.playSound(null, worldPosition, DefensaRegistro.SON_CALAMBRE.get(), SoundSource.BLOCKS, 0.7f, 0.7f);
            return;
        }
        capturar(server, p);
    }

    /** Suyo no: tuyo. Botín, luces azules y las torretas, de tu parte. */
    public void capturar(ServerLevel server, @Nullable Player quien) {
        estado = TUYO;
        barra.removeAllPlayers();
        BloqueConBE.activa(server, worldPosition, true);
        Vec3 c = worldPosition.getCenter().add(0, 0.8, 0);
        LootTable tabla = server.getServer().reloadableRegistries().getLootTable(BOTIN);
        LootParams params = new LootParams.Builder(server).withParameter(LootContextParams.ORIGIN, c).create(LootContextParamSets.CHEST);
        tabla.getRandomItems(params).forEach(s -> Block.popResource(server, worldPosition.above(), s));
        for (TorretaEnemigaBlockEntity t : TorretaEnemigaBlockEntity.cerca(server, c, BASE))
            t.cambiarDeBando(quien == null ? null : quien.getUUID());
        Danos.particulas(server, ParticleTypes.TOTEM_OF_UNDYING, c, 80, 0.4, 0.5);
        server.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 2f, 1.2f);
        server.playSound(null, worldPosition, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 1f, 1f);
        for (ServerPlayer p : server.getPlayers(x -> x.distanceToSqr(c) < 48 * 48)) {
            p.sendSystemMessage(Component.literal("¡Base capturada! Las torretas que queden en pie ahora disparan a los monstruos.").withStyle(ChatFormatting.AQUA));
            DefensaLogros.dar(p, "base_enemiga");
        }
        setChanged();
        sendData();
    }

    @Override
    public void remove() {
        super.remove();
        barra.removeAllPlayers();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Estado", estado);
        tag.putInt("Total", total);
        tag.putInt("Refuerzos", refuerzos);
        tag.putInt("Segundos", segundos);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        estado = tag.getInt("Estado");
        total = tag.getInt("Total");
        refuerzos = tag.getInt("Refuerzos");
        segundos = tag.getInt("Segundos");
    }
}
