# ILMS 데이터베이스 스키마

## categories

| Column | Type | Description |
|---|---|---|
| category_code | VARCHAR(5) PK | 카테고리 코드 (`C` + 4 digits) |
| category_name | VARCHAR(100) | 카테고리명 (required, unique) |
| category_description | VARCHAR(500) | 카테고리 설명 |
| use_yn | INTEGER | 사용여부 (0: 사용, 1: 미사용) |
| reg_dt | TIMESTAMP | 등록일 |
| reg_ps | VARCHAR(100) | 등록자 |

## books

| Column | Type | Description |
|---|---|---|
| book_code | VARCHAR(12) PK | 도서 코드 (`B` + year + sequence) |
| book_title | VARCHAR(1000) | 도서 제목 (required) |
| book_author | VARCHAR(100) | 저자 (required) |
| book_status | INTEGER | 도서 상태 |
| use_yn | INTEGER | 사용여부 (0: Y, 1: N) |
| book_reg_dt | TIMESTAMP | 등록일 |
| book_reg_ps | VARCHAR(100) | 등록자 |
| book_suspended_dt | TIMESTAMP | 중단일 |
| book_suspended_rs | INTEGER | 중단 사유 |
| book_rental_start_dt | TIMESTAMP | 대여일 |
| book_rental_end_dt | TIMESTAMP | 반납일 |
| book_upd_dt | TIMESTAMP | 수정일 |
| book_upd_ps | VARCHAR(100) | 수정자 |

## members

| Column | Type | Description |
|---|---|---|
| member_id | VARCHAR(50) PK | 회원 아이디 |
| member_password | VARCHAR(255) | 비밀번호 |
| member_name | VARCHAR(100) | 이름 |
| member_age | INTEGER | 나이 |
| member_gender | VARCHAR(10) | 성별 |
| member_address | VARCHAR(200) | 주소 |
| member_group | VARCHAR(20) | 권한 그룹 (`ADMIN`/`USER`) |
| use_yn | INTEGER | 사용여부 (0: Y, 1: N) |
| reg_dt | TIMESTAMP | 등록일 |
| upd_dt | TIMESTAMP | 수정일 |

## book_categories

| Column | Type | Description |
|---|---|---|
| book_code | VARCHAR(12) PK, FK | 도서 코드 |
| category_code | VARCHAR(5) PK, FK | 카테고리 코드 |
| reg_dt | TIMESTAMP | 등록일 |

- 복합 PK: `(book_code, category_code)`
- 관계: 도서와 카테고리 N:M 매핑
