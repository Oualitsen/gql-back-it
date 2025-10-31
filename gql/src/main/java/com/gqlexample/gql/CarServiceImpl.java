package com.gqlexample.gql;

import com.gqlexample.gql.generated.enums.Gender;
import com.gqlexample.gql.generated.services.CarService;
import com.gqlexample.gql.generated.types.Car;
import com.gqlexample.gql.generated.types.User;
import graphql.schema.DataFetchingEnvironment;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import javax.xml.crypto.Data;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class CarServiceImpl implements CarService {

  private static final List<String> MAKES = List.of("Toyota", "Ford", "Tesla", "BMW", "Honda");
  private static final List<String> MODELS = List.of("Camry", "F-150", "Model 3", "X5", "Civic");


  @Override
  public List<Car> getCarsByUserId(String userId, DataFetchingEnvironment env) {
    return List.of();
  }

  @Override
  public User getUser(DataFetchingEnvironment dataFetchingEnvironment) {
    return User.builder()
        .name("user " + System.currentTimeMillis())
        .id("id:" + System.currentTimeMillis())
        .build();
  }

  //Override
  public Flux<Car> watchCar(DataFetchingEnvironment env) {
    AtomicInteger counter = new AtomicInteger(0);
    return Flux.interval(Duration.ofSeconds(2))
        .map(i -> {
          int index = counter.getAndIncrement() % MAKES.size();
          var timestamp = System.currentTimeMillis();

          return new Car.Builder()
              .make(MAKES.get(index))
              .model(MODELS.get(index) + "-" + timestamp)
              .build();
        });
  }
  Random random = new Random();

 // @Override
  public Flux<Gender> watchGender(DataFetchingEnvironment env) {
    return    Flux.interval(Duration.ofSeconds(2))
        .map(i -> {
          if ( random.nextBoolean()) {
            return Gender.male;
          }
          return Gender.female;
        });
  }

}
