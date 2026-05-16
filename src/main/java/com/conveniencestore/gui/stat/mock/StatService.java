package com.conveniencestore.gui.stat.mock;

import java.math.BigDecimal;
import java.util.List;

import com.conveniencestore.DTO.DailyRevenueDTO;
import com.conveniencestore.DTO.LowInventoryDTO;
import com.conveniencestore.DTO.MonthlyRevenueDTO;
import com.conveniencestore.DTO.TopProductDTO;

public class StatService {

    public BigDecimal revenueToday;
    public long ordersToday;

    public List<DailyRevenueDTO> revenueByDay;
    public List<MonthlyRevenueDTO> revenueByMonth;

    public List<TopProductDTO> topProducts;
    public List<LowInventoryDTO> lowInventory;
}