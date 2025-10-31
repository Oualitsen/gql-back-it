package com.gqlexample.gql;

import com.gqlexample.gql.generated.inputs.UserInput;
import com.gqlexample.gql.generated.services.UserService;
import com.gqlexample.gql.generated.types.User;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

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
    System.out.println("Subscripbed!");
    return Flux.just(
        User.builder().id("1").name("Alice").build(),
        User.builder().id("2").name("Bob").build(),
        User.builder().id("3").name("Charlie").build()
    );
  }
}
