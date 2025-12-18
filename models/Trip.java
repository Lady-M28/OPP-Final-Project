package models;

public class Trip {
    private Long id;
    private Long customerId;
    private Long driverId;
    private String pickup;
    private String destination;
    private Double fare;
    private String status;
    private String tripType;

    public Trip() {
        this.status = "PENDING";
    }

    public Trip(Long id, Long customerId, Long driverId, String pickup,
                String destination, Double fare, String status, String tripType) {
        this.id = id;
        this.customerId = customerId;
        this.driverId = driverId;
        this.pickup = pickup;
        this.destination = destination;
        this.fare = fare;
        this.status = status;
        this.tripType = tripType;
    }


    public double calculateFare() {
       // base fare + distance estimate
        double baseFare = 500.0;
        double perKmRate = 15.0;
        // Simulated distance
        double estimatedDistance = 5.0 + (Math.random() * 15);
        this.fare = baseFare + (estimatedDistance * perKmRate);
        return this.fare;
    }

    public void cancel() {
        this.status = "CANCELLED";
        System.out.println("Trip cancelled");
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getDriverId() {
        return driverId;
    }

    public void setDriverId(Long driverId) {
        this.driverId = driverId;
    }

    public String getPickup() {
        return pickup;
    }

    public void setPickup(String pickup) {
        this.pickup = pickup;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public Double getFare() {
        return fare;
    }

    public void setFare(Double fare) {
        this.fare = fare;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTripType() {
        return tripType;
    }

    public void setTripType(String tripType) {
        this.tripType = tripType;
    }

    @Override
    public String toString() {
        return "Trip{id=" + id +
                ", from='" + pickup +
                "', to='" + destination +
                "', fare=" + fare +
                ", status='" + status +
                "', type='" + tripType + "'}";
    }
}