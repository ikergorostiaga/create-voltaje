"""Las misiones de la campaña (libro de misiones). Escribe un archivo por capítulo en data/<mod>/campana/ de cada mod:
python3 herramientas/datos_campana.py

Cada misión: m(id, título, icono, x, y, antes, tareas, premios, exp, texto). En las tareas, un objeto solo es "consíguelo" y
(objeto, n) son varios; las demás llevan el tipo delante: ('logro', id, texto), ('matar', id, n), ('viajar', dimensión, texto),
('entregar', objeto, n), ('poner', objeto, n) y ('leer', texto). La x y la y son casillas del mapa. Lo de otro mod se pone con su
nombre delante (voltaje_defensa:nodriza); si ese mod no está, no cuenta.
"""
import json, os

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
CARPETAS = {'voltaje': 'src', 'voltaje_defensa': 'defensa/src', 'voltaje_espacio': 'espacio/src', 'voltaje_cromo': 'cromo/src', 'voltaje_jurasico': 'jurasico/src'}
V, D, E, M, C, K, J = 'voltaje:', 'voltaje_defensa:', 'voltaje_espacio:', 'minecraft:', 'create:', 'voltaje_cromo:', 'voltaje_jurasico:'
LARGO = {'v': V, 'd': D, 'e': E, 'm': M, 'c': C, 'k': K, 'j': J}


def nombre(s):
    """v.dinamo -> voltaje:dinamo"""
    if s[1:2] == '.':
        return LARGO[s[0]] + s[2:]
    return '#' + nombre(s[1:]) if s.startswith('#') else s


def tarea(t):
    if isinstance(t, str):
        return {'tipo': 'tener', 'id': nombre(t)}
    if t[0] == 'leer':
        return {'tipo': 'leer', 'texto': t[1]}
    if t[0] in ('logro', 'viajar'):
        return {'tipo': t[0], 'id': nombre(t[1]), 'texto': t[2]}
    if t[0] in ('matar', 'entregar', 'poner'):
        d = {'tipo': t[0], 'id': nombre(t[1]), 'cantidad': t[2] if len(t) > 2 else 1}
        if len(t) > 3:
            d['texto'] = t[3]
        return d
    d = {'tipo': 'tener', 'id': nombre(t[0]), 'cantidad': t[1]}
    if len(t) > 2:
        d['texto'] = t[2]
    return d


def m(mid, titulo, icono, x, y, antes, tareas, premios, xp, texto, grande=False):
    d = {'id': mid, 'titulo': titulo, 'texto': texto, 'icono': nombre(icono), 'x': x, 'y': y,
         'requiere': [antes] if isinstance(antes, str) else list(antes), 'tareas': [tarea(t) for t in tareas],
         'premios': [{'id': nombre(p), 'cantidad': 1} if isinstance(p, str) else {'id': nombre(p[0]), 'cantidad': p[1]} for p in premios], 'xp': xp}
    if grande:
        d['grande'] = True
    return d


def capitulo(mod, archivo, orden, titulo, icono, color, texto, misiones):
    ids = [x['id'] for x in misiones]
    assert len(set(ids)) == len(ids), archivo
    sitios = [(x['x'], x['y']) for x in misiones]
    assert len(set(sitios)) == len(sitios), (archivo, 'dos misiones en el mismo sitio')
    p = os.path.join(RAIZ, CARPETAS[mod], 'main/resources/data', mod, 'campana', archivo + '.json')
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8') as f:
        json.dump({'orden': orden, 'titulo': titulo, 'texto': texto, 'icono': nombre(icono), 'color': color, 'misiones': misiones}, f, ensure_ascii=False, indent=1)
        f.write('\n')
    print(mod, archivo, len(misiones), 'misiones')


capitulo('voltaje', 'primeros_voltios', 10, 'Primeros voltios', 'v.dinamo', 'F2A33C',
         'Lo básico: sacar electricidad de la rotación de Create, guardarla y gastarla en algo útil.', [
    m('bobina', 'Hilo de cobre', 'v.bobina_cobre', 0, 0, [], [('v.bobina_cobre', 2), 'v.circuito'], [('m.copper_ingot', 16), ('m.redstone', 16)], 20,
      'Casi todas las máquinas llevan bobinas y circuitos. Empieza por ahí.'),
    m('dinamo', 'Tu primera dínamo', 'v.dinamo', 1.5, 0, 'bobina', ['v.dinamo'], [('c.shaft', 16), ('c.cogwheel', 8)], 40,
      'Conecta un eje de Create a su cara gris. A 64 RPM da 64 FE por tick. Una rueda hidráulica o un molino valen para empezar.', True),
    m('cable', 'Que corra la corriente', 'v.cable', 3, 0, 'dinamo', [('v.cable', 16)], [('v.cable', 16)], 20,
      'Los cables se unen solos y llevan la energía de quien la hace a quien la gasta.'),
    m('gafas', 'Ver para creer', 'c.goggles', 1.5, 1.4, 'dinamo', ['c.goggles'], [('c.brass_ingot', 8)], 20,
      'Con las gafas del ingeniero puestas, mira cualquier máquina y verás qué está haciendo.'),
    m('bateria', 'Guardar para luego', 'v.bateria', 4.5, -1, 'cable', ['v.bateria'], [('m.redstone', 32)], 40,
      'Guarda un millón de FE. Sale por el borne de cobre, y en su pantalla eliges qué cara hace qué.'),
    m('medidor', '¿Cuánto pasa por aquí?', 'v.medidor', 3, 1.4, 'cable', ['v.medidor'], [('v.cable', 16)], 20,
      'Va en medio de un cable. La aguja dice los FE por tick que pasan.'),
    m('horno', 'Sin carbón', 'v.horno_electrico', 4.5, 1, 'cable', ['v.horno_electrico'], [('m.raw_iron', 32)], 40,
      'Funde el doble de rápido que un horno normal y solo gasta 20 FE por tick.'),
    m('trituradora', 'Hacerlo polvo', 'v.trituradora', 6, 1, 'horno', ['v.trituradora'], [('m.raw_gold', 24)], 40,
      'Hace lo mismo que las ruedas trituradoras de Create, en un solo bloque.'),
    m('lampara', 'Hágase la luz', 'v.lampara_electrica', 4.5, 2.4, 'medidor', [('v.lampara_electrica', 4)], [('v.neon_cian', 4), ('v.neon_naranja', 4)], 20,
      'Iluminan mucho por muy poco. Y si te gustan los colores, prueba los tubos de neón.'),
    m('motor', 'De vuelta a la rotación', 'v.motor_electrico', 6, -1, 'bateria', ['v.motor_electrico'], [('c.andesite_alloy', 32)], 40,
      'Convierte la electricidad en rotación. Con la rueda del ratón eliges la velocidad.'),
    m('cargador', 'Recarga', 'v.cargador', 7.5, -1, 'motor', ['v.cargador', 'v.bateria_portatil'], [('m.lapis_lazuli', 16)], 40,
      'El cargador llena las herramientas. La batería portátil, además, las va cargando mientras las llevas encima.'),
    m('litio', 'El metal ligero', 'v.lingote_litio', 7.5, 1, 'trituradora', [('v.lingote_litio', 8)], ['v.radar_minerales'], 60,
      'El litio sale bajo tierra. De premio, un radar para que encuentres más.'),
    m('acero', 'Al rojo vivo', 'v.lingote_acero', 9, 0, ['litio', 'cargador'], ['v.horno_arco', ('v.lingote_acero', 16)], [('v.lingote_acero', 16), ('m.diamond', 2)], 100,
      'El horno de arco hace acero. Todo lo grande de este mod se construye con él.', True),
])

capitulo('voltaje', 'centrales', 20, 'Centrales eléctricas', 'v.panel_solar', 'FFD25A',
         'Más formas de sacar energía: sol, viento, agua, volcanes, combustibles... y rayos.', [
    m('solar', 'Energía del cielo', 'v.panel_solar', 0, 0, 'cable', [('v.panel_solar', 4)], [('m.glass', 32), ('m.quartz', 16)], 40,
      'De día y sin lluvia, 20 FE por tick cada uno, sin hacer nada.', True),
    m('solar2', 'Mirando al sol', 'v.panel_solar_avanzado', 1.5, -1, 'solar', ['v.panel_solar_avanzado'], [('v.lingote_litio', 6)], 60,
      'El panel avanzado da mucho más que el normal.'),
    m('molino', 'El viento manda', 'v.molino_viento', 1.5, 0, 'solar', ['v.molino_viento'], [('m.white_wool', 32)], 40,
      'Cuanto más alto lo pongas y más aire libre tenga, más da. Con lluvia, todavía más.'),
    m('turbina', 'Agua pasada sí mueve', 'v.turbina_hidraulica', 1.5, 1, 'solar', ['v.turbina_hidraulica'], [('m.prismarine_crystals', 16)], 40,
      'Ponla donde corra el agua.'),
    m('combustion', 'A quemar', 'v.generador_combustion', 3, 2, 'turbina', ['v.generador_combustion'], [('m.coal_block', 8)], 40,
      'Quema carbón, madera o lo que arda. Lo de siempre, pero cumple.'),
    m('geotermico', 'Calor de abajo', 'v.generador_geotermico', 3, 1, 'turbina', ['v.generador_geotermico'], [('m.magma_block', 16)], 40,
      'Rodéalo de lava y no pares de contar vatios.'),
    m('pararrayos', '¡Un rayo!', 'v.pararrayos_electrico', 3, 0, 'molino', ['v.pararrayos_electrico'], [('m.copper_block', 8)], 60,
      'Ponle un pararrayos normal encima. En las tormentas caza rayos: medio millón de FE cada uno.'),
    m('torre', 'Alta tensión', 'v.torre_alta_tension', 3, -1, 'solar2', [('v.torre_alta_tension', 2), 'v.bobina_alta_tension'], [('v.celosia_acero', 16)], 60,
      'Une torres muy lejanas con un solo cable colgando. Ideal para traer la luz de la central a casa.'),
    m('petroleo', 'Oro negro', 'v.bomba_petroleo', 4.5, 1, ['geotermico', 'acero'], ['v.bomba_petroleo', 'v.torre_destilacion'], [('v.plastico', 16)], 100,
      'La bomba saca petróleo de debajo y la torre lo convierte en gasolina y plástico. Los necesitarás para los cohetes.', True),
    m('bio', 'Combustible de huerta', 'v.fermentador', 4.5, 2, 'combustion', ['v.fermentador', 'v.generador_biocombustible'], [('m.bone_meal', 64)], 60,
      'Cultivos y restos convertidos en biocombustible.'),
    m('hidrogeno', 'Solo suelta agua', 'v.electrolizador', 4.5, 0, 'pararrayos', ['v.electrolizador', 'v.generador_hidrogeno'], [('v.lingote_litio', 8)], 80,
      'El electrolizador parte el agua. El hidrógeno lo pide el reactor de fusión.'),
    m('superconductor', 'Sin límite', 'v.cable_superconductor', 4.5, -1, 'torre', [('v.cable_superconductor', 8)], [('v.cable_superconductor', 8)], 80,
      'El mejor cable que hay. Tus centrales grandes lo van a pedir.'),
])

