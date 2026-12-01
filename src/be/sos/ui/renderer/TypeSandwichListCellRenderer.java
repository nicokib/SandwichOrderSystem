package be.sos.ui.renderer;

import be.sos.enumeration.Language;
import be.sos.model.TypeSandwich;
import be.sos.utils.I18n;

import javax.swing.*;
import java.awt.*;

public class TypeSandwichListCellRenderer extends DefaultListCellRenderer {
    private String placeholder;

    public TypeSandwichListCellRenderer() {
        this("");
    }

    public TypeSandwichListCellRenderer(String placeholder) {
        this.placeholder = placeholder;
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
    }

    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                  boolean isSelected, boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

        if (value instanceof TypeSandwich typeSandwich) {
            Language currentLang = I18n.getCurrentLanguage();
            String name = typeSandwich.getName(currentLang);
            setText(name);
        } else if (value == null) {
            setText(placeholder);
        }

        return this;
    }
}