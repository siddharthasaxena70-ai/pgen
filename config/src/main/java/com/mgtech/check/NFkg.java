package com.mgtech.check;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

class User1 {
    private String username;
    private String email;
    private String password;
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public User1(String username, String email, String password) {
		super();
		this.username = username;
		this.email = email;
		this.password = password;
	}

    
}

public class NFkg {
    // Simulate a database operation to check user availability
    public Completable checkUsernameAvailability(String username) {
        return Completable.fromAction(() -> {
        	System.out.println("Validate User");
            // Simulate a delay of 1 second
            Thread.sleep(1000);
            if ("existingUser".equals(username)) {
                throw new RuntimeException("Username already taken");
            }
        });
    }

    // Simulate a validation check
    public Single<User1> validateUser(User1 user) {
        return Single.fromCallable(() -> {
            // Simulate a delay of 500 milliseconds
            Thread.sleep(500);
            if (user.getUsername().isEmpty()) {
                throw new RuntimeException("Username is required");
            }
            // Add more validation checks as needed
            return user;
        });
    }

    // Simulate a database operation to register the user
    public Completable registerUser(User1 user) {
        return Completable.fromAction(() -> {
            // Simulate a delay of 2 seconds
            Thread.sleep(2000);
            System.out.println("User registered successfully: " + user);
        });
    }
}