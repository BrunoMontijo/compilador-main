package Compilador;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class AIConsultant {

    public static void askLlama(String errorMessage) {
        try {
            System.out.println("\n[IA Local] Consultando o Llama 3 para entender o problema. Aguarde...");

            String prompt = "Voce e um assistente integrado a um compilador didatico. "
                    + "O analisador encontrou o seguinte erro no codigo: '" + errorMessage + "'. "
                    + "Explique de forma bem curta qual e o problema e como consertar.";

            String promptSeguro = prompt.replace("\"", "\\\"")
                    .replace("\n", " ")
                    .replace("\r", " ")
                    .replace("\\", "\\\\");

            String jsonBody = "{"
                    + "\"model\": \"llama3\","
                    + "\"prompt\": \"" + promptSeguro + "\","
                    + "\"stream\": false"
                    + "}";

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(15))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:11434/api/generate"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                String body = response.body();
                String aiResponse = body.split("\"response\":\"")[1].split("\",\"done\"")[0];
                aiResponse = aiResponse.replace("\\n", "\n")
                        .replace("\\\"", "\"")
                        .replace("\\t", "    ");

                System.out.println("\nDica do Assistente IA:");
                System.out.println(aiResponse);
                System.out.println("--------------------------------------------------\n");
            } else {

                System.out.println("[IA Local] O servidor Ollama respondeu com erro: " + response.statusCode());
                System.out.println("Detalhe do erro (Ollama): " + response.body());
            }

        } catch (Exception e) {
            System.out.println("[IA Local] Falha na comunicacao: " + e.getMessage());
        }
    }
}