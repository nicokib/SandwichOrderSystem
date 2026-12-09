package be.sos.ui.manage;

import be.sos.config.AppContext;
import be.sos.enumeration.Language;
import be.sos.model.Ingredient;
import be.sos.model.Sandwich;
import be.sos.model.TypeSandwich;
import be.sos.ui.renderer.TypeSandwichListCellRenderer;
import be.sos.utils.I18n;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class SandwichCRUDFormDialog extends JDialog {

    public enum ActionMode {
        ADD(I18n.getMessage("add.sandwich")),
        MODIFY(I18n.getMessage("modify.sandwich")),
        DELETE(I18n.getMessage("delete.sandwich")),
        CONSULT(I18n.getMessage("consult.sandwich"));

        final String titre;
        ActionMode(String titre) { this.titre = titre; }
    }

    private final AppContext context;

    private final DefaultComboBoxModel<TypeSandwich> modelTypeSandwiches= new DefaultComboBoxModel<>();
    private final JComboBox<TypeSandwich> comboTypeSandwiches = new JComboBox<>( modelTypeSandwiches );
    private final Map<Language,JTextField> txtNames = new EnumMap<>(Language.class);
    private final JTextField txtPrice = new JTextField(10);
    private final JCheckBox cruditesCheck = new JCheckBox(I18n.getMessage("label.crudities.available"));
    private final DefaultListModel<Ingredient> modelIngredients = new DefaultListModel<>();
    private final JList<Ingredient> listIngredients = new JList<>(modelIngredients);

    private Sandwich sandwich;
    private final ActionMode mode;
    private boolean okClicked = false;



    public SandwichCRUDFormDialog(Frame parent, ActionMode mode, Sandwich sandwich, AppContext context) {
        super(parent, mode.titre, true);
        this.mode = mode;
        this.sandwich = sandwich;
        this.context = context;

        buildUI();
        loadData();
        applyModeRestrictions();

        setSize(420, 460);
        setLocationRelativeTo(parent);
    }

    private void buildUI() {
        int idxRow = 0;
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 12, 6, 12);

        // Title
        JLabel lblTitre = new JLabel(mode.titre);
        lblTitre.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = idxRow; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(12, 12, 12, 12);
        panel.add(lblTitre, gbc);

        // Type Sandwiches
        gbc.gridx = 0; gbc.gridy = ++idxRow; gbc.gridwidth = 1;
        gbc.insets = new Insets(12, 12, 4, 12);
        panel.add(new JLabel(I18n.getMessage("label.sandwich.type")), gbc);

        gbc.gridx = 1; gbc.gridy = idxRow; gbc.gridwidth = 1;
        gbc.weightx = 1.0; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 12, 12, 12);
        modelTypeSandwiches.addAll(context.getTypeSandwichService().getAllTypeSandwiches());
        comboTypeSandwiches.setRenderer(new TypeSandwichListCellRenderer("-- " + I18n.getMessage("select.type.sandwich")  + " --"));
        panel.add(comboTypeSandwiches, gbc);

        // Names in different languages
        gbc.gridwidth = 1;
        gbc.insets = new Insets(5, 12, 5, 12);
        for(Language language : Language.values()) {
            gbc.gridx = 0; gbc.gridy = ++idxRow; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
            panel.add(new JLabel("Name in " + language.name() + " : "), gbc);
            gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
            txtNames.put(language, new JTextField(20));
            panel.add(txtNames.get(language), gbc);
        }

        // Price
        gbc.gridx = 0; gbc.gridy = ++idxRow; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Price :"), gbc);

        gbc.gridx = 1; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.WEST;
        panel.add(txtPrice, gbc);

        // With cruditiess (CheckBox)
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = ++idxRow;
        gbc.insets = new Insets(2, 0, 8, 0);
        cruditesCheck.setHorizontalTextPosition(SwingConstants.LEFT);
        panel.add(cruditesCheck, gbc);


        // Label List of ingredients
        gbc.gridx = 0; gbc.gridy = ++idxRow; gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 12, 4, 12);
        panel.add(new JLabel("Liste des ingrédients :"), gbc);

        // JList of ingredients
        listIngredients.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setupIngredientsPopup();

        gbc.gridx = 0; gbc.gridy = ++idxRow; gbc.gridwidth = 2;
        gbc.weightx = 1.0; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 12, 12, 12);
        panel.add(new JScrollPane(listIngredients), gbc);

        // Buttons OK / Cancel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton btnOk = new JButton("OK");
        JButton btnCancel = new JButton("Cancel");

        btnOk.addActionListener(e -> onOk());
        btnCancel.addActionListener(e -> {
            new ManagerScreenFrame(context).setVisible(true); // Passez 'context' si nécessaire
            dispose();
        });

        btnPanel.add(btnOk);
        btnPanel.add(btnCancel);

        gbc.gridx = 0; gbc.gridy = ++idxRow; gbc.gridwidth = 2;
        gbc.weightx = 0; gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 12, 12, 12);
        panel.add(btnPanel, gbc);

        setContentPane(panel);
    }

    private void setupIngredientsPopup() {
        JPopupMenu popup = new JPopupMenu();
        JMenuItem itemAdd = new JMenuItem(I18n.getMessage("add"));
        JMenuItem itemEdit = new JMenuItem(I18n.getMessage("modify"));
        JMenuItem itemDelete = new JMenuItem(I18n.getMessage("delete"));

        popup.add(itemAdd);
        popup.add(itemEdit);
        popup.add(itemDelete);

        itemAdd.addActionListener(e -> addIngredient());
        itemEdit.addActionListener(e -> editSelectedIngredient());
        itemDelete.addActionListener(e -> deleteSelectedIngredient());


        listIngredients.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { showPopup(e); }
            @Override
            public void mouseReleased(MouseEvent e) { showPopup(e); }

            private void showPopup(MouseEvent e) {
                if (mode == ActionMode.DELETE) return; // Disabled in Delete mode

                if (e.isPopupTrigger()) {
                    int idx = listIngredients.locationToIndex(e.getPoint());
                    if (idx != -1 && listIngredients.getCellBounds(idx, idx).contains(e.getPoint())) {
                        listIngredients.setSelectedIndex(idx);
                    } else {
                        listIngredients.clearSelection();
                    }
                    boolean selected = !listIngredients.isSelectionEmpty();
                    itemEdit.setEnabled(selected);
                    itemDelete.setEnabled(selected);
                    popup.show(listIngredients, e.getX(), e.getY());
                }
            }
        });
    }

    private void loadData() {

        if(mode != ActionMode.ADD) {
            if (sandwich != null) {
                comboTypeSandwiches.setSelectedItem(sandwich.getTypeSandwich());
                for (Language language : Language.values()) {
                    txtNames.get(language).setText(sandwich.getName(language));
                }
                txtPrice.setText(String.valueOf(sandwich.getPrice()));
                cruditesCheck.setSelected(sandwich.isCruditiesOptionAvailable());
                if (sandwich.getIngredients() != null) {
                    for (Ingredient ing : sandwich.getIngredients()) {
                        modelIngredients.addElement(ing);
                    }
                }
            }
            else {
                JOptionPane.showMessageDialog(this, I18n.getMessage("error.mode.sandwich.should.be.filled", mode.titre));
            }
        }
    }

    private void applyModeRestrictions() {
        boolean isEditable = (mode != ActionMode.DELETE);
        for(Language language : Language.values()){
            txtNames.get(language).setEditable(isEditable);
        }
        txtPrice.setEditable(isEditable);
    }

    private void addIngredient() {
        IngredientCRUDFormDialog dialog = new IngredientCRUDFormDialog(null, IngredientCRUDFormDialog.ActionMode.ADD, null);
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);

        Ingredient nouveau = dialog.getIngredient();
        if (nouveau != null) {
            modelIngredients.addElement(nouveau);
        }

    }

    // Link to the "Edit" action
    public void editSelectedIngredient() {

        int index = listIngredients.getSelectedIndex();
        if (index != -1) {
            Ingredient selection = modelIngredients.get(index);
            IngredientCRUDFormDialog dialog = new IngredientCRUDFormDialog(null, IngredientCRUDFormDialog.ActionMode.MODIFY, selection);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
            listIngredients.repaint();
        }
    }

    public void deleteSelectedIngredient() {
        int idx = listIngredients.getSelectedIndex();
        if (idx != -1) {
            modelIngredients.remove(idx);
        }
    }

    private void onOk() {
        if (mode == ActionMode.DELETE) {
            okClicked = true;
            new ManagerScreenFrame(context).setVisible(true);
            dispose();
            return;
        }

        if(comboTypeSandwiches.getSelectedItem() == null){
            JOptionPane.showMessageDialog(this, I18n.getMessage("warning.sandwich.type.mandatory"));
            return;
        }

        TypeSandwich selectedTypeSandwich = (TypeSandwich)comboTypeSandwiches.getSelectedItem();


        Map<Language, String> names = new EnumMap<>(Language.class);
        for(Language language : Language.values()) {
            names.put(language, txtNames.get(language).getText().trim());
        }

        String priceText = txtPrice.getText().trim().replace(",", ".");

        if (names.containsValue("") || priceText.isEmpty()) {
            JOptionPane.showMessageDialog(this, I18n.getMessage("warning.all.msg.mandatory"));
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, I18n.getMessage("error.invalid.price"));
            return;
        }

        boolean cruditesAvailable = cruditesCheck.isSelected();

        List<Ingredient> ings = new ArrayList<>();
        for (int i = 0; i < modelIngredients.size(); i++) {
            ings.add(modelIngredients.get(i));
        }

        if (mode == ActionMode.ADD) {
            sandwich = new Sandwich(null,names,selectedTypeSandwich,price,cruditesAvailable, ings);
        } else if (mode == ActionMode.MODIFY) {
            sandwich.setTypeSandwich(selectedTypeSandwich);
            for(Language language : Language.values()) {
                sandwich.setName(language, names.get(language));
            }
            sandwich.setPrice(price);
            sandwich.setCruditiesOptionAvailable(cruditesAvailable);
            sandwich.setIngredients(ings);
        }

        okClicked = true;
        new ManagerScreenFrame(context).setVisible(true); // Passez 'context' si nécessaire
        dispose();
    }

    public boolean isOkClicked() { return okClicked; }
    public Sandwich getSandwich() { return sandwich; }

    /*public static void main(String[] args) {
        // Applies the operating system's visual style
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            // Test 1: ADD mode (ingredient is null)
            SandwichCRUDFormDialog dialog = new SandwichCRUDFormDialog(null, SandwichCRUDFormDialog.ActionMode.ADD, null);
            dialog.setVisible(true); // Blocks execution until the dialog is closed

            // Vérification après fermeture
            if (dialog.isOkClicked()) {
                System.out.println("Action validée !");
            } else {
                System.out.println("Action annulée.");
            }

            // Cleanly terminates the test program
            System.exit(0);
        });
    }*/
}