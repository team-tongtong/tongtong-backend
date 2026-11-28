package com.likelion.tongtong.domain.user.dto;

import com.likelion.tongtong.domain.user.entity.User;

public record UserMeResponse(String nickname, String name, String email) {

    public static UserMeResponse from(User user) {
        return new UserMeResponse(user.getNickname(), user.getName(), user.getEmail());
    }
}
