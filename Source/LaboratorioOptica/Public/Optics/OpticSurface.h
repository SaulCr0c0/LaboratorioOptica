// ==========================================================
// Optics/OpticSurface.h — Superficies ópticas (esfera, plano, cuádrica)
// Temas del temario: 3.5 (homogéneas), 3.11 (intersecciones rayo-superficie)
// HU: HU-1 | Sprint: 1 | Tareas: T1.3
// ==========================================================
#pragma once

#include "CoreMinimal.h"
#include "Core/Quadric.h"
#include "Core/OpticRay.h"

/** Tipo de superficie óptica soportada por el motor de trazado. */
enum class ETipoSuperficie : uint8
{
	Esfera,   ///< Superficie esférica (lentes y espejos cóncavos/convexos)
	Plano,    ///< Superficie plana (diafragmas, plano focal, espejos planos)
	Cuadrica  ///< Cuádrica general (asféricas, deformables, conos, cilindros)
};

/**
 * Superficie óptica geométrica con la que colisionan los rayos.
 * Cada superficie es la frontera entre dos medios con índices de refracción
 * distintos (n_interno hacia el lado convexo, n_externo fuera).
 */
struct FSuperficieOptica
{
	ETipoSuperficie Tipo = ETipoSuperficie::Esfera;

	/** Representación unificada como cuádrica en coordenadas homogéneas. */
	FQuadrica Geometria;

	/** Índice de refracción del medio interior (n2 al refractar hacia dentro). */
	double IndiceInterno = 1.5;

	/** Índice de refracción del medio exterior (n1 al incidir desde fuera). */
	double IndiceExterno = 1.0;

	/** Radio de apertura útil de la superficie (para clipping). */
	double RadioApertura = 10.0;

	/**
	 * Intersección rayo-superficie: resuelve a t² + b t + c = 0 y devuelve
	 * la raíz positiva más pequeña (t > EPSILON).
	 * @return true si el rayo golpea la superficie dentro de su apertura.
	 */
	bool Intersectar(const FRayOptico& Rayo, double& t) const;

	/** Normal unitaria de la superficie en un punto de impacto (orientada hacia el rayo incidente). */
	FVector3d NormalEn(const FVector3d& PuntoImpacto, const FVector3d& DireccionIncidente) const;

	/** Verificación punto-en-círculo: ¿pertenece el impacto a la apertura útil? */
	bool PuntoEnApertura(const FVector3d& PuntoImpacto) const;
};
