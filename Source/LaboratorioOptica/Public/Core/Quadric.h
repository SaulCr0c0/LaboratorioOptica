// ==========================================================
// Core/Quadric.h — Cuádricas y matrices 4×4 en coordenadas homogéneas
// Temas del temario: 3.5 (homogéneas), 3.6 (afines), 3.11 (intersecciones)
// HU: HU-1 | Sprint: 1 | Tareas: T1.2, T1.3
// ==========================================================
#pragma once

#include "CoreMinimal.h"

/**
 * Superficie cuádrica general en coordenadas homogéneas:
 *   Pᵀ Q P = 0, con P = (X, Y, Z, W)ᵀ y Q matriz simétrica 4×4.
 * Casos particulares:
 *   - Esfera (centro C, radio r): Q = diag(1,1,1,-1) con traslación homogénea
 *   - Plano: degeneración de rango 1-3
 *   - Cilindros, conos, paraboloides: formas generales de Q
 * La intersección con un rayo P(t) = O + t D produce una ecuación de 2.º grado:
 *   a t² + b t + c = 0,  a = DᵀQD,  b = 2 OᵀQD,  c = OᵀQO.
 */
struct FQuadrica
{
	/** Matriz simétrica 4×4 de la cuádrica, en precisión doble. */
	double Q[4][4] = {
		{ 1.0, 0.0, 0.0, 0.0 },
		{ 0.0, 1.0, 0.0, 0.0 },
		{ 0.0, 0.0, 1.0, 0.0 },
		{ 0.0, 0.0, 0.0, -1.0 }
	};

	/** Evalúa la forma cuadrática Pᵀ Q P para un punto homogéneo. */
	double Evaluar(const FVector4d& P) const;

	/** Coeficientes (a, b, c) de la intersección rayo-cuádrica (ec. de 2.º grado). */
	void CoeficientesInterseccion(const FVector3d& Origen, const FVector3d& Direccion, double& a, double& b, double& c) const;

	/** Normal de la superficie en un punto: gradiente ∇(PᵀQP) = 2 Q P. */
	FVector3d NormalEn(const FVector3d& PuntoCartesiano) const;

	/** Transformación homogénea 4×4 (traslación ∘ rotación) aplicada a la cuádrica: Q' = M⁻ᵀ Q M⁻¹. */
	FQuadrica Transformar(const double M[4][4]) const;

	// ---------- Constructores de casos particulares ----------

	/** Esfera de centro C y radio r. */
	static FQuadrica Esfera(const FVector3d& Centro, double Radio);

	/** Plano que pasa por Punto con normal Normal. */
	static FQuadrica Plano(const FVector3d& Punto, const FVector3d& Normal);
};
