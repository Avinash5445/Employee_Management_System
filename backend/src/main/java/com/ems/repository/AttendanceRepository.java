package com.ems.repository;

import com.ems.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findByUserIdAndWorkDate(Long userId, LocalDate date);

    List<Attendance> findByUserIdAndWorkDateBetweenOrderByWorkDateDesc(Long userId, LocalDate from, LocalDate to);

    @Query("select a from Attendance a join fetch a.user u where a.workDate = :date order by u.fullName")
    List<Attendance> findAllByDate(@Param("date") LocalDate date);

    @Query("select a from Attendance a join fetch a.user u where a.workDate = :date and u.manager.id = :managerId order by u.fullName")
    List<Attendance> findByDateAndManager(@Param("date") LocalDate date, @Param("managerId") Long managerId);
}
