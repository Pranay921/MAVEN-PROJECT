package com.devops.multitool;

/**
 * Launcher class — required for fat-JAR compatibility with JavaFX.
 * The main class in the shade-plugin manifest must NOT extend Application.
 */
public class Launcher {
    public static void main(String[] args) {
        App.main(args);
    }
}
