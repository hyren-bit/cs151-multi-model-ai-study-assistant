package Strategy;

import Client.OllamaClient;
import Model.LLMResponse;
import Shared.ResponseState;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.net.URI;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;


/**
 * Tests the three concrete strategies against a fake Ollama server
 * on localhost:11434 (so no real Ollama or model is needed).
 * The fake server answers "answer from <model>" and returns HTTP 500
 * for gemma3:1b to simulate a failing model.
 */
class OllamaStrategyTest {

    private HttpServer server;
    private OllamaClient client;

    @BeforeEach
    void startFakeOllama() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/api/chat", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8);
            int status = 200;
            String response;
            if (body.contains("\"model\":\"gemma3:1b\"")) {
                status = 500;
                response = "error";
            } else {
                String model = body.replaceAll(".*\"model\":\"([^\"]+)\".*", "$1");
                response = "{\"model\":\"" + model
                        + "\",\"message\":{\"role\":\"assistant\",\"content\":\"answer from "
                        + model + "\"},\"done\":true}";
            }
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
        int port = server.getAddress().getPort();

        client = new OllamaClient(
                URI.create("http://localhost:" + port + "/api/chat")
        );
    }

    @AfterEach
    void stopFakeOllama() {
        if (server != null) {
            server.stop(0);
        }
    }

    private static LLMResponse await(CompletableFuture<LLMResponse> future) throws Exception {
        return future.get(5, TimeUnit.SECONDS);
    }

    @Test
    void displayNamesAreCorrect() {
        assertEquals("Llama", new LlamaStrategy(client).getDisplayName());
        assertEquals("Gemma", new GemmaStrategy(client).getDisplayName());
        assertEquals("Qwen", new QwenStrategy(client).getDisplayName());
    }

    @Test
    void llamaUsesLlamaModel() throws Exception {
        LLMResponse r = await(new LlamaStrategy(client).generate("What is OOP?"));
        assertTrue(r.isSuccess());
        assertEquals("answer from llama3.2:1b", r.getText());
        assertEquals("Llama", r.getModelName());
    }

    @Test
    void qwenUsesQwenModel() throws Exception {
        LLMResponse r = await(new QwenStrategy(client).generate("What is OOP?"));
        assertTrue(r.isSuccess());
        assertEquals("answer from qwen3:1.7b", r.getText());
    }

    @Test
    void httpErrorBecomesFailedResponse() throws Exception {
        LLMResponse r = await(new GemmaStrategy(client).generate("What is OOP?"));
        assertFalse(r.isSuccess());
        assertEquals(ResponseState.FAILED, r.getStatus());
        assertTrue(r.getText().contains("Error:"));
        assertTrue(r.getErrorMessage().contains("500"));
    }

    @Test
    void oneFailingStrategyDoesNotAffectTheOthers() throws Exception {
        // Controller-style use: only the LLMStrategy interface is visible.
        List<LLMStrategy> strategies = List.of(
                new LlamaStrategy(client), new GemmaStrategy(client), new QwenStrategy(client));

        List<CompletableFuture<LLMResponse>> futures =
                strategies.stream().map(s -> s.generate("What is OOP?")).toList();

        assertTrue(await(futures.get(0)).isSuccess());   // Llama
        assertFalse(await(futures.get(1)).isSuccess());  // Gemma
        assertTrue(await(futures.get(2)).isSuccess());   // Qwen
    }

    @Test
    void elapsedTimeIsRecorded() throws Exception {
        LLMResponse r = await(new LlamaStrategy(client).generate("Hi"));
        assertTrue(r.getResponseTimeMs() >= 0);
    }

    @Test
    void nullQuestionIsRejected() {
        assertThrows(NullPointerException.class,
                () -> new LlamaStrategy(client).generate(null));
    }

    @Test
    void nullClientIsRejected() {
        assertThrows(NullPointerException.class, () -> new QwenStrategy(null));
    }
}
