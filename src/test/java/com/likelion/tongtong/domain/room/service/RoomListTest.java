package com.likelion.tongtong.domain.room.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.likelion.tongtong.domain.order.entity.Order;
import com.likelion.tongtong.domain.order.entity.OrderStatus;
import com.likelion.tongtong.domain.order.entity.PaymentMethod;
import com.likelion.tongtong.domain.order.entity.PaymentStatus;
import com.likelion.tongtong.domain.order.repository.OrderRepository;
import com.likelion.tongtong.domain.room.dto.RoomSummaryResponse;
import com.likelion.tongtong.domain.room.entity.Room;
import com.likelion.tongtong.domain.room.entity.RoomStatus;
import com.likelion.tongtong.domain.room.entity.Track;
import com.likelion.tongtong.domain.room.repository.RoomRepository;
import com.likelion.tongtong.domain.spot.entity.Spot;
import com.likelion.tongtong.domain.spot.repository.SpotRepository;
import com.likelion.tongtong.domain.store.entity.Store;
import com.likelion.tongtong.domain.store.repository.StoreRepository;
import com.likelion.tongtong.domain.user.entity.User;
import com.likelion.tongtong.domain.user.repository.UserRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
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
class RoomListTest {

    private final RoomService roomService;
    private final RoomRepository roomRepository;
    private final OrderRepository orderRepository;
    private final StoreRepository storeRepository;
    private final SpotRepository spotRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    private Store store;
    private Spot spot;

    @BeforeEach
    void setUp() {
        store = storeRepository.save(createStore());
        spot = spotRepository.save(Spot.builder().name("한양대 ERICA 행복관 1층").shortName("기숙사").build());
    }

    @Test
    @DisplayName("취소하지 않은 주문이 있는 방은 목록에 보이고 취소한 주문은 참여 인원에서 뺀다")
    void showsRoomWithJoinedOrder() {
        // given
        Room room = roomRepository.save(createRoom(LocalDateTime.now(clock).plusMinutes(30)));
        orderRepository.save(createOrder(room, OrderStatus.JOINED));
        orderRepository.save(createOrder(room, OrderStatus.CANCELED));

        // when
        List<RoomSummaryResponse> rooms = roomService.getRooms(null).rooms();

        // then
        assertThat(rooms)
                .filteredOn(summary -> summary.roomId().equals(room.getId()))
                .singleElement()
                .satisfies(summary -> assertThat(summary.currentParticipants()).isEqualTo(1));
    }

    @Test
    @DisplayName("모집방 목록은 지점명이 들어간 가게 이름과 지점명을 뺀 브랜드명을 함께 반환한다")
    void returnsStoreNameAndBrandName() {
        // given
        Room room = roomRepository.save(createRoom(LocalDateTime.now(clock).plusMinutes(30)));
        orderRepository.save(createOrder(room, OrderStatus.JOINED));

        // when
        List<RoomSummaryResponse> rooms = roomService.getRooms(null).rooms();

        // then
        assertThat(rooms)
                .filteredOn(summary -> summary.roomId().equals(room.getId()))
                .singleElement()
                .satisfies(summary -> {
                    assertThat(summary.storeName()).isEqualTo("두찜 안산한대앞역점");
                    assertThat(summary.storeBrandName()).isEqualTo("두찜");
                });
    }

    @Test
    @DisplayName("참여자가 모두 취소해 0명이 된 방은 목록에 보이지 않는다")
    void hidesRoomWithoutJoinedOrder() {
        // given
        Room room = roomRepository.save(createRoom(LocalDateTime.now(clock).plusMinutes(30)));
        orderRepository.save(createOrder(room, OrderStatus.CANCELED));

        // when
        List<RoomSummaryResponse> rooms = roomService.getRooms(null).rooms();

        // then
        assertThat(rooms).noneMatch(summary -> summary.roomId().equals(room.getId()));
    }

    private Store createStore() {
        return Store.builder()
                .name("두찜 안산한대앞역점")
                .brandName("두찜")
                .category("찜닭")
                .rating(new BigDecimal("4.9"))
                .reviewCount(259)
                .orderCount(1_000)
                .minOrderAmount(13_500)
                .deliveryFee(2_000)
                .deliveryMinutes(32)
                .distanceMeters(300)
                .lastOrderTime(LocalTime.of(23, 50))
                .build();
    }

    private Room createRoom(LocalDateTime recruitDeadline) {
        return Room.builder()
                .store(store)
                .spot(spot)
                .track(Track.INDIVIDUAL)
                .maxParticipants(4)
                .recruitDeadline(recruitDeadline)
                .status(RoomStatus.RECRUITING)
                .build();
    }

    private Order createOrder(Room room, OrderStatus status) {
        return Order.builder()
                .room(room)
                .user(userRepository.save(User.create()))
                .status(status)
                .paymentMethod(PaymentMethod.CARD)
                .paymentStatus(status == OrderStatus.CANCELED ? PaymentStatus.CANCELED : PaymentStatus.PENDING)
                .foodAmount(7_000)
                .deliveryFeeShare(500)
                .portionFee(0)
                .totalAmount(7_500)
                .build();
    }
}
