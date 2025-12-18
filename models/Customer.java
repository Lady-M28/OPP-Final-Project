package models;

public class Customer extends User {
    private Double wallet;


    public Customer() {
        super();
        this.wallet = 0.0;
    }

    public Customer(Long id, String name, String phone, String password, Double wallet) {
        super(id, name, phone, password, "CUSTOMER");
        this.wallet = wallet;
    }


    public Trip bookRide(String pickup, String destination, int passengerCount) {
        System.out.println("Booking ride from " + pickup + " to " + destination);
        return null;
    }

    public Trip orderDelivery(String pickup, String destination, String itemDescription, String recipientPhone) {
        System.out.println("Ordering delivery from " + pickup + " to " + destination);
        return null;
    }

    public boolean pay(double amount) {
        if (wallet >= amount) {
            wallet -= amount;
            System.out.println("Payment successful. New wallet balance: " + wallet);
            return true;
        } else {
            System.out.println("Insufficient funds. Wallet balance: " + wallet);
            return false;
        }
    }

    public void rateDriver(Trip trip, int stars, String comment) {
        System.out.println("Rating driver with " + stars + " stars");
    }


    public Double getWallet() {
        return wallet;
    }

    public void setWallet(Double wallet) {
        this.wallet = wallet;
    }

    public void addToWallet(Double amount) {
        this.wallet += amount;
    }

    @Override
    public String toString() {
        return "Customer{" + super.toString() + ", wallet=" + wallet + "}";
    }
}