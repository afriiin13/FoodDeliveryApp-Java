/*// Part 1: Java Swing Food Delivery App
// Theme: Brown-Light Brown-White
// Includes: Full OOP Backend, Category & Food Logic, Login/Register UI with styled theme
// NOTE: Put your food images in a folder named "images" next to this .java file

import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.BorderLayout;
import java.awt.Image;
import java.awt.event.*;
import javax.swing.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.io.File;

import java.awt.*;









// Abstract User Class (Abstraction)
abstract class User {
    protected String name, email, password;
    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }
    public abstract void showDashboard(); // Polymorphism
}

// Admin Class (Inheritance)
class Admin extends User {
    public Admin(String name, String email, String password) {
        super(name, email, password);
    }
    public void showDashboard() {
        new AdminPanel();
    }
}

// Customer Class (Inheritance + Encapsulation)
class Customer extends User {
    private List<FoodItem> cart = new ArrayList<>();
    private List<Order> orderHistory = new ArrayList<>();

    public Customer(String name, String email, String password) {
        super(name, email, password);
    }
    public void addToCart(FoodItem item) {
        cart.add(item);
    }
    public void removeFromCart(FoodItem item) {
        cart.remove(item);
    }
    public void placeOrder() {
        if (!cart.isEmpty()) {
            Order order = new Order(this, cart);
            orderHistory.add(order);
            OrderDB.orders.add(order);
            cart.clear();
        }
    }
    public List<FoodItem> getCart() {
        return cart;
    }
    public List<Order> getOrderHistory() {
        return orderHistory;
    }
    public void showDashboard() {
        new CustomerPanel(this);
    }
}

// Category DB
class CategoryDB {
    public static List<String> categories = new ArrayList<>();
    static {
        categories.add("Burger");
        categories.add("Pizza");
        categories.add("Drinks");
    }
}

// FoodItem (Encapsulation)
class FoodItem {
    int id;
    String name;
    double price;
    String category;
    String imagePath;

    public FoodItem(int id, String name, double price, String category, String imagePath) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.imagePath = imagePath;
    }
    public String toString() {
        return id + ". " + name + " ($" + price + ") - [" + category + "]";
    }
}

// Order + Delivery
class Order {
    Customer customer;
    List<FoodItem> items;
    double total;
    Delivery delivery;

    public Order(Customer customer, List<FoodItem> items) {
        this.customer = customer;
        this.items = new ArrayList<>(items);
        this.total = 0;
        for (FoodItem f : items) this.total += f.price;
        this.delivery = new Delivery();
    }
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (FoodItem f : items) sb.append(f.toString()).append("\n");
        sb.append("Total: $").append(total).append("\n");
        sb.append("Delivery: ").append(delivery);
        return sb.toString();
    }
}

class Delivery {
    String status = "Pending";
    String date = "Not Assigned";

    public void update(String status, String date) {
        this.status = status;
        this.date = date;
    }
    public String toString() {
        return "Status: " + status + ", Date: " + date;
    }
}

// Databases
class FoodDB {
    static List<FoodItem> foods = new ArrayList<>();
    static int nextId = 1;
    public static void addFood(String name, double price, String category, String imagePath) {
        foods.add(new FoodItem(nextId++, name, price, category, imagePath));
    }
    public static List<FoodItem> getFoods() {
        return foods;
    }
    public static List<FoodItem> search(String keyword) {
        List<FoodItem> result = new ArrayList<>();
        for (FoodItem f : foods) {
            if (f.name.toLowerCase().contains(keyword.toLowerCase())) result.add(f);
        }
        return result;
    }
}
class OrderDB {
    static List<Order> orders = new ArrayList<>();
}

// App Main Class + Theme Utils
public class FoodDeliveryAppGUI {
    static List<Customer> customers = new ArrayList<>();
    static Admin admin = new Admin("Admin", "admin.com", "a123");
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WelcomeFrame());
    }
    public static Color brown = new Color(102, 51, 0);
    public static Color lightBrown = new Color(204, 153, 102);
    public static Color offWhite = new Color(255, 248, 240);
    public static Font headerFont = new Font("Arial", Font.BOLD, 18);
    public static Font textFont = new Font("Arial", Font.PLAIN, 14);
}

// Styled Welcome Frame
class WelcomeFrame extends JFrame {
    public WelcomeFrame() {
        setTitle("🍽️ Food Delivery App");
        setSize(400, 300);
        setLayout(new GridLayout(4, 1));
        getContentPane().setBackground(FoodDeliveryAppGUI.offWhite);

        JLabel title = new JLabel("Welcome to Foodie App", SwingConstants.CENTER);
        title.setFont(FoodDeliveryAppGUI.headerFont);
        title.setForeground(FoodDeliveryAppGUI.brown);

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register (Customer Only)");

        loginBtn.setBackground(FoodDeliveryAppGUI.lightBrown);
        loginBtn.setFont(FoodDeliveryAppGUI.textFont);
        registerBtn.setBackground(FoodDeliveryAppGUI.lightBrown);
        registerBtn.setFont(FoodDeliveryAppGUI.textFont);

        loginBtn.addActionListener(e -> new LoginFrame(this));
        registerBtn.addActionListener(e -> new RegisterFrame());

        add(title);
        add(loginBtn);
        add(registerBtn);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }
}

// Login Frame
class LoginFrame extends JFrame {
    public LoginFrame(JFrame parent) {
        setTitle("Login Panel");
        setSize(350, 250);
        setLayout(new GridLayout(4, 2));
        getContentPane().setBackground(FoodDeliveryAppGUI.offWhite);

        JTextField email = new JTextField();
        JPasswordField pass = new JPasswordField();
        JComboBox<String> role = new JComboBox<>(new String[]{"Customer", "Admin"});
        JButton loginBtn = new JButton("Login");

        loginBtn.setBackground(FoodDeliveryAppGUI.lightBrown);

        add(new JLabel("Email:")); add(email);
        add(new JLabel("Password:")); add(pass);
        add(new JLabel("Role:")); add(role);
        add(new JLabel()); add(loginBtn);

        loginBtn.addActionListener(e -> {
            try {
                String em = email.getText();
                String pw = new String(pass.getPassword());
                String selected = (String) role.getSelectedItem();

                if (selected.equals("Customer")) {
                    for (Customer c : FoodDeliveryAppGUI.customers) {
                        if (c.email.equals(em) && c.password.equals(pw)) {
                            c.showDashboard();
                            dispose();
                            return;
                        }
                    }
                } else if (selected.equals("Admin")) {
                    if (FoodDeliveryAppGUI.admin.email.equals(em) && FoodDeliveryAppGUI.admin.password.equals(pw)) {
                        FoodDeliveryAppGUI.admin.showDashboard();
                        dispose();
                        return;
                    }
                }
                JOptionPane.showMessageDialog(this, "Invalid login credentials");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        setVisible(true);
    }
}

// Register Frame
class RegisterFrame extends JFrame {
    public RegisterFrame() {
        setTitle("Register as Customer");
        setSize(350, 250);
        setLayout(new GridLayout(4, 2));
        getContentPane().setBackground(FoodDeliveryAppGUI.offWhite);

        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JPasswordField pass = new JPasswordField();
        JButton registerBtn = new JButton("Register");

        registerBtn.setBackground(FoodDeliveryAppGUI.lightBrown);

        add(new JLabel("Name:")); add(name);
        add(new JLabel("Email:")); add(email);
        add(new JLabel("Password:")); add(pass);
        add(new JLabel()); add(registerBtn);

        registerBtn.addActionListener(e -> {
            try {
                FoodDeliveryAppGUI.customers.add(new Customer(name.getText(), email.getText(), new String(pass.getPassword())));
                JOptionPane.showMessageDialog(this, "Registration Successful!");
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        setVisible(true);
    }
}

// NEXT: AdminPanel and CustomerPanel in Part 2
// Continuing from previous part...
// Part 2: AdminPanel and CustomerPanel Implementation with GUI Functionalities

// AdminPanel GUI
class AdminPanel extends JFrame {
    public AdminPanel() {
        setTitle("Admin Panel");
        setSize(600, 400);
        getContentPane().setBackground(FoodDeliveryAppGUI.offWhite);
        setLayout(new BorderLayout());

        JLabel header = new JLabel("Admin Dashboard", SwingConstants.CENTER);
        header.setFont(FoodDeliveryAppGUI.headerFont);
        header.setForeground(FoodDeliveryAppGUI.brown);

        JPanel btnPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        btnPanel.setBackground(FoodDeliveryAppGUI.offWhite);

        JButton addCatBtn = new JButton("Add Category");
        JButton viewCatBtn = new JButton("View Categories");
        JButton addFoodBtn = new JButton("Add Food");
        JButton viewFoodBtn = new JButton("View Foods");
        JButton viewOrderBtn = new JButton("View Orders");
        JButton logoutBtn = new JButton("Logout");

        JButton[] btns = {addCatBtn, viewCatBtn, addFoodBtn, viewFoodBtn, viewOrderBtn, logoutBtn};
        for (JButton b : btns) {
            b.setBackground(FoodDeliveryAppGUI.lightBrown);
            b.setFont(FoodDeliveryAppGUI.textFont);
            btnPanel.add(b);
        }

        add(header, BorderLayout.NORTH);
        add(btnPanel, BorderLayout.CENTER);

        addCatBtn.addActionListener(e -> {
            String newCat = JOptionPane.showInputDialog("Enter new category:");
            if (newCat != null && !newCat.trim().isEmpty()) {
                CategoryDB.categories.add(newCat);
                JOptionPane.showMessageDialog(this, "Category added!");
            }
        });

        viewCatBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, String.join("\n", CategoryDB.categories));
        });

        addFoodBtn.addActionListener(e -> new AddFoodFrame());

        viewFoodBtn.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            for (FoodItem f : FoodDB.foods) sb.append(f.toString()).append("\n");
            JOptionPane.showMessageDialog(this, sb.toString());
        });

        viewOrderBtn.addActionListener(e -> new ViewOrdersFrame());

        logoutBtn.addActionListener(e -> {
            dispose();
            new WelcomeFrame();
        });

        setVisible(true);
    }
}

// AddFoodFrame
class AddFoodFrame extends JFrame {
    public AddFoodFrame() {
        setTitle("Add Food Item");
        setSize(400, 400);
        setLayout(new GridLayout(6, 2));
        getContentPane().setBackground(FoodDeliveryAppGUI.offWhite);

        JTextField name = new JTextField();
        JTextField price = new JTextField();
        JComboBox<String> category = new JComboBox<>(CategoryDB.categories.toArray(new String[0]));
        JTextField imgPath = new JTextField();
        JButton browseBtn = new JButton("Browse");
        JButton addBtn = new JButton("Add Food");

        browseBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            int option = chooser.showOpenDialog(this);
            if (option == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                //imgPath.setText(file.getAbsolutePath());
                imgPath.setText("images/burger.png"); 
            }
        });

        add(new JLabel("Food Name:")); add(name);
        add(new JLabel("Price:")); add(price);
        add(new JLabel("Category:")); add(category);
        add(new JLabel("Image Path:")); add(imgPath);
        add(new JLabel()); add(browseBtn);
        add(new JLabel()); add(addBtn);

        addBtn.addActionListener(e -> {
            try {
                String fname = name.getText();
                double fprice = Double.parseDouble(price.getText());
                String cat = (String) category.getSelectedItem();
                String path = imgPath.getText();

                FoodDB.addFood(fname, fprice, cat, path);
                JOptionPane.showMessageDialog(this, "Food Added Successfully!");
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        setVisible(true);
    }
}

// ViewOrdersFrame (Admin)
class ViewOrdersFrame extends JFrame {
    public ViewOrdersFrame() {
        setTitle("All Orders");
        setSize(500, 400);
        JTextArea area = new JTextArea();
        JScrollPane scroll = new JScrollPane(area);

        for (Order o : OrderDB.orders) {
            area.append("Customer: " + o.customer.name + "\n");
            area.append(o.toString() + "\n\n");
        }

        add(scroll);
        setVisible(true);
    }
}

// Customer Panel GUI
class CustomerPanel extends JFrame {
    Customer customer;
    public CustomerPanel(Customer c) {
        this.customer = c;
        setTitle("Customer Panel");
        setSize(600, 400);
        setLayout(new GridLayout(5, 1));
        getContentPane().setBackground(FoodDeliveryAppGUI.offWhite);

        JLabel header = new JLabel("Welcome, " + c.name, SwingConstants.CENTER);
        header.setFont(FoodDeliveryAppGUI.headerFont);
        header.setForeground(FoodDeliveryAppGUI.brown);

        JButton browseBtn = new JButton("Browse Foods");
        JButton cartBtn = new JButton("View Cart");
        JButton orderBtn = new JButton("Place Order");
        JButton historyBtn = new JButton("Order History");
        JButton logoutBtn = new JButton("Logout");

        JButton[] btns = {browseBtn, cartBtn, orderBtn, historyBtn, logoutBtn};
        for (JButton b : btns) {
            b.setBackground(FoodDeliveryAppGUI.lightBrown);
            b.setFont(FoodDeliveryAppGUI.textFont);
            add(b);
        }
        add(header);

        browseBtn.addActionListener(e -> new BrowseFoodFrame(customer));
        cartBtn.addActionListener(e -> new ViewCartFrame(customer));
        orderBtn.addActionListener(e -> {
            customer.placeOrder();
            JOptionPane.showMessageDialog(this, "Order Placed!");
        });
        historyBtn.addActionListener(e -> new OrderHistoryFrame(customer));
        logoutBtn.addActionListener(e -> {
            dispose();
            new WelcomeFrame();
        });

        setVisible(true);
    }
}

// Browse Foods
class BrowseFoodFrame extends JFrame {
    public BrowseFoodFrame(Customer c) {
        setTitle("Browse Foods");
        setSize(600, 400);
        setLayout(new GridLayout(0, 1));
        for (FoodItem f : FoodDB.foods) {
            JPanel panel = new JPanel(new BorderLayout());
            JLabel name = new JLabel(f.toString());
            JLabel imgLabel = new JLabel();
            try {
                imgLabel.setIcon(new ImageIcon(new ImageIcon(f.imagePath).getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH)));
            } catch (Exception e) {
                imgLabel.setText("burger.png");
            }
            JButton addBtn = new JButton("Add to Cart");
            addBtn.addActionListener(e -> c.addToCart(f));
            panel.add(name, BorderLayout.NORTH);
            panel.add(imgLabel, BorderLayout.CENTER);
            panel.add(addBtn, BorderLayout.SOUTH);
            add(panel);
        }
        setVisible(true);
    }
}

// View Cart Frame
class ViewCartFrame extends JFrame {
    public ViewCartFrame(Customer c) {
        setTitle("Your Cart");
        setSize(400, 300);
        JTextArea area = new JTextArea();
        JScrollPane scroll = new JScrollPane(area);
        for (FoodItem f : c.getCart()) area.append(f.toString() + "\n");
        add(scroll);
        setVisible(true);
    }
}

// Order History Frame
class OrderHistoryFrame extends JFrame {
    public OrderHistoryFrame(Customer c) {
        setTitle("Order History");
        setSize(500, 400);
        JTextArea area = new JTextArea();
        JScrollPane scroll = new JScrollPane(area);
        for (Order o : c.getOrderHistory()) area.append(o.toString() + "\n\n");
        add(scroll);
        setVisible(true);
    }
}*/


