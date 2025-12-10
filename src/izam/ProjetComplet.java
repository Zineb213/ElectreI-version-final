package izam;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class ProjetComplet extends JFrame {
    // Thème Discord Style
    private final Color BG_MAIN = Color.decode("#23272A");
    private final Color BG_PANEL = Color.decode("#2C2F33");
    private final Color COULEUR_PRIMAIRE = Color.decode("#5865F2"); // Violet
    private final Color COULEUR_SECONDAIRE = Color.decode("#5865F2");
    private final Color COULEUR_SUCCES = Color.decode("#43B581");
    private final Color COULEUR_ERREUR = Color.decode("#F04747");
    private final Color COULEUR_NEUTRE = Color.decode("#99AAB5");
    private final Color TEXTE_PRINCIPAL = Color.decode("#FFFFFF");
    private final Color TEXTE_SECONDAIRE = Color.decode("#99AAB5");

    private JTabbedPane onglets;
    private JTable tableAlternatives;
    private JTable tableCriteres;
    private JTable tableMatrice;
    private JTextArea zoneResultats;
    private JSpinner spinnerConcordance;
    private JSpinner spinnerDiscordance;
    private GraphPanel panelGraphe;

    private MatricePerformances matrice;
    private ElectreI electre;

    public ProjetComplet() {
        initUI();
    }

    private void initUI() {
        setTitle("ELECTRE I – Console d’analyse multicritère");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Barre supérieure compacte (titre)
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(10, 16, 10, 16));
        header.setBackground(COULEUR_PRIMAIRE);
        JLabel titreApp = new JLabel("ELECTRE I — Tableau de bord décisionnel", SwingConstants.LEFT);
        titreApp.setForeground(TEXTE_PRINCIPAL);
        titreApp.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.add(titreApp, BorderLayout.WEST);

        // Bouton "Guide" avec menu déroulant d'aide générale
        JButton btnGuide = creerBouton("❓ Guide", COULEUR_SECONDAIRE);
        btnGuide.setBorder(new EmptyBorder(8, 16, 8, 16));
        JPopupMenu menuGuide = new JPopupMenu();
        JMenuItem miApercu = new JMenuItem("Aperçu: Comment ça marche ?");
        miApercu.addActionListener(e -> afficherGuideApercu());
        JMenuItem miEtapes = new JMenuItem("Étapes d’utilisation");
        miEtapes.addActionListener(e -> afficherGuideEtapes());
        JMenuItem miCSV = new JMenuItem("Format CSV attendu");
        miCSV.addActionListener(e -> afficherGuideCSV());
        JMenuItem miConseils = new JMenuItem("Conseils et bonnes pratiques");
        miConseils.addActionListener(e -> afficherGuideConseils());
        menuGuide.add(miApercu);
        menuGuide.add(miEtapes);
        menuGuide.add(miCSV);
        menuGuide.addSeparator();
        menuGuide.add(miConseils);
        btnGuide.addActionListener(e -> menuGuide.show(btnGuide, 0, btnGuide.getHeight()));
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightHeader.setOpaque(false);
        rightHeader.add(btnGuide);
        header.add(rightHeader, BorderLayout.EAST);

        // Barre latérale gauche
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(BG_PANEL);
        sidebar.setBorder(new EmptyBorder(16, 12, 16, 12));
        // Increase sidebar width so button text remains visible
        Dimension sidebarPref = new Dimension(280, 1);
        sidebar.setPreferredSize(sidebarPref);
        sidebar.setMinimumSize(new Dimension(260, 1));
        JLabel lblActions = new JLabel("Actions rapides");
        lblActions.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblActions.setForeground(TEXTE_PRINCIPAL);
        JButton btnOuvrir = creerBouton("Importer données", COULEUR_SECONDAIRE); btnOuvrir.addActionListener(e -> ouvrirFichier());
        JButton btnLancer = creerBouton("Exécuter ELECTRE", COULEUR_SUCCES); btnLancer.addActionListener(e -> lancerAnalyse());
        JButton btnSauver = creerBouton("Exporter résultats", COULEUR_SECONDAIRE); btnSauver.addActionListener(e -> enregistrerFichier());
        JButton btnExemple = creerBouton("Générer exemple", COULEUR_NEUTRE); btnExemple.addActionListener(e -> creerFichierExemple());
        sidebar.add(lblActions);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnOuvrir);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnLancer);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnSauver);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnExemple);
        sidebar.add(Box.createVerticalGlue());

        // Onglets
        onglets = new JTabbedPane();
        onglets.setFont(new Font("Segoe UI", Font.BOLD, 14));
        onglets.addTab("📊 Données d’entrée", creerPanneauDonnees());
        onglets.addTab("📈 Matrice des performances", creerPanneauMatrice());
        onglets.addTab("🎯 Synthèse des résultats", creerPanneauResultats());
        // Ajout onglet Graphe orienté du surclassement
        panelGraphe = new GraphPanel();
        onglets.addTab("🧭 Graphe", panelGraphe);

        setJMenuBar(creerBarreMenu());

        // Barre latérale scrollable pour éviter l'overflow
        JScrollPane sidebarScroll = new JScrollPane(sidebar);
        sidebarScroll.setBorder(null);
        sidebarScroll.getViewport().setBackground(BG_PANEL);
        sidebarScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        // Split pane
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sidebarScroll, onglets);
        split.setDividerSize(6);
        // Favor wider sidebar to keep labels readable
        split.setResizeWeight(0.25);
        // Set initial divider location to explicit pixel width
        split.setDividerLocation(300);
        split.setContinuousLayout(true);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_MAIN);
        root.add(header, BorderLayout.NORTH);
        root.add(split, BorderLayout.CENTER);
        add(root);
    }
    
    // ====== Guide / Aide générale ======
    private void afficherGuideApercu() {
        String msg = "ELECTRE I – Aperçu\n\n" +
                "Cette application aide à comparer des alternatives selon plusieurs critères.\n" +
                "Vous définissez les alternatives, les critères (avec poids et type MAX/MIN),\n" +
                "saisissez la matrice des performances, puis lancez l’analyse pour obtenir\n" +
                "les matrices de concordance/discordance, la relation de surclassement et le noyau.";
        JOptionPane.showMessageDialog(this, msg, "Aperçu", JOptionPane.INFORMATION_MESSAGE);
    }

    private void afficherGuideEtapes() {
        String msg = "Étapes d’utilisation\n\n" +
                "1) Dans l’onglet Données, ajoutez les alternatives.\n" +
                "2) Ajoutez les critères, précisez leur poids et s’ils sont à MAX ou MIN.\n" +
                "3) Allez dans Matrice, cliquez sur Actualiser, puis renseignez les valeurs.\n" +
                "4) Dans Paramètres, ajustez les seuils de concordance c et discordance d.\n" +
                "5) Cliquez Lancer ELECTRE I pour générer les résultats.\n" +
                "6) Consultez l’onglet Résultats pour le rapport, copiez/sauvegardez au besoin.";
        JOptionPane.showMessageDialog(this, msg, "Étapes", JOptionPane.INFORMATION_MESSAGE);
    }

    private void afficherGuideCSV() {
        String msg = "Format CSV attendu (import strict)\n\n" +
                "Ligne 1: Noms des critères (séparés par , ou ;)\n" +
                "Ligne 2: Types des critères (MAX/MIN)\n" +
                "Ligne 3: Poids des critères (nombres)\n" +
                "Lignes suivantes: Alternative, valeurs pour chaque critère\n\n" +
                "Exemple:\n" +
                "Coût,Qualité,Délai\n" +
                "MIN,MAX,MIN\n" +
                "0.3,0.4,0.3\n" +
                "Alternative A,10,8,5\n" +
                "Alternative B,12,9,6";
        JOptionPane.showMessageDialog(this, msg, "Format CSV", JOptionPane.INFORMATION_MESSAGE);
    }

    private void afficherGuideConseils() {
        String msg = "Conseils\n\n" +
                "• Normalisez les poids (bouton dédié) pour qu’ils somment à 1.\n" +
                "• Ajustez c et d pour calibrer la sensibilité du surclassement.\n" +
                "• Vérifiez la cohérence des unités et directions (MAX/MIN).\n" +
                "• Exportez vos résultats pour archivage et partage.";
        JOptionPane.showMessageDialog(this, msg, "Conseils", JOptionPane.INFORMATION_MESSAGE);
    }
    private JPanel creerPanelSection(String titre, JComponent contenu) {
        JPanel section = new RoundedPanel(15);
        section.setLayout(new BorderLayout(8, 8));
        section.setBackground(BG_PANEL);
        section.setBorder(new EmptyBorder(14, 14, 14, 14));
        JLabel lblTitre = new JLabel(titre);
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitre.setForeground(TEXTE_PRINCIPAL);
        section.add(lblTitre, BorderLayout.NORTH);
        section.add(contenu, BorderLayout.CENTER);
        return section;
    }

    private JMenuBar creerBarreMenu() {
        JMenuBar barreMenu = new JMenuBar();
        JMenu menuFichier = new JMenu("Fichier");
        JMenuItem itemNouveau = new JMenuItem("Nouveau projet"); itemNouveau.addActionListener(e -> nouveau());
        JMenuItem itemOuvrir = new JMenuItem("Importer depuis CSV..."); itemOuvrir.addActionListener(e -> ouvrirFichier());
        JMenuItem itemEnregistrer = new JMenuItem("Exporter vers CSV..."); itemEnregistrer.addActionListener(e -> enregistrerFichier());
        JMenuItem itemExemple = new JMenuItem("Générer un exemple..."); itemExemple.addActionListener(e -> creerFichierExemple());
        JMenuItem itemQuitter = new JMenuItem("Quitter"); itemQuitter.addActionListener(e -> System.exit(0));
        menuFichier.add(itemNouveau); menuFichier.add(itemOuvrir); menuFichier.add(itemEnregistrer);
        menuFichier.addSeparator(); menuFichier.add(itemExemple); menuFichier.addSeparator(); menuFichier.add(itemQuitter);
        JMenu menuAide = new JMenu("Aide");
        JMenuItem itemAPropos = new JMenuItem("À propos"); itemAPropos.addActionListener(e -> afficherAPropos());
        JMenuItem itemMethode = new JMenuItem("Méthode ELECTRE I"); itemMethode.addActionListener(e -> afficherAideMethode());
        menuAide.add(itemMethode); menuAide.addSeparator(); menuAide.add(itemAPropos);
        barreMenu.add(menuFichier); barreMenu.add(menuAide);
        return barreMenu;
    }

    private JComponent creerPanneauDonnees() {
        // Trois sections côte à côte: Données (Alternatives), Données (Critères), Paramètres
        JPanel panneau = new JPanel(new GridLayout(1, 3, 20, 20));
        panneau.setBackground(BG_MAIN);
        panneau.add(creerPanelSection("Liste des alternatives", creerSectionAlternatives()));
        panneau.add(creerPanelSection("Définition des critères", creerSectionCriteres()));
        panneau.add(creerPanelSection("Seuils et paramètres", creerPanneauParametres()));
        return panneau;
    }

    private JPanel creerSectionAlternatives() {
        JPanel section = new JPanel(new BorderLayout(5, 5)); section.setBackground(BG_PANEL);
        String[] colonnes = {"Intitulé de l’alternative"}; DefaultTableModel modele = new DefaultTableModel(colonnes, 0);
        tableAlternatives = new JTable(modele); tableAlternatives.setRowHeight(25);
        styleTable(tableAlternatives);
        JScrollPane scrollPane = new JScrollPane(tableAlternatives);
        scrollPane.getViewport().setBackground(BG_PANEL);
        JPanel panneauBoutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8)); panneauBoutons.setBackground(BG_PANEL);
        JButton btnAjouter = creerBouton("Ajouter", COULEUR_SUCCES); btnAjouter.addActionListener(e -> ajouterAlternative());
        JButton btnSupprimer = creerBouton("Supprimer", COULEUR_ERREUR); btnSupprimer.addActionListener(e -> supprimerAlternative());
        panneauBoutons.add(btnAjouter); panneauBoutons.add(btnSupprimer);
        section.add(panneauBoutons, BorderLayout.NORTH);
        section.add(scrollPane, BorderLayout.CENTER);
        return section;
    }

    private JPanel creerPanneauParametres() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_PANEL);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 4, 2, 4);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblC = new JLabel("Seuil de concordance (c)"); lblC.setForeground(TEXTE_SECONDAIRE); lblC.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JLabel lblD = new JLabel("Seuil de discordance (d)"); lblD.setForeground(TEXTE_SECONDAIRE); lblD.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Spinners compacts avec éditeur formaté
        spinnerConcordance = new JSpinner(new SpinnerNumberModel(0.60, 0.00, 1.00, 0.05));
        spinnerDiscordance = new JSpinner(new SpinnerNumberModel(0.40, 0.00, 1.00, 0.05));

        for (JSpinner sp : new JSpinner[]{spinnerConcordance, spinnerDiscordance}) {
            sp.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            JSpinner.NumberEditor ne = new JSpinner.NumberEditor(sp, "0.00");
            sp.setEditor(ne);
            JTextField tf = ne.getTextField();
            tf.setColumns(3);
            tf.setPreferredSize(new Dimension(60, 24));
            tf.setBackground(BG_MAIN);
            tf.setForeground(TEXTE_PRINCIPAL);
            tf.setCaretColor(TEXTE_PRINCIPAL);
        }

        gbc.gridx = 0; gbc.gridy = 0; panel.add(lblC, gbc);
        gbc.gridx = 1; gbc.gridy = 0; panel.add(spinnerConcordance, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(lblD, gbc);
        gbc.gridx = 1; gbc.gridy = 1; panel.add(spinnerDiscordance, gbc);

        // Bouton lancer
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        JButton btnLancer = creerBouton("Lancer ELECTRE I", COULEUR_SUCCES);
        btnLancer.addActionListener(e -> lancerAnalyse());
        panel.add(btnLancer, gbc);

        return panel;
    }
    
    private JPanel creerSectionCriteres() {
        JPanel section = new JPanel(new BorderLayout(5, 5));
        section.setBackground(BG_PANEL);
        String[] colonnes = {"Nom", "Poids", "Type"};
        DefaultTableModel modele = new DefaultTableModel(colonnes, 0);
        tableCriteres = new JTable(modele);
        tableCriteres.setRowHeight(25);
        styleTable(tableCriteres);
        JScrollPane scrollPane = new JScrollPane(tableCriteres);
        scrollPane.getViewport().setBackground(BG_PANEL);
        JPanel panneauBoutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8)); panneauBoutons.setBackground(BG_PANEL);
        JButton btnAjouter = creerBouton("Ajouter", COULEUR_SUCCES); btnAjouter.addActionListener(e -> ajouterCritere());
        JButton btnSupprimer = creerBouton("Supprimer", COULEUR_ERREUR); btnSupprimer.addActionListener(e -> supprimerCritere());
        JButton btnNormaliser = creerBouton("Normaliser poids", COULEUR_SECONDAIRE); btnNormaliser.addActionListener(e -> normaliserPoids());
        panneauBoutons.add(btnAjouter); panneauBoutons.add(btnSupprimer); panneauBoutons.add(btnNormaliser);
        section.add(panneauBoutons, BorderLayout.NORTH);
        section.add(scrollPane, BorderLayout.CENTER);
        return section;
    }

    private JPanel creerPanneauMatrice() {
        JPanel panneau = new JPanel(new BorderLayout(10, 10));
        panneau.setBackground(BG_PANEL);
        tableMatrice = new JTable();
        tableMatrice.setRowHeight(30);
        styleTable(tableMatrice);
        JScrollPane scrollPane = new JScrollPane(tableMatrice);
        scrollPane.getViewport().setBackground(BG_PANEL);
        JButton btnMettreAJour = creerBouton("Actualiser", COULEUR_NEUTRE);
        btnMettreAJour.addActionListener(e -> actualiserMatrice());
        JPanel panneauBouton = new JPanel(new FlowLayout(FlowLayout.LEFT)); panneauBouton.setBackground(BG_PANEL);
        JLabel titreMat = new JLabel("Matrice de performances");
        titreMat.setForeground(TEXTE_PRINCIPAL);
        titreMat.setFont(new Font("Segoe UI", Font.BOLD, 16));
        panneauBouton.add(titreMat);
        panneauBouton.add(Box.createHorizontalStrut(12));
        panneauBouton.add(btnMettreAJour);
        panneau.add(panneauBouton, BorderLayout.NORTH);
        panneau.add(scrollPane, BorderLayout.CENTER);
        return panneau;
    }


    private JComponent creerPanneauResultats() {
        JPanel panneau = new JPanel(new BorderLayout(10, 10)); panneau.setBackground(BG_PANEL);
        zoneResultats = new JTextArea(); zoneResultats.setFont(new Font("Cascadia Mono", Font.PLAIN, 12)); zoneResultats.setEditable(false);
        zoneResultats.setBackground(BG_MAIN);
        zoneResultats.setForeground(TEXTE_PRINCIPAL);
        zoneResultats.setText("Aucune analyse effectuée.\n"); JScrollPane scrollPane = new JScrollPane(zoneResultats);
        JPanel barreHaut = new JPanel(new FlowLayout(FlowLayout.LEFT)); barreHaut.setBackground(BG_PANEL);
        JLabel titreRes = new JLabel("Résultats"); titreRes.setForeground(TEXTE_PRINCIPAL); titreRes.setFont(new Font("Segoe UI", Font.BOLD, 16));
        barreHaut.add(titreRes);
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT)); boutons.setBackground(BG_PANEL);
        JButton btnCopier = creerBouton("Copier", COULEUR_SECONDAIRE); btnCopier.addActionListener(e -> copierResultats());
        JButton btnSauvegarder = creerBouton("Sauvegarder", COULEUR_PRIMAIRE); btnSauvegarder.addActionListener(e -> sauvegarderResultats());
        boutons.add(btnCopier); boutons.add(btnSauvegarder);
        JPanel top = new JPanel(new BorderLayout()); top.setBackground(Color.WHITE);
        top.add(barreHaut, BorderLayout.WEST);
        top.add(boutons, BorderLayout.EAST);
        panneau.add(top, BorderLayout.NORTH);
        panneau.add(scrollPane, BorderLayout.CENTER);
        return panneau;
    }

    // ========== ACTIONS ==========

    private void ajouterAlternative() {
        String nom = JOptionPane.showInputDialog(this, "Nom de la nouvelle alternative:");
        if (nom != null && !nom.trim().isEmpty()) {
            ((DefaultTableModel) tableAlternatives.getModel()).addRow(new Object[]{nom.trim()});
            actualiserMatrice();
        }
    }

    private void supprimerAlternative() {
        int i = tableAlternatives.getSelectedRow(); 
        if (i != -1) {
            ((DefaultTableModel) tableAlternatives.getModel()).removeRow(i);
            actualiserMatrice();
        }
    }

    private void ajouterCritere() {
        JPanel p = new JPanel(new GridLayout(3, 2, 5, 5)); 
        JTextField champNom = new JTextField();
        JSpinner champPoids = new JSpinner(new SpinnerNumberModel(0.25, 0.01, 1.0, 0.05)); 
        JComboBox<String> champType = new JComboBox<>(new String[]{"MAX", "MIN"});
        p.add(new JLabel("Nom")); p.add(champNom); 
        p.add(new JLabel("Poids")); p.add(champPoids); 
        p.add(new JLabel("Type")); p.add(champType);
        if (JOptionPane.showConfirmDialog(this, p, "Nouveau critère", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String nom = champNom.getText().trim(); 
            if (!nom.isEmpty()) {
                double poids = (Double) champPoids.getValue(); 
                String type = (String) champType.getSelectedItem();
                ((DefaultTableModel) tableCriteres.getModel()).addRow(new Object[]{nom, poids, type}); 
                actualiserMatrice();
            }
        }
    }

    private void supprimerCritere() {
        int i = tableCriteres.getSelectedRow(); 
        if (i != -1) {
            ((DefaultTableModel) tableCriteres.getModel()).removeRow(i); 
            actualiserMatrice();
        }
    }

    private void normaliserPoids() {
        DefaultTableModel m = (DefaultTableModel) tableCriteres.getModel();
        int n = m.getRowCount();
        if (n == 0) return;
        double s = 0;
        for (int i = 0; i < n; i++) s += toDouble(m.getValueAt(i, 1));
        if (s > 0) for (int i = 0; i < n; i++) m.setValueAt(toDouble(m.getValueAt(i, 1)) / s, i, 1);
    }

    private void actualiserMatrice() {
        DefaultTableModel alt = (DefaultTableModel) tableAlternatives.getModel(); 
        DefaultTableModel crit = (DefaultTableModel) tableCriteres.getModel();
        int na = alt.getRowCount(); 
        int nc = crit.getRowCount(); 
        String[] cols = new String[nc + 1]; 
        cols[0] = "Alternative";
        for (int j = 0; j < nc; j++) cols[j + 1] = (String) crit.getValueAt(j, 0);
        DefaultTableModel m = new DefaultTableModel(cols, 0);
        for (int i = 0; i < na; i++) { 
            Object[] row = new Object[nc + 1]; 
            row[0] = alt.getValueAt(i, 0); 
            for (int j = 1; j <= nc; j++) row[j] = 0.0; 
            m.addRow(row);
        }
        tableMatrice.setModel(m); 
        tableMatrice.getColumnModel().getColumn(0).setCellEditor(null);
    }

    private void lancerAnalyse() {
        try {
            matrice = construireMatriceDepuisInterface();
            String erreur = Validateur.validerMatrice(matrice);
            if (erreur != null) { 
                JOptionPane.showMessageDialog(this, erreur, "Données invalides", JOptionPane.ERROR_MESSAGE); 
                return;
            }
            double c = (Double) spinnerConcordance.getValue(); 
            double d = (Double) spinnerDiscordance.getValue();
            erreur = Validateur.validerSeuils(c, d);
            if (erreur != null) { 
                JOptionPane.showMessageDialog(this, erreur, "Seuils invalides", JOptionPane.WARNING_MESSAGE);
            }
            electre = new ElectreI(matrice, c, d); 
            electre.executer(); 
            zoneResultats.setText(electre.genererRapport());
            // Mettre à jour le graphe avec les données courantes
            if (panelGraphe != null) {
                panelGraphe.setData(electre);
            }
            JOptionPane.showMessageDialog(this, "Analyse terminée. Voir la section Résultats.", "Succès", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private MatricePerformances construireMatriceDepuisInterface() {
        List<Critere> criteres = new ArrayList<>(); 
        List<Alternative> alternatives = new ArrayList<>();
        DefaultTableModel mc = (DefaultTableModel) tableCriteres.getModel();
        for (int i = 0; i < mc.getRowCount(); i++) {
            String nom = (String) mc.getValueAt(i, 0);
            double poids = toDouble(mc.getValueAt(i, 1));
            String typeStr = (String) mc.getValueAt(i, 2);
            Critere.TypeCritere type = typeStr.equals("MAX") ? Critere.TypeCritere.MAX : Critere.TypeCritere.MIN; 
            criteres.add(new Critere(nom, poids, type));
        }
        DefaultTableModel mm = (DefaultTableModel) tableMatrice.getModel();
        for (int i = 0; i < mm.getRowCount(); i++) {
            String nom = (String) mm.getValueAt(i, 0); 
            double[] perfs = new double[criteres.size()];
            for (int j = 0; j < criteres.size(); j++) { 
                Object v = mm.getValueAt(i, j + 1); 
                perfs[j] = v instanceof Double ? (Double) v : Double.parseDouble(v.toString());
            }
            alternatives.add(new Alternative(nom, perfs));
        }
        return new MatricePerformances(alternatives, criteres);
    }

    private void nouveau() {
        if (JOptionPane.showConfirmDialog(this, "Créer un nouveau projet?", "Nouveau", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            ((DefaultTableModel) tableAlternatives.getModel()).setRowCount(0);
            ((DefaultTableModel) tableCriteres.getModel()).setRowCount(0);
            actualiserMatrice(); 
            zoneResultats.setText("Nouveau projet. Saisissez vos données.");
        }
    }

    private void ouvrirFichier() {
        JFileChooser fc = new JFileChooser(); 
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers CSV", "csv"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try { 
                File f = fc.getSelectedFile(); 
                matrice = ImportExportCSV.importerDepuisCSV(f.getAbsolutePath()); 
                chargerMatriceDansInterface(matrice);
                // Mettre en avant la matrice et rafraîchir l'affichage
                if (onglets != null) {
                    onglets.setSelectedIndex(1); // "📈 Matrice"
                }
                if (tableMatrice != null) {
                    tableMatrice.revalidate();
                    tableMatrice.repaint();
                }
                // Ouvrir/rafraîchir les fenêtres si besoin
                JOptionPane.showMessageDialog(this, "Fichier chargé", "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) { 
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void enregistrerFichier() {
        try { 
            matrice = construireMatriceDepuisInterface(); 
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers CSV", "csv")); 
            fc.setSelectedFile(new File("matrice_electre.csv"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) { 
                String chemin = fc.getSelectedFile().getAbsolutePath(); 
                if (!chemin.endsWith(".csv")) chemin += ".csv";
                ImportExportCSV.exporterVersCSV(matrice, chemin); 
                JOptionPane.showMessageDialog(this, "Fichier enregistré", "Succès", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) { 
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void creerFichierExemple() {
        JFileChooser fc = new JFileChooser(); 
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers CSV", "csv")); 
        fc.setSelectedFile(new File("exemple_electre.csv"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try { 
                String chemin = fc.getSelectedFile().getAbsolutePath(); 
                if (!chemin.endsWith(".csv")) chemin += ".csv";
                ImportExportCSV.creerFichierExemple(chemin); 
                JOptionPane.showMessageDialog(this, "Exemple créé", "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) { 
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void sauvegarderResultats() {
        if (electre == null) { 
            JOptionPane.showMessageDialog(this, "Aucune analyse.", "Info", JOptionPane.WARNING_MESSAGE); 
            return;
        }
        JFileChooser fc = new JFileChooser(); 
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers texte", "txt")); 
        fc.setSelectedFile(new File("resultats_electre.txt"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try { 
                String chemin = fc.getSelectedFile().getAbsolutePath(); 
                if (!chemin.endsWith(".txt")) chemin += ".txt";
                ImportExportCSV.sauvegarderResultats(zoneResultats.getText(), chemin); 
                JOptionPane.showMessageDialog(this, "Résultats sauvegardés", "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) { 
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void copierResultats() { 
        zoneResultats.selectAll(); 
        zoneResultats.copy(); 
        zoneResultats.select(0, 0); 
        JOptionPane.showMessageDialog(this, "Résultats copiés", "Succès", JOptionPane.INFORMATION_MESSAGE);
    }

    private void chargerMatriceDansInterface(MatricePerformances matrice) {
        DefaultTableModel alt = (DefaultTableModel) tableAlternatives.getModel(); 
        alt.setRowCount(0);
        for (Alternative a : matrice.getAlternatives()) alt.addRow(new Object[]{a.getNom()});
        DefaultTableModel crit = (DefaultTableModel) tableCriteres.getModel(); 
        crit.setRowCount(0);
        for (Critere c : matrice.getCriteres()) crit.addRow(new Object[]{c.getNom(), c.getPoids(), c.getType().toString()});
        actualiserMatrice(); 
        DefaultTableModel m = (DefaultTableModel) tableMatrice.getModel();
        for (int i = 0; i < matrice.getNombreAlternatives(); i++) 
            for (int j = 0; j < matrice.getNombreCriteres(); j++) 
                m.setValueAt(matrice.getPerformance(i, j), i, j + 1);
    }


    private void afficherAPropos() { 
        JOptionPane.showMessageDialog(this, "ELECTRE I — Projet Unifié Complet", "À propos", JOptionPane.INFORMATION_MESSAGE);
    }

    private void afficherAideMethode() { 
        JOptionPane.showMessageDialog(this, "Voir README pour détails de la méthode.", "Méthode ELECTRE I", JOptionPane.INFORMATION_MESSAGE);
    }

    private JButton creerBouton(String texte, Color couleur) {
        JButton bouton = new JButton(texte);
        bouton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        bouton.setBackground(couleur);
        // Texte noir sur tous les boutons
        bouton.setForeground(Color.BLACK);
        bouton.setFocusPainted(false);
        bouton.setBorder(new EmptyBorder(10, 20, 10, 20));
        bouton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        bouton.setOpaque(true);
        bouton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { bouton.setBackground(couleur.darker()); }
            public void mouseExited(MouseEvent e) { bouton.setBackground(couleur); }
        });
        return bouton;
    }

    private void styleTable(JTable t) {
        t.setBackground(BG_MAIN);
        t.setForeground(TEXTE_PRINCIPAL);
        t.setGridColor(new Color(0,0,0,0));
        t.setShowGrid(false);
        t.setRowHeight(28);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        t.setSelectionBackground(COULEUR_PRIMAIRE.darker());
        t.setSelectionForeground(TEXTE_PRINCIPAL);
        JTableHeader header = t.getTableHeader();
        if (header != null) {
            header.setBackground(COULEUR_PRIMAIRE);
            header.setForeground(TEXTE_PRINCIPAL);
            header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        }
        t.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                if (!isSelected) {
                    c.setBackground((row % 2 == 0) ? BG_PANEL : BG_MAIN);
                    c.setForeground(TEXTE_PRINCIPAL);
                } else {
                    c.setBackground(COULEUR_PRIMAIRE.darker());
                    c.setForeground(TEXTE_PRINCIPAL);
                }
                return c;
            }
        });
    }

    // Panneau arrondi léger pour les sections
    static class RoundedPanel extends JPanel {
        private final int radius;
        RoundedPanel(int radius) { this.radius = radius; setOpaque(false); }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.setColor(new Color(0, 0, 0, 40));
            g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static Color tinter(Color c, double factor) {
        int r = (int)Math.min(255, c.getRed() * factor);
        int g = (int)Math.min(255, c.getGreen() * factor);
        int b = (int)Math.min(255, c.getBlue() * factor);
        return new Color(r, g, b);
    }

    

    // ========== CLASSES INTERNES ==========

    static class Alternative {
        private final String nom;
        private final double[] performances;

        Alternative(String nom, double[] performances) {
            this.nom = nom;
            this.performances = performances.clone();
        }

        String getNom() { return nom; }
        double getPerformance(int i) { return performances[i]; }
        void setPerformance(int i, double v) { performances[i] = v; }
        int getNombreCriteres() { return performances.length; }
        double[] getPerformances() { return performances.clone(); }
    }

    static class Critere {
        enum TypeCritere { MAX, MIN }
        private final String nom;
        private double poids;
        private final TypeCritere type;

        Critere(String nom, double poids, TypeCritere type) {
            this.nom = nom;
            this.poids = poids;
            this.type = type;
        }

        String getNom() { return nom; }
        double getPoids() { return poids; }
        void setPoids(double p) { poids = p; }
        TypeCritere getType() { return type; }
        boolean estAMaximiser() { return type == TypeCritere.MAX; }
    }

    static class MatricePerformances {
        private final List<Alternative> alternatives;
        private final List<Critere> criteres;

        MatricePerformances(List<Alternative> alternatives, List<Critere> criteres) {
            this.alternatives = alternatives;
            this.criteres = criteres;
        }

        List<Alternative> getAlternatives() { return alternatives; }
        List<Critere> getCriteres() { return criteres; }
        int getNombreAlternatives() { return alternatives.size(); }
        int getNombreCriteres() { return criteres.size(); }
        double getPerformance(int i, int j) { return alternatives.get(i).getPerformance(j); }
    }

    static class ElectreI {
        private final MatricePerformances m;
        private final double c;
        private final double d;
        private double[][] normalisee;
        private double[][] concordance;
        private double[][] discordance;
        private boolean[][] surclassement;
        private List<Alternative> noyau;

        ElectreI(MatricePerformances m, double c, double d) {
            this.m = m;
            this.c = c;
            this.d = d;
            int n = m.getNombreAlternatives();
            this.normalisee = new double[n][m.getNombreCriteres()];
            this.concordance = new double[n][n];
            this.discordance = new double[n][n];
            this.surclassement = new boolean[n][n];
            this.noyau = new ArrayList<>();
        }

        void executer() {
            normaliserMatrice();
            calculerConcordance();
            calculerDiscordance();
            determinerSurclassement();
            determinerNoyau();
        }

        private void normaliserMatrice() {
            int na = m.getNombreAlternatives();
            int nc = m.getNombreCriteres();
            for (int j = 0; j < nc; j++) {
                Critere crit = m.getCriteres().get(j);
                double min = Double.MAX_VALUE, max = Double.MIN_VALUE;
                for (int i = 0; i < na; i++) {
                    double v = m.getPerformance(i, j);
                    if (v < min) min = v;
                    if (v > max) max = v;
                }
                double etendue = (max - min == 0) ? 1 : (max - min);
                for (int i = 0; i < na; i++) {
                    double v = m.getPerformance(i, j);
                    normalisee[i][j] = crit.estAMaximiser() ? (v - min) / etendue : (max - v) / etendue;
                }
            }
        }

        private void calculerConcordance() {
            int n = m.getNombreAlternatives();
            int mc = m.getNombreCriteres();
            // Normaliser les poids pour que la somme vaille 1
            double[] w = new double[mc];
            double sumW = 0.0;
            for (int j = 0; j < mc; j++) { w[j] = m.getCriteres().get(j).getPoids(); sumW += w[j]; }
            if (sumW > 0) { for (int j = 0; j < mc; j++) w[j] /= sumW; }
            for (int i = 0; i < n; i++) {
                for (int k = 0; k < n; k++) {
                    if (i == k) { concordance[i][k] = 0; continue; }
                    double somme = 0;
                    for (int j = 0; j < mc; j++) {
                        // Concordance: compter les critères où i est au moins aussi bon que k
                        // Utiliser une petite tolérance pour éviter les artefacts numériques
                        if (normalisee[i][j] + 1e-9 >= normalisee[k][j]) {
                            somme += w[j];
                        }
                    }
                    concordance[i][k] = somme;
                }
            }
        }

        private void calculerDiscordance() {
            int n = m.getNombreAlternatives();
            int mc = m.getNombreCriteres();
            for (int i = 0; i < n; i++) {
                for (int k = 0; k < n; k++) {
                    if (i == k) { discordance[i][k] = 0; continue; }
                    double maxDisc = 0;
                    for (int j = 0; j < mc; j++) {
                        // Discordance calculée sur la matrice originale, avec direction du critère
                        double min = Double.MAX_VALUE, max = Double.MIN_VALUE;
                        for (int r = 0; r < n; r++) {
                            double v = m.getPerformance(r, j);
                            if (v < min) min = v;
                            if (v > max) max = v;
                        }
                        double etendue = max - min;
                        if (etendue == 0) etendue = 1; // éviter division par 0

                        double vi = m.getPerformance(i, j);
                        double vk = m.getPerformance(k, j);
                        double diff;
                        if (m.getCriteres().get(j).estAMaximiser()) {
                            // MAX: vk > vi pénalise i par rapport à k
                            diff = vk - vi;
                        } else {
                            // MIN: vi > vk pénalise i (car plus grand est pire)
                            diff = vi - vk;
                        }
                        if (diff > 0) {
                            double djk = diff / etendue;
                            if (djk > maxDisc) maxDisc = djk;
                        }
                    }
                    discordance[i][k] = maxDisc;
                }
            }
        }

        private void determinerSurclassement() {
            int n = m.getNombreAlternatives();
            for (int i = 0; i < n; i++) {
                for (int k = 0; k < n; k++) {
                    if (i == k) { surclassement[i][k] = false; continue; }
                    surclassement[i][k] = (concordance[i][k] >= c) && (discordance[i][k] <= d);
                }
            }
        }

        private void determinerNoyau() {
            int n = m.getNombreAlternatives();
            for (int i = 0; i < n; i++) {
                boolean dansNoyau = true;
                for (int k = 0; k < n; k++) {
                    if (surclassement[k][i]) { dansNoyau = false; break; }
                }
                if (dansNoyau) noyau.add(m.getAlternatives().get(i));
            }
        }

        String genererRapport() {
            StringBuilder sb = new StringBuilder();
            sb.append("=== RAPPORT ELECTRE I ===\n\n");
            sb.append("Alternatives: ").append(m.getNombreAlternatives()).append("\n");
            sb.append("Critères: ").append(m.getNombreCriteres()).append("\n");
            sb.append("Seuils: c=").append(c).append(", d=").append(d).append("\n\n");

            // Matrice normalisée
            sb.append("Matrice normalisée (0..1)\n");
            sb.append(formaterMatriceNormalisee()).append("\n");

            // Matrice de concordance
            sb.append("Matrice de concordance\n");
            sb.append(formaterMatrice(concordance)).append("\n");

            // Matrice de discordance
            sb.append("Matrice de discordance\n");
            sb.append(formaterMatrice(discordance)).append("\n");

            // Relation de surclassement
            sb.append("Relation de surclassement (true = i surclasse k)\n");
            sb.append(formaterSurclassement()).append("\n");

            sb.append("NOYAU (Meilleures alternatives):\n");
            for (Alternative a : noyau) sb.append("  - ").append(a.getNom()).append("\n");
            if (noyau.isEmpty()) sb.append("  (Aucune alternative dans le noyau)\n");
            return sb.toString();
        }

        // Expositions pour le graphe
        List<Alternative> getAlternatives() { return m.getAlternatives(); }
        boolean[][] getSurclassement() { return surclassement; }
        List<Alternative> getNoyau() { return noyau; }

        private String formaterMatriceNormalisee() {
            StringBuilder sb = new StringBuilder();
            int na = m.getNombreAlternatives();
            int nc = m.getNombreCriteres();
            // en-têtes colonnes = noms des critères
            sb.append(String.format("%-18s", ""));
            for (int j = 0; j < nc; j++) sb.append(String.format("%12s", m.getCriteres().get(j).getNom()));
            sb.append("\n");
            for (int i = 0; i < na; i++) {
                sb.append(String.format("%-18s", m.getAlternatives().get(i).getNom()));
                for (int j = 0; j < nc; j++) sb.append(String.format("%12.4f", normalisee[i][j]));
                sb.append("\n");
            }
            return sb.toString();
        }

        private String formaterMatrice(double[][] mat) {
            StringBuilder sb = new StringBuilder();
            int na = m.getNombreAlternatives();
            // en-têtes colonnes = alternatives
            sb.append(String.format("%-18s", ""));
            for (int k = 0; k < na; k++) sb.append(String.format("%12s", m.getAlternatives().get(k).getNom()));
            sb.append("\n");
            for (int i = 0; i < na; i++) {
                sb.append(String.format("%-18s", m.getAlternatives().get(i).getNom()));
                for (int k = 0; k < na; k++) sb.append(String.format("%12.4f", mat[i][k]));
                sb.append("\n");
            }
            return sb.toString();
        }

        private String formaterSurclassement() {
            StringBuilder sb = new StringBuilder();
            int na = m.getNombreAlternatives();
            sb.append(String.format("%-18s", ""));
            for (int k = 0; k < na; k++) sb.append(String.format("%12s", m.getAlternatives().get(k).getNom()));
            sb.append("\n");
            for (int i = 0; i < na; i++) {
                sb.append(String.format("%-18s", m.getAlternatives().get(i).getNom()));
                for (int k = 0; k < na; k++) sb.append(String.format("%12s", surclassement[i][k] ? "true" : "false"));
                sb.append("\n");
            }
            return sb.toString();
        }
    }

    // ===== Graphe orienté du surclassement =====
    static class GraphPanel extends JPanel {
        private ElectreI electre;

        GraphPanel() {
            setBackground(Color.WHITE);
        }

        void setData(ElectreI e) {
            this.electre = e;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (electre == null || electre.getAlternatives() == null || electre.getAlternatives().isEmpty()) {
                g2.setColor(Color.DARK_GRAY);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                g2.drawString("Aucun graphe à afficher. Lancez l'analyse.", 20, 30);
                g2.dispose();
                return;
            }

            List<Alternative> alts = electre.getAlternatives();
            boolean[][] S = electre.getSurclassement();
            List<Alternative> noyau = electre.getNoyau();

            int n = alts.size();
            int w = getWidth();
            int h = getHeight();
            int margin = 60;
            int radius = 26;

            // Disposer les nœuds en cercle
            double cx = w / 2.0;
            double cy = h / 2.0;
            double R = Math.max(100, Math.min(w, h) / 2.0 - margin);

            Point[] pos = new Point[n];
            for (int i = 0; i < n; i++) {
                double ang = -Math.PI / 2 + i * (2 * Math.PI / n);
                int x = (int) (cx + R * Math.cos(ang));
                int y = (int) (cy + R * Math.sin(ang));
                pos[i] = new Point(x, y);
            }

            // Dessiner les arêtes orientées avec flèches
            g2.setStroke(new BasicStroke(2f));
            for (int i = 0; i < n; i++) {
                for (int k = 0; k < n; k++) {
                    if (i == k) continue;
                    if (S[i][k]) {
                        Point a = pos[i];
                        Point b = pos[k];
                        // Utiliser une couleur primaire fixe pour éviter la dépendance à l'instance externe
                        Color arrowColor = new Color(88, 101, 242);
                        drawArrow(g2, a.x, a.y, b.x, b.y, arrowColor);
                    }
                }
            }

            // Dessiner les nœuds (noyau en surbrillance)
            for (int i = 0; i < n; i++) {
                Alternative alt = alts.get(i);
                Point p = pos[i];
                boolean estNoyau = noyau.stream().anyMatch(a -> a.getNom().equals(alt.getNom()));
                Color fill = estNoyau ? new Color(67, 181, 129) : new Color(44, 47, 51);
                Color border = estNoyau ? new Color(48, 140, 100) : new Color(88, 101, 242);
                paintNode(g2, p.x, p.y, radius, alt.getNom(), fill, border);
            }

            g2.dispose();
        }

        private void paintNode(Graphics2D g2, int x, int y, int r, String label, Color fill, Color border) {
            int d = r * 2;
            int nx = x - r;
            int ny = y - r;
            g2.setColor(fill);
            g2.fillOval(nx, ny, d, d);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawOval(nx, ny, d, d);
            // Label (texte en noir pour meilleure lisibilité)
            g2.setColor(Color.BLACK);
            FontMetrics fm = g2.getFontMetrics(new Font("Segoe UI", Font.BOLD, 13));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            int tw = fm.stringWidth(label);
            int th = fm.getAscent();
            g2.drawString(label, x - tw / 2, y + th / 2);
        }

        private void drawArrow(Graphics2D g2, int x1, int y1, int x2, int y2, Color color) {
            g2.setColor(color);
            // Décaler pour éviter d'entrer dans les cercles
            double dx = x2 - x1;
            double dy = y2 - y1;
            double dist = Math.hypot(dx, dy);
            if (dist < 1) return;
            double ux = dx / dist;
            double uy = dy / dist;
            int r = 26; // même rayon de nœud
            int startX = (int) (x1 + ux * r);
            int startY = (int) (y1 + uy * r);
            int endX = (int) (x2 - ux * r);
            int endY = (int) (y2 - uy * r);

            g2.drawLine(startX, startY, endX, endY);

            // Tête de flèche
            double arrowSize = 10;
            double angle = Math.atan2(dy, dx);
            int ax1 = (int) (endX - arrowSize * Math.cos(angle - Math.PI / 6));
            int ay1 = (int) (endY - arrowSize * Math.sin(angle - Math.PI / 6));
            int ax2 = (int) (endX - arrowSize * Math.cos(angle + Math.PI / 6));
            int ay2 = (int) (endY - arrowSize * Math.sin(angle + Math.PI / 6));
            g2.drawLine(endX, endY, ax1, ay1);
            g2.drawLine(endX, endY, ax2, ay2);
        }
    }

    static class ImportExportCSV {
        static MatricePerformances importerDepuisCSV(String chemin) throws IOException {
            try (BufferedReader br = new BufferedReader(new FileReader(chemin))) {
                String l1 = br.readLine();
                if (l1 == null) throw new IOException("CSV vide");
                String sep = l1.contains(";") ? ";" : ",";

                // Format STRICT uniquement: noms, types (MAX/MIN), poids
                String l2 = br.readLine();
                String l3 = br.readLine();
                if (l2 == null || l3 == null) {
                    throw new IOException("CSV non conforme: attendu 3 lignes d'en-tête (noms/types/poids)");
                }
                String[] types = l2.split(sep);
                for (String t : types) {
                    String tt = t.trim().toUpperCase();
                    if (!(tt.equals("MAX") || tt.equals("MIN"))) {
                        throw new IOException("Ligne des types doit contenir uniquement MAX/MIN");
                    }
                }
                String[] noms = l1.split(sep);
                String[] poids = l3.split(sep);
                if (noms.length != types.length || noms.length != poids.length) {
                    throw new IOException("En-tête incohérente (noms/types/poids)");
                }

                List<Critere> criteres = new ArrayList<>();
                for (int j = 0; j < noms.length; j++) {
                    String nom = noms[j].trim();
                    Critere.TypeCritere type = types[j].trim().equalsIgnoreCase("MAX") ? Critere.TypeCritere.MAX : Critere.TypeCritere.MIN;
                    double pj = Double.parseDouble(poids[j].trim().replace(',', '.'));
                    criteres.add(new Critere(nom, pj, type));
                }

                List<Alternative> alternatives = new ArrayList<>();
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split(sep);
                    if (parts.length != criteres.size() + 1) {
                        throw new IOException("Nombre de valeurs incorrect: " + line);
                    }
                    String nomAlt = parts[0].trim();
                    double[] perfs = new double[criteres.size()];
                    for (int j = 0; j < criteres.size(); j++) {
                        perfs[j] = Double.parseDouble(parts[j + 1].trim().replace(',', '.'));
                    }
                    alternatives.add(new Alternative(nomAlt, perfs));
                }

                return new MatricePerformances(alternatives, criteres);
            }
        }

        static void exporterVersCSV(MatricePerformances m, String chemin) throws IOException {
            try (PrintWriter pw = new PrintWriter(new FileWriter(chemin))) {
                pw.print("Alternative");
                for (Critere c : m.getCriteres()) pw.print("," + c.getNom());
                pw.println();
                for (Alternative a : m.getAlternatives()) {
                    pw.print(a.getNom());
                    for (int j = 0; j < m.getNombreCriteres(); j++) {
                        pw.print("," + a.getPerformance(j));
                    }
                    pw.println();
                }
            }
        }

        static void creerFichierExemple(String chemin) throws IOException {
            try (PrintWriter pw = new PrintWriter(new FileWriter(chemin))) {
                pw.println("Alternative,Coût,Qualité,Délai");
                pw.println("Alternative A,10,8,5");
                pw.println("Alternative B,12,9,6");
                pw.println("Alternative C,9,7,4");
            }
        }

        static void sauvegarderResultats(String texte, String chemin) throws IOException {
            try (PrintWriter pw = new PrintWriter(new FileWriter(chemin))) {
                pw.print(texte);
            }
        }
    }

    static class Validateur {
        static String validerMatrice(MatricePerformances m) {
            if (m.getNombreAlternatives() == 0) return "Aucune alternative";
            if (m.getNombreCriteres() == 0) return "Aucun critère";
            return null;
        }

        static String validerSeuils(double c, double d) {
            if (c < 0 || c > 1 || d < 0 || d > 1) return "Seuils hors de [0,1]";
            return null;
        }
    }

    // Conversion robuste vers double pour valeurs issues des JTable
    private static double toDouble(Object v) {
        if (v == null) return 0.0;
        if (v instanceof Double) return (Double) v;
        if (v instanceof Number) return ((Number) v).doubleValue();
        String s = v.toString().trim();
        if (s.isEmpty()) return 0.0;
        // support both comma and dot decimals
        s = s.replace(',', '.');
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }
        SwingUtilities.invokeLater(() -> new ProjetComplet().setVisible(true));
    }
}