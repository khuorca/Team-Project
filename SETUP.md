# 100년의 예측 실행 안내

JDK 11 이상(권장 17), Oracle 사용자 스키마, Tomcat 9 또는 10.1을 사용합니다.
Eclipse 없이 WAR를 배포할 수도 있습니다. HTML 파일을 더블클릭하면 JSP와 API가 실행되지 않습니다.

## 1. Oracle 준비

1. SQL Developer에서 팀 전용 빈 스키마로 접속합니다. 테이블과 시퀀스를 만들 권한 및 테이블스페이스 할당량이 필요합니다. 한글은 AL32UTF8을 권장합니다.
2. UTF-8로 [01_schema.sql](sql/01_schema.sql)을 열고 스크립트 실행(F5)을 한 번 누릅니다. 테이블 12개와 시퀀스 1개를 만듭니다.
3. 예시 콘텐츠가 필요하면 같은 계정으로 [02_seed.sql](sql/02_seed.sql)을 한 번 실행합니다. 예측 5건, 토론 4건, 발언과 댓글이 들어갑니다. 기존 디자인에서 가져온 시연용 주제이므로 제출 전 책과 대조하세요. 실제 책의 서문은 제공되지 않았습니다.
4. 같은 DB를 쓰는 팀원은 2~3단계를 반복하지 않습니다. 두 스크립트에는 기존 테이블을 삭제하는 명령이 없습니다.

## 2. Eclipse와 Tomcat

Eclipse Enterprise Java and Web Developers 환경에서 진행합니다.

1. File → Import → Maven → Existing Maven Projects에서 저장소 루트의 pom.xml을 선택합니다. 최초 Maven 의존성 다운로드에는 인터넷이 필요합니다.
2. Tomcat 9는 기본 프로필을 유지합니다. 10.1은 프로젝트의 Maven → Select Maven Profiles에서 `tomcat10`을 활성화합니다. Maven → Update Project를 실행하고 선택한 버전의 소스 폴더 하나만 빌드 경로에 있는지 확인합니다.
3. Servers 뷰에서 맞는 Tomcat 런타임과 JDK를 지정합니다. 서버 설정에서 Open launch configuration → Environment에 아래 세 변수를 추가합니다. 실행 구성은 개인 PC에만 저장합니다.

| 환경 변수 | 입력할 값 |
| --- | --- |
| DB_URL | 예시 `jdbc:oracle:thin:@//localhost:1521/XEPDB1` (실제 호스트, 포트, 서비스명으로 변경) |
| DB_USER | SQL을 실행한 스키마의 사용자 이름 |
| DB_PASSWORD | 해당 사용자의 비밀번호 |

4. 프로젝트를 서버에 추가한 뒤 Run on Server를 실행합니다. 기본 예시 주소는 `http://localhost:8080/future/`입니다. 서버 포트와 Modules의 Path가 다르면 그 값에 맞춥니다. Oracle JDBC 드라이버는 Maven이 WAR에 포함합니다.
5. Eclipse에서 모듈이 인식되지 않으면 아래 WAR 배포 방법을 이용합니다.

## 3. WAR로 실행하기

빌드된 WAR를 받았다면 명령을 건너뜁니다. 직접 빌드할 때는 저장소 루트에서 버전에 맞는 한 줄을 실행합니다.

| 서버 | 명령 | 결과 |
| --- | --- | --- |
| Tomcat 9 (javax) | `mvn clean package` | `target/tomcat9/future-tomcat9.war` |
| Tomcat 10.1 (jakarta) | `mvn clean package -Ptomcat10` | `target/tomcat10/future-tomcat10.war` |

독립 Tomcat을 중지한 상태에서 해당 버전의 WAR 한 개를 `webapps/future.war`로 복사합니다. 기존 배포가 있다면 먼저 백업합니다. Tomcat 프로세스에 2절의 DB 환경 변수 세 개를 설정하고 시작합니다. 기본 포트라면 `http://localhost:8080/future/`를 엽니다. Eclipse 관리 서버와 독립 서버가 같은 포트를 동시에 쓰지 않도록 합니다.

## 4. 첫 관리자와 시연

1. 웹에서 회원가입합니다. 아이디는 소문자로 저장됩니다.
2. SQL Developer에서 아래 예시의 `my_login`을 실제로 가입한 사람의 아이디로 바꿉니다. 조회 결과를 확인하고 해당 계정 하나만 변경합니다.

```sql
SELECT id, login_id, nickname FROM members WHERE login_id = 'my_login';
UPDATE members SET is_admin = 1 WHERE login_id = 'my_login' AND pass_hash <> 'disabled';
COMMIT;
```

3. 새로고침하면 관리자 메뉴가 표시됩니다. 고정 관리자 비밀번호는 없습니다.
4. 토론 개설자는 예측 상세에서 개설을 신청합니다. 관리자가 승인하면 지정한 찬반 측 팀장이 됩니다. 반대편 첫 지원자는 상대 팀장입니다. 나머지 신청은 각 팀장이 승인합니다. 예시 글 작성 계정은 로그인할 수 없으므로 기존 예시 토론을 진행할 때는 관리자 → 토론과 게시글 관리에서 실제 회원을 팀장으로 지정하세요.
5. 팀원은 안건을 신청하고 팀장이 승인합니다. 안건에서 자료를 글과 링크로 공유하고 답글을 작성합니다. 팀장은 핵심 글을 선정하고 끝난 안건을 보관합니다.
6. 팀장만 최종 전략을 공개 발언으로 제출합니다. 1~4차는 찬성 → 반대 → 찬성 → 반대 순서이고 5차는 양측이 한 번씩 제출하면 종료됩니다. 일반 댓글은 순서와 무관합니다. 다른 사용자의 변경은 화면 이동이나 새로고침 때 반영됩니다.

## 5. 구조와 검증

- `src/main/webapp/index.jsp`가 공통 HTML과 세션 토큰을 제공합니다. 화면 전환은 JS가 URL의 # 뒤 경로로 처리합니다.
- `src/tomcat9`, `src/tomcat10`의 API Servlet이 요청과 세션을 처리합니다. `src/main/java/team`의 Actions가 권한과 상태를 검사하고 Store가 JDBC로 조회 및 저장합니다.
- `mvn test`는 H2 Oracle 호환 모드에서 SQL 초기화와 주요 토론 흐름을 검사합니다. H2는 WAR에 포함되지 않습니다. 학교 Oracle에서는 로그인, 투표 변경, 신청과 승인, 댓글 저장을 다시 확인하세요.
- 연결 오류가 나면 Tomcat 콘솔에서 DB 환경 변수 누락, 서비스명, 계정, 스키마 실행 여부를 확인하세요. 비밀번호와 DB 접속 설정을 Git에 올리지 마세요.
- 수업용 규모를 기준으로 각 화면에 필요한 공개 데이터와 본인에게 허용된 팀 데이터를 한 번에 읽습니다. 대규모 운영에는 페이지별 조회와 커넥션 풀 도입이 필요합니다.
