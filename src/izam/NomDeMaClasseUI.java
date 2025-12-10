package izam;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Interface Java Swing au style "Discord" (layout 3 colonnes) sans logique métier.
 * Vous pouvez brancher vos actions existantes (import, lancer ELECTRE, etc.) sur les
 * boutons exposés en champs publics si besoin.
 */
public class NomDeMaClasseUI extends JFrame {

    // Palette Discord Style
    private static final Color BG_MAIN = Color.decode("#23272A");
    private static final Color BG_PANEL = Color.decode("#2C2F33");
    private static final Color VIOLET = Color.decode("#5865F2");
    private static final Color VIOLET_HOVER = Color.decode("#4752C4");
    private static final Color TEXT_PRIMARY = Color.decode("#FFFFFF");
    private static final Color TEXT_SECONDARY = Color.decode("#99AAB5");
    private static final Color SUCCESS = Color.decode("#43B581");
    private static final Color DANGER = Color.decode("#F04747");

    // Composants exposés (pour brancher la logique sans modifier cette classe)
    public JTable tableAlternatives;
    public JTable tableCriteres;
    public JSpinner spinnerConcordance;
    public JSpinner spinnerDiscordance;
    public JButton btnAjouterAlternative;
    public JButton btnSupprimerAlternative;
    public JButton btnAjouterCritere;
    public JButton btnSupprimerCritere;
    public JButton btnNormaliserPoids;
    public JButton btnLancerElectre;