capitulo('voltaje', 'fabrica', 30, 'La fábrica', 'v.excavadora', '4FD8E8',
         'Que trabajen las máquinas: tubos, granjas, almacén y drones.', [
    m('tubos', 'Todo por un tubo', 'v.tubo_objetos', 0, 0, 'trituradora', [('v.tubo_objetos', 16)], [('v.tubo_filtro', 4)], 40,
      'Llevan objetos de un cofre a otro. En cada extremo eliges si mete o si saca.', True),
    m('cosechadora', 'Granjero vago', 'v.cosechadora', 1.5, -1, 'tubos', ['v.cosechadora'], [('m.bone_meal', 32), ('m.wheat_seeds', 32)], 40,
      'Cosecha y replanta sola todo lo que tiene alrededor.'),
    m('acelerador', 'Prisa por crecer', 'v.acelerador_cultivos', 3, -1, 'cosechadora', ['v.acelerador_cultivos'], [('m.golden_carrot', 16)], 40,
      'Los cultivos cercanos crecen a toda velocidad.'),
    m('animales', 'La granja sola', 'v.criadora', 3, -2, 'cosechadora', ['v.criadora', 'v.esquiladora'], [('m.lead', 4), ('m.name_tag', 2)], 40,
      'Una da de comer a los animales para que críen y la otra esquila y ordeña.'),
    m('excavadora', 'Un hoyo enorme', 'v.excavadora', 1.5, 1, 'tubos', ['v.excavadora'], [('m.diamond', 3)], 60,
      'Vacía el terreno que tiene debajo, capa a capa, y lo mete en el cofre que tenga pegado.'),
    m('enriquecedora', 'El doble de mineral', 'v.enriquecedora', 3, 1, 'excavadora', ['v.enriquecedora'], [('m.raw_iron', 32), ('m.raw_copper', 32)], 60,
      'Pasa los minerales por aquí antes del horno y sacarás más de cada uno.'),
    m('mejoras', 'Más, más rápido', 'v.mejora_velocidad', 4.5, 1, 'enriquecedora', ['v.mejora_velocidad', 'v.mejora_area', 'v.mejora_eficiencia'], ['v.mejora_velocidad'], 60,
      'Clic derecho con una mejora en una máquina para ponérsela.'),
    m('superordenador', 'Minería sin pala', 'v.superordenador', 6, 1, ['mejoras', 'acero'], ['v.superordenador'], [('m.diamond_block', 1)], 120,
      'Gasta muchísima energía y mina esmeraldas. De las de verdad.', True),
    m('autocrafteo', 'Que lo haga otro', 'v.autocrafteo', 3, 0, 'tubos', ['v.autocrafteo'], [('m.crafting_table', 4), ('v.circuito', 4)], 60,
      'Enséñale una receta y la repite mientras tenga materiales.'),
    m('red', 'Un solo almacén', 'v.terminal_red', 4.5, 0, 'autocrafteo', ['v.terminal_red', 'v.almacen'], ['v.importador_red', 'v.exportador_red'], 100,
      'La terminal junta todos tus cofres en una pantalla con buscador. Con el mando la abres desde lejos.', True),
    m('drones', 'Reparto a domicilio', 'v.plataforma_drones', 6, 0, 'red', [('v.plataforma_drones', 2), 'v.dron'], ['v.dron'], 80,
      'Una plataforma manda y la otra recibe. Los drones vuelan de una a otra con la carga.'),
    m('constructores', 'Obras sin obreros', 'v.base_constructora', 7.5, 0, 'drones', ['v.base_constructora', 'v.plano_construccion'], [('m.bricks', 64), ('m.glass', 32)], 120,
      'Copia un edificio con el plano, mételo en la base constructora y los drones lo levantan solos con lo que haya en tus cofres.', True),
    m('encantar', 'Magia enchufada', 'v.encantadora', 4.5, -1, 'acelerador', ['v.encantadora', 'v.banco_experiencia'], [('m.experience_bottle', 16)], 80,
      'Elige el encantamiento y el nivel exactos, sin gastar experiencia. La tuya, guárdala en el banco.'),
    m('robot', 'Un amigo de metal', 'v.robot_ayudante', 6, -1, 'encantar', ['v.robot_ayudante'], [('m.cookie', 32)], 60,
      'Te sigue, recoge lo que hay por el suelo y pelea a tu lado.'),
])

capitulo('voltaje', 'equipo', 40, 'Equipo y vehículos', 'v.taladro_electrico', '9FE84F',
         'Herramientas, armadura y cosas con ruedas, alas y motor.', [
    m('taladro', 'Pico y pala a la vez', 'v.taladro_electrico', 0, 0, 'cargador', ['v.taladro_electrico'], ['v.modulo_fundidor'], 40,
      'No se gasta: solo usa energía. Con módulos funde lo que pica o le pone fortuna.', True),
    m('multi', 'Una para todo', 'v.multiherramienta', 1.5, -1, 'taladro', ['v.multiherramienta'], ['v.modulo_selector'], 60,
      'Pico, pala, hacha y azada en una. Pica también en 3x3.'),
    m('varita', 'Paredes de golpe', 'v.varita_construccion', 3, -1, 'multi', ['v.varita_construccion'], [('m.stone_bricks', 128)], 60,
      'Pone de una vez una fila, una pared o un suelo del bloque que toques.'),
    m('gancho', 'Como en las pelis', 'v.gancho_electrico', 3, -2, 'multi', ['v.gancho_electrico'], [('m.slime_ball', 16)], 40,
      'Se clava donde apuntas y tira de ti.'),
    m('armadura', 'Vestido para trabajar', 'v.casco_electrico', 1.5, 1, 'taladro', ['v.casco_electrico', 'v.pantalones_electricos', 'v.botas_electricas'], ['v.modulo_minimapa'], 80,
      'Ves en la oscuridad, corres más y las caídas no duelen. Los módulos la mejoran.'),
    m('jetpack', '¡A volar!', 'v.jetpack', 3, 1, 'armadura', ['v.jetpack'], [('m.phantom_membrane', 8)], 80,
      'Mantén saltar para subir. Mira la batería antes de cruzar un barranco.', True),
    m('radiacion', 'No toques eso', 'v.traje_pecho', 3, 2, 'armadura', ['v.contador_geiger', 'v.traje_casco', 'v.traje_pecho', 'v.traje_pantalones', 'v.traje_botas'], [('m.milk_bucket', 1), ('m.golden_apple', 4)], 80,
      'El uranio quema. Con el traje completo no te hace nada, y el contador avisa de dónde hay.'),
    m('mochila', 'Nunca hay sitio', 'v.mochila', 1.5, 0, 'taladro', ['v.mochila'], ['v.iman_bolsillo'], 40,
      'Se abre con la tecla B. La grande guarda el doble.'),
    m('patinete', 'Rodando', 'v.patinete_electrico', 3, 0, 'mochila', ['v.patinete_electrico'], [('v.pista_aceleracion', 16)], 40,
      'Se carga como cualquier herramienta. Con pistas de aceleración es otra cosa.'),
    m('coche', 'Con maletero', 'v.coche_electrico', 4.5, 0, 'patinete', ['v.coche_electrico', 'v.poste_carga'], [('m.smooth_stone', 128)], 60,
      'Dos plazas y maletero. Apárcalo al lado de un poste y se carga solo.'),
    m('avioneta', 'Permiso para despegar', 'v.avioneta_electrica', 6, 0, 'coche', [('logro', 'v.avioneta', 'Despega con la avioneta')], [('m.firework_rocket', 32)], 100,
      'Necesita unos 25 bloques en llano. Dale a la W, coge velocidad y mira hacia arriba.', True),
    m('escaner', 'El tesoro está ahí', 'v.escaner', 4.5, -1, 'varita', ['v.escaner'], [('m.ender_pearl', 8)], 60,
      'Busca aldeas, mansiones, ciudades antiguas, centrales nucleares abandonadas... y, con los otros mods, bases enemigas y lunares.'),
    m('baliza', 'Volver a casa', 'v.baliza_regreso', 6, -1, 'escaner', ['v.baliza_regreso'], [('m.ender_pearl', 16)], 80,
      'Guarda un sitio y vuelve a él desde donde estés, incluso desde otra dimensión.'),
    m('railgun', 'Cañón de riel', 'v.canon_riel', 4.5, 1, 'jetpack', ['v.canon_riel'], [('m.iron_ingot', 64)], 80,
      'Atraviesa todo lo que tenga delante. Apunta bien.'),
])

