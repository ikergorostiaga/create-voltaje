voltaje_cromo ritmo 20
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
gamemode creative @a
gamemode survival @a
item replace entity @a hotbar.0 with voltaje_cromo:moto_neon[voltaje:energia=180000]
item replace entity @a hotbar.1 with voltaje_cromo:pistola_inteligente[voltaje:energia=45000]
item replace entity @a hotbar.2 with voltaje_cromo:katana_neon
item replace entity @a hotbar.3 with voltaje_cromo:contacto
item replace entity @a hotbar.4 with voltaje_cromo:contrato
tp @a 0.5 -60 0.5 0 0
say ESCENA 460
schedule function escena:e461 14s
