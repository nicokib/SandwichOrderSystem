package be.sos.ui;

import be.sos.config.AppContext;
import be.sos.enumeration.PersonRole;
import be.sos.model.Person;
import be.sos.ui.manage.ManageSandwichesFrame;
import be.sos.utils.CurrentUser;

import javax.swing.*;

public class Main {


    public static void main(String[] args) {
        AppContext context = AppContext.initialize();
        // Applies the operating system's visual style
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            PasswordFormDialog dialog = new PasswordFormDialog(null, context);
            dialog.setVisible(true);
            if(dialog.isOkClicked()) {
                Person user = context.getCurrentUser().getUser();


                switch (user.getRole()) {
                    case PersonRole.STUDENT :
                    case PersonRole.INSTRUCTOR :
                        context.getCurrentUser().initCurrentSession();
                        new SelectSandwichesFrame(context).setVisible(true);
                        break;
                    case PersonRole.OFFICE_MANAGER :
                        new ManageSandwichesFrame(context).setVisible(true);
                        break;
                }



            }
            else {
                // Cleanly terminates the test program
                System.exit(0);
            }
        });
    }
}