capitulo('voltaje', 'gigantes', 50, 'Máquinas gigantes', 'v.reactor_controlador', 'C77DFF',
         'Los multibloques. El proyector de planos te enseña dónde va cada bloque.', [
    m('proyector', 'Con plano se entiende', 'v.proyector_planos', 0, 0, 'acero', ['v.proyector_planos'], [('v.lingote_acero', 32)], 40,
      'Elige una máquina gigante y verás su holograma. Los bloques que faltan salen en azul y los que estorban en rojo.', True),
    m('bateria_gigante', 'Un edificio de energía', 'v.bateria_gigante', 1.5, -1, 'proyector', ['v.bateria_gigante', 'v.bateria_gigante_puerto', ('v.celda_bateria', 4)], [('v.celda_bateria', 4)], 100,
      'Cuantas más celdas metas dentro, más guarda.'),
    m('fundicion', 'Metal líquido', 'v.fundicion', 1.5, 1, 'proyector', ['v.fundicion', 'v.mesa_colada'], [('m.iron_block', 8), ('m.gold_block', 4)], 100,
      'Saca el doble de cada mineral, hace acero y latón, y el metal cae líquido a las mesas de colada.'),
    m('presa', 'Parar un río', 'v.controlador_presa', 1.5, 2, 'proyector', ['v.controlador_presa', 'v.compuerta_presa', ('v.muro_presa', 16)], [('v.muro_presa', 32)], 100,
      'Un muro, un lago detrás y energía para siempre.'),
    m('torre_solar', 'Mil espejos', 'v.receptor_solar', 1.5, 0, 'proyector', ['v.receptor_solar', ('v.heliostato', 8)], [('v.heliostato', 4)], 100,
      'Los heliostatos apuntan el sol a la torre. Cuantos más pongas, mejor.'),
    m('aero', 'Molino de los de verdad', 'v.gondola_aerogenerador', 3, 0, 'torre_solar', ['v.gondola_aerogenerador', ('v.mastil_aerogenerador', 8)], [('v.mastil_aerogenerador', 8)], 80,
      'Ponle un mástil bien alto y disfruta de las palas.'),
    m('fision', 'Con mucho cuidado', 'v.reactor_fision', 3, 1, ['fundicion', 'radiacion'], ['v.reactor_fision', ('v.barra_combustible', 4), ('v.barra_control', 2)], [('v.lingote_uranio', 8)], 150,
      'Da muchísimo, pero hay que refrigerarlo. Por encima de 1.000 grados... mejor que no lo veas de cerca.', True),
    m('fusion', 'Un sol en casa', 'v.reactor_controlador', 4.5, 0, ['fision', 'bateria_gigante', 'hidrogeno'], ['v.reactor_controlador', ('v.reactor_carcasa', 16)], [('m.netherite_scrap', 4)], 200,
      'Funciona con hidrógeno. Es la central más potente del mod.', True),
    m('antimateria', 'Lo más caro que existe', 'v.antimateria', 6, 0, 'fusion', ['v.inyector_acelerador', 'v.antimateria'], [('v.celda_antimateria', 1)], 250,
      'El acelerador de partículas la hace gramo a gramo. Una celda de antimateria guarda una barbaridad.', True),
    m('cupula', 'Bajo la cúpula', 'v.generador_cupula', 3, -1, 'bateria_gigante', ['v.generador_cupula'], [('v.amplificador_cupula', 2)], 120,
      'Un campo de fuerza que tapa media base.'),
    m('tesla', 'Truenos a la carta', 'v.bobina_tesla_gigante', 4.5, -1, 'cupula', ['v.bobina_tesla_gigante', 'v.toroide_tesla'], [('m.lightning_rod', 8)], 120,
      'Una torre que suelta rayos a todo lo malo que se acerque.'),
    m('satelite', 'Tres, dos, uno', 'v.satelite', 4.5, 1, ['fision', 'petroleo'], ['v.plataforma_lanzamiento', ('logro', 'v.satelite', 'Pon un satélite en órbita')], [('v.antena_satelite', 1), ('m.firework_rocket', 32)], 200,
      'Monta la plataforma, llénala de gasolina y lanza el cohete con un satélite solar. La antena recibe su energía desde el espacio.', True),
])

capitulo('voltaje', 'genetica', 45, 'Bichos a medida', 'v.laboratorio_genetico', '7FE07A',
         'Una jeringuilla, dos bichos y una idea muy mala. Aquí se crían quimeras.', [
    m('jeringuilla', 'Solo un pinchacito', 'v.jeringuilla', 0, 0, 'cargador', ['v.jeringuilla', ('logro', 'v.muestra_adn', 'Saca una muestra de ADN')], [('m.bread', 16)], 40,
      'Clic derecho en un animal o en un monstruo. Cada uno lleva un gen, y cada gen es un poder: míralo en la muestra.', True),
    m('laboratorio', 'El doctor te recibe ahora', 'v.laboratorio_genetico', 1.5, 0, 'jeringuilla', ['v.laboratorio_genetico'], [('m.cooked_beef', 32)], 80,
      'Deja sitio delante: lo que salga de ahí puede ser grande.'),
    m('quimera', '¡Está vivo!', 'v.muestra_adn', 3, 0, 'laboratorio', [('logro', 'v.quimera', 'Cría tu primera quimera')], ['v.silbato', ('m.golden_carrot', 16)], 120,
      'La primera muestra pone el cuerpo y la segunda el poder. Prueba con un lobo y un creeper.', True),
    m('montura', 'De la jaula a la silla', 'm.saddle', 4.5, 0, 'quimera', [('logro', 'v.montura', 'Cría una quimera de montar')], [('m.golden_apple', 8)], 150,
      'Elige Montura en la pantalla del laboratorio. Con el gen de las alas, vuela. El clic izquierdo usa su poder.', True),
    m('silbato', 'Todas aquí', 'v.silbato', 3, 1, 'quimera', ['v.silbato'], [('m.name_tag', 2), ('m.lead', 2)], 40,
      'Un silbido y vienen todas, estén donde estén. Agachado, se quedan quietas.'),
])

capitulo('voltaje', 'central', 55, 'Zona de exclusión', 'v.bidon_residuos', 'B8E03C',
         'Cerró hace años y nadie apagó las luces. Dicen que abajo queda algo encendido.', [
    m('central', 'Donde nadie quiere ir', 'v.escaner', 0, 0, ['escaner', 'radiacion'], [('logro', 'v.central', 'Entra en una central nuclear abandonada')], [('m.milk_bucket', 1), ('m.golden_apple', 2)], 80,
      'El escáner de exploración la encuentra en llanuras, bosques, sabanas y desiertos. No vayas sin el traje antirradiación.', True),
    m('zombis', 'El último turno', 'v.uranio_crudo', 1.5, 1, 'central', [('matar', 'v.zombi_irradiado', 8, 'Acaba con zombis irradiados')], [('m.cooked_beef', 16)], 60,
      'Siguen fichando cada noche. Sus golpes dejan radiación, y al caer sueltan una nube verde: apártate.'),
    m('rodadores', 'Bolas con mal genio', 'v.chatarra', 1.5, -1, 'central', [('matar', 'v.rodador', 5, 'Destruye rodadores')], [('v.circuito', 4), ('v.lingote_acero', 8)], 80,
      'Mientras ruedan casi no les haces nada. Espera a que se abran para disparar.'),
    m('amarilla', 'Acceso nivel 1', 'v.tarjeta_amarilla', 1.5, 0, 'central', ['v.tarjeta_amarilla'], ['v.contador_geiger', ('m.torch', 32)], 60,
      'Está en el sótano, en el almacén de los residuos. Los láseres van a pulsos: cuenta y pasa.'),
    m('roja', 'Acceso nivel 2', 'v.tarjeta_roja', 3, 0, 'amarilla', ['v.tarjeta_roja'], [('m.golden_apple', 4), ('m.arrow', 64)], 80,
      'La guardan en el laboratorio, detrás de la puerta amarilla.'),
    m('argos', 'Apagón', 'v.ojo_argos', 4.5, 0, ['roja', 'rodadores'], [('logro', 'v.argos', 'Derrota a Argos')], [('m.netherite_ingot', 1), ('m.diamond', 8)], 300,
      'Cada ataque lo calienta. Cuando llegue al tope se cae y abre el núcleo: ahí es donde le duele. Las válvulas de la pared también lo tumban.', True),
    m('ojo', 'Mirada que mata', 'v.ojo_argos', 6, 0, 'argos', ['v.ojo_argos'], [('v.lingote_uranio', 8)], 60,
      'Su láser, en tu mano. Agachado marca a los bichos a través de las paredes.'),
    m('trampas', 'Ahora mandas tú', 'v.barrera_laser', 3, 1, 'amarilla', [('v.barrera_laser', 4), 'v.valvula_refrigerante', 'v.puerta_tarjeta_roja'], [('v.luz_emergencia', 4), ('v.hormigon_franjas', 32)], 80,
      'Todo lo que te ha hecho sufrir ahí abajo se puede fabricar para tu base.'),
])

