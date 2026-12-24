execute unless entity @e[tag=seis_robot,nbt={Health:40f}] run say OK el caza dispara plasma
execute if entity @e[tag=seis_robot,nbt={Health:40f}] run say FALLO el caza dispara plasma
execute unless entity @e[tag=seis_cerdo] run say OK el abductor se lleva el cerdo
execute if entity @e[tag=seis_cerdo] run say FALLO el abductor se lleva el cerdo
execute if data entity @e[tag=seis_abductor,limit=1] Bodega[0] run say OK el cerdo va en la bodega
execute unless data entity @e[tag=seis_abductor,limit=1] Bodega[0] run say FALLO el cerdo va en la bodega
execute store result score marcianos prueba run execute if entity @e[type=voltaje_defensa:marciano,x=-100,y=-64,z=20,dx=80,dy=40,dz=80]
execute if score marcianos prueba matches 4 run say OK el abductor baja a sus cuatro marcianos
execute unless score marcianos prueba matches 4 run say FALLO el abductor baja a sus cuatro marcianos
scoreboard players get marcianos prueba
execute unless entity @e[tag=seis_platillo,nbt={Energia:0}] run say OK la estación carga el platillo
execute if entity @e[tag=seis_platillo,nbt={Energia:0}] run say FALLO la estación carga el platillo
execute if entity @e[tag=seis_cae,nbt={OnGround:1b}] run say OK el platillo llega al suelo
execute unless entity @e[tag=seis_cae,nbt={OnGround:1b}] run say FALLO el platillo llega al suelo
execute if data block -100 -60 100 {Energy:200000} run say OK sin núcleo el transmisor no gasta
execute unless data block -100 -60 100 {Energy:200000} run say FALLO sin núcleo el transmisor no gasta
damage @e[tag=seis_caza,limit=1] 200 generic
damage @e[tag=seis_abductor,limit=1] 200 generic
