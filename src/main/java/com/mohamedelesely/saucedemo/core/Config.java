package com.mohamedelesely.saucedemo.core;

/** Runtime settings, overridable with -DbaseUrl=... and -Dheadless=false. */
public final class Config {

    private Config() {
    }

    public static String baseUrl() {
        return System.getProperty("baseUrl", "https://www.saucedemo.com");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(System.getProperty("headless", "true"));
    }
}
