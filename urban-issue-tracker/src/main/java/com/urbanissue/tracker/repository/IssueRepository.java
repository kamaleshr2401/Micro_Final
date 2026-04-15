// repository/IssueRepository.java

package com.urbanissue.tracker.repository;
 
import com.urbanissue.tracker.entity.Issue;

import com.urbanissue.tracker.enums.IssueStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
 
public interface IssueRepository extends JpaRepository<Issue, Long> {

    List<Issue> findByCitizenId(Long citizenId);

    List<Issue> findByEngineerId(Long engineerId);

    List<Issue> findByWardId(Long wardId);

    List<Issue> findByWardIdAndStatus(Long wardId, IssueStatus status);
 
    @Query("SELECT i FROM Issue i WHERE i.ward.id = :wardId AND (:status IS NULL OR i.status = :status)")

    List<Issue> findByWardIdAndOptionalStatus(@Param("wardId") Long wardId, @Param("status") IssueStatus status);
 
    @Query("SELECT i.status, COUNT(i) FROM Issue i GROUP BY i.status")

    List<Object[]> countByStatus();
 
    @Query("SELECT i.category.name, COUNT(i) FROM Issue i GROUP BY i.category.name")

    List<Object[]> countByCategory();
 
    @Query("SELECT i.ward.name, COUNT(i) FROM Issue i WHERE i.ward IS NOT NULL GROUP BY i.ward.name")

    List<Object[]> countByWard();
 
    @Query("SELECT MONTH(i.createdAt), COUNT(i) FROM Issue i WHERE YEAR(i.createdAt) = :year GROUP BY MONTH(i.createdAt)")

    List<Object[]> monthlyTrend(@Param("year") int year);
 
    @Query("SELECT i FROM Issue i WHERE i.latitude IS NOT NULL AND i.longitude IS NOT NULL AND (:wardId IS NULL OR i.ward.id = :wardId)")

    List<Issue> findForMap(@Param("wardId") Long wardId);
    
 // Add to your existing IssueRepository interface
    
 // For CSV report: filter by ward + date range + optional status

 @Query("""

     SELECT i FROM Issue i

     JOIN FETCH i.category

     JOIN FETCH i.citizen c

     LEFT JOIN FETCH i.engineer e

     JOIN FETCH i.ward w

     WHERE (:wardId IS NULL OR w.id = :wardId)

       AND (:status IS NULL OR i.status = :status)

       AND i.createdAt >= :startDate

       AND i.createdAt <= :endDate

     ORDER BY i.createdAt DESC

 """)

 List<Issue> findForReport(

     @Param("wardId")    Long wardId,

     @Param("status")    String status,

     @Param("startDate") LocalDateTime startDate,

     @Param("endDate")   LocalDateTime endDate

 );
  
 // For heatmap: count issues per ward (all statuses)

 @Query("""

     SELECT w.id, w.name, w.district,

            COUNT(i.id)                                        AS total,

            SUM(CASE WHEN i.status = 'RESOLVED' THEN 1 ELSE 0 END) AS resolved,

            SUM(CASE WHEN i.status = 'OPEN'     THEN 1 ELSE 0 END) AS open,

            SUM(CASE WHEN i.status = 'IN_PROGRESS' THEN 1 ELSE 0 END) AS inProgress

     FROM Ward w

     LEFT JOIN Issue i ON i.ward.id = w.id

     GROUP BY w.id, w.name, w.district

     ORDER BY total DESC

 """)

 List<Object[]> getWardHeatmapData();
  

}
 