package edu.graficacion.optica.ui;

import edu.graficacion.optica.core.Cuaternio;

/**
 * Vista 3D del banco óptico: órbita de la cámara mediante cuaternios (sin
 * gimbal lock) alrededor del sistema de elementos ópticos.
 * La órbita se compone como q = q_acimut ⊗ q_elevación sobre un offset fijo
 * (0, 0, −distancia): la orientación y la posición se rotan con el mismo
 * cuaternio, de modo que la cámara siempre encuadra el centro del banco.
 * La elevación se limita a ±{@link #elevacionMax} para no pasar por los polos.
 *
 * <p>Lógica pura sin JavaFX (testeable con JUnit): la aplicación solo traslada
 * {@link #matrizCamara()} al {@code Affine} de la cámara.</p>
 *
 * <p>Temas: 3.8 (orientación 3D) · HU-5 · Sprint 3 · Tarea T3.4</p>
 */
public class VistaBanco3D {

    /** Orientación actual de la cámara (cuaternio). */
    public Cuaternio orientacionCamara = new Cuaternio();

    /** Distancia de la cámara al centro del banco (mm). */
    public double distanciaCamara = 300.0;

    /** Centro de órbita del banco (mm) sobre el que gira la cámara. */
    public double[] centro = {0.0, 0.0, 0.0};

    /** Acimut y elevación acumulados (rad). La elevación se limita a ±elevacionMax. */
    public double acimut = 0.0;
    public double elevacion = 0.0;

    /** Límites de zoom (mm) y de elevación (rad) para evitar el paso por los polos. */
    public double distanciaMin = 20.0;
    public double distanciaMax = 5000.0;
    public double elevacionMax = Math.toRadians(89.0);

    /**
     * Órbita: aplica una rotación incremental (acimut, elevación) por cuaternios.
     * Acimut gira alrededor del eje +Y del mundo; elevación, sobre el eje local
     * de la cámara. Sin gimbal lock: la rotación se compone con cuaternios y la
     * elevación queda acotada antes de alcanzar los polos.
     */
    public void orbitar(double deltaAcimut, double deltaElevacion) {
        acimut += deltaAcimut;
        elevacion = Math.max(-elevacionMax, Math.min(elevacionMax, elevacion + deltaElevacion));
        orientacionCamara = Cuaternio.rotacionEje(new double[]{0.0, 1.0, 0.0}, acimut)
                .multiplicar(Cuaternio.rotacionEje(new double[]{1.0, 0.0, 0.0}, elevacion))
                .normalizado();
    }

    /** Zoom de la cámara (acercar/alejar sin perder la orientación), acotado a [min, max]. */
    public void hacerZoom(double factor) {
        distanciaCamara = Math.max(distanciaMin, Math.min(distanciaMax, distanciaCamara * factor));
    }

    /**
     * Posición de la cámara en el mundo (mm): centro + orientación · (0, 0, −distancia).
     * Con orientación identidad queda en (0, 0, −distancia), mirando hacia el banco.
     */
    public double[] posicionCamara() {
        double[] off = orientacionCamara.rotar(new double[]{0.0, 0.0, -distanciaCamara});
        return new double[]{centro[0] + off[0], centro[1] + off[1], centro[2] + off[2]};
    }

    /**
     * Matriz afín de la cámara como 3 filas × 4 columnas [rotación | traslación],
     * lista para cargar en el {@code Affine} de JavaFX (fila i = r_i0, r_i1, r_i2, t_i).
     * La rotación es ortonormal con determinante +1 (cuaternio unitario).
     */
    public double[][] matrizCamara() {
        double[] x = orientacionCamara.rotar(new double[]{1.0, 0.0, 0.0});
        double[] y = orientacionCamara.rotar(new double[]{0.0, 1.0, 0.0});
        double[] z = orientacionCamara.rotar(new double[]{0.0, 0.0, 1.0});
        double[] p = posicionCamara();
        return new double[][]{
                {x[0], y[0], z[0], p[0]},
                {x[1], y[1], z[1], p[1]},
                {x[2], y[2], z[2], p[2]}
        };
    }
}
