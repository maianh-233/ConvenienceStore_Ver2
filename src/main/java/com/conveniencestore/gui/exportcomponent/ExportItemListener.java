package com.conveniencestore.gui.exportcomponent;



import java.util.List;

import com.conveniencestore.DTO.InventoryExportItemRequestDTO;

// Dùng cho sự kiện chọn mua sản phẩm trong PanelExportItem
public interface ExportItemListener {
    void onExportItemChanged(List<InventoryExportItemRequestDTO> items);
}