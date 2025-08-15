package com.example.demo.controller.admin;


import com.example.demo.dto.stats.RevenueDataPointDTO;
import com.example.demo.dto.stats.StatsDTO;
import com.example.demo.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat; 
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate; 
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/admin/stats") 
@RequiredArgsConstructor

public class AdminStatsController {

    private final StatsService statsService;

    
    
    
    @GetMapping("/basic")
    public ResponseEntity<StatsDTO> getBasicStats(
            @RequestParam(name = "startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(name = "endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        
        if (startDate.isAfter(endDate)) {
            
            
            
            return ResponseEntity.ok(new StatsDTO(0, java.math.BigDecimal.ZERO));
        }

        StatsDTO stats = statsService.getBasicStats(startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    
    
    @GetMapping("/today")
    public ResponseEntity<StatsDTO> getTodayStats() {
        StatsDTO stats = statsService.getTodayStats();
        return ResponseEntity.ok(stats);
    }

    
    
    @GetMapping("/last7days")
    public ResponseEntity<StatsDTO> getLast7DaysStats() {
        StatsDTO stats = statsService.getLast7DaysStats();
        return ResponseEntity.ok(stats);
    }

    
    
    @GetMapping("/current-month")
    public ResponseEntity<StatsDTO> getCurrentMonthStats() {
        StatsDTO stats = statsService.getCurrentMonthStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/revenue-over-time")
    public ResponseEntity<List<RevenueDataPointDTO>> getRevenueOverTime(
            @RequestParam(name = "startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(name = "endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        if (startDate.isAfter(endDate)) {
            
            
            return ResponseEntity.ok(new ArrayList<>()); 
        }
        List<RevenueDataPointDTO> data = statsService.getRevenueOverTime(startDate, endDate);
        return ResponseEntity.ok(data);
    }
}