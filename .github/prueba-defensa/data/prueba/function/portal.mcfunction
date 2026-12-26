# --- Voltaje: Espacio 0.7: el portal estelar, de la Tierra a la Luna
execute in voltaje_espacio:luna run fill -48 229 -48 -32 229 -32 voltaje_espacio:panel_base
execute in voltaje_espacio:luna run fill -48 230 -48 -32 238 -32 air
execute in overworld run setblock 555 -60 555 voltaje_espacio:portal_estelar[facing=south]
execute in voltaje_espacio:luna run setblock -40 230 -40 voltaje_espacio:portal_estelar[facing=east]
execute in overworld if block 555 -54 555 voltaje_espacio:pieza_gigante if block 552 -57 555 voltaje_espacio:pieza_gigante if block 555 -57 555 air if block 554 -60 556 voltaje_espacio:pieza_gigante[media=true] run say OK el portal se monta entero
execute in overworld unless block 555 -54 555 voltaje_espacio:pieza_gigante run say FALLO el portal se monta entero
execute in overworld unless block 555 -57 555 air run say FALLO el portal se monta entero
execute in overworld run data merge block 555 -60 555 {Energia:8000000}
schedule function prueba:portal_abre 5s
