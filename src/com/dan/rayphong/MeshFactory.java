package com.dan.rayphong;

import java.util.ArrayList;
import java.util.List;

/** Erzeugt Standard-Meshes. Rein statische Fabrikmethoden. */
public final class MeshFactory {

    private MeshFactory() {
    }

    /**
     * UV-Kugel um den Ursprung. Vertex-Normalen = normierte Position (glattes Shading).
     *
     * @param radius Radius
     * @param stacks Anzahl horizontaler Ringe (>= 2)
     * @param slices Anzahl vertikaler Segmente (>= 3)
     */
    public static Mesh sphere(float radius, int stacks, int slices) {
        List<Vec3> positions = new ArrayList<Vec3>();
        List<Vec3> normals = new ArrayList<Vec3>();
        List<Vec2> uvs = new ArrayList<Vec2>();

        for (int i = 0; i <= stacks; i++) {
            float v = (float) i / stacks;              // 0..1
            float phi = (float) (v * Math.PI);          // 0..PI (Pol zu Pol)
            float y = (float) Math.cos(phi);
            float ringRadius = (float) Math.sin(phi);

            for (int j = 0; j <= slices; j++) {
                float u = (float) j / slices;            // 0..1
                float theta = (float) (u * 2 * Math.PI);
                float x = ringRadius * (float) Math.cos(theta);
                float z = ringRadius * (float) Math.sin(theta);

                Vec3 n = new Vec3(x, y, z); // bereits Einheitsvektor auf Einheitskugel
                positions.add(n.scale(radius));
                normals.add(n);
                // Standard äquirektangulare UV-Mapping: u = Längengrad, v = Breitengrad (Pol=0, Pol=1)
                uvs.add(new Vec2(u, v));
            }
        }

        List<Integer> faces = new ArrayList<Integer>();
        int rowLen = slices + 1;
        for (int i = 0; i < stacks; i++) {
            for (int j = 0; j < slices; j++) {
                int a = i * rowLen + j;
                int b = a + rowLen;
                int c = a + 1;
                int d = b + 1;

                // zwei Dreiecke pro Quad, CCW von außen betrachtet (konsistent mit den
                // Auswärts-Vertex-Normalen — verifiziert per Debug-Test gegen faceNormal.dot(vertexNormal))
                faces.add(a);
                faces.add(c);
                faces.add(b);

                faces.add(c);
                faces.add(d);
                faces.add(b);
            }
        }

        return toMesh(positions, normals, uvs, faces);
    }

    /**
     * Würfel mit scharfen Kanten (24 Vertices, pro Seite eigene Flach-Normalen).
     *
     * @param size Kantenlänge
     */
    public static Mesh cube(float size) {
        float h = size / 2f;

        List<Vec3> positions = new ArrayList<Vec3>();
        List<Vec3> normals = new ArrayList<Vec3>();
        List<Vec2> uvs = new ArrayList<Vec2>();
        List<Integer> faces = new ArrayList<Integer>();

        // Für jede der 6 Seiten: 4 Vertices mit gemeinsamer Flach-Normalen, 2 Dreiecke (CCW nach außen)
        addQuadFace(positions, normals, uvs, faces,
                new Vec3(-h, -h, h), new Vec3(h, -h, h), new Vec3(h, h, h), new Vec3(-h, h, h),
                new Vec3(0, 0, 1)); // +Z (vorne)

        addQuadFace(positions, normals, uvs, faces,
                new Vec3(h, -h, -h), new Vec3(-h, -h, -h), new Vec3(-h, h, -h), new Vec3(h, h, -h),
                new Vec3(0, 0, -1)); // -Z (hinten)

        addQuadFace(positions, normals, uvs, faces,
                new Vec3(h, -h, h), new Vec3(h, -h, -h), new Vec3(h, h, -h), new Vec3(h, h, h),
                new Vec3(1, 0, 0)); // +X (rechts)

        addQuadFace(positions, normals, uvs, faces,
                new Vec3(-h, -h, -h), new Vec3(-h, -h, h), new Vec3(-h, h, h), new Vec3(-h, h, -h),
                new Vec3(-1, 0, 0)); // -X (links)

        addQuadFace(positions, normals, uvs, faces,
                new Vec3(-h, h, h), new Vec3(h, h, h), new Vec3(h, h, -h), new Vec3(-h, h, -h),
                new Vec3(0, 1, 0)); // +Y (oben)

        addQuadFace(positions, normals, uvs, faces,
                new Vec3(-h, -h, -h), new Vec3(h, -h, -h), new Vec3(h, -h, h), new Vec3(-h, -h, h),
                new Vec3(0, -1, 0)); // -Y (unten)

        return toMesh(positions, normals, uvs, faces);
    }

