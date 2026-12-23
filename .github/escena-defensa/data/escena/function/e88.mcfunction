execute if entity @e[tag=orb,nbt={Health:1000f},x=50,y=-60,z=-152,distance=..2] run say FALLO las armas hieren
execute unless entity @e[tag=orb,nbt={Health:1000f},x=50,y=-60,z=-152,distance=..2] run say OK las armas hieren
clear @a
item replace entity @a armor.head with voltaje_defensa:camuflaje_capucha
item replace entity @a armor.chest with voltaje_defensa:camuflaje_chaqueta[voltaje:energia=100000]
item replace entity @a armor.legs with voltaje_defensa:camuflaje_pantalones
item replace entity @a armor.feet with voltaje_defensa:camuflaje_botas
item replace entity @a weapon.mainhand with voltaje_defensa:fusil
say ESCENA 88
schedule function escena:e89 13s
