package br.villagemind;

import com.google.gson.*;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

final class Language implements AutoCloseable {
  private final URI uri;
  private final String model, key;
  private final HttpClient http =
      HttpClient.newBuilder()
          .connectTimeout(Duration.ofSeconds(3))
          .followRedirects(HttpClient.Redirect.NEVER)
          .build();
  private final AtomicBoolean busy = new AtomicBoolean();
  private final ExecutorService worker =
      Executors.newSingleThreadExecutor(
          Thread.ofPlatform().name("villagemind-interpreter").daemon().factory());

  Language(URI uri, String model, String key) {
    this.uri = uri;
    this.model = model;
    this.key = key;
  }

  static Language open(Path path) {
    if (!Files.isRegularFile(path)) return null;
    try (var in = Files.newInputStream(path)) {
      var p = new Properties();
      p.load(in);
      String mode = p.getProperty("mode", "nativo");
      if (mode.equals("nativo")) return null;
      var uri = URI.create(p.getProperty("endpoint", "http://127.0.0.1:11434/v1/chat/completions"));
      if (uri.getUserInfo() != null || uri.getFragment() != null || uri.getQuery() != null)
        return null;
      String key = null;
      if (mode.equals("local")
          && "127.0.0.1".equals(uri.getHost())
          && "http".equals(uri.getScheme()))
        return new Language(uri, p.getProperty("model", "qwen2.5:1.5b"), null);
      if (mode.equals("externo")
          && "https".equals(uri.getScheme())
          && "true".equals(p.getProperty("consent"))) {
        key = System.getenv("VILLAGEMIND_API_KEY");
        if (key != null && !key.isBlank() && p.getProperty("model") != null)
          return new Language(uri, p.getProperty("model"), key);
      }
    } catch (Exception e) {
      VillageMind.LOG.warn("Interpretação desativada por configuração inválida");
    }
    return null;
  }

  static String validate(String text) {
    try {
      var obj = JsonParser.parseString(text).getAsJsonObject();
      String topic = obj.get("topic").getAsString();
      if (obj.size() == 1
          && Set.of("familia", "noticias", "amizade", "saude", "profissao").contains(topic))
        return topic;
    } catch (RuntimeException ignored) {
    }
    return "desconhecido";
  }

  CompletableFuture<String> ask(String question) {
    if (!busy.compareAndSet(false, true)) return CompletableFuture.completedFuture("desconhecido");
    return CompletableFuture.supplyAsync(
            () -> {
              try {
                var body =
                    Map.of(
                        "model",
                        model,
                        "max_tokens",
                        32,
                        "temperature",
                        0,
                        "messages",
                        List.of(
                            Map.of(
                                "role",
                                "system",
                                "content",
                                "Responda somente em JSON com a chave topic entre familia,"
                                    + " noticias, amizade, saude, profissao e desconhecido."),
                            Map.of("role", "user", "content", question)));
                var req =
                    HttpRequest.newBuilder(uri)
                        .timeout(Duration.ofSeconds(10))
                        .header("Content-Type", "application/json");
                if (key != null) req.header("Authorization", "Bearer " + key);
                var result =
                    http.send(
                        req.POST(HttpRequest.BodyPublishers.ofString(new Gson().toJson(body)))
                            .build(),
                        HttpResponse.BodyHandlers.ofInputStream());
                try (var in = result.body()) {
                  CompletableFuture.delayedExecutor(10, TimeUnit.SECONDS)
                      .execute(
                          () -> {
                            try {
                              in.close();
                            } catch (Exception ignored) {
                            }
                          });
                  if (result.statusCode() != 200) return "desconhecido";
                  var data = in.readNBytes(16385);
                  if (data.length > 16384) return "desconhecido";
                  var msg =
                      JsonParser.parseString(
                              new String(data, java.nio.charset.StandardCharsets.UTF_8))
                          .getAsJsonObject()
                          .getAsJsonArray("choices")
                          .get(0)
                          .getAsJsonObject()
                          .getAsJsonObject("message");
                  return validate(msg.get("content").getAsString());
                }
              } catch (Exception e) {
                return "desconhecido";
              } finally {
                busy.set(false);
              }
            },
            worker)
        .completeOnTimeout("desconhecido", 12, TimeUnit.SECONDS);
  }

  public void close() {
    worker.shutdownNow();
    http.shutdownNow();
  }
}
