package inventorysalestracker.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MainFrame extends JFrame {

    private final String[] pageNames =
        {"Dashboard", "Products", "Sales", "Restock", "Sales History"};

    private Refreshable[] pages;                     // same order as pageNames
    private final JButton[] navButtons = new JButton[pageNames.length];

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final JLabel pageTitle = new JLabel();

    public MainFrame() {
        setTitle("Small Business Inventory and Sales Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 650);
        setMinimumSize(new Dimension(900, 520));
        setLocationRelativeTo(null);

        DashboardPanel dashboardPanel = new DashboardPanel();
        ProductPanel productPanel = new ProductPanel();
        SalePanel salePanel = new SalePanel();
        RestockPanel restockPanel = new RestockPanel();
        SalesHistoryPanel historyPanel = new SalesHistoryPanel();

        JPanel[] panels = {dashboardPanel, productPanel, salePanel, restockPanel, historyPanel};
        pages = new Refreshable[]{dashboardPanel, productPanel, salePanel, restockPanel, historyPanel};

        // CardLayout shows ONE panel at a time, chosen by name
        for (int i = 0; i < panels.length; i++) {
            contentPanel.add(panels[i], pageNames[i]);
        }
        Design.applyTo(contentPanel);   // restyle every screen in one call

        add(createTopBar(), BorderLayout.NORTH);
        add(createSidebar(), BorderLayout.WEST);
        add(createMainArea(), BorderLayout.CENTER);

        selectPage(0);   // start on the Dashboard
    }

    // ---------- Building the window ----------

    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Design.TOP_BAR);
        bar.setPreferredSize(new Dimension(0, 44));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));

        JLabel title = new JLabel("Small Business Inventory and Sales Tracker");
        title.setFont(Design.FONT_BOLD);
        title.setForeground(java.awt.Color.WHITE);
        bar.add(title, BorderLayout.WEST);
        return bar;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));   // stack top to bottom
        sidebar.setBackground(Design.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, Design.BORDER),
            BorderFactory.createEmptyBorder(12, 8, 12, 8)));

        for (int i = 0; i < pageNames.length; i++) {
            final int pageIndex = i;   // a lambda needs a value that never changes

            JButton button = new JButton(pageNames[i]);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setAlignmentX(LEFT_ALIGNMENT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            button.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            button.setFocusPainted(false);
            button.setContentAreaFilled(false);
            button.setOpaque(true);
            button.addActionListener(e -> selectPage(pageIndex));

            navButtons[i] = button;
            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(2));   // small gap
        }
        return sidebar;
    }

    private JPanel createMainArea() {
        JPanel card = new JPanel(new BorderLayout());       // the white box
        card.setBorder(BorderFactory.createLineBorder(Design.BORDER));
        card.add(contentPanel, BorderLayout.CENTER);

        pageTitle.setFont(Design.FONT_TITLE);

        JPanel area = new JPanel(new BorderLayout(0, 12));
        area.setBackground(Design.BACKGROUND);
        area.setBorder(BorderFactory.createEmptyBorder(16, 24, 24, 24));
        area.add(pageTitle, BorderLayout.NORTH);
        area.add(card, BorderLayout.CENTER);
        return area;
    }

    // ---------- Switching pages ----------

    private void selectPage(int index) {
        pages[index].refresh();                        // reload that screen's data
        cardLayout.show(contentPanel, pageNames[index]);
        pageTitle.setText(pageNames[index]);

        // Highlight the current page in the sidebar (white + bold)
        for (int i = 0; i < navButtons.length; i++) {
            boolean selected = (i == index);
            navButtons[i].setBackground(selected ? Design.SURFACE : Design.SIDEBAR);
            navButtons[i].setFont(selected ? Design.FONT_BOLD : Design.FONT_NORMAL);
            navButtons[i].setForeground(Design.TEXT);
        }
    }
}