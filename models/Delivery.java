//package models;
//
//// Ride.java - Inherits from Trip
//public class Ride extends Trip {
//    private int passengerCount;
//
//    public Ride() {
//        super();
//        setTripType("RIDE");
//    }
//
//    public Ride(Long id, Long customerId, Long driverId, String pickup,
//                String destination, Double fare, String status, int passengerCount) {
//        super(id, customerId, driverId, pickup, destination, fare, status, "RIDE");
//        this.passengerCount = passengerCount;
//    }
//
//    public int getPassengerCount() {
//        return passengerCount;
//    }
//
//    public void setPassengerCount(int passengerCount) {
//        this.passengerCount = passengerCount;
//    }
//
//    @Override
//    public String toString() {
//        return "Ride{" + super.toString() + ", passengers=" + passengerCount + "}";
//    }
//}
//
//// =====================================================
//
//// Delivery.java - Inherits from Trip
//class Delivery extends Trip {
//    private String itemDescription;
//    private String recipientPhone;
//
//    public Delivery() {
//        super();
//        setTripType("DELIVERY");
//    }
//
//    public Delivery(Long id, Long customerId, Long driverId, String pickup,
//                    String destination, Double fare, String status,
//                    String itemDescription, String recipientPhone) {
//        super(id, customerId, driverId, pickup, destination, fare, status, "DELIVERY");
//        this.itemDescription = itemDescription;
//        this.recipientPhone = recipientPhone;
//    }
//
//    public String getItemDescription() {
//        return itemDescription;
//    }
//
//    public void setItemDescription(String itemDescription) {
//        this.itemDescription = itemDescription;
//    }
//
//    public String getRecipientPhone() {
//        return recipientPhone;
//    }
//
//    public void setRecipientPhone(String recipientPhone) {
//        this.recipientPhone = recipientPhone;
//    }
//
//    @Override
//    public String toString() {
//        return "Delivery{" + super.toString() +
//                ", item='" + itemDescription +
//                "', recipient='" + recipientPhone + "'}";
//    }
//}