package com.dpjts.ilms.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Swagger/OpenAPI 설정 클래스
 * 
 * <p>application.properties의 설정값을 읽어와 Swagger UI를 구성합니다.</p>
 * 
 * @author taskforce
 * @since 1.0
 */
@Configuration
public class SwaggerConfig {
    
    @Value("${swagger.api.title}")
    private String apiTitle;
    
    @Value("${swagger.api.version}")
    private String apiVersion;
    
    @Value("${swagger.api.description}")
    private String apiDescription;
    
    @Value("${swagger.api.server.url:}")  // 기본값 빈 문자열
    private String serverUrl;
    
    @Value("${swagger.api.server.description:}")  // 기본값 빈 문자열
    private String serverDescription;
    
    @Value("${swagger.api.contact.name}")
    private String contactName;
    
    @Value("${swagger.api.contact.email}")
    private String contactEmail;
    
    @Bean
    public OpenAPI openAPI() {
        String detailedDescription = apiDescription + """
                
                
                ## 주요 기능
                - 카테고리 관리 (등록, 조회, 수정, 삭제)
                - 도서 관리 (등록, 조회, 검색, 수정, 삭제)
                - 회원 관리 (등록, 조회, 수정, 삭제)
                - 로그인/로그아웃 (JWT)
                
                ## 전체 관리코드 헤더 생성규칙
                - 헤더규칙: B(책), C(카테고리), U(사용자), A(관리자)
                
                ## 도서 코드 생성 규칙
                - 형식: B + 년도(4자리) + 일련번호(7자리)
                - 예시: B20260000001
                - 연간 최대: 9,999,999권
                
                ## 대여 상태
                - 0: 등록, 1: 대여가능, 2: 대여중, 3: 중단, 99: 기타
                
                ## 중단 사유
                - 1: 훼손, 2: 분실, 99: 기타
                """;

        Info info = new Info()
                .title(apiTitle)
                .version(apiVersion)
                .description(detailedDescription)
                .contact(new Contact()
                        .name(contactName)
                        .email(contactEmail));
        
        SecurityScheme bearerScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        OpenAPI openAPI = new OpenAPI()
                .info(info)
                .components(new Components().addSecuritySchemes("bearerAuth", bearerScheme))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
        
        // 서버 URL이 설정되어 있으면 추가 (선택사항)
        if (serverUrl != null && !serverUrl.isEmpty()) {
            Server localServer = new Server();
            localServer.setUrl(serverUrl);
            localServer.setDescription(serverDescription);
            openAPI.servers(List.of(localServer));
        }
        
        return openAPI;
    }
}