    /**
     * Flache, horizontale Bodenebene bei y=0 (Normale (0,1,0)), zentriert im Ursprung.
     * Gleiche Wickelrichtung wie die +Y-Seite von {@link #cube(float)} (verifiziert korrekt).
     * UV läuft 0..1 über die gesamte Fläche (keine Kachelung) — für Wiederholungs-Texturen
     * (Boden-Material) siehe {@link #plane(float, float, float, float)}.
     */
    public static Mesh plane(float width, float depth) {
        return plane(width, depth, 1f, 1f);
    }

    /**
     * Wie {@link #plane(float, float)}, aber mit Kachel-Faktor: UV läuft 0..{@code uTiles} bzw.
     * 0..{@code vTiles} statt 0..1. Damit eine Textur dabei sichtbar wiederholt statt gestreckt
     * wird, muss sie mit {@link com.dan.rayphong.texture.Texture.WrapMode#REPEAT} (Standard)
     * gesampelt werden — {@code Texture} macht das bereits automatisch.
     *
     * @param uTiles Wiederholungen entlang X (Breite), &gt;0
     * @param vTiles Wiederholungen entlang Z (Tiefe), &gt;0
     */
    public static Mesh plane(float width, float depth, float uTiles, float vTiles) {
        float hw = width / 2f;
        float hd = depth / 2f;

        List<Vec3> positions = new ArrayList<Vec3>();
        List<Vec3> normals = new ArrayList<Vec3>();
        List<Vec2> uvs = new ArrayList<Vec2>();
        List<Integer> faces = new ArrayList<Integer>();

        // Gleiche Eckpunkt-/Wickelreihenfolge wie addQuadFace, aber mit skalierten UVs statt
        // fest 0..1 — addQuadFace selbst bleibt unangetastet (wird auch von cube() genutzt,
        // das nie gekachelt werden soll).
        positions.add(new Vec3(-hw, 0, hd));
        positions.add(new Vec3(hw, 0, hd));
        positions.add(new Vec3(hw, 0, -hd));
        positions.add(new Vec3(-hw, 0, -hd));
        for (int i = 0; i < 4; i++) {
            normals.add(new Vec3(0, 1, 0));
        }
        uvs.add(new Vec2(0, 0));
        uvs.add(new Vec2(uTiles, 0));
        uvs.add(new Vec2(uTiles, vTiles));
        uvs.add(new Vec2(0, vTiles));
        faces.add(0);
        faces.add(1);
        faces.add(2);
        faces.add(0);
        faces.add(2);
        faces.add(3);

        return toMesh(positions, normals, uvs, faces);
    }

