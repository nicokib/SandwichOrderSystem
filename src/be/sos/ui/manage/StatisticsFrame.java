package be.sos.ui.manage;

import be.sos.config.AppContext;
import be.sos.repository.StatSandwich;
import be.sos.utils.I18n;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class StatisticsFrame extends JFrame {

    private final AppContext context; // Adaptez le type selon votre classe de contexte
    private final JTextArea displayArea;

    public StatisticsFrame(AppContext context) {
        this.context = context;

        // Configuration de la fenêtre
        setTitle(I18n.getMessage("statistics"));
        setSize(640, 480);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Conteneur principal du haut (Titre + Boutons empilés verticalement)
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        // 1. Titre "Statistics" en premier
        JLabel titleLabel = new JLabel(I18n.getMessage("statistics"));
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 15))); // Espace de 15px sous le titre

        // 2. Panneau pour les boutons d'action
        JPanel topPanel = new JPanel(new GridLayout(1, 3, 10, 10));

        JButton btnPricePerMonth = new JButton(I18n.getMessage("calculate.price.per.month"));
        JButton btnPopularSandwiches = new JButton(I18n.getMessage("show.popular.sandwiches"));
        JButton btnPrintReport = new JButton(I18n.getMessage("print.report"));

        topPanel.add(btnPricePerMonth);
        topPanel.add(btnPopularSandwiches);
        topPanel.add(btnPrintReport);

        headerPanel.add(topPanel);

        // Zone centrale pour afficher les listes/résultats
        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

        // Panneau inférieur pour le bouton Quitter
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 15, 15, 15));
        JButton btnQuit = new JButton(I18n.getMessage("quit"));
        bottomPanel.add(btnQuit);

        // Ajout des composants à la fenêtre
        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- GESTION DES ÉVÉNEMENTS ---

        // 1. Prix par mois
        btnPricePerMonth.addActionListener(e -> handleCalculatePricePerMonth());

        // 2. Sandwiches populaires
        btnPopularSandwiches.addActionListener(e -> handleShowPopularSandwiches());

        // 3. Imprimer un rapport
        btnPrintReport.addActionListener(e -> handlePrintReport());

        // 4. Quitter / Retour au menu Manager
        btnQuit.addActionListener(e -> {
            new ManagerScreenFrame(context).setVisible(true); // Passez 'context' si nécessaire
            dispose();
        });
    }

    private void handleCalculatePricePerMonth() {
        String yearStr = JOptionPane.showInputDialog(
                this,
                "Entrez l'année (ex: 2026) :",
                "Année",
                JOptionPane.QUESTION_MESSAGE
        );

        if (yearStr != null && !yearStr.trim().isEmpty()) {
            try {
                int year = Integer.parseInt(yearStr.trim());
                Map<Integer, Double> prices = context.getOrderService().getTotalPricePerMonth(year);

                StringBuilder sb = new StringBuilder("=== Chiffre d'affaires par mois (" + year + ") ===\n\n");
                if (prices.isEmpty()) {
                    sb.append("Aucune donnée trouvée pour cette année.");
                } else {
                    prices.forEach((month, total) -> {
                        String monthName = Month.of(month).name();
                        sb.append(String.format("%-12s : %.2f €\n", monthName, total));
                    });
                }
                displayArea.setText(sb.toString());

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Veuillez entrer une année valide.", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleShowPopularSandwiches() {
        List<StatSandwich> stats = context.getOrderService().getSandwichesStatistics();

        StringBuilder sb = new StringBuilder("=== Sandwiches les plus populaires ===\n\n");
        if (stats.isEmpty()) {
            sb.append("Aucune statistique disponible.");
        } else {
            for (StatSandwich stat : stats) {
                // Adaptez selon les getters de votre classe StatSandwich (ex: stat.toString(), stat.getName(), etc.)
                sb.append(stat.toString()).append("\n");
            }
        }
        displayArea.setText(sb.toString());
    }

    private void handlePrintReport() {
        String dateStr = JOptionPane.showInputDialog(
                this,
                "Entrez la date du rapport (AAAA-MM-JJ) :",
                LocalDate.now().toString() // Pré-rempli avec la date du jour
        );

        if (dateStr != null && !dateStr.trim().isEmpty()) {
            try {
                // Supposant que createReport attend un LocalDate (adaptez si c'est String ou java.util.Date)
                LocalDate reportDate = LocalDate.parse(dateStr.trim());
                context.getOrderService().createWordReport(reportDate);

                JOptionPane.showMessageDialog(
                        this,
                        "Le rapport pour le " + reportDate + " a été généré avec succès.",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Format de date invalide. Utilisez le format AAAA-MM-JJ.",
                        "Erreur de format",
                        JOptionPane.ERROR_MESSAGE
                );
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Erreur lors de la création du rapport : " + ex.getMessage(),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}