// FoodDeliveryAppGUI.java
// Complete single-file Java Swing app with: Abstraction, Inheritance, Polymorphism, Encapsulation,
// Interfaces, Custom Exceptions, and clear comments showing where each concept is used.
// Theme: Brown–Light Brown–Off-White
// NOTE: Put your images (e.g., burger.png) in a folder named "images" next to this file.

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import java.io.File;

/***************************
 * INTERFACES (Interface)
 ***************************/
// A generic search capability used by repositories (Interface)
interface Searchable<T> {
    java.util.List<T> search(String keyword);
}

// Cart operations separated as a contract (Interface)
interface CartActions {
    void addToCart(FoodItem item) throws InvalidOperationException;
    void removeFromCart(FoodItem item) throws InvalidOperationException;
}

// Simple authentication contract (Interface)
interface AuthService {
    User login(String email, String password) throws AuthenticationException;
}

/***************************
 * CUSTOM EXCEPTIONS (Exception Handling)
 ***************************/
class AuthenticationException extends Exception {
    public AuthenticationException(String msg) { super(msg); }
}

class InvalidPriceException extends Exception {
    public InvalidPriceException(String msg) { super(msg); }
}

class EmptyCartException extends Exception {
    public EmptyCartException(String msg) { super(msg); }
}

