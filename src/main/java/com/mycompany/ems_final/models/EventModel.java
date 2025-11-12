package com.mycompany.ems_final.models;

public class EventModel {
    
    private int id;
    private String name;
    private String description;
    private String fees;
    private String type;
    private String start;
    private String end;
    private boolean registered; // ✅ NEW FIELD

    // Default Constructor 
    public EventModel() {
        this(0, "", "", "", "", "", "");
    }

    // Parameterized Constructor 
    public EventModel(int id, String name, String description, String fees, String type, String start, String end) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.fees = fees;
        this.type = type;
        this.start = start;
        this.end = end;
        this.registered = false; // default = not registered
    }

    // ------------------------------------
    // --- Getter Methods ---
    // ------------------------------------
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getFees() {
        return fees;
    }

    public String getType() {
        return type;
    }

    public String getStart() {
        return start;
    }

    public String getEnd() {
        return end;
    }

    public boolean isRegistered() { // ✅ Needed for TableView logic
        return registered;
    }

    // ------------------------------------
    // --- Setter Methods ---
    // ------------------------------------
    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setFees(String fees) {
        this.fees = fees;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setStart(String start) {
        this.start = start;
    }

    public void setEnd(String end) {
        this.end = end;
    }

    public void setRegistered(boolean registered) { // ✅ NEW SETTER
        this.registered = registered;
    }
}
