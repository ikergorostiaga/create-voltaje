execute if entity @e[tag=mina2,nbt={active_effects:[{id:"minecraft:slowness"}]}] run say OK la mina eléctrica aturde
execute unless entity @e[tag=mina2,nbt={active_effects:[{id:"minecraft:slowness"}]}] run say FALLO la mina eléctrica aturde
execute if entity @e[type=area_effect_cloud] run say OK la mina de humo suelta su nube
execute unless entity @e[type=area_effect_cloud] run say FALLO la mina de humo suelta su nube
execute if entity @e[tag=criogenica,nbt={active_effects:[{id:"minecraft:slowness"}]}] run say OK criogénica
execute unless entity @e[tag=criogenica,nbt={active_effects:[{id:"minecraft:slowness"}]}] run say FALLO criogénica