class DuplicateCategoryException extends Exception {
    public DuplicateCategoryException(String msg) { super(msg); }
}

class ImageLoadException extends Exception {
    public ImageLoadException(String msg) { super(msg); }
}

class InvalidOperationException extends Exception {
    public InvalidOperationException(String msg) { super(msg); }
}

/***************************
 * ABSTRACTION + INHERITANCE
 ***************************/
// Abstract base user: hides common details and exposes an abstract dashboard (Abstraction)
abstract class User {
    // Encapsulated state (Encapsulation)
    private String name;
    private String email;
    private String password;

    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    // Getters (controlled access = Encapsulation)
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }

    // Contract for role-specific UI (Abstraction + Polymorphism via overriding)
    public abstract void showDashboard();
}

// Admin inherits User (Inheritance) and overrides showDashboard (Polymorphism)
class Admin extends User {
    public Admin(String name, String email, String password) {
        super(name, email, password);
    }
    @Override
    public void showDashboard() { new AdminPanel(); }
}

// Customer inherits User and implements CartActions (Inheritance + Interface)
class Customer extends User implements CartActions {
    // Encapsulated lists (Encapsulation)
    private java.util.List<FoodItem> cart = new ArrayList<>();
    private java.util.List<Order> orderHistory = new ArrayList<>();

