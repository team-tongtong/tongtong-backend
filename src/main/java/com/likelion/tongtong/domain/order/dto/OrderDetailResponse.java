package com.likelion.tongtong.domain.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.likelion.tongtong.domain.order.entity.Order;
import com.likelion.tongtong.domain.order.entity.OrderItem;
import com.likelion.tongtong.domain.order.entity.OrderStatus;
import com.likelion.tongtong.domain.order.entity.PaymentMethod;
import com.likelion.tongtong.domain.room.entity.Room;
import com.likelion.tongtong.domain.room.entity.RoomStatus;
import com.likelion.tongtong.domain.room.entity.Track;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

public record OrderDetailResponse(
        Long orderId,
        Long roomId,
        String storeName,
        @Schema(description = "지점명을 뺀 브랜드명 (나눠통 제목용)", example = "두찜")
        String storeBrandName,
        String spotName,
        Track track,
        RoomStatus status,
        OrderStatus orderStatus,
        long currentParticipants,
        Integer maxParticipants,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime recruitDeadline,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @Schema(description = "참여한 시각. 배달 완료·취소 주문의 날짜 표시에 사용")
        LocalDateTime orderedAt,
        List<OrderItemResponse> items,
        Integer totalAmount,
        PaymentMethod paymentMethod,
        boolean cancelable,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @Schema(types = {"string", "null"}, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        LocalDateTime estimatedArrivalAt
) {

    public static OrderDetailResponse from(Order order, long currentParticipants, List<OrderItem> items) {
        Room room = order.getRoom();
        return new OrderDetailResponse(
                order.getId(),
                room.getId(),
                room.getStore().getName(),
                room.getStore().getBrandName(),
                room.getSpot().getName(),
                room.getTrack(),
                room.getStatus(),
                order.getStatus(),
                currentParticipants,
                room.getMaxParticipants(),
                room.getRecruitDeadline(),
                order.getCreatedAt(),
                items.stream().map(OrderItemResponse::from).toList(),
                order.getTotalAmount(),
                order.getPaymentMethod(),
                order.isCancelable(),
                order.getStatus() == OrderStatus.CANCELED ? null : room.estimateArrivalAt()
        );
    }
}
