package com.likelion.tongtong.domain.spot.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.likelion.tongtong.domain.spot.dto.SpotResponse;
import com.likelion.tongtong.domain.spot.entity.Spot;
import com.likelion.tongtong.domain.spot.repository.SpotRepository;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.context.TestConstructor.AutowireMode;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@RequiredArgsConstructor
@TestConstructor(autowireMode = AutowireMode.ALL)
class SpotServiceTest {

    private final SpotService spotService;
    private final SpotRepository spotRepository;

    @Test
    @DisplayName("스팟 목록은 긴 이름과 홈 칩용 짧은 이름을 함께 반환한다")
    void returnsNameAndShortName() {
        // given
        Spot spot = spotRepository.save(Spot.builder()
                .name("한양대학교 ERICA 행복관 1층")
                .shortName("기숙사")
                .description("행복관 1층 로비 내 지정 픽업 구역")
                .build());

        // when
        var spots = spotService.getSpots().spots();

        // then
        assertThat(spots)
                .filteredOn(response -> response.spotId().equals(spot.getId()))
                .singleElement()
                .satisfies(response -> {
                    assertThat(response.name()).isEqualTo("한양대학교 ERICA 행복관 1층");
                    assertThat(response.shortName()).isEqualTo("기숙사");
                });
    }
}
