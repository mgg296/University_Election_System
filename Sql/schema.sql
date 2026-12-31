CREATE DATABASE IF NOT EXISTS wsu_voting;
USE wsu_voting;
CREATE TABLE users(id VARCHAR(20) PRIMARY KEY, full_name VARCHAR(80) NOT NULL, department VARCHAR(60),
  study_year INT, email VARCHAR(80) UNIQUE, role VARCHAR(10) NOT NULL, password_hash VARCHAR(200) NOT NULL);
CREATE TABLE elections(id INT AUTO_INCREMENT PRIMARY KEY, title VARCHAR(100) NOT NULL UNIQUE,
  status VARCHAR(10) NOT NULL DEFAULT 'DRAFT');
CREATE TABLE candidates(id INT AUTO_INCREMENT PRIMARY KEY, election_id INT NOT NULL, student_id VARCHAR(20) NOT NULL,
  position VARCHAR(60) NOT NULL, UNIQUE(election_id,student_id),
  FOREIGN KEY(election_id) REFERENCES elections(id), FOREIGN KEY(student_id) REFERENCES users(id));
-- who voted (no choice stored)
CREATE TABLE participation(election_id INT, position VARCHAR(60), student_id VARCHAR(20),
  PRIMARY KEY(election_id,position,student_id),
  FOREIGN KEY(election_id) REFERENCES elections(id), FOREIGN KEY(student_id) REFERENCES users(id));
-- the choice (no voter stored)
CREATE TABLE votes(id CHAR(36) PRIMARY KEY, candidate_id INT NOT NULL, FOREIGN KEY(candidate_id) REFERENCES candidates(id));
