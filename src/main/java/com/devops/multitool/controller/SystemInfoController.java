package com.devops.multitool.controller;

import com.devops.multitool.model.SystemData;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;

/**
 * Controller for the System Info tool.
 * Gathers system information using Java APIs.
 */
public class SystemInfoController {

    /**
     * Collects and returns current system information.
     */
    public SystemData getSystemInfo() {
        SystemData data = new SystemData();
        Runtime runtime = Runtime.getRuntime();
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();

        data.setOsName(System.getProperty("os.name"));
        data.setOsVersion(System.getProperty("os.version"));
        data.setOsArch(System.getProperty("os.arch"));
        data.setJavaVersion(System.getProperty("java.version"));
        data.setJavaVendor(System.getProperty("java.vendor"));
        data.setAvailableProcessors(runtime.availableProcessors());
        data.setTotalMemory(runtime.totalMemory());
        data.setFreeMemory(runtime.freeMemory());
        data.setMaxMemory(runtime.maxMemory());
        data.setUserName(System.getProperty("user.name"));
        data.setUserHome(System.getProperty("user.home"));

        return data;
    }

    /**
     * Formats bytes into a human-readable string.
     */
    public static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "";
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }
}
