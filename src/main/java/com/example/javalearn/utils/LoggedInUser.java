package com.example.javalearn.utils;

import com.example.javalearn.models.User;

public class LoggedInUser {
    private static User user;

    public static void setUser(User u) { user = u; }
    public static User getUser() { return user; }
}
