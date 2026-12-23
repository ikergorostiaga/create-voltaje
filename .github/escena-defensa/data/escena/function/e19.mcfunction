gamemode survival @a
item replace entity @a hotbar.0 with voltaje_defensa:torreta_francotiradora
item replace entity @a hotbar.1 with voltaje_defensa:torreta_sonica
item replace entity @a hotbar.2 with voltaje_defensa:torreta_reparadora
item replace entity @a hotbar.3 with voltaje_defensa:torreta_tripulada
item replace entity @a hotbar.4 with voltaje_defensa:canon_pesado
item replace entity @a hotbar.5 with voltaje_defensa:mando_orbital
item replace entity @a hotbar.6 with voltaje_defensa:poste_energia
item replace entity @a hotbar.7 with voltaje_defensa:porton_blindado
item replace entity @a hotbar.8 with voltaje_defensa:pinchos_electricos
item replace entity @a inventory.0 with voltaje_defensa:hangar_dron
item replace entity @a inventory.1 with voltaje_defensa:senuelo
item replace entity @a inventory.2 with voltaje_defensa:escudero_spawn_egg
tp @a 4 -60 5.5 180 20
# que la oleada empiece sola al hacerse de noche
data merge block 15 -60 0 {Automatica:1b}
gamerule doDaylightCycle true
time set 12960
say ESCENA 19
effect give @a resistance infinite 5 true
schedule function escena:e19b 9s
# Ponder necesita el inventario de supervivencia un buen rato
schedule function escena:e20 150s
