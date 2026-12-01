package be.sos.ui.renderer;

import be.sos.model.Session;

import javax.swing.*;
import java.awt.*;

public class SessionRenderer extends DefaultListCellRenderer {

    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                  boolean isSelected, boolean cellHasFocus) {
        // Conserve le style natif (couleurs de sélection, bordures, police)
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

        if (value instanceof Session session) {
            setText(session.getCourse().getTitle());
        }

        return this;
    }
}