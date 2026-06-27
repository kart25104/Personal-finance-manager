package com.binarybrains;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class Reports extends JFrame {

    public Reports(int userId) {
        System.out.println("Report  Opened for userid=" + userId);
        setTitle("Reports");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();

        // --- Pie Chart: category-wise expenses ---
        DefaultPieDataset pieDataset = new DefaultPieDataset();
        Map<String, Double> categoryTotals = TransactionDAO.getCategoryExpenseTotals(userId);
        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            pieDataset.setValue(entry.getKey(), entry.getValue());
        }
        JFreeChart pieChart = ChartFactory.createPieChart(
                "Expenses by Category", pieDataset, true, true, false);
        tabs.addTab("Category-wise", new ChartPanel(pieChart));

        // --- Line Chart: monthly income vs expense ---
        DefaultCategoryDataset lineDataset = new DefaultCategoryDataset();
        Map<String, double[]> monthlyTotals = TransactionDAO.getMonthlyTotals(userId);

        System.out.println("Monthly Data:");

        for (Map.Entry<String, double[]> entry : monthlyTotals.entrySet()) {
            System.out.println(
                    entry.getKey()
                            + " Income=" + entry.getValue()[0]
                            + " Expense=" + entry.getValue()[1]
            );

            lineDataset.addValue(entry.getValue()[0], "Income", entry.getKey());
            lineDataset.addValue(entry.getValue()[1], "Expense", entry.getKey());
        }
        JFreeChart lineChart = ChartFactory.createLineChart(
                "Monthly Income vs Expense",
                "Month",
                "Amount (₹)",
                lineDataset
        );

        org.jfree.chart.plot.CategoryPlot plot =
                lineChart.getCategoryPlot();

        org.jfree.chart.renderer.category.LineAndShapeRenderer renderer =
                (org.jfree.chart.renderer.category.LineAndShapeRenderer)
                        plot.getRenderer();

        renderer.setDefaultShapesVisible(true);
        renderer.setDefaultShapesFilled(true);
        System.out.println("Dataset rows="+lineDataset.getRowCount());
        System.out.println("Dataset Column="+lineDataset.getColumnCount());


        tabs.addTab("Monthly Trend", new ChartPanel(lineChart));

        add(tabs);
        setVisible(true);
    }
}
