data get entity @e[tag=cohete,limit=1] Pos
execute in overworld if entity @e[tag=cohete,x=251,y=-60,z=251,dx=2,dy=3,dz=2,nbt={Estado:0}] run say OK el cohete vuelve a su plataforma
execute in overworld unless entity @e[tag=cohete,x=251,y=-60,z=251,dx=2,dy=3,dz=2,nbt={Estado:0}] run say FALLO el cohete vuelve a su plataforma
execute in overworld if entity @e[tag=piloto,x=251,y=-60,z=251,dx=2,dy=9,dz=2,nbt={Health:20.0f}] run say OK y el piloto llega bien
execute in overworld unless entity @e[tag=piloto,x=251,y=-60,z=251,dx=2,dy=9,dz=2,nbt={Health:20.0f}] run say FALLO y el piloto llega bien
kill @e[tag=luna,tag=!feria,type=!voltaje_espacio:cohete_carga]
execute in voltaje_espacio:luna run forceload remove all
forceload remove 240 240 271 271
say OK (dato) lo del espacio está visto
