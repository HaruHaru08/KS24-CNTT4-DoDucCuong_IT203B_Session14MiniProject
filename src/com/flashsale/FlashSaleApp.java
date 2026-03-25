package com.flashsale;

import com.flashsale.dao.ProductDAO;
import com.flashsale.dao.UserDAO;
import com.flashsale.entity.BuyerSummary;
import com.flashsale.entity.CategoryRevenue;
import com.flashsale.entity.OrderItem;
import com.flashsale.entity.OrderRequest;
import com.flashsale.entity.OrderResult;
import com.flashsale.entity.Product;
import com.flashsale.entity.User;
import com.flashsale.service.OrderService;
import com.flashsale.service.ReportService;
import com.flashsale.test.ConcurrencyTest;
import com.flashsale.util.DatabaseInitializer;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FlashSaleApp {
    private final UserDAO userDAO;
    private final ProductDAO productDAO;
    private final OrderService orderService;
    private final ReportService reportService;
    private final Scanner scanner;

    public FlashSaleApp() {
        this.userDAO = new UserDAO();
        this.productDAO = new ProductDAO();
        this.orderService = new OrderService();
        this.reportService = new ReportService();
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        if (!DatabaseInitializer.initialize()) {
            System.err.println("Ung dung dung lai vi chua ket noi duoc database.");
            System.err.println("Cau hinh bang bien moi truong DB_URL, DB_USER, DB_PASSWORD neu can.");
            return;
        }

        new FlashSaleApp().runMenu();
    }

    private void runMenu() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> createUser();
                    case "2" -> listUsers();
                    case "3" -> createProduct();
                    case "4" -> listProducts();
                    case "5" -> updateProduct();
                    case "6" -> deleteProduct();
                    case "7" -> placeOrder();
                    case "8" -> showTopBuyers();
                    case "9" -> showCategoryRevenue();
                    case "10" -> ConcurrencyTest.runTest();
                    case "0" -> running = false;
                    default -> System.out.println("Lua chon khong hop le.");
                }
            } catch (Exception exception) {
                System.out.println("Thao tac that bai: " + exception.getMessage());
            }

            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("=== FLASH SALE MENU ===");
        System.out.println("1. Them user");
        System.out.println("2. Danh sach user");
        System.out.println("3. Them san pham");
        System.out.println("4. Danh sach san pham");
        System.out.println("5. Sua san pham");
        System.out.println("6. Xoa san pham");
        System.out.println("7. Dat hang");
        System.out.println("8. Bao cao top 5 nguoi mua");
        System.out.println("9. Bao cao doanh thu theo danh muc");
        System.out.println("10. Chay test 50 threads");
        System.out.println("0. Thoat");
        System.out.print("Chon: ");
    }

    private void createUser() throws SQLException {
        System.out.print("Nhap username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Nhap email: ");
        String email = scanner.nextLine().trim();

        int userId = userDAO.createUser(username, email);
        System.out.println("Tao user thanh cong. ID = " + userId);
    }

    private void listUsers() throws SQLException {
        List<User> users = userDAO.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("Chua co user nao.");
            return;
        }

        for (User user : users) {
            System.out.println(user.getId() + " | " + user.getUsername() + " | " + user.getEmail());
        }
    }

    private void createProduct() throws SQLException {
        System.out.print("Ten san pham: ");
        String name = scanner.nextLine().trim();
        System.out.print("Danh muc: ");
        String category = scanner.nextLine().trim();
        System.out.print("Gia: ");
        double price = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("So luong ton: ");
        int quantity = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Mo ta: ");
        String description = scanner.nextLine().trim();

        int productId = productDAO.createProduct(name, category, price, quantity, description);
        System.out.println("Tao san pham thanh cong. ID = " + productId);
    }

    private void listProducts() throws SQLException {
        List<Product> products = productDAO.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("Chua co san pham nao.");
            return;
        }

        for (Product product : products) {
            System.out.println(product.getId() + " | " + product.getName() + " | " + product.getCategory()
                    + " | gia=" + product.getPrice() + " | ton=" + product.getQuantity()
                    + " | " + product.getDescription());
        }
    }

    private void updateProduct() throws SQLException {
        System.out.print("Nhap ID san pham can sua: ");
        int productId = Integer.parseInt(scanner.nextLine().trim());
        Product existing = productDAO.getProductById(productId);
        if (existing == null) {
            System.out.println("Khong tim thay san pham.");
            return;
        }

        System.out.print("Ten moi [" + existing.getName() + "]: ");
        String name = readOrDefault(existing.getName());
        System.out.print("Danh muc moi [" + existing.getCategory() + "]: ");
        String category = readOrDefault(existing.getCategory());
        System.out.print("Gia moi [" + existing.getPrice() + "]: ");
        double price = readDoubleOrDefault(existing.getPrice());
        System.out.print("Ton kho moi [" + existing.getQuantity() + "]: ");
        int quantity = readIntOrDefault(existing.getQuantity());
        System.out.print("Mo ta moi [" + existing.getDescription() + "]: ");
        String description = readOrDefault(existing.getDescription());

        Product updated = new Product(productId, name, category, price, quantity, description);
        productDAO.updateProduct(updated);
        System.out.println("Cap nhat san pham thanh cong.");
    }

    private void deleteProduct() throws SQLException {
        System.out.print("Nhap ID san pham can xoa: ");
        int productId = Integer.parseInt(scanner.nextLine().trim());
        productDAO.deleteProduct(productId);
        System.out.println("Xoa san pham thanh cong.");
    }

    private void placeOrder() {
        try {
            System.out.print("Nhap ID user: ");
            int userId = Integer.parseInt(scanner.nextLine().trim());
            List<OrderItem> items = new ArrayList<>();

            while (true) {
                System.out.print("Nhap ID san pham: ");
                int productId = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Nhap so luong: ");
                int quantity = Integer.parseInt(scanner.nextLine().trim());
                items.add(new OrderItem(productId, quantity));

                System.out.print("Them san pham khac? (y/n): ");
                String more = scanner.nextLine().trim();
                if (!more.equalsIgnoreCase("y")) {
                    break;
                }
            }

            OrderResult result = orderService.placeOrder(new OrderRequest(userId, items));
            System.out.println(result.getMessage());
            if (result.getOrderId() != null) {
                System.out.println("Order ID: " + result.getOrderId());
            }
        } catch (Exception exception) {
            System.out.println("Dat hang that bai: " + exception.getMessage());
        }
    }

    private void showTopBuyers() throws SQLException {
        List<BuyerSummary> buyers = reportService.getTopBuyers();
        if (buyers.isEmpty()) {
            System.out.println("Chua co du lieu.");
            return;
        }

        for (BuyerSummary buyer : buyers) {
            System.out.println(buyer.getUsername() + " | so luong mua=" + buyer.getTotalItems()
                    + " | tong chi=" + buyer.getTotalSpent());
        }
    }

    private void showCategoryRevenue() throws SQLException {
        List<CategoryRevenue> revenues = reportService.getCategoryRevenue();
        if (revenues.isEmpty()) {
            System.out.println("Chua co du lieu.");
            return;
        }

        for (CategoryRevenue revenue : revenues) {
            System.out.println(revenue.getCategory() + " | da ban=" + revenue.getTotalUnitsSold()
                    + " | doanh thu=" + revenue.getRevenue());
        }
    }

    private String readOrDefault(String defaultValue) {
        String value = scanner.nextLine().trim();
        return value.isEmpty() ? defaultValue : value;
    }

    private int readIntOrDefault(int defaultValue) {
        String value = scanner.nextLine().trim();
        return value.isEmpty() ? defaultValue : Integer.parseInt(value);
    }

    private double readDoubleOrDefault(double defaultValue) {
        String value = scanner.nextLine().trim();
        return value.isEmpty() ? defaultValue : Double.parseDouble(value);
    }
}
