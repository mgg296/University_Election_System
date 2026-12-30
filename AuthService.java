package com.studentunion.service;
import com.studentunion.data.*;
import com.studentunion.model.*;
import java.security.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AuthService {
    static String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + derive(password, salt);
    }
    private static String derive(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120_000, 256);
            return Base64.getEncoder().encodeToString(
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded());
        } catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
    }
    public void ensureAdmin() throws AppException {
        if (Db.query("SELECT id FROM users WHERE role='ADMIN'").isEmpty())
            Db.update("INSERT INTO users(id,full_name,role,password_hash) VALUES('ADMIN00','Administrator','ADMIN',?)", hash("admin123"));
    }
    public Person login(String id, String password) throws AppException {
        List<String[]> rows = Db.query("SELECT id,full_name,role,password_hash FROM users WHERE id=?", id.trim());
        if (!rows.isEmpty()) {
            String[] u = rows.get(0), stored = u[3].split(":");
            if (derive(password, Base64.getDecoder().decode(stored[0])).equals(stored[1])) {
                ActivityLog.write(u[0] + " logged in");
                return u[2].equals("ADMIN") ? new Admin(u[0], u[1]) : new Student(u[0], u[1]);
            }
        }
        throw new AppException("Wrong ID or password.");
    }
    public void changePassword(String id, String current, String next, String confirm) throws AppException {
        login(id, current); // throws if the current password is wrong
        if (next.length() < 6) throw new AppException("New password needs at least 6 characters.");
        if (!next.equals(confirm)) throw new AppException("The new passwords do not match.");
        Db.update("UPDATE users SET password_hash=? WHERE id=?", hash(next), id.trim());
        ActivityLog.write(id + " changed password");
    }
}
