// ==========================================================
// Optics/OpticalMatrix.h — Matrices de transferencia de rayos (ABCD)
// Temas del temario: 3.1 (álgebra lineal), 3.2 (sistemas de coordenadas), 3.7 (proyecciones)
// HU: HU-4 | Sprint: 3 | Tareas: T3.2, T3.3
// ==========================================================
#pragma once

#include "CoreMinimal.h"

/**
 * Matriz de transferencia de rayos 2×2 (ABCD) para el análisis paraxial.
 * Relaciona (altura respecto al eje óptico, ángulo) antes y después de cada elemento:
 *   [ y'  ]   [ A  B ] [ y  ]
 *   [ θ'  ] = [ C  D ] [ θ  ]
 * Casos fundamentales:
 *   - Traslación de distancia d:        [1 d; 0 1]
 *   - Refracción en superficie plana:   [1 0; 0 n1/n2]
 *   - Lente delgada de foco f:          [1 0; -1/f 1]
 *   - Espejo esférico de radio R:       [1 0; -2/R 1]
 * La composición de la cadena completa permite calcular distancia de imagen,
 * aumento lateral y distancia focal efectiva del sistema.
 */
struct FMatrizABCD
{
	double A = 1.0, B = 0.0;
	double C = 0.0, D = 1.0;

	/** Matriz identidad (sistema sin elementos). */
	static FMatrizABCD Identidad();

	/** Composición de sistemas: M_total = M2 · M1 (el rayo pasa primero por M1). */
	FMatrizABCD Componer(const FMatrizABCD& Siguiente) const;

	/** Aplica la matriz a un rayo (y, θ) devolviendo (y', θ'). */
	void Aplicar(double y, double Theta, double& ySalida, double& ThetaSalida) const;

	// ---------- Bloques fundamentales ----------

	static FMatrizABCD Traslacion(double Distancia);
	static FMatrizABCD LenteDelgada(double DistanciaFocal);
	static FMatrizABCD SuperficieRefractante(double RadioCurvatura, double n1, double n2);
	static FMatrizABCD EspejoEsferico(double RadioCurvatura);

	// ---------- Mediciones derivadas (HU-4) ----------

	/** Distancia de imagen para una distancia de objeto dada (mm). Devuelve false si es haz colimado. */
	bool DistanciaImagen(double DistanciaObjeto, double& DistanciaImagen) const;

	/** Aumento lateral m = -s'/s (verificación: M_objetivo × M_ocular en el microscopio). */
	double AumentoLateral(double DistanciaObjeto) const;

	/** Distancia focal efectiva del sistema compuesto: f = -1/C. */
	double DistanciaFocalEfectiva() const;

	/** ¿La imagen es real (s' > 0) o virtual (s' < 0)? */
	bool EsImagenReal(double DistanciaObjeto) const;
};
