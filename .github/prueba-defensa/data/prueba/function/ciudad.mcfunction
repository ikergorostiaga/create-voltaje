# Voltaje: Cromo 0.4: la Ciudad de Neón
execute store result score cr prueba run voltaje_cromo ciudad plano
execute if score cr prueba matches 0 run say OK el plano de la ciudad tiene de todo y cerca
execute unless score cr prueba matches 0 run say FALLO el plano de la ciudad tiene de todo y cerca
execute store result score cr prueba run voltaje_cromo ciudad preparar
execute if score cr prueba matches 8.. run say OK hay manzanas de todas las clases que mirar
execute unless score cr prueba matches 8.. run say FALLO hay manzanas de todas las clases que mirar
schedule function prueba:ciudad_mirar 20s
