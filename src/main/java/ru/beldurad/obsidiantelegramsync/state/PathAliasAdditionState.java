package ru.beldurad.obsidiantelegramsync.state;

import lombok.Data;
import ru.beldurad.obsidiantelegramsync.dictionary.PathType;


@Data
public class PathAliasAdditionState {
    private String path;
    private String pathId;
    private String owner;
    private PathType type;
}
