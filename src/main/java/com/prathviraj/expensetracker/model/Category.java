package com.prathviraj.expensetracker.model;

public enum Category {
    FOOD, TRANSPORT, SHOPPING, BILLS, ENTERTAINMENT, HEALTH, EDUCATION, OTHER;

    /** Maps any text (for example from an LLM) to a category; unknown values become OTHER. */
    public static Category fromString(String value) {
        if (value == null) {
            return OTHER;
        }
        try {
            return Category.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return OTHER;
        }
    }
}