    public Customer(String name, String email, String password) { super(name, email, password); }

    // Interface methods with validation + exceptions (Exception Handling)
    @Override
    public void addToCart(FoodItem item) throws InvalidOperationException {
        if (item == null) throw new InvalidOperationException("Cannot add null item to cart");
        cart.add(item);
    }
    @Override
    public void removeFromCart(FoodItem item) throws InvalidOperationException {
        if (!cart.remove(item)) throw new InvalidOperationException("Item not in cart");
    }

    public void placeOrder() throws EmptyCartException {
        if (cart.isEmpty()) throw new EmptyCartException("Your cart is empty");
        Order order = new Order(this, cart);
        orderHistory.add(order);
        OrderDB.orders.add(order);
        cart.clear();
    }

    public java.util.List<FoodItem> getCart() { return Collections.unmodifiableList(cart); }
    public java.util.List<Order> getOrderHistory() { return Collections.unmodifiableList(orderHistory); }

    @Override
    public void showDashboard() { new CustomerPanel(this); }
}

/***************************
 * DOMAIN MODELS (Encapsulation + Validation)
 ***************************/
class FoodItem {
    // Private fields (Encapsulation)
    private final int id;
    private final String name;
    private final double price;
    private final String category;
    private final String imagePath; // can be null or path

