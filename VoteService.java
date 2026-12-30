package com.studentunion.service;
import com.studentunion.data.*;
import java.util.*;

public class VoteService {
    /** Candidates in open elections for positions this student has not voted on. */
    public List<String[]> ballot(String studentId) throws AppException {
        return Db.query("SELECT c.id,e.title,c.position,u.full_name,u.department FROM candidates c "
                + "JOIN elections e ON e.id=c.election_id AND e.status='OPEN' JOIN users u ON u.id=c.student_id "
                + "WHERE NOT EXISTS(SELECT 1 FROM participation p WHERE p.election_id=c.election_id "
                + "AND p.position=c.position AND p.student_id=?) ORDER BY e.title,c.position,u.full_name", studentId);
    }
    public void vote(String studentId, String candidateId) throws AppException {
        List<String[]> r = Db.query("SELECT c.election_id,c.position FROM candidates c JOIN elections e "
                + "ON e.id=c.election_id WHERE c.id=? AND e.status='OPEN'", candidateId);
        if (r.isEmpty()) throw new AppException("This election is not open.");
        Db.transaction("INSERT INTO participation VALUES(?,?,?)", new Object[]{r.get(0)[0], r.get(0)[1], studentId},
                "INSERT INTO votes VALUES(?,?)", new Object[]{UUID.randomUUID().toString(), candidateId});
        ActivityLog.write(studentId + " voted");
    }
    public List<String[]> results(boolean admin) throws AppException {
        return Db.query("SELECT e.title,c.position,u.full_name,COUNT(v.id) FROM candidates c "
                + "JOIN elections e ON e.id=c.election_id JOIN users u ON u.id=c.student_id "
                + "LEFT JOIN votes v ON v.candidate_id=c.id " + (admin ? "" : "WHERE e.status='CLOSED' ")
                + "GROUP BY c.id,e.title,c.position,u.full_name ORDER BY e.title,c.position,COUNT(v.id) DESC");
    }
    public String[] stats() throws AppException {
        return Db.query("SELECT (SELECT COUNT(*) FROM users WHERE role='STUDENT'),(SELECT COUNT(*) FROM elections),"
                + "(SELECT COUNT(*) FROM candidates),(SELECT COUNT(*) FROM votes)").get(0);
    }
}
