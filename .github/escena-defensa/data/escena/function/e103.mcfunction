execute if block -18 -60 -177 voltaje_defensa:nucleo_enemigo{Estado:1} run say OK la base da la alarma
execute unless block -18 -60 -177 voltaje_defensa:nucleo_enemigo{Estado:1} run say FALLO la base da la alarma
kill @e[type=voltaje_defensa:soldado_asalto]
kill @e[type=voltaje_defensa:comandante]
kill @e[type=item]
gamemode creative @a
tp @a -17.5 -60 -179.5 0 25
say ESCENA 103
schedule function escena:e104 14s
