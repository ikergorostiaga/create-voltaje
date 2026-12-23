execute if entity @e[tag=protegido,nbt={Health:20.0f}] unless entity @e[tag=escudero,nbt={Escudo:80.0f}] run say OK la burbuja del Escudero para las balas
execute unless entity @e[tag=protegido,nbt={Health:20.0f}] run say FALLO la burbuja del Escudero para las balas (al zombi)
execute if entity @e[tag=escudero,nbt={Escudo:80.0f}] run say FALLO la burbuja del Escudero para las balas (no se gasta)
execute if entity @e[tag=sonica,x=6,y=-64,z=-120,dx=40,dy=20,dz=40] run say OK la sónica empuja
execute unless entity @e[tag=sonica,x=6,y=-64,z=-120,dx=40,dy=20,dz=40] run say FALLO la sónica empuja
execute if block 60 -60 -100 voltaje_defensa:campo_energia[axis=x,tope=0] if block 59 -59 -100 voltaje_defensa:campo_energia[tope=1] run say OK sale el campo entre los postes
execute unless block 60 -60 -100 voltaje_defensa:campo_energia[axis=x,tope=0] run say FALLO sale el campo entre los postes
execute if block 91 -59 -100 voltaje_defensa:porton_blindado[pieza=15,fase=cerrado] run say OK el portón se une
execute unless block 91 -59 -100 voltaje_defensa:porton_blindado[pieza=15,fase=cerrado] run say FALLO el portón se une
setblock 89 -60 -100 redstone_block
setblock 99 -60 -100 voltaje_defensa:porton_blindado
fill 98 -59 -100 99 -58 -100 voltaje_defensa:porton_blindado
summon zombie 0 -60 -50 {Tags:["pinchos"]}
