package org.gqlclient;

import okhttp3.*;
import org.gqlclient.generated.interfaces.GQWebSocketAdapter;

public class SimpleWebSocketClient implements GQWebSocketAdapter {

  private final OkHttpClient client;
  private WebSocket webSocket;

  public SimpleWebSocketClient() {
    client = new OkHttpClient();
  }

  public void start() {
    System.out.println("Starting SimpleWebSocketClient");
    String url = "ws://localhost:8080/graphql";
    Request request = new Request.Builder()
        .url(url)
        .build();

    webSocket = client.newWebSocket(request, new WebSocketListener() {
      @Override
      public void onOpen(WebSocket webSocket, Response response) {
        System.out.println("✅ Connected to server");
        onConnectionReady();
      }

      @Override
      public void onMessage(WebSocket webSocket, String text) {
        System.out.println("📩 Received message: " + text);
        SimpleWebSocketClient.this.onMessage(text);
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
      }
    });

    // The client holds threads for the websocket listener
    // To properly close it, call client.dispatcher().executorService().shutdown();
  }

  @Override
  public void onConnectionReady() {
    System.out.println("onConnectionReady called");
  }

  @Override
  public void onMessage(String message) {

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
    }
  }

  @Override
  public void connect() {
    System.out.println("Connecting to SimpleWebSocketClient websocket = " + webSocket);
    if(webSocket == null) {
      start();
    }
  }
}

