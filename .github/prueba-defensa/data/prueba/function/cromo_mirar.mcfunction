execute if entity @e[tag=c10,nbt={"neoforge:attachments":{"voltaje_cromo:cuerpo":{Huecos:{SANGRE:{Implante:"nanobots",Calidad:1}}}}}] run say OK los brazos robot le ponen los nanobots raros
execute unless entity @e[tag=c10,nbt={"neoforge:attachments":{"voltaje_cromo:cuerpo":{Huecos:{SANGRE:{Implante:"nanobots",Calidad:1}}}}}] run say FALLO los brazos robot le ponen los nanobots raros
execute if data entity @e[tag=c10,limit=1] "neoforge:attachments"."voltaje_cromo:cuerpo".Energia run say OK y el cuerpo lleva su batería
execute unless data entity @e[tag=c10,limit=1] "neoforge:attachments"."voltaje_cromo:cuerpo".Energia run say FALLO y el cuerpo lleva su batería
execute store result score cr prueba run voltaje_cromo energia @e[tag=c10,limit=1]
execute if score cr prueba matches 20000..25000 run say OK el sillón llena la batería del cuerpo
execute unless score cr prueba matches 20000..25000 run say FALLO el sillón llena la batería del cuerpo
execute if entity @e[tag=c11,nbt={active_effects:[{id:"minecraft:night_vision"}]}] run say OK el ojo nocturno ve en la oscuridad
execute unless entity @e[tag=c11,nbt={active_effects:[{id:"minecraft:night_vision"}]}] run say FALLO el ojo nocturno ve en la oscuridad
execute unless entity @e[tag=c11,nbt={active_effects:[{id:"minecraft:blindness"}]}] run say OK el raro no se queda ciego
execute if entity @e[tag=c11,nbt={active_effects:[{id:"minecraft:blindness"}]}] run say FALLO el raro no se queda ciego
execute store result score cr prueba run data get entity @e[tag=c5,limit=1] Health
execute if score cr prueba matches 15.. run say OK los nanobots curan solos
execute unless score cr prueba matches 15.. run say FALLO los nanobots curan solos
execute store result score cr prueba run voltaje_cromo energia @e[tag=c5,limit=1]
execute if score cr prueba matches ..24800 run say OK y gastan energía al curar
execute unless score cr prueba matches ..24800 run say FALLO y gastan energía al curar
# ya se le ha pasado la resistencia: con el corazón descargado, muere
damage @e[tag=c2,limit=1] 1000 minecraft:generic
setblock 34 -60 8 air destroy
schedule function prueba:cromo_fin 9s
