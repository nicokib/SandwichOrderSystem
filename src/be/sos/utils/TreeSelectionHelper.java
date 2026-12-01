package be.sos.utils;

import javax.swing.*;
import javax.swing.tree.*;
import java.util.Enumeration;

public class TreeSelectionHelper {

    public static void selectNodeByObject(JTree tree, Object targetObject) {
        if (tree == null || targetObject == null) return;

        DefaultTreeModel model = (DefaultTreeModel) tree.getModel();
        DefaultMutableTreeNode root = (DefaultMutableTreeNode) model.getRoot();
        if (root == null) return;

        Enumeration<TreeNode> nodes = root.breadthFirstEnumeration();
        while (nodes.hasMoreElements()) {
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) nodes.nextElement();

            // Plus sûr que targetObject.equals(...)
            if (java.util.Objects.equals(targetObject, node.getUserObject())) {
                TreePath path = new TreePath(node.getPath());
                tree.setSelectionPath(path);
                tree.scrollPathToVisible(path);
                return;
            }
        }
    }
}
