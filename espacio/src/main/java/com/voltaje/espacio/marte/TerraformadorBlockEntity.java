package com.voltaje.espacio.marte;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.AparatoBlockEntity;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.cohete.Logro;
import com.voltaje.espacio.gigante.GiganteBlock;
import com.voltaje.espacio.gigante.PiezaBlockEntity;
import com.voltaje.espacio.luna.SueloLunar;
import com.voltaje.espacio.oxigeno.GeneradorOxigenoBlockEntity;
import com.voltaje.espacio.oxigeno.Oxigeno;
import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * El terraformador: con energía, agua (o hielo) y materia vegetal va cambiando Marte columna a columna, de dentro afuera. El polvo se
 * vuelve hierba, salen lagos, flores y árboles, y llegan animales. Dentro de lo que lleva hecho hay aire mientras le llegue energía; lo
 * verde se queda para siempre.
 */
public class TerraformadorBlockEntity extends AparatoBlockEntity implements PiezaBlockEntity.Entradas {

    public static final int CAPACIDAD = 2_000_000, ENTRA = 40_000, TANQUE = 32_000, BIOMASA = 2_000, MAXIMO = 48, MINIMO = 8;
    /** Lo que gasta por tick en mantener el aire, y lo que cuesta cada columna. */
    public static final int AIRE = 500, FE = 6_000, AGUA = 20, BIO = 1;
    /** Los ticks por columna. */
    private static final int RITMO = 4;
    /** Lo que se puede volver tierra. */
    public static final TagKey<Block> FERTIL = TagKey.create(Registries.BLOCK, VoltajeEspacio.rl("terraformable"));
    public static final ResourceKey<Biome> VERDE = ResourceKey.create(Registries.BIOME, VoltajeEspacio.rl("marte_verde"));

    /** Todas las columnas del círculo más grande, de la más cercana a la más lejana. */
    private static final short[] ORDEN = ordenar();
    private static final List<EntityType<? extends Animal>> ANIMALES = List.of(EntityType.COW, EntityType.SHEEP, EntityType.CHICKEN, EntityType.PIG, EntityType.RABBIT, EntityType.HORSE, EntityType.FOX, EntityType.BEE);

    private final FluidTank agua = new FluidTank(TANQUE, f -> f.is(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final ItemStackHandler entrada = new ItemStackHandler(3) {
        @Override
        public boolean isItemValid(int hueco, ItemStack s) {
            return GeneradorOxigenoBlockEntity.derretir(s) > 0 || biomasa(s) > 0;
        }

        @Override
        protected void onContentsChanged(int hueco) {
            setChanged();
        }
    };
    private int bio = 0, avance = 0, tope = MAXIMO;
    private boolean lagos = true, arboles = true, senal = false, demo = false;
    /** Los trozos de mundo a los que les falta cambiar el bioma, y el radio que llevaban la última vez. */
    private final Set<Long> porPintar = new HashSet<>();
    private int pintado = 0;
    /** Lo que han girado los anillos, en grados. */
    public float giro = 0, giroAntes = 0;

    public TerraformadorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACIDAD, ENTRA);
    }

    private static short[] ordenar() {
        List<int[]> l = new ArrayList<>();
        for (int x = -MAXIMO; x <= MAXIMO; x++)
            for (int z = -MAXIMO; z <= MAXIMO; z++)
                if (x * x + z * z <= MAXIMO * MAXIMO)
                    l.add(new int[] { x, z });
        // de dentro afuera, con el borde algo desordenado para que no crezca como un compás
        l.sort((a, b) -> Double.compare(lejos(a[0], a[1]), lejos(b[0], b[1])));
        short[] o = new short[l.size()];
        for (int i = 0; i < o.length; i++)
            o[i] = (short) (l.get(i)[0] + 64 << 8 | l.get(i)[1] + 64);
        return o;
    }

    private static double lejos(int x, int z) {
        return Math.sqrt(x * x + z * z) + 1.4 * SueloLunar.parte(SueloLunar.mezcla(x * 341873128712L ^ z * 132897987541L), 0);
    }

    /** Las columnas que caben en ese radio. */
    private static int columnas(int radio) {
        return Math.min(ORDEN.length, (int) Math.round(Math.PI * radio * radio));
    }

    /** Lo que da ese objeto de materia vegetal, o 0. */
    public static int biomasa(ItemStack s) {
        return s.is(Items.BONE_MEAL) ? 12 : Math.round(ComposterBlock.getValue(s) * 20);
    }

    // ------------------------------------------------------------------ lo que se ve en su pantalla

