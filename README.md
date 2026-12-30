# Wolaita Sodo University Student Union Voting

Needs JDK 21, MySQL and Maven (NetBeans: File > Open Project, it includes Maven).

1. Start MySQL and run `sql/schema.sql` once (Workbench or `mysql -u root -p < sql/schema.sql`).
2. Put your MySQL user and password in `db.properties`.
3. Run `mvn clean javafx:run` from this folder (internet needed the first time).

First login: ADMIN00 / admin123.
Flow: add students, create an election (DRAFT), add candidates, set it OPEN, students vote, set it CLOSED.

## Guideline map
- Models and inheritance: `model/` (Person, Student, Admin); polymorphism: `isAdmin()`
- Abstraction: abstract `Person`, interface `CrudService` (three implementations)
- JDBC storage: `data/Db`; file handling: `data/ActivityLog`
- Business rules: `service/`; JavaFX screens: `ui/`