    public FoodItem(int id, String name, double price, String category, String imagePath) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.imagePath = imagePath;
    }

    // Getters (Encapsulation)
    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }
    public String getImagePath() { return imagePath; }

    @Override
    public String toString() {
        return id + ". " + name + " ($" + price + ") - [" + category + "]";
    }
}

class Delivery {
    private String status = "Pending";
    private String date = "Not Assigned";

    public String getStatus() { return status; }
    public String getDate() { return date; }

    public void update(String status, String date) {
        this.status = status;
        this.date = date;
    }
    @Override
    public String toString() { return "Status: " + status + ", Date: " + date; }
}

class Order {
    private final Customer customer;
    private final java.util.List<FoodItem> items;
    private final double total;
    private final Delivery delivery;

    public Order(Customer customer, java.util.List<FoodItem> items) {
        this.customer = customer;
        this.items = new ArrayList<>(items);
        double t = 0;
        for (FoodItem f : items) t += f.getPrice();
        this.total = t;
        this.delivery = new Delivery();
    }
    public Customer getCustomer() { return customer; }
    public java.util.List<FoodItem> getItems() { return Collections.unmodifiableList(items); }
    public double getTotal() { return total; }
    public Delivery getDelivery() { return delivery; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (FoodItem f : items) sb.append(f.toString()).append("\n");
        sb.append("Total: $").append(total).append("\n");
        sb.append("Delivery: ").append(delivery);
        return sb.toString();
    }
}

/***************************
 * IN-MEMORY DATABASES / REPOSITORIES
 ***************************/
class CategoryDB {
    private static final java.util.Set<String> categories = new LinkedHashSet<>();
    static {
        categories.add("Burger");
        categories.add("Pizza");
        categories.add("Drinks");
    }
    public static java.util.List<String> getAll() { return new ArrayList<>(categories); }
    public static void addCategory(String name) throws DuplicateCategoryException {
        if (name == null || name.trim().isEmpty()) throw new DuplicateCategoryException("Category cannot be empty");
        String normalized = name.trim();
        if (!categories.add(normalized)) throw new DuplicateCategoryException("Category already exists: " + normalized);
    }
}

class FoodDB implements Searchable<FoodItem> { // Implements Searchable (Interface)
    private static final java.util.List<FoodItem> foods = new ArrayList<>();
    private static int nextId = 1;

    public static void addFood(String name, double price, String category, String imagePath)
            throws InvalidPriceException, IllegalArgumentException {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Food name is required");
        if (price <= 0) throw new InvalidPriceException("Price must be positive");
        if (!CategoryDB.getAll().contains(category)) throw new IllegalArgumentException("Unknown category: " + category);
        foods.add(new FoodItem(nextId++, name.trim(), price, category, imagePath));
    }

    public static java.util.List<FoodItem> getFoods() { return new ArrayList<>(foods); }

    @Override
    public java.util.List<FoodItem> search(String keyword) {
        java.util.List<FoodItem> result = new ArrayList<>();
        if (keyword == null) return result;
        String k = keyword.toLowerCase();
        for (FoodItem f : foods) if (f.getName().toLowerCase().contains(k)) result.add(f);
        return result;
    }
}

class OrderDB {
    public static final java.util.List<Order> orders = new ArrayList<>();
}

/***************************
 * AUTH SERVICE IMPLEMENTATION (Interface -> Polymorphism)
 ***************************/
