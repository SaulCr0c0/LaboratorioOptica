package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.analysis.MapaAberraciones;
import edu.graficacion.optica.analysis.MedicionesOpticas;
import edu.graficacion.optica.optics.BancoOptico;
import edu.graficacion.optica.ui.Exportador;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pruebas de la exportación (T4.3): JSON con las mediciones ópticas, PNG del
 * diagrama/sensor y guardado de texto.
 */
class ExportadorTest {

    // ---------- JSON con mediciones (criterio de aceptación de HU-7) ----------

    @Test
    @DisplayName("El JSON contiene modo, mediciones, aberraciones y elementos del banco")
    void jsonConMediciones() {
        BancoOptico banco = BancoOptico.presetMicroscopio();
        MedicionesOpticas med = MedicionesOpticas.calcular(banco);
        MapaAberraciones map = MapaAberraciones.calcular(banco);

        String json = Exportador.generarJson(med, map, "paraxial ideal", banco.elementos);

        assertTrue(json.contains("\"modo\": \"paraxial ideal\""));
        assertTrue(json.contains("\"distanciaImagenMm\": 87.5"), "distancia de imagen en el JSON");
        assertTrue(json.contains("\"aumentoLateral\": -15.625"), "aumento lateral en el JSON");
        assertTrue(json.contains("\"imagenReal\": true"), "imagen real/virtual en el JSON");
        assertTrue(json.contains("\"distanciaFocalEfectivaMm\""), "focal efectiva en el JSON");
        assertTrue(json.contains("\"esfericaMm\"") && json.contains("\"cromaticaMm\"")
                && json.contains("\"comaMm\"") && json.contains("\"radioSpotMm\""), "aberraciones en el JSON");
        assertTrue(json.contains("\"tipo\": \"FUENTE\"") && json.contains("\"tipo\": \"LENTE\""));
    }

    @Test
    @DisplayName("El JSON usa punto decimal (Locale.US) y es escribible en archivo")
    void jsonEscribibleEnArchivo(@TempDir Path carpeta) throws IOException {
        BancoOptico banco = BancoOptico.presetMicroscopio();
        String json = Exportador.generarJson(MedicionesOpticas.calcular(banco),
                MapaAberraciones.calcular(banco), "real", banco.elementos);

        assertTrue(json.contains("87.500000"), "números con punto decimal");
        Path destino = carpeta.resolve("mediciones.json");
        Exportador.guardarTexto(json, destino);
        assertTrue(Files.exists(destino));
        assertEquals(json, Files.readString(destino));
    }

    // ---------- PNG ----------

    @Test
    @DisplayName("guardarPng escribe un PNG válido con los píxeles dados")
    void guardarPngEscribeImagen(@TempDir Path carpeta) throws IOException {
        int[][] pixeles = {
                {0xFF0000, 0x00FF00},
                {0x0000FF, 0xFFFFFF}
        };
        Path destino = carpeta.resolve("sensor.png");
        Exportador.guardarPng(pixeles, 2, 2, destino);

        byte[] bytes = Files.readAllBytes(destino);
        assertTrue(bytes.length > 8, "el archivo tiene contenido");
        assertEquals((byte) 0x89, bytes[0], "firma PNG");
        assertEquals((byte) 'P', bytes[1]);
        assertEquals((byte) 'N', bytes[2]);
        assertEquals((byte) 'G', bytes[3]);
    }
}
