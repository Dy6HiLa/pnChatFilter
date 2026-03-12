package ru.privatenull.filter;

public class FilterResult {

    public enum Type {
        PASS,
        HIGH_TARGET,
        LOW_TARGET,
        UTF_BLOCKED,
        CAPS_BLOCKED,
        IP_BLOCKED,
        SIGN_BLOCKED
    }

    public static final FilterResult PASS = new FilterResult(Type.PASS, null);

    private final Type type;
    private final String modifiedMessage;

    public FilterResult(Type type, String modifiedMessage) {
        this.type = type;
        this.modifiedMessage = modifiedMessage;
    }

    public Type getType() {
        return type;
    }

    public String getModifiedMessage() {
        return modifiedMessage;
    }

    public boolean isPassed() {
        return type == Type.PASS;
    }

    public boolean hasModifiedMessage() {
        return modifiedMessage != null;
    }
}
