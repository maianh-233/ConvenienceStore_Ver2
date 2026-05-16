package com.conveniencestore.gui.importcomponent;

import java.util.List;

import com.conveniencestore.DTO.ImportItemRequestDTO;

public interface ImportItemListener {
    void onImportItemChanged(List<ImportItemRequestDTO> items);
}