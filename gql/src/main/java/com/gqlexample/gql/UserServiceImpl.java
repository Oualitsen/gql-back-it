package com.gqlexample.gql;

import com.gqlexample.gql.generated.inputs.UserInput;
import com.gqlexample.gql.generated.services.UserService;
import com.gqlexample.gql.generated.types.User;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Service
public class UserServiceImpl implements UserService {

  @Override
  public User createUser(UserInput input, DataFetchingEnvironment dataFetchingEnvironment) {
    return User.builder()
        .name(input.getName())
        .id("id:" + System.currentTimeMillis())
        .build();
  }

  @Override
  public Flux<User> watchUser(DataFetchingEnvironment dataFetchingEnvironment) {
    System.out.println("Subscribed!");

    // Create a sink for multicasting users to all subscribers
    Sinks.Many<User> sink = Sinks.many().multicast().onBackpressureBuffer();

    // Start a background thread to emit users periodically
    new Thread(() -> {
      try {
        String[] names = {"Alice", "Bob", "Charlie", "Diana", "Eve"};
        for (int i = 0; i < names.length; i++) {
          User user = User.builder()
              .id(String.valueOf(i + 1))
              .name(names[i])
              .build();

          sink.tryEmitNext(user);  // emit to subscribers
          System.out.println("Emitted: " + user.getName());

          Thread.sleep(500); // sleep 2 seconds between emits
        }

        sink.tryEmitComplete(); // complete the stream
      } catch (InterruptedException e) {
        sink.tryEmitError(e);
      }
    }).start();

    // Return the Flux that subscribers will consume
    return sink.asFlux();
  }
}
