MERGE INTO members m
USING (VALUES (2, 'admin', '+A73GJCOQJPMFL9HLcudng==:x+yOCvNWXOCScP0oLST04I8UPkuxndeGH7Ap1cxnl9w=')) AS seed(id,login_id,pass_hash)
ON m.id=seed.id OR m.login_id=seed.login_id
WHEN NOT MATCHED THEN INSERT (id,login_id,nickname,pass_hash,is_admin)
    VALUES(seed.id,seed.login_id,'관리자',seed.pass_hash,1);