    public NomDeMaClasseUI() {
        setTitle("ELECTRE I — Tableau de bord décisionnel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setBackground(BG_MAIN);

        // Racine
        JPanel root = new JPanel();
        root.setBackground(BG_MAIN);
        root.setBorder(new EmptyBorder(20, 20, 20, 20));
        setContentPane(root);

        // En-tête
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(VIOLET);
        header.setPreferredSize(new Dimension(0, 50));
        JLabel title = new JLabel("ELECTRE I — Tableau de bord décisionnel");
        title.setForeground(TEXT_PRIMARY);
        title.setFont(segoe(20, Font.BOLD));
        title.setBorder(new EmptyBorder(0, 16, 0, 16));
        header.add(title, BorderLayout.WEST);

        // Colonnes (Alternatives / Critères / Paramètres)
        RoundedPanel colAlternatives = new RoundedPanel(15);
        stylePanel(colAlternatives);
        RoundedPanel colCriteres = new RoundedPanel(15);
        stylePanel(colCriteres);
        RoundedPanel colParametres = new RoundedPanel(15);
        stylePanel(colParametres);

        // Section Alternatives
        JLabel altTitle = createSectionTitle("Alternatives");
        tableAlternatives = new JTable(new DefaultTableModel(new Object[]{"Intitulé"}, 0));
        styleTable(tableAlternatives);
        JScrollPane altScroll = new JScrollPane(tableAlternatives);
        altScroll.getViewport().setBackground(BG_PANEL);

        JPanel altButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        altButtons.setOpaque(false);
        btnAjouterAlternative = new RoundedButton("Ajouter", 12);
        styleSuccessButton(btnAjouterAlternative);
        btnSupprimerAlternative = new RoundedButton("Supprimer", 12);
        styleDangerButton(btnSupprimerAlternative);
        altButtons.add(btnAjouterAlternative);
        altButtons.add(btnSupprimerAlternative);

        colAlternatives.setLayout(new BorderLayout(0, 12));
        colAlternatives.add(altTitle, BorderLayout.NORTH);
        colAlternatives.add(altScroll, BorderLayout.CENTER);
        colAlternatives.add(altButtons, BorderLayout.SOUTH);

        // Section Critères
        JLabel critTitle = createSectionTitle("Critères");
        tableCriteres = new JTable(new DefaultTableModel(new Object[]{"Nom", "Poids", "Type"}, 0));
        styleTable(tableCriteres);
        JScrollPane critScroll = new JScrollPane(tableCriteres);
        critScroll.getViewport().setBackground(BG_PANEL);

        JPanel critButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        critButtons.setOpaque(false);
        btnAjouterCritere = new RoundedButton("Ajouter", 12);
        styleSuccessButton(btnAjouterCritere);
        btnSupprimerCritere = new RoundedButton("Supprimer", 12);
        styleDangerButton(btnSupprimerCritere);
        btnNormaliserPoids = new RoundedButton("Normaliser poids", 12);
        styleButton(btnNormaliserPoids);
        critButtons.add(btnAjouterCritere);
        critButtons.add(btnSupprimerCritere);
        critButtons.add(btnNormaliserPoids);

        colCriteres.setLayout(new BorderLayout(0, 12));
        colCriteres.add(critTitle, BorderLayout.NORTH);
        colCriteres.add(critScroll, BorderLayout.CENTER);
        colCriteres.add(critButtons, BorderLayout.SOUTH);

        // Section Paramètres
        JLabel paramTitle = createSectionTitle("Paramètres");
        JPanel paramsForm = new JPanel(new GridBagLayout());
        paramsForm.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblC = createLabel("Seuil de concordance (c)");
        JLabel lblD = createLabel("Seuil de discordance (d)");
        spinnerConcordance = new JSpinner(new SpinnerNumberModel(0.60, 0.00, 1.00, 0.05));
        spinnerDiscordance = new JSpinner(new SpinnerNumberModel(0.40, 0.00, 1.00, 0.05));
        styleSpinner(spinnerConcordance);
        styleSpinner(spinnerDiscordance);

        gbc.gridx = 0; gbc.gridy = 0; paramsForm.add(lblC, gbc);
        gbc.gridx = 1; gbc.gridy = 0; paramsForm.add(spinnerConcordance, gbc);
        gbc.gridx = 0; gbc.gridy = 1; paramsForm.add(lblD, gbc);
        gbc.gridx = 1; gbc.gridy = 1; paramsForm.add(spinnerDiscordance, gbc);

        JPanel paramButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        paramButtons.setOpaque(false);
        btnLancerElectre = new RoundedButton("Lancer ELECTRE", 12);
        styleSuccessButton(btnLancerElectre);
        paramButtons.add(btnLancerElectre);

        colParametres.setLayout(new BorderLayout(0, 12));
        colParametres.add(paramTitle, BorderLayout.NORTH);
        colParametres.add(paramsForm, BorderLayout.CENTER);
        colParametres.add(paramButtons, BorderLayout.SOUTH);

        // Layout global en 3 colonnes avec GroupLayout
        GroupLayout gl = new GroupLayout(root);
        root.setLayout(gl);
        gl.setAutoCreateGaps(true);
        gl.setAutoCreateContainerGaps(true);

        gl.setHorizontalGroup(gl.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(header)
                .addGroup(gl.createSequentialGroup()
                        .addComponent(colAlternatives)
                        .addGap(20)
                        .addComponent(colCriteres)
                        .addGap(20)
                        .addComponent(colParametres))
        );

        gl.setVerticalGroup(gl.createSequentialGroup()
                .addComponent(header, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addGap(20)
                .addGroup(gl.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(colAlternatives)
                        .addComponent(colCriteres)
                        .addComponent(colParametres))
        );

        // Tailles préférées pour un bon ratio
        colAlternatives.setPreferredSize(new Dimension(360, 0));
        colCriteres.setPreferredSize(new Dimension(420, 0));
        colParametres.setPreferredSize(new Dimension(320, 0));
    }

    // ======= Style Helpers =======
    private static Font segoe(int size, int style) {
        return new Font("Segoe UI", style, size);
    }

    private JLabel createSectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(segoe(18, Font.BOLD));
        l.setForeground(TEXT_PRIMARY);
        l.setBorder(new EmptyBorder(0, 0, 8, 0));
        return l;
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(segoe(14, Font.PLAIN));
        l.setForeground(TEXT_SECONDARY);
        return l;
    }

    public void stylePanel(JPanel p) {
        p.setBackground(BG_PANEL);
        p.setBorder(new EmptyBorder(20, 20, 20, 20));
    }

    public void styleSpinner(JSpinner sp) {
        JComponent editor = sp.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JSpinner.DefaultEditor de = (JSpinner.DefaultEditor) editor;
            de.getTextField().setBackground(BG_MAIN);
            de.getTextField().setForeground(TEXT_PRIMARY);
            de.getTextField().setFont(segoe(14, Font.PLAIN));
            de.getTextField().setBorder(BorderFactory.createLineBorder(new Color(0,0,0,0)));
        }
    }

