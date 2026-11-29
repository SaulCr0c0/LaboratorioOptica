package edu.graficacion.optica.core;

/**
 * Matriz de transformación homogénea 4×4 (traslación ∘ rotación ∘ escalado).
 * Se aplica a puntos homogéneos y a cuádricas (Q' = M⁻ᵀ·Q·M⁻¹).
 *
 * <p>Temas: 3.4 (transformaciones lineales), 3.6 (afines) · HU-1 · Sprint 1 · Tarea T1.6</p>
 */
public class Matriz4x4 {

    public double[][] m = {
            {1.0, 0.0, 0.0, 0.0},
            {0.0, 1.0, 0.0, 0.0},
            {0.0, 0.0, 1.0, 0.0},
            {0.0, 0.0, 0.0, 1.0}
    };

    /** Producto de matrices (composición de transformaciones). */
    public Matriz4x4 componer(Matriz4x4 otra) {
        // TODO(S1/T1.6)
        throw new UnsupportedOperationException("TODO(S1/T1.6)");
    }

    /** Aplica la matriz a un punto homogéneo. */
    public PuntoHomogeneo aplicar(PuntoHomogeneo p) {
        // TODO(S1/T1.6)
        throw new UnsupportedOperationException("TODO(S1/T1.6)");
    }

    /** Traslación pura. */
    public static Matriz4x4 traslacion(double tx, double ty, double tz) {
        // TODO(S1/T1.6)
        throw new UnsupportedOperationException("TODO(S1/T1.6)");
    }

    /** Rotación dada por un cuaternio. */
    public static Matriz4x4 rotacion(Cuaternio q) {
        // TODO(S1/T1.6)
        throw new UnsupportedOperationException("TODO(S1/T1.6)");
    }
}