    /** Los bloques que lleva hechos desde el centro. */
    public int radio() {
        return (int) Math.round(Math.sqrt(avance / Math.PI));
    }

    public float hecho() {
        return Math.min(1, avance / (float) columnas(tope));
    }

    public boolean acabado() {
        return avance >= columnas(tope);
    }

    public int agua() {
        return agua.getFluidAmount();
    }

    public int bio() {
        return bio;
    }

    public int tope() {
        return tope;
    }

    public boolean lagos() {
        return lagos;
    }

    public boolean arboles() {
        return arboles;
    }

    /** Qué hace, o qué le falta. */
    public String que() {
        if (!Marte.es(level))
            return "Solo funciona en Marte";
        if (parada())
            return "Parado por la señal de redstone";
        if (fe() < AIRE)
            return "Le falta energía";
        if (acabado())
            return "Terminado: mantiene el aire";
        if (fe() < FE)
            return "Le falta energía para seguir";
        if (agua() < AGUA)
            return "Le falta agua: cubos, tuberías o hielo";
        if (bio < BIO)
            return "Le faltan plantas: hojas, semillas, comida...";
        return "Creciendo";
    }

    /** Para las escenas de ayuda: va creciendo sin que le falte de nada. */
    public void demoAvance(int n) {
        avance = Math.clamp(n, 0, ORDEN.length);
        demo = true;
    }

    public boolean crece() {
        return demo ? enMarcha() : enMarcha() && !acabado() && fe() >= FE && agua() >= AGUA && bio >= BIO;
    }

    @Override
    public boolean parada() {
        return senal;
    }

    // ------------------------------------------------------------------ el trabajo

    @Override
    public void tick() {
        if (level != null && !level.isClientSide && ticks % 8 == 0 && getBlockState().getBlock() instanceof GiganteBlock<?> g)
            senal = g.senal(level, worldPosition, getBlockState());
        super.tick();
        giroAntes = giro;
        giro += 2.4f * fuerza;
        if (level == null || !marcha)
            return;
        // el aire: también en el juego del jugador, para que su casco lo sepa
        Oxigeno.ZONAS.apuntar(level, worldPosition, Math.max(7, radio() + 3), 1);
        if (level.isClientSide)
            adornar();
    }

    @Override
    protected boolean trabajar(ServerLevel server) {
        if (ticks % 5 == 0)
            masticar();
        if (!Marte.es(server) || !gastar(AIRE))
            return false;
        VoltajeSonidos.cada(server, worldPosition.above(4), EspacioRegistro.SON_TERRAFORMADOR, 80, 1.6f, 1);
        if (ticks % RITMO == 0 && !acabado() && fe() >= FE && agua() >= AGUA && bio >= BIO)
            crecer(server);
        if (!porPintar.isEmpty() && (radio() >= pintado + 3 || ticks % 400 == 0 || acabado()))
            pintar(server);
        if (ticks % 100 == 0)
            for (ServerPlayer p : server.getEntitiesOfClass(ServerPlayer.class, new AABB(worldPosition).inflate(radio() + 2))) {
                if (radio() >= 8)
                    Logro.dar(p, "terraformador");
                if (radio() >= MAXIMO - 1)
                    Logro.dar(p, "marte_verde");
            }
        return true;
    }

    /** Derrite el hielo y tritura las plantas que tenga esperando. */
    private void masticar() {
        for (int i = 0; i < entrada.getSlots(); i++) {
            ItemStack s = entrada.getStackInSlot(i);
            int mb = GeneradorOxigenoBlockEntity.derretir(s), b = biomasa(s);
            if (mb > 0 && agua.getSpace() >= mb) {
                agua.fill(new FluidStack(Fluids.WATER, mb), IFluidHandler.FluidAction.EXECUTE);
                entrada.extractItem(i, 1, false);
            } else if (b > 0 && bio + b <= BIOMASA) {
                bio += b;
                entrada.extractItem(i, 1, false);
            }
        }
    }

    private void crecer(ServerLevel server) {
        int x = worldPosition.getX() + (ORDEN[avance] >> 8) - 64, z = worldPosition.getZ() + (ORDEN[avance] & 255) - 64;
        // sin cargar no se puede: espera a que haya alguien cerca
        if (!server.isLoaded(new BlockPos(x - 8, worldPosition.getY(), z - 8)) || !server.isLoaded(new BlockPos(x + 8, worldPosition.getY(), z + 8)))
            return;
        avance++;
        if (columna(server, x, z)) {
            energia.consume(FE);
            agua.drain(AGUA, IFluidHandler.FluidAction.EXECUTE);
            bio -= BIO;
        }
        porPintar.add(ChunkPos.asLong(x >> 4, z >> 4));
        if (avance % 260 == 0 && radio() > 6)
            traer(server, x, z);
        setChanged();
    }

