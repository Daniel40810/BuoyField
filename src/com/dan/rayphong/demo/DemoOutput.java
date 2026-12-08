package com.dan.rayphong.demo;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * Gemeinsames Ausgabeverzeichnis der headless {@code Phase…Demo}-Klassen.
 *
 * <p>Standard ist {@code build/rayphong-out} relativ zum Arbeitsverzeichnis (beim Start aus
 * NetBeans oder per Kommandozeile im Projektordner also unterhalb von {@code build/}, das
 * ohnehin nicht versioniert wird). Mit der System-Property {@value #PROPERTY} lässt sich ein
 * anderer Ordner wählen:</p>
 *
 * <pre>java -Drayphong.out=/pfad/zum/ordner -cp build/classes com.dan.rayphong.demo.Phase1Demo</pre>
 */
final class DemoOutput {

    /** Name der System-Property, die das Ausgabeverzeichnis übersteuert. */
    static final String PROPERTY = "rayphong.out";

    private static final String DEFAULT_DIR = "build/rayphong-out";

    private DemoOutput() {
    }

    /** Ausgabeverzeichnis — wird hier nur benannt, angelegt wird es erst beim Schreiben. */
    static File dir() {
        String configured = System.getProperty(PROPERTY);
        if (configured == null || configured.trim().isEmpty()) {
            return new File(DEFAULT_DIR);
        }
        return new File(configured.trim());
    }

    /** Datei im Ausgabeverzeichnis, z. B. um ein zuvor geschriebenes Bild wieder einzulesen. */
    static File file(String fileName) {
        return new File(dir(), fileName);
    }

    /** Schreibt das Bild als PNG ins Ausgabeverzeichnis und meldet den Zielpfad auf der Konsole. */
    static File writePng(BufferedImage image, String fileName) throws IOException {
        File outFile = file(fileName);
        File outDir = outFile.getParentFile();
        if (!outDir.isDirectory() && !outDir.mkdirs() && !outDir.isDirectory()) {
            throw new IOException("Ausgabeverzeichnis lässt sich nicht anlegen: " + outDir.getAbsolutePath());
        }
        if (!ImageIO.write(image, "png", outFile)) {
            throw new IOException("Kein PNG-Writer verfügbar für " + outFile.getAbsolutePath());
        }
        System.out.println("Geschrieben: " + outFile.getAbsolutePath());
        return outFile;
    }
}
