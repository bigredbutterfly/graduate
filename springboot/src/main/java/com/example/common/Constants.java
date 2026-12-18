package com.example.common;

public interface Constants {

    String TOKEN = "token";

    String USER_DEFAULT_PASSWORD = System.getenv().getOrDefault("USER_DEFAULT_PASSWORD", "change-me");

}