    /**
     * Torus (Donut) um den Ursprung, Rotationsachse = Y. Glatte Vertex-Normalen.
     *
     * @param majorRadius Abstand Ringmitte -> Rohrmitte
     * @param minorRadius Rohrradius (Dicke)
     * @param majorSegments Segmente um die große Ringachse (>= 3)
     * @param minorSegments Segmente um den Rohrquerschnitt (>= 3)
     */
    public static Mesh torus(float majorRadius, float minorRadius, int majorSegments, int minorSegments) {
        List<Vec3> positions = new ArrayList<Vec3>();
        List<Vec3> normals = new ArrayList<Vec3>();
        List<Vec2> uvs = new ArrayList<Vec2>();

        for (int i = 0; i <= majorSegments; i++) {
            float u = (float) (2 * Math.PI * i / majorSegments);
            float cu = (float) Math.cos(u);
            float su = (float) Math.sin(u);
            // Mittelpunkt des Rohrquerschnitts an diesem Punkt des großen Rings
            Vec3 ringCenter = new Vec3(cu * majorRadius, 0, su * majorRadius);

            for (int j = 0; j <= minorSegments; j++) {
                float v = (float) (2 * Math.PI * j / minorSegments);
                float cv = (float) Math.cos(v);
                float sv = (float) Math.sin(v);

                // Normale zeigt radial vom Rohrquerschnitt weg (unabhängig vom Radius selbst)
                Vec3 normal = new Vec3(cu * cv, sv, su * cv);
                Vec3 pos = ringCenter.add(normal.scale(minorRadius));

                positions.add(pos);
                normals.add(normal);
                // u/v normiert auf 0..1 (Ring-Umlauf / Rohr-Umlauf)
                uvs.add(new Vec2((float) i / majorSegments, (float) j / minorSegments));
            }
        }

        List<Integer> faces = new ArrayList<Integer>();
        int rowLen = minorSegments + 1;
        for (int i = 0; i < majorSegments; i++) {
            for (int j = 0; j < minorSegments; j++) {
                int a = i * rowLen + j;
                int b = a + rowLen;
                int c = a + 1;
                int d = b + 1;

                // Gleiche Wickelrichtung wie die (gefixte) sphere() — verifiziert per Debug-Test
                faces.add(a);
                faces.add(c);
                faces.add(b);

                faces.add(c);
                faces.add(d);
                faces.add(b);
            }
        }

        return toMesh(positions, normals, uvs, faces);
    }

    private static void addQuadFace(List<Vec3> positions, List<Vec3> normals, List<Vec2> uvs, List<Integer> faces,
                                     Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3, Vec3 normal) {
        int base = positions.size();
        positions.add(p0);
        positions.add(p1);
        positions.add(p2);
        positions.add(p3);
        for (int i = 0; i < 4; i++) {
            normals.add(normal);
        }
        // Standard-Quad-UV-Mapping, passend zur Wickelreihenfolge unten (0,0)->(1,0)->(1,1)->(0,1)
        uvs.add(new Vec2(0, 0));
        uvs.add(new Vec2(1, 0));
        uvs.add(new Vec2(1, 1));
        uvs.add(new Vec2(0, 1));
        faces.add(base);
        faces.add(base + 1);
        faces.add(base + 2);
        faces.add(base);
        faces.add(base + 2);
        faces.add(base + 3);
    }

    // ================================================================ Rotationskoerper
    // Zusammengefuehrt aus den frueher komponenteneigenen Mesh-Fabriken (Bojenfeld,
    // Leuchtturm), die dieselben Grundkoerper jeweils eigenstaendig aufgebaut hatten.

