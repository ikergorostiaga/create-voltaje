execute in overworld run data get block 312 -60 310
execute in voltaje_espacio:marte run data get block 40 291 42
execute in overworld if entity @e[type=voltaje_espacio:cohete_carga,x=309,y=-60,z=309,dx=3,dy=4,dz=3,nbt={Estado:0}] run say OK con redstone vuelve a la Tierra
execute in overworld unless entity @e[type=voltaje_espacio:cohete_carga,x=309,y=-60,z=309,dx=3,dy=4,dz=3,nbt={Estado:0}] run say FALLO con redstone vuelve a la Tierra
# se rompe la torre de Marte y se pone otra: la de la Tierra tiene que apuntar a la nueva
execute in voltaje_espacio:marte run setblock 40 291 42 air
execute in voltaje_espacio:marte run place template prueba:torre_north 40 291 42
schedule function prueba:marte_otra 3s
