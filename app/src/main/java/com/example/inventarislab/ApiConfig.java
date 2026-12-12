package com.example.inventarislab;

public class ApiConfig {
    // Standard base URL for Android Studio Emulator.
    // Replace with IP address (e.g., http://192.168.1.10/inventaris_lab/) if testing on physical device.
    public static final String BASE_URL = "http://192.168.1.13/inventaris_lab/";

    public static final String URL_LOGIN = BASE_URL + "login.php";
    public static final String URL_READ = BASE_URL + "read.php";
    public static final String URL_CREATE = BASE_URL + "create.php";
    public static final String URL_UPDATE = BASE_URL + "update.php";
    public static final String URL_DELETE = BASE_URL + "delete.php";
    public static final String URL_UPLOADS = BASE_URL + "uploads/";
}