    /**
     * Kegelstumpf um die Y-Achse, Basis bei {@code y = 0}, Deckel bei
     * {@code y = height}. Für {@code radiusTop == radiusBottom} ein Zylinder,
     * für {@code radiusTop == 0} ein Kegel.
     *
     * @param radiusBottom Radius an der Basis
     * @param radiusTop    Radius am Deckel (0 erlaubt)
     * @param height       Höhe entlang +Y
     * @param slices       Segmente rundum (&gt;= 3)
     * @param capBottom    Bodenscheibe erzeugen
     * @param capTop       Deckelscheibe erzeugen
     */
    public static Mesh frustum(float radiusBottom, float radiusTop, float height,
                                int slices, boolean capBottom, boolean capTop) {
        if (slices < 3) {
            slices = 3;
        }
        List<Vec3> pos = new ArrayList<Vec3>();
        List<Vec3> nrm = new ArrayList<Vec3>();
        List<Vec2> uvs = new ArrayList<Vec2>();
        List<Integer> faces = new ArrayList<Integer>();

        // Mantelnormale ist gegen die Schräge geneigt: (cos, slope, sin) normiert.
        float slope = (radiusBottom - radiusTop) / (height == 0f ? 1e-6f : height);

        int rowLen = slices + 1;
        for (int ring = 0; ring <= 1; ring++) {
            float v = ring;
            float r = ring == 0 ? radiusBottom : radiusTop;
            float y = ring == 0 ? 0f : height;
            for (int j = 0; j <= slices; j++) {
                float u = (float) j / slices;
                double theta = u * 2 * Math.PI;
                float cx = (float) Math.cos(theta);
                float cz = (float) Math.sin(theta);
                pos.add(new Vec3(cx * r, y, cz * r));
                nrm.add(new Vec3(cx, slope, cz).normalize());
                uvs.add(new Vec2(u, 1f - v));
            }
        }

        // Laeuft ein Ende auf einen Punkt zu, sitzt dort pro Segment ein eigener
        // Spitzenvertex. Seine Normale gehoert auf die WINKELHALBIERENDE des
        // Segments, nicht auf den Segmentanfang: Sonst kippt der Farbverlauf
        // ueber jede Mantelflaeche zur Seite und der Kegel bekommt ein feines
        // Streifenmuster um die Achse.
        boolean apexTopN = radiusTop <= 0f;
        boolean apexBottomN = radiusBottom <= 0f;
        if (apexTopN || apexBottomN) {
            int rowOffset = apexTopN ? rowLen : 0;
            for (int j = 0; j <= slices; j++) {
                double mid = apexTopN
                        ? (2 * Math.PI * (j + 0.5)) / slices
                        : (2 * Math.PI * (j - 0.5)) / slices;
                nrm.set(rowOffset + j,
                        new Vec3((float) Math.cos(mid), slope, (float) Math.sin(mid)).normalize());
            }
        }

        // Ausserdem faellt am Punktende das zweite Dreieck jedes Segments
        // in sich zusammen. Es wuerde nichts zeichnen, aber jeden Frame
        // durch Transformation und Clipping laufen - bei einem Kegel mit 12
        // Segmenten also 12 Dreiecke Leerlauf pro Objekt. Deshalb einzeln.
        boolean apexTop = radiusTop <= 0f;
        boolean apexBottom = radiusBottom <= 0f;
        for (int j = 0; j < slices; j++) {
            int a = j;
            int b = rowLen + j;
            int c = a + 1;
            int d = b + 1;
            if (apexTop) {
                faces.add(a); faces.add(c); faces.add(b);
            } else if (apexBottom) {
                faces.add(c); faces.add(d); faces.add(b);
            } else {
                faces.add(a); faces.add(c); faces.add(b);
                faces.add(c); faces.add(d); faces.add(b);
            }
        }

        if (capBottom && radiusBottom > 0f) {
            addDisc(pos, nrm, uvs, faces, 0f, radiusBottom, slices, false);
        }
        if (capTop && radiusTop > 0f) {
            addDisc(pos, nrm, uvs, faces, height, radiusTop, slices, true);
        }
        return toMesh(pos, nrm, uvs, faces);
    }

    /** Zylinder um die Y-Achse, Basis bei {@code y = 0}, beidseitig geschlossen. */
    public static Mesh cylinder(float radius, float height, int slices) {
        return frustum(radius, radius, height, slices, true, true);
    }

    /** Kegel mit Basis bei {@code y = 0} und Spitze bei {@code y = height}. */
    public static Mesh cone(float radius, float height, int slices) {
        return frustum(radius, 0f, height, slices, true, false);
    }

    /** Offenes Rohr ohne Deckel — für Masten, Streben, Rümpfe. */
    public static Mesh tube(float radius, float height, int slices) {
        return frustum(radius, radius, height, slices, false, false);
    }

