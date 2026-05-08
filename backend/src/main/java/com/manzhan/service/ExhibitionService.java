package com.manzhan.service;

import com.manzhan.entity.Exhibition;
import com.manzhan.repository.ExhibitionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ExhibitionService {
    private final ExhibitionRepository exhibitionRepository;
    
    public List<Exhibition> findAll() {
        return exhibitionRepository.findAllByOrderByStartTimeDesc();
    }
    
    public List<Exhibition> findByStatus(String status) {
        return exhibitionRepository.findByStatusOrderByStartTimeDesc(status);
    }
    
    public Optional<Exhibition> findById(Long id) {
        return exhibitionRepository.findById(id);
    }
    
    public Exhibition save(Exhibition exhibition) {
        return exhibitionRepository.save(exhibition);
    }
    
    public boolean hasAvailableTickets(Long id, int quantity) {
        Exhibition exhibition = exhibitionRepository.findById(id).orElse(null);
        if (exhibition == null) return false;
        return (exhibition.getTotalTickets() - exhibition.getSoldTickets()) >= quantity;
    }
    
    public void updateSoldTickets(Long id, int quantity) {
        Exhibition exhibition = exhibitionRepository.findById(id).orElseThrow();
        exhibition.setSoldTickets(exhibition.getSoldTickets() + quantity);
        exhibitionRepository.save(exhibition);
    }
}
