package com.dpjts.ilms.config;

import com.dpjts.ilms.entity.Book;
import com.dpjts.ilms.entity.Category;
import com.dpjts.ilms.entity.Member;
import com.dpjts.ilms.entity.MemberGroup;
import com.dpjts.ilms.repository.BookRepository;
import com.dpjts.ilms.repository.CategoryRepository;
import com.dpjts.ilms.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Objects;

/**
 * 애플리케이션 시작 시 초기 데이터를 자동으로 로딩하는 설정 클래스
 * 
 * <p>H2 인메모리 DB 사용 시 매번 데이터가 초기화되므로 
 * CommandLineRunner를 통해 테스트용 데이터를 자동으로 생성합니다.</p>
 * 
 * <h3>초기 데이터</h3>
 * <ul>
 *   <li>카테고리: 5개 (문학, 경제경영, 인문학, IT, 과학)</li>
 *   <li>도서: 15개 (각 카테고리별 2~5개)</li>
 * </ul>
 * 
 * <h3>비활성화 방법</h3>
 * <ul>
 *   <li>Profile 사용: --spring.profiles.active=prod 로 실행</li>
 *   <li>또는 @Profile("dev") 주석 해제 후 개발 환경에서만 실행</li>
 * </ul>
 * 
 * @author ILMS Team
 * @since 1.0
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
//@Profile("dev")  // ← 주석 해제하면 dev 프로파일에서만 실행됨!
public class DataInitializer {
    
    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * 애플리케이션 시작 시 초기 데이터를 로딩하는 CommandLineRunner Bean
     * @return CommandLineRunner 인스턴스
     */
    @Bean
    public CommandLineRunner initData() {
        return args -> {
            initializeData();
        };
    }

    /**
     * 초기 데이터 생성 메인 메서드
     * 
     * <p>카테고리 5개와 도서 15개를 생성합니다.
     * 모든 작업은 하나의 트랜잭션으로 처리됩니다.</p>
     */
    @Transactional
    public void initializeData() {
        log.info("=== 초기 데이터 로딩 시작 ===");
        
        // 회원 생성
        createMember("admin01", "admin1234", "관리자", 35, "M", "서울시 중구", MemberGroup.ADMIN);
        createMember("user01", "user1234", "일반사용자", 27, "F", "서울시 강남구", MemberGroup.USER);
        log.info("회원 2명 생성 완료");

        // 카테고리 생성
        Category cat1 = createCategory("C0001", "문학", "문학 작품 카테고리");
        Category cat2 = createCategory("C0002", "경제경영", "경제 및 경영 관련 도서");
        Category cat3 = createCategory("C0003", "인문학", "인문학 관련 도서");
        Category cat4 = createCategory("C0004", "IT", "IT 및 기술 관련 도서");
        Category cat5 = createCategory("C0005", "과학", "과학 관련 도서");
        
        log.info("카테고리 5개 생성 완료");
        
        // 도서 생성 (7자리 일련번호)
        createBook("B20260000001", "너에게 해주지 못한 말들", "권태영", cat1);
        createBook("B20260000002", "단순하게 배부르게", "현영서", cat1);
        createBook("B20260000003", "게으른 사랑", "권태영", cat1);
        
        createBook("B20260000004", "트랜드 코리아 2322", "권태영", cat2);
        createBook("B20260000005", "초격자 투자", "장동혁", cat2);
        createBook("B20260000006", "파이어족 강환국의 하면 되지 않는다! 퀀트 투자", "홍길동", cat2);
        
        createBook("B20260000007", "진심보다 밥", "이서연", cat3);
        createBook("B20260000008", "실패에 대하여 생각하지 마라", "위성원", cat3);
        
        createBook("B20260000009", "실리콘밸리 리더십 쉽다", "지승열", cat4);
        createBook("B20260000010", "데이터분석을 위한 A 프로그래밍", "지승열", cat4);
        createBook("B20260000011", "인공지능1-12", "장동혁", cat4);
        createBook("B20260000012", "-1년차 게임 개발", "위성원", cat4);
        createBook("B20260000013", "Skye가 알려주는 피부 채색의 비결", "권태영", cat4);
        
        // 복수 카테고리 도서 초기데이터 생성 테스트용
        // Book book11 = createBook("B20260000011", "인공지능1-12", "장동혁", cat3);
        //book11.addCategory(cat4);
        //book11.addCategory(cat5);
        //bookRepository.save(book11);
        
        createBook("B20260000014", "자연의 발전", "장지명", cat5);
        createBook("B20260000015", "코스모스 필 무렵", "이승열", cat5);
        
        log.info("도서 15개 생성 완료");
        log.info("=== 초기 데이터 로딩 완료 ===");
    }

    /**
     * 카테고리 생성 헬퍼 메서드
     * @param code 카테고리 코드 (예: C0001)
     * @param name 카테고리명 (예: 문학)
     * @param description 카테고리 설명
     * @return 저장된 Category 엔티티
     */
    private Category createCategory(String code, String name, String description) {
        Category category = Category.builder()
                .categoryCode(code)
                .categoryName(name)
                .categoryDescription(description)
                .useYn(0)  // 사용(Y)
                .regPs("SYSTEM")
                .build();
        return categoryRepository.save(Objects.requireNonNull(category, "category는 null일 수 없습니다"));
    }

    /**
     * 도서 생성 헬퍼 메서드
     * @param code 도서코드 (예: B20260000001)
     * @param title 도서 제목
     * @param author 지은이
     * @param category 카테고리 (1개, 추가 카테고리는 addCategory로 별도 추가)
     * @return 저장된 Book 엔티티
     */
    private Book createBook(String code, String title, String author, Category category) {
        Book book = Book.builder()
                .bookCode(code)
                .bookTitle(title)
                .bookAuthor(author)
                .bookStatus(1)  // 대여가능
                .useYn(0)  // 사용(Y)
                .bookRegPs("SYSTEM")
                .build();
        
        book.addCategory(category);
        return bookRepository.save(book);
    }

    /**
     * 회원 생성 헬퍼 메서드
     */
    private Member createMember(String id, String password, String name, int age, String gender, String address, MemberGroup group) {
        Member member = Member.builder()
                .memberId(id)
                .memberPassword(passwordEncoder.encode(password))
                .memberName(name)
                .memberAge(age)
                .memberGender(gender)
                .memberAddress(address)
                .memberGroup(group)
                .useYn(0)
                .build();
        return memberRepository.save(Objects.requireNonNull(member, "member는 null일 수 없습니다"));
    }
}


