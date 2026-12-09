# Spring Boot 할 일 목록 만들기 (책 예제 완성 코드)

맨손코딩의 전자책 「Spring Boot 할 일 목록 만들기」에서 만드는 최종 완성 프로젝트입니다.
1부에서는 할 일 목록, 등록, 상세, 수정, 삭제, 검색, 태그, 우선순위, 마감일, 정렬, REST API를 만듭니다.
2부에서는 상태 3단계, 하위 작업, 반복 할 일, 필터와 조건 조합을 더합니다.

## 준비물

- JDK 25
- MySQL 9.7
- Gradle은 저장소의 래퍼(`gradlew`, `gradlew.bat`)를 씁니다. 따로 설치하지 않아도 됩니다.

## 실행 방법

1. MySQL에 접속해 `sql/schema.sql`을 실행합니다. 이 파일은 `todo_db` 데이터베이스와 `todo_user` 계정을 만듭니다. 계정 생성 권한이 있는 계정(예: root)으로 실행해 주세요.
2. `sql/sample_data.sql`을 실행해 샘플 할 일을 넣습니다.
3. 프로젝트 폴더에서 실행합니다.
   - Windows: `gradlew.bat bootRun`
   - macOS, Linux: `./gradlew bootRun`
4. 브라우저에서 `http://localhost:8080`을 엽니다.

설정 값(주소, 계정, 비밀번호)은 `src/main/resources/application.properties`에 있습니다. 이 값은 로컬 실습용입니다. 실제 서비스에서는 쓰지 마세요.

## 구조

- `src/main/java/com/example/todo/domain`: 할 일, 상태, 우선순위, 반복, 태그
- `src/main/java/com/example/todo/repository`: 데이터 접근과 검색 조건
- `src/main/java/com/example/todo/controller`: 화면 컨트롤러, REST 컨트롤러, 예외 처리
- `src/main/resources/templates`: 화면 템플릿
- `sql`: 테이블과 샘플 데이터

## 정오표

책의 오류를 찾으셨다면 [errata.md](errata.md)를 확인해 주세요.
