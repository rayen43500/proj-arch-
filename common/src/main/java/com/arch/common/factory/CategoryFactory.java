package com.arch.common.factory;

import com.arch.common.model.Category;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Thread-safe flyweight factory for Category instances.
 */
public final class CategoryFactory {
    private static final ConcurrentMap<String, Category> CACHE = new ConcurrentHashMap<>();

    private CategoryFactory() {}

    public static Category getCategory(String id, String name, String description, String icon) {
        return CACHE.computeIfAbsent(id, k -> new Category(id, name, description, icon));
    }

    public static int getCacheSize() { return CACHE.size(); }
}
