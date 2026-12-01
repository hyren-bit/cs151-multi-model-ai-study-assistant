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

/** Tests LLM strategies using a fake Ollama server */
class OllamaStrategyTest {

    private HttpServer server;
    private OllamaClient client;

    /** Starts the fake Ollama server before each test */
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

    /** Stops the fake Ollama server after each test */
    @AfterEach
    void stopFakeOllama() {
        if (server != null) {
            server.stop(0);
        }
    }

    /**
     * Waits for the response for up to 5 seconds
     * @param future the asynchronous response
     * @return the LLM response
     * @throws Exception if waiting fails
     */
    private static LLMResponse await(CompletableFuture<LLMResponse> future) throws Exception {
        return future.get(5, TimeUnit.SECONDS);
    }

    /** Tests the display names of all strategies */
    @Test
    void displayNamesAreCorrect() {
        assertEquals("Llama", new LlamaStrategy(client).getDisplayName());
        assertEquals("Gemma", new GemmaStrategy(client).getDisplayName());
        assertEquals("Qwen", new QwenStrategy(client).getDisplayName());
    }

    /** Tests a successful Llama response */
    @Test
    void llamaUsesLlamaModel() throws Exception {
        LLMResponse r = await(new LlamaStrategy(client).generate("What is OOP?"));
        assertTrue(r.isSuccess());
        assertEquals("answer from llama3.2:1b", r.getText());
        assertEquals("Llama", r.getModelName());
    }

    /** Tests the response when an HTTP error occurs */
    @Test
    void httpErrorBecomesFailedResponse() throws Exception {
        LLMResponse r = await(new GemmaStrategy(client).generate("What is OOP?"));
        assertFalse(r.isSuccess());
        assertEquals(ResponseState.FAILED, r.getStatus());
        assertTrue(r.getText().contains("Error:"));
        assertTrue(r.getErrorMessage().contains("500"));
    }

    /** Tests whether one failing strategy affects the others */
    @Test
    void oneFailingStrategyDoesNotAffectTheOthers() throws Exception {
        // Controller-style use: only the LLMStrategy interface is visible.
        List<LLMStrategy> strategies = List.of(
                new LlamaStrategy(client), new GemmaStrategy(client), new QwenStrategy(client));

        List<CompletableFuture<LLMResponse>> futures =
                strategies.stream().map(s -> s.generate("What is OOP?")).toList();

        assertTrue(await(futures.get(0)).isSuccess());   // Llama
        assertFalse(await(futures.get(1)).isSuccess()); // Gemma
        assertTrue(await(futures.get(2)).isSuccess());   // Qwen
    }

    /** Tests the recorded response time */
    @Test
    void elapsedTimeIsRecorded() throws Exception {
        LLMResponse r = await(new LlamaStrategy(client).generate("Hi"));
        assertTrue(r.getResponseTimeMs() >= 0);
    }

    /** Tests null question handling */
    @Test
    void nullQuestionIsRejected() {
        assertThrows(NullPointerException.class,
                () -> new LlamaStrategy(client).generate(null));
    }

    /** Tests null client handling */
    @Test
    void nullClientIsRejected() {
        assertThrows(NullPointerException.class, () -> new QwenStrategy(null));
    }

    /** Tests the status of an empty response */
    @Test
    void emptyResponseIsInvalid() {
        LLMResponse r = LLMResponse.success("Llama", "", 100);

        assertEquals(ResponseState.INVALID_RESPONSE, r.getStatus());
        assertFalse(r.isSuccess());
    }

    /** Tests the timeout response status */
    @Test
    void timeoutBecomesTimeoutResponse() {
        LLMResponse r = LLMResponse.failure("Llama", "Timeout", 100);

        assertEquals(ResponseState.TIMEOUT, r.getStatus());
        assertFalse(r.isSuccess());
    }

    /** Mock strategy used for substitution testing */
    private static class MockLLMStrategy implements LLMStrategy {

        @Override
        public String getDisplayName() {
            return "Mock";
        }

        @Override
        public CompletableFuture<LLMResponse> generate(String question) {
            return CompletableFuture.completedFuture(
                    LLMResponse.success("Mock", "Mock answer", 100)
            );
        }
    }

    /** Tests strategy substitution using MockLLMStrategy */
    @Test
    void strategyCanBeSubstituted() throws Exception {
        LLMStrategy strategy = new LlamaStrategy(client);
        LLMResponse r = await(strategy.generate("What is OOP?"));

        assertTrue(r.isSuccess());

        strategy = new MockLLMStrategy();
        r = await(strategy.generate("What is OOP?"));

        assertTrue(r.isSuccess());
        assertEquals("Mock", r.getModelName());
        assertEquals("Mock answer", r.getText());
    }
}
