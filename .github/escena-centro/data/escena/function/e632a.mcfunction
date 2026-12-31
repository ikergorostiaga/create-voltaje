say ESCENA 632
execute as @a run voltaje_planeta centro suelo
gamemode creative @a
item replace entity @a hotbar.0 with voltaje_planeta:flor_farol
schedule function escena:e632b 1s
schedule function escena:e633 14s
