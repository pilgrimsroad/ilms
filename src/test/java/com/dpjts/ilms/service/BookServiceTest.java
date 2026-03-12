package com.dpjts.ilms.service;

import com.dpjts.ilms.dto.BookRequestDto;
import com.dpjts.ilms.dto.BookResponseDto;
import com.dpjts.ilms.entity.Book;
import com.dpjts.ilms.entity.Category;
import com.dpjts.ilms.repository.BookRepository;
import com.dpjts.ilms.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("도서 서비스 테스트")
class BookServiceTest {
    
    @Mock
    private BookRepository bookRepository;
    
    @Mock
    private CategoryRepository categoryRepository;
    
    @InjectMocks
    private BookService bookService;
    
    private Category testCategory1;
    private Category testCategory2;
    private Book testBook;
    
    @BeforeEach
    void setUp() {
        testCategory1 = Category.builder()
                .categoryCode("C0001")
                .categoryName("문학")
                .categoryDescription("문학 작품")
                .useYn(0)
                .regPs("SYSTEM")
                .build();
        
        testCategory2 = Category.builder()
                .categoryCode("C0002")
                .categoryName("경제경영")
                .useYn(0)
                .build();
        
        testBook = Book.builder()
                .bookCode("B20260000001")
                .bookTitle("테스트 도서")
                .bookAuthor("테스트 저자")
                .bookStatus(0)
                .useYn(0)
                .bookRegPs("SYSTEM")
                .build();
        testBook.addCategory(testCategory1);
    }
    
    @Test
    @DisplayName("도서 생성 성공 - 단일 카테고리")
    void createBook_Success_SingleCategory() {
        // given
        BookRequestDto requestDto = BookRequestDto.builder()
                .categoryCodes(Arrays.asList("C0001"))
                .bookTitle("새로운 도서")
                .bookAuthor("홍길동")
                .bookRegPs("관리자")
                .build();
        
        given(categoryRepository.findById("C0001")).willReturn(Optional.of(testCategory1));
        given(bookRepository.findAll()).willReturn(Arrays.asList());  // 코드 생성용
        given(bookRepository.save(any(Book.class))).willAnswer(invocation -> invocation.getArgument(0));
        
        // when
        BookResponseDto result = bookService.createBook(requestDto);
        
        // then
        assertThat(result).isNotNull();
        assertThat(result.getBookTitle()).isEqualTo("새로운 도서");
        assertThat(result.getBookAuthor()).isEqualTo("홍길동");
        assertThat(result.getCategories()).hasSize(1);
        assertThat(result.getBookStatus()).isEqualTo(0);
        assertThat(result.getUseYn()).isEqualTo(0);
        
        verify(categoryRepository).findById("C0001");
        verify(bookRepository).save(any(Book.class));
    }
    
    @Test
    @DisplayName("도서 생성 성공 - 복수 카테고리")
    void createBook_Success_MultipleCategories() {
        // given
        BookRequestDto requestDto = BookRequestDto.builder()
                .categoryCodes(Arrays.asList("C0001", "C0002"))
                .bookTitle("융합 도서")
                .bookAuthor("김작가")
                .bookRegPs("관리자")
                .build();
        
        given(categoryRepository.findById("C0001")).willReturn(Optional.of(testCategory1));
        given(categoryRepository.findById("C0002")).willReturn(Optional.of(testCategory2));
        given(bookRepository.findAll()).willReturn(Arrays.asList());
        given(bookRepository.save(any(Book.class))).willAnswer(invocation -> invocation.getArgument(0));
        
        // when
        BookResponseDto result = bookService.createBook(requestDto);
        
        // then
        assertThat(result).isNotNull();
        assertThat(result.getCategories()).hasSize(2);
        
        verify(categoryRepository).findById("C0001");
        verify(categoryRepository).findById("C0002");
    }
    
