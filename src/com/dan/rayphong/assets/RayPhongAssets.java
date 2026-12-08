package com.dan.rayphong.assets;

import com.dan.rayphong.ObjLoader;

/**
 * Mitgelieferte Beispiel-Geometrie des RayPhong-Renderers. Die OBJ-Dateien liegen neben dieser
 * Klasse und kommen beim Bauen mit in den Klassenpfad bzw. ins JAR; die Konstanten sind Orte
 * im Format von {@link ObjLoader#load(String)}.
 */
public final class RayPhongAssets {

    private static final String BASE = ObjLoader.CLASSPATH_PREFIX + "com/dan/rayphong/assets/";

    /** Stilisierter Edelstein ohne Normalen im OBJ — der Loader berechnet sie selbst. */
    public static final String GEM_OBJ = BASE + "gem.obj";

    /** Vierseitige Pyramide mit eigenen Flächen-Normalen im OBJ (scharfe Kanten). */
    public static final String PYRAMID_OBJ = BASE + "pyramid.obj";

    private RayPhongAssets() {
    }
}
