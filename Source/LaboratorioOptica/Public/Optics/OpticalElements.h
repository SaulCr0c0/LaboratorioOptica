// ==========================================================
// Optics/OpticalElements.h — Elementos del banco óptico virtual
// Temas del temario: 3.4 (transformaciones), 3.6 (afines), 3.11 (diafragmas)
// HU: HU-2 | Sprint: 2 | Tareas: T2.1, T2.3
// ==========================================================
#pragma once

#include "CoreMinimal.h"
#include "Optics/OpticSurface.h"

/** Tipo de elemento que el usuario puede colocar sobre el banco óptico. */
enum class ETipoElemento : uint8
{
	Lente,     ///< Par de superficies esféricas separadas por un grosor (índice n)
	Espello,   ///< Superficie reflectante (reflexión especular)
	Diafragma, ///< Disco con orificio circular central (recorte punto-en-círculo)
	Fuente     ///< Emisor de haces (puntuales, paralelos, marginales y principales)
};

/**
 * Descriptor de un elemento óptico sobre el banco.
 * Posicionamiento mediante transformación afín (traslación + rotación por cuaternio),
 * de modo que se puedan crear sistemas deliberadamente desalineados (coma, astigmatismo).
 *
 * NOTA ARQUITECTURA: en el Sprint 2 este descriptor se envuelve en un Actor de Unreal
 * (ALensActor, AMirrorActor, AApertureActor, ALightSourceActor) con gizmos de edición.
 */
struct FElementoOptico
{
	ETipoElemento Tipo = ETipoElemento::Lente;

	/** Posición en el banco óptico (mm). El eje óptico del banco es +X. */
	FVector3d Posicion = FVector3d::ZeroVector;

	/** Orientación del elemento (cuaternio, tema 3.8). */
	FQuat4d Orientacion = FQuat4d::Identity;

	/** Lente: superficies delantera y trasera. Espejo/diafragma: superficie única. */
	FSuperficieOptica SuperficieDelantera;
	FSuperficieOptica SuperficieTrasera;

	/** Lente: grosor entre vértices (mm). */
	double Grosor = 4.0;

	/** Lente: distancia focal nominal (mm). Par espejo/fuente: distancia del objeto (mm). */
	double DistanciaFocal = 100.0;

	/** Diafragma: radio del orificio central (mm). */
	double RadioOrificio = 5.0;

	/** Diafragma: radio exterior del disco (mm). */
	double RadioExterior = 15.0;

	/** Fuente: número de rayos del haz (por ejemplo 16 marginales + 1 principal). */
	int32 NumRayos = 17;

	// ---------- Verificaciones geométricas (tema 3.11) ----------

	/** Punto-en-círculo para diafragmas: ¿atraviesa el rayo el orificio? */
	bool RayoAtraviesaOrificio(const FVector3d& PuntoImpacto) const;

	/** Clipping de rayos fuera del frustum del sensor o de la apertura del elemento. */
	bool RayoContribuye(const FRayOptico& Rayo) const;
};
