package com.conveniencestore.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.conveniencestore.DTO.LowInventoryDTO;
import com.conveniencestore.DTO.MonthlyRevenueDTO;
import com.conveniencestore.DTO.ProductResponseDTO;
import com.conveniencestore.DTO.TopProductDTO;
import com.conveniencestore.bus.CustomerBUS;
import com.conveniencestore.bus.InventoryBUS;
import com.conveniencestore.bus.OrderBUS;
import com.conveniencestore.bus.OrderItemBUS;
import com.conveniencestore.bus.ProductBUS;
import com.conveniencestore.bus.UserBUS;
import com.conveniencestore.gui.stat.InventoryAlertPanel;
import com.conveniencestore.gui.stat.ProductBarChartPanel;
import com.conveniencestore.gui.stat.RevenueLineChartPanel;
import com.conveniencestore.gui.stat.RevenueMonthlyBarChartPanel;
import com.conveniencestore.gui.stat.mock.InventoryAlertDTO;
import com.conveniencestore.gui.stat.mock.StatDTO;
import com.conveniencestore.gui.utils.CustomButton;
import com.conveniencestore.gui.utils.ImageUtil;
import com.conveniencestore.gui.utils.ModernScrollBarUI;
import com.conveniencestore.gui.utils.StatCard;
import com.conveniencestore.gui.utils.StatTheme;



public class PanelStat extends JPanel {

    private final StatDTO data;
    
    // BUS instances
    private final OrderBUS orderBUS = new OrderBUS();
    private final CustomerBUS customerBUS = new CustomerBUS();
    private final UserBUS userBUS = new UserBUS();
    private final OrderItemBUS orderItemBUS = new OrderItemBUS();
    private final InventoryBUS inventoryBUS = new InventoryBUS();
    private final ProductBUS productBUS = new ProductBUS();
    
    // Export button
    private CustomButton btnExportLowStock;

    private JPanel statCardsPanel;
    private JPanel lineChartPanel;
    private JPanel barChartPanel;
    private JPanel bottomPanel;

    private JScrollPane mainScroll;
    private RevenueMonthlyBarChartPanel monthlyChart;
    private JComboBox<Integer> cboYear;
    
    // Stat card references for updating
    private StatCard revenueCard;
    private StatCard ordersCard;
    private StatCard customersCard;
    private StatCard employeesCard;
    
    public PanelStat() {
        data = new StatDTO();
        
        // Load dữ liệu từ database
        loadData();

        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createHeader(), BorderLayout.NORTH);
        add(createScrollableMain(), BorderLayout.CENTER);

