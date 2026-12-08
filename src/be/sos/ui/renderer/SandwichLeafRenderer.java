package be.sos.ui.renderer;

import be.sos.model.Sandwich;
import be.sos.service.SandwichService;
import be.sos.utils.I18n;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import java.awt.*;

public class SandwichLeafRenderer extends DefaultTreeCellRenderer {

    private final JPanel panelSandwich;
    private final JLabel lblNom;
    private final JLabel lblPrix;

    // Largeur totale de la ligne et largeur réservée au texte du nom
    private static final int LARGEUR_TOTALE = 280;
    private static final int LARGEUR_NOM_PX = 195;

    public SandwichLeafRenderer() {
        panelSandwich = new JPanel(new BorderLayout(10, 0));
        // Petite marge haut/bas (3px) pour aérer les lignes sur 2 étages
        panelSandwich.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));

        lblNom = new JLabel();
        lblNom.setVerticalAlignment(SwingConstants.TOP); // Aligne la 1ère ligne avec le prix

        lblPrix = new JLabel();
        lblPrix.setHorizontalAlignment(SwingConstants.RIGHT);
        lblPrix.setVerticalAlignment(SwingConstants.TOP); // Garde le prix en haut à droite
        lblPrix.setFont(lblPrix.getFont().deriveFont(Font.BOLD));

        // Utiliser CENTER pour le nom permet de bien respecter la largeur HTML
        panelSandwich.add(lblNom, BorderLayout.CENTER);
        panelSandwich.add(lblPrix, BorderLayout.EAST);
    }

    @Override
    public Component getTreeCellRendererComponent(JTree tree, Object value,
                                                  boolean selected, boolean expanded,
                                                  boolean leaf, int row, boolean hasFocus) {
        super.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, hasFocus);

        if (value instanceof DefaultMutableTreeNode node
                && node.getUserObject() instanceof Sandwich sandwich) {

            String nomComplet = sandwich.getCompleteSandwichName(I18n.getCurrentLanguage());

            // Encapsuler le texte dans un div HTML de largeur fixe force le retour à la ligne
            lblNom.setText("<html><div style='width: " + LARGEUR_NOM_PX + "px;'>" + nomComplet + "</div></html>");
            lblPrix.setText(String.format("%.2f €", sandwich.getPrice()));

            if (selected) {
                panelSandwich.setBackground(getBackgroundSelectionColor());
                lblNom.setForeground(getTextSelectionColor());
                lblPrix.setForeground(getTextSelectionColor());
            } else {
                panelSandwich.setBackground(tree.getBackground());
                lblNom.setForeground(getTextNonSelectionColor());
                lblPrix.setForeground(new Color(0, 128, 0));
            }

            // Recalculer dynamiquement la hauteur nécessaire (1, 2 ou 3 lignes) en gardant la largeur fixe
            panelSandwich.setPreferredSize(null); // Réinitialise le cache de taille
            int hauteurCalculee = panelSandwich.getPreferredSize().height;
            panelSandwich.setPreferredSize(new Dimension(LARGEUR_TOTALE, hauteurCalculee));
        }
        return panelSandwich;
    }
}