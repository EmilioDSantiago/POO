package library.services;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

import library.model.Person;

/** Registers people and authenticates them with SHA-256 hashed passwords. */
public class AuthService {

    private Repository<Person> userRepo = new Repository<>();

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Password cannot be null or blank");
        }
        try {
            StringBuilder hex = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(plainPassword.getBytes(StandardCharsets.UTF_8))) {
                hex.append(String.format("%02x", b)); //format each byte as a two-digit hexadecimal number
            }
            return hex.toString(); //return the resulting hexadecimal string
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    public void registerPerson(Person p) {
        if (p == null) {
            throw new IllegalArgumentException("Person cannot be null");
        }
        if (!this.userRepo.addElement(p.getId(), p)) {
            throw new IllegalArgumentException("A person with ID " + p.getId() + " already exists");
        }
    }

    /**
     * Calls the searchById() method to find the user and then calls the login() method from Person to check if the password hash matches.
     */

    public Person authenticateUser(String id, String plainPassword) {
        Person p = this.searchById(id);
        return p != null && p.login(AuthService.hashPassword(plainPassword)) ? p : null;
    }

    public Person searchById(String id) {
        return this.userRepo.searchById(id);
    }

    public List<Person> obtainAllUsers() {
        return this.userRepo.obtainAll();
    }
}
