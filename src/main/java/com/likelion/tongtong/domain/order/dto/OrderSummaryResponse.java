package com.likelion.tongtong.domain.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.likelion.tongtong.domain.order.entity.Order;
import com.likelion.tongtong.domain.order.entity.OrderStatus;
import com.likelion.tongtong.domain.room.entity.Room;
import com.likelion.tongtong.domain.room.entity.RoomStatus;
import com.likelion.tongtong.domain.room.entity.Track;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record OrderSummaryResponse(
        Long orderId,
        Long roomId,
        String storeName,
        @Schema(description = "지점명을 뺀 브랜드명 (나눠통 제목용)", example = "두찜")
        String storeBrandName,
        String storeImageUrl,
        String spotName,
        Track track,
        @Schema(types = {"string", "null"}, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        String representativeMenuName,
        RoomStatus status,
        OrderStatus orderStatus,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime recruitDeadline,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime orderedAt,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @Schema(types = {"string", "null"}, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        LocalDateTime estimatedArrivalAt
) {

    public static OrderSummaryResponse from(Order order) {
        Room room = order.getRoom();
        String representativeMenuName = room.getTrack() == Track.PORTION
                ? room.getSharedMenu().getName()
                : null;
        return new OrderSummaryResponse(
                order.getId(),
                room.getId(),
                room.getStore().getName(),
                room.getStore().getBrandName(),
                room.getStore().getImageUrl(),
                room.getSpot().getName(),
                room.getTrack(),
                representativeMenuName,
                room.getStatus(),
                order.getStatus(),
                room.getRecruitDeadline(),
                order.getCreatedAt(),
                order.getStatus() == OrderStatus.CANCELED ? null : room.estimateArrivalAt()
        );
    }
}
