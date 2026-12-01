package be.sos.ui.renderer;

import be.sos.model.TypeSandwich;
import be.sos.utils.I18n;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import java.awt.*;
import java.net.URL;

public class TypeSandwichTreeCellRenderer extends DefaultTreeCellRenderer {

    public TypeSandwichTreeCellRenderer() {
        // Optionnel : personnaliser l'icône des catégories
        // setOpenIcon(new ImageIcon("dossier_ouvert.png"));
        // setClosedIcon(new ImageIcon("dossier_ferme.png"));
    }

    @Override
    public Component getTreeCellRendererComponent(JTree tree, Object value,
                                                  boolean selected, boolean expanded,
                                                  boolean leaf, int row, boolean hasFocus) {
        super.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, hasFocus);

        // Mettre le texte de la catégorie en gras
        setFont(getFont().deriveFont(Font.BOLD));

        // Optionnel : afficher le nombre de sandwichs dans cette catégorie
        if (value instanceof DefaultMutableTreeNode node && !node.isRoot()) {
            if (node.getUserObject() instanceof TypeSandwich typeSandwich) {
                //setIcon(loadIcon("/icons/type_sandwich/"+ typeSandwich.getId() +".png",24,24));
                setText(typeSandwich.getName(I18n.getCurrentLanguage()) + " (" + node.getChildCount() + " " + "sandwiches" + ")");
            }
            else {
                setText(node.getUserObject().toString());
            }
        }

        return this;
    }

    private Icon loadIcon(String path, int width, int height) {
        URL url = getClass().getResource(path);
        if (url == null) {
            System.err.println("Icône introuvable : " + path);
            return null;
        }
        Image img = new ImageIcon(url).getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }
}