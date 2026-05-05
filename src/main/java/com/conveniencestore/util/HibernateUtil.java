package com.conveniencestore.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HibernateUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(HibernateUtil.class);

    private HibernateUtil() {}

    private static class SessionFactoryHolder {

        private static final SessionFactory INSTANCE = buildSessionFactory();

        private static SessionFactory buildSessionFactory() {
            try {
                // Load driver cho chắc (XAMPP + Windows)
                Class.forName("com.mysql.cj.jdbc.Driver");

                Configuration configuration = new Configuration();
                configuration.configure("hibernate.cfg.xml");

                // ===== ADD ENTITY =====
                configuration.addAnnotatedClass(com.conveniencestore.entity.User.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.Role.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.Product.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.Customer.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.Payment.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.Inventory.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.Unit.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.Category.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.Supplier.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.Promotion.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.RolePermission.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.Order.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.OrderItem.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.Import.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.ImportItem.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.InventoryExport.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.InventoryExportItem.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.Permission.class);
                configuration.addAnnotatedClass(com.conveniencestore.entity.PermissionGroup.class);

                SessionFactory sf = configuration.buildSessionFactory();
                LOGGER.info("Hibernate SessionFactory created successfully");
                return sf;

            } catch (Exception e) {
                LOGGER.error("❌ Lỗi khởi tạo Hibernate SessionFactory", e);
                throw new ExceptionInInitializerError(e);
            }
        }
    }

    public static SessionFactory getSessionFactory() {
        return SessionFactoryHolder.INSTANCE;
    }

    public static void shutdown() {
        SessionFactory sf = SessionFactoryHolder.INSTANCE;
        if (sf != null && !sf.isClosed()) {
            sf.close();
            LOGGER.info("Hibernate SessionFactory closed");
        }
    }
}