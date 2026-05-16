package com.conveniencestore.gui.order;

import java.util.List;
import com.conveniencestore.DTO.OrderItemRequestDTO;

// Dùng cho sự kiện chọn mua sản phẩm trong PanelOrderItem
public interface OrderItemListener {
    void onOrderItemChanged(List<OrderItemRequestDTO> items);
}
