package com.voltaje.espacio.venus;

import java.util.List;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Las órdenes de prueba de Venus: /voltaje_espacio venus ... Las usa el servidor de pruebas; para jugar no hacen falta. */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class PruebaVenus {

    /** Dónde sale el cohete de la prueba: la ciudad es la que le toque a él. */
    private static final int X = 366, Z = 346;
    private static BlockPos pista = BlockPos.ZERO;
    private static BlockPos obra = BlockPos.ZERO;
    private static double globoAntes;

    private PruebaVenus() {
    }

    @SubscribeEvent
    public static void ordenes(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(VoltajeEspacio.MOD_ID).requires(s -> s.hasPermission(2)).then(Commands.literal("venus")
                .then(Commands.literal("preparar").executes(c -> preparar(venus(c.getSource()))))
                .then(Commands.literal("mirar").executes(c -> mirar(venus(c.getSource()))))
                .then(Commands.literal("fin").executes(c -> fin(venus(c.getSource()))))
                // a la ciudad más cercana
                .then(Commands.literal("ciudad").then(Commands.argument("quien", EntityArgument.entity()).executes(c -> {
                    ServerLevel venus = venus(c.getSource());
                    Entity e = EntityArgument.getEntity(c, "quien");
                    BlockPos b = Venus.ciudad(venus, e.getBlockX(), e.getBlockZ());
                    if (b == null)
                        return 0;
                    venus.getChunk(b);
                    e.teleportTo(venus, b.getX() + 0.5, venus.getHeight(Heightmap.Types.MOTION_BLOCKING, b.getX(), b.getZ()) + 0.1, b.getZ() + 0.5, java.util.Set.of(), e.getYRot(), e.getXRot());
                    return 1;
                })))
                // delante de algo, mirándolo: a los lados, hacia arriba y hacia donde mira esa cosa
                .then(Commands.literal("ir").then(Commands.argument("quien", EntityArgument.player()).then(Commands.argument("donde", StringArgumentType.word())
                        .then(num("lado").then(num("arriba").then(num("delante").executes(c -> ir(EntityArgument.getPlayer(c, "quien"), StringArgumentType.getString(c, "donde"),
                                new Vec3(DoubleArgumentType.getDouble(c, "lado"), DoubleArgumentType.getDouble(c, "arriba"), DoubleArgumentType.getDouble(c, "delante"))))))))))
                .then(Commands.literal("subir").then(Commands.argument("quien", EntityArgument.player()).executes(c -> {
                    ServerLevel l = venus(c.getSource());
                    CabrestanteBlockEntity g = busca(l, CabrestanteBlockEntity.class, 5);
                    return g != null && g.gondola() != null && EntityArgument.getPlayer(c, "quien").startRiding(g.gondola(), true) ? 1 : 0;
                })))
                .then(Commands.literal("calor").then(Commands.argument("quien", EntityArgument.player()).executes(c -> (int) Calor.de(EntityArgument.getPlayer(c, "quien")))))
                .then(Commands.literal("despertar").executes(c -> {
                    int n = 0;
                    for (ColosoEntity o : cerca(c.getSource().getLevel(), ColosoEntity.class, BlockPos.containing(c.getSource().getPosition()), 40)) {
                        o.despertar();
                        n++;
                    }
                    return n;
                }))
                .then(Commands.literal("agrietar").executes(c -> {
                    int n = 0;
                    for (ColosoEntity o : cerca(c.getSource().getLevel(), ColosoEntity.class, BlockPos.containing(c.getSource().getPosition()), 40))
                        n += o.agrietar() ? 1 : 0;
                    return n;
                }))
                .then(Commands.literal("estado").executes(c -> {
                    for (ColosoEntity o : cerca(c.getSource().getLevel(), ColosoEntity.class, BlockPos.containing(c.getSource().getPosition()), 60))
                        return o.estado();
                    return -1;
                }))));
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, Double> num(String n) {
        return Commands.argument(n, DoubleArgumentType.doubleArg());
    }

    private static ServerLevel venus(CommandSourceStack s) {
        ServerLevel l = s.getServer().getLevel(Venus.MUNDO);
        if (pista == BlockPos.ZERO && l != null && Venus.ciudad(l, X, Z) != null)
            pista = Venus.ciudad(l, X, Z);
        return l;
    }

    private record Sitio(Vec3 pos, float giro) {
    }

    private static int ir(ServerPlayer p, String donde, Vec3 d) {
        ServerLevel l = p.server.getLevel(Venus.MUNDO);
        venus(p.server.createCommandSourceStack());
        Sitio s = sitio(l, p, donde);
        if (s == null)
            return 0;
        Vec3 a = s.pos.add(d.yRot(-s.giro * Mth.DEG_TO_RAD)), mira = s.pos.subtract(a.add(0, 1.62, 0)).add(0, 0.8, 0);
        l.getChunk(BlockPos.containing(a));
        p.teleportTo(l, a.x, a.y, a.z, (float) (Mth.atan2(-mira.x, mira.z) * Mth.RAD_TO_DEG), (float) (-Mth.atan2(mira.y, mira.horizontalDistance()) * Mth.RAD_TO_DEG));
        return 1;
    }

    private static Sitio sitio(ServerLevel l, ServerPlayer p, String donde) {
        if (donde.equals("ciudad"))
            return new Sitio(Vec3.atBottomCenterOf(pista), 0);
        if (donde.startsWith("colono")) {
            for (ColonoEntity c : cerca(l, ColonoEntity.class, pista, 90))
                if (c.oficio() == donde.charAt(6) - '0')
                    return new Sitio(c.position(), c.yBodyRot);
            return null;
        }
        if (donde.equals("cabrestante") || donde.equals("corazon")) {
            BlockEntity e = donde.equals("corazon") ? busca(l, CorazonCiudadBlockEntity.class, 4) : busca(l, CabrestanteBlockEntity.class, 5);
            return e == null ? null : new Sitio(Vec3.atBottomCenterOf(e.getBlockPos()), e instanceof CabrestanteBlockEntity g ? g.cara().toYRot() : 0);
        }
        if (donde.equals("coloso") || donde.equals("cangrejo") || donde.equals("manta")) {
            Class<? extends Mob> que = donde.equals("coloso") ? ColosoEntity.class : donde.equals("manta") ? MantaEntity.class : CangrejoEntity.class;
            for (Mob m : cerca(l, que, p.blockPosition(), 90))
                return new Sitio(m.position(), m.yBodyRot);
            return null;
        }
        BlockPos b = null;
        if (donde.endsWith("venusianas") || donde.endsWith("venusianos")) {
            var hay = l.findClosestBiome3d(h -> h.is(VoltajeEspacio.rl(donde)), pista.atY(80), 2400, 32, 64);
            b = hay == null ? null : hay.getFirst();
        } else {
            var est = l.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(VoltajeEspacio.rl(donde)).orElse(null);
            var hay = est == null ? null : l.getChunkSource().getGenerator().findNearestMapStructure(l, net.minecraft.core.HolderSet.direct(est), pista, 60, false);
            b = hay == null ? null : hay.getFirst();
        }
        return b == null ? null : new Sitio(new Vec3(b.getX() + 0.5, suelo(l, b.getX(), b.getZ()).getY() + 1, b.getZ() + 0.5), 0);
    }

    /** Lo primero sólido por debajo de las nubes. */
    private static BlockPos suelo(ServerLevel l, int x, int z) {
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos(x, Venus.NUBES - 6, z);
        while (q.getY() > 1 && l.getBlockState(q).isAir())
            q.move(0, -1, 0);
        return q.immutable();
    }

    private static void decir(ServerLevel l, boolean bien, String que) {
        l.getServer().getCommands().performPrefixedCommand(l.getServer().createCommandSourceStack(), "say " + (bien ? "OK " : "FALLO ") + que);
    }

    private static <T extends Entity> List<T> cerca(ServerLevel l, Class<T> que, BlockPos b, double r) {
        return l.getEntitiesOfClass(que, new AABB(b).inflate(r));
    }

    private static int cuenta(ServerLevel l, Block que, BlockPos a, BlockPos b) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(a, b))
            if (l.getBlockState(p).is(que))
                n++;
        return n;
    }

    private static <T extends BlockEntity> T busca(ServerLevel l, Class<T> que, int trozos) {
        for (int i = -trozos; i <= trozos; i++)
            for (int j = -trozos; j <= trozos; j++)
                for (BlockEntity e : l.getChunk((pista.getX() >> 4) + i, (pista.getZ() >> 4) + j).getBlockEntities().values())
                    if (que.isInstance(e))
                        return que.cast(e);
        return null;
    }

    private static <T extends Mob> T pon(ServerLevel l, EntityType<T> que, double x, double y, double z, boolean quieto) {
        T m = que.create(l);
        m.moveTo(x, y, z, 0, 0);
        m.setNoAi(quieto);
        m.setPersistenceRequired();
        m.addTag("venusp");
        // con esto las limpiezas de las otras pruebas no se lo llevan
        m.addTag("luna");
        l.addFreshEntity(m);
        return m;
    }

    /** Carga los trozos de la ciudad. */
    private static int preparar(ServerLevel l) {
        pista = Venus.ciudad(l, X, Z);
        decir(l, pista != null, "Venus sabe dónde están sus ciudades" + (pista == null ? "" : " (" + pista.toShortString() + ")"));
        if (pista == null)
            return 0;
        for (int i = -5; i <= 5; i++)
            for (int j = -5; j <= 5; j++)
                l.setChunkForced((pista.getX() >> 4) + i, (pista.getZ() >> 4) + j, true);
        return 1;
    }

    private static int mirar(ServerLevel l) {
        // el terreno
        int bajo = 999, alto = 0, suelos = 0;
        BlockPos llano = null;
        CabrestanteBlockEntity grua = busca(l, CabrestanteBlockEntity.class, 5);
        for (int i = -4; i <= 4; i++)
            for (int j = -4; j <= 4; j++) {
                BlockPos q = suelo(l, pista.getX() + i * 16 + 8, pista.getZ() + j * 16 + 8);
                bajo = Math.min(bajo, q.getY());
                alto = Math.max(alto, q.getY());
                if (l.getBlockState(q).is(Venus.ARDE) || l.getBlockState(q).getFluidState().is(Fluids.LAVA) || l.getBlockState(q).is(EspacioBlocks.POLVO_VENUSIANO.get())
                        || l.getBlockState(q).is(EspacioBlocks.ROCA_VENUSIANA.get()))
                    suelos++;
                // la obra, lejos de donde la góndola pone su andén
                if (l.getBlockState(q).isFaceSturdy(l, q, net.minecraft.core.Direction.UP) && (grua == null || q.distSqr(grua.getBlockPos().atY(q.getY())) > 45 * 45) && (llano == null || q.distSqr(pista.atY(q.getY())) < llano.distSqr(pista.atY(llano.getY()))))
                    llano = q.above().immutable();
            }
        decir(l, bajo >= 40 && alto < Venus.NUBES - 8 && alto - bajo >= 2, "el suelo de Venus está muy abajo (entre " + bajo + " y " + alto + ")");
        decir(l, suelos >= 50, "y es de roca que quema (" + suelos + " de 81)");
        decir(l, l.getBlockState(new BlockPos(pista.getX(), 0, pista.getZ())).is(Blocks.BEDROCK), "Venus tiene fondo");
        if (llano == null)
            llano = pista.below(100);
        obra = llano;
        // la ciudad
        CorazonCiudadBlockEntity corazon = busca(l, CorazonCiudadBlockEntity.class, 4);
        List<ColonoEntity> gente = cerca(l, ColonoEntity.class, pista, 80);
        decir(l, corazon != null && corazon.propio(), "la ciudad flotante tiene su corazón");
        decir(l, grua != null && grua.propia(), "y su cabrestante");
        decir(l, gente.size() >= 4, "en la ciudad vive gente (" + gente.size() + ")");
        int casco = cuenta(l, EspacioBlocks.SUELO_CIUDAD.get(), pista.offset(-70, -2, -70), pista.offset(70, 6, 70));
        decir(l, casco > 700, "la ciudad está entera (" + casco + " bloques de suelo)");
        boolean tratos = !gente.isEmpty();
        for (ColonoEntity g : gente)
            tratos &= g.getOffers().size() >= 4;
        decir(l, tratos, "cada uno tiene algo que vender");
        int pisable = l.getHeight(Heightmap.Types.MOTION_BLOCKING, pista.getX(), pista.getZ());
        decir(l, Math.abs(pisable - Venus.CIUDAD) <= 2, "la pista de aterrizaje está donde tiene que estar (" + pisable + ")");
        // el calor
        FakePlayer p = FakePlayerFactory.get(l, new GameProfile(java.util.UUID.fromString("5b1f2f3c-2222-4c55-9d11-0000000000aa"), "[Venus]"));
        p.setPos(llano.getX() + 0.5, 62, llano.getZ() + 0.5);
        for (EquipmentSlot h : new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET })
            p.setItemSlot(h, ItemStack.EMPTY);
        int nada = Calor.aguanta(p);
        ItemStack[] traje = { EspacioItems.CASCO.asStack(), EspacioItems.PECHERA.asStack(), EspacioItems.PANTALONES.asStack(), EspacioItems.BOTAS.asStack() };
        EquipmentSlot[] sitios = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
        for (int i = 0; i < 4; i++)
            p.setItemSlot(sitios[i], traje[i]);
        int normal = Calor.aguanta(p);
        float sube = Calor.ritmo(p);
        for (ItemStack s : traje)
            s.set(EspacioRegistro.TERMICO.get(), true);
        int termico = Calor.aguanta(p);
        decir(l, nada == Calor.NADA && normal == Calor.TRAJE && termico == Calor.TERMICO, "el traje térmico aguanta mucho más (" + nada + ", " + normal + ", " + termico + ")");
        decir(l, sube > 0 && Calor.ritmo(p) < sube / 8, "abajo el traje se calienta");
        Vec3 sitioCorazon = corazon == null ? Vec3.atCenterOf(pista) : Vec3.atCenterOf(corazon.getBlockPos());
        p.setPos(sitioCorazon.x, sitioCorazon.y, sitioCorazon.z);
        decir(l, Calor.ritmo(p) < 0 && Calor.refugiado(p), "en la ciudad se respira y se está fresco");
        // la cápsula de frío: apaga la lava y le da a un cangrejo
        l.setBlockAndUpdate(llano.offset(2, -1, 0), Blocks.LAVA.defaultBlockState());
        l.setBlockAndUpdate(llano.offset(2, 0, 0), Blocks.AIR.defaultBlockState());
        l.setBlockAndUpdate(llano.offset(-1, -1, 0), EspacioBlocks.ROCA_CUARTEADA.getDefaultState());
        CangrejoEntity c = pon(l, EspacioRegistro.CANGREJO.get(), llano.getX() + 0.5, llano.getY(), llano.getZ() + 3.5, true);
        c.hacerse(true);
        float vida = c.getHealth();
        p.setPos(llano.getX() + 0.5, llano.getY(), llano.getZ() + 0.5);
        Calor.poner(p, 80);
        CapsulaFrioItem.soltar(l, p);
        decir(l, l.getBlockState(llano.offset(2, -1, 0)).is(Blocks.BASALT) && l.getBlockState(llano.offset(-1, -1, 0)).is(EspacioBlocks.ROCA_VENUSIANA.get()), "la cápsula de frío apaga la lava");
        decir(l, c.getHealth() < vida && c.piedra(), "y congela a los cangrejos");
        Calor.poner(p, 0);
        c.discard();
        // el coloso
        for (BlockPos q : BlockPos.betweenClosed(llano.offset(-4, 0, 8), llano.offset(4, 9, 16)))
            l.setBlockAndUpdate(q, q.getY() == llano.getY() ? EspacioBlocks.ROCA_VENUSIANA.getDefaultState() : Blocks.AIR.defaultBlockState());
        ColosoEntity o = pon(l, EspacioRegistro.COLOSO.get(), llano.getX() + 0.5, llano.getY() + 1, llano.getZ() + 12.5, false);
        float antes = o.getHealth();
        o.hurt(l.damageSources().playerAttack(p), 10);
        float duro = antes - o.getHealth();
        decir(l, o.estado() != ColosoEntity.DORMIDO, "el coloso se despierta si le pegas");
        o.invulnerableTime = 0;
        boolean agrietado = o.agrietar();
        antes = o.getHealth();
        o.hurt(l.damageSources().playerAttack(p), 10);
        float blando = antes - o.getHealth();
        decir(l, agrietado && blando > duro * 2.5, "y con frío se le abre el pecho (" + duro + " de daño, y luego " + blando + ")");
        // el martillo
        Mob diana = pon(l, EntityType.IRON_GOLEM, llano.getX() + 0.5, llano.getY() + 1, llano.getZ() + 8.5, true);
        p.setPos(llano.getX() + 0.5, llano.getY(), llano.getZ() + 5.5);
        p.setYRot(0);
        l.setBlockAndUpdate(llano.offset(0, -1, 6), EspacioBlocks.ROCA_VENUSIANA.getDefaultState());
        l.setBlockAndUpdate(llano.offset(0, -1, 7), EspacioBlocks.ROCA_VENUSIANA.getDefaultState());
        for (int i = 0; i < 4; i++) {
            l.setBlockAndUpdate(llano.offset(0, i, 6), Blocks.AIR.defaultBlockState());
            l.setBlockAndUpdate(llano.offset(0, i, 7), Blocks.AIR.defaultBlockState());
        }
        int dados = MartilloVolcanicoItem.grieta(l, p);
        decir(l, dados >= 1 && diana.getHealth() < diana.getMaxHealth(), "el martillo abre una grieta de fuego (" + dados + ")");
        diana.discard();
        // en marcha: la góndola baja, el condensador bebe nubes y el globo vacío baja
        if (grua != null) {
            decir(l, grua.gondola() != null, "del cabrestante cuelga una góndola");
            grua.pedir(null, GondolaEntity.BAJA);
        }
        BlockPos nube = condensador();
        l.setBlockAndUpdate(nube, EspacioBlocks.CONDENSADOR.getDefaultState());
        if (l.getBlockEntity(nube) instanceof CondensadorBlockEntity d)
            energia(l, d);
        GloboEntity g = EspacioRegistro.GLOBO.get().create(l);
        g.moveTo(nube.getX() + 10.5, 214, nube.getZ() + 0.5, 0, 0);
        g.setEnergia(100_000);
        g.addTag("venusp");
        g.addTag("luna");
        l.addFreshEntity(g);
        globoAntes = g.getY();
        MantaEntity manta = pon(l, EspacioRegistro.MANTA.get(), nube.getX() + 0.5, 222, nube.getZ() - 14.5, false);
        manta.addTag("venusm");
        return 1;
    }

    private static BlockPos condensador() {
        return new BlockPos(pista.getX() - 60, 194, pista.getZ() - 60);
    }

    private static void energia(ServerLevel l, CondensadorBlockEntity d) {
        var e = l.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, d.getBlockPos(), null);
        for (net.minecraft.core.Direction k : net.minecraft.core.Direction.values())
            if (e == null)
                e = l.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, d.getBlockPos(), k);
        for (int i = 0; e != null && i < 40; i++)
            e.receiveEnergy(10_000, false);
    }

    private static int fin(ServerLevel l) {
        CabrestanteBlockEntity grua = busca(l, CabrestanteBlockEntity.class, 5);
        GondolaEntity g = grua == null ? null : grua.gondola();
        decir(l, g != null && g.getY() < Venus.NUBES - 40 && g.viaje() == GondolaEntity.PARADA, "la góndola llega abajo (" + (g == null ? "no hay" : Mth.floor(g.getY()) + ", " + g.viaje()) + ")");
        if (g != null)
            decir(l, cuenta(l, EspacioBlocks.SUELO_CIUDAD.get(), g.blockPosition().offset(-6, -3, -6), g.blockPosition().offset(6, 1, 6)) > 20, "y abajo tiene su andén");
        decir(l, l.getBlockEntity(condensador()) instanceof CondensadorBlockEntity d && d.agua() > 1000, "el condensador saca agua de las nubes");
        decir(l, l.getBlockEntity(condensador()) instanceof CondensadorBlockEntity d && !d.cosa(0).isEmpty(), "y azufre");
        List<GloboEntity> globos = cerca(l, GloboEntity.class, condensador(), 60);
        decir(l, !globos.isEmpty() && globos.get(0).getY() < globoAntes - 2 && globos.get(0).getY() > globoAntes - 60, "el globo vacío baja despacio" + (globos.isEmpty() ? "" : " (" + Mth.floor(globos.get(0).getY()) + ")"));
        boolean manta = false, ahoga = false;
        for (MantaEntity m : cerca(l, MantaEntity.class, condensador(), 110)) {
            manta |= m.getTags().contains("venusm") && m.getY() > Venus.CIMA - 6;
            ahoga |= m.getAirSupply() < m.getMaxAirSupply() || m.getHealth() < m.getMaxHealth();
        }
        decir(l, manta, "la manta sigue volando sobre las nubes");
        decir(l, manta && !ahoga, "y respira el aire de Venus");
        // el coloso, sin nadie cerca, se cansa y se duerme; si se apaga, deja el corazón
        List<ColosoEntity> c = cerca(l, ColosoEntity.class, obra, 60);
        decir(l, !c.isEmpty(), "el coloso sigue en su sitio");
        FakePlayer p = FakePlayerFactory.get(l, new GameProfile(java.util.UUID.fromString("5b1f2f3c-2222-4c55-9d11-0000000000aa"), "[Venus]"));
        for (ColosoEntity o : c) {
            o.invulnerableTime = 0;
            BlockPos b = o.blockPosition();
            o.hurt(l.damageSources().playerAttack(p), 5000);
            boolean corazon = false, martillo = false;
            for (ItemEntity i : cerca(l, ItemEntity.class, b, 12)) {
                corazon |= es(i, EspacioItems.CORAZON_MAGMA);
                martillo |= es(i, EspacioItems.MARTILLO);
            }
            decir(l, corazon, "el coloso deja su corazón de magma" + (martillo ? " y el martillo" : ""));
        }
        // lo demás que hay por ahí abajo
        for (String s : new String[] { "sonda_perdida", "trono_coloso" }) {
            var donde = l.getServer().registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(VoltajeEspacio.rl(s)).orElse(null);
            var hay = donde == null ? null : l.getChunkSource().getGenerator().findNearestMapStructure(l, net.minecraft.core.HolderSet.direct(donde), pista, 60, false);
            decir(l, hay != null, "en Venus hay " + s + (hay == null ? "" : " (a " + (int) Math.sqrt(hay.getFirst().distSqr(new BlockPos(pista.getX(), hay.getFirst().getY(), pista.getZ()))) + " bloques)"));
        }
        for (Entity e : l.getAllEntities())
            if (e != null && e.getTags().contains("venusp"))
                e.discard();
        for (int i = -5; i <= 5; i++)
            for (int j = -5; j <= 5; j++)
                l.setChunkForced((pista.getX() >> 4) + i, (pista.getZ() >> 4) + j, false);
        return 1;
    }

    private static boolean es(ItemEntity i, ItemLike que) {
        return i.getItem().is(que.asItem());
    }
}
