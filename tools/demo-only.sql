MERGE INTO members m
USING (VALUES (2, 'admin', '+A73GJCOQJPMFL9HLcudng==:x+yOCvNWXOCScP0oLST04I8UPkuxndeGH7Ap1cxnl9w=')) AS demo(id,login_id,pass_hash)
ON m.id=demo.id OR m.login_id=demo.login_id
WHEN MATCHED AND m.id=demo.id AND m.login_id=demo.login_id AND m.is_admin=1 AND m.pass_hash<>demo.pass_hash
    THEN UPDATE SET pass_hash=demo.pass_hash
WHEN NOT MATCHED THEN INSERT (id,login_id,nickname,pass_hash,is_admin)
    VALUES(demo.id,demo.login_id,'테스트 관리자',demo.pass_hash,1);
