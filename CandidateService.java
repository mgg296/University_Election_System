package com.studentunion.service;
import com.studentunion.data.*;
import com.studentunion.model.Person;
import java.util.List;

/** Fields: id, election id, student id, position. Editable only while the election is DRAFT. */
public class CandidateService implements CrudService {
    public List<String[]> list(String q) throws AppException {
        String like = "%" + q + "%";
        return Db.query("SELECT c.id,c.election_id,c.student_id,c.position,u.full_name,e.title FROM candidates c "
                + "JOIN users u ON u.id=c.student_id JOIN elections e ON e.id=c.election_id "
                + "WHERE u.full_name LIKE ? OR c.position LIKE ? OR e.title LIKE ? ORDER BY c.election_id,c.position", like, like, like);
    }
    private void requireDraft(String electionId) throws AppException {
        if (Db.query("SELECT id FROM elections WHERE id=? AND status='DRAFT'", electionId).isEmpty())
            throw new AppException("Candidates can only change while the election is in DRAFT.");
    }
    private void requireDraftCandidate(String id) throws AppException {
        List<String[]> r = Db.query("SELECT election_id FROM candidates WHERE id=?", id);
        if (r.isEmpty()) throw new AppException("Select a candidate first.");
        requireDraft(r.get(0)[0]);
    }
    public void add(String[] v) throws AppException {
        requireDraft(v[1]);
        Db.update("INSERT INTO candidates(election_id,student_id,position) VALUES(?,?,?)",
                v[1], Person.require(v[2], "Student ID"), Person.require(v[3], "Position"));
    }
    public void update(String[] v) throws AppException {
        requireDraftCandidate(v[0]); requireDraft(v[1]);
        Db.update("UPDATE candidates SET election_id=?,student_id=?,position=? WHERE id=?",
                v[1], Person.require(v[2], "Student ID"), Person.require(v[3], "Position"), v[0]);
    }
    public void delete(String id) throws AppException {
        requireDraftCandidate(id);
        Db.update("DELETE FROM candidates WHERE id=?", id);
    }
}
