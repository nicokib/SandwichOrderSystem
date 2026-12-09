package be.sos.ui.manage;

import be.sos.config.AppContext;
import be.sos.utils.I18n;

import javax.swing.*;
import java.awt.*;

public class ManagerScreenFrame extends JFrame {
    AppContext context;

    public ManagerScreenFrame(AppContext context) {
        // Configuration de la fenêtre
        this.context = context;
        setTitle(I18n.getMessage("manager.screen"));
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centre la fenêtre à l'écran
        setLayout(new BorderLayout());

        // 1. Titre "Manager screen" en haut
        JLabel titleLabel = new JLabel(I18n.getMessage("manager.screen"), SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 0, 10));

        // 2. Panneau des boutons au centre (3 lignes, 1 colonne, espacement de 15px)
        JPanel panel = new JPanel(new GridLayout(3, 1, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 30, 50)); // Marges intérieures

        // Création des boutons
        JButton btnStatistics = new JButton(I18n.getMessage("statistics"));
        JButton btnManageSandwiches = new JButton(I18n.getMessage("manage.sandwich.list"));
        JButton btnExit = new JButton(I18n.getMessage("quit"));

        // Action du bouton "Statistics"
        btnStatistics.addActionListener(e -> {
            StatisticsFrame statsFrame = new StatisticsFrame(context);
            statsFrame.setVisible(true);
            dispose();
        });

        // Action du bouton "Manage Sandwiches"
        btnManageSandwiches.addActionListener(e -> {
            ManageSandwichesFrame sandwichesFrame = new ManageSandwichesFrame(context);
            sandwichesFrame.setVisible(true);
            dispose();
        });

        // Action du bouton "Exit"
        btnExit.addActionListener(e -> System.exit(0));

        // Ajout des boutons au panneau
        panel.add(btnStatistics);
        panel.add(btnManageSandwiches);
        panel.add(btnExit);

        // Ajout des composants à la fenêtre
        add(titleLabel, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);
    }

    // Méthode main pour tester l'affichage
    /*public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ManagerScreenFrame(null).setVisible(true);
        });
    }*/
}