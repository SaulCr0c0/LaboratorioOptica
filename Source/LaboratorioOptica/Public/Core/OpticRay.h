// ==========================================================
// Core/OpticRay.h — Rayos y coordenadas homogéneas
// Temas del temario: 3.3 (vectores), 3.5 (coordenadas homogéneas)
// HU: HU-1 | Sprint: 1 | Tareas: T1.2
// ==========================================================
#pragma once

#include "CoreMinimal.h"

/**
 * Punto en coordenadas homogéneas (X, Y, Z, W).
 *   W = 1  -> punto finito: posición cartesiana (X/W, Y/W, Z/W)
 *   W = 0  -> punto en el infinito: dirección de un haz de rayos paralelos
 * Permite representar de forma uniforme puntos finitos, puntos del infinito
 * y aplicar transformaciones proyectivas mediante matrices 4×4.
 */
struct FHomogPoint
{
	double X = 0.0;
	double Y = 0.0;
	double Z = 0.0;
	double W = 1.0;

	/** true si W == 0 (punto en el infinito: haz paralelo). */
	bool EsPuntoEnElInfinito() const;

	/** Convierte a posición cartesiana (divide entre W). */
	FVector3d ACartesiano() const;

	/** Construye un punto homogéneo desde una posición cartesiana (W = 1). */
	static FHomogPoint DesdeCartesiano(const FVector3d& Punto);
};

/**
 * Rayo óptico: par (origen, dirección) con parámetros físicos del trazado.
 * La dirección se mantiene normalizada; el recorrido es P(t) = Origen + t * Direccion,
 * con t > 0 por delante del rayo.
 */
struct FRayOptico
{
	/** Origen en coordenadas homogéneas (permite haces paralelos: W = 0). */
	FHomogPoint Origen;

	/** Dirección unitaria del rayo. */
	FVector3d Direccion = FVector3d(1.0, 0.0, 0.0);

	/** Intensidad relativa del rayo (para la acumulación en el sensor). */
	double Intensidad = 1.0;

	/** Longitud de onda en nanómetros (550 nm = verde). Permite modelar dispersión cromática. */
	double LongitudOndaNm = 550.0;

	/** Número de encuentros (reflexiones/refracciones) acumulados. */
	int32 Rebotes = 0;

	/** false si el rayo fue recortado por un diafragma, culling o ángulo crítico. */
	bool bVivo = true;

	/** Punto del rayo en el parámetro t: P(t) = Origen + t * Direccion. */
	FVector3d PuntoEn(double t) const;
};
