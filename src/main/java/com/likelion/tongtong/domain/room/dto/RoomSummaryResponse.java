package com.likelion.tongtong.domain.room.dto;

import com.likelion.tongtong.domain.room.entity.Room;
import com.likelion.tongtong.domain.room.entity.Track;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record RoomSummaryResponse(
        Long roomId,
        String storeName,
        @Schema(description = "지점명을 뺀 브랜드명 (나눠통 제목용)", example = "두찜")
        String storeBrandName,
        String storeImageUrl,
        Track track,
        @Schema(types = {"string", "null"}, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        String representativeMenuName,
        String spotName,
        long currentParticipants,
        int maxParticipants,
        LocalDateTime recruitDeadline
) {

    public static RoomSummaryResponse from(Room room, long currentParticipants) {
        String representativeMenuName = room.getTrack() == Track.PORTION
                ? room.getSharedMenu().getName()
                : null;
        return new RoomSummaryResponse(
                room.getId(),
                room.getStore().getName(),
                room.getStore().getBrandName(),
                room.getStore().getImageUrl(),
                room.getTrack(),
                representativeMenuName,
                room.getSpot().getName(),
                currentParticipants,
                room.getMaxParticipants(),
                room.getRecruitDeadline()
        );
    }
}
