package com.example.utils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * JPA Utility class để quản lý EntityManagerFactory và EntityManager
 * Thay thế DatabaseConnection.java trong JDBC
 * 
 * @author Migration from JDBC to JPA
 */
public class JPAUtil {
    
    private static EntityManagerFactory entityManagerFactory;
    private static final String PERSISTENCE_UNIT_NAME = "WebJavaPU";
    
    static {
        try {
            // Khởi tạo EntityManagerFactory khi class được load
            entityManagerFactory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
            System.out.println("✅ JPA EntityManagerFactory initialized successfully for: " + PERSISTENCE_UNIT_NAME);
        } catch (Exception e) {
            System.err.println("❌ Failed to create EntityManagerFactory: " + e.getMessage());
            e.printStackTrace();
            throw new ExceptionInInitializerError("Failed to initialize JPA");
        }
    }
    
    /**
     * Lấy EntityManager mới cho mỗi transaction
     * 
     * @return EntityManager instance
     */
    public static EntityManager getEntityManager() {
        if (entityManagerFactory == null) {
            throw new IllegalStateException("EntityManagerFactory is not initialized");
        }
        return entityManagerFactory.createEntityManager();
    }
    
    /**
     * Kiểm tra EntityManagerFactory có đang hoạt động không
     * 
     * @return true nếu đang hoạt động
     */
    public static boolean isActive() {
        return entityManagerFactory != null && entityManagerFactory.isOpen();
    }
    
    /**
     * Đóng EntityManagerFactory khi ứng dụng shutdown
     * Nên được gọi trong ServletContextListener hoặc shutdown hook
     */
    public static void close() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
            System.out.println("✅ EntityManagerFactory closed successfully");
        }
    }
    
    /**
     * Thực hiện transaction với EntityManager (utility method)
     * 
     * @param action Functional interface để thực hiện các operation
     */
    public static void executeInTransaction(EntityManagerAction action) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            action.execute(em);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Transaction failed", e);
        } finally {
            em.close();
        }
    }
    
    /**
     * Thực hiện query với EntityManager (utility method cho read operations)
     * 
     * @param <T> Return type
     * @param query Functional interface để thực hiện query
     * @return Result từ query
     */
    public static <T> T executeQuery(EntityManagerQuery<T> query) {
        EntityManager em = getEntityManager();
        try {
            return query.execute(em);
        } finally {
            em.close();
        }
    }
    
    /**
     * Functional interface cho transaction operations
     */
    @FunctionalInterface
    public interface EntityManagerAction {
        void execute(EntityManager em);
    }
    
    /**
     * Functional interface cho query operations
     */
    @FunctionalInterface
    public interface EntityManagerQuery<T> {
        T execute(EntityManager em);
    }
}