    /** Una columna del suelo. Lo que no sea terreno de Marte (una casa, por ejemplo) ni lo toca. */
    private boolean columna(ServerLevel l, int x, int z) {
        BlockPos p = suelo(l, x, z);
        if (p == null)
            return false;
        RandomSource r = l.random;
        double d = Math.sqrt(p.distToCenterSqr(worldPosition.getX() + 0.5, p.getY() + 0.5, worldPosition.getZ() + 0.5));
        double hoya = charca(x, z);
        if (lagos && d > 6 && hoya > 0.66 && cabe(l, p)) {
            boolean hondo = hoya > 0.73 && cabe(l, p.below()), masHondo = hondo && hoya > 0.81 && cabe(l, p.below(2));
            BlockPos fondo = p.below(masHondo ? 3 : hondo ? 2 : 1);
            l.setBlock(fondo, (r.nextInt(3) == 0 ? Blocks.CLAY : Blocks.SAND).defaultBlockState(), Block.UPDATE_CLIENTS);
            for (BlockPos q = fondo.above(); q.getY() <= p.getY(); q = q.above())
                l.setBlock(q, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL);
            if (masHondo && r.nextInt(4) == 0)
                l.setBlock(fondo.above(), Blocks.SEAGRASS.defaultBlockState(), Block.UPDATE_ALL);
            l.sendParticles(ParticleTypes.SPLASH, x + 0.5, p.getY() + 1.1, z + 0.5, 8, 0.3, 0.1, 0.3, 0);
            return true;
        }
        boolean orilla = lagos && d > 5 && hoya > 0.625;
        l.setBlock(p, (orilla ? Blocks.SAND : Blocks.GRASS_BLOCK).defaultBlockState(), Block.UPDATE_CLIENTS);
        for (int i = 1; i < 4; i++)
            if (l.getBlockState(p.below(i)).is(FERTIL))
                l.setBlock(p.below(i), (orilla ? Blocks.SANDSTONE : Blocks.DIRT).defaultBlockState(), Block.UPDATE_CLIENTS);
        l.sendParticles(ParticleTypes.HAPPY_VILLAGER, x + 0.5, p.getY() + 1.2, z + 0.5, 3, 0.3, 0.2, 0.3, 0);
        BlockPos sobre = p.above();
        if (!l.getBlockState(sobre).isAir())
            return true;
        if (orilla) {
            if (r.nextInt(3) == 0 && Blocks.SUGAR_CANE.defaultBlockState().canSurvive(l, sobre))
                l.setBlock(sobre, Blocks.SUGAR_CANE.defaultBlockState(), Block.UPDATE_CLIENTS);
            return true;
        }
        int n = r.nextInt(100);
        if (arboles && n < 2 && d > 5)
            arbol(l, r, sobre);
        else if (n < 34)
            l.setBlock(sobre, (r.nextInt(6) == 0 ? Blocks.FERN : Blocks.SHORT_GRASS).defaultBlockState(), Block.UPDATE_CLIENTS);
        else if (n < 41)
            l.setBlock(sobre, FLORES[(int) (charca(x + 500, z - 300) * 31) % FLORES.length].defaultBlockState(), Block.UPDATE_CLIENTS);
        else if (n < 43 && l.getBlockState(sobre.above()).isAir())
            DoublePlantBlock.placeAt(l, (r.nextBoolean() ? Blocks.TALL_GRASS : Blocks.PEONY).defaultBlockState(), sobre, Block.UPDATE_CLIENTS);
        if (r.nextInt(12) == 0)
            l.playSound(null, sobre, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 0.5f, 0.8f + r.nextFloat() * 0.4f);
        return true;
    }

    private static final Block[] FLORES = { Blocks.POPPY, Blocks.DANDELION, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.AZURE_BLUET, Blocks.ALLIUM, Blocks.PINK_TULIP, Blocks.LILY_OF_THE_VALLEY };

    /** El bloque de arriba del todo de esa columna, si es terreno. */
    @Nullable
    private BlockPos suelo(ServerLevel l, int x, int z) {
        BlockPos p = new BlockPos(x, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z);
        for (int i = 0; i < 12 && (l.getBlockState(p).is(BlockTags.LOGS) || l.getBlockState(p).is(BlockTags.LEAVES) || l.getBlockState(p).canBeReplaced()); i++)
            p = p.below();
        return Math.abs(p.getY() - worldPosition.getY()) <= 30 && l.getBlockState(p).is(FERTIL) ? p : null;
    }

