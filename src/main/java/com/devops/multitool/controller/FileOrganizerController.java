package com.devops.multitool.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller for the File Organizer tool.
 * Sorts files in a directory into categorized subfolders.
 */
public class FileOrganizerController {

    /** Extension-to-category mapping */
    private static final Map<String, String> EXTENSION_MAP = new HashMap<>();

    static {
        // Images
        String[] images = {"jpg", "jpeg", "png", "gif", "bmp", "svg", "webp", "ico", "tiff"};
        for (String ext : images) EXTENSION_MAP.put(ext, "Images");

        // Documents
        String[] docs = {"pdf", "doc", "docx", "txt", "xls", "xlsx", "ppt", "pptx", "odt", "csv", "rtf", "md"};
        for (String ext : docs) EXTENSION_MAP.put(ext, "Documents");

        // Videos
        String[] videos = {"mp4", "avi", "mkv", "mov", "wmv", "flv", "webm", "m4v"};
        for (String ext : videos) EXTENSION_MAP.put(ext, "Videos");

        // Music
        String[] music = {"mp3", "wav", "flac", "aac", "ogg", "wma", "m4a"};
        for (String ext : music) EXTENSION_MAP.put(ext, "Music");

        // Archives
        String[] archives = {"zip", "rar", "7z", "tar", "gz", "bz2", "xz"};
        for (String ext : archives) EXTENSION_MAP.put(ext, "Archives");

        // Code
        String[] code = {"java", "py", "js", "html", "css", "cpp", "c", "h", "xml", "json", "yaml", "yml", "sh", "bat"};
        for (String ext : code) EXTENSION_MAP.put(ext, "Code");

        // Executables
        String[] executables = {"exe", "msi", "dmg", "deb", "rpm", "jar", "apk"};
        for (String ext : executables) EXTENSION_MAP.put(ext, "Executables");
    }

    /**
     * Organizes files in the given directory into categorized subfolders.
     *
     * @param directoryPath the directory to organize
     * @return summary of the operation
     * @throws IOException if file operations fail
     */
    public String organizeFiles(String directoryPath) throws IOException {
        File dir = new File(directoryPath);

        if (!dir.exists()) {
            return "Error: Directory does not exist — " + directoryPath;
        }
        if (!dir.isDirectory()) {
            return "Error: Path is not a directory — " + directoryPath;
        }

        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            return "Directory is empty. Nothing to organize.";
        }

        int movedCount = 0;
        int skippedCount = 0;
        StringBuilder log = new StringBuilder();

        for (File file : files) {
            if (file.isDirectory()) {
                skippedCount++;
                continue;
            }

            String extension = getExtension(file.getName()).toLowerCase();
            String category = EXTENSION_MAP.getOrDefault(extension, "Other");

            // Create category folder
            File categoryDir = new File(dir, category);
            if (!categoryDir.exists()) {
                categoryDir.mkdirs();
            }

            // Move file
            Path source = file.toPath();
            Path target = categoryDir.toPath().resolve(file.getName());

            // Handle duplicate names
            if (Files.exists(target)) {
                String baseName = file.getName().substring(0, file.getName().lastIndexOf('.'));
                target = categoryDir.toPath().resolve(baseName + "_copy." + extension);
            }

            try {
                Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
                log.append("  ✓ ").append(file.getName()).append(" → ").append(category).append("/\n");
                movedCount++;
            } catch (IOException e) {
                log.append("  ✗ Failed: ").append(file.getName()).append(" — ").append(e.getMessage()).append("\n");
            }
        }

        return String.format("Organization Complete!\n\nMoved: %d files\nSkipped: %d directories\n\nDetails:\n%s",
                movedCount, skippedCount, log.toString());
    }

    /**
     * Returns the file extension (without dot).
     */
    private String getExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot == -1 || lastDot == filename.length() - 1) {
            return "";
        }
        return filename.substring(lastDot + 1);
    }

    /**
     * Returns the category for a file extension.
     */
    public static String getCategory(String extension) {
        return EXTENSION_MAP.getOrDefault(extension.toLowerCase(), "Other");
    }
}
