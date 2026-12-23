gamemode survival @a
item replace entity @a hotbar.0 with voltaje_defensa:nucleo_base
item replace entity @a hotbar.1 with voltaje_defensa:torreta_ametralladora
item replace entity @a hotbar.2 with voltaje_defensa:torreta_lanzallamas
item replace entity @a hotbar.3 with voltaje_defensa:torreta_mortero
item replace entity @a hotbar.4 with voltaje_defensa:torreta_criogenica
item replace entity @a hotbar.5 with voltaje_defensa:torreta_antiaerea
item replace entity @a hotbar.6 with voltaje_defensa:muro_blindado
item replace entity @a hotbar.7 with voltaje_defensa:alambrada_electrica
item replace entity @a hotbar.8 with voltaje_defensa:mina_explosiva
item replace entity @a inventory.0 with voltaje_defensa:radar_base
item replace entity @a inventory.1 with voltaje_defensa:centro_mando
item replace entity @a inventory.2 with voltaje_defensa:fabrica_municion
tp @a 4 -60 5.5 180 20
# que la oleada empiece sola al hacerse de noche
data merge block 15 -60 0 {Automatica:1b}
gamerule doDaylightCycle true
time set 12960
say ESCENA 19
schedule function escena:e20 9s
