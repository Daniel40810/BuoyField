<div align="center">

# FBuoyField

**Messdaten als Bojenfeld auf bewegter See.**<br>
Eine 3D-Komponente für Java Swing – vollständig in Software gerendert,<br>
ohne OpenGL, ohne Bild-Assets, ohne Fremdbibliotheken.

<p>
<img src="docs/images/badge-jdk.svg" alt="JDK 21" height="22">
<img src="docs/images/badge-ui.svg" alt="UI: Swing und Java2D" height="22">
<img src="docs/images/badge-build.svg" alt="Build: Ant und NetBeans" height="22">
<img src="docs/images/badge-3d.svg" alt="3D ohne OpenGL" height="22">
</p>

<p>
<img src="docs/images/hero.png" alt="FBuoyField: zwölf farbige Messbojen mit Blinklichtern auf einer nächtlichen, bewegten See mit Glitzerpfad der Sonne" width="100%">
</p>

[Schnellstart](#schnellstart) ·
[Datenkanäle](#drei-datenkanäle) ·
[Verwendung](#verwendung) ·
[Presets](#presets) ·
[Themes](#themes) ·
[Technik](#wie-es-funktioniert) ·
[Bibliothek](#der-rest-der-bibliothek)

</div>

---

## Was ist das?

`FBuoyField` zeigt Datensätze als Bojen, die auf einer echten Wellenoberfläche
schaukeln. Die See ist kein gemalter Effekt, sondern Geometrie: mehrere
Gerstner-Wellenzüge ergeben ein Netz, das in jedem Frame neu entsteht und von
einem eigenen Software-Rasterizer (`com.dan.rayphong`) Phong-beschattet wird.
Jede Boje folgt der Wellenhöhe an ihrer Position und legt sich in die Flanke
der Welle, statt stur senkrecht zu stehen.

- **Drei Datenkanäle pro Boje** – Tiefgang, Farbe und Blinkkennung.
- **Interaktiv** – Kamera schwenken, zoomen, Bojen überfahren und anklicken.
- **JavaBean** – No-Arg-Konstruktor, Getter/Setter und `BeanInfo` für die NetBeans-Palette.
- **Reines Java SE** – der gesamte Quelltext übersetzt ohne eine einzige externe Bibliothek.

<p align="center">
<img src="docs/images/buoyfield.gif" alt="Animation: Die See läuft, die Bojen schaukeln mit den Wellen und ihre Lichter blinken in unterschiedlichen Kennungen" width="100%">
<br><sub>Die Demo-Szene in Bewegung: rund 12 000 Dreiecke pro Frame, gerechnet auf der CPU.</sub>
</p>

## Drei Datenkanäle

Jede Boje ist ein [`FBuoy`](src/com/dan/fbuoyfield/FBuoy.java) und trägt drei
Informationen, die sich ohne Beschriftung ablesen lassen – so wie auf See.

| Kanal | Feld | Wirkung |
|---|---|---|
| **Tiefgang** | `value` | Schwer beladene Bojen liegen tiefer im Wasser, leichte tänzeln obenauf. |
| **Farbe** | `category` | Jede Kategorie bekommt automatisch eine Farbe aus der Rampe des Feldes. |
| **Blinkkennung** | `rhythm` | Vom ruhigen Festfeuer bis zum Gruppenblitz – der Status der Station. |

### Tiefgang

<img src="docs/images/channel-draft.png" alt="Fünf Bojen nebeneinander auf ruhiger See, von links nach rechts immer tiefer eingetaucht" width="100%">

<sub>Von links nach rechts: 0 t, 3 t, 6 t, 9 t und 12 t. Der untergetauchte Teil
ist nicht übermalt, sondern verschwindet im Z-Buffer hinter der Wasseroberfläche.</sub>

### Blinkkennung

Die Kennungen in [`FBuoyRhythm`](src/com/dan/fbuoyfield/FBuoyRhythm.java) sind an
die Seezeichen der IALA angelehnt. Das Licht blendet weich auf und ab, damit
kleine Lichtpunkte bei 60 fps nicht flimmern.

<img src="docs/images/rhythms.svg" alt="Zeitdiagramm der sieben Blinkkennungen über zwölf Sekunden" width="100%">

<details>
<summary>Die Kennungen als Tabelle</summary>

| Konstante | Name | Periode | Bedeutung |
|---|---|---|---|
| `OFF` | Dunkel | – | Station ausgefallen oder abgeschaltet |
| `STEADY` | Festfeuer | – | Normalbetrieb |
| `ISO` | Gleichtakt | 2 s | Betrieb mit Hinweis |
| `FLASH` | Blitz | 3 s | Beobachtung empfohlen |
| `QUICK` | Funkel | 0,8 s | Warnung |
| `GROUP2` | Gruppe (2) | 5 s | Störung |
| `GROUP3` | Gruppe (3) | 6 s | Alarm |

</details>

### Farbe

Kategorien erhalten ihre Farbe in der Reihenfolge, in der sie im Model
auftauchen. Die Rampe läuft dreistufig von der Primärfarbe des Themes über
Bernstein zur Akzentfarbe – ein direkter Verlauf von Türkis nach Weinrot würde
in der Mitte durch ein schlammiges Braun führen. Einzelne Bojen lassen sich mit
`FBuoy.setColor(…)` übersteuern, die Rampe selbst mit `setLowColor`,
`setMidColor` und `setHighColor`.

## Schnellstart

Voraussetzung ist ein JDK. Das NetBeans-Projekt ist auf **JDK 21** eingestellt;
der Quelltext selbst ist Java-8-kompatibel.

**NetBeans** – Projekt öffnen und mit <kbd>F6</kbd> starten. Hauptklasse ist
`com.dan.fbuoyfield.demo.FBuoyFieldDemo`.

**Ant auf der Kommandozeile** – außerhalb der IDE muss Ant wissen, wo das JDK
liegt:

```bash
ant -Dplatforms.JDK_21.home="$JAVA_HOME" jar
```

```bash
java -jar dist/FBuoyField.jar
```

**Ohne Ant** (Linux, macOS, Git Bash):

```bash
javac -encoding UTF-8 -d build/classes $(find src -name "*.java")
```

```bash
java -cp build/classes com.dan.fbuoyfield.demo.FBuoyFieldDemo
```

<p align="center">
<img src="docs/images/demo-window.png" alt="Das Demo-Fenster: links das Bojenfeld, rechts ein Bedienfeld mit Reglern für Seegang, Sonne, Bojen, Ansicht und Preset" width="92%">
<br><sub>Die Demo im <code>FFrame</code>: Regler für Seegang, Sonnenstand und Tiefgang wirken live.</sub>
</p>

## Verwendung

```java
import com.dan.fbuoyfield.DefaultFBuoyFieldModel;
import com.dan.fbuoyfield.FBuoy;
import com.dan.fbuoyfield.FBuoyField;
import com.dan.fbuoyfield.FBuoyFieldListener;
import com.dan.fbuoyfield.FBuoyFieldStyler;
import com.dan.fbuoyfield.FBuoyRhythm;
import com.dan.fframe.FFrame;

import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;

public class Messnetz {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // 1. Daten: Position (x, z), Wert, Label, Kategorie, Blinkkennung
            DefaultFBuoyFieldModel model = new DefaultFBuoyFieldModel();
            model.setValueUnit("t");
            model.add(new FBuoy(-4.6f, -4.2f,  1.2, "N-01", "Strömung",   FBuoyRhythm.STEADY))
                 .add(new FBuoy( 5.4f, -1.6f,  7.9, "O-01", "Wellenhöhe", FBuoyRhythm.FLASH))
                 .add(new FBuoy(-1.9f,  4.4f, 11.4, "S-01", "Strömung",   FBuoyRhythm.GROUP3));

            // 2. Komponente und Aussehen
            FBuoyField field = new FBuoyField();
            field.setModel(model);
            FBuoyFieldStyler.dashboard().apply(field);

            // 3. Ereignisse
            field.addFBuoyFieldListener(new FBuoyFieldListener() {
                @Override public void buoySelected(int index, FBuoy buoy) {
                    System.out.println("Ausgewählt: " + buoy);
                }
                @Override public void buoyHovered(int index, FBuoy buoy) { }
                @Override public void fieldRendered(int triangles, long millis) { }
            });

            // 4. Ins Fenster hängen – FFrame oder jeder andere Swing-Container
            FFrame frame = new FFrame("Messnetz");
            frame.setPreferredFrameSize(new Dimension(960, 600));
            frame.getComponentPane().setLayout(new BorderLayout());
            frame.getComponentPane().add(field, BorderLayout.CENTER);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
```

Die Aufgaben sind sauber getrennt: **Daten** kommen aus dem
[`FBuoyFieldModel`](src/com/dan/fbuoyfield/FBuoyFieldModel.java), das
**Aussehen** aus einem [`FBuoyFieldStyler`](src/com/dan/fbuoyfield/FBuoyFieldStyler.java),
der **Live-Zustand** (Kamera, Wellenzeit, Hover) steckt in der Komponente.

**Koordinaten** – `x` und `z` sind Gitterkoordinaten der Wasseroberfläche, nicht
Pixel. Der Ursprung liegt in der Feldmitte; sinnvoll sind Werte von
`-fieldSize/2` bis `+fieldSize/2` (Standard: ±6,5). Die Höhe ergibt sich in jedem
Frame aus der Welle.

**Daten ändern** – Das Model meldet Mutationen an bereits eingehängten Bojen
nicht von selbst:

```java
FBuoy station = model.getBuoy(0);
station.setValue(9.5);
station.setRhythm(FBuoyRhythm.QUICK);
model.fireDataChanged();
```

**Seegang einstellen** – Die Wellenmaschine ist direkt erreichbar:

```java
WaterSurface sea = field.getWaterSurface();
sea.setAmplitude(0.27f);      // Wellenhöhe
sea.setChoppiness(0.95f);     // Steilheit der Kämme
sea.setWindDirection(32f);    // Grad
field.markDirty();
```

**Standbild ohne Fenster** – `renderNow()` funktioniert auch headless,
`setWaveTime()` macht das Ergebnis reproduzierbar. So ist das Titelbild dieser
Seite entstanden:

```java
field.setSize(1760, 800);
field.setWaveTime(12.2f);
field.renderNow();

BufferedImage image = new BufferedImage(1760, 800, BufferedImage.TYPE_INT_RGB);
Graphics2D g = image.createGraphics();
field.paint(g);
g.dispose();
ImageIO.write(image, "png", new File("bojenfeld.png"));
```

## Presets

Ein `FBuoyFieldStyler` setzt Kamera, Seegang, Licht und Verhalten in einem
Rutsch. Vier Presets sind eingebaut; die Felder sind öffentlich und lassen sich
vor `apply(…)` einzeln anpassen.

<table>
<tr>
<td width="50%"><img src="docs/images/preset-dashboard.png" alt="Preset dashboard" width="100%"><br>
<b><code>dashboard()</code></b><br><sub>Dashboard-Kachel: kreisende Kamera, kräftiges Leuchten, mittlere See.</sub></td>
<td width="50%"><img src="docs/images/preset-analyst.png" alt="Preset analyst" width="100%"><br>
<b><code>analyst()</code></b><br><sub>Ruhige Analyse-Ansicht: glatte See, feineres Wassernetz, volle Auflösung.</sub></td>
</tr>
<tr>
<td width="50%"><img src="docs/images/preset-storm.png" alt="Preset storm" width="100%"><br>
<b><code>storm()</code></b><br><sub>Schwere See bei tief stehender Sonne – sieben Wellenzüge, steile Kämme.</sub></td>
<td width="50%"><img src="docs/images/preset-thumbnail.png" alt="Preset thumbnail" width="100%"><br>
<b><code>thumbnail()</code></b><br><sub>Kompakte Vorschau: günstig gerechnet, nicht interaktiv, ohne Popup.</sub></td>
</tr>
</table>

```java
FBuoyFieldStyler look = FBuoyFieldStyler.storm();
look.sunElevation = 6f;
look.autoOrbit = true;
look.apply(field);
```

## Interaktion

<p align="center">
<img src="docs/images/tooltip.png" alt="Eine Boje ist mit einem Ring hervorgehoben, darüber ein Glas-Popup mit Kennung M-01, 9.6 t, Temperatur, Kennung Gruppe (2), Auftrieb prüfen" width="80%">
</p>

| Geste | Wirkung |
|---|---|
| **Ziehen** | Kamera schwenkt um das Feld |
| **Mausrad** | Zoom |
| **Überfahren** | Boje leuchtet auf, Glas-Popup erscheint |
| **Klick** | `buoySelected(index, buoy)` |

Das Popup ist auf die Canvas gemalt – kein eigenes Fenster – und zeigt Label,
Wert mit Einheit, Kategorie, Kennung und die freie Info-Zeile der Boje.

## Themes

Die Komponente liest ihre Farben aus dem zentralen
[`FTheme`](src/com/dan/fstyle/FTheme.java) und zeichnet bei einem Wechsel
sofort neu – Wasser, Himmel, Licht und Kategorierampe ziehen gemeinsam um.

```java
FTheme.getInstance().applyPreset(FThemePreset.MIDNIGHT_BLUE);
```

<table>
<tr>
<td width="33%"><img src="docs/images/theme-laboratory-dark.png" alt="Theme Laboratory Dark" width="100%"><br>
<b><code>LABORATORY_DARK</code></b><br><sub>Standard: Türkis und Weinrot</sub></td>
<td width="33%"><img src="docs/images/theme-midnight-blue.png" alt="Theme Midnight Blue" width="100%"><br>
<b><code>MIDNIGHT_BLUE</code></b><br><sub>Mitternachtsblau mit Orange</sub></td>
<td width="33%"><img src="docs/images/theme-neon-cyberpunk.png" alt="Theme Neon Cyberpunk" width="100%"><br>
<b><code>NEON_CYBERPUNK</code></b><br><sub>Magenta und Cyan</sub></td>
</tr>
</table>

## Properties

Alle Properties haben Getter und Setter und erscheinen im NetBeans-Property-Sheet.
Die Standardwerte entsprechen einem frisch erzeugten `FBuoyFieldStyler`.

<details>
<summary><b>Kamera</b></summary>

| Property | Standard | Bedeutung |
|---|---|---|
| `yaw` | 24 | Kameraschwenk um das Feld in Grad |
| `pitch` | 14 | Blickwinkel über dem Wasser in Grad (4–78) |
| `distance` | 17 | Abstand zur Feldmitte (4–90) |
| `autoOrbit` | `false` | Kamera kreist langsam um das Feld |
| `autoOrbitSpeed` | 4 | Grad pro Sekunde |

</details>

<details>
<summary><b>Feld und Seegang</b></summary>

| Property | Standard | Bedeutung |
|---|---|---|
| `fieldSize` | 13 | Kantenlänge des Bojenfeldes in Weltkoordinaten |
| `waterExtent` | 4,5 | Wie weit das Wassernetz über das Feld hinausreicht |
| `horizonReach` | 12 | Dehnung des Netzrandes bis in den Horizontdunst (1–40) |
| `waterResolution` | 60 | Unterteilungen des Wassernetzes pro Kante (8–200) |

Der Seegang selbst gehört zur `WaterSurface` (`getWaterSurface()`):

| Property | Standard | Bedeutung |
|---|---|---|
| `amplitude` | 0,16 | Wellenhöhe |
| `wavelength` | 6,5 | Wellenlänge |
| `choppiness` | 0,62 | Steilheit der Kämme |
| `speed` | 1,15 | Tempo |
| `windDirection` | 32 | Windrichtung in Grad |
| `waveCount` | 5 | Anzahl überlagerter Wellenzüge |
| `seed` | – | Gleicher Seed heißt gleiche See |

</details>

<details>
<summary><b>Licht und Wasser</b></summary>

| Property | Standard | Bedeutung |
|---|---|---|
| `sunAzimuth` | 204 | Himmelsrichtung der Sonne in Grad |
| `sunElevation` | 3,5 | Sonnenhöhe in Grad (1–88); flach ergibt einen langen Glitzerpfad |
| `sunIntensity` | 2,1 | Stärke des Sonnenlichts (0–5) |
| `skyIntensity` | 0,45 | Türkises Himmelslicht von oben (0–4) |
| `rimIntensity` | 0,85 | Weinrotes Gegenlicht (0–4) |
| `ambientIntensity` | 0,28 | Grundhelligkeit unbeleuchteter Flächen (0–1) |
| `sunColor` | `null` | `null` = warmes Gold |
| `waterColor`, `horizonColor` | `null` | `null` = aus dem Theme abgeleitet |
| `waterGloss` | 0,9 | Glanzstärke der Wasseroberfläche (0–2) |
| `waterReflectivity` | 0,42 | Fresnel-Himmelsspiegelung (0–1) |
| `showGlitter` | `true` | Sonnenreflexion als Glitzerpfad |
| `glitterIntensity` | 1 | Helligkeit der Funken (0–3) |
| `glitterDensity` | 64 | Abtastdichte des Glitzerpfads (8–140) |
| `showHorizon` | `true` | Himmelsverlauf und Dunstband |
| `fogStrength` | 0,9 | Dichte des Horizontdunstes (0–1) |

</details>

<details>
<summary><b>Bojen und Verhalten</b></summary>

| Property | Standard | Bedeutung |
|---|---|---|
| `buoyScale` | 0,42 | Radius des Schwimmkörpers in Weltkoordinaten (0,05–4) |
| `draftDepth` | 0,85 | Wie viel tiefer die schwerste Boje liegt als die leichteste (0–2) |
| `maxTilt` | 34 | Maximale Krängung in Grad (0–80) |
| `lowColor`, `midColor`, `highColor` | `null` | Farbstopps der Kategorierampe |
| `showLights` | `true` | Blinkende Laternen |
| `lightGlow` | 1 | Leuchtkraft der Bojenlichter (0–3) |
| `animated` | `true` | Lässt die See laufen; ausgeschaltet friert das Bild ein |
| `interactive` | `true` | Schwenken, Zoomen und Auswahl per Maus |
| `showTooltip` | `true` | Glas-Popup beim Überfahren |
| `renderScale` | 0,85 | Obergrenze der internen Renderauflösung (0,2–1) |

</details>

## Wie es funktioniert

```mermaid
flowchart LR
    M["FBuoyFieldModel<br/>Bojen, Werte, Kennungen"] --> F
    S["FBuoyFieldStyler<br/>Presets"] -. apply .-> F
    T["FTheme<br/>Farben, Schrift"] -. Listener .-> F
    F["FBuoyField<br/>ein 16-ms-Timer"] --> W["WaterSurface<br/>Gerstner-Wellen"]
    W --> R["Rasterizer + PhongShader<br/>Z-Buffer, drei Lichter"]
    R --> I["BufferedImage"]
    I --> O["Graphics2D-Lagen<br/>Himmel, Dunst, Glitzern,<br/>Lichter, Popup"]
```

1. **Wellen** – [`WaterSurface`](src/com/dan/rayphong/water/WaterSurface.java)
   überlagert mehrere Gerstner-Wellenzüge. Anders als Sinushügel ziehen sie die
   Oberfläche zum Kamm hin zusammen: spitze Kämme, breite Täler. Aus der Formel
   entsteht in jedem Frame ein neues Dreiecksnetz.
2. **Rasterung** – Der [`Rasterizer`](src/com/dan/rayphong/Rasterizer.java)
   schreibt das Netz mit Z-Buffer und perspektivisch korrekter Interpolation in
   ein `BufferedImage`. Der `PhongShader` beleuchtet es mit drei Lichtern –
   Sonne, türkisem Himmelslicht und weinrotem Gegenlicht – und spiegelt an flach
   angeschnittenen Flanken den Himmel (Fresnel).
3. **Bojen** – Schwimmkörper (Kugel), Gerüst (Kegel) und Laterne sitzen exakt
   auf dem Punkt der Oberfläche, den auch das Netz dort hat, und neigen sich in
   den lokalen Normalenvektor. `maxTilt` begrenzt die Krängung, damit sie sich
   bei schwerer See wieder aufrichten.
4. **2D-Lagen** – Himmel, Dunstband, Sonnenscheibe, Glitzerpfad, Lichthöfe und
   Popup liegen als `Graphics2D`-Lagen über dem 3D-Bild und werden in voller
   Auflösung mit Antialiasing gezeichnet.

**Der Glitzerpfad** stammt aus [`SeaGlitter`](src/com/dan/rayphong/water/SeaGlitter.java):
Überall dort, wo die Wellennormale die Sonne genau ins Auge des Betrachters
spiegelt, blitzt ein Funken auf. Weil die Normalen aus derselben Formel kommen
wie das Netz, wandert der Pfad korrekt mit Sonnenstand, Blickwinkel und Seegang.

**Performance** – Es läuft genau ein 16-ms-`Timer`. Braucht ein Durchlauf deutlich
länger als sein Zeitbudget, senkt die Komponente die interne Renderauflösung
schrittweise (bis minimal 35 %) und hebt sie wieder an, sobald Luft ist.
`renderScale` setzt die Obergrenze, `waterResolution` die Feinheit des Netzes.

## Der Rest der Bibliothek

`FBuoyField` ist Teil der **F-Style-Bibliothek** (`com.dan`): Swing-Komponenten
im „Laboratory Dark“-Look mit Glasflächen, Türkis-Weinrot-Verläufen und weichen
Animationen. Alles in diesem Repository ist gemalt – es gibt keine PNG-Icons
und keine Look-and-Feel-Abhängigkeit.

<p align="center">
<img src="docs/images/components.png" alt="Übersicht der F-Komponenten in einem FFrame: Buttons, Schalter, Checkboxen, Segment-Steuerungen, Textfelder, ComboBox, Slider, Badges, Icons, Tooltips, Tabelle, Akkordeon, Globus und 3D-Viewer" width="100%">
</p>

| Paket | Inhalt |
|---|---|
| `fbuoyfield` | **`FBuoyField`** mit Model, Styler, Listener, `BeanInfo` und Demo |
| `fstyle` | `FTheme` als zentrale Stil-Registry, Theme-Presets, Typografie, Farb-Helfer |
| `fframe` · `fDialog` | Framelose Fenster und Dialoge mit Verlaufs-Titelleiste |
| `foptionpane` · `ffilechooser` | Meldungs- und Datei-Dialoge im F-Stil |
| `fbutton` · `ftogglebutton` · `fcheckbox` | Schaltflächen, Schalter, Tri-State-Checkbox |
| `fsegmentedcontrol` · `ftogglegroup` | Exklusive Auswahl mit gleitendem Indikator |
| `ftextfield` · `fcombobox` · `fslider` | Eingabefelder mit Floating-Label, ComboBox, Flüssigkeits-Slider |
| `flabel` · `fbadge` · `ftooltip` · `ficons` | Labels, Badges, Rich-Tooltips und 30 gemalte Icons |
| `ftable` · `fscrollpane` · `faccordion` | Tabelle, Glas-ScrollPane, Akkordeon mit Liquid-Fold |
| `fglobechart` · `fthreedviewer` | Daten-Globus und OBJ-Vorschau auf Basis des Rasterizers |
| `fcolorpalette` · `fdal` | Paletten-Editor und Datenzugriffsschicht für Oracle |
| `rayphong` | Der Software-Rasterizer selbst |

### RayPhong

Der Renderer hinter Bojenfeld, Globus und 3D-Viewer ist ein eigenständiger
Software-Rasterizer in reinem Java.

<p align="center">
<img src="docs/images/rayphong-labor.png" alt="Kugel, Würfel und Torus auf einer Bodenebene, beleuchtet von einem türkisen und einem weinroten Punktlicht mit Schatten" width="100%">
<br><sub>Szene „Labor“ aus dem RayPhong-Editor: zwei farbige Punktlichter, beide mit Shadow Map.</sub>
</p>

- **Kern** – Z-Buffer, perspektivisch korrekte Interpolation, Near-Plane-Clipping
- **Beleuchtung** – Phong-Shader mit beliebig vielen Punktlichtern
- **Schatten** – Shadow Maps mit PCF und Cascaded Shadow Maps
- **Material** – Texturen mit Mipmapping, Normal Maps, Fresnel-Reflexion
- **Geometrie** – Kugel, Würfel, Torus, Kegel, Zylinder, Ebene, OBJ-Loader, Gelände aus gestapelten Ringen
- **Wasser und Himmel** – Gerstner-Wellen, Glitzerpfad, Unterwasser-Shader, Lichtschächte, Atmosphäre, Sternenfeld
- **Werkzeug** – `RayPhongEditor`, ein Szenen-Editor mit Presets und PNG-Export

## Projektstruktur

```text
BuoyField/
├── src/com/dan/
│   ├── fbuoyfield/        FBuoyField, Model, Styler, Listener, BeanInfo
│   │   └── demo/          FBuoyFieldDemo (Hauptklasse)
│   ├── fstyle/            FTheme und Theme-Presets
│   ├── fframe/ …          übrige F-Komponenten, je ein Paket
│   └── rayphong/          Software-Rasterizer
│       ├── water/         Gerstner-Wellen, Glitzern, Unterwasser
│       ├── sky/           Atmosphäre, Sternenfeld
│       ├── texture/       Texturen und Mipmaps
│       ├── assets/        Beispiel-OBJ (Edelstein, Pyramide)
│       ├── editor/        RayPhong-Editor
│       └── demo/          Verifikations-Demos der Renderer-Phasen
├── lib/                   JDBC-Treiber und weitere JARs
├── nbproject/             NetBeans-Projektdateien
├── docs/images/           Bilder dieser README
└── build.xml              Ant-Build
```

## Hinweise

- **Schrift** – Das Theme verwendet „Segoe UI“. Fehlt sie, greift Java auf die
  Standardschrift des Systems zurück.
- **Datenbank** – `fdal` und der Paletten-Editor brauchen zur Laufzeit eine
  Oracle-Datenbank; der Treiber liegt als `lib/ojdbc11.jar` bei. Für
  `FBuoyField` und die Demo ist er nicht nötig.
- **RayPhong-Demos** – Die `Phase…Demo`-Klassen rendern ohne Fenster und
  schreiben ihre PNGs nach `build/rayphong-out/` relativ zum Arbeitsverzeichnis;
  `-Drayphong.out=<Ordner>` wählt ein anderes Ziel:

  ```bash
  java -Djava.awt.headless=true -cp build/classes com.dan.rayphong.demo.Phase1Demo
  ```

  `Phase5Demo` und das Editor-Preset „Edelstein“ laden `gem.obj` und
  `pyramid.obj` aus `src/com/dan/rayphong/assets/` über den Klassenpfad – das
  funktioniert aus NetBeans, aus dem JAR und nach einem reinen `javac`-Lauf im
  Projektordner. `IslandDemo` braucht weiterhin den Blender-Export
  `blender/island.obj`, der nicht im Repository liegt. Fehlt die Datei, endet
  die Demo mit einem Hinweis; ein anderer Ablageort lässt sich als Argument
  übergeben.
- **NetBeans-Palette** – Die Komponenten bringen `BeanInfo`-Klassen mit gemalten
  Palette-Icons mit und lassen sich aus dem gebauten JAR in die Palette
  aufnehmen.
