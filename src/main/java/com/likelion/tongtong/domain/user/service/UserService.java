package com.likelion.tongtong.domain.user.service;

import com.likelion.tongtong.domain.user.dto.UserMeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final CurrentUserService currentUserService;

    public UserMeResponse getMe() {
        return UserMeResponse.from(currentUserService.getCurrentUser());
    }
}
