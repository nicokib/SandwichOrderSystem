package be.sos.ui.manage;

import be.sos.config.AppContext;
import be.sos.model.Sandwich;
import be.sos.model.TypeSandwich;
import be.sos.service.SandwichService;
import be.sos.service.TypeSandwichService;
import be.sos.ui.renderer.GlobalSandwichTreeRenderer;
import be.sos.utils.I18n;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ManageSandwichesFrame extends JFrame {
    AppContext context;
    private final SandwichService sandwichService;

    private final JTree treeSandwiches;

    public ManageSandwichesFrame(AppContext context) {
        this.context = context;
        TypeSandwichService typeSandwichService = context.getTypeSandwichService();
        sandwichService = context.getSandwichService();


        if(context.getCurrentUser().getUser() == null)
        {
            JOptionPane.showMessageDialog(ManageSandwichesFrame.this, "User is not identified", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }


        setTitle(I18n.getMessage("manage.sandwich.list"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 350);


        // Load initial data from SandwichRepository
        List<TypeSandwich> lstTypeSandwiches = typeSandwichService.getAllTypeSandwiches();


        // Load initial data from SandwichRepository
        List<Sandwich> lstSandwiches = sandwichService.getAllSandwiches();

        DefaultMutableTreeNode racine = new DefaultMutableTreeNode(I18n.getMessage("sandwiches.menu"));
        Map<Integer, DefaultMutableTreeNode> mapTreeTypeSandwiches = new HashMap<>();
        for (TypeSandwich typeSandwich : lstTypeSandwiches) {
            DefaultMutableTreeNode node = new DefaultMutableTreeNode(typeSandwich);
            racine.add(node);
            mapTreeTypeSandwiches.put(typeSandwich.getId(), node);
        }

        for (Sandwich sandwich : lstSandwiches) {
            Integer idTypeSandwich = sandwich.getTypeSandwich().getId();
            DefaultMutableTreeNode node = new DefaultMutableTreeNode(sandwich);
            mapTreeTypeSandwiches.get(idTypeSandwich).add(node);
        }

        treeSandwiches = new JTree(racine);
        treeSandwiches.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
        treeSandwiches.setCellRenderer(new GlobalSandwichTreeRenderer());
        treeSandwiches.setRowHeight(0);

        // define Propup
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem addItem = new JMenuItem(I18n.getMessage("add.sandwich.list"));
        JMenuItem editItem = new JMenuItem(I18n.getMessage("modify.sandwich.list"));
        JMenuItem deleteItem = new JMenuItem(I18n.getMessage("delete.sandwich.list"));
        JMenuItem viewItem = new JMenuItem(I18n.getMessage("display.sandwich.list"));

        popupMenu.add(addItem);
        popupMenu.addSeparator();
        popupMenu.add(editItem);
        popupMenu.add(deleteItem);
        popupMenu.add(viewItem);

        // Listener for each popup action
        addItem.addActionListener(e -> addSandwich());

        editItem.addActionListener(e -> editSelectedSandwich());

        deleteItem.addActionListener(e -> deleteSelectedSandwich());

        viewItem.addActionListener(e -> consultSelectedSandwich());

        // Listener for the Button
        treeSandwiches.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                gererPopup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                gererPopup(e);
            }

            private void gererPopup(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    // 1. Get the path (TreePath) under the mouse cursor
                    TreePath path = treeSandwiches.getPathForLocation(e.getX(), e.getY());
                    boolean estUnSandwich = false;

                    if (path != null) {
                        // Visually select the node that was right-clicked
                        treeSandwiches.setSelectionPath(path);

                        // 2. Check that the node actually contains a Sandwich (and not a category)
                        DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
                        if (node.getUserObject() instanceof Sandwich) {
                            estUnSandwich = true;
                        }
                    } else {
                        // Clicked in an empty area: clear the selection
                        treeSandwiches.clearSelection();
                    }

                    // 3. Enable actions only if a Sandwich is targeted
                    editItem.setEnabled(estUnSandwich);
                    deleteItem.setEnabled(estUnSandwich);
                    viewItem.setEnabled(estUnSandwich);

                    // 4. Display the context menu on the JTree
                    popupMenu.show(treeSandwiches, e.getX(), e.getY());
                }
            }
        });

        // We place the element on the page (GridBagLayout)
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel titleLabel = new JLabel(I18n.getMessage("sandwiches.menu"));
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(10, 10, 5, 10);
        panel.add(titleLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 10, 5, 10);
        panel.add(new JScrollPane(treeSandwiches),gbc);

        JLabel hintLabel = new JLabel(I18n.getMessage("msg.right.click.see.actions"));
        hintLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        hintLabel.setForeground(Color.GRAY);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.0;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 10, 10, 10);
        panel.add(hintLabel, gbc);

        setContentPane(panel);

        // Empêcher la fermeture automatique
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        // Intercepter le clic sur la croix
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int choix = JOptionPane.showConfirmDialog(
                        ManageSandwichesFrame.this,
                        "Voulez-vous vraiment quitter ?",
                        "Confirmation",
                        JOptionPane.YES_NO_OPTION
                );

                if (choix == JOptionPane.YES_OPTION) {
                    new ManagerScreenFrame(context).setVisible(true);
                    dispose(); // Ferme la fenêtre proprement
                }
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }


    // Link to the "Add" action
    public void addSandwich() {
        SandwichCRUDFormDialog dialog = new SandwichCRUDFormDialog(this, SandwichCRUDFormDialog.ActionMode.ADD, null, context);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        Sandwich newSandwich = dialog.getSandwich();
        if (newSandwich != null) {

            sandwichService.addSandwich(newSandwich);

            // 1. Get the JTree model
            DefaultTreeModel model = (DefaultTreeModel) treeSandwiches.getModel();

            // 2. Find or create the branch corresponding to the sandwich category
            // (Replace getCategorie().toString() depending on your attribute type)
            TypeSandwich categorie = newSandwich.getTypeSandwich();
            DefaultMutableTreeNode brancheCible = findOrCreateBranch(model, categorie);

            // 3. Create the node for the new sandwich and insert it into the branch
            DefaultMutableTreeNode newSandwichNoeud = new DefaultMutableTreeNode(newSandwich);
            model.insertNodeInto(newSandwichNoeud, brancheCible, brancheCible.getChildCount());

            // 4. Automatically expand the branch and select the newly added sandwich
            TreePath path = new TreePath(newSandwichNoeud.getPath());
            treeSandwiches.scrollPathToVisible(path);
            treeSandwiches.setSelectionPath(path);
        }
    }

    // Link to the "Edit" action
    public void editSelectedSandwich() {
        // 1. Get the currently selected node in the JTree
        DefaultMutableTreeNode node =
                (DefaultMutableTreeNode) treeSandwiches.getLastSelectedPathComponent();

        // 2. Check that it is actually a Sandwich
        if (node != null && node.getUserObject() instanceof Sandwich selection) {

            // Store the old branch (parent) before the modification
            DefaultMutableTreeNode ancienneBranche = (DefaultMutableTreeNode) node.getParent();

            // 3. Open the edit form (blocking while the window is open)
            SandwichCRUDFormDialog dialog = new SandwichCRUDFormDialog(this, SandwichCRUDFormDialog.ActionMode.MODIFY, selection, context);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);

            if(dialog.isOkClicked()) {
                sandwichService.updateSandwich(selection);
            }


            // 4. After closing the dialog, update the JTree
            DefaultTreeModel model = (DefaultTreeModel) treeSandwiches.getModel();

            // Replace getCategorie() with the actual getter of your Sandwich class
            TypeSandwich nouvelleCategorie = selection.getTypeSandwich();

            // Check if the category has changed compared to the parent branch name
            if (ancienneBranche != null && !ancienneBranche.getUserObject().equals(nouvelleCategorie)) {

                // Find or create the new branch
                DefaultMutableTreeNode newBranch = findOrCreateBranch(model, nouvelleCategorie);

                // Move the node to the new branch
                model.removeNodeFromParent(node);
                model.insertNodeInto(node, newBranch, newBranch.getChildCount());

                // Expand the new branch and reselect the sandwich
                TreePath newSandwichChemin = new TreePath(node.getPath());
                treeSandwiches.scrollPathToVisible(newSandwichChemin);
                treeSandwiches.setSelectionPath(newSandwichChemin);

            } else {
                // The category hasn't changed: simply refresh the node's text/price
                model.nodeChanged(node);
            }
        }
    }

    private DefaultMutableTreeNode findOrCreateBranch(DefaultTreeModel model, TypeSandwich nomBranche) {
        DefaultMutableTreeNode racine = (DefaultMutableTreeNode) model.getRoot();

        // 1. Search if the branch already exists
        for (int i = 0; i < racine.getChildCount(); i++) {
            DefaultMutableTreeNode branch = (DefaultMutableTreeNode) racine.getChildAt(i);
            if (branch.getUserObject().equals(nomBranche)) {
                return branch;
            }
        }

        // 2. Is don't exist, we create the branch
        DefaultMutableTreeNode newBranch = new DefaultMutableTreeNode(nomBranche);
        model.insertNodeInto(newBranch, racine, racine.getChildCount());
        return newBranch;
    }


    // Link to the "Delete" action
    public void deleteSelectedSandwich() {
        // Get the selected node
        DefaultMutableTreeNode node =
                (DefaultMutableTreeNode) treeSandwiches.getLastSelectedPathComponent();

        // Check if the node is a sandwich node
        if (node != null && node.getUserObject() instanceof Sandwich selection) {

            int confirmation = JOptionPane.showConfirmDialog(
                    this,
                    I18n.getMessage("question.delete.sandwich", selection.getName(I18n.getCurrentLanguage())),
                    I18n.getMessage("confirmation"),
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmation == JOptionPane.YES_OPTION) {

                sandwichService.deleteSandwich(selection);

                DefaultTreeModel model = (DefaultTreeModel) treeSandwiches.getModel();

                // Backup the parent branch before remove current node
                //DefaultMutableTreeNode parentBranch = (DefaultMutableTreeNode) node.getParent();

                // 3. remove the sandwich from the branch // refresh at the screen
                model.removeNodeFromParent(node);

                // Revome parent branches is empty
                /*if (parentBranch != null && !parentBranch.isRoot() && parentBranch.getChildCount() == 0) {
                    model.removeNodeFromParent(parentBranch);
                }*/
            }
        }
    }
    public void consultSelectedSandwich() {
        // 1. Get the selected node
        DefaultMutableTreeNode node =
                (DefaultMutableTreeNode) treeSandwiches.getLastSelectedPathComponent();

        // 2. Check if the node is a sandwich node
        if (node != null && node.getUserObject() instanceof Sandwich selection) {
            SandwichCRUDFormDialog dialog = new SandwichCRUDFormDialog(this, SandwichCRUDFormDialog.ActionMode.CONSULT, selection, context);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        }
    }

    /*public static void main(String[] args) {
        SwingUtilities.invokeLater(ManageSandwichesFrame::new);
    }*/
}