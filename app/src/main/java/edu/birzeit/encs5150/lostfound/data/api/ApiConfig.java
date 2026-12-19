package edu.birzeit.encs5150.lostfound.data.api;

/**
 * Addresses of our Spring Boot server.
 * The emulator reaches the laptop at 10.0.2.2. For a real phone, put the
 * laptop's Wi-Fi IP address here (same network).
 */
public class ApiConfig {

    public static final String BASE_URL = "http://10.0.2.2:8080/api";

    public static final String HEALTH = BASE_URL + "/health";
    public static final String CATEGORIES = BASE_URL + "/categories";
    public static final String LOCATIONS = BASE_URL + "/locations";
    public static final String REPORTS = BASE_URL + "/reports";
    public static final String CLAIMS = BASE_URL + "/claims";

    private ApiConfig() {
    }
}
