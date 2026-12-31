"""El laboratorio X-13 de Voltaje: Infección: lo que lo pone en el mundo y su botín. Lo llama datos_infeccion.py."""
MOD = 'voltaje_infeccion'
P = lambda n: f'{MOD}:{n}'
M = lambda s: [f'minecraft:{x}' for x in s.split()]


def poner(escribir, etiqueta, nombres):
    N = 'laboratorio_x13'
    escribir(f'{MOD}/worldgen/template_pool/{N}.json', {'fallback': 'minecraft:empty', 'elements': [{'weight': 1, 'element': {
        'element_type': 'minecraft:single_pool_element', 'location': P(N), 'processors': 'minecraft:empty', 'projection': 'rigid'}}]})
    escribir(f'{MOD}/worldgen/structure/{N}.json', {
        'type': 'minecraft:jigsaw', 'biomes': f'#{MOD}:has_structure/{N}', 'step': 'surface_structures', 'spawn_overrides': {}, 'terrain_adaptation': 'none', 'start_pool': P(N), 'size': 1,
        'start_height': {'absolute': -19}, 'project_start_to_heightmap': 'WORLD_SURFACE_WG', 'max_distance_from_center': 80, 'use_expansion_hack': False})
    escribir(f'{MOD}/worldgen/structure_set/laboratorios.json', {'structures': [{'structure': P(N), 'weight': 1}], 'placement': {'type': 'minecraft:random_spread', 'spacing': 34, 'separation': 12, 'salt': 1308202613}})
    etiqueta(f'{MOD}/tags/worldgen/biome/has_structure/{N}.json', *M('plains sunflower_plains savanna savanna_plateau meadow forest flower_forest birch_forest old_growth_birch_forest dark_forest taiga old_growth_pine_taiga old_growth_spruce_taiga snowy_plains snowy_taiga cherry_grove'))
    etiqueta(f'{MOD}/tags/worldgen/structure/laboratorio.json', P(N))
    n_ = lambda lo, hi: {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}}

    def ob(n, peso, lo=1, hi=1):
        return {'type': 'minecraft:item', 'name': n if ':' in n else P(n), 'weight': peso, **({'functions': [n_(lo, hi)]} if hi > 1 else {})}

    def cofre(nombre, *pozos):
        escribir(f'{MOD}/loot_table/chests/{nombre}.json', {'type': 'minecraft:chest', 'random_sequence': P(f'chests/{nombre}'), 'pools': [{'rolls': {'type': 'minecraft:uniform', 'min': a, 'max': b} if a != b else a, 'entries': list(e)} for a, b, *e in pozos]})
    m = 'minecraft:'
    cofre('lab_entrada', (1, 1, ob('mascara_gas', 3), ob('kit_muestras', 2, 2, 4)), (3, 6, ob(m + 'bread', 12, 1, 4), ob(m + 'coal', 10, 2, 6), ob(m + 'iron_ingot', 10, 1, 5), ob(m + 'glass_bottle', 8, 1, 4), ob(m + 'paper', 8, 1, 5), ob(m + 'cooked_beef', 8, 1, 3),
                                                                                       ob('voltaje:lingote_acero', 7, 1, 3), ob('antiviral', 4), ob(m + 'torch', 8, 3, 9)))
    cofre('lab_analisis', (1, 1, ob('kit_muestras', 4, 1, 4), ob('anticuerpos', 3, 1, 3)), (3, 6, ob(m + 'glass_bottle', 12, 2, 5), ob(m + 'sugar', 9, 1, 5), ob('voltaje:circuito', 8, 1, 2), ob('voltaje:bobina_cobre', 7, 1, 3), ob(m + 'redstone', 9, 2, 8),
                                                                                              ob(m + 'golden_apple', 4), ob(m + 'golden_carrot', 5, 1, 2), ob(m + 'quartz', 8, 2, 6), ob(m + 'spyglass', 2)))
    cofre('lab_clinica', (1, 1, ob('antiviral', 5, 1, 3), ob('cura', 1)), (3, 5, ob(m + 'white_wool', 8, 1, 4), ob(m + 'glistering_melon_slice', 7, 1, 3), ob(m + 'honey_bottle', 8, 1, 2), ob(m + 'golden_apple', 5), ob(m + 'gold_ingot', 7, 1, 4), ob('mascara_gas', 2), ob(m + 'milk_bucket', 4)))
    cofre('lab_camara', (1, 1, ob('cura', 4, 1, 2), ob('granada_cura', 4, 1, 3), ob('vacuna', 1)), (3, 5, ob(m + 'diamond', 7, 1, 3), ob(m + 'emerald', 8, 2, 5), ob('voltaje:lingote_acero', 10, 2, 5), ob('voltaje:circuito', 8, 1, 3), ob('voltaje:bateria_portatil', 4),
                                                                                                    ob('tejido_infectado', 8, 1, 4), ob('bola_esporas', 8, 1, 3)))
