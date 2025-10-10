package com.example.event;

public class MyEvent {

    private String usremail;
    private String operation; // "CREATE" or "DELETE"
    private Long userId;

    // Constructors
    public MyEvent() {}

    public MyEvent(String email, String operation, Long userId) {
        this.usremail = email;
        this.operation = operation;
        this.userId = userId;
    }

    // Getters and Setters
    public String getEmail() { return usremail; }
    public void setEmail(String email) { this.usremail = email; }
    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Object getEventType() {
        return operation;
    }
}
