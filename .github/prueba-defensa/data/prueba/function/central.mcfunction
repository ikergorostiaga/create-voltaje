# --- Voltaje 0.23: la central nuclear abandonada. La plantilla entera bajo tierra (con la esquina en 760 -60 760), y otra puesta por el juego
place template voltaje:central_nuclear 760 -60 760
execute if block 789 -49 775 voltaje:puerta_tarjeta_amarilla if block 775 -49 778 voltaje:puerta_tarjeta_roja if block 776 -57 786 voltaje:consola_central run say OK la central se levanta con sus puertas y su consola
execute unless block 789 -49 775 voltaje:puerta_tarjeta_amarilla run say FALLO la central se levanta con sus puertas y su consola
tag @e[type=voltaje:argos,x=760,y=-60,z=760,dx=48,dy=20,dz=50] add luna
tag @e[type=voltaje:argos,x=760,y=-60,z=760,dx=48,dy=20,dz=50] add cargos
tag @e[type=voltaje:rodador,x=760,y=-60,z=760,dx=48,dy=20,dz=50] add luna
tag @e[type=voltaje:zombi_irradiado,x=760,y=-60,z=760,dx=48,dy=20,dz=50] add luna
# un cerdo quieto en medio de la primera barrera, que no es de la casa
summon pig 796.5 -49 765.5 {NoAI:1b,Tags:["luna","cbarrera"]}
# el botín que no puede faltar
loot spawn 765 -30 805 loot voltaje:chests/central_amarilla
loot spawn 765 -30 805 loot voltaje:chests/central_roja
loot spawn 765 -30 805 loot voltaje:entities/argos
execute if entity @e[type=item,nbt={Item:{id:"voltaje:tarjeta_amarilla"}}] if entity @e[type=item,nbt={Item:{id:"voltaje:tarjeta_roja"}}] if entity @e[type=item,nbt={Item:{id:"voltaje:ojo_argos"}}] run say OK las tarjetas y el Ojo de Argos salen siempre
execute unless entity @e[type=item,nbt={Item:{id:"voltaje:tarjeta_roja"}}] run say FALLO las tarjetas y el Ojo de Argos salen siempre
kill @e[type=item,x=760,y=-40,z=800,dx=10,dy=20,dz=10]
schedule function prueba:central_mirar 6s
schedule function prueba:central_mundo 14s
