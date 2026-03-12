# ILMS (Integrated Library Management System) - 도서관 관리 시스템

Spring Boot 기반의 도서관 관리 시스템 REST API 프로젝트입니다.

## 📚 프로젝트 개요

도서와 카테고리를 관리할 수 있는 CRUD REST API 시스템입니다.

## 🛠 기술 스택

- **Java**: 17
- **Spring Boot**: 3.4.2
- **데이터베이스**: H2 (인메모리)
- **ORM**: Spring Data JPA (순수 JPA 메서드 사용)
- **API 문서**: Swagger/OpenAPI 3.0 (springdoc-openapi)
- **빌드 도구**: Gradle
- **테스트**: JUnit 5, Mockito, Spring Test (62개 유닛 테스트)
- **보안**: Spring Security, JWT, BCrypt, GlobalExceptionHandler
- **기타**: Lombok, Validation

## 📋 주요 기능

### 1. 카테고리 관리 (CRUD)
- ✅ **Create**: 카테고리 등록 (카테고리 코드 자동 생성: C + 4자리)
- ✅ **Read**: 전체 카테고리 조회, 사용 중인 카테고리 조회, 특정 카테고리 조회
- ✅ **Update**: 카테고리명 수정
- ✅ **Delete**: 카테고리 삭제 (논리적 삭제 - useYn 변경)

### 2. 도서 관리 (CRUD)
- ✅ **Create**: 도서 등록 (도서 코드 자동 생성: B + 년도 + 7자리)
  - **복수 카테고리 지원**: 하나의 도서를 여러 카테고리에 등록 가능
  - **대용량 지원**: 연간 최대 9,999,999권 등록 가능
- ✅ **Read**: 전체 도서 조회
- ✅ **Search**: 도서명/저자/카테고리별 검색 (부분 일치, 복합 검색 지원)
- ✅ **Update**: 도서 정보 수정 (카테고리 목록, 제목, 저자, 대여상태, 수정자, 수정일)
- ✅ **Delete**: 도서 삭제 (논리적 삭제 - useYn 변경)

### 3. 회원 관리 (CRUD)
- ✅ **Create**: 회원 등록 (아이디 중복 불가)
- ✅ **Read**: 전체 회원 조회, 특정 회원 조회
- ✅ **Update**: 회원 정보 수정 (비밀번호, 이름, 나이, 성별, 거주지, 그룹, 사용여부)
- ✅ **Delete**: 회원 삭제 (논리적 삭제 - useYn 변경)

### 4. 인증 (JWT)
- ✅ **Login**: 아이디/비밀번호 검증 후 토큰 발급
- ✅ **Logout**: 클라이언트에서 토큰 폐기

## 📖 문서 가이드

아래 문서에서 실행, 스키마, 테스트 상세 내용을 확인할 수 있습니다.

- 실행 방법: [RUN_GUIDE.md](RUN_GUIDE.md)
- 데이터베이스 스키마: [DATABASE_SCHEMA.md](DATABASE_SCHEMA.md)
- 테스트 방법: [TESTING_GUIDE.md](TESTING_GUIDE.md)

## 🔐 환경변수 설정 (JWT)

공개 저장소 보안 강화를 위해 JWT secret은 환경변수로 주입하는 것을 권장합니다.

```bash
# macOS / Linux
export ILMS_JWT_SECRET="your-very-strong-jwt-secret-32chars-min"

# Windows PowerShell
$env:ILMS_JWT_SECRET="your-very-strong-jwt-secret-32chars-min"
```

환경변수가 없으면 `application.yml`의 기본값이 사용됩니다.

- JWT SECRET은 임의 문자열이 아니라 **충분히 길고 랜덤한 값**을 사용하세요.
- 권장 길이: **최소 32자 이상** (권장 48~64자)
- 권장 구성: 영문 대소문자 + 숫자 + 특수문자 조합
- `password`, `secret123` 같은 예측 가능한 값은 사용하지 마세요.

테스트 환경에서는 환경변수 대신 고정값을 사용할 수 있지만, 운영/공개 환경에서는 환경변수 주입 방식을 권장합니다.

## 🎯 주요 특징

### 1. 자동 코드 생성
- **카테고리 코드**: C + 4자리 (예: C0001) - 최대 9,999개
- **도서 코드**: B + 년도(4자리) + 일련번호(7자리) (예: B20260000001) - 연간 최대 9,999,999권

### 2. 복수 카테고리 지원
- **N:M 관계**: 하나의 도서가 여러 카테고리에 속할 수 있음
- **복합 PK**: 중간 테이블 book_categories의 PK = (book_code, category_code)
- **예시**: "인공지능1-12" → IT, 과학, 인문학 3개 카테고리에 동시 등록

### 3. 논리적 삭제
- 실제 DB에서 삭제하지 않고 `useYn` 플래그만 변경 (0 → 1)
- 데이터 복구 및 이력 관리 가능

### 4. 유효성 검증
- Jakarta Validation으로 필수값 체크
- 카테고리명 중복 검사
- 사용 가능한 카테고리만 도서 등록 가능
- 수정 시 빈 값 검증

### 5. 자동 시간 관리
- 등록일: 자동 입력 (`@CreationTimestamp`)
- 수정일: 수정 시 자동 입력

### 6. 강력한 검색 기능
- 도서명 부분 검색
- 저자 부분 검색
- 카테고리별 검색
- 복합 조건 검색 지원

### 7. Swagger 통합
- 모든 API 자동 문서화
- 브라우저에서 즉시 테스트 가능
- 요청/응답 예제 제공

## ⚠️ 주의사항

1. **H2 인메모리 DB 사용**: 애플리케이션을 재시작하면 데이터가 초기화됩니다.
2. **도서코드/카테고리코드**: 자동으로 생성되며 수동 입력 불가합니다.
3. **논리적 삭제**: DELETE API는 데이터를 실제로 삭제하지 않고 useYn만 변경합니다.
4. **카테고리 수정**: 카테고리명만 수정 가능합니다.
5. **JWT 인증**: 보호된 API는 `Authorization: Bearer <token>` 헤더가 필요합니다.
6. **Swagger UI**: 개발/테스트용입니다. 운영 환경에서는 비활성화를 권장합니다.

## 🔜 향후 계획

- [ ] 도서 대여/반납 기능
- [ ] 도서 상태 변경 기능
- [ ] 검색 및 필터링 기능
- [ ] 페이징 처리
- [ ] 대여 이력 관리

