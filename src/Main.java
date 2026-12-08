import java.util.*;
import java.sql.*;

public class Main {
    static int billCounter = 1;

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);
        Connection con = null;
        try {

            /* connection created */
           con = DriverManager.getConnection(
                    "jdbc:mysql://mysql:3306/inventorydb",
                    "root",
                    System.getenv("MYSQL_ROOT_PASSWORD"));

            /* table product created */
            String sql = "CREATE TABLE IF NOT EXISTS products (id INT PRIMARY KEY, name VARCHAR(50), price DOUBLE, stock INT)";
            Statement st = con.createStatement();
            st.executeUpdate(sql);

            /* table customer created */
            String customerTable = "CREATE TABLE IF NOT EXISTS customers(customer_id INT PRIMARY KEY,name VARCHAR(50),category VARCHAR(20))";
            Statement customerStmt = con.createStatement();
            customerStmt.executeUpdate(customerTable);

            /* value inserted */
            PreparedStatement insert = con
                    .prepareStatement("INSERT IGNORE INTO products (id , name, price, stock) VALUES (?, ?, ?, ?)");

            insert.setInt(1, 101);
            insert.setString(2, "Keyboard");
            insert.setDouble(3, 1200);
            insert.setInt(4, 5);
            insert.executeUpdate();

            insert.setInt(1, 102);
            insert.setString(2, "Mouse");
            insert.setDouble(3, 600);
            insert.setInt(4, 10);
            insert.executeUpdate();

            insert.setInt(1, 103);
            insert.setString(2, "Headphones");
            insert.setDouble(3, 2000);
            insert.setInt(4, 4);
            insert.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }

        while (true) {
            try {

                System.out.println("\n===== Menu =====");
                System.out.println("1. Create New Bill");
                System.out.println("2. Exit");
                System.out.print("Enter Choice : ");

                int choice = input.nextInt();

                switch (choice) {

                    case 1:

                        int billId = billCounter++;
                        System.out.print("Customer ID : ");
                        int cid = input.nextInt();
                        input.nextLine();

                        String checkCustomer = "SELECT * FROM customers WHERE customer_id=?";
                        PreparedStatement checkstmt = con.prepareStatement(checkCustomer);
                        checkstmt.setInt(1, cid);
                        ResultSet cres = checkstmt.executeQuery();

                        if (cres.next()) {
                            System.out.println("Customer ID Already Exists! Enter a different ID.");
                            continue;
                        }

                        System.out.print("Customer Name : ");
                        String cname = input.nextLine().toUpperCase();

                        System.out.println("1. Regular");
                        System.out.println("2. Premium");
                        System.out.print("Choice : ");

                        int type = input.nextInt();

                        Customer customer;
                        String Category;

                        if (type == 1) {
                            Category = "Regular";
                            customer = new RegularCustomer(cid, cname);
                        } else {
                            Category = "Premium";
                            customer = new PremiumCustomer(cid, cname);
                        }

                        PreparedStatement customerInsert = con.prepareStatement(
                                "insert ignore into customers(customer_id,name,category) values(?,?,?)");

                        customerInsert.setInt(1, cid);
                        customerInsert.setString(2, cname);
                        customerInsert.setString(3, Category);
                        customerInsert.executeUpdate();

                        System.out.println("\nBill Created Successfully!");
                        System.out.println("Bill ID : " + billId);

                        boolean couponApplied = false;
                        boolean billClosed = false;

                        Cart cart = new Cart();

                        while (true) {

                            System.out.println("\n===== BILL MENU =====");
                            System.out.println("1. View Products");
                            System.out.println("2. Add Product");
                            System.out.println("3. Remove Product");
                            System.out.println("4. View Current Bill");
                            System.out.println("5. Apply Coupon");
                            System.out.println("6. Checkout");
                            System.out.println("7. Cancel Bill");

                            System.out.print("Enter Choice: ");
                            int billChoice = input.nextInt();

                            Product selected = null;
                            int qty = 0;

                            switch (billChoice) {

                                case 1:

                                    Statement stmt = con.createStatement();
                                    ResultSet rs = stmt.executeQuery("SELECT * FROM products");

                                    System.out.println("\nProducts");

                                    while (rs.next()) {
                                        System.out.println(rs.getInt("id") + " " + rs.getString("name")
                                                + " Price: Rs." + rs.getDouble("price")
                                                + " Stock: " + rs.getInt("stock"));
                                    }
                                    break;

                                case 2:

                                    Statement stamt = con.createStatement();
                                    ResultSet res = stamt.executeQuery("SELECT * FROM products");

                                    System.out.println("\nProducts");

                                    while (res.next()) {
                                        System.out.println(res.getInt("id") + " "
                                                + res.getString("name")
                                                + " Price: Rs." + res.getDouble("price")
                                                + " Stock: " + res.getInt("stock"));
                                    }

                                    System.out.print("Product ID : ");
                                    int pid = input.nextInt();

                                    PreparedStatement ps = con.prepareStatement(
                                            "SELECT * FROM products WHERE id=?");

                                    ps.setInt(1, pid);

                                    ResultSet productRes = ps.executeQuery();

                                    if (!productRes.next()) {
                                        System.out.println("Invalid Product");
                                        break;
                                    }

                                    selected = new Product(
                                            productRes.getInt("id"),
                                            productRes.getString("name"),
                                            productRes.getDouble("price"),
                                            productRes.getInt("stock"));

                                    System.out.print("Quantity : ");
                                    qty = input.nextInt();

                                    if (qty <= 0) {
                                        System.out.println("Invalid Quantity");
                                        break;
                                    }

                                    cart.addProduct(selected, qty);
                                    break;

                                case 3:

                                    System.out.print("Product ID to Remove : ");
                                    int removeId = input.nextInt();

                                    cart.removeProduct(removeId);
                                    break;

                                case 4:

                                    if (cart.count == 0) {
                                        System.out.println("Cart is Empty");
                                    } else {
                                        cart.displayCart();
                                    }

                                    break;

                                case 5:

                                    if (couponApplied) {
                                        System.out.println("Coupon Already Applied");
                                    } else {
                                        couponApplied = true;
                                        System.out.println("5% Coupon Applied");
                                    }
                                    break;

                                case 6:

                                    if (cart.count == 0) {
                                        System.out.println("Add Product First");
                                        break;
                                    }

                                    cart.displayCart();

                                    double subtotal = cart.getSubtotal();

                                    double rate;

                                    if (type == 1) {
                                        rate = 5;
                                    } else {
                                        rate = 15;
                                    }

                                    double customerDiscount = subtotal * rate / 100;
                                    double amount = subtotal - customerDiscount;

                                    double couponDiscount = 0;

                                    if (couponApplied) {
                                        couponDiscount = amount * 5 / 100;
                                        amount = amount - couponDiscount;
                                    }

                                    System.out.println("Subtotal : Rs." + subtotal);
                                    System.out.println("Customer Discount : Rs." + customerDiscount);
                                    System.out.println("Coupon Discount : Rs." + couponDiscount);
                                    System.out.println("Final Amount : Rs." + amount);

                                    System.out.println("\nPayment");
                                    System.out.println("1. UPI");
                                    System.out.println("2. Card");
                                    System.out.println("3. Cash");

                                    int paymentChoice = input.nextInt();

                                    Payment payment = null;

                                    switch (paymentChoice) {

                                        case 1:
                                            payment = new UPI(amount);
                                            break;

                                        case 2:
                                            payment = new Card(amount);
                                            break;

                                        case 3:
                                            payment = new Cash(amount);
                                            break;

                                        default:
                                            System.out.println("Invalid Payment");
                                            break;
                                    }

                                    if (payment == null) {
                                        break;
                                    }

                                    System.out.print("Confirm Checkout(Y/N): ");
                                    char confirm = input.next().charAt(0);

                                    if (confirm == 'Y' || confirm == 'y') {

                                        boolean stockAvailable = true;

                                        for (int i = 0; i < cart.count; i++) {

                                            PreparedStatement check = con.prepareStatement(
                                                    "SELECT stock FROM products WHERE id=?");

                                            check.setInt(1, cart.products[i].id);

                                            ResultSet checkRes = check.executeQuery();

                                            if (checkRes.next()) {
                                                if (cart.quantities[i] > checkRes.getInt("stock")) {
                                                    stockAvailable = false;
                                                }
                                            } else {
                                                stockAvailable = false;
                                            }
                                        }

                                        if (!stockAvailable) {
                                            System.out.println("Stock Not Available");
                                            break;
                                        }

                                        for (int i = 0; i < cart.count; i++) {

                                            PreparedStatement update = con.prepareStatement(
                                                    "UPDATE products SET stock = stock - ? WHERE id=?");

                                            update.setInt(1, cart.quantities[i]);
                                            update.setInt(2, cart.products[i].id);

                                            update.executeUpdate();
                                        }

                                        System.out.println("\n===== FINAL BILL =====");
                                        System.out.println("Bill ID : " + billId);
                                        System.out.println("Customer : " + cname);

                                        cart.displayCart();

                                        System.out.println("Final Amount : Rs." + amount);

                                        payment.calculateFee();
                                        payment.generateReceipt();

                                        System.out.println("Bill Closed");
                                        break;

                                    } else {
                                        System.out.println("Checkout Cancelled");
                                    }

                                    break;

                                case 7:

                                    System.out.println("Bill Cancelled");
                                    billClosed = true;
                                    break;

                                default:
                                    System.out.println("Invalid Choice");

                            }

                            if (billClosed) {
                                break;
                            }
                        }

                    case 2:
                        System.out.println("Thank You");
                        System.exit(0);

                    default:
                        System.out.println("Invalid Choice");
                }

            } catch (InputMismatchException e) {
                System.out.println("Invalid Input!");
                input.nextLine();

            } catch (SQLException e) {
                System.out.println("Database Error: " + e.getMessage());
            }
        }
    }
}

