package com.mgtech.check;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class EventDrivenApp {

   public static void main(String[] args) {
   	Scanner scanner = new Scanner(System.in);
   	System.out.println("Enter your input (type 'exit' to quit):");

   	Observable<String> userInputObservable = Observable.create(emitter -> {
   		while (true) {
   			String input = scanner.nextLine();
   			if ("exit".equalsIgnoreCase(input)) {
   				emitter.onComplete();
   				break;
   			}
   			emitter.onNext(input);
   		}
   	});

   	Disposable disposable = userInputObservable
   			.subscribeOn(Schedulers.io())
   			.observeOn(Schedulers.single())
   			.flatMap(input -> Observable.just(input).delay(1, TimeUnit.SECONDS))
   			.subscribe(input -> {
   				System.out.println("Processing: " + input);
   			}, throwable -> {
   				System.err.println("Error: " + throwable.getMessage());
   			}, () -> {
   				System.out.println("Input stream completed.");
   				scanner.close();
   			});
   	disposable.dispose(); // Uncomment this if you want to dispose the subscription manually
   }
}