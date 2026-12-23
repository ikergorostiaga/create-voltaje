package com.voltaje.defensa.torreta;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Torreta tripulada: no dispara sola. El que se sienta en ella apunta con la mirada y dispara manteniendo el clic.
 * Usa las mismas balas que la ametralladora; si se queda sin ellas, coge las que lleve encima el tirador.
 */
public class TripuladaBlockEntity extends TorretaBase {

    private int cargador = 0;
    private int canon = 0;
    /** El que está sentado (se busca cada tick, en los dos lados). */
    @Nullable
    private Player tirador;
    /** Hasta qué tick está apretado el gatillo. */
    private long gatillo = 0;

    public TripuladaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 60_000, 1);
    }

    @Override
    protected String nombre() {
        return "Torreta tripulada";
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return stack.is(DefensaItems.BALAS.get());
    }

    @Override
    protected int radioBase() {
        return 48;
    }

    @Override
    protected int cadencia() {
        return 3;
    }

    @Override
    protected int fePorDisparo() {
        return 60;
    }

    @Override
    protected float danoBase() {
        return 5;
    }

    /** A la altura del pecho del que se sienta. */
    @Override
    public double alturaPivote() {
        return 20 / 16.0;
    }

    @Override
    public int disparos() {
        return cargador + enHueco() * AmetralladoraBlockEntity.POR_CAJA;
    }

    @Override
    protected void gastarMunicion() {
        if (cargador <= 0 && enHueco() > 0) {
            quitarDelHueco();
            cargador = AmetralladoraBlockEntity.POR_CAJA;
        }
        if (cargador > 0)
            cargador--;
    }

    @Override
    protected int estadoListo() {
        return tirador != null ? CON_ALGUIEN : SIN_NADIE;
    }

    @Override
    protected String textoModo() {
        return "Dispara el que se sienta en ella";
    }

    /** No busca enemigos: apunta el jugador. */
    @Override
    protected void buscar() {
    }

    @Override
    protected void disparar(ServerLevel level, LivingEntity e) {
    }

    @Nullable
    public Player getTirador() {
        return tirador;
    }

    private void buscarTirador() {
        tirador = null;
        for (AsientoTorretaEntity a : level.getEntitiesOfClass(AsientoTorretaEntity.class, new AABB(worldPosition)))
            if (a.getFirstPassenger() instanceof Player p)
                tirador = p;
    }

    public void sentar(Player p) {
        if (tirador != null || level == null) {
            p.displayClientMessage(Component.literal("Ya hay alguien sentado").withStyle(ChatFormatting.RED), true);
            return;
        }
        AsientoTorretaEntity a = new AsientoTorretaEntity(DefensaRegistro.ASIENTO.get(), level);
        a.setPos(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5);
        level.addFreshEntity(a);
        p.startRiding(a, true);
        p.displayClientMessage(Component.literal("Apunta con la mirada y mantén el clic para disparar. Agáchate para bajar")
                .withStyle(ChatFormatting.AQUA), true);
    }

    /** El jugador sentado tiene apretado el gatillo (llega de su juego cada par de ticks). */
    public void apretar(Player p) {
        if (level != null && p == tirador)
            gatillo = level.getGameTime() + 4;
    }

    @Override
    public void tick() {
        if (level != null)
            buscarTirador();
        super.tick();
        // munición y energía, encima de la barra de objetos
        if (level instanceof ServerLevel && tirador != null && level.getGameTime() % 10 == 0 && gatillo > level.getGameTime() - 40) {
            int n = disparos(), fe = 100 * getEnergiaGui() / getCapacidadGui();
            tirador.displayClientMessage(Component.literal("Munición: " + n + "   Energía: " + fe + "%")
                    .withStyle(n == 0 || fe == 0 ? ChatFormatting.RED : ChatFormatting.GOLD), true);
        }
    }

    /** Coge balas del inventario del tirador. */
    private void recargarDe(Player p) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (s.is(DefensaItems.BALAS.get())) {
                p.getInventory().setItem(i, items.insertItem(0, s.copy(), false));
                return;
            }
        }
    }

    @Override
    protected void trabajar(ServerLevel server) {
        if (espera > 0)
            espera--;
        trabajando = tirador != null && estaEncendida() && !saboteada() && tieneEnergia(fePorDisparo());
        if (!trabajando || gatillo < server.getGameTime() || espera > 0)
            return;
        if (disparos() == 0)
            recargarDe(tirador);
        if (disparos() == 0) {
            espera = 10;
            server.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 0.6f, 1.4f);
            return;
        }
        gastar(fePorDisparo());
        gastarMunicion();
        espera = cadencia();
        Vec3 ojo = tirador.getEyePosition(), fin = mira(server, tirador, 1);
        final Player yo = tirador;
        EntityHitResult dado = ProjectileUtil.getEntityHitResult(server, tirador, ojo, fin, new AABB(ojo, fin).inflate(1),
                e -> e instanceof LivingEntity && e.isAlive() && e != yo && e.isPickable() && !(e instanceof Player p && !yo.canHarmPlayer(p)), 0.35f);
        if (dado != null && dado.getEntity() instanceof LivingEntity e) {
            Danos.golpear(server, e, dano(), tirador.getUUID());
            Vec3 c = e.getBoundingBox().getCenter();
            server.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 4, 0.15, 0.2, 0.15, 0.1);
        } else {
            server.sendParticles(ParticleTypes.SMOKE, fin.x, fin.y, fin.z, 2, 0.05, 0.05, 0.05, 0.01);
        }
        server.playSound(null, worldPosition, DefensaRegistro.SON_TRIPULADA.get(), SoundSource.BLOCKS, 0.8f, 0.95f + server.random.nextFloat() * 0.1f);
        avisarDisparo(server);
        setChanged();
    }

    /** A dónde está mirando: hasta el primer bloque, o hasta el final del alcance. */
    private Vec3 mira(net.minecraft.world.level.Level l, Player p, float pt) {
        Vec3 ojo = p.getEyePosition(pt), fin = ojo.add(p.getViewVector(pt).scale(radio()));
        BlockHitResult b = l.clip(new ClipContext(ojo, fin, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        return b.getType() == HitResult.Type.MISS ? fin : b.getLocation();
    }

    /** Qué cañón de los dos ha disparado el último (se turnan). */
    public int getCanon() {
        return canon;
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id == 1 && level != null && level.isClientSide)
            canon = 1 - canon;
        return super.triggerEvent(id, param);
    }

    @Override
    @Nullable
    public Vec3 puntoObjetivo(float pt) {
        return tirador != null && level != null ? mira(level, tirador, pt) : super.puntoObjetivo(pt);
    }

    /** Con alguien sentado, la cabeza mira justo a donde mira él. Vacía, se queda como estaba. */
    @Override
    protected void apuntarCliente() {
        giroAntes = giro;
        inclinacionAntes = inclinacion;
        Vec3 d = tirador != null ? tirador.getViewVector(1) : null;
        if (d == null && super.puntoObjetivo(1) != null)
            d = super.puntoObjetivo(1).subtract(pivote()).normalize();
        if (d == null) {
            inclinacion *= 0.8f;
            return;
        }
        float nuevo = (float) Math.atan2(-d.x, -d.z);
        // por el camino corto
        while (nuevo - giroAntes > Math.PI)
            giroAntes += (float) (2 * Math.PI);
        while (nuevo - giroAntes < -Math.PI)
            giroAntes -= (float) (2 * Math.PI);
        giro = nuevo;
        inclinacion = (float) Math.asin(Math.max(-1, Math.min(1, d.y)));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Cargador", cargador);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        cargador = tag.getInt("Cargador");
    }
}
