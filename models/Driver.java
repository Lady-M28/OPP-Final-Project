package models;

public class Driver extends User {
    private String vehiclePlate;
    private Boolean isAvailable;
    private Double rating;
    private Integer totalTrips;

    public Driver() {
        super();
        this.isAvailable = true;
        this.rating = 0.0;
        this.totalTrips = 0;
    }

    public Driver(Long id, String name, String phone, String password,
                  String vehiclePlate, Boolean isAvailable, Double rating, Integer totalTrips) {
        super(id, name, phone, password, "DRIVER");
        this.vehiclePlate = vehiclePlate;
        this.isAvailable = isAvailable;
        this.rating = rating;
        this.totalTrips = totalTrips;
    }

    public void acceptTrip(Trip trip) {
        System.out.println("Trip accepted by driver: " + this.getName());
        this.isAvailable = false;
        trip.setStatus("ACCEPTED");
    }

    public void startTrip(Trip trip) {
        System.out.println("Trip started");
        trip.setStatus("IN_PROGRESS");
    }

    public void completeTrip(Trip trip) {
        System.out.println("Trip completed");
        trip.setStatus("COMPLETED");
        this.isAvailable = true;
        this.totalTrips++;
    }

    public void updateLocation(String location) {
        System.out.println("Driver location updated to: " + location);
    }


    public String getVehiclePlate() {
        return vehiclePlate;
    }

    public void setVehiclePlate(String vehiclePlate) {
        this.vehiclePlate = vehiclePlate;
    }

    public Boolean getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public Integer getTotalTrips() {
        return totalTrips;
    }

    public void setTotalTrips(Integer totalTrips) {
        this.totalTrips = totalTrips;
    }

    @Override
    public String toString() {
        return "Driver{" + super.toString() +
                ", vehiclePlate='" + vehiclePlate +
                "', available=" + isAvailable +
                ", rating=" + rating +
                ", totalTrips=" + totalTrips + "}";
    }
}