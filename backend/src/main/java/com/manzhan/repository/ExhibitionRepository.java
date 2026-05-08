package com.manzhan.repository;

import com.manzhan.entity.Exhibition;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExhibitionRepository extends JpaRepository<Exhibition, Long> {
    List<Exhibition> findByStatusOrderByStartTimeDesc(String status);
    List<Exhibition> findAllByOrderByStartTimeDesc();
}
