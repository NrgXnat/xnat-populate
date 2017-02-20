package org.nrg.populate.enums

enum Accessibility {
    PUBLIC ("public"),
    PROTECTED ("protected"),
    PRIVATE ("private")

    private final String name

    String getName() {
        name
    }

    Accessibility(String name) {
        this.name = name
    }

    static Accessibility get(String value) {
        values().find {
            it.name == value
        }
    }
}