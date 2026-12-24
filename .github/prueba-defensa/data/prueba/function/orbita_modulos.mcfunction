execute in voltaje_espacio:orbita if entity @e[tag=flota,x=-1,y=128,z=2,dx=2,dy=1,dz=2] run say OK en la estación las cosas flotan
execute in voltaje_espacio:orbita unless entity @e[tag=flota,x=-1,y=128,z=2,dx=2,dy=1,dz=2] run say FALLO en la estación las cosas flotan
execute in voltaje_espacio:orbita if block 4 128 1 voltaje_espacio:compuerta_esclusa[axis=z] run say OK se despliega el invernadero
execute in voltaje_espacio:orbita unless block 4 128 1 voltaje_espacio:compuerta_esclusa[axis=z] run say FALLO se despliega el invernadero
execute in voltaje_espacio:orbita if block 3 128 1 air run say OK y se abre el paso
execute in voltaje_espacio:orbita unless block 3 128 1 air run say FALLO y se abre el paso
execute in voltaje_espacio:orbita if block 7 127 3 voltaje_espacio:huerto_espacial[activa=true] run say OK a sus huertos les llega la corriente
execute in voltaje_espacio:orbita unless block 7 127 3 voltaje_espacio:huerto_espacial[activa=true] run say FALLO a sus huertos les llega la corriente
execute in voltaje_espacio:orbita if block 3 125 1 voltaje:cable_oro[east=true] run say OK el cable del módulo se une al del núcleo
execute in voltaje_espacio:orbita unless block 3 125 1 voltaje:cable_oro[east=true] run say FALLO el cable del módulo se une al del núcleo
execute in voltaje_espacio:orbita if data block 4 127 1 {Modo:3} run say OK su puerta es de las de interior
execute in voltaje_espacio:orbita unless data block 4 127 1 {Modo:3} run say FALLO su puerta es de las de interior
execute in voltaje_espacio:orbita if block 0 128 14 voltaje_espacio:puerto_acoplamiento[facing=south] run say OK el nudo lleva otro puerto al fondo
execute in voltaje_espacio:orbita unless block 0 128 14 voltaje_espacio:puerto_acoplamiento[facing=south] run say FALLO el nudo lleva otro puerto al fondo
execute in voltaje_espacio:orbita if block 3 128 11 voltaje_espacio:puerto_acoplamiento[facing=east] run say OK y a los lados
execute in voltaje_espacio:orbita unless block 3 128 11 voltaje_espacio:puerto_acoplamiento[facing=east] run say FALLO y a los lados
execute in voltaje_espacio:orbita if block -13 126 1 voltaje:plataforma_lanzamiento[formado=true] run say OK el módulo de atraque trae su plataforma
execute in voltaje_espacio:orbita unless block -13 126 1 voltaje:plataforma_lanzamiento[formado=true] run say FALLO el módulo de atraque trae su plataforma
execute in voltaje_espacio:orbita if data block 2 126 5 {Cerrada:1b} run say OK con los módulos puestos sigue sin escaparse el aire
execute in voltaje_espacio:orbita unless data block 2 126 5 {Cerrada:1b} run say FALLO con los módulos puestos sigue sin escaparse el aire
execute in voltaje_espacio:orbita store result score #q prueba run data get block 2 126 5 Volumen
execute if score #q prueba matches 300.. run say OK y el aire llega también a los módulos
execute unless score #q prueba matches 300.. run say FALLO y el aire llega también a los módulos
execute in voltaje_espacio:orbita run setblock 0 128 13 dispenser[facing=south]{Items:[{Slot:0,id:"voltaje_espacio:modulo_solar",count:1}]}
execute in voltaje_espacio:orbita run setblock 0 128 12 redstone_block
execute in voltaje_espacio:orbita run setblock 2 128 11 dispenser[facing=east]{Items:[{Slot:0,id:"voltaje_espacio:modulo_vivienda",count:1}]}
execute in voltaje_espacio:orbita run setblock 1 128 11 redstone_block
execute in voltaje_espacio:orbita run setblock -2 128 11 dispenser[facing=west]{Items:[{Slot:0,id:"voltaje_espacio:modulo_cupula",count:1}]}
execute in voltaje_espacio:orbita run setblock -1 128 11 redstone_block
schedule function prueba:orbita_fin 6s
