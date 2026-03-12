# ILMS 실행 가이드

## 1) 프로젝트 빌드

```bash
cd .../ilms
./gradlew clean build
```

## 2) 애플리케이션 실행

```bash
./gradlew bootRun
```

## 3) 접속 확인

- API 서버: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- API Docs(JSON): `http://localhost:8080/api-docs`
- H2 Console: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:ilmsdb`
  - Username: `sa`
  - Password: (blank)
