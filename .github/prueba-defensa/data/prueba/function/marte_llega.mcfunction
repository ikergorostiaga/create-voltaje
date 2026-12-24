execute in voltaje_espacio:marte run data get block 40 291 42
execute in voltaje_espacio:marte as @e[tag=!nada,type=voltaje_espacio:cohete_carga] run data get entity @s Pos
execute in voltaje_espacio:marte if entity @e[type=voltaje_espacio:cohete_carga,x=39,y=291,z=39,dx=3,dy=3,dz=3,nbt={Estado:0}] run say OK el cohete de carga llega solo a Marte
execute in voltaje_espacio:marte unless entity @e[type=voltaje_espacio:cohete_carga,x=39,y=291,z=39,dx=3,dy=3,dz=3,nbt={Estado:0}] run say FALLO el cohete de carga llega solo a Marte
execute in voltaje_espacio:marte if block 40 291 42 voltaje_espacio:torre_carga{Llegadas:{Items:[{id:"minecraft:diamond",count:7}]}} run say OK la otra torre lo descarga
execute in voltaje_espacio:marte unless block 40 291 42 voltaje_espacio:torre_carga{Llegadas:{Items:[{id:"minecraft:diamond",count:7}]}} run say FALLO la otra torre lo descarga
execute in voltaje_espacio:marte if entity @e[type=voltaje_espacio:cohete_carga,nbt={Gasolina:8000}] run say OK y gasta 6000 mB
execute in voltaje_espacio:marte unless entity @e[type=voltaje_espacio:cohete_carga,nbt={Gasolina:8000}] run say FALLO y gasta 6000 mB
execute in voltaje_espacio:marte run setblock 41 291 42 redstone_block
schedule function prueba:marte_vuelta 44s
