package com.mgtech.check;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.reactivestreams.Publisher;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ThreadSafeSerializationExample {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void main(String[] args) {
        // Sample data
        List<User> users = new ArrayList<>();
        users.add(new User(1, "Alice"));
        users.add(new User(2, "Bob"));
        users.add(new User(3, "Charlie"));

        // Create a Flux of User objects
        Flux<User> userFlux = Flux.fromIterable(users);

        // Serialize each user object in a thread-safe manner
        Flux<String> serializedFlux = userFlux
                .map(user -> serializeUser(user))
                .publishOn(Schedulers.parallel()); // Limit concurrent processing

        // Subscribe and print serialized data
        serializedFlux
                .subscribe(System.out::println);
    }

    private static String serializeUser(User user) {
        try {
            return objectMapper.writeValueAsString(user);
        } catch (IOException e) {
            throw new RuntimeException("Error serializing user", e);
        }
    }

    static class User {
        private int id;
        private String name;

        public User(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}