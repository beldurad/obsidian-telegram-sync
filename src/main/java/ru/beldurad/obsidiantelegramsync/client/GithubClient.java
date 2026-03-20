package ru.beldurad.obsidiantelegramsync.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import ru.beldurad.obsidiantelegramsync.dto.GithubContent;
import ru.beldurad.obsidiantelegramsync.exception.GithubClientException;
import ru.beldurad.obsidiantelegramsync.exception.GithubPathCheckException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class GithubClient {

    private final RestTemplate restTemplate;

    @Value("${github.token}")
    private String token;

    @Value("${github.username}")
    private String githubUsername;

    @Value("${github.repo}")
    private String githubRepo;

    public boolean pathExists (final String path) {

        HttpEntity<Void> entity = new HttpEntity<>(getHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    String.format(
                            "https://api.github.com/repos/%s/%s/contents/%s",
                            githubUsername, githubRepo, path),
                    HttpMethod.GET,
                    entity,
                    String.class
            );
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            throw new GithubPathCheckException(e.getMessage());
        }




    }

    private HttpHeaders getHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept", "application/vnd.github.object");
        headers.set("Authorization", "Bearer " + token);
        headers.set("X-GitHub-Api-Version", "2022-11-28");
        return headers;
    }

    private GithubContent getContent(String path) {
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(getHeaders());

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    String.format("https://api.github.com/repos/%s/%s/contents/%s",
                            githubUsername, githubRepo, path),
                    HttpMethod.GET,
                    entity,
                    Map.class
            );
            Map body = response.getBody();

            String contentBase64 = (String) body.get("content");

            String sha = (String) body.get("sha");

            contentBase64 = contentBase64.replaceAll("\\n", "");

            byte[] decodedBytes = Base64.getDecoder().decode(contentBase64);
            String content = new String(decodedBytes, StandardCharsets.UTF_8);

            return new GithubContent(content, sha);

        } catch (Exception e) {
            throw new GithubClientException(e.getMessage());
        }
    }

    public void updateFile(String pathToFile, String newContent) {

        GithubContent existingContent = getContent(pathToFile);

        String allContent = existingContent.getContent() + "\n" + newContent;
        String encodedContent = Base64.getEncoder()
                .encodeToString(allContent.getBytes(StandardCharsets.UTF_8));

        addContent(pathToFile, encodedContent, existingContent.getSha());
    }

    public void addNewFile(String pathToFile, String newContent) {
        addContent(pathToFile, newContent, null);
    }

    private void addContent(String pathToFile, String content, String sha) {
        Map<String, Object> putBody = new HashMap<>();
        putBody.put("message", "update via telegram bot");
        putBody.put("content", content);

        if (sha != null) putBody.put("sha", sha);

        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(putBody, getHeaders());

        try {
            restTemplate.exchange(
                    String.format(
                            "https://api.github.com/repos/%s/%s/contents/%s",
                            githubUsername, githubRepo, pathToFile
                    ),
                    HttpMethod.PUT,
                    entity,
                    String.class
            );
        } catch (Exception e) {
            throw new GithubClientException(e.getMessage());
        }
    }
}
