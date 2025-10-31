package org.gqlclient;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.gqlclient.generated.client.GQClient;
import org.gqlclient.generated.interfaces.GQClientAdapter;
import org.gqlclient.generated.interfaces.GQJsonDecoder;
import org.gqlclient.generated.interfaces.GQJsonEncoder;

public class Main {

  public static void main(String[] args) throws Exception {
    final OkHttpClient okHttpClient = new OkHttpClient();
    final ObjectMapper mapper = new ObjectMapper();
    GQClientAdapter adapter = new GQClientAdapter() {
      @Override
      public String execute(String payload) {
        RequestBody body = RequestBody.create(payload, MediaType.parse("application/json"));
        Request request = new Request.Builder()
            .url("http://localhost:8080/graphql")
            .post(body)
            .build();

        try (Response response = okHttpClient.newCall(request).execute()) {
          return response.body().string();
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
      }
    };

    GQJsonDecoder decoder = new GQJsonDecoder() {
      @Override
      public Map<String, Object> decode(String json) {
        try {
          return mapper.readValue(json, Map.class);
        } catch (Exception e) {
         throw new RuntimeException(e);
        }
      }
    };

   GQJsonEncoder encoder = new GQJsonEncoder() {
     @Override
     public String encode(Object json) {
       try {
         return mapper.writeValueAsString(json);
       } catch (Exception e) {
         throw new RuntimeException(e);
       }
     }
   };

    GQClient client = new GQClient(adapter, encoder, decoder, new SimpleWebSocketClient());


    client.subscriptions.watchUser(response -> {

      System.out.println("#1 => " + response.toJson());

    });
    Thread.sleep(10);
    client.subscriptions.watchUser(response -> {

      System.out.println("#2 => " + response.toJson());

    });

    Thread.sleep(5000);
  }

}