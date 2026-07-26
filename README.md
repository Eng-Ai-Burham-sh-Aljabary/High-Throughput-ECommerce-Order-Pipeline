# High-Throughput E-Commerce Order Pipeline

A robust Java backend engine designed to simulate and manage high-speed e-commerce order processing, secure payment integration, and transaction rollbacks.

## Key Technical Features

* **Design Patterns Implementation:** Utilizes the **Factory Pattern** for flexible payment gateway generation and the **Command Pattern** for encapsulated order execution and rollback management
* **Polymorphic Product Handling:** Automatically calculates specific shipping fees and logic based on product types 
* **Transaction Management:** Features automated queue submission, error handling, and emergency rollback/refund mechanisms 
* **Dynamic Gateway Routing:** Supports multiple payment methods (Credit Card and Web3 Crypto Gateways) seamlessly
