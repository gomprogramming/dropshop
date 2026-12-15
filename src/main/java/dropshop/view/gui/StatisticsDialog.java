// sales statistics for the admin (swing version of StatisticsWindow)
//a summary (revenue, benefit, margin and number of orders), how many orders are in each status
//and the bar chart of the best sellers (BarChartPanel, the bars grow with an animation)
//the labels are created once and then only their text changes (setText)
//iplements StatisticsView and ModelListener, so the numbers update by themselves when the orders change
package dropshop.view.gui;

import dropshop.controller.StatisticsController;
import dropshop.controller.StatisticsView;
import dropshop.model.ModelListener;
import dropshop.model.entities.OrderStatus;
import dropshop.view.Texts;
import dropshop.view.gui.tables.StatusRenderer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.EnumMap;
import java.util.Map;

public class StatisticsDialog extends JDialog implements StatisticsView, ModelListener {

    private final StatisticsController controller;

    private final JLabel lblRevenue = valueLabel();
    private final JLabel lblBenefit = valueLabel();
    private final JLabel lblMargin = valueLabel();
    private final JLabel lblOrders = valueLabel();
    private final Map<OrderStatus, JLabel> lblByStatus = new EnumMap<>(OrderStatus.class);
    private final BarChartPanel chart = new BarChartPanel();

    public StatisticsDialog(Window owner, StatisticsController controller) {
        super(owner, "DropShop - Statistics", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.back();
            }
        });

        JPanel summary = new JPanel(new GridLayout(0, 2, Ui.px(16), Ui.px(6)));
        summary.setBorder(titled("Summary"));
        summary.add(new JLabel("Revenue:"));
        summary.add(lblRevenue);
        summary.add(new JLabel("Benefit:"));
        summary.add(lblBenefit);
        summary.add(new JLabel("Margin:"));
        summary.add(lblMargin);
        summary.add(new JLabel("Orders:"));
        summary.add(lblOrders);

        JPanel byStatus = new JPanel(new GridLayout(0, 2, Ui.px(16), Ui.px(6)));
        byStatus.setBorder(titled("Orders by status"));
        for (OrderStatus status : OrderStatus.values()) {
            JLabel name = new JLabel(Texts.status(status));
            name.setForeground(StatusRenderer.colorOf(status));
            JLabel count = valueLabel();
            lblByStatus.put(status, count);
            byStatus.add(name);
            byStatus.add(count);
        }

        JPanel topRow = new JPanel(new GridLayout(1, 2, Ui.px(12), 0));
        topRow.add(summary);
        topRow.add(byStatus);

        chart.setBorder(titled("Best sellers (units sold)"));

        JPanel center = new JPanel(new BorderLayout(0, Ui.px(12)));
        center.setBorder(Ui.gap(12, 12, 8, 12));
        center.add(topRow, BorderLayout.NORTH);
        center.add(chart, BorderLayout.CENTER);

        JButton btnBack = Ui.button("Back", 'B', "Back to the admin menu (Esc)", controller::back);
        JPanel buttons = Ui.buttonRow(btnBack);
        buttons.setBorder(Ui.gap(0, 4, 8, 4));
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttons, BorderLayout.CENTER);
        bottom.add(Ui.helpLine("Esc: back"), BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout());
        root.add(center, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        getRootPane().setDefaultButton(btnBack);
        Ui.bindKey(this, "ESCAPE", controller::back);

        setSize(Ui.size(680, 520));
        setMinimumSize(Ui.size(560, 460));
        setLocationRelativeTo(owner);
    }

    private static JLabel valueLabel() {
        JLabel label = new JLabel("", SwingConstants.RIGHT);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        return label;
    }

    private static javax.swing.border.Border titled(String title) {
        return BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(title),
                Ui.gap(4, 8, 4, 8));
    }

    @Override
    public void showSummary(double revenue, double benefit, int totalOrders,
                            Map<OrderStatus, Integer> ordersByStatus) {
        double margin = revenue > 0 ? benefit / revenue * 100 : 0;
        lblRevenue.setText(String.format("%.2f €", revenue));
        lblBenefit.setText(String.format("%.2f €", benefit));
        lblMargin.setText(String.format("%.1f %%", margin));
        lblOrders.setText(String.valueOf(totalOrders));
        for (Map.Entry<OrderStatus, Integer> e : ordersByStatus.entrySet()) {
            lblByStatus.get(e.getKey()).setText(String.valueOf(e.getValue()));
        }
    }

    @Override
    public void showBestSellers(Map<String, Integer> unitsByProduct) {
        chart.setData(unitsByProduct);
    }

    @Override
    public void goBack() {
        dispose();
    }

    @Override
    public void ordersChanged() {
        controller.load();
    }

    @Override public void cartChanged(int itemCount, double total) { }
    @Override public void productsChanged() { }
    @Override public void suppliersChanged() { }
}
