package com.junesworld.projectboard.config;

import com.junesworld.projectboard.dto.security.BoardPrincipal;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

@EnableJpaAuditing
@Configuration // 각종 설정 기능 (createdby, createdDate...)
public class JpaConfig {

    // 게시물을 생성 했을 때 사람 이름 정보를 알려주기 위해서 생성.
    // Auditing 할 때 마다 사람 이름이 들어간다.(게시글을 작성할때 마다 누가 만들었는지에 대한 정보)
    @Bean // 사람이름 정보 (modifiedby)
    public AuditorAware<String> auditorAware() {
        // SecurityContextHolder : 인증정보를 모두 가지고 있는 class
        return () -> Optional.ofNullable(SecurityContextHolder.getContext())
                .map(SecurityContext::getAuthentication)
                .filter(Authentication::isAuthenticated) // 인증 되었는지 확인 후
                .map(Authentication::getPrincipal)
                .map(BoardPrincipal.class::cast)
                .map(BoardPrincipal::getUsername);
    // 인증 기능 구현-2
    }

}