class InMemoryAuthService implements AuthService {
    private final java.util.List<Customer> customers;
    private final Admin admin;
    public InMemoryAuthService(java.util.List<Customer> customers, Admin admin) {
        this.customers = customers; this.admin = admin;
    }
    @Override
    public User login(String email, String password) throws AuthenticationException {
        if (email == null || password == null) throw new AuthenticationException("Email/Password required");
        if (admin.getEmail().equals(email) && admin.getPassword().equals(password)) return admin; // Polymorphic return
        for (Customer c : customers) {
            if (c.getEmail().equals(email) && c.getPassword().equals(password)) return c; // Polymorphic return
        }
        throw new AuthenticationException("Invalid credentials");
    }
}

/***************************
 * THEME + APP ENTRY
 ***************************/
public class FoodDeliveryAppGUI {
    static java.util.List<Customer> customers = new ArrayList<>();
    static Admin admin = new Admin("Admin", "admin.com", "a123");
    static AuthService auth = new InMemoryAuthService(customers, admin);

    public static final Color brown = new Color(102, 51, 0);
    public static final Color lightBrown = new Color(204, 153, 102);
    public static final Color offWhite = new Color(255, 248, 240);
    public static final Font headerFont = new Font("Arial", Font.BOLD, 18);
    public static final Font textFont = new Font("Arial", Font.PLAIN, 14);

    public static void main(String[] args) { SwingUtilities.invokeLater(WelcomeFrame::new); }
}

/***************************
 * UI SCREENS
 ***************************/
class WelcomeFrame extends JFrame {
    public WelcomeFrame() {
        setTitle("🍽️ Food Delivery App");
        setSize(420, 320);
        setLayout(new GridLayout(4, 1));
        getContentPane().setBackground(FoodDeliveryAppGUI.offWhite);

        JLabel title = new JLabel("Welcome to Foodie App", SwingConstants.CENTER);
        title.setFont(FoodDeliveryAppGUI.headerFont);
        title.setForeground(FoodDeliveryAppGUI.brown);

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register (Customer)");
        style(loginBtn); style(registerBtn);

        loginBtn.addActionListener(e -> new LoginFrame(this));
        registerBtn.addActionListener(e -> new RegisterFrame());

        add(title); add(loginBtn); add(registerBtn);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }
    private void style(JButton b) { b.setBackground(FoodDeliveryAppGUI.lightBrown); b.setFont(FoodDeliveryAppGUI.textFont); }
}

