package org.example.tallemalle_backend.recruit;

import jakarta.persistence.LockModeType;
import org.example.tallemalle_backend.recruit.model.Recruit;
import org.example.tallemalle_backend.recruit.model.RecruitStatus;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RecruitRepository extends JpaRepository<Recruit, Long> {
    @Query("SELECT r FROM Recruit r " +
            "JOIN FETCH r.owner " + // 1:1 관계인 owner는 유지 (페이징 가능)
            "WHERE r.startLat BETWEEN :swLat AND :neLat " +
            "AND r.startLng BETWEEN :swLng AND :neLng " +
            "AND r.status != :status")
    Slice<Recruit> findActiveRecruitsInBounds(
            @Param("swLat") Double swLat,
            @Param("swLng") Double swLng,
            @Param("neLat") Double neLat,
            @Param("neLng") Double neLng,
            @Param("status") RecruitStatus status, // 이 파라미터가 명시되어 있어야 합니다.
            Pageable pageable);

    // 시간 다 되고 인원이 꽉 찬 방 찾기 (FULL 상태이면서 출발 시간이 현재 이전)
    @Query("SELECT r FROM Recruit r WHERE r.status = 'FULL' AND r.departureTime <= :now")
    List<Recruit> findReadyToCall(@Param("now") LocalDateTime now);

    // 출발 시간 20분 초과한 미출발 방 찾기 (RECRUITING, FULL만 — CALLING은 운행 진행 중이므로 제외)
    @Query("SELECT r FROM Recruit r WHERE r.status IN ('RECRUITING', 'FULL', 'CALLING') AND r.departureTime <= :limitTime")
    List<Recruit> findExpiredRecruits(@Param("limitTime") LocalDateTime limitTime);

    // N+1 방지를 위한 Fetch Join 쿼리
    @Query("SELECT r FROM Recruit r JOIN FETCH r.owner")
    List<Recruit> findAllWithFetchJoin();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Recruit r where r.idx = :id")
    Optional<Recruit> findByIdWithPessimisticLock(@Param("id") Long id);
}