    /** Si ahí el agua no se sale: suelo debajo y a los cuatro lados. */
    private static boolean cabe(ServerLevel l, BlockPos p) {
        if (!l.getBlockState(p).is(FERTIL) || !firme(l, p.below()))
            return false;
        for (Direction d : Direction.Plane.HORIZONTAL)
            if (!firme(l, p.relative(d)))
                return false;
        return true;
    }

    private static boolean firme(ServerLevel l, BlockPos p) {
        BlockState st = l.getBlockState(p);
        return st.is(Blocks.WATER) || st.isSolidRender(l, p);
    }

    /** De 0 a 1: manchas redondeadas de unos diez bloques, para los lagos y para que las flores vayan por corros. */
    private double charca(int x, int z) {
        double g = 13, u = x / g, v = z / g;
        int i = Mth.floor(u), j = Mth.floor(v);
        double a = Mth.smoothstep(u - i), b = Mth.smoothstep(v - j);
        return Mth.lerp(b, Mth.lerp(a, punto(i, j), punto(i + 1, j)), Mth.lerp(a, punto(i, j + 1), punto(i + 1, j + 1)));
    }

    private double punto(int i, int j) {
        return SueloLunar.parte(SueloLunar.mezcla(worldPosition.asLong() ^ i * 341873128712L ^ j * 132897987541L), 1);
    }

    private static void arbol(ServerLevel l, RandomSource r, BlockPos p) {
        int n = r.nextInt(100);
        ResourceKey<ConfiguredFeature<?, ?>> que = n < 38 ? TreeFeatures.OAK_BEES_005 : n < 60 ? TreeFeatures.BIRCH : n < 74 ? TreeFeatures.FANCY_OAK : n < 88 ? TreeFeatures.CHERRY : TreeFeatures.SPRUCE;
        l.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getHolder(que).ifPresent(h -> h.value().place(l, l.getChunkSource().getGenerator(), r, p));
    }

