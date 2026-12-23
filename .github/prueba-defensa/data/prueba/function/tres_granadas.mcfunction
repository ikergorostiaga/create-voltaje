execute unless entity @e[tag=g_explosiva,nbt={Health:20.0f}] run say OK la granada explosiva
execute if entity @e[tag=g_explosiva,nbt={Health:20.0f}] run say FALLO la granada explosiva
execute if entity @e[tag=g_vaca,nbt={Health:10.0f}] run say OK la granada no hiere a la vaca
execute unless entity @e[tag=g_vaca,nbt={Health:10.0f}] run say FALLO la granada no hiere a la vaca
execute if entity @e[tag=g_congelante,nbt={active_effects:[{id:"minecraft:slowness"}]}] run say OK la granada congelante
execute unless entity @e[tag=g_congelante,nbt={active_effects:[{id:"minecraft:slowness"}]}] run say FALLO la granada congelante
execute unless entity @e[tag=g_electrica,nbt={Health:20.0f}] run say OK la granada eléctrica
execute if entity @e[tag=g_electrica,nbt={Health:20.0f}] run say FALLO la granada eléctrica
execute unless entity @e[tag=g_gravedad,nbt={Health:20.0f}] run say OK la granada de gravedad
execute if entity @e[tag=g_gravedad,nbt={Health:20.0f}] run say FALLO la granada de gravedad
execute unless entity @e[type=voltaje_defensa:granada] run say OK las granadas estallan
execute if entity @e[type=voltaje_defensa:granada] run say FALLO las granadas estallan
execute if block -79 -57 61 voltaje_defensa:compuerta_silo[abierta=true] run say OK la compuerta del silo se abre
execute unless block -79 -57 61 voltaje_defensa:compuerta_silo[abierta=true] run say FALLO la compuerta del silo se abre
