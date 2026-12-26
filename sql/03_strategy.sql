-- Run once after 01_schema.sql on Oracle. Existing agendas remain valid.
CREATE TABLE agenda_plans (
 aid NUMBER(10) PRIMARY KEY REFERENCES agendas ON DELETE CASCADE,
 goal VARCHAR2(1200 CHAR), did NUMBER(10), round_no NUMBER(1), side_no NUMBER(1),
 FOREIGN KEY(did,round_no,side_no) REFERENCES speeches ON DELETE CASCADE
);
CREATE TABLE team_polls (
 id NUMBER(10) PRIMARY KEY, aid NUMBER(10) NOT NULL REFERENCES agendas ON DELETE CASCADE,
 author NUMBER(10) NOT NULL REFERENCES members, question VARCHAR2(120 CHAR) NOT NULL,
 closed NUMBER(1) DEFAULT 0 NOT NULL CHECK(closed IN (0,1))
);
CREATE TABLE team_choices (
 poll_id NUMBER(10) REFERENCES team_polls ON DELETE CASCADE,
 member_id NUMBER(10) REFERENCES members, choice NUMBER(1) NOT NULL CHECK(choice IN (1,2)),
 PRIMARY KEY(poll_id,member_id)
);
CREATE TABLE file_versions (
 id NUMBER(10) PRIMARY KEY, post_id NUMBER(10) NOT NULL REFERENCES posts ON DELETE CASCADE,
 document_id NUMBER(10) NOT NULL, revision NUMBER(10) NOT NULL,
 author NUMBER(10) NOT NULL REFERENCES members, filename VARCHAR2(180 CHAR) NOT NULL,
 size_bytes NUMBER(10) NOT NULL, contents BLOB NOT NULL,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
 UNIQUE(document_id,revision)
);
CREATE INDEX team_poll_agenda ON team_polls(aid);
CREATE INDEX file_version_post ON file_versions(post_id);
