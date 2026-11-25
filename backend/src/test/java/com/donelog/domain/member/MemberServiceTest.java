package com.donelog.domain.member;

import com.donelog.TestcontainersConfiguration;
import com.donelog.domain.member.dto.MemberResponse;
import com.donelog.domain.member.dto.SignupRequest;
import com.donelog.global.exception.BusinessException;
import com.donelog.global.exception.ErrorCode;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class MemberServiceTest {

    @Autowired
    private MemberService memberService;
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("회원가입하면 비밀번호가 암호화되어 저장된다")
    void signup_encodesPassword() {
        SignupRequest request = new SignupRequest("new@test.com", "password123", "새회원");

        MemberResponse response = memberService.signup(request);

        Member saved = memberRepository.findById(response.id()).orElseThrow();
        assertThat(saved.getPassword()).isNotEqualTo("password123");                       // 원래 비번 그대로가 아니고
        assertThat(passwordEncoder.matches("password123", saved.getPassword())).isTrue();  // 비교하면 맞다
    }

    @Test
    @DisplayName("이미 가입된 이메일로 가입하면 DUPLICATE_EMAIL 에러가 난다")
    void signup_duplicateEmail() {
        memberService.signup(new SignupRequest("dup@test.com", "password123", "먼저"));
        SignupRequest again = new SignupRequest("dup@test.com", "password456", "나중");

        assertBusinessError(() -> memberService.signup(again), ErrorCode.DUPLICATE_EMAIL);
    }

    @Test
    @DisplayName("없는 회원을 조회하면 NOT_FOUND 에러가 난다")
    void getMember_notFound() {
        assertBusinessError(() -> memberService.getMember(999_999L), ErrorCode.NOT_FOUND);
    }

    private void assertBusinessError(ThrowingCallable action, ErrorCode expected) {
        assertThatThrownBy(action)
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(expected));
    }
}