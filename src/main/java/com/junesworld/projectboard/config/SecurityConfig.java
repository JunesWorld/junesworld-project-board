package com.junesworld.projectboard.config;

import com.junesworld.projectboard.dto.UserAccountDto;
import com.junesworld.projectboard.dto.security.BoardPrincipal;
import com.junesworld.projectboard.repository.UserAccountRepository;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                        .mvcMatchers(
                                HttpMethod.GET, // Controller Endpoint Check(특정 Request Method(GET) 지정 : 수정, 삭제, 추가는 권한 체크 하겠다)
                                "/",
                                "/articles",
                                "/articles/search-hashtag"


                        ).permitAll()
                        .anyRequest().authenticated()
                ) // auth의 어떤 request든 허용
                .formLogin().and() // 로그인 페이지 만들기
                .logout()
                    .logoutSuccessUrl("/")
                    .and()
                .build();
    }

//    // Spring Security 검사에서 제외하겠다(static resource : css, js ...)
      // RequestMatchers
//    @Bean
//    public WebSecurityCustomizer webSecurityCustomizer() {
//        return (web) -> web.ignoring().requestMatchers(PathRequest.toStaticResources().atCommonLocations());
//    }

    // 실제 DB로 부터
    // 사용자 정보 가져오기
    // 인증데이터 가져오기
    @Bean
    public UserDetailsService userDetailsService(UserAccountRepository userAccountRepository) {
        return username -> userAccountRepository
                .findById(username)// username으로 찾기
                .map(UserAccountDto::from) // username DTO로 바꿔주기
                .map(BoardPrincipal::from) // principal로 바꾸기
                .orElseThrow(() -> new UsernameNotFoundException("유저를 찾을 수 없습니다 - username: " + username));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
