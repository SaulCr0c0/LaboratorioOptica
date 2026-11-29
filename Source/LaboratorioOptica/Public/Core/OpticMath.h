// ==========================================================
// Core/OpticMath.h — Operaciones vectoriales y orientación 3D
// Temas del temario: 3.3 (vectores), 3.8 (cuaternios)
// HU: HU-1, HU-5 | Sprint: 1 | Tareas: T1.4, T1.6, T3.4
// ==========================================================
#pragma once

#include "CoreMinimal.h"

/**
 * Operaciones matemáticas del trazado de rayos.
 * Todas las funciones reciben vectores unitarios salvo que se indique lo contrario.
 */
namespace OpticaMath
{
	// ---------- Reflexión especular (tema 3.3) ----------

	/** Reflexión especular: R = I - 2 (I · N) N, con I incidente unitario y N normal unitaria. */
	FVector3d Reflejar(const FVector3d& Incidente, const FVector3d& Normal);

	// ---------- Refracción — ley de Snell vectorial (tema 3.3) ----------

	/**
	 * Ley de Snell vectorial: η = n1/n2,
	 * T = η (I - N (I · N)) - N sqrt(1 - η² (1 - (I · N)²)).
	 * Devuelve false si la raíz es negativa: reflexión interna total (RIT).
	 * @param n1 índice de refracción del medio incidente
	 * @param n2 índice de refracción del medio refractado
	 */
	bool Refractar(const FVector3d& Incidente, const FVector3d& Normal, double n1, double n2, FVector3d& Refractado);

	// ---------- Ángulo crítico y reflexión interna total (tema 3.11) ----------

	/** Ángulo crítico: θc = asin(n2/n1), definido solo si n1 > n2. Devuelve false si no existe. */
	bool AnguloCritico(double n1, double n2, double& ThetaCritico);

	/** true si el ángulo de incidencia supera el ángulo crítico -> ocurre RIT. */
	bool SuperaAnguloCritico(double AnguloIncidencia, double n1, double n2);

	// ---------- Estabilidad numérica (riesgo: incidencias casi tangenciales) ----------

	/** Umbral angular ε por debajo del cual la refracción tangencial se trata como RIT. */
	constexpr double EpsilonTangencial = 1.0e-6;

	// ---------- Orientación 3D con cuaternios (tema 3.8, sin gimbal lock) ----------

	/**
	 * Cuaternio que rota el eje +X (eje óptico local) hacia la dirección indicada.
	 * Se usa para orientar elementos ópticos y para la órbita de la cámara.
	 */
	FQuat4d OrientarHacia(const FVector3d& DireccionObjetivo);

	/** Interpolación esférica (slerp) entre dos orientaciones de elementos ópticos. */
	FQuat4d InterpolarOrientaciones(const FQuat4d& A, const FQuat4d& B, double Alpha);

	// ---------- Window-viewport (tema 3.10) ----------

	/**
	 * Transformación window-viewport: mapea coordenadas del mundo (banco óptico, en mm)
	 * a coordenadas de pantalla (píxeles del viewport del diagrama 2D).
	 */
	struct FWindowViewport
	{
		/** Extensión de la ventana en el mundo (x mín/máx, y mín/máx) en mm. */
		double MundoMinX = 0.0, MundoMaxX = 100.0;
		double MundoMinY = -50.0, MundoMaxY = 50.0;

		/** Extensión del viewport en píxeles. */
		double PixelMinX = 0.0, PixelMaxX = 800.0;
		double PixelMinY = 0.0, PixelMaxY = 600.0;

		/** Mapea un punto del mundo a píxeles del viewport. */
		FVector2d MundoAPixel(const FVector2d& Mundo) const;

		/** Mapea un punto de píxeles de vuelta al mundo (para interacción del usuario). */
		FVector2d PixelAMundo(const FVector2d& Pixel) const;
	};
}
