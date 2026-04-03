package com.expensesplitter.model;

/**
 * Base class for all entities in the expense splitter system.
 * Demonstrates inheritance.
 */
public abstract class Entity {
    protected String id;
    protected String name;

    public Entity(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Entity{id='" + id + "', name='" + name + "'}";
    }
}