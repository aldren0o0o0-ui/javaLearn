package com.example.javalearn.utils;

import com.example.javalearn.models.User;
public class CurrentUser {
    private static int id;

    public static int getId() {
        return id;
    }
    public static void setId(int userId){
        id = userId;
    }
}
