package high.throughput.e.commerce.order.pipeline;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// __________________________________________
// 1. ABSTRACTION & FACTORY PATTERN (Payment)
// __________________________________________

interface PaymentProcessor {
    boolean processPayment(double amount);
    String getPaymentMethodName();
}

class CreditCardPayment implements PaymentProcessor {
    @Override
    public boolean processPayment(double amount) {
        System.out.printf("   [PAYMENT] Authorizing Credit Card transaction for $%.2f... APPROVED.%n", amount);
        return true;
    }
    @Override
    public String getPaymentMethodName() { return "Credit Card Gateway"; }
}

class CryptoPayment implements PaymentProcessor {
    @Override
    public boolean processPayment(double amount) {
        System.out.printf("   [PAYMENT] Verifying Blockchain Transfer of $%.2f... CONFIRMED.%n", amount);
        return true;
    }
    @Override
    public String getPaymentMethodName() { return "Crypto Web3 Gateway"; }
}

class PaymentProcessorFactory {
    public static PaymentProcessor createProcessor(String type) {
        if (type.equalsIgnoreCase("CRYPTO")) {
            return new CryptoPayment();
        }
        return new CreditCardPayment(); // Default
    }
}

// __________________________________________
// 2. INHERITANCE & POLYMORPHISM (Products)
// __________________________________________

abstract class Product {
    private final String productId;
    private final String name;
    private final double price;

    public Product(String productId, String name, double price) {
        this.productId = productId;
        this.name = name;
        this.price = price;
    }

    public String getProductId() { return productId; }
    public String getName() { return name; }
    public double getPrice() { return price; }

    public abstract double calculateShippingFee();
}

class PhysicalProduct extends Product {
    private final double weightKg;

    public PhysicalProduct(String productId, String name, double price, double weightKg) {
        super(productId, name, price);
        this.weightKg = weightKg;
    }

    @Override
    public double calculateShippingFee() {
        return weightKg * 4.5; 
    }
}

class DigitalProduct extends Product {
    public DigitalProduct(String productId, String name, double price) {
        super(productId, name, price);
    }

    @Override
    public double calculateShippingFee() {
        return 0.0; 
    }
}

// __________________________________________
// 3. COMMAND PATTERN (Order Pipeline)
// __________________________________________

interface OrderCommand {
    boolean execute();
    void undo();
}

class ProcessOrderCommand implements OrderCommand {
    private final String orderId;
    private final Product product;
    private final PaymentProcessor paymentProcessor;
    private boolean isExecuted = false;

    public ProcessOrderCommand(String orderId, Product product, PaymentProcessor paymentProcessor) {
        this.orderId = orderId;
        this.product = product;
        this.paymentProcessor = paymentProcessor;
    }

    @Override
    public boolean execute() {
        System.out.printf(" [PIPELINE INGEST] Processing Order #%s for [%s]...%n", orderId, product.getName());
        
        double totalCost = product.getPrice() + product.calculateShippingFee();
        System.out.printf("    Subtotal: $%.2f | Shipping Fee: $%.2f | Total: $%.2f%n", 
                product.getPrice(), product.calculateShippingFee(), totalCost);

        boolean paymentSuccess = paymentProcessor.processPayment(totalCost);
        if (paymentSuccess) {
            System.out.printf("   [FULFILLMENT] Order #%s dispatched to Logistics Pipeline.%n\n", orderId);
            this.isExecuted = true;
            return true;
        } else {
            System.out.printf("   [FAILURE] Payment Failed for Order #%s.%n\n", orderId);
            return false;
        }
    }

    @Override
    public void undo() {
        if (isExecuted) {
            System.out.printf(" [REFUND COMMAND] Rolling back Order #%s. Refunding amount... DONE.%n", orderId);
            this.isExecuted = false;
        }
    }
}

// __________________________________________
// 4. HIGH-THROUGHPUT PIPELINE ENGINE
// __________________________________________

class OrderPipelineEngine {
    private final List<OrderCommand> commandHistory = new ArrayList<>();

    public void submitOrder(OrderCommand command) {
        if (command.execute()) {
            commandHistory.add(command);
        }
    }

    public void rollbackLastOrder() {
        if (!commandHistory.isEmpty()) {
            OrderCommand lastCommand = commandHistory.remove(commandHistory.size() - 1);
            lastCommand.undo();
        } else {
            System.out.println(" No orders to rollback in pipeline queue.");
        }
    }
}

// __________________________________________
// 5. MAIN ENTRY POINT (Engine Runner)
// __________________________________________

public class HighThroughputECommerceOrderPipeline {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("______________________________________________________________________");
        System.out.println("    HIGH-THROUGHPUT E-COMMERCE ORDER PIPELINE ENGINE INITIALIZING     ");
        System.out.println("______________________________________________________________________\n");

        OrderPipelineEngine pipeline = new OrderPipelineEngine();

        Product laptop = new PhysicalProduct("PROD-101", "Gaming Laptop RTX 4080", 1899.99, 3.2);
        Product eBook = new DigitalProduct("PROD-102", "Advanced Java Design Patterns PDF", 29.99);
        Product smartphone = new PhysicalProduct("PROD-103", "Flagship Smartphone 5G", 999.00, 0.5);

        PaymentProcessor cardPayment = PaymentProcessorFactory.createProcessor("CREDIT_CARD");
        PaymentProcessor cryptoPayment = PaymentProcessorFactory.createProcessor("CRYPTO");

        System.out.println("___ Starting High-Speed Automated Order Queue ___\n");

        OrderCommand order1 = new ProcessOrderCommand(UUID.randomUUID().toString().substring(0, 8), laptop, cardPayment);
        pipeline.submitOrder(order1);
        Thread.sleep(700);

        OrderCommand order2 = new ProcessOrderCommand(UUID.randomUUID().toString().substring(0, 8), eBook, cryptoPayment);
        pipeline.submitOrder(order2);
        Thread.sleep(700);

        OrderCommand order3 = new ProcessOrderCommand(UUID.randomUUID().toString().substring(0, 8), smartphone, cardPayment);
        pipeline.submitOrder(order3);
        Thread.sleep(700);

        System.out.println("______________________________________________________________________");
        System.out.println(" [TRIGGERING EMERGENCY ROLLBACK FOR LAST ORDER]");
        pipeline.rollbackLastOrder();
        System.out.println("______________________________________________________________________\n");

        System.out.println("______________________________________________________________________");
        System.out.println("            PIPELINE EXECUTION COMPLETE - ALL QUEUES CLEARED          ");
        System.out.println("______________________________________________________________________");
    }
}