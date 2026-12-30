package com.studentunion.service;
import com.studentunion.data.*;
import com.studentunion.model.Student;
import java.util.List;

/** Fields: id, name, department, year, email, password */
public class StudentService implements CrudService {
    public List<String[]> list(String q) throws AppException {
        String like = "%" + q + "%";
        return Db.query("SELECT id,full_name,department,study_year,email FROM users WHERE role='STUDENT' "
                + "AND (id LIKE ? OR full_name LIKE ? OR department LIKE ?) ORDER BY id", like, like, like);
    }
    private Student read(String[] v) { return new Student(v[0], v[1], v[2], v[3], v[4]); }
    public void add(String[] v) throws AppException {
        Student s = read(v);
        if (v[5].length() < 6) throw new AppException("Password needs at least 6 characters.");
        Db.update("INSERT INTO users VALUES(?,?,?,?,?,'STUDENT',?)", s.getId(), s.getFullName(),
                s.getDepartment(), s.getYear(), s.getEmail(), AuthService.hash(v[5]));
        ActivityLog.write("Student added: " + s.getId());
    }
    public void update(String[] v) throws AppException {
        Student s = read(v);
        if (!v[5].isEmpty() && v[5].length() < 6) throw new AppException("Password needs at least 6 characters.");
        Db.update("UPDATE users SET full_name=?,department=?,study_year=?,email=?,password_hash=COALESCE(?,password_hash) "
                + "WHERE id=? AND role='STUDENT'", s.getFullName(), s.getDepartment(), s.getYear(), s.getEmail(),
                v[5].isEmpty() ? null : AuthService.hash(v[5]), s.getId());
        ActivityLog.write("Student updated: " + s.getId());
    }
    public void delete(String id) throws AppException {
        Db.update("DELETE FROM users WHERE id=? AND role='STUDENT'", id);
        ActivityLog.write("Student deleted: " + id);
    }
}
