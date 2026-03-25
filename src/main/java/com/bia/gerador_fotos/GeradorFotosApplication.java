package com.bia.gerador_fotos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

import java.util.Scanner;

@SpringBootApplication
public class GeradorFotosApplication {

	@Autowired
	private FotoService fotoService;

	public static void main(String[] args) {
		SpringApplication.run(GeradorFotosApplication.class, args);
	}

	@EventListener(ApplicationReadyEvent.class)
	public void startConsole() {
		Scanner scanner = new Scanner(System.in);
		System.out.println("Aplicação iniciada. Digite comandos:");
		while (true) {
			System.out.print("> ");
			String input = scanner.nextLine().trim();
			if (input.startsWith("run(") && input.endsWith(")")) {
				String numStr = input.substring(4, input.length() - 1);
				try {
					int quantidade = Integer.parseInt(numStr);
					fotoService.gerarFotos(quantidade);
					System.out.println("Fotos geradas com sucesso!");
				} catch (NumberFormatException e) {
					System.out.println("Número inválido. Use run(<numero>).");
				} catch (Exception e) {
					System.out.println("Erro ao gerar fotos: " + e.getMessage());
				}
			} else if (input.equals("exit")) {
				System.out.println("Encerrando aplicação...");
				System.exit(0);
			} else {
				System.out.println("Comando inválido. Use run(<numero>) para gerar fotos ou exit para sair.");
			}
		}
	}

}
