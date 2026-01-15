import com.smarthabit.main.model.*;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String userId;
    private String name;
    private String email;
    private int age;
    private List<String> preferences;
    private List<Achievement> achievements;

    // constructor
    public User(String name, String email, int age) {
        validateEmail(email);
        validateAge(age);

        this.userId = generateUserId();
        this.name = name;
        this.email = email;
        this.age = age;
        this.preferences = new ArrayList<>();
        this.achievements = new ArrayList<>();
    }

    private void validateEmail(String email) {
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Email tidak valid!");
        }
    }

    private void validateAge(int age) {
        if (age < 10 || age > 100) {
            throw new IllegalArgumentException("Umur harus antara 10-100 tahun");
        }
    }

    // getter n setter

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        validateEmail(email);
        this.email = email;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        validateAge(age);
        this.age = age;
    }

    public List<String> getPreferences() {
        return new ArrayList<>(preferences);
    }

    public void addPreference(String preference) {
        if (!preferences.contains(preference)) {
            preferences.add(preference);
        }
    }

    public void addAchievement(Achievement achievement) {
        achievement.add(achievement);
    }

    private String generateUserId() {
        return "USER_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
    }

    @Override
    public String toString() {
        return "User: " + name + " (" + email + ")";
    }
}