        // Responsive khi resize
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                handleResponsiveLayout();
            }
        });
    }
    
    // ==================== LOAD DATA ====================
    private void loadData() {
        try {
            // Doanh thu hôm nay
            BigDecimal revenueToday = orderBUS.getRevenueToday();
            data.revenueToday = revenueToday != null ? revenueToday.longValue() : 0;
            
            // Số hóa đơn hôm nay
            data.totalOrders = (int) orderBUS.countOrdersToday();
            
            // Số khách hàng
            Object[] customerStats = customerBUS.countCustomerStatistic();
            if (customerStats != null && customerStats.length > 0) {
                data.totalCustomers = ((Number) customerStats[0]).intValue();
            } else {
                data.totalCustomers = 0;
            }
            
            // Số NV đang hoạt động
            Object[] userStats = userBUS.countUserStatus();
            if (userStats != null && userStats.length > 1) {
                data.activeEmployees = ((Number) userStats[0]).intValue(); // Active users
            } else {
                data.activeEmployees = 0;
            }
            
            // Doanh thu theo tháng
            int currentYear = java.time.Year.now().getValue();
            data.revenueByMonth = new HashMap<>();
            List<MonthlyRevenueDTO> monthlyRevenue = orderBUS.getRevenueByMonth(currentYear);
            for (MonthlyRevenueDTO dto : monthlyRevenue) {
                data.revenueByMonth.put("Tháng " + dto.month(), dto.revenue().doubleValue());
            }
            
            // Top sản phẩm bán chạy
            data.topProducts = new HashMap<>();
            List<TopProductDTO> topProducts = orderItemBUS.getTopSellingProducts(10);
            for (TopProductDTO dto : topProducts) {
                data.topProducts.put(dto.productName(), (int) dto.totalQuantity());
            }
            
            // Tồn kho cảnh báo
            data.lowInventory = new ArrayList<>();
            java.util.List<com.conveniencestore.DTO.LowInventoryDTO> lowStockItems = inventoryBUS.findLowStock(10);
            if (lowStockItems != null && !lowStockItems.isEmpty()) {
                for (com.conveniencestore.DTO.LowInventoryDTO dto : lowStockItems) {
                    InventoryAlertDTO alertDTO = new InventoryAlertDTO(
                            "", // mã chưa có trong DTO
                            dto.productName(),
                            (int) dto.quantity()
                    );
                    data.lowInventory.add(alertDTO);
                }
            }
            
            // Doanh thu theo ngày (7 ngày gần nhất)
            data.revenueByDay = generateRevenueByDay();
            
        } catch (Exception e) {
            System.err.println("Lỗi khi tải dữ liệu thống kê: " + e.getMessage());
            // Khởi tạo dữ liệu mặc định
            data.revenueToday = 0;
            data.totalOrders = 0;
            data.totalCustomers = 0;
            data.activeEmployees = 0;
            data.revenueByMonth = new HashMap<>();
            data.topProducts = new HashMap<>();
            data.lowInventory = new ArrayList<>();
            data.revenueByDay = new HashMap<>();
        }
    }
    
    // Tạo dữ liệu doanh thu theo ngày (đơn giản - giả lập từ dữ liệu theo tháng)
    private Map<String, Long> generateRevenueByDay() {
        Map<String, Long> revenueByDay = new HashMap<>();
        
        // Lấy doanh thu hôm nay và các ngày trước đó
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            String dayLabel = "Ngày " + date.getDayOfMonth();
            
            // Tạo dữ liệu ngẫu nhiên cho mỗi ngày (nên thay bằng query thực tế)
            if (i == 0) {
                // Ngày hôm nay dùng dữ liệu thực
                revenueByDay.put(dayLabel, data.revenueToday);
            } else {
                // Ngày trước dùng dữ liệu mô phỏng
                revenueByDay.put(dayLabel, (long) (Math.random() * data.revenueToday + 1000000));
            }
        }
        
        return revenueByDay;
    }

    // ==================== HANDLE RESPONSIVE ====================
    private void handleResponsiveLayout() {
        int width = getWidth();
        boolean compact = width < 1100;

        // --- Stat Cards ---
        if (compact) {
            statCardsPanel.setLayout(new BoxLayout(statCardsPanel, BoxLayout.Y_AXIS));
            for (Component c : statCardsPanel.getComponents()) {
                if (c instanceof StatCard card) {
                    card.setAlignmentX(Component.CENTER_ALIGNMENT); // căn giữa
                    card.setMaximumSize(new Dimension(400, 120));
                }
            }
        } else { // màn hình rộng, ngang
            statCardsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));
            for (Component c : statCardsPanel.getComponents()) {
                if (c instanceof StatCard card) {
                    card.setMaximumSize(new Dimension(240, 120));
                }
            }
        }

        // --- Bottom Panel ---
        if (compact) {
            bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
            for (Component c : bottomPanel.getComponents()) {
                ((JComponent) c).setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
                ((JComponent) c).setAlignmentX(Component.CENTER_ALIGNMENT);
            }
        } else {
            bottomPanel.setLayout(new GridLayout(1, 2, 15, 15));
            for (Component c : bottomPanel.getComponents()) {
                ((JComponent) c).setMaximumSize(null);
            }
        }

        // --- Charts ---
        int chartHeight = compact ? 300 : 420;
        lineChartPanel.setPreferredSize(new Dimension(mainScroll.getWidth(), chartHeight));
        barChartPanel.setPreferredSize(new Dimension(mainScroll.getWidth(), chartHeight));

        // Revalidate & repaint
        statCardsPanel.revalidate();
        bottomPanel.revalidate();
        lineChartPanel.revalidate();
        barChartPanel.revalidate();
        repaint();
    }

    // ==================== SCROLLABLE MAIN ====================
    private JScrollPane createScrollableMain() {
        JPanel main = createMain();

        mainScroll = new JScrollPane(main);
        mainScroll.setBorder(BorderFactory.createEmptyBorder());
        mainScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        mainScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        mainScroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());

        mainScroll.setBackground(Color.WHITE); // hoặc StatTheme.BG nếu muốn custom

        mainScroll.getViewport().setBackground(Color.WHITE);

        mainScroll.getVerticalScrollBar().setUI(new ModernScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(0, 200, 100); // màu thumb (xanh lá trong ví dụ)
                trackColor = Color.WHITE; // track màu trắng
            }

            // Nếu track vẫn không trắng, override paintTrack
            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                g.setColor(Color.WHITE); // set màu trắng
                g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
            }
        });

        return mainScroll;
    }

    // ==================== HEADER ====================
    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Thống kê cửa hàng");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(StatTheme.TEXT_TITLE);

        // Export button
        btnExportLowStock = new CustomButton(
                "Xuất sản phẩm sắp hết hàng",
                ImageUtil.scaleIcon(
                        new ImageIcon(getClass().getResource("/icon/export.png")),
                        18, 18)
        );
        btnExportLowStock.addActionListener(e -> handleExportLowStock());

        panel.add(title, BorderLayout.WEST);
        panel.add(btnExportLowStock, BorderLayout.EAST);
        return panel;
    }

    // ==================== MAIN PANEL ====================
    private JPanel createMain() {
        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setOpaque(false);
        main.setBackground(Color.WHITE);

        main.add(createStatCards());
        main.add(Box.createVerticalStrut(15));

        main.add(createLineChartSection());
        main.add(Box.createVerticalStrut(15));

        main.add(createMonthlyChartSection()); // theo tháng
        main.add(Box.createVerticalStrut(15));

        main.add(createBarChartSection());
        main.add(Box.createVerticalStrut(15));

        main.add(createBottom());
        return main;
    }

    // ==================== STAT CARDS ====================
    private JPanel createStatCards() {
        statCardsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));

        // Set màu nền trắng và bật opaque
        statCardsPanel.setOpaque(true);
        statCardsPanel.setBackground(Color.WHITE);

        // Doanh thu hôm nay
        revenueCard = new StatCard("Doanh thu hôm nay", 
                formatCurrency(data.revenueToday),
                ImageUtil.scaleIcon(new ImageIcon(StatCard.class.getResource("/icon/revenue.png")), 28, 28));
        statCardsPanel.add(revenueCard);
        
        // Số hóa đơn
        ordersCard = new StatCard("Số hóa đơn", 
                String.valueOf(data.totalOrders),
                ImageUtil.scaleIcon(new ImageIcon(StatCard.class.getResource("/icon/orders.png")), 28, 28));
        statCardsPanel.add(ordersCard);
        
        // Khách hàng
        customersCard = new StatCard("Khách hàng", 
                String.valueOf(data.totalCustomers),
                ImageUtil.scaleIcon(new ImageIcon(StatCard.class.getResource("/icon/customer.png")), 28, 28));
        statCardsPanel.add(customersCard);
        
        // NV đang hoạt động
        employeesCard = new StatCard("NV đang hoạt động", 
                String.valueOf(data.activeEmployees),
                ImageUtil.scaleIcon(new ImageIcon(StatCard.class.getResource("/icon/employee.png")), 28, 28));
        statCardsPanel.add(employeesCard);

        // Set border nếu muốn có padding
        statCardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        return statCardsPanel;
    }
    
    // Hàm format tiền tệ
    private String formatCurrency(long amount) {
        if (amount >= 1_000_000) {
            return String.format("%.1f M", amount / 1_000_000.0);
        } else if (amount >= 1_000) {
            return String.format("%.1f K", amount / 1_000.0);
        }
        return String.valueOf(amount);
    }

    // ==================== BOTTOM PANEL ====================
    private JPanel createBottom() {
        bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.setLayout(new GridLayout(1, 1, 15, 15));

        bottomPanel.add(new InventoryAlertPanel(data.lowInventory));

        return bottomPanel;
    }

    // ==================== LINE CHART ====================
    private JPanel createLineChartSection() {
        lineChartPanel = new JPanel(new BorderLayout(10, 10));
        lineChartPanel.setBackground(Color.WHITE);
        lineChartPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        lineChartPanel.setPreferredSize(new Dimension(0, 600));

        JLabel title = new JLabel("Doanh thu theo ngày");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        lineChartPanel.add(title, BorderLayout.NORTH);
        lineChartPanel.add(new RevenueLineChartPanel(data.revenueByDay), BorderLayout.CENTER);

        return lineChartPanel;
    }

    // ==================== BAR CHART ====================
    private JPanel createBarChartSection() {
        barChartPanel = new JPanel(new BorderLayout(10, 10));
        barChartPanel.setBackground(Color.WHITE);
        barChartPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        barChartPanel.setPreferredSize(new Dimension(0, 600));

        JLabel title = new JLabel("Top sản phẩm bán chạy");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        barChartPanel.add(title, BorderLayout.NORTH);
        barChartPanel.add(new ProductBarChartPanel(data.topProducts), BorderLayout.CENTER);

        return barChartPanel;
    }

    private JPanel createMonthlyChartSection() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setPreferredSize(new Dimension(0, 420));

        // ===== HEADER (title + combobox) =====
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Doanh thu theo tháng");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        cboYear = new JComboBox<>(generateYears(2020));
        cboYear.setSelectedItem(java.time.Year.now().getValue());
        cboYear.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cboYear.setBackground(Color.WHITE);
        cboYear.setForeground(StatTheme.TEXT_TITLE);
        cboYear.setFocusable(false);
        cboYear.setBorder(BorderFactory.createLineBorder(
                StatTheme.GREEN_PRIMARY, 1, true
        ));
        cboYear.setPreferredSize(new Dimension(100, 32));

        header.add(title, BorderLayout.WEST);
        header.add(cboYear, BorderLayout.EAST);

        // ===== CHART =====
        int selectedYear = (int) cboYear.getSelectedItem();
        List<MonthlyRevenueDTO> monthlyData = orderBUS.getRevenueByMonth(selectedYear);
        Map<String, Double> monthlyMap = convertMonthlyData(monthlyData);
        
        monthlyChart = new RevenueMonthlyBarChartPanel(monthlyMap);

        // ===== EVENT =====
        cboYear.addActionListener(e -> {
            int year = (int) cboYear.getSelectedItem();
            List<MonthlyRevenueDTO> newMonthlyData = orderBUS.getRevenueByMonth(year);
            Map<String, Double> newMonthlyMap = convertMonthlyData(newMonthlyData);
            monthlyChart.setData(newMonthlyMap);
        });

        panel.add(header, BorderLayout.NORTH);
        panel.add(monthlyChart, BorderLayout.CENTER);

        return panel;
    }
    
    // Chuyển đổi MonthlyRevenueDTO thành Map<String, Double>
    private Map<String, Double> convertMonthlyData(List<MonthlyRevenueDTO> monthlyData) {
        Map<String, Double> result = new HashMap<>();
        if (monthlyData != null) {
            for (MonthlyRevenueDTO dto : monthlyData) {
                result.put("Tháng " + dto.month(), dto.revenue().doubleValue());
            }
        }
        return result;
    }
    private Integer[] generateYears(int startYear) {
        int currentYear = java.time.Year.now().getValue();
        int size = currentYear - startYear + 1;

        Integer[] years = new Integer[size];
        for (int i = 0; i < size; i++) {
            years[i] = startYear + i;
        }
        return years;
    }

    // ==================== EXPORT LOW STOCK ====================
    /**
     * Xuất danh sách sản phẩm sắp hết hàng sang file Excel
     * Excel file có các cột: SKU, Barcode, Tên sản phẩm, Tồn kho
     */
    private void handleExportLowStock() {
        try {
            // Mở file chooser để chọn nơi lưu file
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Lưu danh sách sản phẩm sắp hết hàng");
            fileChooser.setSelectedFile(new File("san_pham_sap_het_hang.xlsx"));
            
            // Filter chỉ cho các file Excel
            FileNameExtensionFilter excelFilter = new FileNameExtensionFilter(
                    "Excel Files (*.xlsx)", "xlsx"
            );
            fileChooser.setFileFilter(excelFilter);
            
            int result = fileChooser.showSaveDialog(this);
            if (result != JFileChooser.APPROVE_OPTION) {
                return;
            }
            
            File selectedFile = fileChooser.getSelectedFile();
            String filePath = selectedFile.getAbsolutePath();
            if (!filePath.endsWith(".xlsx")) {
                filePath += ".xlsx";
            }
            
            // Lấy danh sách sản phẩm sắp hết hàng
            int threshold = 10; // Ngưỡng tồn kho cảnh báo
            List<LowInventoryDTO> lowStockItems = inventoryBUS.findLowStock(threshold);
            
            if (lowStockItems.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Không có sản phẩm nào sắp hết hàng",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            // Tạo Excel workbook
            XSSFWorkbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Sản phẩm sắp hết hàng");
            
            // Tạo header row với style
            Row headerRow = sheet.createRow(0);
            String[] headers = {"SKU", "Barcode", "Tên sản phẩm", "Tồn kho"};
            
            // Style cho header
            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor((short) 0); // Black
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor((short) 0x00B0C4DE); // Light blue
            
            // Tạo header cells
            for (int i = 0; i < headers.length; i++) {
                var cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Đổ dữ liệu từng sản phẩm vào Excel
            int rowNum = 1;
            for (LowInventoryDTO item : lowStockItems) {
                // Lấy thông tin chi tiết sản phẩm (SKU, barcode)
                ProductResponseDTO product = productBUS.getById(item.productId());
                
                Row row = sheet.createRow(rowNum++);
                if (product != null) {
                    row.createCell(0).setCellValue(product.getSku() != null ? product.getSku() : "");
                    row.createCell(1).setCellValue(product.getBarcode() != null ? product.getBarcode() : "");
                } else {
                    row.createCell(0).setCellValue("");
                    row.createCell(1).setCellValue("");
                }
                row.createCell(2).setCellValue(item.productName());
                row.createCell(3).setCellValue(item.quantity());
            }
            
            // Tự động điều chỉnh độ rộng cột
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // Lưu file
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
                workbook.close();
                
                JOptionPane.showMessageDialog(this,
                        "Xuất file thành công!\nĐường dẫn: " + filePath,
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                throw ex;
            }
        } catch (Exception ex) {
            System.err.println("Lỗi khi xuất file Excel: " + ex.getMessage());
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Lỗi khi xuất file: " + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

}
