package org.example.tallemalle_backend.notice;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.tallemalle_backend.notice.model.NoticeDto;
import org.example.tallemalle_backend.user.model.AuthUserDetails;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping("/notices")
@RestController
public class NoticeController {
    private final NoticeService noticeService;

    // 공지사항 작성
    @PostMapping
    public ResponseEntity createNotice(
            @AuthenticationPrincipal AuthUserDetails user,
            @Valid @RequestBody NoticeDto.CreateReq dto) {
        NoticeDto.CreateRes result = noticeService.createNotice(user, dto);
        return ResponseEntity.ok(result);
    }


    // 공지사항 수정
    @PatchMapping("/{idx}")
    public ResponseEntity updateNotice(
            @PathVariable Long idx,
            @AuthenticationPrincipal AuthUserDetails user,  // 수정 권한 확인
            @Valid @RequestBody NoticeDto.UpdateReq dto) {
        NoticeDto.DetailRes result = noticeService.updateNotice(idx, user, dto);
        return ResponseEntity.ok(result);
    }


    // 공지사항 삭제
    @DeleteMapping("/{idx}")
    public ResponseEntity deleteNotice(
            @PathVariable Long idx,
            @AuthenticationPrincipal AuthUserDetails user) {  // 삭제 권한 확인
        noticeService.deleteNotice(idx, user);
        return ResponseEntity.ok(idx + "번 공지사항이 삭제 완료 되었습니다.");
    }


    // 공지사항 목록 조회 (Slice 페이징 조회)
    @GetMapping
    public ResponseEntity getNotices(@PageableDefault(size = 10) Pageable pageable) {
        Slice<NoticeDto.ListRes> result = noticeService.getNotices(pageable);
        return ResponseEntity.ok(result);
    }


    // 공지사항 상세 조회 (단건 조회)
    @GetMapping("/{idx}")
    public ResponseEntity getNotice(@PathVariable Long idx) {
        NoticeDto.DetailRes result = noticeService.getNotice(idx);
        return ResponseEntity.ok(result);
    }
}