    @Test
    @DisplayName("도서 생성 실패 - 존재하지 않는 카테고리")
    void createBook_Fail_CategoryNotFound() {
        // given
        BookRequestDto requestDto = BookRequestDto.builder()
                .categoryCodes(Arrays.asList("C9999"))
                .bookTitle("테스트")
                .bookAuthor("테스트")
                .bookRegPs("테스트")
                .build();
        
        given(categoryRepository.findById("C9999")).willReturn(Optional.empty());
        
        // when & then
        assertThatThrownBy(() -> bookService.createBook(requestDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("카테고리를 찾을 수 없습니다");
        
        verify(bookRepository, never()).save(any(Book.class));
    }
    
    @Test
    @DisplayName("도서 생성 실패 - 사용 불가능한 카테고리")
    void createBook_Fail_InactiveCategory() {
        // given
        Category inactiveCategory = Category.builder()
                .categoryCode("C0003")
                .categoryName("삭제된카테고리")
                .useYn(1)  // 사용 안함
                .build();
        
        BookRequestDto requestDto = BookRequestDto.builder()
                .categoryCodes(Arrays.asList("C0003"))
                .bookTitle("테스트")
                .bookAuthor("테스트")
                .bookRegPs("테스트")
                .build();
        
        given(categoryRepository.findById("C0003")).willReturn(Optional.of(inactiveCategory));
        
        // when & then
        assertThatThrownBy(() -> bookService.createBook(requestDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("사용할 수 없는 카테고리입니다");
    }
    
    @Test
    @DisplayName("전체 도서 조회 성공")
    void getAllBooks_Success() {
        // given
        Book book2 = Book.builder()
                .bookCode("B202600002")
                .bookTitle("도서2")
                .bookAuthor("저자2")
                .bookStatus(1)
                .useYn(0)
                .build();
        book2.addCategory(testCategory1);
        
        given(bookRepository.findAllBy()).willReturn(Arrays.asList(testBook, book2));
        
        // when
        List<BookResponseDto> results = bookService.getAllBooks();
        
        // then
        assertThat(results).hasSize(2);
        assertThat(results.get(0).getBookCode()).isEqualTo("B20260000001");
        assertThat(results.get(1).getBookCode()).isEqualTo("B202600002");
    }
    
    @Test
    @DisplayName("도서명으로 검색 성공")
    void searchBooksByTitle_Success() {
        // given
        given(bookRepository.findByBookTitleContaining("테스트")).willReturn(Arrays.asList(testBook));
        
        // when
        List<BookResponseDto> results = bookService.searchBooksByTitle("테스트");
        
        // then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getBookTitle()).contains("테스트");
    }
    
    @Test
    @DisplayName("저자명으로 검색 성공")
    void searchBooksByAuthor_Success() {
        // given
        given(bookRepository.findByBookAuthorContaining("테스트")).willReturn(Arrays.asList(testBook));
        
        // when
        List<BookResponseDto> results = bookService.searchBooksByAuthor("테스트");
        
        // then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getBookAuthor()).contains("테스트");
    }
    
    @Test
    @DisplayName("카테고리명으로 검색 성공")
    void searchBooksByCategory_Success() {
        // given
        given(bookRepository.findByBookCategoriesCategoryCategoryNameContaining("문학"))
                .willReturn(Arrays.asList(testBook));
        
        // when
        List<BookResponseDto> results = bookService.searchBooksByCategory("문학");
        
        // then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getCategories())
                .extracting("categoryName")
                .contains("문학");
    }
    
    @Test
    @DisplayName("도서 수정 성공")
    void updateBook_Success() {
        // given
        given(bookRepository.findById("B20260000001")).willReturn(Optional.of(testBook));
        given(bookRepository.save(any(Book.class))).willAnswer(invocation -> invocation.getArgument(0));
        
        // when
        BookResponseDto result = bookService.updateBook(
                "B20260000001", 
                null, 
                "수정된 제목", 
                "수정된 저자",
                null,
                null,
                "김수정"
        );
        
        // then
        assertThat(result).isNotNull();
        assertThat(result.getBookTitle()).isEqualTo("수정된 제목");
        assertThat(result.getBookAuthor()).isEqualTo("수정된 저자");
        assertThat(result.getBookUpdPs()).isEqualTo("김수정");
        assertThat(result.getBookUpdDt()).isNotNull();
    }
    
    @Test
    @DisplayName("도서 삭제 성공 - 논리적 삭제")
    void deleteBook_Success() {
        // given
        given(bookRepository.findById("B20260000001")).willReturn(Optional.of(testBook));
        given(bookRepository.save(any(Book.class))).willAnswer(invocation -> invocation.getArgument(0));
        
        // when
        bookService.deleteBook("B20260000001", 1, "test01");
        
        // then
        assertThat(testBook.getUseYn()).isEqualTo(1);  // Y(0) → N(1)
        verify(bookRepository).save(testBook);
    }
    
    @Test
    @DisplayName("도서 삭제 실패 - 존재하지 않는 코드")
    void deleteBook_Fail_NotFound() {
        // given
        given(bookRepository.findById("B999999999")).willReturn(Optional.empty());
        
        // when & then
        assertThatThrownBy(() -> bookService.deleteBook("B999999999", 1, "test01"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("도서를 찾을 수 없습니다");
        
        verify(bookRepository, never()).save(any(Book.class));
    }
    
    @Test
    @DisplayName("도서 수정 성공 - 대여상태 변경")
    void updateBook_Success_ChangeStatus() {
        // given
        given(bookRepository.findById("B20260000001")).willReturn(Optional.of(testBook));
        given(bookRepository.save(any(Book.class))).willAnswer(invocation -> invocation.getArgument(0));
        
        // when: 대여상태를 2(대여중)으로 변경
        BookResponseDto result = bookService.updateBook(
                "B20260000001",
                null,
                null,
                null,
                2,  // 대여중
                null,
                "김수정"
        );
        
        // then
        assertThat(result).isNotNull();
        assertThat(result.getBookStatus()).isEqualTo(2);
    }
    
    @Test
    @DisplayName("도서 수정 실패 - 수정 항목 없음")
    void updateBook_Fail_NoUpdateFields() {
        // given
        given(bookRepository.findById("B20260000001")).willReturn(Optional.of(testBook));
        
        // when & then: 카테고리, 제목, 저자, 대여상태 모두 null
        assertThatThrownBy(() -> bookService.updateBook(
                "B20260000001",
                null,
                null,
                null,
                null,
                null,
                "김수정"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("수정할 항목이 없습니다");
    }
    
    @Test
    @DisplayName("도서 수정 실패 - 빈 제목")
    void updateBook_Fail_EmptyTitle() {
        // given
        given(bookRepository.findById("B20260000001")).willReturn(Optional.of(testBook));
        
        // when & then: 제목을 공백으로
        assertThatThrownBy(() -> bookService.updateBook(
                "B20260000001",
                null,
                "   ",  // 공백
                null,
                null,
                null,
                "김수정"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("도서 제목(bookTitle)은 빈 값일 수 없습니다");
    }
    
    @Test
    @DisplayName("도서 수정 실패 - 빈 카테고리 배열")
    void updateBook_Fail_EmptyCategoryList() {
        // given
        given(bookRepository.findById("B20260000001")).willReturn(Optional.of(testBook));
        
        // when & then: 카테고리를 빈 배열로
        assertThatThrownBy(() -> bookService.updateBook(
                "B20260000001",
                Arrays.asList(),  // 빈 배열
                null,
                null,
                null,
                null,
                "김수정"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("카테고리 목록(categoryCodes)이 비어있습니다");
    }
}


