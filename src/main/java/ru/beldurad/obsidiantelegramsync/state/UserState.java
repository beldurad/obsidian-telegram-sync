package ru.beldurad.obsidiantelegramsync.state;

public enum UserState {
    DEFAULT(StateGroup.DEFAULT),
    WAIT_PATH_TYPE(StateGroup.PATH_CREATE),
    WAIT_PATH(StateGroup.PATH_CREATE),
    WAIT_PATH_ID(StateGroup.PATH_CREATE),
    WAIT_ADD_PATH_ID(StateGroup.FILE_ADD),
    WAIT_ADD_TEXT(StateGroup.FILE_ADD),
    WAIT_FILE_NAME(StateGroup.FILE_ADD),;

    private final StateGroup group;

    UserState(StateGroup group) {
        this.group = group;
    }

    public boolean isInGroup(StateGroup group) {
        return this.group == group;
    }
}
