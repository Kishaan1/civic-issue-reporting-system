package com.project.civic.repository;

import com.project.civic.entity.ComplaintUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ComplaintUpdateRepository extends JpaRepository<ComplaintUpdate, Long> {
    List<ComplaintUpdate> findByComplaint_IdOrderByUpdatedAtAscIdAsc(Long complaintId);
    List<ComplaintUpdate> findTop15ByComplaint_User_IdOrderByUpdatedAtDescIdDesc(Long userId);
}
