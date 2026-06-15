package com.example.galleryiterator;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ImageCollection {
    private final List<File> allFiles = new ArrayList<>();
    private List<File> filteredFiles = new ArrayList<>();
    private String currentFilter = "Все";

    public void loadFromFolder(File folder) {
        allFiles.clear();
        if (folder != null && folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    String name = file.getName().toLowerCase();
                    if (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".gif") || name.endsWith(".bmp")) {
                        allFiles.add(file);
                    }
                }
            }
        }
        applyFilter();
    }

    private void applyFilter() {
        filteredFiles.clear();
        for (File file : allFiles) {
            if (currentFilter.equals("Все") || file.getName().toLowerCase().endsWith(currentFilter.toLowerCase())) {
                filteredFiles.add(file);
            }
        }
    }

    public ImageIterator getIterator() {
        return new ImageIteratorImpl();
    }

    private class ImageIteratorImpl implements ImageIterator {
        private int cursor = -1;

        @Override
        public boolean hasNext() {
            return !filteredFiles.isEmpty();
        }

        @Override
        public File next() {
            if (filteredFiles.isEmpty()) return null;
            cursor = (cursor + 1) % filteredFiles.size();
            return filteredFiles.get(cursor);
        }

        @Override
        public boolean hasPrevious() {
            return !filteredFiles.isEmpty();
        }

        @Override
        public File previous() {
            if (filteredFiles.isEmpty()) return null;
            cursor = (cursor - 1 + filteredFiles.size()) % filteredFiles.size();
            return filteredFiles.get(cursor);
        }

        @Override
        public File first() {
            if (filteredFiles.isEmpty()) return null;
            cursor = 0;
            return filteredFiles.get(cursor);
        }

        @Override
        public File last() {
            if (filteredFiles.isEmpty()) return null;
            cursor = filteredFiles.size() - 1;
            return filteredFiles.get(cursor);
        }

        @Override
        public int getIndex() {
            return filteredFiles.isEmpty() ? 0 : cursor + 1;
        }

        @Override
        public int getSize() {
            return filteredFiles.size();
        }

        @Override
        public void setFilter(String extension) {
            currentFilter = extension;
            applyFilter();
            cursor = filteredFiles.isEmpty() ? -1 : 0;
        }
    }
}
