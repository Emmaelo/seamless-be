package com.northwest.seamless.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.northwest.seamless.entity.leave.LeaveEntity;

@Repository
public interface LeaveEntityRepository extends JpaRepository<LeaveEntity, Integer>,JpaSpecificationExecutor<LeaveEntity> {

        List<LeaveEntity> findByStaffIdAndYear(String staffId, String year);

        Optional<LeaveEntity> findByStaffIdAndYearAndLeaveNameAndApprovedTrue(String staffId, String year,
                        String leaveName);

        Optional<LeaveEntity> findByLeaveNameAndStaffIdAndYear(String leaveName, String staffId, String year);

        @Query("SELECT l FROM LeaveEntity l " +
                        "WHERE l.year = :year " +
                        "AND l.relieverId = :staffId")
        List<LeaveEntity> findLeavesByRelieverId(
                        @Param("staffId") String staffId,
                        @Param("year") String year);



        @Query("SELECT l FROM LeaveEntity l " +
                        "WHERE l.year = :year " +
                        "AND l.lineManagerId = :staffId")
        List<LeaveEntity> findLeavesByLineManagerId(
                        @Param("staffId") String staffId,
                        @Param("year") String year);
}
