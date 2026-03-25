package com.bia.gerador_fotos;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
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
            BufferedImage image = null;
            int attempts = 0;
            do {
                attempts++;
                if (attempts > 5) {
                    throw new IOException("Não foi possível obter uma imagem válida após 5 tentativas.");
                }
                String json = restTemplate.getForObject("https://randomuser.me/api/?results=1", String.class);
                JsonNode root = objectMapper.readTree(json);
                String photoUrl = root.get("results").get(0).get("picture").get("medium").asText();

                byte[] imageBytes = restTemplate.getForObject(photoUrl, byte[].class);
                image = ImageIO.read(new ByteArrayInputStream(imageBytes));
            } while (image == null);

            // Redimensionar para 512x512
            int newWidth = 512;
            int newHeight = 512;
            BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = resizedImage.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.drawImage(image, 0, 0, newWidth, newHeight, null);
            g2d.dispose();
            image = resizedImage;

            Path filePath = fotosPath.resolve("foto" + i + ".png");
            ImageIO.write(image, "png", filePath.toFile());
        }
    }
}