// ==========================================================
// Analysis/SensorTensor.h — Sensor virtual H×W (tensor de radiancia)
// Temas del temario: 3.1 (tensores/imágenes), 3.7 (proyecciones)
// HU: HU-6 | Sprint: 4 | Tareas: T4.1
// ==========================================================
#pragma once

#include "CoreMinimal.h"
#include "Core/OpticRay.h"

/**
 * Sensor virtual representado como tensor/matriz de radiancia de H×W.
 * La imagen final se forma por acumulación algebraica: cada rayo que alcanza
 * el plano focal deposita intensidad mediante proyección perspectiva.
 *
 * Precisión doble para evitar pérdida de precisión en distancias al eje óptico
 * (riesgo identificado en la propuesta).
 */
struct FSensorTensor
{
	/** Dimensiones del sensor en píxeles (alto × ancho). */
	int32 Alto = 256;
	int32 Ancho = 256;

	/** Tamaño físico del sensor (mm) — relación con la escala del banco óptico (window-viewport, tema 3.10). */
	double AltoFisico = 10.0;
	double AnchoFisico = 10.0;

	/** Tensor de radiancia acumulada, indexado [fila * Ancho + columna], precisión doble. */
	TArray<double> Radiancia;

	/** Reinicia el tensor a cero (nueva exposición). */
	void Reiniciar();

	/**
	 * Acumula un rayo en el sensor mediante intersección rayo-plano focal
	 * y proyección perspectiva a coordenadas de píxel.
	 * @return true si el rayo impactó dentro del sensor.
	 */
	bool AcumularRayo(const FRayOptico& Rayo, const FVector3d& PlanoFocalPosicion, const FVector3d& PlanoFocalNormal);

	/** Intensidad normalizada [0, 1] en un píxel (para visualización). */
	double RadianciaNormalizada(int32 Fila, int32 Columna) const;

	/** Exporta el tensor a una textura dinámica (UTexture2D) para la vista del sensor. */
	// TODO(S4/T4.1): void ATextura(class UTexture2D*& TexturaSalida) const;
};
