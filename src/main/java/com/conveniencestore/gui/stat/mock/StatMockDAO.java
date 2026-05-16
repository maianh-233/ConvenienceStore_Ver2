package com.conveniencestore.gui.stat.mock;

import java.util.*;

public class StatMockDAO {

    public static StatDTO getDashboardData() {
        StatDTO dto = new StatDTO();

        // ===== STAT CARDS (theo NGÀY) =====
        dto.totalOrders = 124;
        dto.totalCustomers = 98;
        dto.soldItems = 542;
        dto.revenueToday = 12_500_000;
        dto.activeEmployees = 6;

        // ===== DOANH THU THEO NGÀY (line chart) =====
        dto.revenueByDay = new LinkedHashMap<>();
        dto.revenueByDay.put("T2", 5_000_000L);
        dto.revenueByDay.put("T3", 7_200_000L);
        dto.revenueByDay.put("T4", 6_800_000L);
        dto.revenueByDay.put("T5", 9_100_000L);
        dto.revenueByDay.put("T6", 12_500_000L);

        // ===== TOP SẢN PHẨM =====
        dto.topProducts = new LinkedHashMap<>();
        dto.topProducts.put("Mì Hảo Hảo", 320);
        dto.topProducts.put("Coca", 280);
        dto.topProducts.put("Snack", 250);
        dto.topProducts.put("Nước suối", 200);

        // ===== CẢNH BÁO TỒN KHO =====
        dto.lowInventory = List.of(
            new InventoryAlertDTO("SP001", "Mì Hảo Hảo", 3),
            new InventoryAlertDTO("SP015", "Nước ngọt", 0)
        );

        // ===== DOANH THU THEO THÁNG (bar / pie chart) =====
        dto.revenueByMonth = new LinkedHashMap<>();
        dto.revenueByMonth.put("01/2026", 12_000_000.0);
        dto.revenueByMonth.put("02/2026", 18_500_000.0);
        dto.revenueByMonth.put("03/2026", 22_100_000.0);
        dto.revenueByMonth.put("04/2026", 19_800_000.0);

        return dto;
    }
    public static Map<String, Double> getRevenueByMonth(int year) {
        Map<String, Double> map = new LinkedHashMap<>();

        switch (year) {
            case 2024 -> {
                map.put("01", 10_000_000.0);
                map.put("02", 13_000_000.0);
                map.put("03", 15_500_000.0);
            }
            case 2025 -> {
                map.put("01", 18_000_000.0);
                map.put("02", 21_000_000.0);
                map.put("03", 24_000_000.0);
            }
            case 2026 -> {
                map.put("01", 12_000_000.0);
                map.put("02", 18_500_000.0);
                map.put("03", 22_100_000.0);
                map.put("04", 19_800_000.0);
            }
        }
        return map;
    }
}