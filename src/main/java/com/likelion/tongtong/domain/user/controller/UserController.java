package com.likelion.tongtong.domain.user.controller;

import com.likelion.tongtong.domain.user.dto.UserMeResponse;
import com.likelion.tongtong.domain.user.service.UserService;
import com.likelion.tongtong.global.response.ApiResponse;
import com.likelion.tongtong.global.response.SuccessCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
@Tag(name = "사용자", description = "사용자 정보 조회 API")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "내 정보 조회", description = "고정 사용자(1번)의 닉네임, 이름, 이메일을 반환합니다.")
    public ApiResponse<UserMeResponse> getMe() {
        return ApiResponse.success(SuccessCode.SUCCESS, userService.getMe());
    }
}
