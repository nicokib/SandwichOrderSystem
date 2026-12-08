package be.sos.app;

import be.sos.config.AppContext;
import be.sos.model.Person;
import be.sos.utils.I18n;
import be.sos.utils.ScannerUtils;
import be.sos.utils.CurrentUser;

import java.util.Optional;

public class SandwichOrderSystem {

    // Plus de 'static' ici
    private final AppContext context;
    private final CurrentUser currentUser;

    // Constructeur pour recevoir les dépendances
    public SandwichOrderSystem(AppContext context, CurrentUser currentUser) {
        this.context = context;
        this.currentUser = currentUser;
    }

    public static void main(String[] args) {
        // 1. Création des instances au point d'entrée uniquement
        AppContext context = AppContext.initialize();
        CurrentUser session = context.getCurrentUser();

        // 2. Lancement de l'application en mode objet
        SandwichOrderSystem app = new SandwichOrderSystem(context, session);
        app.run();
    }

    public void run() {
        displayTitle();
        encodeCredential();

        Person user = currentUser.getUser();
        switch (user.getRole()) {
            case STUDENT:
            case INSTRUCTOR:
                currentUser.initCurrentSession();
                if (currentUser.getActiveSessions().isEmpty()) {
                    System.out.println(I18n.getMessage("session.active.notfound"));
                    System.out.println(I18n.getMessage("bye"));
                    System.exit(-1);
                }
                // On passe les dépendances aux sous-menus qui en ont besoin
                new OrderSandwich(context).menu();
                break;
            case OFFICE_MANAGER:
                officeManagerMenu();
                break;
        }
    }

    public void officeManagerMenu() {
        int choice;
        do {
            System.out.println("1. Statistics");
            System.out.println("2. Manage Sandwiches list");
            System.out.println("0. Exit");
            choice = ScannerUtils.readIntBetween(I18n.getMessage("label.choose.option"), 0, 2);
            switch (choice) {
                case 1:
                    new Statistics(context).menu();
                    break;
                case 2:
                    new ManageSandwiches(context).menu();
                    break;
            }
        } while (choice != 0);
    }

    public static void displayTitle() {
        int screenSize = 80;
        String title = I18n.getMessage("title");
        System.out.println("-".repeat(screenSize));
        System.out.printf("%" + ((screenSize + title.length()) / 2) + "s\n", title);
        System.out.println("-".repeat(screenSize));
    }

    public void encodeCredential() {
        Optional<Person> optUser;
        int nbrConnectionTentative = 0;
        int maxConnectionTentative = 3;

        do {
            String email = ScannerUtils.readNonEmptyText("Email: ");
            String password = ScannerUtils.readPassword("Password: ");
            // Si PersonService est dans AppContext, utilisez : context.getPersonService().validateCredentials(...)
            optUser = context.getPersonService().validateCredentials(email, password);
            nbrConnectionTentative++;
        } while (optUser.isEmpty() && nbrConnectionTentative < maxConnectionTentative);

        if (optUser.isEmpty()) {
            System.out.println("Maximum number of login attempts reached. Terminate program.");
            System.exit(-1);
        }

        Person user = optUser.get();
        currentUser.setUser(user);
        I18n.setCurrentLanguage(user.getLanguage());
    }
}