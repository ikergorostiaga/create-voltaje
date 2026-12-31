package com.voltaje.cromo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.jetbrains.annotations.Nullable;


import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.voltaje.cromo.cuerpo.Armas;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Cerebro;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.CuerpoEventos;
import com.voltaje.cromo.cuerpo.Hueco;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.cuerpo.Psicosis;
import com.voltaje.cromo.item.ImplanteItem;
import com.voltaje.cromo.item.InhibidorItem;
import com.voltaje.cromo.sillon.SillonBlockEntity;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Para operadores: /voltaje_cromo poner quien implante [calidad], quitar quien (todo), energia quien [cantidad], camuflar quien,
 * tumbar sillón quien, operar sillón quien implante calidad, usar quien arma [a quién], humanidad quien, revisar y probar. Valen también con un
 * monstruo.
 */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID)
public final class ComandoCromo {

    private ComandoCromo() {
    }

    @SubscribeEvent
    public static void ordenes(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(VoltajeCromo.MOD_ID).requires(s -> s.hasPermission(2))
                .then(Commands.literal("poner").then(Commands.argument("quien", EntityArgument.entity())
                        .then(Commands.argument("implante", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Implante.values()).map(i -> i.id), b))
                                .executes(c -> poner(c, Calidad.COMUN))
                                .then(Commands.argument("calidad", StringArgumentType.word())
                                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Calidad.values()).map(q -> q.id), b))
                                        .executes(c -> poner(c, calidad(StringArgumentType.getString(c, "calidad"))))))))
                .then(Commands.literal("tumbar").then(Commands.argument("sillon", BlockPosArgument.blockPos()).then(Commands.argument("quien", EntityArgument.entity())
                        .executes(c -> {
                            SillonBlockEntity s = sillon(c);
                            if (s != null)
                                s.tumbar(vivo(c));
                            return s != null && s.paciente() != null ? 1 : 0;
                        }))))
                .then(Commands.literal("operar").then(Commands.argument("sillon", BlockPosArgument.blockPos()).then(Commands.argument("quien", EntityArgument.entity())
                        .then(Commands.argument("implante", StringArgumentType.word()).then(Commands.argument("calidad", StringArgumentType.word()).executes(c -> {
                            SillonBlockEntity s = sillon(c);
                            LivingEntity e = vivo(c);
                            Implante i = Implante.de(StringArgumentType.getString(c, "implante"));
                            return s != null && i != null && s.operar(e, hueco(Cuerpo.de(e), i), ImplanteItem.con(i, calidad(StringArgumentType.getString(c, "calidad")))) ? 1 : 0;
                        }))))))
                .then(Commands.literal("usar").then(Commands.argument("quien", EntityArgument.entity()).then(Commands.argument("que", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(USOS, b))
                        .executes(c -> usar(vivo(c), StringArgumentType.getString(c, "que"), null))
                        .then(Commands.argument("a", EntityArgument.entity()).executes(c -> usar(vivo(c), StringArgumentType.getString(c, "que"), EntityArgument.getEntity(c, "a")))))))
                .then(Commands.literal("humanidad").then(Commands.argument("quien", EntityArgument.entity()).executes(c -> Cuerpo.de(vivo(c)).humanidad())))
                .then(Commands.literal("torreta").then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(c -> net.neoforged.fml.ModList.get().isLoaded("voltaje_defensa")
                        && com.voltaje.cromo.compat.TorretasCompat.apagada(c.getSource().getLevel(), BlockPosArgument.getLoadedBlockPos(c, "pos")) ? 1 : 0)))
                // lo mismo que /tick rate, para las funciones de un mundo de un jugador (que no lo dejan usar)
                .then(Commands.literal("ritmo").then(Commands.argument("ticks", IntegerArgumentType.integer(1, 100)).executes(c -> {
                    c.getSource().getServer().tickRateManager().setTickRate(IntegerArgumentType.getInteger(c, "ticks"));
                    return 1;
                })))
                .then(Commands.literal("probar").executes(ComandoCromo::probar))
                .then(Commands.literal("calle").executes(ComandoCromo::calle)
                        .then(Commands.literal("patrulla").then(Commands.argument("quien", EntityArgument.player()).executes(c -> com.voltaje.cromo.gente.Calle.patrulla(c.getSource().getLevel(), EntityArgument.getPlayer(c, "quien"),
                                c.getSource().getLevel().random.nextInt(2)) ? 1 : 0)))
                        .then(Commands.literal("psicopata").then(Commands.argument("quien", EntityArgument.player()).executes(c -> com.voltaje.cromo.gente.Calle.psicopata(c.getSource().getLevel(),
                                EntityArgument.getPlayer(c, "quien")) ? 1 : 0))))
                .then(com.voltaje.cromo.ciudad.PruebaCiudad.ordenes())
                .then(com.voltaje.cromo.ciber.PruebaCiber.ordenes())
                .then(Commands.literal("revisar").executes(ComandoCromo::revisar))
                .then(Commands.literal("quitar").then(Commands.argument("quien", EntityArgument.entity()).executes(ComandoCromo::quitar)))
                .then(Commands.literal("camuflar").then(Commands.argument("quien", EntityArgument.entity())
                        .executes(c -> CuerpoEventos.camuflar(vivo(c)) ? 1 : 0)))
                .then(Commands.literal("energia").then(Commands.argument("quien", EntityArgument.entity())
                        .executes(c -> Cuerpo.de(vivo(c)).energia())
                        .then(Commands.argument("cantidad", IntegerArgumentType.integer(0)).executes(c -> {
                            Cuerpo x = Cuerpo.de(vivo(c));
                            x.ponerEnergia(IntegerArgumentType.getInteger(c, "cantidad"));
                            x.avisar();
                            return x.energia();
                        })))));
    }

    private static final List<String> USOS = List.of("aire", "especial", "suelo", "misiles", "lento", "furia", "hackeo", "psicosis", "espasmo", "inhibidor");

    /** Lo mismo que hacen las teclas y los clics. */
    private static int usar(LivingEntity e, String que, @Nullable Entity a) {
        switch (que) {
            case "aire" -> Armas.alAire(e);
            case "especial" -> Armas.especial(e, a == null ? -1 : a.getId());
            case "suelo" -> {
                e.setShiftKeyDown(true);
                Armas.especial(e, -1);
                e.setShiftKeyDown(false);
            }
            case "misiles" -> {
                return Armas.misiles(e) ? 1 : 0;
            }
            case "lento" -> {
                return Cerebro.acelerar(e) ? 1 : 0;
            }
            case "furia" -> {
                return Cerebro.enfurecer(e) ? 1 : 0;
            }
            case "hackeo" -> {
                return Cerebro.hackear(e) ? 1 : 0;
            }
            case "psicosis" -> Psicosis.estallar(e, Cuerpo.de(e), 160);
            case "espasmo" -> {
                if (!(e instanceof Player p) || !(e.level() instanceof ServerLevel server))
                    return 0;
                Psicosis.espasmo(server, p);
            }
            case "inhibidor" -> InhibidorItem.inyectar(e);
            default -> {
                return 0;
            }
        }
        return 1;
    }

    /** Prueba con un jugador de mentira la pistola, la katana, la moto, el contrato y la patrulla. */
    private static int calle(CommandContext<CommandSourceStack> c) {
        ServerLevel server = c.getSource().getLevel();
        Vec3 aqui = c.getSource().getPosition();
        List<String> fallos = new ArrayList<>();
        FakePlayer p = FakePlayerFactory.get(server, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("5f0c7b6e-3a51-4a1e-9b0e-2f6d3c1a7e56"), "[Calle]"));
        p.setPos(aqui);
        p.setYRot(0);
        p.setXRot(0);
        p.getInventory().clearContent();
        java.util.function.BiFunction<Double, String, Mob> husk = (dz, tag) -> {
            Mob m = EntityType.HUSK.create(server);
            m.setPos(aqui.add(0, 0, dz));
            m.setNoAi(true);
            m.setPersistenceRequired();
            m.addTag(tag);
            server.addFreshEntity(m);
            return m;
        };
        var mano = net.minecraft.world.InteractionHand.MAIN_HAND;
        // la katana: sin cromo no hay estocada
        ItemStack katana = CromoItems.KATANA.asStack();
        p.setItemInHand(mano, katana);
        Cuerpo x = Cuerpo.de(p);
        for (Hueco h : Hueco.values())
            x.poner(h, null);
        if (katana.use(server, p, mano).getResult().consumesAction())
            fallos.add("la katana da la estocada sin cromo");
        x.poner(Hueco.COLUMNA, new Cuerpo.Puesto(Implante.COLUMNA_BATERIA, Calidad.COMUN));
        x.ponerEnergia(x.capacidad());
        Mob cerca = husk.apply(2.5, "c3k"), lejos = husk.apply(5.0, "c3k");
        katana.use(server, p, mano);
        if (cerca.getHealth() >= 20 || lejos.getHealth() >= 20)
            fallos.add("la estocada no atraviesa a los dos");
        if (x.energia() >= x.capacidad())
            fallos.add("la estocada no gasta batería");
        cerca.discard();
        lejos.discard();
        // la pistola: sin energía no dispara, y con ella sale la bala
        ItemStack vacia = CromoItems.PISTOLA.asStack(), pistola = CromoItems.pistolaLlena();
        p.setItemInHand(mano, vacia);
        if (vacia.use(server, p, mano).getResult().consumesAction())
            fallos.add("la pistola dispara sin energía");
        p.stopUsingItem();
        p.setItemInHand(mano, pistola);
        husk.apply(14.0, "c3bala");
        int antes = com.voltaje.item.ObjetoConEnergia.energia(pistola);
        if (!pistola.use(server, p, mano).getResult().consumesAction())
            fallos.add("la pistola llena no dispara");
        pistola.getItem().onUseTick(server, p, pistola, pistola.getUseDuration(p) - 4);
        p.stopUsingItem();
        if (com.voltaje.item.ObjetoConEnergia.energia(pistola) >= antes)
            fallos.add("la pistola no gasta");
        // la moto: se monta, no se puede recoger con él encima, y al recogerla guarda la batería y el color
        p.getInventory().clearContent();
        var moto = com.voltaje.cromo.moto.MotoEntity.poner(server, net.minecraft.core.BlockPos.containing(aqui.add(4, 0, 0)), 0);
        if (moto == null)
            fallos.add("la moto no se puede poner");
        else {
            moto.setEnergia(123_000);
            moto.setColor(net.minecraft.world.item.DyeColor.LIME);
            if (!moto.isAddedToLevel())
                server.addFreshEntity(moto);
            moto.hurt(server.damageSources().playerAttack(p), 1);
            ItemStack s = p.getInventory().items.stream().filter(i -> i.is(CromoItems.MOTO.get())).findFirst().orElse(ItemStack.EMPTY);
            if (s.isEmpty() || !moto.isRemoved() || com.voltaje.item.ObjetoConEnergia.energia(s) != 123_000 || s.get(net.minecraft.core.component.DataComponents.BASE_COLOR) != net.minecraft.world.item.DyeColor.LIME)
                fallos.add("la moto no se recoge con su batería y su color");
        }
        // el contrato trae a uno, y la patrulla viene con un motorista
        p.setPos(aqui);
        ItemStack contrato = CromoItems.CONTRATO.asStack(2);
        p.setItemInHand(mano, contrato);
        contrato.use(server, p, mano);
        var caja = p.getBoundingBox().inflate(60);
        if (contrato.getCount() != 1 || server.getEntitiesOfClass(com.voltaje.cromo.gente.CiberpsicopataEntity.class, caja).isEmpty())
            fallos.add("el contrato no trae a nadie");
        server.getEntitiesOfClass(com.voltaje.cromo.gente.CiberpsicopataEntity.class, caja).forEach(Entity::discard);
        if (!com.voltaje.cromo.gente.Calle.patrulla(server, p, 1))
            fallos.add("no viene la patrulla");
        var motos = server.getEntitiesOfClass(com.voltaje.cromo.moto.MotoEntity.class, caja);
        if (server.getEntitiesOfClass(com.voltaje.cromo.gente.PandilleroEntity.class, caja).size() < 4 || motos.size() != 1 || !(motos.getFirst().getControllingPassenger() instanceof com.voltaje.cromo.gente.PandilleroEntity))
            fallos.add("la patrulla no trae a su motorista");
        motos.forEach(Entity::discard);
        server.getEntitiesOfClass(com.voltaje.cromo.gente.PandilleroEntity.class, caja).forEach(Entity::discard);
        p.getInventory().clearContent();
        for (Hueco h : Hueco.values())
            x.poner(h, null);
        if (!fallos.isEmpty())
            com.mojang.logging.LogUtils.getLogger().warn("Calle: {}", fallos);
        c.getSource().sendSuccess(() -> Component.literal(fallos.isEmpty() ? "Calle: todo bien" : "Calle: " + String.join("; ", fallos)), true);
        return fallos.size();
    }

    /** Prueba con un jugador de mentira lo que solo hacen los jugadores: pegar con las armas, romper piedra a puñetazos y los ataques de ciberpsicosis. */
    private static int probar(CommandContext<CommandSourceStack> c) {
        ServerLevel server = c.getSource().getLevel();
        Vec3 aqui = c.getSource().getPosition();
        List<String> fallos = new ArrayList<>();
        FakePlayer p = FakePlayerFactory.get(server, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("5f0c7b6e-3a51-4a1e-9b0e-2f6d3c1a7e55"), "[Cromo]"));
        p.setPos(aqui);
        p.setYRot(0);
        p.setXRot(0);
        p.getInventory().clearContent();
        Cuerpo x = Cuerpo.de(p);
        List<Entity> sobran = new ArrayList<>();
        java.util.function.BiFunction<Double, Double, Mob> husk = (dx, dz) -> {
            Mob m = EntityType.HUSK.create(server);
            m.setPos(aqui.add(dx, 0, dz));
            m.setNoAi(true);
            server.addFreshEntity(m);
            sobran.add(m);
            return m;
        };
        java.util.function.Consumer<Implante> llevar = i -> {
            for (Hueco h : Hueco.values())
                x.poner(h, null);
            if (i != null)
                x.poner(hueco(x, i), new Cuerpo.Puesto(i, Calidad.LEGENDARIO));
            x.ponerEnergia(x.capacidad());
            x.cansado = 0;
            CuerpoEventos.repasar(p, x);
            Armas.atributos(p, x);
        };
        // las cuchillas cortan también al de al lado
        llevar.accept(Implante.CUCHILLAS_MANTIS);
        Mob a = husk.apply(0.0, 1.5), b = husk.apply(1.2, 1.7);
        p.attack(a);
        if (a.getHealth() >= 20)
            fallos.add("las cuchillas no hacen daño");
        if (b.getHealth() >= 20)
            fallos.add("las cuchillas no cortan al de al lado");
        if (x.energia() >= x.capacidad())
            fallos.add("las cuchillas no gastan energía");
        // con algo en la mano, no
        p.getInventory().setItem(p.getInventory().selected, new ItemStack(net.minecraft.world.item.Items.STICK));
        if (Armas.arma(p) != null)
            fallos.add("las armas funcionan con algo en la mano");
        p.getInventory().clearContent();
        // los puños rompen la piedra y la recogen, y la obsidiana solo los legendarios
        var piedra = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        llevar.accept(null);
        float antes = p.getDigSpeed(piedra, net.minecraft.core.BlockPos.containing(aqui));
        llevar.accept(Implante.BRAZOS_GORILA);
        if (p.getDigSpeed(piedra, net.minecraft.core.BlockPos.containing(aqui)) < antes * 8)
            fallos.add("los puños no rompen deprisa la piedra");
        if (!p.hasCorrectToolForDrops(piedra, server, net.minecraft.core.BlockPos.containing(aqui)))
            fallos.add("los puños no recogen la piedra");
        // el látigo llega a los de lejos
        llevar.accept(Implante.LATIGO_ENERGIA);
        Mob l1 = husk.apply(-2.0, 5.5), l2 = husk.apply(2.0, 6.0), detras = husk.apply(0.0, -4.0);
        p.attack(l1);
        if (l1.getHealth() >= 20 || l2.getHealth() >= 20)
            fallos.add("el látigo no corta a todos los de delante");
        if (detras.getHealth() < 20)
            fallos.add("el látigo corta a los de detrás");
        sobran.forEach(Entity::discard);
        sobran.clear();
        // la cabeza
        llevar.accept(null);
        for (Implante i : Implante.values())
            if (x.donde(i) == null) {
                Hueco h = hueco(x, i);
                if (x.en(h) == null)
                    x.poner(h, new Cuerpo.Puesto(i, Calidad.COMUN));
            }
        if (x.puestos().size() != Hueco.values().length || x.locura() != 3)
            fallos.add("con todo el cromo común no hay ciberpsicosis: humanidad " + x.humanidad());
        Mob cerdo = EntityType.PIG.create(server);
        cerdo.setPos(aqui.add(0.8, 0, 0.8));
        cerdo.setNoAi(true);
        server.addFreshEntity(cerdo);
        sobran.add(cerdo);
        Psicosis.estallar(p, x, 60);
        for (int i = 0; i < 60; i++) {
            if (x.psicosis > 0)
                x.psicosis--;
            Psicosis.tick(server, p, x);
        }
        if (cerdo.getHealth() >= cerdo.getMaxHealth())
            fallos.add("en pleno ataque no pega al más cercano");
        InhibidorItem.inyectar(p);
        if (x.locura() != 0)
            fallos.add("el inhibidor no calma");
        x.inhibidor = 0;
        llevar.accept(null);
        sobran.forEach(Entity::discard);
        p.discard();
        for (String f : fallos)
            c.getSource().sendFailure(Component.literal(f));
        c.getSource().sendSuccess(() -> Component.literal(fallos.isEmpty() ? "Armas de cromo: todo bien" : "Armas de cromo: " + String.join("; ", fallos)), true);
        return fallos.size();
    }

    private static LivingEntity vivo(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        if (EntityArgument.getEntity(c, "quien") instanceof LivingEntity e)
            return e;
        throw EntityArgument.NO_ENTITIES_FOUND.create();
    }

    private static Calidad calidad(String id) {
        for (Calidad q : Calidad.values())
            if (q.id.equalsIgnoreCase(id))
                return q;
        return Calidad.COMUN;
    }

    @Nullable
    private static SillonBlockEntity sillon(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        return c.getSource().getLevel().getBlockEntity(BlockPosArgument.getLoadedBlockPos(c, "sillon")) instanceof SillonBlockEntity s ? s : null;
    }

    /** Donde ya lo lleve; si no, el primer hueco libre de los suyos, o el primero si están todos llenos. */
    private static Hueco hueco(Cuerpo x, Implante i) {
        Hueco h = x.donde(i);
        for (Hueco y : Hueco.values())
            if (h == null && y.tipo == i.tipo && x.en(y) == null)
                h = y;
        for (Hueco y : Hueco.values())
            if (h == null && y.tipo == i.tipo)
                h = y;
        return h;
    }

    /** Comprueba que cada implante se puede fabricar y mejorar, y que salen piezas en los cofres de las ruinas. Devuelve los fallos. */
    private static int revisar(CommandContext<CommandSourceStack> c) {
        ServerLevel server = c.getSource().getLevel();
        List<String> fallos = new ArrayList<>();
        ItemStack placa = CromoItems.PLACA_CROMO.asStack();
        for (Implante i : Implante.values()) {
            if (server.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING).stream().noneMatch(r -> r.value().getResultItem(server.registryAccess()).is(i.item())))
                fallos.add(i.id + " no se puede fabricar");
            for (Calidad a : new Calidad[] { Calidad.COMUN, Calidad.RARO }) {
                Calidad b = Calidad.de(a.ordinal() + 1);
                ItemStack chip = (a == Calidad.COMUN ? CromoItems.FIRMWARE_RARO : CromoItems.FIRMWARE_LEGENDARIO).asStack();
                SmithingRecipeInput mesa = new SmithingRecipeInput(chip, ImplanteItem.con(i, a), placa);
                ItemStack sale = server.getRecipeManager().getRecipeFor(RecipeType.SMITHING, mesa, server).map(r -> r.value().assemble(mesa, server.registryAccess())).orElse(ItemStack.EMPTY);
                if (!sale.is(i.item()) || ImplanteItem.calidad(sale) != b)
                    fallos.add(i.id + " " + a.id + " no pasa a " + b.id);
            }
        }
        LootTable cofre = server.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.SIMPLE_DUNGEON);
        int piezas = 0;
        for (int n = 0; n < 80; n++)
            for (ItemStack s : cofre.getRandomItems(new LootParams.Builder(server).withParameter(LootContextParams.ORIGIN, c.getSource().getPosition()).create(LootContextParamSets.CHEST)))
                if (net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals(VoltajeCromo.MOD_ID))
                    piezas++;
        // la clínica y las guaridas, con biomas donde salir
        var estructuras = c.getSource().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
        for (String n : new String[] { "clinica", "guarida_neon", "guarida_oxido" }) {
            var e = estructuras.get(VoltajeCromo.rl(n));
            if (e == null || e.biomes().size() < 6 || c.getSource().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE_SET).stream().noneMatch(q -> q.structures().stream().anyMatch(w -> w.structure().value() == e)))
                fallos.add("la estructura " + n + " no puede salir en el mundo");
        }
        if (piezas == 0 || piezas > 80)
            fallos.add("en 80 cofres de mazmorra salen " + piezas + " piezas de cromo");
        for (String f : fallos)
            c.getSource().sendFailure(Component.literal(f));
        c.getSource().sendSuccess(() -> Component.literal(fallos.isEmpty() ? "Cromo: todo bien" : "Cromo: " + fallos.size() + " fallos"), false);
        return fallos.size();
    }

    private static int poner(CommandContext<CommandSourceStack> c, Calidad q) throws CommandSyntaxException {
        LivingEntity e = vivo(c);
        Implante i = Implante.de(StringArgumentType.getString(c, "implante"));
        if (i == null) {
            c.getSource().sendFailure(Component.literal("No existe ese implante"));
            return 0;
        }
        Cuerpo x = Cuerpo.de(e);
        Hueco h = hueco(x, i);
        boolean primero = x.vacio();
        x.poner(h, new Cuerpo.Puesto(i, q));
        if (primero || i == Implante.COLUMNA_BATERIA)
            x.ponerEnergia(x.capacidad());
        CuerpoEventos.repasar(e, x);
        return 1;
    }

    private static int quitar(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        LivingEntity e = vivo(c);
        Cuerpo x = Cuerpo.de(e);
        int n = x.puestos().size();
        for (Hueco h : Hueco.values())
            x.poner(h, null);
        CuerpoEventos.repasar(e, x);
        return n;
    }
}