    /** Llega una pareja de animales, hasta que haya bastantes. */
    private void traer(ServerLevel l, int x, int z) {
        AABB caja = new AABB(worldPosition).inflate(radio() + 8, 40, radio() + 8);
        if (l.getEntitiesOfClass(Animal.class, caja).size() >= 14)
            return;
        // un sitio que ya esté verde, a medio camino
        BlockPos p = new BlockPos((x + worldPosition.getX()) / 2 + l.random.nextInt(5) - 2, 0, (z + worldPosition.getZ()) / 2 + l.random.nextInt(5) - 2);
        p = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p);
        if (!l.getBlockState(p.below()).is(Blocks.GRASS_BLOCK))
            return;
        EntityType<? extends Animal> cual = ANIMALES.get(l.random.nextInt(ANIMALES.size()));
        for (int i = 0; i < 2; i++)
            if (cual.spawn(l, p, MobSpawnType.EVENT) instanceof Animal a)
                a.setPersistenceRequired();
        l.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 0.8, p.getZ() + 0.5, 24, 0.8, 0.6, 0.8, 0);
    }

    /** El bioma: el cielo se vuelve azul, y la hierba, verde. */
    private void pintar(ServerLevel l) {
        pintado = radio();
        Holder<Biome> verde = l.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(VERDE);
        double r2 = Mth.square(pintado + 1.5);
        List<ChunkAccess> cambiados = new ArrayList<>();
        // el borde se lleva por delante también los trozos de al lado
        int c0 = worldPosition.getX() - pintado - 2 >> 4, c1 = worldPosition.getX() + pintado + 2 >> 4, d0 = worldPosition.getZ() - pintado - 2 >> 4, d1 = worldPosition.getZ() + pintado + 2 >> 4;
        for (int cx = c0; cx <= c1; cx++)
            for (int cz = d0; cz <= d1; cz++) {
                if (!l.hasChunk(cx, cz) || !porPintar.contains(ChunkPos.asLong(cx, cz)))
                    continue;
                ChunkAccess c = l.getChunk(cx, cz);
                c.fillBiomesFromNoise((qx, qy, qz, s) -> Mth.square(qx * 4 + 2 - worldPosition.getX()) + Mth.square(qz * 4 + 2 - worldPosition.getZ()) <= r2 ? verde : c.getNoiseBiome(qx, qy, qz),
                        l.getChunkSource().randomState().sampler());
                c.setUnsaved(true);
                cambiados.add(c);
            }
        porPintar.clear();
        l.getChunkSource().chunkMap.resendBiomesForChunks(cambiados);
    }

    // ------------------------------------------------------------------ lo que se ve

    /** La copa echa vaho y semillas que se van con el viento. */
    private void adornar() {
        RandomSource r = level.random;
        Vec3 c = worldPosition.getBottomCenter().add(0, 7.1, 0);
        if (ticks % 2 == 0)
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, c.x + r.nextGaussian() * 0.3, c.y, c.z + r.nextGaussian() * 0.3, r.nextGaussian() * 0.012, 0.09, r.nextGaussian() * 0.012);
        if (!crece())
            return;
        for (int i = 0; i < 2; i++) {
            double a = r.nextDouble() * Math.PI * 2, v = 0.06 + r.nextDouble() * 0.12;
            level.addParticle(ParticleTypes.CHERRY_LEAVES, true, c.x + Math.cos(a) * 0.8, c.y + 0.3, c.z + Math.sin(a) * 0.8, Math.cos(a) * v, 0.1, Math.sin(a) * v);
            level.addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, true, c.x + r.nextGaussian() * 6, c.y - r.nextDouble() * 5, c.z + r.nextGaussian() * 6, 0, 0, 0);
        }
    }

    // ------------------------------------------------------------------ lo que se le echa

    @Override
    public IItemHandler objetos() {
        return entrada;
    }

    @Override
    public IFluidHandler fluidos() {
        return agua;
    }

    public ItemStack espera(int i) {
        return entrada.getStackInSlot(i);
    }

    @Override
    public boolean darle(Player p, InteractionHand mano, ItemStack s) {
        if (FluidUtil.getFluidHandler(s.copyWithCount(1)).isPresent())
            return level.isClientSide || FluidUtil.interactWithFluidHandler(p, mano, agua);
        if (!entrada.isItemValid(0, s))
            return false;
        if (level.isClientSide)
            return true;
        ItemStack sobra = s.copy();
        for (int i = 0; i < entrada.getSlots() && !sobra.isEmpty(); i++)
            sobra = entrada.insertItem(i, sobra, false);
        if (sobra.getCount() < s.getCount())
            level.playSound(null, worldPosition, SoundEvents.COMPOSTER_FILL_SUCCESS, SoundSource.BLOCKS, 1, 0.9f);
        if (!p.isCreative())
            p.setItemInHand(mano, sobra);
        sendData();
        return true;
    }

    @Override
    public void ajustar(Player p, int campo, int valor) {
        if (campo == 0)
            tope = Mth.clamp(valor, MINIMO, MAXIMO);
        else if (campo == 1)
            lagos = valor != 0;
        else if (campo == 2)
            arboles = valor != 0;
        setChanged();
        sendData();
    }

    @Override
    public void alRomper() {
        for (int i = 0; i < entrada.getSlots(); i++)
            Block.popResource(level, worldPosition, entrada.getStackInSlot(i));
        Oxigeno.ZONAS.quitar(level, worldPosition);
        if (level instanceof ServerLevel l && !porPintar.isEmpty())
            pintar(l);
    }

    @Override
    public String nombre() {
        return "Terraformador";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    " + que()).withStyle(crece() || acabado() && enMarcha() ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        t.add(Component.literal("    Radio: " + radio() + " de " + tope + " bloques").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("    Agua: " + agua() + " mB · Plantas: " + bio).withStyle(ChatFormatting.GRAY));
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Agua", agua.writeToNBT(registries, new CompoundTag()));
        tag.put("Entrada", entrada.serializeNBT(registries));
        tag.putInt("Bio", bio);
        tag.putInt("Avance", avance);
        tag.putInt("Tope", tope);
        tag.putBoolean("Lagos", lagos);
        tag.putBoolean("Arboles", arboles);
        tag.putBoolean("Senal", senal);
        if (!clientPacket)
            tag.putLongArray("PorPintar", porPintar.stream().mapToLong(Long::longValue).toArray());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        agua.readFromNBT(registries, tag.getCompound("Agua"));
        if (tag.contains("Entrada"))
            entrada.deserializeNBT(registries, tag.getCompound("Entrada"));
        bio = tag.getInt("Bio");
        avance = Math.clamp(tag.getInt("Avance"), 0, ORDEN.length);
        tope = tag.contains("Tope") ? tag.getInt("Tope") : MAXIMO;
        lagos = !tag.contains("Lagos") || tag.getBoolean("Lagos");
        arboles = !tag.contains("Arboles") || tag.getBoolean("Arboles");
        senal = tag.getBoolean("Senal");
        if (!clientPacket) {
            porPintar.clear();
            Arrays.stream(tag.getLongArray("PorPintar")).forEach(porPintar::add);
        }
    }
}