capitulo('voltaje', 'leyenda', 1000, 'Leyenda', 'v.trofeo', 'FFD25A',
         'El final del camino. Aquí solo se llega habiéndolo hecho casi todo.', [
    m('maestro', 'Maestro de la electricidad', 'v.bateria_creativa', 0, 0, ['antimateria', 'satelite', 'superordenador', 'red', 'avioneta', 'superconductor', 'argos', 'montura'],
      [('leer', 'Has dominado Create: Voltaje entero')], [('m.netherite_ingot', 2), ('m.diamond_block', 2)], 300,
      'De una dínamo movida por una rueda de agua a la antimateria. No está nada mal.', True),
    m('leyenda', 'La leyenda', 'v.trofeo', 2, 0, ['maestro', D + 'nodriza', E + 'reina', E + 'wolframio'],
      [('leer', 'Reclama lo que es tuyo')], ['v.trofeo', ('m.nether_star', 1), ('m.enchanted_golden_apple', 2)], 1000,
      'Has terminado la campaña de todos los mods que tienes puestos. Este trofeo no se puede fabricar: solo se gana.', True),
])

capitulo('voltaje_defensa', 'asedio', 60, 'Bajo asedio', 'd.nucleo_base', 'E8834F',
         'Pon un núcleo y vendrán a por él. Prepárate para la noche.', [
    m('nucleo', 'El corazón de la base', 'd.nucleo_base', 0, 0, 'voltaje:bateria', ['d.nucleo_base'], [('d.balas', 8)], 60,
      'Atrae a los enemigos cada noche, y con su botón cuando quieras. Si lo destruyen, pierdes. En su pantalla eliges la dificultad.', True),
    m('ametralladora', 'Tac tac tac', 'd.torreta_ametralladora', 1.5, 0, 'nucleo', [('d.torreta_ametralladora', 2), ('d.balas', 8)], [('d.balas', 16)], 60,
      'La torreta para todo. Necesita energía y balas.'),
    m('muros', 'Que no pasen', 'd.muro_blindado', 1.5, 1, 'nucleo', [('d.muro_blindado', 32), 'd.puerta_blindada'], [('d.muro_blindado', 32)], 40,
      'Aguantan golpes y explosiones, y se arreglan con un lingote de hierro.'),
    m('oleada', 'La primera noche', 'd.chatarra_asedio', 3, 0, ['ametralladora', 'muros'], [('logro', 'd.primera_oleada', 'Supera tu primera oleada')], [('d.balas', 16), ('d.mejora_dano', 1)], 100,
      'Dale al botón del núcleo o espera a que anochezca. Al acabar, el núcleo deja el botín encima.', True),
    m('fabrica', 'Munición sin parar', 'd.fabrica_municion', 3, 1, 'ametralladora', ['d.fabrica_municion'], [('m.gunpowder', 32), ('m.iron_ingot', 32)], 60,
      'Hace balas, proyectiles, misiles y obuses. Con tubos llega sola a las torretas.'),
    m('trampas', 'Suelo peligroso', 'd.pinchos_electricos', 3, 2, 'muros', [('d.pinchos_electricos', 4), ('d.mina_explosiva', 4)], [('d.mina_electrica', 4)], 40,
      'Pinchos, alambradas y minas: lo que no pare la torreta, que lo pise.'),
    m('arsenal', 'Para cada cosa, una', 'd.torreta_mortero', 4.5, -1, 'oleada', ['d.torreta_mortero', 'd.torreta_lanzallamas', 'd.torreta_criogenica'], [('d.proyectil_mortero', 16)], 80,
      'El mortero para los grupos, las llamas para los de cerca y el frío para frenarlos a todos.'),
    m('antiaerea', 'Vienen por arriba', 'd.torreta_antiaerea', 4.5, 0, 'oleada', ['d.torreta_antiaerea', 'd.radar_base'], [('d.misil', 16)], 60,
      'Algunos enemigos vuelan. El radar te avisa de por dónde llegan.'),
    m('mando', 'Todo desde la silla', 'd.centro_mando', 6, 0, 'antiaerea', ['d.centro_mando', 'd.camara_vigilancia', 'd.monitor_camaras'], [('v.pantalla_led', 4)], 60,
      'Mira y maneja todas las defensas desde una pantalla.'),
    m('armas', 'En persona', 'd.fusil', 4.5, 1, 'fabrica', ['d.pistola', 'd.fusil', 'd.escopeta'], [('d.balas', 16), 'd.granada_explosiva'], 60,
      'Clic izquierdo dispara, clic derecho apunta y la R recarga. Usan las mismas balas que las torretas.'),
    m('oleada10', 'Diez noches', 'd.medalla_defensor', 7.5, 0, ['mando', 'arsenal'], [('logro', 'd.oleada_10', 'Supera la oleada 10')], [('d.mejora_dano', 3), ('m.diamond', 8)], 200,
      'A partir de la quinta llegan los jefes, y algunas noches traen niebla, meteoritos o luna roja.', True),
])

capitulo('voltaje_defensa', 'guerra', 70, 'La guerra', 'd.tanque', 'FF5A5A',
         'Jefes, vehículos blindados, misiles... y lo que viene del cielo.', [
    m('coloso', 'El Coloso', 'd.chatarra_asedio', 0, 0, 'oleada', [('matar', 'd.coloso_asedio', 1)], [('d.chatarra_asedio', 16)], 120,
      'El primer jefe. Lento, enorme y con muy mala idea. No dejes que llegue a los muros.', True),
    m('estacion', 'Blindados', 'd.estacion_blindada', 1.5, 1, 'coloso', ['d.estacion_blindada', 'd.mecha'], [('d.balas', 32)], 100,
      'El mecha se carga y se repara encima de la estación blindada.'),
    m('tanque', 'Sobre orugas', 'd.tanque', 3, 1, 'estacion', ['d.tanque'], [('d.proyectil_mortero', 32)], 100,
      'Uno conduce y otro dispara el cañón.'),
    m('helicoptero', 'Apoyo aéreo', 'd.helicoptero', 4.5, 1, 'tanque', ['d.helicoptero'], [('d.misil', 32)], 120,
      'Cuatro plazas, ametralladora y cohetes.'),
    m('cuartel', 'Refuerzos', 'd.cuartel_robots', 1.5, 2, 'coloso', ['d.cuartel_robots', ('logro', 'd.peloton', 'Monta un pelotón de robots')], [('d.placa_nucleo', 1)], 100,
      'Monta soldados robot que patrullan, hacen guardia o te siguen.'),
    m('base_enemiga', 'Ahora vamos nosotros', 'd.nucleo_enemigo', 3, 2, ['cuartel', 'armas'], [('logro', 'd.base_enemiga', 'Conquista una base enemiga')], [('m.netherite_scrap', 2), ('d.chatarra_asedio', 32)], 150,
      'El escáner de exploración las encuentra. Acaba con todos y apaga su núcleo: la base es tuya.', True),
    m('gusano', 'Algo se mueve abajo', 'd.taladrador_spawn_egg', 1.5, -1, 'coloso', [('matar', 'd.gusano_acero', 1)], [('d.chatarra_asedio', 32), ('d.mejora_dano', 2)], 150,
      'El Gusano de acero va por debajo del suelo y salta. Dispárale cuando asome.'),
    m('silo', 'Botón rojo', 'd.silo_misiles', 3, 0, 'coloso', ['d.silo_misiles', ('logro', 'd.misil_silo', 'Lanza un misil del silo')], [('d.misil_explosivo', 2)], 120,
      'Eliges el objetivo en un mapa. Comprueba dos veces que no sea tu casa.'),
    m('orbital', 'Desde el cielo', 'd.mando_orbital', 4.5, 0, ['silo', 'voltaje:satelite'], [('logro', 'd.orbital', 'Dispara el rayo orbital')], [('v.satelite', 1)], 150,
      'Necesita un satélite en órbita. Apunta con el mando y aparta la vista.', True),
    m('titan', 'El Titán', 'd.corazon_titan', 3, -1, 'gusano', [('matar', 'd.titan', 1)], [('m.netherite_ingot', 2), ('d.mejora_dano', 4)], 400,
      'La oleada 30. Rómpele las rodillas y se le abrirá el pecho: ahí es donde le duele.', True),
    m('ovnis', 'No estamos solos', 'd.nucleo_plasma', 4.5, -1, 'oleada10', [('logro', 'd.ovni', 'Derriba un platillo'), ('matar', 'd.marciano', 5)], [('d.aleacion_alienigena', 8)], 150,
      'Desde la oleada 5 puede tocarte una noche de ovnis. Con el Transmisor los llamas tú.'),
    m('nodriza', 'La nave nodriza', 'd.cerebro_nodriza', 6, -1, 'ovnis', [('logro', 'd.nodriza', 'Derriba la nave nodriza')], [('m.netherite_ingot', 3), ('d.aleacion_alienigena', 16)], 500,
      'Rómpele los cuatro generadores del escudo y aprovecha cuando abra la compuerta. Es ella o tú.', True),
    m('platillo', 'Ahora es mío', 'd.platillo', 7.5, -1, 'nodriza', ['d.platillo', 'd.fusil_plasma'], [('d.nucleo_plasma', 2)], 200,
      'Con lo que sueltan te haces tu propio platillo, con rayo tractor y todo.'),
    m('barco', 'Capitán en el puente', 'd.barco_guerra', 6, 1, 'helicoptero', ['d.barco_guerra', ('d.obus', 16)], [('d.obus', 32), ('d.balas', 64)], 150,
      'Diecinueve bloques de acero con cuatro cañones a proa. Clic derecho en el agua, con sitio de sobra.', True),
    m('piratas', 'Noche pirata', 'd.bandera_pirata', 7.5, 1, 'barco', ['d.bandera_pirata', ('logro', 'd.noche_pirata', 'Supera una noche pirata')], [('d.cofre_pirata', 1)], 200,
      'Con el núcleo cerca del mar, clavarle la bandera llama a los piratas para la próxima oleada. También vienen sin que los llames.'),
    m('galeon', 'Tocado y hundido', 'd.cofre_pirata', 7.5, 0, 'piratas', [('logro', 'd.galeon', 'Hunde el galeón pirata')], [('m.gold_block', 4), ('d.mejora_dano', 2)], 300,
      'Seis cañones por banda. Mejor no te quedes de costado, y ojo con el capitán cuando salte.', True),
    m('nucleo_guerra', 'Declaración de guerra', 'd.nucleo_guerra', 4.5, 2, 'base_enemiga', ['d.nucleo_guerra'], [('d.balas', 64), ('d.muro_blindado', 32)], 100,
      'El corazón de tu equipo. En su pantalla eliges el color y dejas entrar a tus amigos.'),
    m('guerra_maquina', 'Hombre contra máquina', 'd.nucleo_enemigo', 6, 2, 'nucleo_guerra', [('logro', 'd.guerra_maquina', 'Gana una guerra contra la Máquina')], [('d.chatarra_asedio', 32), ('m.diamond', 4)], 250,
      'Levanta un fuerte a la vista del tuyo. Tienes un minuto para prepararte y diez para tirar su núcleo.', True),
    m('guerra_dificil', 'Desenchufada', 'd.corazon_titan', 7.5, 2, 'guerra_maquina', [('logro', 'd.guerra_dificil', 'Gánale en difícil o en pesadilla')], [('m.netherite_ingot', 2), ('d.mejora_dano', 4)], 500,
      'Más torretas, más guarnición, y a mitad de la batalla sale un Coloso. Ve con blindados.'),
])

