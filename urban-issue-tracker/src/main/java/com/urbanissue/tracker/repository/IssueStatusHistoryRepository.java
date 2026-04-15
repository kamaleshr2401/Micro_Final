// repository/IssueStatusHistoryRepository.java

package com.urbanissue.tracker.repository;
 
import com.urbanissue.tracker.entity.IssueStatusHistory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
 
public interface IssueStatusHistoryRepository extends JpaRepository<IssueStatusHistory, Long> {

    List<IssueStatusHistory> findByIssueIdOrderByChangedAtAsc(Long issueId);

}
 