execute in voltaje_cromo:ciudad if entity @a[distance=0..] run say OK el taxi lo lleva a la ciudad
execute in voltaje_cromo:ciudad unless entity @a[distance=0..] run say FALLO el taxi lo lleva a la ciudad
voltaje_cromo ciudad estado @a[limit=1]
execute store result score a prueba run execute if entity @a[nbt={RootVehicle:{}}]
execute if score a prueba matches 0 run say OK y lo deja en la calle
execute unless score a prueba matches 0 run say FALLO y lo deja en la calle
schedule function escena:e551 12s