class Product {
    int id;
    String name;
    double price;
    int stock;

    Product(int id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    void displayProduct() {
        System.out.println(id + " " + name + " Price: Rs." + price + " Stock: " + stock);
    }
}

abstract class Customer {
    int customerId;
    String name;

    Customer(int customerId, String name) {
        this.customerId = customerId;
        this.name = name;
    }

    abstract double discountRate(double amount);
}

class RegularCustomer extends Customer {

    RegularCustomer(int id, String name) {
        super(id, name);
    }

    double discountRate(double amount) {
        return amount - amount * 0.05;
    }
}

class PremiumCustomer extends Customer {

    PremiumCustomer(int id, String name) {
        super(id, name);
    }

    double discountRate(double amount) {
        return amount - amount * 0.15;
    }
}

class Discount {

    double apply(double amount, double rate) {
        return amount - amount * rate;
    }

    double apply(double amount, double rate, double couponRate) {
        amount = amount - amount * rate;
        return amount - amount * couponRate;
    }
}

class Bill {

    Customer customer;
    Product product;
    int quantity;
    boolean couponApplied;

    Bill(Customer customer, Product product, int quantity, boolean couponApplied) {
        this.customer = customer;
        this.product = product;
        this.quantity = quantity;
        this.couponApplied = couponApplied;
    }

