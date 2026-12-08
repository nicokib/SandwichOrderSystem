package be.sos.ui;

import be.sos.config.AppContext;
import be.sos.enumeration.BreadType;
import be.sos.model.Sandwich;
import be.sos.model.SandwichWithOptions;
import be.sos.model.TypeSandwich;
import be.sos.service.SandwichService;
import be.sos.service.TypeSandwichService;
import be.sos.ui.renderer.GlobalSandwichTreeRenderer;
import be.sos.utils.I18n;
import be.sos.utils.TreeSelectionHelper;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeSelectionModel;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SandwichesPanel extends JPanel {

    AppContext context;
    private final TypeSandwichService typeSandwichService;
    private final SandwichService sandwichService;

    private final JTree treeSandwiches;
    private final JCheckBox cruditesCheck;
    private final JComboBox<BreadType> comboBreadType;

    public SandwichesPanel(String title, AppContext context) {
        this.context = context;
        typeSandwichService = context.getTypeSandwichService();
        sandwichService = context.getSandwichService();

        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int idxRow = 0;

        // Title
        JLabel lblTitre = new JLabel(title);
        lblTitre.setFont(new Font("SansSerif", Font.BOLD, 12));
        gbc.gridx = 0; gbc.gridy = idxRow; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(12, 12, 12, 12);
        add(lblTitre, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(5, 12, 5, 12);

        // Label "Sandwiches :"
        gbc.gridy = ++idxRow;
        gbc.insets = new Insets(0, 0, 2, 0);
        add(new JLabel("Liste des sandwichs :"), gbc);

        //  TreeView in a JScrollPane
        gbc.gridy = ++idxRow;
        gbc.insets = new Insets(2, 0, 10, 0);
        gbc.weighty = 1.0; // Permet au JTree d'occuper tout l'espace vertical disponible
        gbc.fill = GridBagConstraints.BOTH;

        // Load initial data from SandwichRepository
        java.util.List<TypeSandwich> lstTypeSandwiches = typeSandwichService.getAllTypeSandwiches();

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
        add(new JScrollPane(treeSandwiches),gbc);

        // With cruditiess (CheckBox)
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = ++idxRow;
        gbc.insets = new Insets(2, 0, 8, 0);
        cruditesCheck = new JCheckBox(I18n.getMessage("label.with.crudities"));
        cruditesCheck.setHorizontalTextPosition(SwingConstants.LEFT);
        add(cruditesCheck, gbc);

        // Bread type (ComboBox)
        gbc.gridy = ++idxRow;
        gbc.insets = new Insets(2, 0, 0, 0);
        gbc.gridx = 0;
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.add(new JLabel(I18n.getMessage("label.breadtype")), BorderLayout.WEST);
        comboBreadType = new JComboBox<>(BreadType.values());
        panel.add(comboBreadType, BorderLayout.CENTER);
        add(panel, gbc);




        // 2. Définir comment chaque élément doit être affiché
        comboBreadType.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof BreadType bread) {
                    setText(bread.getDisplayName(I18n.getCurrentLanguage()));
                }
                return this;
            }
        });




        treeSandwiches.addTreeSelectionListener(e -> {
            // Retrieve the selected node
            DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) treeSandwiches.getLastSelectedPathComponent();

            // Always check for null (triggered if the user deselects)
            if (selectedNode == null) {
                return;
            }

            // Retrieve the object stored in the node
            Object userObject = selectedNode.getUserObject();

            // Example 1: Check whether it is a leaf (terminal element) or a branch
            if (selectedNode.isLeaf()) {
                if (userObject instanceof Sandwich sandwich) {
                    if(sandwich.isCruditiesOptionAvailable()) {
                        cruditesCheck.setEnabled(true);
                    }
                    else {
                        cruditesCheck.setEnabled(false);
                        cruditesCheck.setSelected(false);
                    }
                }
            }
        });
    }

    public void setSandwich(SandwichWithOptions sandwich) {
        Sandwich sandwichTemp = new Sandwich(sandwich.getId(),
                sandwich.getNames(),
                sandwich.getTypeSandwich(),
                sandwich.getPrice(),
                sandwich.isCruditiesOptionAvailable(),
                sandwich.getIngredients());
        TreeSelectionHelper.selectNodeByObject(treeSandwiches, sandwichTemp);
        cruditesCheck.setSelected(sandwich.isCrudities());
        comboBreadType.setSelectedItem(sandwich.getBreadType());
    }

    public SandwichWithOptions getSandwich() { return generateSandwich(); }

    private SandwichWithOptions generateSandwich() {
        // Retrieve the selected node
        DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) treeSandwiches.getLastSelectedPathComponent();

        // Always check for null (triggered if the user deselects)
        if (selectedNode == null) {
            return null;
        }

        // Retrieve the object stored in the node
        Object userObject = selectedNode.getUserObject();
        if (userObject instanceof Sandwich sandwich) {
            boolean crudities = cruditesCheck.isSelected();
            BreadType breadType =  (BreadType)comboBreadType.getSelectedObjects()[0];
            return new SandwichWithOptions(sandwich, crudities, breadType);
        }
        return null;
    }


    // Method main to test the JPanel
    /*public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Test ui.SandwichesPanel");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new SandwichesPanel("model.Sandwich"));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }*/
}