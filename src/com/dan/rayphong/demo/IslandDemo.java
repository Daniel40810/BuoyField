package com.dan.rayphong.demo;

import com.dan.rayphong.Vec3;
import com.dan.rayphong.editor.RayPhongScene;
import com.dan.rayphong.editor.RayPhongViewport;
import com.dan.fframe.FFrame;
import com.dan.ficons.FIconType;

import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Dimension;
import java.io.File;

/**
 * IslandDemo — zeigt die aus Blender exportierte Insel-OBJ-Datei
 * im interaktiven RayPhong-Viewer mit Maus-Orbit und Zoom.
 *
 * <ul>
 *   <li>Linke Maustaste + Ziehen → Kamera drehen</li>
 *   <li>Mausrad → Zoom rein/raus</li>
 *   <li>Automatische Rotation (deaktivierbar über {@code scene.autoRotate = false})</li>
 * </ul>
 *
 * Die OBJ-Datei wird unter {@code blender/island.obj} (relativ zum Arbeitsverzeichnis, beim
 * Start aus NetBeans also zum Projektverzeichnis) erwartet. Sie gehört nicht zum Repository;
 * ein anderer Ablageort lässt sich als erstes Programmargument übergeben. Fehlt die Datei,
 * endet die Demo mit einem Hinweis, ohne ein Fenster zu öffnen.
 */
public final class IslandDemo {

    // Standard-Pfad zur exportierten Blender-OBJ (relativ zum Arbeitsverzeichnis beim Start aus NetBeans)
    private static final String OBJ_PATH = "blender/island.obj";

    public static void main(String[] args) {
        final String objPath = args.length > 0 ? args[0] : OBJ_PATH;
        File objFile = new File(objPath);
        if (!objFile.isFile()) {
            System.err.println("IslandDemo: OBJ-Datei nicht gefunden: " + objFile.getAbsolutePath());
            System.err.println("Der Blender-Export der Insel liegt nicht im Repository. Die Datei als "
                    + OBJ_PATH + " ins Arbeitsverzeichnis legen");
            System.err.println("oder ihren Pfad als Argument übergeben:");
            System.err.println("  java -cp build/classes com.dan.rayphong.demo.IslandDemo <pfad/zur/island.obj>");
            System.exit(1);
        }
        SwingUtilities.invokeLater(() -> show(objPath));
    }

    private static void show(String objPath) {

        // ── Szene aufbauen ────────────────────────────────────────────────
        RayPhongScene scene = new RayPhongScene();
        scene.objects.clear();

        // Insel-Terrain
        RayPhongScene.ObjectSlot island = new RayPhongScene.ObjectSlot(
                RayPhongScene.MeshKind.OBJ,
                new Vec3(0f, -2f, 0f),          // etwas nach unten, damit Insel mittig sitzt
                new Color(0x3D, 0x8C, 0x40)     // Basis-Grün (Phong-Fallback ohne Textur)
        );
        island.objPath    = objPath;
        island.ambientK   = 0.25f;
        island.diffuseK   = 0.70f;
        island.specularK  = 0.15f;              // Sand/Gras glänzen kaum
        island.shininess  = 12f;
        scene.objects.add(island);

        // ── Licht: warme Nachmittagssonne + schwaches Füll-Licht ─────────
        scene.light1.color     = new Color(0xFF, 0xEB, 0xC8);  // warmes Sonnenlicht
        scene.light1.intensity = 4.5f;
        scene.light1.position  = new Vec3(8f, 12f, 6f);
        scene.light1.shadowEnabled = true;

        scene.light2.color     = new Color(0xA0, 0xC8, 0xFF);  // kühles Himmelslicht
        scene.light2.intensity = 1.2f;
        scene.light2.position  = new Vec3(-5f, 6f, -4f);
        scene.light2.shadowEnabled = false;

        // ── Ambient & Kamera ──────────────────────────────────────────────
        scene.ambientColor     = new Color(0x1A, 0x2A, 0x3A);
        scene.ambientIntensity = 0.3f;

        scene.cameraYaw      = 0.6f;
        scene.cameraPitch    = 0.32f;
        scene.cameraDistance = 22f;             // weiter weg — Insel ist groß

        scene.autoRotate     = true;
        scene.shadowResolution = 1024;

        // ── Fenster ───────────────────────────────────────────────────────
        FFrame frame = new FFrame("Island Demo — RayPhong");
        frame.setPreferredFrameSize(new Dimension(1100, 720));
        frame.setComponentPaneColor(new Color(0x0D, 0x14, 0x1E));
        frame.setLogoType(FIconType.CAT);

        RayPhongViewport viewport = new RayPhongViewport(scene);
        frame.getComponentPane().add(viewport, java.awt.BorderLayout.CENTER);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
