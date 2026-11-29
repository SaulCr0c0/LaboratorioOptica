package edu.graficacion.optica.ui;

import edu.graficacion.optica.analysis.MapaAberraciones;
import edu.graficacion.optica.analysis.MedicionesOpticas;
import edu.graficacion.optica.optics.ElementoOptico;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;

/**
 * Exportación del producto (HU-7): PNG del diagrama y del sensor + JSON con las
 * mediciones ópticas. La generación de datos (JSON y píxeles PNG) es lógica pura
 * testeable; la captura de los viewports de JavaFX la hace la aplicación.
 *
 * <p>Temas: 3.1 (imágenes), 3.2 · HU-7 · Sprint 4 · Tarea T4.3</p>
 */
public final class Exportador {

    private Exportador() {
    }

    /**
     * JSON con las mediciones ópticas del sistema: distancia de imagen, aumento,
     * focal efectiva, aberraciones y elementos del banco.
     */
    public static String generarJson(MedicionesOpticas med, MapaAberraciones map,
                                     String modo, List<ElementoOptico> elementos) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"modo\": \"").append(modo).append("\",\n");
        sb.append("  \"mediciones\": {\n");
        sb.append("    \"distanciaImagenMm\": ").append(num(med.distanciaImagen)).append(",\n");
        sb.append("    \"alturaImagenMm\": ").append(num(med.alturaImagen)).append(",\n");
        sb.append("    \"aumentoLateral\": ").append(num(med.aumentoLateral)).append(",\n");
        sb.append("    \"distanciaFocalEfectivaMm\": ").append(num(med.distanciaFocalEfectiva)).append(",\n");
        sb.append("    \"imagenReal\": ").append(med.imagenReal).append(",\n");
        sb.append("    \"errorRelativo\": ").append(num(med.errorRelativo())).append("\n");
        sb.append("  },\n");
        sb.append("  \"aberraciones\": {\n");
        sb.append("    \"esfericaMm\": ").append(num(map.aberracionEsférica)).append(",\n");
        sb.append("    \"cromaticaMm\": ").append(num(map.aberracionCromatica)).append(",\n");
        sb.append("    \"comaMm\": ").append(num(map.coma)).append(",\n");
        sb.append("    \"radioSpotMm\": ").append(num(map.radioSpot)).append("\n");
        sb.append("  },\n");
        sb.append("  \"elementos\": [\n");
        for (int i = 0; i < elementos.size(); i++) {
            ElementoOptico e = elementos.get(i);
            sb.append("    {\"tipo\": \"").append(e.tipo).append("\", \"xMm\": ").append(num(e.posicion[0]))
                    .append(", \"yMm\": ").append(num(e.posicion[1]))
                    .append(", \"focalMm\": ").append(num(e.distanciaFocal)).append("}");
            sb.append(i < elementos.size() - 1 ? ",\n" : "\n");
        }
        sb.append("  ]\n");
        sb.append("}\n");
        return sb.toString();
    }

    /** Guarda un texto (p. ej. el JSON) en un archivo UTF-8. */
    public static void guardarTexto(String contenido, Path destino) throws IOException {
        Files.writeString(destino, contenido);
    }

    /**
     * Guarda una matriz de píxeles ARGB/RGB 0xRRGGBB como PNG (sin dependencias
     * extra: ImageIO de java.desktop).
     */
    public static void guardarPng(int[][] pixeles, int ancho, int alto, Path destino) throws IOException {
        BufferedImage imagen = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        for (int f = 0; f < alto; f++) {
            for (int c = 0; c < ancho; c++) {
                imagen.setRGB(c, f, pixeles[f][c] & 0xFFFFFF);
            }
        }
        ImageIO.write(imagen, "png", destino.toFile());
    }

    /** Número con punto decimal (Locale.US) para que el JSON sea válido en cualquier sistema. */
    private static String num(double valor) {
        return Double.isFinite(valor) ? String.format(Locale.US, "%.6f", valor) : "null";
    }

    /** Extrae los píxeles 0xRRGGBB de una imagen de JavaFX (para guardarla con guardarPng). */
    public static int[][] pixelesDe(javafx.scene.image.WritableImage imagen) {
        int ancho = (int) imagen.getWidth();
        int alto = (int) imagen.getHeight();
        int[][] pixeles = new int[alto][ancho];
        javafx.scene.image.PixelReader lector = imagen.getPixelReader();
        for (int f = 0; f < alto; f++) {
            for (int c = 0; c < ancho; c++) {
                pixeles[f][c] = lector.getArgb(c, f) & 0xFFFFFF;
            }
        }
        return pixeles;
    }
}
