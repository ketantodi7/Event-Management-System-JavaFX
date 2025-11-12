/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ems_final.Utils;

import com.mycompany.ems_final.models.EventModel;
import com.mycompany.ems_final.models.UserModel;

/**
 *
 * @author Ketan Pawan Todi
 */
public class UserSession {
    private static UserSession instance;
    private EventModel selectedEvent;
    private EventModel updateEvent;
    private UserModel currentUser;

    private UserSession() { }

    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    public UserModel getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(UserModel user) {
        this.currentUser = user;
    }

    public EventModel getSelectedEvent() {
        return selectedEvent;
    }

    public void setSelectedEvent(EventModel event) {
        this.selectedEvent = event;
    }
    
        public EventModel getUpdateEventDetails() {
        return updateEvent;
    }

    public void setUpdateEventDetails(EventModel updateevent) {
        this.updateEvent = updateevent;
    }
}
