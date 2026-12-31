package models;

/** Priority of an aid request. A smaller level is more urgent. */
public enum Priority {
    CRITICAL(1),
    HIGH(2),
    NORMAL(3);

    private final int level;

    Priority(int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }
}
