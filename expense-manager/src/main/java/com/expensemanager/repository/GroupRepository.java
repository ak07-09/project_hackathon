package com.expensemanager.repository;

import com.expensemanager.model.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {

    @Query("SELECT g FROM Group g LEFT JOIN FETCH g.members LEFT JOIN FETCH g.expenses")
    List<Group> findAllWithDetails();

    @Query("SELECT g FROM Group g WHERE g.category = :category")
    List<Group> findByCategory(Group.GroupCategory category);
}