    double generateBill() {
        double total = product.price * quantity;
        Discount d = new Discount();
        if (customer instanceof RegularCustomer) {
            if (couponApplied) {
                return d.apply(total, 0.05, 0.05);
            }
            return d.apply(total, 0.05);
        }

        if (couponApplied) {
            return d.apply(total, 0.15, 0.05);
        }
        return d.apply(total,
                0.15);
    }
}

interface Receipt {

    void generateReceipt();
}

abstract class Payment
        implements Receipt {

    double amount;

    Payment(double amount) {
        this.amount = amount;
    }

    abstract void calculateFee();
}

class UPI extends Payment {

    UPI(double amount) {
        super(amount);
    }

    void calculateFee() {

        System.out.println("Payment Mode : UPI");
        System.out.println("Amount Paid : Rs." + amount);
    }

    public void generateReceipt() {
        System.out.println("UPI Payment Successful");
    }
}

class Cash extends Payment {

    Cash(double amount) {
        super(amount);
    }

    void calculateFee() {
        System.out.println("Payment Mode : Cash");
        System.out.println("Amount Paid : Rs." + amount);
    }

    public void generateReceipt() {
        System.out.println("Cash Received");
    }
}

class Card extends Payment {

    Card(double amount) {
        super(amount);
    }

    void calculateFee() {

        double fee = amount * 0.02;

        System.out.println("Payment Mode : Card");

        System.out.println("Transaction Fee : Rs." + fee);

        System.out.println("Total Paid : Rs." + (amount + fee));
    }

    public void generateReceipt() {
        System.out.println("Card Payment Successful");
    }
}

class Cart {

    Product[] products = new Product[3];
    int[] quantities = new int[3];
    int count = 0;

    void addProduct(Product p, int qty) {

        for (int i = 0; i < count; i++) {

            if (products[i].id == p.id) {

                if (quantities[i] + qty > p.stock) {
                    System.out.println("Insufficient Stock");
                    return;
                }

                quantities[i] += qty;
                System.out.println("Quantity Updated in Cart");
                return;
            }
        }

        if (count == 3) {
            System.out.println("Cart is Full");
            return;
        }

        if (qty > p.stock) {
            System.out.println("Insufficient Stock");
            return;
        }

        products[count] = p;
        quantities[count] = qty;
        count++;

        System.out.println("Product Added to Cart");
    }

    void removeProduct(int pid) {

        for (int i = 0; i < count; i++) {

            if (products[i].id == pid) {

                for (int j = i; j < count - 1; j++) {
                    products[j] = products[j + 1];
                    quantities[j] = quantities[j + 1];
                }

                count--;
                products[count] = null;
                quantities[count] = 0;

                System.out.println("Product Removed");
                return;
            }
        }

        System.out.println("Product Not Found in Cart");
    }

    void displayCart() {

        if (count == 0) {
            System.out.println("Cart is Empty");
            return;
        }

        double total = 0;

        System.out.println("\n===== CURRENT BILL =====");

        for (int i = 0; i < count; i++) {

            double amount = products[i].price * quantities[i];

            System.out.println(products[i].name
                    + " Quantity: " + quantities[i]
                    + " Price: Rs." + products[i].price
                    + " Total: Rs." + amount);

            total += amount;
        }

        System.out.println("Subtotal : Rs." + total);
    }

    double getSubtotal() {

        double total = 0;

        for (int i = 0; i < count; i++) {
            total += products[i].price * quantities[i];
        }

        return total;
    }
}
