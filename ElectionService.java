package com.studentunion.service;
import com.studentunion.data.*;
import com.studentunion.model.Person;
import java.util.List;

/** Fields: id, title, status. Status only moves DRAFT, OPEN, CLOSED. */
public class ElectionService implements CrudService {
    public List<String[]> list(String q) throws AppException {
        return Db.query("SELECT id,title,status FROM elections WHERE title LIKE ? ORDER BY id DESC", "%" + q + "%");
    }
    public void add(String[] v) throws AppException {
        Db.update("INSERT INTO elections(title) VALUES(?)", Person.require(v[1], "Title"));
        ActivityLog.write("Election created: " + v[1]);
    }
    public void update(String[] v) throws AppException {
        String next = v[2].trim().toUpperCase();
        List<String[]> old = Db.query("SELECT status FROM elections WHERE id=?", v[0]);
        if (old.isEmpty()) throw new AppException("Select an election first.");
        String now = old.get(0)[0];
        if (!(next.equals(now) || now.equals("DRAFT") && next.equals("OPEN") || now.equals("OPEN") && next.equals("CLOSED")))
            throw new AppException("Status can only go DRAFT, then OPEN, then CLOSED.");
        Db.update("UPDATE elections SET title=?,status=? WHERE id=?", Person.require(v[1], "Title"), next, v[0]);
        ActivityLog.write("Election " + v[0] + " is " + next);
    }
    public void delete(String id) throws AppException {
        Db.update("DELETE FROM elections WHERE id=? AND status='DRAFT'", id);
        ActivityLog.write("Election deleted: " + id);
    }
}
