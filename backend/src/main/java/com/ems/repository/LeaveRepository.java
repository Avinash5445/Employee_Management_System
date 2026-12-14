package com.ems.repository;

import com.ems.entity.LeaveRequest;
import com.ems.entity.LeaveStatus;
import com.ems.entity.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface LeaveRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    @Query("select l from LeaveRequest l join fetch l.employee e where l.status = :status order by l.createdAt")
    List<LeaveRequest> findAllByStatus(@Param("status") LeaveStatus status);

    @Query("select l from LeaveRequest l join fetch l.employee e where l.status = :status and e.manager.id = :managerId order by l.createdAt")
    List<LeaveRequest> findByStatusAndManager(@Param("status") LeaveStatus status, @Param("managerId") Long managerId);

    @Query("select count(l) > 0 from LeaveRequest l where l.employee.id = :eid and l.status in :statuses "
            + "and l.startDate <= :end and l.endDate >= :start")
    boolean existsOverlap(@Param("eid") Long employeeId, @Param("statuses") Collection<LeaveStatus> statuses,
                          @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("select l from LeaveRequest l where l.employee.id = :eid and l.type = :type and l.status = :status "
            + "and l.startDate <= :end and l.endDate >= :start")
    List<LeaveRequest> findOverlapping(@Param("eid") Long employeeId, @Param("type") LeaveType type,
                                       @Param("status") LeaveStatus status,
                                       @Param("start") LocalDate start, @Param("end") LocalDate end);
}
