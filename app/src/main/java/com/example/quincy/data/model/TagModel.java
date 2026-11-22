package com.example.quincy.data.model;

public class TagModel {

    private final String id;
    private final String name;

    public TagModel(
            String id,
            String name) {

        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}