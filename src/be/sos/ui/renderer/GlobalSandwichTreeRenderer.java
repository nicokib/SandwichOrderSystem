package be.sos.ui.renderer;

import be.sos.model.Sandwich;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeCellRenderer;
import java.awt.*;

public class GlobalSandwichTreeRenderer implements TreeCellRenderer {

    private final SandwichLeafRenderer sandwichRenderer = new SandwichLeafRenderer();
    private final TypeSandwichTreeCellRenderer typeSandwichRenderer = new TypeSandwichTreeCellRenderer();

    @Override
    public Component getTreeCellRendererComponent(JTree tree, Object value,
                                                  boolean selected, boolean expanded,
                                                  boolean leaf, int row, boolean hasFocus) {

        if (value instanceof DefaultMutableTreeNode node
                && node.getUserObject() instanceof Sandwich) {
            // C'est un sandwich -> affichage 2 colonnes
            return sandwichRenderer.getTreeCellRendererComponent(
                    tree, value, selected, expanded, leaf, row, hasFocus);
        }

        // Sinon (catégorie ou racine) -> affichage simple
        return typeSandwichRenderer.getTreeCellRendererComponent(
                tree, value, selected, expanded, leaf, row, hasFocus);
    }
}