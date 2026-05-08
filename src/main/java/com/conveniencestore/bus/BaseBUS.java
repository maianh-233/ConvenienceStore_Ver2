package com.conveniencestore.bus;

import com.conveniencestore.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.function.Supplier;

public abstract class BaseBUS {

    /**
     * Phương thức trừu tượng để inject session vào các DAO tương ứng trong BUS con.
     */
    protected abstract void injectSession(Session session);

    /*
     * =====================================================
     * WRITE TRANSACTION (insert / update / delete)
     * =====================================================
     */

    protected <T> T execute(Supplier<T> action, String errorMessage) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();
            injectSession(session);

            T result = action.get();
            tx.commit();
            return result;

        } catch (RuntimeException ex) {
        
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            // Đảm bảo message không bao giờ null khi ném lên UI
            if (ex.getMessage() == null) {
                throw new RuntimeException(errorMessage, ex);
            }
            throw ex;

        } catch (Exception ex) {
         
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }

            ex.printStackTrace();
            throw new RuntimeException(errorMessage, ex);

        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    protected void executeVoid(Runnable action, String errorMessage) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();
            injectSession(session);

            action.run();
            tx.commit();

        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            ex.printStackTrace(); // 👈 DÒNG CẦN THÊM
            throw ex;

        } catch (Exception ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }

            ex.printStackTrace();
            throw new RuntimeException(errorMessage, ex);

        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    /*
     * =====================================================
     * READ ONLY TRANSACTION
     * =====================================================
     */

    protected <T> T executeReadOnly(Supplier<T> action) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            injectSession(session);

            T result = action.get();
            tx.commit();
            return result;

        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }

            
            e.printStackTrace();

            throw e;
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    /*
     * =====================================================
     * ASSERT HELPERS 
     * =====================================================
     */

    protected void ensureTrue(boolean condition, String message) {
        if (!condition)
            throw new RuntimeException(message);
    }

    protected void ensureFalse(boolean condition, String message) {
        if (condition)
            throw new RuntimeException(message);
    }
}