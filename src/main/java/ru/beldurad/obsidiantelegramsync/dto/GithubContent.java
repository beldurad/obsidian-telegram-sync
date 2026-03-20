package ru.beldurad.obsidiantelegramsync.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GithubContent {

    private String content;
    private String sha;
}