    public void styleTable(JTable t) {
        t.setBackground(BG_MAIN);
        t.setForeground(TEXT_PRIMARY);
        t.setGridColor(new Color(0,0,0,0));
        t.setShowGrid(false);
        t.setRowHeight(28);
        t.setFont(segoe(14, Font.PLAIN));
        t.setSelectionBackground(VIOLET_HOVER);
        t.setSelectionForeground(TEXT_PRIMARY);

        JTableHeader header = t.getTableHeader();
        header.setBackground(VIOLET);
        header.setForeground(TEXT_PRIMARY);
        header.setFont(segoe(14, Font.BOLD));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);

        // Rendu alterné
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setFont(segoe(14, Font.PLAIN));
                if (!isSelected) {
                    c.setBackground((row % 2 == 0) ? BG_PANEL : BG_MAIN);
                    c.setForeground(TEXT_PRIMARY);
                } else {
                    c.setBackground(VIOLET_HOVER);
                    c.setForeground(TEXT_PRIMARY);
                }
                if (c instanceof JLabel) {
                    ((JLabel) c).setBorder(new EmptyBorder(6, 8, 6, 8));
                }
                return c;
            }
        });
    }

    public void styleButton(JButton b) {
        b.setFont(segoe(14, Font.PLAIN));
        b.setForeground(TEXT_PRIMARY);
        b.setBackground(VIOLET);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        b.setFocusPainted(false);
        if (b instanceof RoundedButton) {
            ((RoundedButton) b).setHoverBackground(VIOLET_HOVER);
            ((RoundedButton) b).setBaseBackground(VIOLET);
        } else {
            b.addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { b.setBackground(VIOLET_HOVER); }
                @Override public void mouseExited(MouseEvent e) { b.setBackground(VIOLET); }
            });
        }
    }

    public void styleSuccessButton(JButton b) {
        b.setFont(segoe(14, Font.PLAIN));
        b.setForeground(TEXT_PRIMARY);
        b.setBackground(SUCCESS);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        b.setFocusPainted(false);
        if (b instanceof RoundedButton) {
            ((RoundedButton) b).setHoverBackground(SUCCESS.darker());
            ((RoundedButton) b).setBaseBackground(SUCCESS);
        } else {
            b.addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { b.setBackground(SUCCESS.darker()); }
                @Override public void mouseExited(MouseEvent e) { b.setBackground(SUCCESS); }
            });
        }
    }

    public void styleDangerButton(JButton b) {
        b.setFont(segoe(14, Font.PLAIN));
        b.setForeground(TEXT_PRIMARY);
        b.setBackground(DANGER);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        b.setFocusPainted(false);
        if (b instanceof RoundedButton) {
            ((RoundedButton) b).setHoverBackground(DANGER.darker());
            ((RoundedButton) b).setBaseBackground(DANGER);
        } else {
            b.addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { b.setBackground(DANGER.darker()); }
                @Override public void mouseExited(MouseEvent e) { b.setBackground(DANGER); }
            });
        }
    }

    // ======= Composants personnalisés =======
    public static class RoundedPanel extends JPanel {
        private final int radius;
        public RoundedPanel(int radius) {
            this.radius = radius;
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            // Ombre légère
            g2.setColor(new Color(0, 0, 0, 40));
            g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class RoundedButton extends JButton {
        private final int radius;
        private Color baseBackground;
        private Color hoverBackground;

        public RoundedButton(String text, int radius) {
            super(text);
            this.radius = radius;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
        }

        public void setBaseBackground(Color c) { this.baseBackground = c; }
        public void setHoverBackground(Color c) { this.hoverBackground = c; }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg = getModel().isRollover() && hoverBackground != null ? hoverBackground : baseBackground;
            if (bg == null) bg = getBackground();
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ======= Entrée =======
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new NomDeMaClasseUI().setVisible(true));
    }
}
