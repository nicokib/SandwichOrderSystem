package be.sos.ui;

import be.sos.config.AppContext;
import be.sos.model.Order;
import be.sos.model.Person;
import be.sos.model.SandwichWithOptions;
import be.sos.model.Session;
import be.sos.service.OrderService;
import be.sos.ui.renderer.SessionRenderer;
import be.sos.utils.CurrentUser;
import be.sos.utils.I18n;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SelectSandwichesFrame extends JFrame {

    private final AppContext context;
    private final OrderService orderService;
    private final CurrentUser currentUser;
    private final JComboBox<Session> comboSession;
    private final List<SandwichesPanel> panelSandwiches = new ArrayList<>();
    private final JTextArea remarksArea;
    private final Person user;

    public SelectSandwichesFrame(AppContext context) {
        this.context = context;
        orderService = context.getOrderService();
        currentUser = context.getCurrentUser();
        // Check id the user is identified
        user =  currentUser.getUser();
        if(user == null)
        {
            JOptionPane.showMessageDialog(null, "User is not identified", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // check if the user have active session
        if(currentUser.getActiveSessions().isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    I18n.getMessage("session.active.notfound") + "\n" + I18n.getMessage("bye"),
                    I18n.getMessage("error") ,
                    JOptionPane.ERROR_MESSAGE
            );
            JOptionPane.showMessageDialog(null, I18n.getMessage("session.active.notfound") + "\n" + I18n.getMessage("bye"), I18n.getMessage("error"), JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        setTitle(I18n.getMessage("order.sandwiches"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Panneau principal avec GridBagLayout
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;

        // 1. Main title (on 2 columns)
        JLabel titleLabel = new JLabel(I18n.getMessage("select.sandwiches"), SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2; // S'étale sur les 2 colonnes (Panel1 et Panel2)
        gbc.insets = new Insets(0, 0, 15, 0);
        mainPanel.add(titleLabel, gbc);

        // 2. Name (on 2 columns)
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.insets = new Insets(5, 0, 2, 0);
        mainPanel.add(new JLabel(I18n.getMessage("label.name") + user.getFirstName() + " " + user.getLastName() ), gbc);


        // 3. Champ Cours (sur 2 colonnes)
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.insets = new Insets(5, 0, 2, 0);

        JPanel panelCourse = new JPanel(new BorderLayout(10,0));
        panelCourse.add(new JLabel(I18n.getMessage("label.training")), BorderLayout.WEST);

        comboSession = new JComboBox<>(currentUser.getActiveSessions().toArray(new Session[0]));
        comboSession.setRenderer(new SessionRenderer());
        panelCourse.add(comboSession, BorderLayout.CENTER);
        mainPanel.add(panelCourse, gbc);


        // 4. Panel1 and Panel2
        gbc.gridwidth = 1; // Retour à 1 colonne par composant
        gbc.gridy = row++;
        gbc.weighty = 1.0; // Permet aux panneaux centraux de s'étirer en hauteur
        gbc.fill = GridBagConstraints.BOTH;

        // Panel 1 (Left)
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 0, 15, 10); // Marge à droite pour séparer les deux panneaux
        SandwichesPanel panelSandwich1 = new SandwichesPanel(I18n.getMessage("sandwich1"), context);
        panelSandwiches.add(panelSandwich1);
        mainPanel.add(panelSandwich1, gbc);

        // Panel 2 (Right)
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 10, 15, 0); // Marge à gauche
        SandwichesPanel panelSandwich2 = new SandwichesPanel(I18n.getMessage("sandwich2"), context);
        panelSandwiches.add(panelSandwich2);
        mainPanel.add(panelSandwich2, gbc);

        // Reinitialisation for the elements of bottom bas (on 2 columns)
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weighty = 0.3;
        gbc.fill = GridBagConstraints.BOTH;

        // 5. Remarks area
        gbc.gridy = row++;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 2, 0);
        mainPanel.add(new JLabel(I18n.getMessage("label.remarks")), gbc);

        gbc.gridy = row++;
        gbc.weighty = 0.3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 15, 0);
        remarksArea = new JTextArea(4, 20);
        remarksArea.setLineWrap(true);
        remarksArea.setWrapStyleWord(true);
        mainPanel.add(new JScrollPane(remarksArea), gbc);

        // 6. Boutons Validate and Cancel
        gbc.gridy = row++;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 0, 0);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        JButton validerBtn = new JButton(I18n.getMessage("validate"));
        JButton annulerBtn = new JButton(I18n.getMessage("cancel"));

        validerBtn.addActionListener(e -> onValidateBtn(e));
        annulerBtn.addActionListener(e -> dispose());

        buttonPanel.add(validerBtn);
        buttonPanel.add(annulerBtn);
        mainPanel.add(buttonPanel, gbc);

        List<Order> existingOrder = orderService.findAllOrderByOrdererAndDate(user, LocalDate.now());
        if(!existingOrder.isEmpty()) {
            gbc.gridy = row++;
            gbc.gridwidth = 2;
            JLabel labelWarning = new JLabel(I18n.getMessage("msg.order.already.exists"));
            labelWarning.setForeground(Color.RED);
            mainPanel.add(labelWarning, gbc);

            fillScreen(existingOrder.getFirst());
        }

        add(new JScrollPane(mainPanel));
        pack();
        setMinimumSize(new Dimension(900, 750));
        setLocationRelativeTo(null);
    }

    public void fillScreen(Order order) {
        comboSession.setSelectedItem(order.getSession());
        int numSandwich = 0;
        for(SandwichWithOptions sandwich : order.getSandwiches()) {
            if(sandwich != null) panelSandwiches.get(numSandwich++).setSandwich(sandwich);
        }
        remarksArea.setText(order.getRemarks());
    }

    public void onValidateBtn(ActionEvent e) {
        Session session = null;
        if(comboSession.getSelectedObjects() != null) {
            session = (Session)comboSession.getSelectedObjects()[0];
        }
        List<SandwichWithOptions> lstSandwiches = new ArrayList<>();
        for(SandwichesPanel panelSandwich : panelSandwiches) {
            if(panelSandwich.getSandwich() != null) lstSandwiches.add(panelSandwich.getSandwich());
        }

        String remarks = remarksArea.getText();

        Order order = new Order(null, LocalDate.now(), user, session, lstSandwiches, remarks);
        try {
            // List the order to remove (before stopring new order)
            List<Order> existingOrder = orderService.findAllOrderByOrdererAndDate(user, LocalDate.now());
            if(!existingOrder.isEmpty()) {
                for(Order orderToRemove:existingOrder) {
                    orderService.deleteOrder(orderToRemove);
                }
            }
            // Save the new order.
            orderService.createOrder(order);
            JOptionPane.showMessageDialog(this, I18n.getMessage("order.recorded"));
        }
        catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), I18n.getMessage("error"), JOptionPane.ERROR_MESSAGE);
        }
        System.exit(0);
    }

    /*public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new SelectSandwichesFrame().setVisible(true));
    }*/
}