-- 선택 사항. 빈 스키마에 한 번만 실행합니다. 책의 두 주제를 토론용으로 요약했습니다.
-- 운영자 표기용 계정은 로그인할 수 없습니다. 양측 모두 첫 지원자가 팀장이 됩니다.
INSERT INTO members(id,login_id,nickname,pass_hash,is_admin) VALUES (1,'book_club','독서 토론 운영진','disabled',0);
INSERT INTO predictions(id,title,category,target_year,body) VALUES (1,'미국과 새로운 강대국의 충돌','국제 질서',2050,'《앞으로 100년》은 미국이 두 대양에 접근할 수 있는 지리적 조건과 해상 교역로를 통제할 수 있는 힘에 주목합니다. 21세기 중반에는 일본과 튀르키예 같은 지역 강국의 부상이 미국 중심의 질서에 도전할 것이라고 내다봅니다.');
INSERT INTO predictions(id,title,category,target_year,body) VALUES (2,'인구 감소가 바꾸는 이민 정책','사회',2030,'《앞으로 100년》은 출산율이 낮아지고 고령화가 진행되면서 여러 나라가 일할 사람을 확보하기 위해 경쟁할 것으로 전망합니다. 노동력이 부족해지면 이민자를 제한하던 국가도 적극적으로 이민자를 유치할 수 있습니다.');
INSERT INTO debates(id,pid,author,title,body,state) VALUES (1,1,1,'미국은 세계 최강국의 지위를 유지할 수 있을까?','해상 교역로와 동맹의 영향력을 신흥 강대국의 성장과 비교해 보세요.','open');
INSERT INTO debates(id,pid,author,title,body,state) VALUES (2,2,1,'노동력 부족은 이민 확대를 이끌까?','자동화와 이민 정책 중 무엇이 인구 감소에 더 큰 영향을 미칠지 토론해 보세요.','open');
COMMIT;
