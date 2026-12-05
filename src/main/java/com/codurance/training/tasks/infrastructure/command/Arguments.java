package com.codurance.training.tasks.infrastructure.command;

public final class Arguments {
    private final String[] parts;

    public Arguments(String text, int count) {
        String[] found = text.split(" ", count);
        this.parts = new String[count];
        for (int i = 0; i < count; i++) {
            this.parts[i] = i < found.length ? found[i] : "";
        }
    }

    public String part(int index) {
        return parts[index];
    }
}
