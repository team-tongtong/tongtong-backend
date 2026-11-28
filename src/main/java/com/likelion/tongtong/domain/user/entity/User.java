package com.likelion.tongtong.domain.user.entity;

import com.likelion.tongtong.global.common.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    // 배포 DB는 ddl-auto: update로 칸이 추가되므로 기존 행이 있어도 실패하지 않게 nullable로 둔다
    @Column(length = 30)
    private String nickname;

    @Column(length = 30)
    private String name;

    @Column(length = 100)
    private String email;

    public static User create() {
        return new User();
    }
}
