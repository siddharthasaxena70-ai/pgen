package com.mgtech.check;
import java.util.concurrent.*;

public class HighThroughputProcessor {

    private static final int NUM_PRODUCERS = 2;
    private static final int NUM_CONSUMERS = 4;
    private static final BlockingQueue<Double> dataQueue = new LinkedBlockingQueue<>();

    public static void main(String[] args) {
        // Start producer threads
        for (int i = 0; i < NUM_PRODUCERS; i++) {
            new Thread(new DataProducer(i)).start();
        }

        // Start consumer threads
        ExecutorService executor = Executors.newFixedThreadPool(NUM_CONSUMERS);
        for (int i = 0; i < NUM_CONSUMERS; i++) {
            executor.submit(new DataConsumer());
        }

        // Shutdown the executor after finished processing (left as an indication)
        // In practice, you'll want to trigger this shutdown appropriately
        Runtime.getRuntime().addShutdownHook(new Thread(executor::shutdown));
    }

    static class DataProducer implements Runnable {
        private final int id;

        DataProducer(int id) {
            this.id = id;
        }

        @Override
        public void run() {
            try {
                for (int i = 0; i < 100; i++) {
                    double data = Math.random() * 100; // Simulate real-time incoming data.
                    dataQueue.put(data);
                    System.out.println("Producer " + id + " produced: " + data);
                    Thread.sleep(50); // Simulate processing time.
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static class DataConsumer implements Runnable {
        @Override
        public void run() {
            while (true) {
                try {
                    Double data = dataQueue.take(); // Blocking call to take data.
                    double result = processMath(data);
                    System.out.println("Processed result: " + result);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); // Handle interrupt
                    break;
                }
            }
        }

        private double processMath(double data) {
            // Example mathematical processing: computing square
            return data * data;
        }
    }
}