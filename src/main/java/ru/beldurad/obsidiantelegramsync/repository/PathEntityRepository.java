package ru.beldurad.obsidiantelegramsync.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.beldurad.obsidiantelegramsync.entity.PathEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface PathEntityRepository extends JpaRepository<PathEntity, Long> {

    Optional<PathEntity> findByPathIdAndOwner(String pathId, String owner);

    List<PathEntity> findAllByOwner(String owner);
}
