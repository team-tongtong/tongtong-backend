package com.likelion.tongtong.domain.user.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.likelion.tongtong.domain.user.dto.UserMeResponse;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.context.TestConstructor.AutowireMode;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@RequiredArgsConstructor
@TestConstructor(autowireMode = AutowireMode.ALL)
class UserServiceTest {

    private static final long FIXED_USER_ID = 1L;

    private final UserService userService;
    private final JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("고정 사용자의 닉네임, 이름, 이메일을 반환한다")
    void returnsFixedUserProfile() {
        // given: 테스트 프로필은 data.sql을 넣지 않으므로 1번 사용자를 직접 만든다
        jdbcTemplate.update("""
                insert into users (user_id, created_at, updated_at)
                select ?, current_timestamp, current_timestamp
                where not exists (select 1 from users where user_id = ?)
                """, FIXED_USER_ID, FIXED_USER_ID);
        jdbcTemplate.update("update users set nickname = ?, name = ?, email = ? where user_id = ?",
                "떡볶이 사냥꾼", "김이박", "abcd1234@gmail.com", FIXED_USER_ID);

        // when
        UserMeResponse response = userService.getMe();

        // then
        assertThat(response.nickname()).isEqualTo("떡볶이 사냥꾼");
        assertThat(response.name()).isEqualTo("김이박");
        assertThat(response.email()).isEqualTo("abcd1234@gmail.com");
    }
}