capitulo('voltaje_espacio', 'luna', 80, 'Rumbo a la Luna', 'e.cohete_lunar', 'B8C8E8',
         'Un traje, un cohete y mucha gasolina.', [
    m('traje', 'Vestido para la ocasión', 'e.casco_espacial', 0, 0, 'voltaje:acero', ['e.casco_espacial', 'e.mochila_espacial', 'e.pantalones_espaciales', 'e.botas_espaciales'], ['e.bombona_oxigeno'], 100,
      'Las cuatro piezas puestas dan 15 minutos de aire. También sirve debajo del agua.', True),
    m('cohete', 'Tu primer cohete', 'e.cohete_lunar', 1.5, 0, ['traje', 'voltaje:petroleo'], ['v.plataforma_lanzamiento', 'e.cohete_lunar'], ['e.bombona_oxigeno', ('e.bandera', 1)], 100,
      'Va encima de la plataforma de lanzamiento, que lo llena de gasolina: 5.000 mB la ida y otros tantos la vuelta.'),
    m('alunizar', 'Un pequeño paso', 'e.regolito', 3, 0, 'cohete', [('viajar', 'e.luna', 'Pisa la Luna')], [('e.panel_base', 32), ('e.luz_base', 8)], 200,
      'Súbete, pulsa saltar y agárrate. Al llegar eliges dónde posarte con W, A, S y D.', True),
    m('bandera', 'Esto es mío', 'e.bandera', 4.5, -1, 'alunizar', [('logro', 'e.bandera', 'Clava una bandera en la Luna')], [('m.white_dye', 16), ('m.blue_dye', 16)], 40,
      'Se puede teñir de los colores que quieras.'),
    m('titanio', 'Más duro que el diamante', 'e.lingote_titanio', 4.5, 0, 'alunizar', [('e.lingote_titanio', 8)], [('e.lingote_titanio', 8)], 80,
      'Con él se hacen herramientas mejores que las de diamante y casi todo lo que sigue.'),
    m('oxigeno', 'Respirar en casa', 'e.generador_oxigeno', 4.5, 1, 'alunizar', ['e.generador_oxigeno'], [('e.hielo_lunar', 32), ('e.cristal_base', 16)], 80,
      'Llena de aire el sitio cerrado donde esté: 200 bloques cada uno. Su pantalla dice si hay una fuga.'),
    m('esclusa', 'Cierra al salir', 'e.compuerta_esclusa', 6, 1, 'oxigeno', [('logro', 'e.esclusa', 'Haz una esclusa que funcione')], [('e.compuerta_esclusa', 9)], 80,
      'Dos compuertas, una enfrente de la otra. Nunca se abren a la vez, así que no se escapa el aire.'),
    m('huerto', 'Lechugas lunares', 'e.huerto_espacial', 6, 2, 'oxigeno', ['e.huerto_espacial'], [('m.bone_meal', 32), ('m.carrot', 16)], 60,
      'Las plantas dan aire a 100 bloques, sin agua y casi sin energía.'),
    m('rover', 'A dar una vuelta', 'e.rover', 6, 0, 'titanio', [('logro', 'e.rover', 'Conduce el rover')], [('e.bombona_oxigeno', 2)], 100,
      'Seis ruedas, dos plazas con aire dentro y maletero. Con saltar da un impulso.', True),
    m('propulsores', 'Sin pisar el suelo', 'e.propulsores_espaciales', 7.5, 0, 'rover', [('logro', 'e.propulsores', 'Vuela con los propulsores')], [('v.bateria_litio', 1)], 80,
      'Se montan en la mochila espacial: clic derecho con ella puesta.'),
    m('helio', 'El tesoro de la Luna', 'e.helio3', 7.5, 1, 'rover', [('e.helio3', 4), 'e.generador_helio'], [('e.helio3', 4)], 120,
      'Está en geodas bajo tierra. Cada cristal da tres millones de FE, sin humo ni radiación.'),
    m('selenitas', 'No estamos solos', 'e.quitina', 6, -1, 'titanio', [('matar', 'e.selenita', 5)], [('e.bioluz', 16), ('m.golden_apple', 2)], 120,
      'En las cuevas hay nidos. Y a sus dueños no les gustan las visitas.'),
    m('reina', 'La reina', 'e.corazon_reina', 7.5, -1, 'selenitas', [('logro', 'e.reina', 'Acaba con la reina de los selenitas')], [('m.netherite_ingot', 2), ('e.lingote_titanio', 32)], 400,
      'En algunos cráteres hay un nido enorme con un capullo en medio. Acércate solo si vas en serio.', True),
])

capitulo('voltaje_espacio', 'marte', 90, 'Más allá', 'e.cohete_marciano', 'E0603F',
         'Marte, la órbita y lo que haga falta.', [
    m('cohete_marciano', 'Uno más grande', 'e.cohete_marciano', 0, 0, ['titanio', 'helio'], ['e.cohete_marciano'], [('e.bombona_oxigeno', 4)], 150,
      'El doble de grande, con cuatro plazas y bodega. A y D eligen el destino.', True),
    m('marte', 'El planeta rojo', 'e.arena_marciana', 1.5, 0, 'cohete_marciano', [('viajar', 'e.marte', 'Pisa Marte')], [('e.panel_base', 64), ('e.generador_oxigeno', 1)], 250,
      'Dunas, cañones, volcanes y puestas de sol azules. Cuidado con las tormentas de polvo.', True),
    m('wolframio', 'En lo más hondo', 'e.lingote_wolframio', 3, 0, 'marte', [('e.lingote_wolframio', 8)], [('e.lingote_wolframio', 8)], 100,
      'Está muy abajo y pide un pico de diamante o mejor.'),
    m('blindado', 'Armadura espacial', 'e.mochila_espacial', 4.5, 0, 'wolframio', [('logro', 'e.blindado', 'Consigue el traje blindado')], [('e.olivino', 16)], 150,
      'En la mesa de herrería, con wolframio y olivino. Protege como la netherita y sigue dando aire.', True),
    m('colonia', 'Aquí vivía alguien', 'e.ladrillos_marcianos', 3, 1, 'marte', [('logro', 'e.colonia', 'Encuentra una colonia abandonada')], [('m.diamond', 8)], 120,
      'Hay colonias abandonadas y sondas estrelladas. Con botín.'),
    m('tormenta', 'Mal tiempo', 'e.arena_marciana_oscura', 3, -1, 'marte', [('logro', 'e.tormenta', 'Aguanta una tormenta de polvo')], [('v.molino_viento', 2)], 80,
      'Los paneles solares se quedan en nada, pero los molinos van a tope.'),
    m('carga', 'Envíos interplanetarios', 'e.torre_carga', 4.5, 1, 'colonia', [('logro', 'e.carga', 'Manda un cohete de carga')], [('e.cohete_carga', 1)], 120,
      'Una torre de carga en cada mundo y los objetos viajan solos.'),
    m('orbita', 'Flotando', 'e.casco_estacion', 1.5, 1.6, 'cohete_marciano', [('viajar', 'e.orbita', 'Sube a la estación espacial')], [('e.modulo_vivienda', 1)], 200,
      'Elige la órbita como destino. Allí no pesas nada: saltar te sube y agacharte te baja.', True),
    m('modulo', 'Ampliar la casa', 'e.modulo_cupula', 3, 2.2, 'orbita', [('logro', 'e.modulo', 'Acopla un módulo a la estación')], [('e.modulo_solar', 1), ('e.modulo_nudo', 1)], 100,
      'Clic derecho con un módulo en un puerto de acoplamiento y se despliega solo.'),
    m('salto', 'Sin ascensor', 'm.feather', 4.5, 2.2, 'modulo', [('logro', 'e.salto_orbital', 'Salta de la estación a la Tierra')], [('m.elytra', 1)], 200,
      'Aléjate hacia abajo y la Tierra tirará de ti. Lleva algo para frenar.'),
])

