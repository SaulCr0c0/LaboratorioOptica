// ==========================================================
// Analysis/Measurements.h — Mediciones ópticas automáticas
// Temas del temario: 3.1 (álgebra), 3.2 (coordenadas), 3.7 (proyecciones)
// HU: HU-4 | Sprint: 3 | Tareas: T3.2
// ==========================================================
#pragma once

#include "CoreMinimal.h"

/**
 * Mediciones ópticas calculadas automáticamente para el sistema trazado.
 * Se calculan por dos vías que deben coincidir (verificación cruzada):
 *   1. Análisis paraxial con matrices ABCD (Optics/OpticalMatrix.h)
 *   2. Resultado medido sobre los rayos realmente trazados (trazado geométrico)
 */
struct FMedicionesOpticas
{
	/** Distancia de la imagen respecto al último elemento (mm). Positiva si es real. */
	double DistanciaImagen = 0.0;

	/** Distancia de la imagen al eje óptico (mm). */
	double AlturaImagen = 0.0;

	/** Aumento lateral m = altura imagen / altura objeto. */
	double AumentoLateral = 0.0;

	/** Distancia focal efectiva del sistema compuesto (mm). */
	double DistanciaFocalEfectiva = 0.0;

	/** true si la imagen es real (se forma sobre el sensor); false si es virtual. */
	bool bImagenReal = true;

	/** Valor paraxial (teórico) de cada medición, para comparar con el modo real. */
	double DistanciaImagenParaxial = 0.0;
	double AumentoLateralParaxial = 0.0;

	/** Diferencia relativa entre modo paraxial y real (indicador de aberración global). */
	double ErrorRelativo() const;

	/** Serializa las mediciones a JSON (exportación del entregable). */
	// TODO(S4/T4.3): FString AJson() const;
};
