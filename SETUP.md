# 100년의 예측

## 팀원용 로컬 데모

JDK 11 이상과 Apache Tomcat 9.0 또는 10.1을 준비합니다. Tomcat 폴더를 저장소 옆에 두거나 TOMCAT_HOME에 설치 경로를 지정합니다.

- Windows에서 **run-demo.cmd**를 더블클릭하면 [데모](http://127.0.0.1:18081/future/)가 열립니다. VS Code에서는 터미널에 `.\run-demo.cmd`를 입력해도 됩니다.
- 공개된 데모 계정은 `admin` / `1234`입니다. 데모에 개인 정보나 실제 비밀번호를 입력하지 마세요. 일반 서버와 Oracle에는 이 계정이 자동 생성되지 않습니다.
- 데모 DB는 PC마다 별도의 `.local/demo.mv.db`에 저장됩니다. 팀원끼리 같은 계정으로 각자 테스트할 수 있고 서로의 데이터는 동기화되지 않습니다. 한 PC에서 여러 역할을 시험하려면 일반 창과 시크릿 창을 나눠 사용합니다.
- 일반 실행은 **run.cmd** 또는 **Ctrl+Shift+B**를 사용합니다. 두 방식 모두 JSP와 Servlet을 처리할 Tomcat을 실행합니다. index.html은 index.jsp로 연결됩니다.

## VS Code에서 실행하기 (Windows)

1. VS Code에서 `run.cmd`가 보이는 프로젝트 폴더를 엽니다.
2. **Ctrl+Shift+B**를 누르거나 터미널에서 `.\run.cmd`를 실행합니다. [홈 화면](http://127.0.0.1:18080/future/)이 자동으로 열립니다. 서버를 실행한 터미널에서 Ctrl+C로 종료합니다.
3. JSP, CSS, JS는 저장한 뒤 브라우저를 새로고침합니다. Java 수정 후에는 서버를 종료하고 다시 실행합니다. 이미 실행 중이면 실행 명령이 기존 페이지를 엽니다.
4. 로컬 첫 가입자가 관리자입니다. **관리자 → 예측 등록**에서 주제를 추가하고 **전체 토론 → 토론 등록**에서 토론을 신청합니다. 관리자가 승인하면 공개됩니다.

Java와 JSP는 UTF-8로 저장합니다.

실행 스크립트는 이 PC에서만 접속할 수 있게 설정하고 Oracle 환경 변수 대신 내장 H2를 사용합니다. 처음 실행할 때 sql 폴더의 스키마와 예시 2개를 불러옵니다. 가입, 투표, 토론 기록은 Git에서 제외한 `.local/site.mv.db`에 유지됩니다. 이전 미리보기 DB와는 별개입니다.

## 선택 사항 · 학교 PC에서 Eclipse로 실행하기

1. 학교 PC의 Tomcat 버전을 확인합니다. 9.0이면 **FutureDebate-Tomcat9.zip**, 10.1이면 **FutureDebate-Tomcat10.1.zip** 하나만 가져옵니다. 두 프로젝트의 Eclipse 이름은 모두 FutureDebate입니다.
2. Eclipse Enterprise Java and Web Developers의 Window → Preferences → Server → Runtime Environments → Add에서 해당 Tomcat 설치 폴더와 JDK 11 이상(권장 17)을 연결합니다. 10.1은 Dynamic Web Module 6.0을 지원하는 Eclipse가 필요합니다.
3. File → Import → General → Existing Projects into Workspace → Select archive file에서 해당 ZIP을 선택합니다. 압축을 미리 풀었다면 Select root directory에서 .project가 있는 FutureDebate 폴더를 선택합니다.
4. 프로젝트 Properties → Targeted Runtimes에서 해당 버전을 확인합니다. 서버 이름이 다르면 기본 런타임을 해제하고 설치한 런타임을 선택합니다. Project → Clean을 실행합니다.
5. 프로젝트를 우클릭하고 Run As → Run on Server를 선택합니다. 기본 주소는 [홈](http://localhost:8080/future/)입니다. 포트와 경로가 다르면 Servers의 Modules → Path를 확인합니다.

**Maven 설치와 의존성 다운로드가 필요 없습니다.** Oracle JDBC와 Gson은 src/main/webapp/WEB-INF/lib에 들어 있습니다. Servlet API는 Tomcat이 제공합니다.

## Git으로 가져올 때

저장소 루트가 Eclipse 프로젝트입니다. 기본 Tomcat 9 설정으로 가져오거나, 10.1 사용 시 Eclipse를 열기 전에 루트에서 PowerShell로 아래 명령을 실행합니다.

```powershell
.\tools\Select-Tomcat.ps1 -Version 10.1
```

9로 복귀할 때는 마지막 인수를 9로 바꿉니다. 실행 정책이 스크립트를 제한하는 PC에서는 해당 버전 ZIP을 그대로 사용합니다. 전환 시 .classpath, Deployment Assembly, Project Facets와 web.xml이 함께 바뀝니다. 개인 PC에서 전환한 설정은 팀과 협의 없이 커밋하지 마세요. 두 Servlet 폴더는 각각 javax와 jakarta를 사용하므로 빌드 경로에는 하나만 있어야 합니다.

## 선택 사항 · Oracle 초기화

- 팀 전용 Oracle 스키마에서 테이블과 시퀀스 생성 권한, 테이블스페이스 용량을 확인합니다. 한글 데이터에는 AL32UTF8을 권장합니다.
- SQL Developer에서 UTF-8로 [01_schema.sql](sql/01_schema.sql)을 열고 F5로 한 번 실행합니다. 테이블 12개와 시퀀스를 생성합니다.
- 초기 예시가 필요하면 [02_seed.sql](sql/02_seed.sql)을 같은 계정에서 한 번 실행합니다. 미국의 패권 경쟁과 노동력 부족에 따른 이민 정책 두 주제에 예측과 토론이 하나씩 생깁니다. 투표, 댓글, 추천, 공식 발언은 모두 비어 있습니다. 본문과 연도는 책의 논지를 바탕으로 구성한 토론용 예시이며 직접 인용이 아닙니다.
- 이미 팀 데이터가 있는 스키마에는 초기화 SQL을 다시 실행하지 마세요. 기존 버전의 데이터는 자동 삭제되지 않습니다. 이전 예시를 정리할 때는 연결된 토론과 댓글의 보존 여부를 먼저 확인하세요.

- 신규 및 기존 Oracle 스키마 모두 기본 테이블이 준비된 뒤 [03_strategy.sql](sql/03_strategy.sql)을 한 번 실행합니다. 안건 계획, 투표, 투표 선택, 파일 버전 테이블을 추가합니다. 기존 테이블을 삭제하지 않습니다. 로컬 H2에는 자동 적용됩니다.
- 데모 전용 tools/demo-only.sql은 Oracle에 실행하지 마세요.

## 서버 환경 변수

Eclipse Servers에서 서버를 더블클릭하고 Open launch configuration → Environment에서 세 항목을 추가합니다. 변경한 뒤에는 서버를 재시작합니다.

| 이름 | 값 |
| --- | --- |
| DB_URL | 예시 `jdbc:oracle:thin:@//localhost:1521/XEPDB1`에서 호스트, 포트, 서비스명을 학교 환경에 맞춥니다. |
| DB_USER | 위 SQL을 실행한 사용자 |
| DB_PASSWORD | 해당 사용자의 비밀번호 |

비밀번호는 소스 코드와 Git에 저장하지 않습니다. 연결 오류가 나면 서버 콘솔에서 계정, 서비스명, SQL 실행 여부와 환경 변수를 확인하세요.

## 팀원이 주제 추가하기

1. 웹에서 회원가입합니다. 아이디는 소문자로 저장됩니다. Oracle을 사용하는 경우 첫 운영자 계정은 SQL Developer에서 아래의 my_login을 가입한 아이디로 바꾸고 조회 결과를 확인한 뒤 지정합니다.

```sql
SELECT id, login_id, nickname FROM members WHERE login_id = 'my_login';
UPDATE members SET is_admin = 1 WHERE login_id = 'my_login' AND pass_hash <> 'disabled';
COMMIT;
```

2. 페이지를 새로고침하고 **관리자 → 예측 등록**에서 제목, 분야, 연도와 설명을 입력합니다. 분야와 연도 필터에 자동으로 반영됩니다. 홈에는 투표가 많은 예측을 최대 3개까지 표시합니다.
3. 회원은 예측 상세 → 토론장 개설 신청 또는 전체 토론 → 토론 등록으로 신청합니다. 운영자가 승인하면 공개되며 개설자가 선택한 팀의 팀장을 맡습니다. 예측 하나에 토론을 여러 개 연결할 수 있습니다.
4. 초기 예시의 작성자 book_club은 로그인할 수 없는 표시 전용 계정입니다. 예시 토론은 양쪽 팀장이 공석입니다. 각 측 첫 지원자가 팀장이 되며 이후 신청은 팀장이 승인합니다. 운영자도 팀장을 지정할 수 있습니다.
5. 팀원이 신청한 안건을 팀장이 승인하면 게시판을 사용합니다. 팀장은 핵심 정리와 보관을 관리합니다. 최종 전략 제출은 찬성 → 반대 → 찬성 → 반대 → 양측 최종 발언 순으로 이루어집니다.

## 코드와 배포

- src/main/java의 controller, service, dao, dto, util에서 요청, 업무 규칙, DB, 결과 전달, 접속 설정을 담당합니다.
- src/tomcat9/java와 src/tomcat10/java에 각 버전의 API Servlet이 있습니다.
- src/main/webapp에는 화면별 JSP, 공통 WEB-INF 조각, CSS, JS, 이미지가 있습니다. JSP가 공통 레이아웃을 만들고 JS가 API에서 받은 데이터를 그립니다.
- 독립 Tomcat에서는 서버 환경 변수를 설정하고 버전에 맞는 future.war를 webapps에 배포할 수 있습니다.
- ZIP과 WAR를 다시 만들려면 JDK의 JAVA_HOME을 설정하고 루트에서 `./tools/Export-WebProject.ps1 -Version 9 -TomcatHome 'C:\Tomcat9'`를 실행합니다. 버전과 설치 경로는 실제 환경에 맞춥니다. 결과는 target/eclipse-버전에 생성됩니다.
- 저장소에는 선택 사항으로 Maven 테스트가 있습니다. `mvn test`와 `mvn test -Ptomcat10`은 H2의 Oracle 호환 모드로 SQL 및 토론 흐름을 확인합니다. H2도 WAR에 포함됩니다. DB_URL이 없으면 사용자 홈의 .future-debate 폴더에 로컬 DB를 만듭니다.

## 전략실 사용 방법

1. 공개 토론에서 상대 팀 발언 상세의 **우리 팀 안건에 인용하기**를 누릅니다. 전략실에서도 상대 발언을 직접 선택할 수 있습니다. 새 안건에 회의 목표를 입력하고 팀장에게 승인을 요청합니다.
2. 열린 안건에서 **새 투표 만들기**를 누릅니다. 팀원별 한 표로 집계되며 마감 전에는 변경할 수 있습니다. 작성자와 팀장이 마감할 수 있습니다.
3. 게시글 등록 시 자료를 첨부하거나 글 상세의 **공유 자료**에서 파일을 추가합니다. 등록 방식에 기존 파일을 선택하면 버전이 올라가고 이전 파일도 내려받을 수 있습니다. 각 버전은 최대 5MB이며 문서·이미지 등 화면에 표시된 형식만 허용합니다.
4. 보관한 안건과 종료된 토론은 읽기 전용입니다. 기존 기록과 첨부 자료는 같은 팀의 승인된 구성원에게만 표시됩니다. 관리자의 게시글 삭제도 소속 팀으로 한정됩니다.

[검증 결과와 범위](NOTION-QA.md)

## 한 PC에서 데모 테스트하기

1. `run-demo.cmd`를 실행하고 터미널 창을 열어 둡니다. 일반 창과 시크릿 창(Ctrl+Shift+N)에서 모두 http://127.0.0.1:18081/future/ 를 엽니다.
2. 일반 창에서 `admin` / `1234`로 로그인합니다. 시크릿 창에서는 일반 회원을 새로 만듭니다. 일반 회원의 비밀번호는 8자 이상입니다.
3. 회원 창에서 **예측 탐험 → 예측 상세 → 토론장 개설 신청**으로 들어가 찬성을 선택하고 신청합니다. 관리자 창에서 새로고침한 뒤 **관리자 → 개설 신청 → 승인**을 누릅니다.
4. 회원 창을 새로고침하면 새 토론이 공개되고 회원이 찬성 팀장으로 표시됩니다. 관리자 창에서 같은 토론의 반대 측 **팀장 지원**을 누릅니다.
5. 찬성 팀장이 전략실에서 1차 발언을 제출합니다. 반대 팀장은 새로고침 후 **발언 상세 보기 → 우리 팀 안건에 인용하기**에서 목표를 입력하고 등록합니다.
6. 안건을 열어 내부 투표를 만들고 선택을 바꿔도 한 표인지 확인합니다. 글 작성 시 자료를 첨부하고 글 상세에서 기존 자료를 선택해 새 버전을 올립니다. 두 파일을 각각 내려받아 비교합니다.
7. 가입 승인까지 확인하려면 다른 브라우저에서 세 번째 회원으로 가입해 기존 팀에 신청합니다. 팀장 승인 전후의 마이페이지와 전략실 접근을 비교합니다.

각 창은 다른 사용자의 작업 후 새로고침해야 최신 결과가 보입니다. 테스트를 마치면 실행 터미널에서 Ctrl+C를 누릅니다.