capitulo('voltaje_espacio', 'europa', 95, 'Bajo el hielo', 'e.batiscafo', '58C8F0',
         'Una luna helada, un océano a oscuras y algo muy grande que vive en él.', [
    m('europa', 'La luna de hielo', 'e.hielo_rojizo', 0, 0, 'marte', [('viajar', 'e.europa', 'Pisa Europa')], [('e.panel_base', 32), ('e.cristal_base', 32)], 250,
      'Se llega con el cohete marciano: 20.000 mB la ida y otros tantos la vuelta. Júpiter llena medio cielo.', True),
    m('geiser', 'Sin escaleras', 'e.geiser', 1.5, 1, 'europa', [('logro', 'e.geiser', 'Deja que te lance un géiser')], [('m.firework_rocket', 16)], 60,
      'Están junto a las grietas rojizas. Cuando echan humo, colócate encima.'),
    m('base_europa', 'Aquí también vivía alguien', 'e.ladrillos_europeos', 1.5, -1, 'europa', [('logro', 'e.base_europa', 'Encuentra una base abandonada')], [('e.lampara_abisal', 8), ('m.diamond', 4)], 120,
      'Busca una caseta sobre el hielo: su pozo baja hasta el agua. Lee el diario.'),
    m('batiscafo', 'Veinte mil leguas', 'e.batiscafo', 1.5, 0, 'europa', ['e.batiscafo', ('logro', 'e.batiscafo', 'Baja al océano en él')], [('e.lingote_titanio', 8)], 150,
      'Lleva a dos con aire dentro, aguanta la presión y funde el hielo que le estorbe.', True),
    m('fondo', 'Hay luz ahí abajo', 'e.coral_luminoso', 3, 0, 'batiscafo', [('logro', 'e.fondo', 'Llega al fondo del océano')], [('e.esencia_luminosa', 8)], 120,
      'Bosques de algas, jardines de coral y campos de fumarolas. Casi todo brilla.'),
    m('nodulos', 'Bolas de metal', 'e.nodulo_metalico', 3, 1, 'batiscafo', [('m.raw_iron', 32), ('e.titanio_bruto', 8)], [('e.lingote_wolframio', 4)], 80,
      'En las llanuras de barro hay nódulos: al picarlos sueltan de todo.'),
    m('cristal_abisal', 'Brilla en la roca', 'e.cristal_abisal', 4.5, 0, 'fondo', [('e.cristal_abisal', 8)], [('e.cristal_abisal', 4)], 80,
      'Está en la roca del fondo y en las cuevas. Pide un pico de hierro.'),
    m('hidrotermal', 'Agua caliente gratis', 'e.generador_hidrotermal', 4.5, 1, 'fondo', ['e.generador_hidrotermal'], [('v.cable_oro', 32)], 120,
      'Encima de una fumarola da 800 FE/t para siempre. La fumarola no se puede mover.'),
    m('visor', 'Ver a oscuras', 'e.visor_abisal', 6, 0, 'cristal_abisal', ['e.visor_abisal', 'e.arpon_electrico'], [('e.bombona_oxigeno', 2)], 120,
      'Se monta en el casco espacial: ves a oscuras y aguantas cualquier presión.'),
    m('leviatan', 'No estaba dormido', 'e.corazon_leviatan', 7.5, 0, 'visor', ['e.baliza_sonar', ('logro', 'e.leviatan', 'Vence al leviatán')], [('m.netherite_ingot', 3), ('m.trident', 1)], 500,
      'Dale un cristal abisal a la baliza en mar abierto. Cuando abra la boca, apunta ahí.', True),
])

capitulo('voltaje_espacio', 'cinturon', 97, 'El borde del mapa', 'e.nave_minera', 'E8B860',
         'Rocas llenas de metales raros, un planeta que se vuelve verde y una puerta entre mundos.', [
    m('asteroides', 'Entre piedras', 'e.roca_asteroide', 0, 0, 'marte', [('viajar', 'e.asteroides', 'Llega al cinturón de asteroides')], [('e.bombona_oxigeno', 4), ('e.panel_base', 32)], 250,
      'Otro destino del cohete marciano: 12.000 mB. Te deja en un puesto minero que flota.', True),
    m('nave_minera', 'Pico y propulsor', 'e.nave_minera', 1.5, 0, 'asteroides', ['e.nave_minera', ('logro', 'e.nave_minera', 'Pica un asteroide con ella')], [('e.lingote_titanio', 8), ('v.poste_carga', 1)], 150,
      'Con clic izquierdo abre túneles de 3x3, y todo va a su bodega.', True),
    m('drones_rebeldes', 'Esta mina tiene dueño', 'e.hierro_meteorico', 1.5, 1, 'asteroides', [('matar', 'e.dron_minero', 5)], [('v.circuito', 16)], 100,
      'Los drones mineros siguen trabajando solos. Si su ojo se pone rojo, muévete.'),
    m('pecio', 'Turno 44', 'e.viga_estacion', 1.5, -1, 'asteroides', [('logro', 'e.pecio_minero', 'Encuentra el carguero perdido')], [('e.platino_bruto', 16), ('m.diamond', 4)], 150,
      'Un carguero partido en dos va a la deriva. El escáner de exploración lo encuentra.'),
    m('platino', 'Más que oro', 'e.lingote_platino', 3, 0, 'nave_minera', [('e.lingote_platino', 18)], [('e.lingote_platino', 9)], 100,
      'Busca los asteroides de metal. Las trituradoras de Create sacan más de cada mena.'),
    m('iridio', 'El corazón de la roca', 'e.lingote_iridio', 4.5, 1, 'platino', [('e.lingote_iridio', 4)], [('e.lingote_iridio', 2)], 150,
      'Está en el centro de los asteroides más grandes. Pide pico de diamante y un alto horno.'),
    m('terraformador', 'Un respiro', 'e.terraformador', 4.5, -1, 'platino', [('poner', 'e.terraformador'), ('logro', 'e.terraformador', 'Respira en su zona verde')], [('m.oak_sapling', 16), ('m.bone_meal', 64)], 250,
      'Llévalo a Marte y dale energía, agua y plantas. La hierba sale sola.', True),
    m('marte_verde', 'Planeta B', 'm.grass_block', 6, -1, 'terraformador', [('logro', 'e.marte_verde', 'Lleva el terraformador hasta el final')], [('m.golden_apple', 8), ('m.saddle', 1)], 500,
      '48 bloques a la redonda de bosque, lagos y animales. Con el cielo azul.', True),
    m('portal_estelar', 'La puerta', 'e.portal_estelar', 6, 1, ['iridio', 'reina', 'leviatan'], [('e.portal_estelar', 2)], [('v.bateria_litio', 2)], 300,
      'Pide el corazón de la reina y el del leviatán. La receta da dos: uno para cada lado.', True),
    m('cruzar', 'A un paso', 'm.ender_eye', 7.5, 1, 'portal_estelar', [('logro', 'e.portal_estelar', 'Cruza un portal a otro mundo')], [('m.netherite_ingot', 2), ('e.portal_estelar', 2)], 500,
      'Abrirlo cuesta 5 millones de FE. Y apártate, que sale una ola.', True),
])

