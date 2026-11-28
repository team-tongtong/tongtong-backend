package com.likelion.tongtong.domain.room.controller;

import com.likelion.tongtong.domain.room.dto.ArriveRoomResponse;
import com.likelion.tongtong.domain.room.dto.CreateRoomRequest;
import com.likelion.tongtong.domain.room.dto.JoinRoomRequest;
import com.likelion.tongtong.domain.room.dto.JoinRoomResponse;
import com.likelion.tongtong.domain.room.dto.RoomCreatedResponse;
import com.likelion.tongtong.domain.room.dto.RoomDetailResponse;
import com.likelion.tongtong.domain.room.dto.RoomListResponse;
import com.likelion.tongtong.domain.room.entity.Track;
import com.likelion.tongtong.domain.room.service.RoomService;
import com.likelion.tongtong.global.response.ApiResponse;
import com.likelion.tongtong.global.response.SuccessCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/rooms")
@Tag(name = "모집방", description = "모집방 API")
public class RoomController {

    private final RoomService roomService;

    @GetMapping
    @Operation(summary = "모집방 목록 조회",
            description = "모집 중이며 마감 전인 방을 마감 시각순으로 반환합니다. 트랙을 생략하면 두 트랙을 모두 조회합니다. 참여자가 0명인 방은 제외합니다.")
    public ApiResponse<RoomListResponse> getRooms(@RequestParam(name = "track", required = false) Track track) {
        return ApiResponse.success(SuccessCode.SUCCESS, roomService.getRooms(track));
    }

    @PostMapping
    @Operation(summary = "모집방 생성",
            description = "선택한 주문 방식과 모집 조건으로 모집방을 만들고 방장의 주문을 결제 대기 상태로 저장합니다.",
            responses = @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201", description = "생성 성공", useReturnTypeSchema = true))
    public ResponseEntity<ApiResponse<RoomCreatedResponse>> createRoom(@Valid @RequestBody CreateRoomRequest request) {
        return ResponseEntity.status(SuccessCode.CREATED.getHttpStatus())
                .body(ApiResponse.success(SuccessCode.CREATED, roomService.createRoom(request)));
    }

    @GetMapping("/{roomId}")
    @Operation(summary = "모집방 상세 조회",
            description = "모집방 정보, 참여 인원, 표시용 음식값 합계와 1인 분담금을 반환합니다.")
    public ApiResponse<RoomDetailResponse> getRoomDetail(@PathVariable("roomId") Long roomId) {
        return ApiResponse.success(SuccessCode.SUCCESS, roomService.getRoomDetail(roomId));
    }

    @PostMapping("/{roomId}/orders")
    @Operation(summary = "모집방 참여",
            description = "고른 메뉴와 결제 수단으로 모집방에 참여합니다. 이 참여로 인원과 최소주문금액이 모두 채워지면 "
                    + "모집 완료로 바뀌고 참여자 전원이 결제 완료됩니다.",
            responses = @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201", description = "참여 성공", useReturnTypeSchema = true))
    public ResponseEntity<ApiResponse<JoinRoomResponse>> joinRoom(@PathVariable Long roomId,
                                                                  @Valid @RequestBody JoinRoomRequest request) {
        return ResponseEntity.status(SuccessCode.CREATED.getHttpStatus())
                .body(ApiResponse.success(SuccessCode.CREATED, roomService.joinRoom(roomId, request)));
    }

    @PatchMapping("/{roomId}/arrive")
    @Operation(summary = "배달 완료 전환",
            description = "모집 완료된 방을 배달 완료로 바꾸고 참여자별 픽업 코드를 반환합니다. 실제 배달 연동을 대신하며 발표 후 제거합니다.")
    public ApiResponse<ArriveRoomResponse> arriveRoom(@PathVariable Long roomId) {
        return ApiResponse.success(SuccessCode.SUCCESS, roomService.arriveRoom(roomId));
    }
}