    /**
     * Flacher Kranz in der XZ-Ebene (Galerie-Umlauf, Wasserlinienring, Sockel).
     *
     * @param innerRadius Innenradius
     * @param outerRadius Außenradius
     * @param y           Höhe der Scheibe
     */
    public static Mesh ring(float innerRadius, float outerRadius, float y, int slices) {
        if (slices < 3) {
            slices = 3;
        }
        List<Vec3> pos = new ArrayList<Vec3>();
        List<Vec3> nrm = new ArrayList<Vec3>();
        List<Vec2> uvs = new ArrayList<Vec2>();
        List<Integer> faces = new ArrayList<Integer>();

        int rowLen = slices + 1;
        for (int r0 = 0; r0 <= 1; r0++) {
            float r = r0 == 0 ? innerRadius : outerRadius;
            for (int j = 0; j <= slices; j++) {
                float u = (float) j / slices;
                double theta = u * 2 * Math.PI;
                pos.add(new Vec3((float) Math.cos(theta) * r, y, (float) Math.sin(theta) * r));
                nrm.add(new Vec3(0f, 1f, 0f));
                uvs.add(new Vec2(u, r0));
            }
        }
        for (int j = 0; j < slices; j++) {
            int a = j;
            int b = rowLen + j;
            int c = a + 1;
            int d = b + 1;
            faces.add(a); faces.add(b); faces.add(c);
            faces.add(c); faces.add(b); faces.add(d);
        }
        return toMesh(pos, nrm, uvs, faces);
    }

    /** Kreisscheibe als Deckel oder Boden; {@code up} bestimmt die Normalenrichtung. */
    static void addDisc(List<Vec3> pos, List<Vec3> nrm, List<Vec2> uvs,
                         List<Integer> faces, float y, float radius,
                         int slices, boolean up) {
        int center = pos.size();
        Vec3 n = new Vec3(0f, up ? 1f : -1f, 0f);
        pos.add(new Vec3(0f, y, 0f));
        nrm.add(n);
        uvs.add(new Vec2(0.5f, 0.5f));

        for (int j = 0; j <= slices; j++) {
            double theta = (double) j / slices * 2 * Math.PI;
            float cx = (float) Math.cos(theta);
            float cz = (float) Math.sin(theta);
            pos.add(new Vec3(cx * radius, y, cz * radius));
            nrm.add(n);
            uvs.add(new Vec2(cx * 0.5f + 0.5f, cz * 0.5f + 0.5f));
        }
        // Wicklung gegen die Normale zu drehen ist hier kein Schoenheitsfehler,
        // sondern macht die Scheibe unsichtbar: Der Rasterizer verwirft nach der
        // Flaechennormalen aus der Wickelreihenfolge, beschattet aber nach der
        // Vertex-Normalen. Laufen die beiden auseinander, ist der Deckel von der
        // Seite sichtbar, von der er dunkel sein muesste -- und umgekehrt.
        // Mit Ringpunkten bei aufsteigendem Winkel ergibt (Mitte, j+1, j) die
        // Flaechennormale +Y, (Mitte, j, j+1) entsprechend -Y.
        for (int j = 0; j < slices; j++) {
            int a = center + 1 + j;
            int b = center + 1 + j + 1;
            if (up) {
                faces.add(center); faces.add(b); faces.add(a);
            } else {
                faces.add(center); faces.add(a); faces.add(b);
            }
        }
    }

    static Mesh toMesh(List<Vec3> positions, List<Vec3> normals, List<Vec2> uvs, List<Integer> faces) {
        Vec3[] pArr = positions.toArray(new Vec3[0]);
        Vec3[] nArr = normals.toArray(new Vec3[0]);
        Vec2[] uvArr = uvs.toArray(new Vec2[0]);
        int[] fArr = new int[faces.size()];
        for (int i = 0; i < fArr.length; i++) {
            fArr[i] = faces.get(i);
        }
        return new Mesh(pArr, nArr, uvArr, fArr);
    }
}
