// ==========================================================
// UI/RayDiagramWidget.h — Diagrama de rayos 2D (window-viewport)
// Temas del temario: 3.10 (window-viewport), 3.7 (proyecciones)
// HU: HU-3 | Sprint: 2 | Tareas: T2.4
// ==========================================================
#pragma once

#include "CoreMinimal.h"
#include "Core/OpticMath.h"

/**
 * Lógica de dibujo del diagrama de rayos 2D (eje óptico + rayos marginales/principales).
 * Separa la lógica de dibujo (aquí, testeable en C++) del widget visual.
 *
 * NOTA ARQUITECTURA: en el Sprint 2 se crea el widget real:
 *   - Clase C++ URayDiagramWidget (UMG) que sobreescribe OnPaint con
 *     FSlateDrawElement::MakeLines para dibujar los segmentos de rayos.
 *   - La transformación window-viewport (OpticaMath::FWindowViewport) escala
 *     el banco óptico completo (centímetros/mm) a los píxeles del viewport,
 *     y permite zoom sincronizado con la vista 3D (tema 3.10).
 */
struct FDiagramaRayos2D
{
	/** Transformación window-viewport activa (mundo mm -> píxeles). */
	OpticaMath::FWindowViewport Transformacion;

	/** Grosor del eje óptico en píxeles. */
	double GrosorEje = 2.0;

	/** Dibuja el eje óptico y las marcas de posición de los elementos. */
	void DibujarEjeOptico(TArray<FVector2d>& SegmentosSalida) const;

	/**
	 * Convierte los segmentos de rayos trazados (3D, mm) a líneas 2D del diagrama,
	 * proyectando sobre el plano del eje óptico (plano XZ del banco).
	 */
	void ProyectarRayos(const TArray<struct FRayOptico>& Segmentos, TArray<FVector2d>& LineasSalida) const;

	/**
	 * Dibuja los rayos principales y marginales de la fuente seleccionada
	 * (rayos de referencia del análisis óptico: borde de apertura y punto del eje).
	 */
	void DibujarRayosPrincipalesYMarginales(const TArray<struct FRayOptico>& Rayos, TArray<FVector2d>& LineasSalida) const;
};
