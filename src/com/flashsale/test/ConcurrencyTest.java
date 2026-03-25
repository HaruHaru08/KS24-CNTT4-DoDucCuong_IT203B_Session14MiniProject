package com.flashsale.test;

import com.flashsale.dao.OrderDAO;
import com.flashsale.dao.ProductDAO;
import com.flashsale.dao.UserDAO;
import com.flashsale.entity.OrderResult;
import com.flashsale.service.OrderService;
import java.sql.SQLException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrencyTest {
    private static final int THREAD_COUNT = 50;
    private static final int INITIAL_STOCK = 10;

    public static void runTest() throws SQLException {
        System.out.println("\n=== Concurrency Test: 50 threads / stock 10 ===");

        ProductDAO productDAO = new ProductDAO();
        UserDAO userDAO = new UserDAO();
        OrderDAO orderDAO = new OrderDAO();

        int userId = userDAO.createUserIfAbsent("load_tester", "load@test.local");
        int productId = productDAO.createProductIfAbsent(
                "Limited Sneaker",
                "Fashion",
                199.99,
                INITIAL_STOCK,
                "San pham dung de test overselling"
        );
        productDAO.resetProductStock(productId, INITIAL_STOCK);

        OrderService orderService = new OrderService();
        ExecutorService executorService = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch ready = new CountDownLatch(THREAD_COUNT);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(THREAD_COUNT);
        AtomicInteger successCount = new AtomicInteger();
        AtomicInteger failureCount = new AtomicInteger();

        for (int i = 0; i < THREAD_COUNT; i++) {
            executorService.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    OrderResult result = orderService.placeOrder(userId, productId, 1);
                    if (result.isSuccess()) {
                        successCount.incrementAndGet();
                    } else {
                        failureCount.incrementAndGet();
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        try {
            ready.await(10, TimeUnit.SECONDS);
            start.countDown();
            done.await(1, TimeUnit.MINUTES);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } finally {
            executorService.shutdownNow();
        }

        int remainingStock = productDAO.getProductById(productId).getQuantity();
        int successfulOrders = orderDAO.countOrdersByProduct(productId);

        System.out.println("So luong mua thanh cong: " + successCount.get());
        System.out.println("So luong mua that bai: " + failureCount.get());
        System.out.println("So don hang da ghi nhan: " + successfulOrders);
        System.out.println("Ton kho cuoi cung: " + remainingStock);
        System.out.println("Ket luan: " + (remainingStock >= 0 && successCount.get() <= INITIAL_STOCK
                ? "Khong oversell."
                : "Phat hien loi oversell."));
    }
}
