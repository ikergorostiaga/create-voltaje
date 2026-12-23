execute if block -79 -59 60 voltaje_defensa:silo_misiles[formado=true] if block -80 -60 60 voltaje_defensa:carcasa_silo[parte=0] run say OK el silo se monta
execute unless block -79 -59 60 voltaje_defensa:silo_misiles[formado=true] run say FALLO el silo se monta
execute unless block -80 -60 60 voltaje_defensa:carcasa_silo[parte=0] run say FALLO la carcasa del silo se une
setblock -79 -59 59 redstone_block
