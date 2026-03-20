package ru.beldurad.obsidiantelegramsync;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import ru.beldurad.obsidiantelegramsync.entity.PathEntity;
import ru.beldurad.obsidiantelegramsync.state.PathAliasAdditionState;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PathEntityMapper {

    PathEntity toPathEntity(PathAliasAdditionState pathAliasAdditionState);
}
