package com.voltaje.espacio.venus;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.AparatoBlockEntity;
import com.voltaje.espacio.EspacioRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * El cabrestante: una grúa con un cable larguísimo del que cuelga una góndola. Se pone en un borde, con el vacío delante, y la góndola
 * baja hasta el suelo que haya debajo. Los de las ciudades flotantes tienen su propia energía.
 */
public class CabrestanteBlockEntity extends AparatoBlockEntity {

    public static final int CAPACIDAD = 400_000, GASTO = 120;
    /** Lo que sobresale el brazo, la altura de la polea y lo menos que tiene que haber debajo. */
    public static final double BRAZO = 3, POLEA = 3.9;
    public static final int HONDO = 4;

    /** La góndola que cuelga de aquí. No se guarda: solo a qué altura estaba. */
    @Nullable
    private UUID gondola;
    private double altura = Double.NaN;
    private boolean propia = false, anden = false;
    private int distancia = 0;
    /** Lo que se dibuja: el giro del tambor. */
    public float giro, giroAntes;

    public CabrestanteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACIDAD, 4_000);
    }

    public Direction cara() {
        return getBlockState().getValue(HorizontalDirectionalBlock.FACING);
    }

    /** Dónde cuelga la góndola. */
    public Vec3 punta() {
        Direction f = cara();
        return new Vec3(worldPosition.getX() + 0.5 + f.getStepX() * BRAZO, worldPosition.getY(), worldPosition.getZ() + 0.5 + f.getStepZ() * BRAZO);
    }

    public double arriba() {
        return worldPosition.getY();
    }

    public boolean propia() {
        return propia;
    }

    public int distancia() {
        return distancia;
    }

    public boolean esMia(GondolaEntity g) {
        return g.getUUID().equals(gondola);
    }

    @Nullable
    public GondolaEntity gondola() {
        if (level instanceof ServerLevel s)
            return gondola != null && s.getEntity(gondola) instanceof GondolaEntity g && !g.isRemoved() ? g : null;
        if (level == null)
            return null;
        // en el juego del jugador se busca por debajo del brazo
        Vec3 p = punta();
        for (GondolaEntity g : level.getEntitiesOfClass(GondolaEntity.class, new AABB(p.x - 1, level.getMinBuildHeight(), p.z - 1, p.x + 1, p.y + 4, p.z + 1)))
            if (g.casa().equals(worldPosition))
                return g;
        return null;
    }

    /** El suelo que hay debajo: el más alto de las cuatro esquinas de la góndola. */
    private double fondo(ServerLevel server) {
        Vec3 p = punta();
        double y = server.getMinBuildHeight();
        // desde debajo del borde: la propia grúa o el suelo de la ciudad no cuentan
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos.MutableBlockPos q = BlockPos.containing(p.x + dx, worldPosition.getY() - 1, p.z + dz).mutable();
                int tope = server.getHeight(Heightmap.Types.MOTION_BLOCKING, q.getX(), q.getZ());
                q.setY(Math.min(q.getY(), Math.max(tope, server.getMinBuildHeight() + 1)));
                while (q.getY() > server.getMinBuildHeight() && server.getBlockState(q).getCollisionShape(server, q).isEmpty() && server.getFluidState(q).isEmpty())
                    q.move(0, -1, 0);
                y = Math.max(y, q.getY() + (server.getFluidState(q).isEmpty() ? 1 : 2.5));
            }
        return y;
    }

    // ------------------------------------------------------------------ en marcha

    @Override
    public void tick() {
        super.tick();
        giroAntes = giro;
        if (level != null && level.isClientSide) {
            GondolaEntity g = gondola();
            if (g != null)
                giro += (float) g.velocidad() * 60;
        }
    }

    @Override
    protected boolean trabajar(ServerLevel server) {
        if (propia && fe() < capacidad())
            energia.setEnergy(capacidad());
        GondolaEntity g = gondola();
        if (g == null) {
            if (ticks % 20 == 1)
                g = colgar(server);
            if (g == null)
                return false;
        }
        altura = g.getY();
        if (ticks % 40 == 0) {
            double f = fondo(server);
            g.fondo(f);
            distancia = (int) Math.max(0, arriba() - f);
        }
        if (g.viaje() == GondolaEntity.PARADA)
            return false;
        if (!gastar(GASTO)) {
            g.mandar(GondolaEntity.PARADA);
            return false;
        }
        return true;
    }

    @Override
    protected void alCambiar(boolean encendida) {
        GondolaEntity g = encendida || !parada() ? null : gondola();
        if (g != null)
            g.mandar(GondolaEntity.PARADA);
    }

    @Nullable
    private GondolaEntity colgar(ServerLevel server) {
        Vec3 p = punta();
        double f = fondo(server);
        distancia = (int) Math.max(0, arriba() - f);
        if (distancia < HONDO)
            return null;
        if (propia && !anden) {
            anden = true;
            Anden.hacer(server, BlockPos.containing(p.x, f, p.z));
            f = fondo(server);
        }
        GondolaEntity g = EspacioRegistro.GONDOLA.get().create(server);
        if (g == null)
            return null;
        g.preparar(worldPosition, worldPosition.getY() + POLEA);
        g.fondo(f);
        g.moveTo(p.x, Double.isNaN(altura) ? arriba() : Math.clamp(altura, Math.min(f, arriba()), arriba()), p.z, cara().toYRot(), 0);
        gondola = g.getUUID();
        server.addFreshEntity(g);
        setChanged();
        return g;
    }

    /** Alguien quiere que se mueva: desde la pantalla, o desde dentro. */
    public void pedir(@Nullable Player p, int que) {
        GondolaEntity g = gondola();
        if (g == null) {
            if (p != null)
                p.displayClientMessage(Component.literal("No hay góndola: delante tiene que haber " + HONDO + " bloques de caída").withStyle(ChatFormatting.GOLD), true);
            return;
        }
        if (que != GondolaEntity.PARADA && parada()) {
            if (p != null)
                p.displayClientMessage(Component.literal("El cabrestante está parado por la señal de redstone").withStyle(ChatFormatting.GOLD), true);
            return;
        }
        if (que != GondolaEntity.PARADA && fe() < GASTO) {
            if (p != null)
                p.displayClientMessage(Component.literal("El cabrestante no tiene energía").withStyle(ChatFormatting.GOLD), true);
            return;
        }
        g.mandar(que);
        sendData();
    }

    @Override
    public void ajustar(Player p, int campo, int valor) {
        if (campo == 0)
            pedir(p, Math.clamp(valor, 0, 2));
    }

    @Override
    public boolean darle(Player p, InteractionHand mano, ItemStack stack) {
        return false;
    }

    @Override
    public void alRomper() {
        GondolaEntity g = gondola();
        if (g != null)
            g.discard();
    }

    @Override
    public String nombre() {
        return "Cabrestante";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal(distancia < HONDO ? "    Delante tiene que haber una buena caída" : "    Cable: " + distancia + " bloques hasta el suelo").withStyle(distancia < HONDO ? ChatFormatting.GOLD : ChatFormatting.GRAY));
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(4, 1, 4).expandTowards(0, 4, 0);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("Propia", propia);
        tag.putInt("Distancia", distancia);
        if (!clientPacket) {
            tag.putBoolean("Anden", anden);
            if (!Double.isNaN(altura))
                tag.putDouble("Altura", altura);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        propia = tag.getBoolean("Propia");
        distancia = tag.getInt("Distancia");
        if (!clientPacket) {
            anden = tag.getBoolean("Anden");
            altura = tag.contains("Altura") ? tag.getDouble("Altura") : Double.NaN;
        }
    }
}
