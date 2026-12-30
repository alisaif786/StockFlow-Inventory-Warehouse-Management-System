package com.stockflow.inventory_management;

import com.stockflow.inventory_management.entity.Product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.OptimisticLockException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OptimisticLockingIntegrationTest {

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void shouldPreventConcurrentUpdatesUsingOptimisticLocking() {

        // Arrange: Create initial productt
        EntityManager setupEm =
                entityManagerFactory.createEntityManager();

        setupEm.getTransaction().begin();

        Product product = new Product();
        product.setName("Test Laptop");
        product.setSku("TEST-LAPTOP-001");
        product.setQuantity(10);

        setupEm.persist(product);
        setupEm.getTransaction().commit();

        Long productId = product.getId();
        setupEm.close();

        // Create two independent EntityManagers
        EntityManager emA =
                entityManagerFactory.createEntityManager();

        EntityManager emB =
                entityManagerFactory.createEntityManager();

        EntityTransaction txA = emA.getTransaction();
        EntityTransaction txB = emB.getTransaction();

        try {
            // Transaction A reads product
            txA.begin();
            Product productA = emA.find(Product.class, productId);

            // Transaction B reads the same product
            txB.begin();
            Product productB = emB.find(Product.class, productId);

            assertEquals(0L, productA.getVersion());
            assertEquals(0L, productB.getVersion());

            //Transaction A updates quantity
            productA.setQuantity(15);
            txA.commit();

            // Transaction B tries updating using stale version
            productB.setQuantity(18);

            // Expected: optimistic locking failure
            RuntimeException exception = assertThrows(
                    RuntimeException.class,
                    txB::commit
            );

            assertTrue(
                    hasOptimisticLockCause(exception),
                    "Expected an optimistic locking exception"
            );
        } finally {
            if (txA.isActive()) {
                txA.rollback();
            }
            if (txB.isActive()) {
                txB.rollback();
            }
            emA.close();
            emB.close();
        }

        // Verify final database quantityy
        EntityManager verifyEm =
                entityManagerFactory.createEntityManager();

        Product finalProduct =
                verifyEm.find(Product.class, productId);

        assertEquals(15, finalProduct.getQuantity());

        verifyEm.close();
    }

    private boolean hasOptimisticLockCause(Throwable exception) {

        Throwable current = exception;

        while(current != null) {
            if(current instanceof OptimisticLockException
                    || current instanceof org.hibernate.StaleObjectStateException) {
                return true;
            }

            current = current.getCause();
        }
        return false;
    }
}