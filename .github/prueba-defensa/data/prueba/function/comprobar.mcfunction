execute unless entity @e[tag=ametralladora] run say OK ametralladora
execute if entity @e[tag=ametralladora] run say FALLO ametralladora
execute unless entity @e[tag=lanzallamas] run say OK lanzallamas
execute if entity @e[tag=lanzallamas] run say FALLO lanzallamas
execute if entity @e[tag=criogenica,nbt={active_effects:[{id:"minecraft:slowness"}]}] run say OK criogénica
execute unless entity @e[tag=criogenica,nbt={active_effects:[{id:"minecraft:slowness"}]}] run say FALLO criogénica
execute unless entity @e[tag=mortero] run say OK mortero
execute if entity @e[tag=mortero] run say FALLO mortero
execute unless entity @e[tag=antiaerea] run say OK antiaérea
execute if entity @e[tag=antiaerea] run say FALLO antiaérea
execute if entity @e[tag=vaca,nbt={Health:10.0f}] run say OK la vaca sigue entera
execute unless entity @e[tag=vaca,nbt={Health:10.0f}] run say FALLO la vaca sigue entera
execute unless entity @e[tag=alambrada] run say OK alambrada
execute if entity @e[tag=alambrada] run say FALLO alambrada
execute unless block 70 -60 60 voltaje_defensa:mina_explosiva run say OK mina explosiva
execute if block 70 -60 60 voltaje_defensa:mina_explosiva run say FALLO mina explosiva
execute unless block 90 -60 60 voltaje_defensa:mina_humo run say OK mina de humo
execute if block 90 -60 60 voltaje_defensa:mina_humo run say FALLO mina de humo
execute if block 60 -60 100 voltaje_defensa:muro_blindado run say OK el muro aguanta la dinamita
execute unless block 60 -60 100 voltaje_defensa:muro_blindado run say FALLO el muro aguanta la dinamita
execute unless block 60 -60 100 voltaje_defensa:muro_blindado[grietas=0] run say OK el muro se agrieta
execute if block 60 -60 100 voltaje_defensa:muro_blindado[grietas=0] run say FALLO el muro se agrieta
execute if data block 61 -60 80 Items[{id:"voltaje_defensa:balas"}] run say OK la fábrica llena el cofre
execute unless data block 61 -60 80 Items[{id:"voltaje_defensa:balas"}] run say FALLO la fábrica llena el cofre
execute if block 61 -60 90 redstone_lamp[lit=true] run say OK el radar da señal
execute unless block 61 -60 90 redstone_lamp[lit=true] run say FALLO el radar da señal
execute if block -89 -60 0 redstone_lamp[lit=true] run say OK el centro de mando avisa
execute unless block -89 -60 0 redstone_lamp[lit=true] run say FALLO el centro de mando avisa
execute if entity @e[tag=coloso] run say OK el Coloso existe
kill @e[tag=coloso]
schedule function prueba:oleada 2s