class LoginFrame extends JFrame {
    public LoginFrame(JFrame parent) {
        setTitle("Login Panel");
        setSize(360, 260);
        setLayout(new GridLayout(4, 2));
        getContentPane().setBackground(FoodDeliveryAppGUI.offWhite);

        JTextField email = new JTextField();
        JPasswordField pass = new JPasswordField();
        JComboBox<String> role = new JComboBox<>(new String[]{"Customer", "Admin"});
        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(FoodDeliveryAppGUI.lightBrown);

        add(new JLabel("Email:")); add(email);
        add(new JLabel("Password:")); add(pass);
        add(new JLabel("Role:")); add(role);
        add(new JLabel()); add(loginBtn);

        loginBtn.addActionListener(e -> {
            // Exception handling with specific catch blocks
            try {
                String em = email.getText();
                String pw = new String(pass.getPassword());
                String selected = (String) role.getSelectedItem();
                User u = FoodDeliveryAppGUI.auth.login(em, pw); // may throw AuthenticationException
                // Polymorphism: call showDashboard() without knowing exact runtime type
                if (selected.equals("Admin") && !(u instanceof Admin)) throw new AuthenticationException("Not an admin account");
                if (selected.equals("Customer") && !(u instanceof Customer)) throw new AuthenticationException("Not a customer account");
                u.showDashboard(); // dynamic dispatch (Polymorphism)
                dispose();
            } catch (AuthenticationException exAuth) {
                JOptionPane.showMessageDialog(this, exAuth.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Unexpected error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        setVisible(true);
    }
}

class RegisterFrame extends JFrame {
    public RegisterFrame() {
        setTitle("Register as Customer");
        setSize(360, 260);
        setLayout(new GridLayout(4, 2));
        getContentPane().setBackground(FoodDeliveryAppGUI.offWhite);

        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JPasswordField pass = new JPasswordField();
        JButton registerBtn = new JButton("Register");
        registerBtn.setBackground(FoodDeliveryAppGUI.lightBrown);

        add(new JLabel("Name:")); add(name);
        add(new JLabel("Email:")); add(email);
        add(new JLabel("Password:")); add(pass);
        add(new JLabel()); add(registerBtn);

        registerBtn.addActionListener(e -> {
            try {
                String n = name.getText().trim();
                String em = email.getText().trim();
                String pw = new String(pass.getPassword());
                if (n.isEmpty() || em.isEmpty() || pw.isEmpty()) throw new IllegalArgumentException("All fields required");
                FoodDeliveryAppGUI.customers.add(new Customer(n, em, pw));
                JOptionPane.showMessageDialog(this, "Registration Successful!");
                dispose();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            } finally {
                // FINALLY block example: could be used to log/cleanup
            }
        });
        setVisible(true);
    }
}

class AdminPanel extends JFrame {
    public AdminPanel() {
        setTitle("Admin Panel");
        setSize(620, 420);
        getContentPane().setBackground(FoodDeliveryAppGUI.offWhite);
        setLayout(new BorderLayout());

        JLabel header = new JLabel("Admin Dashboard", SwingConstants.CENTER);
        header.setFont(FoodDeliveryAppGUI.headerFont);
        header.setForeground(FoodDeliveryAppGUI.brown);

        JPanel btnPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        btnPanel.setBackground(FoodDeliveryAppGUI.offWhite);

        JButton addCatBtn = new JButton("Add Category");
        JButton viewCatBtn = new JButton("View Categories");
        JButton addFoodBtn = new JButton("Add Food");
        JButton viewFoodBtn = new JButton("View Foods");
        JButton viewOrderBtn = new JButton("View Orders");
        JButton logoutBtn = new JButton("Logout");

        for (JButton b : new JButton[]{addCatBtn, viewCatBtn, addFoodBtn, viewFoodBtn, viewOrderBtn, logoutBtn}) {
            b.setBackground(FoodDeliveryAppGUI.lightBrown);
            b.setFont(FoodDeliveryAppGUI.textFont);
            btnPanel.add(b);
        }

        add(header, BorderLayout.NORTH);
        add(btnPanel, BorderLayout.CENTER);

        addCatBtn.addActionListener(e -> {
            String newCat = JOptionPane.showInputDialog("Enter new category:");
            try {
                if (newCat != null) {
                    CategoryDB.addCategory(newCat);
                    JOptionPane.showMessageDialog(this, "Category added!");
                }
            } catch (DuplicateCategoryException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Duplicate", JOptionPane.WARNING_MESSAGE);
            }
        });

        viewCatBtn.addActionListener(e -> JOptionPane.showMessageDialog(this, String.join("\n", CategoryDB.getAll())));
        addFoodBtn.addActionListener(e -> new AddFoodFrame());
        viewFoodBtn.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            for (FoodItem f : FoodDB.getFoods()) sb.append(f.toString()).append("\n");
            JOptionPane.showMessageDialog(this, sb.toString());
        });
        viewOrderBtn.addActionListener(e -> new ViewOrdersFrame());
        logoutBtn.addActionListener(e -> { dispose(); new WelcomeFrame(); });

        setVisible(true);
    }
}

class AddFoodFrame extends JFrame {
    public AddFoodFrame() {
        setTitle("Add Food Item");
        setSize(440, 420);
        setLayout(new GridLayout(6, 2));
        getContentPane().setBackground(FoodDeliveryAppGUI.offWhite);

        JTextField name = new JTextField();
        JTextField price = new JTextField();
        JComboBox<String> category = new JComboBox<>(CategoryDB.getAll().toArray(new String[0]));
        JTextField imgPath = new JTextField("images/burger.png");
        JButton browseBtn = new JButton("Browse");
        JButton addBtn = new JButton("Add Food");

        browseBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            int option = chooser.showOpenDialog(this);
            if (option == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                imgPath.setText(file.getPath());
            }
        });

        add(new JLabel("Food Name:")); add(name);
        add(new JLabel("Price:")); add(price);
        add(new JLabel("Category:")); add(category);
        add(new JLabel("Image Path:")); add(imgPath);
        add(new JLabel()); add(browseBtn);
        add(new JLabel()); add(addBtn);

        addBtn.addActionListener(e -> {
            try {
                String fname = name.getText();
                double fprice = Double.parseDouble(price.getText());
                String cat = (String) category.getSelectedItem();
                String path = imgPath.getText();
                FoodDB.addFood(fname, fprice, cat, path); // may throw InvalidPriceException / IllegalArgumentException
                JOptionPane.showMessageDialog(this, "Food Added Successfully!");
                dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Price must be a number", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            } catch (InvalidPriceException | IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Data", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        setVisible(true);
    }
}

class ViewOrdersFrame extends JFrame {
    public ViewOrdersFrame() {
        setTitle("All Orders");
        setSize(520, 420);
        JTextArea area = new JTextArea();
        JScrollPane scroll = new JScrollPane(area);
        for (Order o : OrderDB.orders) {
            area.append("Customer: " + o.getCustomer().getName() + "\n");
            area.append(o.toString() + "\n\n");
        }
        add(scroll);
        setVisible(true);
    }
}

class CustomerPanel extends JFrame {
    private final Customer customer;
    public CustomerPanel(Customer c) {
        this.customer = c;
        setTitle("Customer Panel");
        setSize(640, 440);
        setLayout(new GridLayout(6, 1));
        getContentPane().setBackground(FoodDeliveryAppGUI.offWhite);

        JLabel header = new JLabel("Welcome, " + c.getName(), SwingConstants.CENTER);
        header.setFont(FoodDeliveryAppGUI.headerFont);
        header.setForeground(FoodDeliveryAppGUI.brown);

        JButton browseBtn = new JButton("Browse Foods");
        JButton cartBtn = new JButton("View Cart");
        JButton orderBtn = new JButton("Place Order");
        JButton historyBtn = new JButton("Order History");
        JButton logoutBtn = new JButton("Logout");

        for (JButton b : new JButton[]{browseBtn, cartBtn, orderBtn, historyBtn, logoutBtn}) {
            b.setBackground(FoodDeliveryAppGUI.lightBrown);
            b.setFont(FoodDeliveryAppGUI.textFont);
            add(b);
        }
        add(header);

        browseBtn.addActionListener(e -> new BrowseFoodFrame(customer));
        cartBtn.addActionListener(e -> new ViewCartFrame(customer));
        orderBtn.addActionListener(e -> {
            try {
                customer.placeOrder(); // may throw EmptyCartException
                JOptionPane.showMessageDialog(this, "Order Placed!");
            } catch (EmptyCartException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cart Empty", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });
        historyBtn.addActionListener(e -> new OrderHistoryFrame(customer));
        logoutBtn.addActionListener(e -> { dispose(); new WelcomeFrame(); });

        setVisible(true);
    }
}

class BrowseFoodFrame extends JFrame {
    public BrowseFoodFrame(Customer c) {
        setTitle("Browse Foods");
        setSize(640, 480);
        setLayout(new GridLayout(0, 1));
        java.util.List<FoodItem> foods = FoodDB.getFoods();
        if (foods.isEmpty()) {
            add(new JLabel("No foods added yet", SwingConstants.CENTER));
        }
        for (FoodItem f : foods) {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(FoodDeliveryAppGUI.offWhite);
            JLabel name = new JLabel(f.toString());
            JLabel imgLabel = new JLabel();

            // Exception handling for image load (checked via File)
            try {
                setImage(imgLabel, f.getImagePath());
            } catch (ImageLoadException ex) {
                imgLabel.setText("(image not found)");
            } finally {
                // FINALLY example: ensure preferred size set regardless of success/failure
                imgLabel.setPreferredSize(new Dimension(100, 100));
            }

            JButton addBtn = new JButton("Add to Cart");
            addBtn.addActionListener(e -> {
                try {
                    c.addToCart(f); // may throw InvalidOperationException
                    JOptionPane.showMessageDialog(this, "Added to cart");
                } catch (InvalidOperationException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Add", JOptionPane.WARNING_MESSAGE);
                }
            });
            panel.add(name, BorderLayout.NORTH);
            panel.add(imgLabel, BorderLayout.CENTER);
            panel.add(addBtn, BorderLayout.SOUTH);
            add(panel);
        }
        setVisible(true);
    }

    private void setImage(JLabel label, String path) throws ImageLoadException {
        if (path == null || path.trim().isEmpty()) throw new ImageLoadException("No image path provided");
        File f = new File(path);
        if (!f.exists()) throw new ImageLoadException("Image not found: " + path);
        ImageIcon raw = new ImageIcon(path);
        Image scaled = raw.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        label.setIcon(new ImageIcon(scaled));
    }
}

class ViewCartFrame extends JFrame {
    public ViewCartFrame(Customer c) {
        setTitle("Your Cart");
        setSize(420, 320);
        JTextArea area = new JTextArea();
        JScrollPane scroll = new JScrollPane(area);
        for (FoodItem f : c.getCart()) area.append(f.toString() + "\n");
        add(scroll);
        setVisible(true);
    }
}

class OrderHistoryFrame extends JFrame {
    public OrderHistoryFrame(Customer c) {
        setTitle("Order History");
        setSize(520, 420);
        JTextArea area = new JTextArea();
        JScrollPane scroll = new JScrollPane(area);
        for (Order o : c.getOrderHistory()) area.append(o.toString() + "\n\n");
        add(scroll);
        setVisible(true);
    }
}
