//package models;
//
//import java.sql.Timestamp;
//
//// Payment.java
//public class Payment {
//    private Long id;
//    private Long tripId;
//    private Double amount;
//    private String method; // CASH, CARD, WALLET
//    private Timestamp paymentDate;
//
//    public Payment() {}
//
//    public Payment(Long id, Long tripId, Double amount, String method, Timestamp paymentDate) {
//        this.id = id;
//        this.tripId = tripId;
//        this.amount = amount;
//        this.method = method;
//        this.paymentDate = paymentDate;
//    }
//
//    public boolean process() {
//        System.out.println("Processing payment of " + amount + " via " + method);
//        return true;
//    }
//
//    // Getters and Setters
//    public Long getId() { return id; }
//    public void setId(Long id) { this.id = id; }
//
//    public Long getTripId() { return tripId; }
//    public void setTripId(Long tripId) { this.tripId = tripId; }
//
//    public Double getAmount() { return amount; }
//    public void setAmount(Double amount) { this.amount = amount; }
//
//    public String getMethod() { return method; }
//    public void setMethod(String method) { this.method = method; }
//
//    public Timestamp getPaymentDate() { return paymentDate; }
//    public void setPaymentDate(Timestamp paymentDate) { this.paymentDate = paymentDate; }
//
//    @Override
//    public String toString() {
//        return "Payment{id=" + id + ", tripId=" + tripId + ", amount=" + amount +
//                ", method='" + method + "'}";
//    }
//}
//
//// =====================================================
//
//// Rating.java
//class Rating {
//    private Long id;
//    private Long tripId;
//    private int stars; // 1-5
//    private String comment;
//    private Timestamp createdAt;
//
//    public Rating() {}
//
//    public Rating(Long id, Long tripId, int stars, String comment, Timestamp createdAt) {
//        this.id = id;
//        this.tripId = tripId;
//        this.stars = stars;
//        this.comment = comment;
//        this.createdAt = createdAt;
//    }
//
//    // Getters and Setters
//    public Long getId() { return id; }
//    public void setId(Long id) { this.id = id; }
//
//    public Long getTripId() { return tripId; }
//    public void setTripId(Long tripId) { this.tripId = tripId; }
//
//    public int getStars() { return stars; }
//    public void setStars(int stars) {
//        if (stars >= 1 && stars <= 5) {
//            this.stars = stars;
//        }
//    }
//
//    public String getComment() { return comment; }
//    public void setComment(String comment) { this.comment = comment; }
//
//    public Timestamp getCreatedAt() { return createdAt; }
//    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
//
//    @Override
//    public String toString() {
//        return "Rating{id=" + id + ", tripId=" + tripId + ", stars=" + stars +
//                ", comment='" + comment + "'}";
//    }
//}