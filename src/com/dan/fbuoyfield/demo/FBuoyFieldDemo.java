package com.dan.fbuoyfield.demo;

import com.dan.fbuoyfield.DefaultFBuoyFieldModel;
import com.dan.fbuoyfield.FBuoy;
import com.dan.fbuoyfield.FBuoyField;
import com.dan.fbuoyfield.FBuoyFieldListener;
import com.dan.fbuoyfield.FBuoyFieldStyler;
import com.dan.fbuoyfield.FBuoyRhythm;
import com.dan.fframe.FFrame;
import com.dan.fstyle.FColors;
import com.dan.fstyle.FFontRole;
import com.dan.fstyle.FTheme;
import com.dan.rayphong.water.WaterSurface;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Demo für {@link FBuoyField}: ein Messbojen-Netz auf laufender See mit
 * Reglern für Seegang, Sonnenstand und Tiefgang.
 *
 * <p>Zeigt zugleich die Aufgabentrennung der Familie: Daten kommen aus dem
 * {@link DefaultFBuoyFieldModel}, das Aussehen aus einem
 * {@link FBuoyFieldStyler}, der Live-Zustand steckt in der Komponente.</p>
 *
 * @author com.dan
 */
public final class FBuoyFieldDemo {

    private FBuoyFieldDemo() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                launch();
            }
        });
    }

    private static void launch() {
        final FBuoyField field = new FBuoyField();
        field.setModel(buildModel());
        FBuoyFieldStyler.dashboard().apply(field);
        field.setAutoOrbit(false);

        field.addFBuoyFieldListener(new FBuoyFieldListener() {
            @Override
            public void fieldRendered(int triangleCount, long renderMillis) { }

            @Override
            public void buoySelected(int index, FBuoy buoy) {
                System.out.println("Ausgewählt: " + buoy);
            }

            @Override
            public void buoyHovered(int index, FBuoy buoy) { }
        });

        FFrame frame = new FFrame("FBuoyField — Bojenfeld auf bewegter See");
        frame.setPreferredFrameSize(new Dimension(1180, 760));
        frame.setComponentPaneColor(new Color(0x0D, 0x14, 0x1E));
        frame.getComponentPane().setLayout(new BorderLayout());
        frame.getComponentPane().add(field, BorderLayout.CENTER);
        frame.getComponentPane().add(buildControls(field), BorderLayout.EAST);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /** Ein fiktives Messbojen-Netz: vier Kategorien, gestaffelte Beladung, gemischte Kennungen. */
    private static DefaultFBuoyFieldModel buildModel() {
        DefaultFBuoyFieldModel m = new DefaultFBuoyFieldModel();
        m.setValueUnit("t");

        addBuoy(m, -4.6f, -4.2f, 1.2, "N-01", "Strömung", FBuoyRhythm.STEADY, "Letzte Wartung: 12.05.");
        addBuoy(m, -1.1f, -5.0f, 4.8, "N-02", "Strömung", FBuoyRhythm.ISO, "Sensor kalibriert");
        addBuoy(m, 3.2f, -4.5f, 2.1, "N-03", "Wellenhöhe", FBuoyRhythm.STEADY, null);
        addBuoy(m, 5.4f, -1.6f, 7.9, "O-01", "Wellenhöhe", FBuoyRhythm.FLASH, "Batterie 41 %");
        addBuoy(m, 2.0f, -0.4f, 3.4, "O-02", "Temperatur", FBuoyRhythm.STEADY, null);
        addBuoy(m, -0.8f, 1.1f, 9.6, "M-01", "Temperatur", FBuoyRhythm.GROUP2, "Auftrieb prüfen");
        addBuoy(m, -4.0f, 0.2f, 5.5, "W-01", "Salinität", FBuoyRhythm.FLASH, null);
        addBuoy(m, -5.2f, 3.6f, 2.8, "W-02", "Salinität", FBuoyRhythm.STEADY, null);
        addBuoy(m, -1.9f, 4.4f, 11.4, "S-01", "Strömung", FBuoyRhythm.GROUP3, "Überladung gemeldet");
        addBuoy(m, 1.6f, 5.1f, 6.2, "S-02", "Wellenhöhe", FBuoyRhythm.QUICK, "Ankerkette lose");
        addBuoy(m, 4.8f, 3.0f, 0.9, "S-03", "Temperatur", FBuoyRhythm.STEADY, null);
        addBuoy(m, 5.9f, 5.8f, 3.9, "S-04", "Salinität", FBuoyRhythm.OFF, "Keine Verbindung seit 3 d");

        return m;
    }

    private static void addBuoy(DefaultFBuoyFieldModel m, float x, float z, double value,
                                 String label, String category, FBuoyRhythm rhythm, String info) {
        FBuoy b = new FBuoy(x, z, value, label, category, rhythm);
        b.setInfo(info);
        m.add(b);
    }

    // ------------------------------------------------------------ Bedienfeld

    private static JPanel buildControls(final FBuoyField field) {
        final WaterSurface wave = field.getWaterSurface();

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 14, 16, 16));
        panel.setPreferredSize(new Dimension(250, 10));

        panel.add(header("Seegang"));
        panel.add(slider("Wellenhöhe", 0, 60, Math.round(wave.getAmplitude() * 100), new IntConsumer() {
            @Override
            public void accept(int v) {
                wave.setAmplitude(v / 100f);
                field.markDirty();
            }
        }));
        panel.add(slider("Steilheit", 0, 100, Math.round(wave.getChoppiness() * 100), new IntConsumer() {
            @Override
            public void accept(int v) {
                wave.setChoppiness(v / 100f);
                field.markDirty();
            }
        }));
        panel.add(slider("Tempo", 0, 300, Math.round(wave.getSpeed() * 100), new IntConsumer() {
            @Override
            public void accept(int v) {
                wave.setSpeed(v / 100f);
                field.markDirty();
            }
        }));
        panel.add(slider("Windrichtung", 0, 360, Math.round(wave.getWindDirection()), new IntConsumer() {
            @Override
            public void accept(int v) {
                wave.setWindDirection(v);
                field.markDirty();
            }
        }));

        panel.add(Box.createVerticalStrut(10));
        panel.add(header("Sonne"));
        panel.add(slider("Höhe", 1, 60, Math.round(field.getSunElevation()), new IntConsumer() {
            @Override
            public void accept(int v) {
                field.setSunElevation(v);
            }
        }));
        panel.add(slider("Richtung", 0, 360, Math.round(field.getSunAzimuth()), new IntConsumer() {
            @Override
            public void accept(int v) {
                field.setSunAzimuth(v);
            }
        }));
        panel.add(slider("Glitzern", 0, 300, Math.round(field.getGlitterIntensity() * 100), new IntConsumer() {
            @Override
            public void accept(int v) {
                field.setGlitterIntensity(v / 100f);
            }
        }));

        panel.add(Box.createVerticalStrut(10));
        panel.add(header("Bojen"));
        panel.add(slider("Tiefgang", 0, 200, Math.round(field.getDraftDepth() * 100), new IntConsumer() {
            @Override
            public void accept(int v) {
                field.setDraftDepth(v / 100f);
            }
        }));
        panel.add(slider("Größe", 15, 120, Math.round(field.getBuoyScale() * 100), new IntConsumer() {
            @Override
            public void accept(int v) {
                field.setBuoyScale(v / 100f);
            }
        }));

        panel.add(Box.createVerticalStrut(10));
        panel.add(header("Ansicht"));
        panel.add(check("Kamera kreist", field.isAutoOrbit(), new BoolConsumer() {
            @Override
            public void accept(boolean b) {
                field.setAutoOrbit(b);
            }
        }));
        panel.add(check("Blinklichter", field.isShowLights(), new BoolConsumer() {
            @Override
            public void accept(boolean b) {
                field.setShowLights(b);
            }
        }));
        panel.add(check("Horizont & Dunst", field.isShowHorizon(), new BoolConsumer() {
            @Override
            public void accept(boolean b) {
                field.setShowHorizon(b);
            }
        }));
        panel.add(check("Animiert", field.isAnimated(), new BoolConsumer() {
            @Override
            public void accept(boolean b) {
                field.setAnimated(b);
            }
        }));

        panel.add(Box.createVerticalStrut(10));
        panel.add(header("Preset"));
        final JComboBox<String> presets = new JComboBox<String>(
                new String[] { "dashboard", "analyst", "storm", "thumbnail" });
        presets.setAlignmentX(Component.LEFT_ALIGNMENT);
        presets.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        presets.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = (String) presets.getSelectedItem();
                if ("analyst".equals(name)) {
                    FBuoyFieldStyler.analyst().apply(field);
                } else if ("storm".equals(name)) {
                    FBuoyFieldStyler.storm().apply(field);
                } else if ("thumbnail".equals(name)) {
                    FBuoyFieldStyler.thumbnail().apply(field);
                } else {
                    FBuoyFieldStyler.dashboard().apply(field);
                }
            }
        });
        panel.add(presets);

        panel.add(Box.createVerticalGlue());
        panel.add(caption("Ziehen schwenkt, Rad zoomt, Hover zeigt Details."));
        return panel;
    }

    // ------------------------------------------------------------ Bausteine

    private interface IntConsumer { void accept(int v); }

    private interface BoolConsumer { void accept(boolean b); }

    private static JLabel header(String text) {
        FTheme t = FTheme.getInstance();
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(t.getFont(FFontRole.CAPTION).deriveFont(java.awt.Font.BOLD));
        l.setForeground(FColors.lighten(t.getPrimary(), 0.2f));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        return l;
    }

    private static JLabel caption(String text) {
        FTheme t = FTheme.getInstance();
        JLabel l = new JLabel("<html>" + text + "</html>");
        l.setFont(t.getFont(FFontRole.CAPTION));
        l.setForeground(t.getTextMuted());
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static JPanel slider(String name, int min, int max, int value, final IntConsumer sink) {
        FTheme t = FTheme.getInstance();
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JLabel label = new JLabel(name);
        label.setFont(t.getFont(FFontRole.CAPTION));
        label.setForeground(t.getTextMuted());
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSlider s = new JSlider(min, max, Math.max(min, Math.min(max, value)));
        s.setOpaque(false);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        s.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                sink.accept(((JSlider) e.getSource()).getValue());
            }
        });

        row.add(label);
        row.add(s);
        return row;
    }

    private static JCheckBox check(String name, boolean selected, final BoolConsumer sink) {
        FTheme t = FTheme.getInstance();
        JCheckBox cb = new JCheckBox(name, selected);
        cb.setOpaque(false);
        cb.setFont(t.getFont(FFontRole.CAPTION));
        cb.setForeground(t.getText());
        cb.setAlignmentX(Component.LEFT_ALIGNMENT);
        cb.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sink.accept(((JCheckBox) e.getSource()).isSelected());
            }
        });
        return cb;
    }
}
