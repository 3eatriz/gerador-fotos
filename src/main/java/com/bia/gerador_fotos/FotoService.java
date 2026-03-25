package com.bia.gerador_fotos;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

@Service
public class FotoService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void gerarFotos(int quantidade) throws IOException {
        Path fotosPath = Paths.get("fotos");
        Files.createDirectories(fotosPath);

        // Limpar a pasta
        try (Stream<Path> paths = Files.walk(fotosPath)) {
            paths.filter(Files::isRegularFile).forEach(path -> {
                try {
                    Files.delete(path);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
        }

        for (int i = 1; i <= quantidade; i++) {
            String json = restTemplate.getForObject("https://randomuser.me/api/?results=1", String.class);
            JsonNode root = objectMapper.readTree(json);
            String photoUrl = root.get("results").get(0).get("picture").get("large").asText();

            byte[] imageBytes = restTemplate.getForObject(photoUrl, byte[].class);
            Path filePath = fotosPath.resolve("foto" + i + ".jpg");
            Files.write(filePath, imageBytes);
        }
    }
}