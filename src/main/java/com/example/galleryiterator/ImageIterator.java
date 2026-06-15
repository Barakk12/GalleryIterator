package com.example.galleryiterator;

import java.io.File;

public interface ImageIterator {
    boolean hasNext();
    File next();
    boolean hasPrevious();
    File previous();
    File first();
    File last();
    int getIndex();
    int getSize();
    void setFilter(String extension);
}
