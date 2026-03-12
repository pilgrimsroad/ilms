package com.dpjts.ilms.service;

import com.dpjts.ilms.dto.BookRequestDto;
import com.dpjts.ilms.dto.BookResponseDto;
import com.dpjts.ilms.entity.Book;
import com.dpjts.ilms.entity.Category;
import com.dpjts.ilms.repository.BookRepository;
import com.dpjts.ilms.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookService {
    
    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    
    @Transactional
    public BookResponseDto createBook(BookRequestDto requestDto) {
        // 카테고리 코드 중복 제거
        List<String> uniqueCategoryCodes = requestDto.getCategoryCodes().stream()
                .distinct()
                .collect(Collectors.toList());
        
        // 카테고리들 조회 및 검증
        Set<Category> categories = new HashSet<>();
        for (String categoryCode : uniqueCategoryCodes) {
            Category category = categoryRepository.findById(categoryCode)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "카테고리를 찾을 수 없습니다: " + categoryCode));
            
            // 카테고리 사용 가능 여부 확인
            if (category.getUseYn() != 0) {
                throw new IllegalArgumentException(
                        "사용할 수 없는 카테고리입니다: " + category.getCategoryName());
            }
            
            categories.add(category);
        }
        
        // 도서 코드 생성: B + 년도(4자리) + 일련번호(5자리)
        String bookCode = generateBookCode();
        
        Book book = Book.builder()
                .bookCode(bookCode)
                .bookTitle(requestDto.getBookTitle())
                .bookAuthor(requestDto.getBookAuthor())
                .bookStatus(0) // 기본값: 등록
                .useYn(0) // 기본값: 사용(Y)
                .bookRegPs(requestDto.getBookRegPs())
                .build();
        
        // 카테고리 추가
        for (Category category : categories) {
            book.addCategory(category);
        }
        
        Book savedBook = bookRepository.save(book);
        return BookResponseDto.fromEntity(savedBook);
    }
    
    @Transactional
    public BookResponseDto updateBook(String bookCode, List<String> categoryCodes, String bookTitle, 
                                     String bookAuthor, Integer bookStatus, Integer useYn, String bookUpdPs) {
        Book book = bookRepository.findById(bookCode)
                .orElseThrow(() -> new IllegalArgumentException("도서를 찾을 수 없습니다: " + bookCode));
        
        // 수정할 내용이 하나도 없는지 체크
        boolean hasUpdate = false;
        
        // 카테고리 변경
        if (categoryCodes != null) {
            if (categoryCodes.isEmpty()) {
                throw new IllegalArgumentException("카테고리 목록(categoryCodes)이 비어있습니다. 최소 1개 이상 선택해주세요");
            }
            
            hasUpdate = true;
            
            // 중복 제거
            List<String> uniqueCategoryCodes = categoryCodes.stream()
                    .distinct()
                    .collect(Collectors.toList());
            
            // 카테고리들 조회 및 검증
            Set<Category> newCategories = new HashSet<>();
            for (String categoryCode : uniqueCategoryCodes) {
                Category category = categoryRepository.findById(categoryCode)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "카테고리를 찾을 수 없습니다: " + categoryCode));
                
                if (category.getUseYn() != 0) {
                    throw new IllegalArgumentException(
                            "사용할 수 없는 카테고리입니다: " + category.getCategoryName());
                }
                
                newCategories.add(category);
            }
            
            // 기존 카테고리 모두 제거 후 새로 추가
            book.clearCategories();
            for (Category category : newCategories) {
                book.addCategory(category);
            }
        }
        
        // 제목 업데이트
        if (bookTitle != null) {
            if (bookTitle.trim().isEmpty()) {
                throw new IllegalArgumentException("도서 제목(bookTitle)은 빈 값일 수 없습니다");
            }
            hasUpdate = true;
            book.setBookTitle(bookTitle.trim());
        }
        
        // 지은이 업데이트
        if (bookAuthor != null) {
            if (bookAuthor.trim().isEmpty()) {
                throw new IllegalArgumentException("지은이(bookAuthor)는 빈 값일 수 없습니다");
            }
            hasUpdate = true;
            book.setBookAuthor(bookAuthor.trim());
        }
        
        // 대여상태 업데이트
        if (bookStatus != null) {
            if (bookStatus < 0 || (bookStatus > 3 && bookStatus != 99)) {
                throw new IllegalArgumentException("대여상태(bookStatus)는 0, 1, 2, 3, 99 중 하나여야 합니다");
            }
            hasUpdate = true;
            book.setBookStatus(bookStatus);
        }

        // 사용여부 업데이트
        if (useYn != null) {
            if (useYn != 0 && useYn != 1) {
                throw new IllegalArgumentException("사용여부(useYn)는 0, 1 중 하나여야 합니다");
            }
            hasUpdate = true;
            book.setUseYn(useYn);
            // 사용여부가 사용인 경우, 중단 사유, 중단 일시 정보 초기화
            if (useYn == 0) {
                book.setBookSuspendedDt(null);
                book.setBookSuspendedRs(null);
            }
        }
        
        // 업데이트 항목이 없으면 에러
        if (!hasUpdate) {
            throw new IllegalArgumentException("수정할 항목이 없습니다. 카테고리(categoryCodes), 제목(bookTitle), 지은이(bookAuthor), 대여상태(bookStatus), 사용여부(useYn) 중 하나 이상을 입력해주세요");
        }
        
        // 수정자와 수정일 설정
        book.setBookUpdPs(bookUpdPs.trim());
        book.setBookUpdDt(LocalDateTime.now());
        
        Book updatedBook = bookRepository.save(book);
        return BookResponseDto.fromEntity(updatedBook);
    }
    
    @Transactional
    public void deleteBook(String bookCode, Integer bookSuspendedRs, String bookUpdPs) {
        Book book = bookRepository.findById(bookCode)
                .orElseThrow(() -> new IllegalArgumentException("도서를 찾을 수 없습니다: " + bookCode));
        
        // 논리적 삭제: useYn을 1(N)로 변경
        book.setUseYn(1);
        // 대여중단 상태로 변경: bookStatus를 3(중단)으로 변경
        book.setBookStatus(3);
        // 대여중단 사유 입력: 1(훼손), 2(분실), 99(기타)
        book.setBookSuspendedRs(bookSuspendedRs);
        // 대여중단 시간 입력
        book.setBookSuspendedDt(LocalDateTime.now());
        // 수정자와 수정일 설정
        book.setBookUpdPs(bookUpdPs.trim());
        book.setBookUpdDt(LocalDateTime.now());
        bookRepository.save(book);
    }
    
    @Transactional(readOnly = true)
    public List<BookResponseDto> getAllBooks() {
        return bookRepository.findAllBy().stream()
                .map(BookResponseDto::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<BookResponseDto> searchBooksByTitle(String bookTitle) {
        return bookRepository.findByBookTitleContaining(bookTitle).stream()
                .map(BookResponseDto::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<BookResponseDto> searchBooksByAuthor(String bookAuthor) {
        return bookRepository.findByBookAuthorContaining(bookAuthor).stream()
                .map(BookResponseDto::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<BookResponseDto> searchBooksByCategory(String categoryName) {
        return bookRepository.findByBookCategoriesCategoryCategoryNameContaining(categoryName).stream()
                .map(BookResponseDto::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<BookResponseDto> searchBooks(String categoryName, String bookTitle, String bookAuthor) {
        // 모든 조건이 null이면 전체 조회
        if ((categoryName == null || categoryName.isEmpty()) && 
            (bookTitle == null || bookTitle.isEmpty()) && 
            (bookAuthor == null || bookAuthor.isEmpty())) {
            return getAllBooks();
        }
        
        // 카테고리명 + 도서명
        if (categoryName != null && !categoryName.isEmpty() && 
            bookTitle != null && !bookTitle.isEmpty() && 
            (bookAuthor == null || bookAuthor.isEmpty())) {
            return bookRepository.findByBookCategoriesCategoryCategoryNameContainingAndBookTitleContaining(
                    categoryName, bookTitle).stream()
                    .map(BookResponseDto::fromEntity)
                    .collect(Collectors.toList());
        }
        
        // 도서명 + 지은이
        if ((categoryName == null || categoryName.isEmpty()) && 
            bookTitle != null && !bookTitle.isEmpty() && 
            bookAuthor != null && !bookAuthor.isEmpty()) {
            return bookRepository.findByBookTitleContainingAndBookAuthorContaining(bookTitle, bookAuthor).stream()
                    .map(BookResponseDto::fromEntity)
                    .collect(Collectors.toList());
        }
        
        // 단일 조건 검색
        if (categoryName != null && !categoryName.isEmpty()) {
            return searchBooksByCategory(categoryName);
        }
        if (bookTitle != null && !bookTitle.isEmpty()) {
            return searchBooksByTitle(bookTitle);
        }
        if (bookAuthor != null && !bookAuthor.isEmpty()) {
            return searchBooksByAuthor(bookAuthor);
        }
        
        // 복합 검색 (모든 조건)
        List<BookResponseDto> results = getAllBooks();
        
        if (categoryName != null && !categoryName.isEmpty()) {
            String lowerCategory = categoryName.toLowerCase();
            results = results.stream()
                    .filter(book -> book.getCategories().stream()
                            .anyMatch(cat -> cat.getCategoryName().toLowerCase().contains(lowerCategory)))
                    .collect(Collectors.toList());
        }
        
        if (bookTitle != null && !bookTitle.isEmpty()) {
            String lowerTitle = bookTitle.toLowerCase();
            results = results.stream()
                    .filter(book -> book.getBookTitle().toLowerCase().contains(lowerTitle))
                    .collect(Collectors.toList());
        }
        
        if (bookAuthor != null && !bookAuthor.isEmpty()) {
            String lowerAuthor = bookAuthor.toLowerCase();
            results = results.stream()
                    .filter(book -> book.getBookAuthor().toLowerCase().contains(lowerAuthor))
                    .collect(Collectors.toList());
        }
        
        return results;
    }
    
    /**
     * 도서 코드 생성
     * 형식: B + 년도(4자리) + 일련번호(7자리)
     * 예: B20260000001 (연간 1,000만 권 지원)
     */
    private String generateBookCode() {
        LocalDateTime now = LocalDateTime.now();
        String year = String.valueOf(now.getYear());
        String prefix = "B" + year;
        
        // 해당 년도의 도서들 조회
        List<Book> allBooks = bookRepository.findAll();
        
        // 년도별 필터링 및 최대 일련번호 찾기
        int maxSequence = allBooks.stream()
                .map(Book::getBookCode)
                .filter(code -> code != null && code.startsWith(prefix) && code.length() == 12)
                .map(code -> code.substring(5)) // "B20260000001" → "0000001"
                .mapToInt(seq -> {
                    try {
                        return Integer.parseInt(seq);
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .max()
                .orElse(0);
        
        int nextSequence = maxSequence + 1;
        
        // 일련번호를 7자리로 포맷팅 (앞자리 0 채움)
        String sequenceStr = String.format("%07d", nextSequence);
        
        String generatedCode = prefix + sequenceStr;
        log.debug("도서 코드 생성: code={}, maxSequence={}, totalBooks={}", 
                  generatedCode, maxSequence, allBooks.size());
        
        return generatedCode;
    }
}

