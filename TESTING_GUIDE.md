# ILMS 테스트 가이드

## 1) Swagger UI 테스트 (권장)

- URL: `http://localhost:8080/swagger-ui.html`
- API 목록/스키마 확인
- `Try it out`으로 요청 실행

## 2) 단위 테스트 실행

```bash
./gradlew test
```

- 전체 유닛 테스트 실행
- 필요 시 서비스/컨트롤러 테스트를 분리해 점검

## 3) CLI(curl) 테스트

```bash
# 카테고리 등록
curl -X POST http://localhost:8080/categories \
  -H "Content-Type: application/json" \
  -d '{"categoryName":"역사","categoryDescription":"역사 도서","regPs":"홍길동"}'

# 도서 검색
curl "http://localhost:8080/books/search?bookTitle=데이터"
```