capitulo('voltaje_cromo', 'cromo', 42, 'Carne y cromo', 'k.ojo_tactico', 'FF3CBE',
         'Cámbiate trozos del cuerpo por otros mejores. Los implantes no ocupan los huecos de la armadura.', [
    m('cromo', 'Como un espejo', 'k.lingote_cromo', 0, 0, 'voltaje:bateria', [('k.lingote_cromo', 4)], [('v.lingote_acero', 8), ('m.quartz', 8)], 40,
      'Acero y cuarzo en una mezcladora de Create, con un quemador de blaze debajo.'),
    m('sillon', 'Quirófano', 'k.sillon_operaciones', 1.5, 0, 'cromo', [('poner', 'k.sillon_operaciones')], [('k.chip_neural', 2), ('k.chasis_implante', 1)], 80,
      'Ocupa dos bloques. Dale energía por un cable, y clic derecho para tumbarte.', True),
    m('primer_implante', 'La primera vez no duele', 'k.piernas_resorte', 3, 0, 'sillon', [('logro', 'k.primer_implante', 'Ponte un implante')], [('k.inyector', 1), ('k.placa_cromo', 4)], 120,
      'El Ojo nocturno, el Digestor y las Piernas de resorte son buenos para empezar. Con la K ves tu cuerpo.', True),
    m('columna', 'Pilas incluidas', 'k.columna_bateria', 4.5, 1, 'primer_implante', ['k.columna_bateria'], [('v.bateria_portatil', 2)], 80,
      'La batería del cuerpo es pequeña. Con la Columna cabe mucho más, y se recarga un poco al andar.'),
    m('ojos', 'Mírame a los ojos', 'k.ojo_tactico', 4.5, -1, 'primer_implante', [('logro', 'k.ojos_nuevos', 'Lleva un ojo nocturno y otro táctico')], [('m.golden_carrot', 8)], 120,
      'Tienes dos ojos: cada uno puede ser distinto.'),
    m('firmware', 'Actualización disponible', 'k.firmware_raro', 4.5, 0, 'primer_implante', ['k.firmware_raro'], [('k.placa_cromo', 4), ('m.lapis_lazuli', 16)], 100,
      'En una mesa de herrería: el firmware, el implante y una placa de cromo.'),
    m('titanio', 'De un salto', 'k.piernas_titanio', 6, 1, 'columna', ['k.piernas_titanio'], [('m.golden_apple', 2)], 120,
      'Agáchate un segundo y salta. Corre pegado a una pared para subirte a ella.'),
    m('legendario', 'Cromo de leyenda', 'k.firmware_legendario', 6, 0, 'firmware', [('logro', 'k.legendario', 'Ponte un implante legendario')], [('m.diamond', 4)], 250,
      'El Firmware legendario pide restos de netherita. A veces hay alguno en las ruinas.', True),
    m('brazos', 'Armado hasta los dientes', 'k.cuchillas_mantis', 4.5, -2, 'primer_implante', [('logro', 'k.brazos_nuevos', 'Ponte un implante en los brazos')], [('k.placa_cromo', 6), ('k.inhibidor', 1)], 150,
      'Cuchillas, puños de gorila o látigo: elige uno. Funcionan con la mano vacía, y el clic derecho tiene truco.', True),
    m('misiles', 'Fuegos artificiales', 'k.lanzamisiles', 6, -2, 'brazos', ['k.lanzamisiles'], [('m.tnt', 8), ('v.bateria_portatil', 1)], 120,
      'Va en el antebrazo, y es compatible con cualquier arma. Mantén la G, apunta y suelta.'),
    m('camara_lenta', 'Más rápido que una bala', 'k.acelerador', 6, -1, 'ojos', [('logro', 'k.camara_lenta', 'Usa la cámara lenta')], [('m.ender_pearl', 8)], 200,
      'Con el Acelerador neural, pulsa la X con un arquero delante. Verás pasar la flecha.', True),
    m('hackeo', 'Contraseña: 1234', 'k.cubierta_hackeo', 7.5, -1, 'camara_lenta', [('logro', 'k.hackeo', 'Hackea algo')], [('k.chip_neural', 2), ('v.circuito', 8)], 200,
      'Mira a un monstruo de un grupo y pulsa la H. Luego apártate y disfruta.'),
    m('inhibidor', 'Tómate la pastilla', 'k.inhibidor', 7.5, 1, 'titanio', ['k.inhibidor'], [('k.inhibidor', 3)], 80,
      'Cuanto más cromo, menos humanidad. Si empiezas a ver cosas raras, pínchate un Inhibidor.'),
    m('moto', 'Nacido para correr', 'k.moto_neon', 1.5, -1.5, 'cromo', [('logro', 'k.moto', 'Súbete a una moto de neón')], [('m.cyan_dye', 4), ('v.bateria_portatil', 1)], 150,
      'Mantén el espacio para el turbo. Lo que dejas detrás corta, así que no lo pises. O róbale una a una banda.', True),
    m('contacto', 'Conozco a alguien', 'k.contacto', 4.5, 2.2, 'primer_implante', ['k.contacto'], [('m.emerald', 8)], 60,
      'Una brújula, un chip neural y un papel. Clic derecho, y sigue la flecha.'),
    m('clinica', 'Unos fideos, por favor', 'm.emerald', 6, 2.2, 'contacto', [('logro', 'k.clinica', 'Habla con el cirujano clandestino')], [('k.contrato', 1), ('k.placa_cromo', 8)], 150,
      'La puerta de hierro del fondo se abre con un botón. Al portero no le toques las narices.', True),
    m('psicopata', 'Se busca', 'k.contrato', 7.5, 2.2, 'clinica', [('logro', 'k.psicopata', 'Vence a un ciberpsicópata')], [('k.firmware_raro', 1), ('k.inhibidor', 2)], 300,
      'Firma el Contrato al aire libre y prepárate: lleva tanto cromo como tú. O más.'),
    m('jefe_banda', 'La calle es tuya', 'k.katana_neon', 9, 2.2, 'psicopata', [('logro', 'k.jefe_banda', 'Vence al jefe de una banda')], [('k.firmware_legendario', 1), ('m.diamond', 6)], 500,
      'Agachado, el Contacto busca guaridas. El jefe tiene un segundo corazón: hay que tumbarlo dos veces.', True),
    m('pistola', 'Sin apuntar', 'k.pistola_inteligente', 7.5, -2, 'misiles', ['k.pistola_inteligente'], [('v.bateria_portatil', 1), ('k.chip_neural', 2)], 150,
      'Mantén el clic derecho: las balas ya saben a dónde van.'),
    m('todo_cromo', 'Más máquina que persona', 'k.bloque_cromo', 9, 0, ['legendario', 'inhibidor', 'hackeo', 'misiles'], [('logro', 'k.todo_cromo', 'Llena todas las partes de tu cuerpo')], [('k.firmware_legendario', 1), ('m.netherite_ingot', 1)], 500,
      'Son catorce huecos. Con implantes legendarios te quedará algo de humanidad. Muy poca.', True),
])

capitulo('voltaje_cromo', 'ciudad', 43, 'La Ciudad de Neón', 'k.telefono', '38E8FF',
         'Un taxi que vuela, una ciudad que no duerme y gente que paga bien por no hacer preguntas.', [
    m('telefono', '¿Dígame?', 'k.telefono', 0, 0, 'cromo', ['k.telefono'], [('m.emerald', 6)], 60,
      'Placas de cromo, un chip neural y un cristal. Clic derecho para encenderlo.'),
    m('ciudad', 'La gran ciudad', 'k.aerocoche', 1.5, 0, 'telefono', [('logro', 'k.ciudad', 'Coge un taxi a la Ciudad de Neón')], [('k.credito', 24)], 150,
      'Sal a cielo abierto, abre la aplicación Taxi y elige la Ciudad de Neón. La primera carrera es gratis.', True),
    m('fideos', 'Una de fideos', 'k.fideos_neon', 3, 1.4, 'ciudad', ['k.fideos_neon'], [('k.refresco', 4)], 60,
      'Busca un rótulo con un cuenco. Los créditos te los cambia cualquier cajero por esmeraldas.'),
    m('encargo', 'Trabajo a destajo', 'k.paquete', 3, 0, 'ciudad', [('logro', 'k.encargo', 'Termina un encargo')], [('k.credito', 16), ('k.inhibidor', 1)], 150,
      'En el teléfono, en Encargos. Las entregas son lo más tranquilo. Casi siempre.', True),
    m('caja', 'Clic, clic, clic', 'k.caja_fuerte', 4.5, -1.4, 'encargo', [('logro', 'k.caja_fuerte', 'Fuerza una caja fuerte')], [('k.chip_datos', 1)], 200,
      'Están en las sedes del Centro Financiero, vigiladas. Tarda diez segundos en abrirse, y la alarma suena desde el primero.'),
    m('robo', 'El golpe', 'k.chip_datos', 6, -1.4, 'caja', [('logro', 'k.robo', 'Termina un encargo de robo')], [('k.firmware_raro', 1), ('k.credito', 32)], 300,
      'Entra, abre, sal y despista a la policía. Tener el coche en la puerta ayuda.', True),
    m('cajero', 'Retirada de efectivo', 'k.cajero', 3, -1.4, 'ciudad', [('logro', 'k.cajero', 'Hackea un cajero')], [('k.chip_neural', 2)], 150,
      'Con la Cubierta de hackeo, míralo y pulsa la H.'),
    m('diez', 'Autónomo del mes', 'k.credito', 4.5, 0, 'encargo', [('logro', 'k.diez_encargos', 'Termina diez encargos')], [('k.credito', 64), ('m.golden_apple', 2)], 300,
      'Cada media jornada salen ofertas nuevas. Cuanta más fama, mejor pagan.'),
    m('banda', 'Ya eres de los nuestros', 'k.contacto', 6, 0, 'diez', [('logro', 'k.de_los_nuestros', 'Llega a 25 de fama con una banda')], [('k.firmware_raro', 1)], 300,
      'Kira trabaja para los Neones, y Tuerca para los Oxidados. No se puede contentar a los dos.', True),
    m('coche', 'Donde vamos no hacen falta calles', 'k.aerocoche', 4.5, 1.4, 'encargo', [('logro', 'k.aerocoche', 'Compra o fabrica un aerocoche')], [('v.bateria_portatil', 2), ('m.red_dye', 4)], 300,
      'En un concesionario, o en tu mesa de trabajo con bloques de cromo y dos motores. En casa también vuela.', True),
    m('robar', 'Lo trajo la grúa', 'k.aerocoche', 6, 1.4, 'coche', [('logro', 'k.robar_coche', 'Roba un aerocoche')], [('k.credito', 24)], 200,
      'Los aparcados están en los tejados y en los aparcamientos. A los que van por la calle, ponte delante.'),
    m('estrellas', 'Servicio de cinco estrellas', 'k.refresco', 7.5, 1.4, 'robar', [('logro', 'k.cinco_estrellas', 'Consigue cinco estrellas')], [('m.totem_of_undying', 1)], 400,
      'Con cinco estrellas vienen los antidisturbios. Ten pensado por dónde vas a salir.', True),
    m('leyenda', 'Leyenda de la calle', 'k.katana_neon', 7.5, 0, ['banda', 'robo'], [('logro', 'k.leyenda', 'Llega a 100 de fama con una banda')], [('k.firmware_legendario', 1), ('m.netherite_ingot', 1)], 800,
      'Que se aparten al verte pasar.', True),
])

