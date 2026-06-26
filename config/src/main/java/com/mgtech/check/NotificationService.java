import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.concurrent.TimeUnit;

public class AsyncFunctionalInterfaceTest {

    @FunctionalInterface
    public interface AsyncOperation {
        Mono<Integer> apply(String input);
    }

    private AsyncOperation asyncOperation = input -> Mono.just(input.length())
            .delayElement(Duration.ofMillis(100), Schedulers.parallel());

    @Test
    public void testAsyncOperation() {
        StepVerifier.create(asyncOperation.apply("Hello"))
                .expectNext(5)
                .verifyComplete(Duration.ofSeconds(2));
    }

    @Test
    public void testAsyncOperationWithError() {
        AsyncOperation asyncOperationWithError = input -> Mono.error(new RuntimeException("Test Error"));

        StepVerifier.create(asyncOperationWithError.apply("Hello"))
                .expectError(RuntimeException.class)
                .verify(Duration.ofSeconds(2));
    }
}