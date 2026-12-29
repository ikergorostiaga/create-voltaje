execute if entity @e[tag=siete_barco,x=-56,y=-60,z=60,dx=12,dy=6,dz=40] run say OK el barco de guerra navega
execute unless entity @e[tag=siete_barco,x=-56,y=-60,z=60,dx=12,dy=6,dz=40] run say FALLO el barco de guerra navega
execute if entity @e[tag=siete_barco,x=-56,y=-60,z=25,dx=12,dy=6,dz=66] run say OK el barco se para antes de la orilla
execute unless entity @e[tag=siete_barco,x=-56,y=-60,z=25,dx=12,dy=6,dz=66] run say FALLO el barco se para antes de la orilla
execute if entity @e[tag=siete_cae,x=55,y=-58,z=75,dx=10,dy=2.4,dz=10] run say OK el barco cae al agua y flota
execute unless entity @e[tag=siete_cae,x=55,y=-58,z=75,dx=10,dy=2.4,dz=10] run say FALLO el barco cae al agua y flota
execute unless entity @e[tag=siete_zombi] run say OK los antiaéreos del barco disparan solos
execute if entity @e[tag=siete_zombi] run say FALLO los antiaéreos del barco disparan solos
execute unless entity @e[tag=siete_robot,nbt={Health:40f}] run say OK la balandra dispara sus cañones
execute if entity @e[tag=siete_robot,nbt={Health:40f}] run say FALLO la balandra dispara sus cañones
execute if entity @e[type=voltaje_defensa:pirata] run say OK los barcos lanzan piratas
execute unless entity @e[type=voltaje_defensa:pirata] run say FALLO los barcos lanzan piratas
execute if entity @e[type=voltaje_defensa:pirata,nbt={Variante:2}] run say OK el capitán salta del galeón herido
execute unless entity @e[type=voltaje_defensa:pirata,nbt={Variante:2}] run say FALLO el capitán salta del galeón herido
execute if entity @e[tag=siete_balandra,x=-74,y=-59,z=25,dx=148,dy=3,dz=70] run say OK la balandra sigue a flote
execute unless entity @e[tag=siete_balandra,x=-74,y=-59,z=25,dx=148,dy=3,dz=70] run say FALLO la balandra sigue a flote
damage @e[tag=siete_balandra,limit=1] 600 generic
damage @e[tag=siete_galeon,limit=1] 800 generic
schedule function prueba:siete_hunde 8s
