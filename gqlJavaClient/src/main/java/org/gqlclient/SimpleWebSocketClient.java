package org.gqlclient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import okhttp3.*;
import org.gqlclient.generated.interfaces.GQWebSocketAdapter;

public class SimpleWebSocketClient implements GQWebSocketAdapter {

  private final OkHttpClient client;
  private WebSocket webSocket;

  private List<Consumer<String>> onMessages = new ArrayList<>();

  public SimpleWebSocketClient() {
    client = new OkHttpClient();
  }


  @Override
  public void onMessage(Consumer<String> message) {
    onMessages.add(message);
  }

  public void sendMessage(String message) {
    System.out.println("Sending Message: " + message);
    if (webSocket != null) {
      webSocket.send(message);
    } else {
      System.err.println("⚠️ WebSocket not connected!");
    }
  }

  public void close() {
    if (webSocket != null) {
      webSocket.close(1000, "Client closing");
      client.dispatcher().executorService().shutdown();
      webSocket = null;
    }
  }


  @Override
  public void connect(Consumer<Void> onConnected, Consumer<Throwable> onFailure) {

    if(webSocket != null) {
      onConnected.accept(null);
      return;
    }


    System.out.println("Starting SimpleWebSocketClient");
    String url = "ws://localhost:8080/graphql";
    Request request = new Request.Builder()
        .url(url)
        .build();

    webSocket = client.newWebSocket(request, new WebSocketListener() {
      @Override
      public void onOpen(WebSocket webSocket, Response response) {
        System.out.println("✅ Connected to server");
        onConnected.accept(null);
      }

      @Override
      public void onMessage(WebSocket webSocket, String text) {
        onMessages.forEach(m -> m.accept(text));
      }

      @Override
      public void onClosing(WebSocket webSocket, int code, String reason) {
        System.out.println("⚠️ Closing: " + reason);
        webSocket.close(1000, null);
        System.out.println("🔒 Connection closed");
      }

      @Override
      public void onFailure(WebSocket webSocket, Throwable t, Response response) {
        System.err.println("❌ Error: " + t.getMessage());
        onFailure.accept(t);

      }
    });
  }


}

