package models;

public class User {
    private Long id;
    private String name;
    private String phone;
    private String password;
    private String userType;


    public User(Long id, String name, String phone, String password, String userType) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.password = password;
        this.userType = userType;
    }

    public boolean login(String phone, String password) {
        return this.phone.equals(phone) && this.password.equals(password);
    }

    public void register() {
        // Registration logic handled by DAO
        System.out.println("User registered: " + this.name);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", name='" + name + "', phone='" + phone + "', type='" + userType + "'}";
    }
}