capitulo('voltaje_cromo', 'ciberespacio', 44, 'El Ciberespacio', 'k.sillon_inmersion', 'A05CFF',
         'Tu cuerpo se queda en el sillón. Tu cabeza, no.', [
    m('sillon', 'Póngase cómodo', 'k.sillon_inmersion', 0, 0, 'cromo', [('poner', 'k.sillon_inmersion')], [('v.bateria_portatil', 1)], 80,
      'Placas de cromo, un chip neural y dos baterías. Dale energía: aguanta un millón de FE.'),
    m('conectado', 'Al otro lado', 'k.red_azul', 1.5, 0, 'sillon', [('logro', 'k.conectado', 'Conéctate a la red')], [('k.credito', 16)], 100,
      'Empieza por el Quiosco de barrio. Dentro no llevas nada tuyo: solo los cuatro programas, en los cuatro primeros huecos.', True),
    m('guardaespaldas', 'No me despiertes', 'm.iron_door', 1.5, 1.5, 'sillon', [('leer', 'Mientras estás dentro, tu cuerpo sigue en el sillón. Ponlo en una habitación cerrada')], [('m.iron_door', 2), ('m.stone_button', 4)], 40,
      'Si un zombi golpea tu cuerpo, vuelves de golpe. Y casi sin datos.'),
    m('nodo', 'Acceso concedido', 'k.disco_datos', 3, -1.4, 'conectado', [('logro', 'k.primer_nodo', 'Rompe el código de un nodo')], [('k.chip_neural', 1)], 120,
      'Empieza por la fila marcada. La casilla que elijas manda su columna, y la siguiente su fila. Busca por dónde se repiten las claves.'),
    m('programa', 'Versión 2.0', 'k.filo_datos', 4.5, -1.4, 'nodo', [('logro', 'k.programa_mejor', 'Mejora un programa')], [('k.credito', 24)], 150,
      'Cuesta 150 datos en la pantalla del sillón. Para empezar, el Filo.'),
    m('daemon', 'Exorcismo digital', 'k.pulso', 3, 0, 'conectado', [('logro', 'k.daemon', 'Destruye a un Daemon')], [('m.golden_apple', 2)], 250,
      'Rompe las anclas y mira lo que hace: si carga el rayo, corre de lado; si baja y golpea, salta la onda.', True),
    m('quiosco', 'Quiosco de barrio', 'k.red_azul', 4.5, 0, 'daemon', [('logro', 'k.servidor_0', 'Sal del primer servidor')], [('k.disco_datos', 1)], 200,
      'No basta con ganar: hay que salir por el círculo de luz.'),
    m('banco', 'Banco Kilovatio', 'k.red_ambar', 6, 0, 'quiosco', [('logro', 'k.servidor_1', 'Sal del segundo servidor')], [('k.firmware_raro', 1), ('k.disco_datos', 1)], 300,
      'Uno de los nodos puede ser un troyano. Si te parece que respira, no es un nodo.'),
    m('argos', 'Argos Seguridad', 'k.red_roja', 7.5, 0, 'banco', [('logro', 'k.servidor_2', 'Sal del tercer servidor')], [('k.firmware_raro', 2), ('m.diamond', 6)], 500,
      'El rastro sube deprisa y los rastreadores pegan fuerte. Lleva el Salto mejorado.', True),
    m('boveda', 'La Bóveda Negra', 'k.red_morada', 9, 0, 'argos', [('logro', 'k.servidor_3', 'Sal del último servidor')], [('k.firmware_legendario', 1), ('m.netherite_ingot', 1)], 1000,
      'Nadie ha salido de aquí. Todavía. Si vais varios, uno puede unirse a la partida de otro desde su propio sillón.', True),
    m('cubierta', 'Oficina portátil', 'k.cubierta', 6, 1.4, 'quiosco', ['k.cubierta'], [('v.bateria_portatil', 1)], 200,
      'Con un disco de datos y dos chips. Te conectas en cualquier parte, pero te quedas tirado en el suelo.'),
    m('perfecto', 'Hacker de verdad', 'k.chip_neural', 6, -1.4, ['programa', 'quiosco'], [('logro', 'k.codigo_perfecto', 'Mete todas las claves de un nodo difícil')], [('k.disco_datos', 2)], 400,
      'Vale una bóveda de Argos Seguridad o cualquier nodo de la Bóveda Negra. Los demás son demasiado fáciles.'),
    m('mascota', '¡Buen virus!', 'k.virus_domesticado', 9, 1.4, 'boveda', ['k.virus_domesticado'], [('m.cake', 1)], 500,
      'A veces, al salir de la Bóveda Negra, uno te sigue a casa. Muerde a los monstruos y no come nada.', True),
])

capitulo('voltaje_jurasico', 'jurasico', 45, 'La vida se abre camino', 'j.huevo_dino', '6FBF4A',
         'De una piedra con un hueso dentro a un tiranosaurio con silla. ¿Qué puede salir mal?', [
    m('fosil', 'Huesos duros', 'j.fosil', 0, 0, 'voltaje:bateria', [('j.fosil', 6)], [('m.brush', 1), ('m.bone_meal', 16)], 40,
      'Salen al picar piedra, y muchos más en la arenisca de los desiertos.'),
    m('ambar', 'Un mosquito con suerte', 'j.ambar', 1.5, 1.2, 'fosil', ['j.ambar'], [('m.emerald', 4)], 80,
      'Busca debajo de las selvas y los pantanos. Su ADN está mucho mejor guardado.'),
    m('limpiadora', 'Con mucho cuidado', 'j.limpiadora_fosiles', 1.5, 0, 'fosil', [('poner', 'j.limpiadora_fosiles'), 'j.adn_dino'], [('j.fosil', 6), ('v.circuito', 2)], 80,
      'Cada fósil da una muestra de una especie. Junta varias de la misma.', True),
    m('secuenciador', 'Copiar y pegar', 'j.secuenciador_adn', 3, 0, 'limpiadora', [('poner', 'j.secuenciador_adn')], [('v.jeringuilla', 4), ('m.egg', 2)], 100,
      'Hasta un 40 % se puede rellenar con ADN de otros animales, sacado con una Jeringuilla.'),
    m('huevo', 'Qué huevo más raro', 'j.huevo_dino', 4.5, 0, 'secuenciador', ['j.huevo_dino'], [('j.ambar', 2)], 150,
      'Cuando el genoma llegue al 100 %, ponle un huevo de gallina.', True),
    m('vallas', 'Diez mil voltios', 'j.poste_contencion', 3, -1.5, 'limpiadora', [('poner', 'j.poste_contencion', 4)], [('j.poste_contencion', 4), ('m.chain', 8)], 80,
      'Hazlas antes de que nazca nadie. Y ponles una batería: si se va la luz, se van ellos.'),
    m('nacer', '¡Ha nacido!', 'j.incubadora_dinos', 6, 0, ['huevo', 'vallas'], [('poner', 'j.incubadora_dinos'), ('logro', 'j.nacer', 'Incuba un dinosaurio')], [('m.beef', 16), ('m.hay_block', 8)], 200,
      'Tarda cuatro minutos en nacer. Lo primero que verá será a ti.', True),
    m('comedero', 'A comer', 'j.comedero_dinos', 6, -1.5, 'nacer', [('poner', 'j.comedero_dinos')], [('m.hay_block', 16), ('m.cooked_beef', 8)], 60,
      'Vienen solos cuando tienen hambre. Un carnívoro muerto de hambre no conoce ni a su dueño.'),
    m('adulto', 'Cómo crecen', 'j.carne_dino', 7.5, 0, 'nacer', [('logro', 'j.adulto', 'Cría un dinosaurio hasta que sea adulto')], [('j.silla_dino', 1)], 200,
      'Cuanto mejor coma, antes crece. En su ficha ves cuánto le falta.'),
    m('montar', 'Agárrate fuerte', 'j.silla_dino', 9, 0, 'adulto', [('logro', 'j.montar', 'Móntate en un dinosaurio')], [('m.golden_carrot', 8), ('m.name_tag', 1)], 250,
      'Clic izquierdo para morder, y espacio para su poder. El pteranodon vuela, y el mosasaurio bucea.', True),
    m('huevo_propio', 'Sin ayuda del laboratorio', 'j.huevo_dino', 9, 1.5, 'adulto', [('logro', 'j.huevo_propio', 'Consigue que tus dinosaurios pongan un huevo')], [('m.diamond', 4)], 250,
      'Dos adultos de la misma especie, con la tripa llena, y algo que les guste.'),
    m('parque', 'No reparamos en gastos', 'j.puerta_parque', 1.5, -1.5, 'fosil', [('logro', 'j.parque', 'Encuentra el parque abandonado')], [('v.bateria_portatil', 1), ('j.dardo', 16)], 200,
      'Un sitio precioso, con laboratorio y todo. El que vive allí no ha comido en años.', True),
    m('rifle', 'Dulces sueños', 'j.rifle_dardos', 4.5, -1.5, ['parque', 'vallas'], [('logro', 'j.domar', 'Doma a un dinosaurio salvaje')], [('j.dardo', 16), ('j.silla_dino', 1)], 300,
      'Duérmelo con el Rifle de dardos y dale de comer antes de que se despierte.', True),
    m('puerta', 'Bienvenidos al parque', 'j.puerta_parque', 7.5, -1.5, 'comedero', [('poner', 'j.puerta_parque')], [('m.lantern', 8), ('m.jungle_log', 32)], 150,
      'Ocho bloques de ancho y nueve de alto. Ponle nombre en un yunque, y el cartel lo dirá.'),
    m('trex', 'El rey a tus pies', 'j.trex_spawn_egg', 10.5, 0, 'montar', [('logro', 'j.montar_trex', 'Móntate en un tiranosaurio')], [('m.netherite_ingot', 1), ('m.golden_apple', 4)], 500,
      'Su rugido hace correr a todo lo que tenga delante. A ti también te temblará la pantalla.', True),
    m('arca', 'El arca', 'j.secuenciador_adn', 10.5, 1.5, ['montar', 'huevo_propio'], [('logro', 'j.todos', 'Consigue el ADN o el huevo de los nueve dinosaurios')], [('m.nether_star', 1)], 1000,
      'Los del mar solo salen en los fósiles del fondo del océano, y en el ámbar.', True),
])
