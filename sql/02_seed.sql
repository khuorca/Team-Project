-- 기존 화면에서 가져온 시연용 주제. 운영 전 팀의 독서 자료로 교체.
-- 아래 계정은 예시 글의 작성자이며 로그인할 수 없음.
INSERT INTO members VALUES (1,'editor_pro','미래연구회','disabled',0);
INSERT INTO members VALUES (2,'editor_con','독서모임','disabled',0);
INSERT INTO predictions(id,title,category,target_year,body) VALUES (1,'미국과 새로운 강대국의 충돌','국제 질서',2050,'미국의 패권이 흔들리고 새로운 강대국이 세계 질서를 주도할 수 있습니다. 경제 규모와 해상 교역로, 주변국과의 동맹이 어떻게 달라질지 생각해 보세요.');
INSERT INTO predictions(id,title,category,target_year,body) VALUES (2,'AI가 인간의 일자리를 대체할까?','기술',2035,'인공지능의 발전으로 반복적인 업무가 줄고 새로운 직업이 등장할 수 있습니다. 직업 전체를 대체하는 일과 일부 업무를 자동화하는 일은 어떻게 다를까요?');
INSERT INTO predictions(id,title,category,target_year,body) VALUES (3,'기후 변화로 인한 대규모 식량 위기가 올까?','환경',2045,'기온 상승과 강수량 변화는 작물별 재배 지역을 바꿉니다. 농업 기술과 국제 교역으로 지역별 생산량 격차를 줄일 수 있을까요?');
INSERT INTO predictions(id,title,category,target_year,body) VALUES (4,'인류가 화성에 정착할까?','우주',2080,'장거리 우주 수송과 생명 유지 기술이 발전한다면 지구 밖에 거주지를 건설할 수 있을까요? 식량과 에너지를 현지에서 조달할 방법을 생각해 보세요.');
INSERT INTO predictions(id,title,category,target_year,body) VALUES (5,'인구 구조가 바꾸는 국가 경쟁력','사회',2028,'저출산과 고령화가 노동시장과 국가 재정에 미칠 영향을 이민 정책과 생산성의 관점에서 살펴봅니다.');
INSERT INTO debates(id,pid,author,title,body,state) VALUES (1,1,1,'미래의 세계대전은 불가피하게 발생할 것인가?','국가 간 패권 경쟁이 국제 협력으로 완화될 수 있는지 토론합니다.','open');
INSERT INTO debates(id,pid,author,title,body,state) VALUES (2,1,1,'미국은 앞으로도 세계 최강국의 지위를 유지할 수 있는가?','미국의 영향력과 신흥 강대국의 성장을 중심으로 논의합니다.','open');
INSERT INTO debates(id,pid,author,title,body,state) VALUES (3,5,1,'인구 구조의 변화는 국가의 미래를 결정하는 핵심 요인인가?','저출산과 고령화가 국가 경쟁력에 미치는 영향을 살펴봅니다.','open');
INSERT INTO debates(id,pid,author,title,body,state) VALUES (4,2,1,'AI의 발전은 인간에게 이로운가?','기술 발전이 일과 삶에 가져오는 변화를 이야기합니다.','open');
INSERT INTO teams SELECT id,1,1,'leader' FROM debates WHERE id BETWEEN 1 AND 4;
INSERT INTO teams VALUES(4,2,2,'leader');
INSERT INTO speeches(did,round_no,side_no,author,body) VALUES(4,1,1,1,'AI는 반복 업무를 자동화해 사람이 창의적인 문제에 집중할 시간을 늘려 줍니다.');
INSERT INTO speeches(did,round_no,side_no,author,body) VALUES(4,2,2,2,'자동화의 이익이 일부에 집중되면 직업을 잃은 사람은 전환 비용을 홀로 부담하게 됩니다.');
INSERT INTO speeches(did,round_no,side_no,author,body) VALUES(4,3,1,1,'자동화로 얻은 이익을 재교육에 투자하면 더 많은 사람이 기술 발전의 혜택을 누릴 수 있습니다.');
INSERT INTO remarks(id,did,author,body) VALUES(1,4,2,'재교육 기회를 어떻게 배분하면 좋을까요?');
INSERT INTO prediction_votes VALUES(1,1,1);
INSERT INTO prediction_votes VALUES(1,2,2);
INSERT INTO prediction_votes VALUES(2,1,1);
INSERT INTO debate_votes VALUES(4,1,1);
INSERT INTO debate_votes VALUES(4,2,2);
INSERT INTO likes_debate VALUES(4,1);
COMMIT;
