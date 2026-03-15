package com.expensemanager.repository;

import com.expensemanager.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    List<Member> findByGroupId(Long groupId);
    boolean existsByGroupIdAndEmail(Long groupId, String email);
}
