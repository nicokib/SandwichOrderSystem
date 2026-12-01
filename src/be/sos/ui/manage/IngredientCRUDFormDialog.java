package be.sos.ui.manage;

import be.sos.enumeration.Language;
import be.sos.model.Ingredient;
import be.sos.utils.I18n;

import javax.swing.*;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

public class IngredientCRUDFormDialog extends JDialog {

    public enum ActionMode {
        ADD("Ajouter un ingrédient"),
        MODIFY("Modifier un ingrédient"),
        DELETE("Supprimer un ingrédient");

        final String titre;
        ActionMode(String titre) { this.titre = titre; }
    }

    private final Map<Language,JTextField> txtNames = new EnumMap<>(Language.class);

    private Ingredient ingredient;
    private final ActionMode mode;
    private boolean okClicked = false;

    public IngredientCRUDFormDialog(Frame parent, ActionMode mode, Ingredient ingredient) {
        super(parent, mode.titre, true);
        this.mode = mode;
        this.ingredient = ingredient;

        buildUI();
        loadData();
        applyModeRestrictions();

        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    private void buildUI() {
        int idxRow = 0;
        // Desgin the screen with labels and text fields for ingredient properties
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 12, 6, 12);

        // Title (Row 0)
        JLabel lblTitre = new JLabel(mode.titre);
        lblTitre.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = idxRow; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(12, 12, 14, 12);
        panel.add(lblTitre, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 12, 6, 12);

        // Names in different language
        for(Language language : Language.values()) {
            gbc.gridx = 0; gbc.gridy = ++idxRow; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
            panel.add(new JLabel("Name in " + language.name() + " : "), gbc);
            gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
            txtNames.put(language, new JTextField(20));
            panel.add(txtNames.get(language), gbc);
        }

        // Buttons OK / Cancel
        // create a specific panel for the button (to align the button at the right)
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton btnOk = new JButton("OK");
        JButton btnCancel = new JButton("Cancel");

        btnOk.addActionListener(e -> onOk());
        btnCancel.addActionListener(e -> dispose());

        btnPanel.add(btnOk);
        btnPanel.add(btnCancel);

        gbc.gridx = 0; gbc.gridy = ++idxRow; gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(16, 12, 12, 12);
        panel.add(btnPanel, gbc);

        setContentPane(panel);
    }

    private void loadData() {
        if (ingredient != null) {
            for(Language language : Language.values()) {
                txtNames.get(language).setText(ingredient.getName(language));
            }
        }
    }

    private void applyModeRestrictions() {
        // Lock text fields in Delete mode
        boolean isEditable = (mode != ActionMode.DELETE);
        for(Language language : Language.values()) {
            txtNames.get(language).setEditable(isEditable);
        }
    }

    private void onOk() {
        if (mode == ActionMode.DELETE) {
            okClicked = true;
            dispose();
            return;
        }

        Map<Language, String> names = new EnumMap<>(Language.class);
        for(Language language : Language.values()) {
            names.put(language, txtNames.get(language).getText().trim());
        }

        if (names.containsValue("")) {
            JOptionPane.showMessageDialog(this, I18n.getMessage("warning.all.msg.mandatory"));
            return;
        }


        if (mode == ActionMode.ADD) {
            ingredient = new Ingredient(names);
        } else if (mode == ActionMode.MODIFY) {
            ingredient.setNames(names);
        }

        okClicked = true;
        dispose();
    }

    public Ingredient getIngredient() { return ingredient; }

    public boolean isOkClicked() { return okClicked; }



    /*public static void main(String[] args) {
        // Applies the operating system's visual style
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            // Test 1: ADD mode (ingredient is null)
            IngredientCRUDFormDialog dialog = new IngredientCRUDFormDialog(null, ActionMode.ADD, null);
            dialog.setVisible(true); // Lock the execution until the dialog be closed.

            // Check after closing
            if (dialog.okClicked) {
                Ingredient ingredient = dialog.getIngredient();
                System.out.println("Action validée !");
                System.out.println("FR : " + ingredient.getName(Language.FR) + " | NL : " + ingredient.getName(Language.NL));
            } else {
                System.out.println("Action annulée.");
            }

            // Terminate the test program
            System.exit(0);
        });
    }*/
}
