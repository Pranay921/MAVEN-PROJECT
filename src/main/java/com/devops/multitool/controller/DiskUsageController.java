package com.devops.multitool.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Controller for the Disk Usage Analyzer tool.
 * Scans directories and reports sizes.
 */
public class DiskUsageController {

    /**
     * Represents a file/folder entry with its size.
     */
    public static class DiskEntry implements Comparable<DiskEntry> {
        private final String name;
        private final String path;
        private final long size;
        private final boolean isDirectory;

        public DiskEntry(String name, String path, long size, boolean isDirectory) {
            this.name = name;
            this.path = path;
            this.size = size;
            this.isDirectory = isDirectory;
        }

        public String getName() { return name; }
        public String getPath() { return path; }
        public long getSize() { return size; }
        public boolean isDirectory() { return isDirectory; }

        @Override
        public int compareTo(DiskEntry o) {
            return Long.compare(o.size, this.size); // descending
        }
    }

    /**
     * Scan a directory and return its immediate children with sizes.
     */
    public List<DiskEntry> scanDirectory(String dirPath) throws IOException {
        File dir = new File(dirPath);
        if (!dir.exists() || !dir.isDirectory()) {
            throw new IOException("Invalid directory: " + dirPath);
        }

        List<DiskEntry> entries = new ArrayList<>();
        File[] children = dir.listFiles();
        if (children == null) return entries;

        for (File child : children) {
            long size;
            if (child.isDirectory()) {
                size = calculateDirSize(child.toPath());
            } else {
                size = child.length();
            }
            entries.add(new DiskEntry(child.getName(), child.getAbsolutePath(), size, child.isDirectory()));
        }

        Collections.sort(entries);
        return entries;
    }

    /**
     * Find the N largest files in a directory tree.
     */
    public List<DiskEntry> findLargestFiles(String dirPath, int count) throws IOException {
        File dir = new File(dirPath);
        if (!dir.exists() || !dir.isDirectory()) {
            throw new IOException("Invalid directory: " + dirPath);
        }

        PriorityQueue<DiskEntry> pq = new PriorityQueue<>(Comparator.comparingLong(DiskEntry::getSize));

        Files.walkFileTree(dir.toPath(), new HashSet<>(), 5, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (attrs.isRegularFile()) {
                    DiskEntry entry = new DiskEntry(file.getFileName().toString(),
                            file.toAbsolutePath().toString(), attrs.size(), false);
                    pq.add(entry);
                    if (pq.size() > count) pq.poll();
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });

        List<DiskEntry> result = new ArrayList<>(pq);
        result.sort(Collections.reverseOrder());
        return result;
    }

    /**
     * Get drive / root partition info.
     */
    public List<String[]> getDriveInfo() {
        List<String[]> drives = new ArrayList<>();
        for (File root : File.listRoots()) {
            String name = root.getAbsolutePath();
            long total = root.getTotalSpace();
            long free = root.getFreeSpace();
            long used = total - free;
            double pct = total > 0 ? (used * 100.0 / total) : 0;
            drives.add(new String[]{
                    name,
                    formatBytes(total),
                    formatBytes(used),
                    formatBytes(free),
                    String.format("%.1f%%", pct)
            });
        }
        return drives;
    }

    private long calculateDirSize(Path path) {
        AtomicLong size = new AtomicLong(0);
        try {
            Files.walkFileTree(path, new HashSet<>(), 5, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    size.addAndGet(attrs.size());
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exc) {
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            // ignore
        }
        return size.get();
    }

    public static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024) return String.format("%.1f KB", kb);
        double mb = kb / 1024.0;
        if (mb < 1024) return String.format("%.1f MB", mb);
        double gb = mb / 1024.0;
        if (gb < 1024) return String.format("%.1f GB", gb);
        double tb = gb / 1024.0;
        return String.format("%.1f TB", tb);
    }
}
