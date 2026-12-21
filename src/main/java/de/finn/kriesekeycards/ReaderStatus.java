package de.finn.kriesekeycards;

import net.minecraft.util.StringRepresentable;

public enum ReaderStatus implements StringRepresentable {
    IDLE("idle"),
    GRANTED("granted"),
    DENIED("denied");

    private final String name;

    ReaderStatus(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
