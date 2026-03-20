package ru.beldurad.obsidiantelegramsync.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.beldurad.obsidiantelegramsync.dictionary.PathType;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PathEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String path;

    @Column(unique = true)
    private String pathId;
    private String owner;

    @Enumerated(EnumType.STRING)
    private PathType type;
}
