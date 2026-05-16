package com.conveniencestore.gui.utils;

import java.awt.Component;
import java.awt.Font;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import javax.swing.BorderFactory;

import com.conveniencestore.DTO.ProductResponseDTO;

public class ProductListRenderer extends DefaultListCellRenderer {

    @Override
    public Component getListCellRendererComponent(
            JList<?> list,
            Object value,
            int index,
            boolean isSelected,
            boolean cellHasFocus
    ) {
        super.getListCellRendererComponent(
                list, value, index, isSelected, cellHasFocus
        );

        setFont(new Font("Segoe UI", Font.PLAIN, 14));
        setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        if (value instanceof ProductResponseDTO p) {
            setText(String.format(
                    "%s - %s - %s",
                    p.getBarcode(),
                    p.getSku(),
                    p.getProductName()
            ));
        }

        return this;
    }
}