package inventorysystem.models;

public class User {
    private int userId;
    private String username;
    private String fullName;
    private String businessName;
    
    // Constructor with business name (4 parameters)
    public User(int userId, String username, String fullName, String businessName) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.businessName = businessName;
    }
    
    // Constructor without business name (3 parameters - for backward compatibility)
    public User(int userId, String username, String fullName) {
        this(userId, username, fullName, "");
    }
    
    // Getters
    public int getUserId() {
        return userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public String getBusinessName() {
        return businessName;  // FIXED: Return the actual value, not throw exception
    }
    
    // Setters (optional)
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }
}