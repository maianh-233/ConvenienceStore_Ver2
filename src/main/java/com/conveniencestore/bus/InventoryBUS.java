package com.conveniencestore.bus;

import java.util.List;

import org.hibernate.Session;

import com.conveniencestore.DTO.LowInventoryDTO;
import com.conveniencestore.dao.InventoryDAO;
import com.conveniencestore.entity.Inventory;

public class InventoryBUS extends BaseBUS {

    private final InventoryDAO inventoryDAO = new InventoryDAO();

    @Override
    protected void injectSession(Session session) {
        inventoryDAO .setSession(session);
    }

    /* ================= COUNT LOW STOCK ================= */

    public long countLowStock(int threshold) {
        return executeReadOnly(() ->
            inventoryDAO.countLowStock(threshold)
        );
    }

    /* ================= FIND LOW STOCK ================= */
    
    public List<LowInventoryDTO> findLowStock(int threshold) {
        return executeReadOnly(() ->
            inventoryDAO.getLowInventoryProducts(threshold)
        );
    }
        

}