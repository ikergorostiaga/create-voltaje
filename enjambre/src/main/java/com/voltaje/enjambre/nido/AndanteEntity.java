package com.voltaje.enjambre.nido;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.annotation.Nullable;

import com.voltaje.enjambre.EnjambreBlockEntities;
import com.voltaje.enjambre.EnjambreBlocks;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.base.Colonia;
import com.voltaje.enjambre.base.Edificio;
import com.voltaje.enjambre.base.EdificioBlockEntity;
import com.voltaje.enjambre.base.EdificioItem;
import com.voltaje.enjambre.base.Mineral;
import com.voltaje.enjambre.base.TronoBlockEntity;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Ataques;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * La base andante: el nido y todos sus edificios, recogidos sobre un cuerpo de seis patas. La lleva su dueño desde la proa, sigue refinando y dándole masa,
 * y donde se plante vuelven a salir los mismos edificios con todo lo que tenían dentro. La mueve el servidor: así no da tirones al bajarse.
 */
public class AndanteEntity extends Entity {

    public static final int PATAS = 6, NIVEL = 4, MASA = 60;
    /** A qué altura va el cuerpo de pie y echada, dónde salen las patas y dónde pisan. */
    public static final float ALTO = 5.2f, ECHADA = 1.5f, CADERA = 3.3f, PISA = 7.4f;
    /** Los ángulos de las patas, desde delante. */
    public static final float[] ANGULO = { 0.62f, 1.57f, 2.5f, -2.5f, -1.57f, -0.62f };
    private static final int FE = 25, DANO = 24, ENFRIA = 18;
    /** Lo que tarda una pata en dar un paso. */
    private static final int PASO = 9;
    private static final EntityDataAccessor<Boolean> DE_PIE = SynchedEntityData.defineId(AndanteEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> MASA_TIENE = SynchedEntityData.defineId(AndanteEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> ENERGIA = SynchedEntityData.defineId(AndanteEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<CompoundTag> VISTA = SynchedEntityData.defineId(AndanteEntity.class, EntityDataSerializers.COMPOUND_TAG);

    /** Un edificio recogido: cuál es, a cuánto estaba del nido, lo que tenía dentro y las hijas que se ha llevado. */
    private record Carga(Edificio que, BlockPos d, CompoundTag dentro, int[] hijas) {
    }

    @Nullable
    private NidoBlockEntity nido;
    private final List<Carga> cargas = new ArrayList<>();
    @Nullable
    private UUID dueno;
    private final List<BlockPos> recoge = new ArrayList<>();
    private double vx = 0, vz = 0;
    private int espera = 0, cuenta = 0;
    /** El pisotón que va a caer. */
    @Nullable
    private Vec3 golpe;
    private int cae = 0, calla = 0;

    public float alto = ECHADA, altoAntes = ECHADA;
    // ---- solo para el dibujo
    public final Vec3[] pie = new Vec3[PATAS], pieAntes = new Vec3[PATAS];
    private final Vec3[] sale = new Vec3[PATAS], llega = new Vec3[PATAS];
    private final int[] paso = new int[PATAS], dura = new int[PATAS];
    public float cabeceo = 0, cabeceoAntes = 0, ladeo = 0, ladeoAntes = 0, anda = 0, andaAntes = 0;
    private double lx, ly, lz, lyaw;
    private int faltan = 0;
    /** Lo que pasa en el juego de cada uno cuando una pata toca el suelo: el golpe, el polvo y el temblor. */
    public interface Pisada {
        void cae(AndanteEntity b, Vec3 donde, boolean fuerte);
    }

    public static Pisada alPisar = (b, v, fuerte) -> {
    };
    /** Está en una escena de ayuda: el suelo es plano. */
    private boolean ayuda = false;
    /** Un nido de mentira para dibujar el suyo encima. */
    @Nullable
    private NidoBlockEntity muestra;

    public AndanteEntity(EntityType<? extends AndanteEntity> t, Level l) {
        super(t, l);
        noPhysics = true;
        setNoGravity(true);
        blocksBuilding = false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(DE_PIE, false);
        b.define(MASA_TIENE, 0f);
        b.define(ENERGIA, 0);
        b.define(VISTA, new CompoundTag());
    }

    // ------------------------------------------------------------------ lo que se ve

    public boolean dePie() {
        return entityData.get(DE_PIE);
    }

    public float masa() {
        return entityData.get(MASA_TIENE);
    }

    public int fe() {
        return entityData.get(ENERGIA);
    }

    public int color() {
        CompoundTag t = entityData.get(VISTA);
        return t.contains("Color") ? t.getInt("Color") : Cuerpo.COLORES[0];
    }

    public int nivel() {
        return Math.clamp(entityData.get(VISTA).getInt("Nivel"), NIVEL, NidoBlockEntity.NIVELES);
    }

    public int[] edificios() {
        return entityData.get(VISTA).getIntArray("Edificios");
    }

    public int cabe() {
        return Math.max(1, entityData.get(VISTA).getInt("Cabe"));
    }

    /** Para las escenas de ayuda, donde no hay servidor. */
    public void escena(boolean dePie, int nivel, int color, int... edificios) {
        ayuda = true;
        entityData.set(DE_PIE, dePie);
        vista(nivel, color, 1, edificios);
    }

    private void vista(int nivel, int color, int cabe, int[] edificios) {
        CompoundTag t = new CompoundTag();
        t.putInt("Nivel", nivel);
        t.putInt("Color", color);
        t.putInt("Cabe", cabe);
        t.putIntArray("Edificios", edificios);
        entityData.set(VISTA, t);
    }

    private void contar() {
        if (nido == null)
            return;
        vista(nido.nivel, nido.color, nido.cabe(), cargas.stream().mapToInt(c -> c.que.ordinal()).toArray());
        entityData.set(MASA_TIENE, nido.masa);
        entityData.set(ENERGIA, nido.fe());
    }

    /** El nido que se dibuja encima. */
    public NidoBlockEntity muestra() {
        if (muestra == null)
            muestra = new NidoBlockEntity(EnjambreBlockEntities.NIDO.get(), BlockPos.ZERO, EnjambreBlocks.NIDO.getDefaultState());
        muestra.nivel = nivel();
        muestra.color = color();
        muestra.masa = Math.max(20, masa());
        muestra.crecido = muestra.crecidoAntes = nivel();
        muestra.ticks = tickCount;
        return muestra;
    }

    public float alto(float pt) {
        return Mth.lerp(pt, altoAntes, alto) + 0.05f * Mth.sin((tickCount + pt) * 0.06f);
    }

    /** Un punto del cuerpo, en el mundo: a la derecha, hacia arriba desde la cubierta y hacia delante. */
    private Vec3 punto(double x, double y, double z) {
        float a = getYRot() * Mth.DEG_TO_RAD;
        return position().add(-Mth.cos(a) * x - Mth.sin(a) * z, alto + y - Mth.sin(cabeceo) * z, -Mth.sin(a) * x + Mth.cos(a) * z);
    }

    /** De dónde salen los disparos: de lo alto de la aguja. */
    public Vec3 boca() {
        return punto(0, 3.2, 0);
    }

    // ------------------------------------------------------------------ levantarse

    /** ¿Qué le impide levantarse? Nada, si es nulo. */
    @Nullable
    public static String pega(ServerLevel l, NidoBlockEntity n) {
        if (n.nivel < NIVEL)
            return "nivel";
        if (n.masa < MASA)
            return "masa";
        if (n.cupula)
            return "cupula";
        if (n.plano != Plano.NADA)
            return "obra";
        if (n.guerra.ataca)
            return "ataque";
        int tapa = 0;
        for (BlockPos q : BlockPos.betweenClosed(n.getBlockPos().offset(-3, 3, -3), n.getBlockPos().offset(3, 8, 3)))
            if (!l.getBlockState(q).getCollisionShape(l, q).isEmpty() && !l.getBlockState(q).is(BlockTags.LEAVES))
                tapa++;
        return tapa > 24 ? "techo" : null;
    }

    /** El nido se sube a sus patas, con todos los edificios de su red. */
    @Nullable
    public static AndanteEntity levantar(ServerLevel l, NidoBlockEntity n, ServerPlayer p) {
        String no = pega(l, n);
        if (no != null) {
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable("andante.voltaje_enjambre.no_" + no).withStyle(net.minecraft.ChatFormatting.GOLD), true);
            return null;
        }
        var reg = l.registryAccess();
        BlockPos o = n.getBlockPos();
        AndanteEntity b = new AndanteEntity(EnjambreRegistro.ANDANTE.get(), l);
        b.moveTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5, p.getYRot(), 0);
        b.dueno = n.dueno;
        n.colonia.revisar(l);
        for (EdificioBlockEntity e : List.copyOf(n.colonia.edificios)) {
            CompoundTag t = e.saveWithoutMetadata(reg);
            t.remove("Nido");
            t.remove("Camino");
            b.cargas.add(new Carga(e.que(), e.getBlockPos().subtract(o), t, e instanceof TronoBlockEntity s ? s.recoger(l) : new int[0]));
            // vacío, para que al quitarlo no suelte lo que ya se ha guardado
            e.loadWithComponents(new CompoundTag(), reg);
            l.removeBlock(e.getBlockPos(), false);
            Red.efecto(l, Red.TRAGA, p, e.getBlockPos().getCenter(), 0.9f, n.color);
        }
        b.recoge.addAll(n.colonia.cerca(40));
        n.muralla = 0;
        CompoundTag t = n.saveWithoutMetadata(reg);
        b.cargar(t);
        n.loadWithComponents(new CompoundTag(), reg);
        l.removeBlock(o, false);
        b.contar();
        l.addFreshEntity(b);
        Cuerpo c = Cuerpo.alien(p);
        if (c != null) {
            c.hogar = null;
            c.avisar();
        }
        Red.efecto(l, Red.ONDA, p, o.getBottomCenter(), 7, b.color());
        l.playSound(null, o, EnjambreRegistro.SON_TITAN.get(), SoundSource.BLOCKS, 2, 0.7f);
        Cuerpo.decir(p, "Nos vamos, con la casa a cuestas");
        Logros.dar(p, "andante");
        p.stopRiding();
        p.startRiding(b, true);
        return b;
    }

    private void cargar(CompoundTag t) {
        nido = new NidoBlockEntity(EnjambreBlockEntities.NIDO.get(), blockPosition(), EnjambreBlocks.NIDO.getDefaultState());
        nido.setLevel(level());
        nido.loadWithComponents(t, registryAccess());
        nido.suelto = true;
    }

    // ------------------------------------------------------------------ plantarse

    private static boolean libre(ServerLevel l, BlockPos q) {
        BlockState st = l.getBlockState(q);
        return (st.isAir() || st.canBeReplaced() && st.getFluidState().isEmpty() || st.is(EnjambreBlocks.MANTO.get())) && l.getBlockState(q.below()).isFaceSturdy(l, q.below(), Direction.UP);
    }

    /** El sitio libre más cercano a ese, a una altura parecida. */
    @Nullable
    private static BlockPos hueco(ServerLevel l, BlockPos en, int lejos, java.util.function.Predicate<BlockPos> vale) {
        for (int r = 0; r <= lejos; r++)
            for (int x = -r; x <= r; x++)
                for (int z = -r; z <= r; z++) {
                    if (Math.max(Math.abs(x), Math.abs(z)) != r)
                        continue;
                    for (int y = 0; y < 9; y++) {
                        BlockPos q = en.offset(x, y % 2 == 0 ? y / 2 : -(y + 1) / 2, z);
                        if (libre(l, q) && vale.test(q))
                            return q;
                    }
                }
        return null;
    }

    /** Deja el nido en el suelo y vuelve a sacar sus edificios. Dice si había sitio. */
    public boolean plantar(ServerPlayer p) {
        if (!(level() instanceof ServerLevel l) || nido == null || isRemoved())
            return false;
        BlockPos o = hueco(l, BlockPos.containing(getX(), suelo(getX(), getZ()), getZ()), 7, q -> true);
        if (o == null) {
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable("andante.voltaje_enjambre.no_sitio").withStyle(net.minecraft.ChatFormatting.GOLD), true);
            return false;
        }
        var reg = l.registryAccess();
        List<Entity> van = List.copyOf(getPassengers());
        ejectPassengers();
        CompoundTag t = nido.saveWithoutMetadata(reg);
        l.setBlockAndUpdate(o, EnjambreBlocks.NIDO.getDefaultState());
        if (!(l.getBlockEntity(o) instanceof NidoBlockEntity n))
            return false;
        n.loadWithComponents(t, reg);
        n.plantar(p);
        // el manto de debajo, de una vez, hasta donde vayan a salir los edificios
        int lejos = 5;
        for (Carga c : cargas)
            lejos = Math.max(lejos, Math.min(12, (int) Math.sqrt(c.d.distSqr(BlockPos.ZERO)) + 2));
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-lejos, 0, -lejos), o.offset(lejos, 0, lejos)))
            if (q.distSqr(o) <= lejos * lejos)
                for (int y = 3; y >= -3; y--)
                    if (Colonia.pon(l, q.above(y)))
                        break;
        n.colonia.revisar(l);
        for (Carga c : cargas)
            poner(l, n, c, reg);
        n.colonia.revisar(l);
        n.sendData();
        for (Entity e : van) {
            Vec3 v = e instanceof ServerPlayer s ? n.sitio(s) : null;
            if (v != null)
                e.teleportTo(v.x, v.y, v.z);
        }
        Red.efecto(l, Red.ONDA, p, o.getBottomCenter(), lejos, color());
        l.playSound(null, o, EnjambreRegistro.SON_NIDO.get(), SoundSource.BLOCKS, 2, 0.7f);
        Logros.dar(p, "plantar");
        nido = null;
        cargas.clear();
        discard();
        return true;
    }

    private void poner(ServerLevel l, NidoBlockEntity n, Carga c, net.minecraft.core.HolderLookup.Provider reg) {
        // donde estaba; y los que quedaban muy lejos, más cerca
        double d = Math.sqrt(c.d.getX() * c.d.getX() + c.d.getZ() * c.d.getZ()), k = d > 11 ? 11 / d : 1;
        BlockPos en = n.getBlockPos().offset((int) Math.round(c.d.getX() * k), 0, (int) Math.round(c.d.getZ() * k));
        BlockPos q = hueco(l, en, 9, x -> EdificioItem.vale(l, x) && n.colonia.toca(x));
        if (q == null) {
            // no cabe: a la despensa como objeto, con lo suyo dentro
            ItemStack s = c.que.pila();
            CompoundTag t = c.dentro.copy();
            net.minecraft.world.level.block.entity.BlockEntity.addEntityType(t, tipo(c.que));
            s.set(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA, net.minecraft.world.item.component.CustomData.of(t));
            Block.popResource(l, n.getBlockPos().above(), s);
            return;
        }
        l.setBlockAndUpdate(q, c.que.bloque().defaultBlockState());
        if (l.getBlockEntity(q) instanceof EdificioBlockEntity e) {
            e.loadWithComponents(c.dentro, reg);
            e.crecido = Math.min(e.crecido, EdificioBlockEntity.CRECER * 2 / 3);
            if (e instanceof TronoBlockEntity s)
                s.sacar(l, c.hijas);
            e.setChanged();
            e.sendData();
        }
    }

    private static net.minecraft.world.level.block.entity.BlockEntityType<?> tipo(Edificio e) {
        return ((com.simibubi.create.foundation.block.IBE<?>) e.bloque()).getBlockEntityType();
    }

    // ------------------------------------------------------------------ montarse

    public boolean es(Player p) {
        return dueno == null || p.getUUID().equals(dueno);
    }

    @Nullable
    private ServerPlayer piloto() {
        // en las pruebas el jugador es de mentira, y esos no se montan
        if (com.voltaje.enjambre.colmena.Guerra.ensayo != null && es(com.voltaje.enjambre.colmena.Guerra.ensayo))
            return com.voltaje.enjambre.colmena.Guerra.ensayo;
        for (Entity e : getPassengers())
            if (e instanceof ServerPlayer p && es(p))
                return p;
        return null;
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        if (Cuerpo.alien(p) == null)
            return InteractionResult.PASS;
        if (level().isClientSide)
            return InteractionResult.SUCCESS;
        if (p.isSecondaryUseActive()) {
            if (es(p))
                plantar((ServerPlayer) p);
            return InteractionResult.CONSUME;
        }
        if (p.startRiding(this) && p instanceof ServerPlayer s)
            s.displayClientMessage(net.minecraft.network.chat.Component.translatable("andante.voltaje_enjambre.ayuda"), true);
        return InteractionResult.CONSUME;
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().size() < 4;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions d, float escala) {
        int i = Math.max(0, getPassengers().indexOf(e));
        double x = i == 0 ? 0 : i == 1 ? 1.7 : i == 2 ? -1.7 : 0, z = i == 0 ? 3.15 : i == 3 ? -3.2 : 2.1;
        return punto(x, 0.78, z).subtract(position());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity e) {
        float a = getYRot() * Mth.DEG_TO_RAD;
        double x = getX() - Mth.sin(a) * 4.6, z = getZ() + Mth.cos(a) * 4.6;
        return new Vec3(x, suelo(x, z) + 0.05, z);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean hurt(DamageSource s, float n) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return new AABB(position(), position()).inflate(11, 4, 11).expandTowards(0, 9, 0);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 192 * 192;
    }

    // ------------------------------------------------------------------ andar

    /** La altura del suelo en ese sitio. Los árboles no cuentan, y por el agua va por encima. */
    public double suelo(double x, double z) {
        if (ayuda || !level().hasChunkAt(BlockPos.containing(x, getY(), z)))
            return getY();
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos(Mth.floor(x), 0, Mth.floor(z));
        int y = Math.min(level().getHeight(Heightmap.Types.MOTION_BLOCKING, q.getX(), q.getZ()), Mth.floor(getY()) + 12), fin = Math.max(level().getMinBuildHeight(), y - 48);
        for (; y > fin; y--) {
            BlockState st = level().getBlockState(q.setY(y - 1));
            if (st.is(BlockTags.LOGS) || st.is(BlockTags.LEAVES))
                continue;
            if (!st.getFluidState().isEmpty())
                return y - 0.1;
            var f = st.getCollisionShape(level(), q);
            if (!f.isEmpty())
                return y - 1 + f.max(Direction.Axis.Y);
        }
        return fin;
    }

    /** Donde querría pisar cada pata, sin mirar el suelo. */
    private Vec3 casa(int i) {
        float a = -getYRot() * Mth.DEG_TO_RAD + ANGULO[i], r = Mth.lerp((alto - ECHADA) / (ALTO - ECHADA), 9.6f, PISA);
        return new Vec3(getX() + Mth.sin(a) * r, 0, getZ() + Mth.cos(a) * r);
    }

    @Override
    public void tick() {
        super.tick();
        altoAntes = alto;
        alto = Mth.approach(alto, dePie() ? ALTO : ECHADA, 0.085f);
        if (level().isClientSide) {
            if (faltan > 0)
                lerpPositionAndRotationStep(faltan--, lx, ly, lz, lyaw, 0);
            patas();
            return;
        }
        ServerLevel l = (ServerLevel) level();
        if (nido == null) {
            discard();
            return;
        }
        ServerPlayer p = piloto();
        entityData.set(DE_PIE, p != null);
        for (int i = 0; i < 40 && !recoge.isEmpty(); i++) {
            BlockPos q = recoge.remove(recoge.size() - 1);
            if (l.isLoaded(q) && l.getBlockState(q).is(EnjambreBlocks.MANTO.get()))
                l.removeBlock(q, false);
        }
        mover(l, p);
        if (espera > 0)
            espera--;
        if (golpe != null && --cae <= 0)
            pegar(l, p);
        nido.andar();
        if (p != null) {
            Cuerpo c = Cuerpo.alien(p);
            if (c != null && tickCount % 5 == 0 && nido.masa > 1 && c.masa < c.max() - 0.5f) {
                float n = Math.min(Math.min(nido.nivel, nido.masa), c.max() - c.masa);
                nido.masa -= n;
                c.ganar(n);
            }
        }
        cuenta++;
        for (int i = 0; i < cargas.size(); i++)
            trabajar(l, p, cargas.get(i).que, i);
        if (tickCount % 10 == 0)
            contar();
    }

    private void mover(ServerLevel l, @Nullable ServerPlayer p) {
        float ade = 0, lado = 0;
        if (p != null && alto > ALTO - 0.6f) {
            ade = Mth.clamp(p.zza * 1.1f, -1, 1);
            lado = Mth.clamp(p.xxa * 1.1f, -1, 1);
        }
        boolean quiere = Math.abs(ade) > 0.01f || Math.abs(lado) > 0.01f;
        if (quiere && !nido.gastar(FE)) {
            // sin energía, tira de la masa
            if (nido.masa > 5)
                nido.masa -= 0.02f;
            else {
                quiere = false;
                ade = lado = 0;
                if (p != null && tickCount % 60 == 0)
                    p.displayClientMessage(net.minecraft.network.chat.Component.translatable("andante.voltaje_enjambre.seca").withStyle(net.minecraft.ChatFormatting.GOLD), true);
            }
        }
        if (quiere && p != null)
            setYRot(Mth.approachDegrees(getYRot(), p.getYRot(), Mth.clamp(Math.abs(Mth.wrapDegrees(p.getYRot() - getYRot())) * 0.08f, 0.3f, 2.6f)));
        double v = nido.nivel >= 5 ? 0.42 : 0.34, a = getYRot() * Mth.DEG_TO_RAD, f = ade > 0 ? ade * v : ade * v * 0.55, s = lado * v * 0.6;
        vx = Mth.lerp(0.08, vx, -Math.sin(a) * f + Math.cos(a) * s);
        vz = Mth.lerp(0.08, vz, Math.cos(a) * f + Math.sin(a) * s);
        if (!quiere && vx * vx + vz * vz < 1e-5)
            vx = vz = 0;
        double x = getX() + vx, z = getZ() + vz, y = getY();
        // se apoya en lo que pisan las patas, y lo de en medio no le llega a la panza
        double media = 0, medio = suelo(x, z);
        boolean sabe = l.hasChunkAt(BlockPos.containing(x + Math.signum(vx) * 9, y, z + Math.signum(vz) * 9));
        for (int i = 0; i < PATAS; i++) {
            Vec3 q = casa(i);
            media += suelo(q.x + vx, q.z + vz) / PATAS;
        }
        for (int i = 0; i < 4; i++)
            medio = Math.max(medio, suelo(x + (i - 1.5) * 1.6, z + (i % 2 - 0.5) * 4));
        double quiereY = alto > ECHADA + 1 ? Math.max(media, medio - 2.6) : suelo(x, z);
        if (!sabe || medio - y > 11 || y - media > 30) {
            vx = vz = 0;
            x = getX();
            z = getZ();
        }
        y = Mth.approach((float) (quiereY - y), 0, (float) Math.max(0.04, Math.min(0.3, Math.abs(quiereY - y) * 0.12)));
        setPos(x, quiereY - y, z);
        setDeltaMovement(vx, 0, vz);
        if (p != null && vx * vx + vz * vz > 0.01 && Math.hypot(getX() - salida.x, getZ() - salida.z) > 400)
            Logros.dar(p, "andante_lejos");
        if (salida == Vec3.ZERO)
            salida = position();
    }

    private Vec3 salida = Vec3.ZERO;

    /** Lo que hace cada edificio mientras andan. */
    private void trabajar(ServerLevel l, @Nullable ServerPlayer p, Edificio que, int i) {
        switch (que) {
            case EXTRACTOR -> {
                // la raíz va rascando por donde pasan
                if ((cuenta + i * 17) % 80 != 0 || vx * vx + vz * vz < 0.01 || !nido.gastar(800))
                    return;
                Mineral m = Mineral.TODO.hondo(l) ? Mineral.TODO.saca(l, random) : null;
                if (m == null)
                    return;
                nido.recibe(m.pila());
                l.sendParticles(EnjambreRegistro.CHISPA.get(), getX(), getY() + 0.3, getZ(), 14, 0.8, 0.2, 0.8, 0.05);
            }
            case ESCUPIDOR, TENTACULO -> {
                boolean lejos = que == Edificio.ESCUPIDOR;
                if ((cuenta + i * 7) % (lejos ? 16 : 24) != 0 || nido.masa < 8)
                    return;
                double r = lejos ? 24 : 9;
                LivingEntity v = null;
                for (LivingEntity x : l.getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(r, 14, r), x -> x instanceof Enemy && x.isAlive() && !x.isAlliedTo(this)))
                    if ((v == null || x.distanceToSqr(this) < v.distanceToSqr(this)) && Cuerpo.alien(x) == null)
                        v = x;
                if (v == null)
                    return;
                nido.masa -= 1.5f;
                Red.efecto(l, lejos ? Red.RAYO : Red.PINCHO, this, lejos ? v.getBoundingBox().getCenter() : v.position(), 1, color());
                v.invulnerableTime = 0;
                v.hurt(p == null ? l.damageSources().magic() : l.damageSources().indirectMagic(this, p), lejos ? 10 : 16);
                l.playSound(null, blockPosition(), lejos ? EnjambreRegistro.SON_TENTACULO.get() : EnjambreRegistro.SON_PINCHO.get(), SoundSource.BLOCKS, 1, lejos ? 1.5f : 0.9f);
            }
            default -> {
            }
        }
    }

    // ------------------------------------------------------------------ el pisotón

    /** Su piloto le manda clavar una pata donde mira. */
    public void pisar(ServerPlayer p) {
        if (espera > 0 || p != piloto() || alto < ALTO - 0.6f || nido == null || nido.masa < 3)
            return;
        espera = ENFRIA;
        nido.masa -= 1;
        Vec3 ojo = p.getEyePosition(), mira = p.getLookAngle();
        // donde mira, pero delante y al alcance de una pata
        double lejos = mira.y < -0.05 ? Math.min(40, (ojo.y - getY()) / -mira.y) : 40;
        Vec3 v = ojo.add(mira.scale(lejos)).subtract(position());
        double d = Math.max(0.1, v.horizontalDistance()), r = Mth.clamp(d, 6.5, 12);
        double x = getX() + v.x / d * r, z = getZ() + v.z / d * r;
        golpe = new Vec3(x, suelo(x, z), z);
        cae = 7;
        Red.efecto((ServerLevel) level(), Red.PISA, this, golpe, 1, color());
    }

    private void pegar(ServerLevel l, @Nullable ServerPlayer p) {
        Vec3 g = golpe;
        golpe = null;
        if (g == null)
            return;
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(g, g).inflate(4, 3, 4), x -> x.isAlive() && !hasPassenger(x) && (p == null ? x instanceof Enemy : Ataques.vale(p, x)))) {
            double d = v.position().distanceTo(g);
            if (d > 4.5)
                continue;
            v.invulnerableTime = 0;
            v.hurt(p == null ? l.damageSources().generic() : l.damageSources().mobAttack(p), (float) (DANO * (1.1 - d / 6)));
            Vec3 e = v.position().subtract(g).multiply(1, 0, 1);
            e = e.length() < 0.1 ? Vec3.ZERO : e.normalize().scale(0.8);
            v.setDeltaMovement(e.x, 0.6, e.z);
            v.hurtMarked = true;
        }
        BlockState st = l.getBlockState(BlockPos.containing(g).below());
        if (!st.isAir())
            l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, st), g.x, g.y + 0.2, g.z, 60, 1.6, 0.2, 1.6, 0.25);
        l.playSound(null, BlockPos.containing(g), EnjambreRegistro.SON_MARTILLO.get(), SoundSource.PLAYERS, 1.6f, 0.7f);
        Red.efecto(l, Red.MARTILLO, this, g, 2, color());
    }

    // ------------------------------------------------------------------ las patas (en el juego de cada uno)

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int pasos) {
        lx = x;
        ly = y;
        lz = z;
        lyaw = yaw;
        faltan = 3;
    }

    /** La pata de delante que esté más cerca se levanta y cae ahí. */
    public void golpea(Vec3 a) {
        int mejor = 0;
        for (int i = 0; i < PATAS; i++)
            if (pie[i] != null && (pie[mejor] == null || pie[i].distanceToSqr(a) < pie[mejor].distanceToSqr(a)))
                mejor = i;
        if (pie[mejor] == null)
            return;
        sale[mejor] = pie[mejor];
        llega[mejor] = a;
        paso[mejor] = 0;
        dura[mejor] = 7;
    }

    private void patas() {
        cabeceoAntes = cabeceo;
        ladeoAntes = ladeo;
        andaAntes = anda;
        anda += (float) Math.hypot(getX() - xo, getZ() - zo);
        double mx = getX() - xo, mz = getZ() - zo;
        boolean[] aire = new boolean[2];
        for (int i = 0; i < PATAS; i++)
            if (pie[i] != null && paso[i] < dura[i])
                aire[i % 2] = true;
        double dl = 0, at = 0, de = 0, iz = 0;
        for (int i = 0; i < PATAS; i++) {
            Vec3 c = casa(i);
            if (pie[i] == null || pie[i].distanceToSqr(getX(), getY(), getZ()) > 30 * 30) {
                pie[i] = pieAntes[i] = llega[i] = new Vec3(c.x, suelo(c.x, c.z), c.z);
                paso[i] = dura[i] = PASO;
            }
            pieAntes[i] = pie[i];
            if (paso[i] < dura[i]) {
                // por el aire: sube, avanza y se clava
                float q = (float) ++paso[i] / dura[i], s = q * q * (3 - 2 * q), sube = dura[i] < PASO ? 3.6f : 1.5f + (float) Math.min(2, Math.abs(llega[i].y - sale[i].y) * 0.5);
                if (dura[i] >= PASO)
                    // sigue apuntando a donde le toca, por si han cambiado de idea
                    llega[i] = llega[i].lerp(new Vec3(c.x + mx * 6, suelo(c.x + mx * 6, c.z + mz * 6), c.z + mz * 6), 0.25);
                pie[i] = sale[i].lerp(llega[i], s).add(0, sube * 4 * q * (1 - q) * (dura[i] < PASO ? 1.3f - 0.6f * q : 1), 0);
                if (paso[i] >= dura[i]) {
                    pie[i] = llega[i];
                    alPisar.cae(this, pie[i], dura[i] < PASO);
                }
            } else {
                double lejos = Math.hypot(pie[i].x - c.x, pie[i].z - c.z);
                if (lejos > 1.7 && !aire[1 - i % 2] || lejos > 4.5) {
                    sale[i] = pie[i];
                    llega[i] = new Vec3(c.x + mx * 8, suelo(c.x + mx * 8, c.z + mz * 8), c.z + mz * 8);
                    paso[i] = 0;
                    dura[i] = PASO;
                    aire[i % 2] = true;
                }
            }
            double h = (pie[i].y - getY()) / PATAS;
            dl += h * Mth.cos(ANGULO[i]) * 2;
            iz += h * Mth.sin(ANGULO[i]) * 2;
        }
        cabeceo = Mth.lerp(0.12f, cabeceo, (float) Mth.clamp(-dl / PISA, -0.16, 0.16));
        ladeo = Mth.lerp(0.12f, ladeo, (float) Mth.clamp(iz / PISA, -0.16, 0.16));
    }

    // ------------------------------------------------------------------ guardarse

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
        if (dueno != null)
            t.putUUID("Dueno", dueno);
        if (nido != null)
            t.put("Nido", nido.saveWithoutMetadata(registryAccess()));
        ListTag l = new ListTag();
        for (Carga c : cargas) {
            CompoundTag x = new CompoundTag();
            x.putString("Que", c.que.id());
            x.putLong("Sitio", c.d.asLong());
            x.put("Dentro", c.dentro);
            x.putIntArray("Hijas", c.hijas);
            l.add(x);
        }
        t.put("Cargas", l);
        t.putFloat("Alto", alto);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
        dueno = t.hasUUID("Dueno") ? t.getUUID("Dueno") : null;
        cargas.clear();
        for (Tag k : t.getList("Cargas", Tag.TAG_COMPOUND)) {
            CompoundTag x = (CompoundTag) k;
            for (Edificio e : Edificio.TODOS)
                if (e.id().equals(x.getString("Que")))
                    cargas.add(new Carga(e, BlockPos.of(x.getLong("Sitio")), x.getCompound("Dentro"), x.getIntArray("Hijas")));
        }
        alto = altoAntes = t.contains("Alto") ? t.getFloat("Alto") : ECHADA;
        if (t.contains("Nido")) {
            cargar(t.getCompound("Nido"));
            contar();
        }
    }
}
