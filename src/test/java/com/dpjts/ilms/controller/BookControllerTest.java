package com.dpjts.ilms.controller;

import com.dpjts.ilms.dto.*;
import com.dpjts.ilms.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@WebMvcTest(BookController.class)
@DisplayName("도서 컨트롤러 테스트")
class BookControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockitoBean
    private BookService bookService;
    
    private BookResponseDto testBookResponse;
    private CategorySimpleDto testCategoryDto;
    
    @BeforeEach
    void setUp() {
        testCategoryDto = CategorySimpleDto.builder()
                .categoryCode("C0001")
                .categoryName("문학")
                .build();
        
        testBookResponse = BookResponseDto.builder()
                .bookCode("B20260000001")
                .categories(Arrays.asList(testCategoryDto))
                .bookTitle("테스트 도서")
                .bookAuthor("테스트 저자")
                .bookStatus(1)
                .bookStatusName("대여가능")
                .useYn(0)
                .bookRegDt(LocalDateTime.now())
                .bookRegPs("SYSTEM")
                .build();
    }
    
    @Test
    @DisplayName("도서 등록 성공 - 단일 카테고리")
    void createBook_Success_SingleCategory() throws Exception {
        // given
        BookRequestDto requestDto = BookRequestDto.builder()
                .categoryCodes(Arrays.asList("C0001"))
                .bookTitle("새로운 도서")
                .bookAuthor("홍길동")
                .bookRegPs("관리자")
                .build();
        
        BDDMockito.given(bookService.createBook(ArgumentMatchers.any(BookRequestDto.class))).willReturn(testBookResponse);
        
        // when & then
        mockMvc.perform(post("/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("도서가 성공적으로 등록되었습니다"))
                .andExpect(jsonPath("$.data.bookCode").value("B20260000001"))
                .andExpect(jsonPath("$.data.bookCode").value("B20260000001"))
                .andExpect(jsonPath("$.data.categories", hasSize(1)));
    }
    
    @Test
    @DisplayName("도서 등록 성공 - 복수 카테고리")
    void createBook_Success_MultipleCategories() throws Exception {
        // given
        BookRequestDto requestDto = BookRequestDto.builder()
                .categoryCodes(Arrays.asList("C0001", "C0002"))
                .bookTitle("융합 도서")
                .bookAuthor("김작가")
                .bookRegPs("관리자")
                .build();
        
        CategorySimpleDto cat2 = CategorySimpleDto.builder()
                .categoryCode("C0002")
                .categoryName("경제경영")
                .build();
        
        BookResponseDto multiCategoryResponse = BookResponseDto.builder()
                .bookCode("B20260000002")
                .categories(Arrays.asList(testCategoryDto, cat2))
                .bookTitle("융합 도서")
                .bookAuthor("김작가")
                .bookStatus(0)
                .bookStatusName("등록")
                .useYn(0)
                .build();
        
        BDDMockito.given(bookService.createBook(ArgumentMatchers.any(BookRequestDto.class))).willReturn(multiCategoryResponse);
        
        // when & then
        mockMvc.perform(post("/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.categories", hasSize(2)));
    }
    
    @Test
    @DisplayName("도서 등록 실패 - 카테고리 목록 비어있음")
    void createBook_Fail_EmptyCategories() throws Exception {
        // given - 카테고리 목록 비어있음
        BookRequestDto requestDto = BookRequestDto.builder()
                .categoryCodes(Arrays.asList())
                .bookTitle("테스트 도서")
                .bookAuthor("테스트 저자")
                .bookRegPs("테스트")
                .build();
        
        // when & then
        mockMvc.perform(post("/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    @DisplayName("도서 등록 실패 - 필수 항목 누락")
    void createBook_Fail_MissingFields() throws Exception {
        // given - 저자명 누락
        BookRequestDto requestDto = BookRequestDto.builder()
                .categoryCodes(Arrays.asList("C0001"))
                .bookTitle("제목만 있음")
                .bookRegPs("테스트")
                .build();
        
        // when & then
        mockMvc.perform(post("/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    @DisplayName("전체 도서 조회 성공")
    void getAllBooks_Success() throws Exception {
        // given
        BDDMockito.given(bookService.getAllBooks()).willReturn(Arrays.asList(testBookResponse));
        
        // when & then
        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.data[0].bookCode").value("B20260000001"));
    }
    
    @Test
    @DisplayName("도서 검색 성공 - 도서명")
    void searchBooks_Success_ByTitle() throws Exception {
        // given
        BDDMockito.given(bookService.searchBooks(null, "테스트", null))
                .willReturn(Arrays.asList(testBookResponse));
        
        // when & then
        mockMvc.perform(get("/books/search")
                .param("bookTitle", "테스트"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.searchConditions.bookTitle").value("테스트"));
    }
    
    @Test
    @DisplayName("도서 검색 성공 - 카테고리명")
    void searchBooks_Success_ByCategory() throws Exception {
        // given
        BDDMockito.given(bookService.searchBooks("문학", null, null))
                .willReturn(Arrays.asList(testBookResponse));
        
        // when & then
        mockMvc.perform(get("/books/search")
                .param("categoryName", "문학"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.searchConditions.categoryName").value("문학"));
    }
    
    @Test
    @DisplayName("도서 검색 성공 - 복합 조건")
    void searchBooks_Success_MultipleConditions() throws Exception {
        // given
        BDDMockito.given(bookService.searchBooks("문학", "사랑", "권태영"))
                .willReturn(Arrays.asList(testBookResponse));
        
        // when & then
        mockMvc.perform(get("/books/search")
                .param("categoryName", "문학")
                .param("bookTitle", "사랑")
                .param("bookAuthor", "권태영"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.searchConditions.categoryName").value("문학"))
                .andExpect(jsonPath("$.searchConditions.bookTitle").value("사랑"))
                .andExpect(jsonPath("$.searchConditions.bookAuthor").value("권태영"));
    }
    
    @Test
    @DisplayName("도서 수정 성공")
    void updateBook_Success() throws Exception {
        // given
        BookUpdateDto updateDto = BookUpdateDto.builder()
                .bookTitle("수정된 제목")
                .bookAuthor("수정된 저자")
                .bookUpdPs("김수정")
                .build();
        
        BookResponseDto updatedResponse = BookResponseDto.builder()
                .bookCode("B20260000001")
                .categories(Arrays.asList(testCategoryDto))
                .bookTitle("수정된 제목")
                .bookAuthor("수정된 저자")
                .bookUpdPs("김수정")
                .bookUpdDt(LocalDateTime.now())
                .build();
        
        BDDMockito.given(bookService.updateBook(
                ArgumentMatchers.eq("B20260000001"),
                ArgumentMatchers.isNull(), 
                ArgumentMatchers.eq("수정된 제목"), 
                ArgumentMatchers.eq("수정된 저자"), 
                ArgumentMatchers.isNull(),
                ArgumentMatchers.isNull(),
                ArgumentMatchers.eq("김수정"))).willReturn(updatedResponse);
        
        // when & then
        mockMvc.perform(put("/books/B20260000001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.bookTitle").value("수정된 제목"))
                .andExpect(jsonPath("$.data.bookAuthor").value("수정된 저자"));
    }
    
    @Test
    @DisplayName("도서 삭제 성공")
    void deleteBook_Success() throws Exception {
        // given
        BookDeleteDto deleteDto = new BookDeleteDto();
        deleteDto.setBookSuspendedRs(2);
        deleteDto.setBookUpdPs("test01");

        // Mockito 설정
        BDDMockito.willDoNothing().given(bookService)
                .deleteBook(eq("B20260000001"), eq(2), eq("test01"));

        // when & then
        mockMvc.perform(delete("/books/B20260000001")
                        .contentType(MediaType.APPLICATION_JSON) // JSON 타입 명시
                        .content(objectMapper.writeValueAsString(deleteDto))) // Body에 DTO 포함
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value(containsString("도서코드 [B20260000001]가 정상적으로 사용중단이 되었습니다.")));

        verify(bookService).deleteBook("B20260000001", 2, "test01");
    }
    
    @Test
    @DisplayName("도서 삭제 실패 - 존재하지 않는 코드")
    void deleteBook_Fail_NotFound() throws Exception {
        // given
        BookDeleteDto deleteDto = new BookDeleteDto();
        deleteDto.setBookSuspendedRs(1);
        deleteDto.setBookUpdPs("test01");

        // Mockito 설정
        BDDMockito.willThrow(new IllegalArgumentException("도서를 찾을 수 없습니다: B999999999"))
                .given(bookService).deleteBook("B99999999999", 1, "test01");

        // when & then
        mockMvc.perform(delete("/books/B99999999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deleteDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }
}

