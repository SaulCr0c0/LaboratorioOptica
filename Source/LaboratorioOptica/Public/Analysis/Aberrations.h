// ==========================================================
// Analysis/Aberrations.h — Mapa de aberraciones sobre el plano focal
// Temas del temario: 3.1 (imágenes/tensor), 3.9 (generalización), 3.11 (verificaciones)
// HU: HU-6 | Sprint: 4 | Tareas: T4.2
// ==========================================================
#pragma once

#include "CoreMinimal.h"

/**
 * Aberraciones ópticas cuantificadas sobre el plano focal.
 * Se comparan los modos "paraxial ideal" vs. "real" (riesgo de la propuesta:
 * la diferencia entre el modelo ideal y la óptica real se mitiga con estos modos).
 */
struct FMapaAberraciones
{
	/** Dispersión de Cauchy: n(λ) = A + B/λ² para modelar aberración cromática. */
	struct FDispersionsCauchy
	{
		double A = 1.4580;
		double B = 4200.0;  // nm²

		/** Índice de refracción para una longitud de onda (nm). */
		double IndicePara(double LongitudOndaNm) const;
	};

	/** Aberración esférica: desenfoque de rayos marginales respecto a los paraxiales (mm). */
	double AberracionEsférica = 0.0;

	/** Aberración cromática: separación de focos para λ roja/verde/azul (mm). */
	double AberracionCromatica = 0.0;

	/** Coma: asimetría del spot para puntos fuera del eje (mm). */
	double Coma = 0.0;

	/** Radio del círculo de confusión mínimo (spot diagram) en el plano focal (mm). */
	double RadioSpot = 0.0;

	/**
	 * Genera el mapa de falso color sobre el sensor: a cada píxel se le asigna
	 * color según la densidad de impactos de rayos (spot diagram acumulado).
	 */
	// TODO(S4/T4.2): void GenerarMapaFalsoColor(const struct FSensorTensor& Sensor, TArray<FColor>& ImagenSalida) const;

	/** Calcula las tres aberraciones trazando haces por zonas y por campo. */
	// TODO(S4/T4.2): void Calcular(const struct FTracingEngine& Motor, const struct FElementoOptico& Fuente);
};
