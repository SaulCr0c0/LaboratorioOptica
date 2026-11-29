// ==========================================================
// Optics/TracingEngine.h — Motor de trazado de rayos
// Temas del temario: 3.3 (vectores), 3.7 (proyecciones), 3.11 (verificaciones)
// HU: HU-1 | Sprint: 1 | Tareas: T1.4
// ==========================================================
#pragma once

#include "CoreMinimal.h"
#include "Core/OpticRay.h"
#include "Optics/OpticalElements.h"

/** Configuración del trazado (controla costo computacional y estabilidad numérica). */
struct FConfigTrazado
{
	/** Máximo de encuentros (refracciones/reflexiones) por rayo. */
	int32 MaxRebotes = 16;

	/** Umbral t mínimo para considerar válida una intersección (evita auto-impacto). */
	double EpsilonDistancia = 1.0e-6;

	/** Ángulo límite (rad) bajo el cual la incidencia tangencial se trata como RIT. */
	double EpsilonTangencial = 1.0e-6;

	/** Modo de trabajo: modelo paraxial ideal óptico vs. óptica real con aberraciones. */
	bool bModoParaxialIdeal = true;

	/** Límite de rayos vivos simultáneos por haz (control de costo: miles de rayos/frame). */
	int32 MaxRayosPorHaz = 256;
};

/**
 * Motor de trazado de rayos geométrico.
 * Para cada rayo emitido por la fuente:
 *   1. Calcula la intersección exacta con cada superficie (ec. de 2.º grado)
 *   2. Aplica reflexión especular ó ley de Snell vectorial en el punto de impacto
 *   3. Detecta reflexión interna total al superar el ángulo crítico
 *   4. Recorta el rayo contra diafragmas (punto-en-círculo) y por culling
 *   5. Acumula la intensidad que llega al sensor (ver Analysis/SensorTensor.h)
 *
 * NOTA ARQUITECTURA: toda la matemática pesada vive aquí en C++; Blueprints solo
 * invoca estas funciones y se encarga de la interacción del usuario.
 */
class FTracingEngine
{
public:
	FConfigTrazado Config;

	/**
	 * Traza un haz de rayos contra el banco óptico.
	 * @param Fuente   elemento emisor (posición, orientación y tipo de haz)
	 * @param Sistema  elementos del banco óptico
	 * @param Salida   rayos resultantes (tramos vivos para visualización)
	 */
	void TrazarHaz(const FElementoOptico& Fuente, const TArray<FElementoOptico>& Sistema, TArray<FRayOptico>& Salida) const;

	/**
	 * Traza un rayo individual hasta que muere o alcanza el máximo de rebotes.
	 * @param Segmentos tramos del rayo para dibujar el diagrama (visualización)
	 */
	void TrazarRayo(const FRayOptico& RayoInicial, const TArray<FElementoOptico>& Sistema, TArray<FRayOptico>& Segmentos) const;

	/** Reflexión especular sobre un espejo (actualiza dirección e intensidad). */
	void AplicarReflexion(FRayOptico& Rayo, const FVector3d& Normal) const;

	/** Refracción según la ley de Snell vectorial; si hay RIT aplica reflexión interna. */
	void AplicarRefraccion(FRayOptico& Rayo, const FVector3d& Normal, double n1, double n2) const;

	/** Recorta rayos contra diafragmas (punto-en-círculo). Marca bVivo = false si no atraviesa. */
	void RecortarPorDiafragma(FRayOptico& Rayo, const FElementoOptico& Diafragma) const;

	/** Culling temprano: descarta rayos que nunca contribuirán al sensor. */
	bool EsContribuyente(const FRayOptico& Rayo, const TArray<FElementoOptico>& Sistema) const;
};
