package com.glowcart.dao;

import com.glowcart.model.ChartBar;
import com.glowcart.model.DashboardStats;
import com.glowcart.util.DBConnection;
import com.glowcart.util.DatabaseException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Calculates the admin dashboard figures. Every number comes from MySQL. */
public class DashboardDAO {

    public DashboardStats findStats() {
        String sql = "SELECT"
                + " (SELECT COUNT(*) FROM products WHERE is_active = TRUE) AS products,"
                + " (SELECT COUNT(*) FROM users) AS customers,"
                + " (SELECT COUNT(*) FROM orders) AS orders_count,"
                + " (SELECT COUNT(*) FROM orders WHERE status = 'Pending') AS pending,"
                + " (SELECT COUNT(*) FROM products WHERE is_active = TRUE AND stock <= low_stock_limit) AS low_stock,"
                + " (SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status <> 'Cancelled') AS sales";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            DashboardStats stats = new DashboardStats();
            stats.setProducts(rs.getInt("products"));
            stats.setCustomers(rs.getInt("customers"));
            stats.setOrders(rs.getInt("orders_count"));
            stats.setPendingOrders(rs.getInt("pending"));
            stats.setLowStockProducts(rs.getInt("low_stock"));
            stats.setSales(rs.getBigDecimal("sales"));
            return stats;
        } catch (SQLException e) {
            throw new DatabaseException("Could not read the dashboard figures", e);
        }
    }

    /** Sales for each of the last 7 days. Days without orders are included with 0. */
    public List<ChartBar> findSalesByDay() {
        String sql = "SELECT DATE(order_date) AS day, SUM(total_amount) AS total FROM orders"
                + " WHERE status <> 'Cancelled' AND order_date >= CURDATE() - INTERVAL 6 DAY"
                + " GROUP BY DATE(order_date)";
        Map<String, BigDecimal> totals = readTotals(sql);
        DateTimeFormatter format = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);
        List<ChartBar> bars = new ArrayList<>();
        for (int daysAgo = 6; daysAgo >= 0; daysAgo--) {
            LocalDate day = LocalDate.now().minusDays(daysAgo);
            bars.add(new ChartBar(day.format(format), totals.getOrDefault(day.toString(), BigDecimal.ZERO)));
        }
        return addPercentages(bars);
    }

    /** Number of orders for each status. */
    public List<ChartBar> findOrdersByStatus() {
        Map<String, BigDecimal> totals = readTotals("SELECT status, COUNT(*) FROM orders GROUP BY status");
        List<ChartBar> bars = new ArrayList<>();
        for (String status : new String[] {"Pending", "Confirmed", "Shipped", "Delivered", "Cancelled"}) {
            bars.add(new ChartBar(status, totals.getOrDefault(status, BigDecimal.ZERO)));
        }
        return addPercentages(bars);
    }

    /** Reads two columns (a name and a number) into a Map. */
    private Map<String, BigDecimal> readTotals(String sql) {
        Map<String, BigDecimal> totals = new HashMap<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                totals.put(rs.getString(1), rs.getBigDecimal(2));
            }
            return totals;
        } catch (SQLException e) {
            throw new DatabaseException("Could not read the dashboard charts", e);
        }
    }

    /** The largest value gets 100 percent and the other bars are compared with it. */
    private List<ChartBar> addPercentages(List<ChartBar> bars) {
        BigDecimal largest = BigDecimal.ONE;
        for (ChartBar bar : bars) {
            largest = largest.max(bar.getValue());
        }
        for (ChartBar bar : bars) {
            bar.setPercent(bar.getValue().multiply(new BigDecimal(100))
                    .divide(largest, RoundingMode.HALF_UP).intValue());
        }
        return bars;
    }
}
