
package com.example.demo.service.impl; 

import com.example.demo.dto.stats.RevenueDataPointDTO;
import com.example.demo.dto.stats.StatsDTO;
import com.example.demo.repository.OrderRepository;
import com.example.demo.service.StatsService; 
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service 
@RequiredArgsConstructor 
@Transactional(readOnly = true) 
public class StatsServiceImpl implements StatsService { 

    private static final Logger logger = LoggerFactory.getLogger(StatsServiceImpl.class); 

    private final OrderRepository orderRepository;
    
    
    

    @Override 
    public StatsDTO getBasicStats(LocalDate startDate, LocalDate endDate) {
        logger.info("Fetching basic stats from {} to {}", startDate, endDate);

        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            logger.error("Invalid date range provided for getBasicStats: start={}, end={}", startDate, endDate);
            throw new IllegalArgumentException("Ngày bắt đầu và ngày kết thúc không hợp lệ.");
        }

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        
        long totalOrders = orderRepository.countOrdersBetweenDates(startDateTime, endDateTime);
        BigDecimal totalRevenue = orderRepository.sumTotalAmountBetweenDates(startDateTime, endDateTime);

        StatsDTO stats = new StatsDTO();
        stats.setTotalOrders(totalOrders);
        stats.setTotalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO); 

        
        

        logger.info("Basic stats result for {} to {}: {}", startDate, endDate, stats);
        return stats;
    }

    @Override 
    public StatsDTO getTodayStats() {
        LocalDate today = LocalDate.now();
        logger.info("Fetching stats for today ({})", today);
        
        return getBasicStats(today, today);
    }

    @Override 
    public StatsDTO getLast7DaysStats() {
        LocalDate today = LocalDate.now();
        LocalDate sevenDaysAgo = today.minusDays(6); 
        logger.info("Fetching stats for the last 7 days ({} to {})", sevenDaysAgo, today);
        return getBasicStats(sevenDaysAgo, today);
    }

    @Override 
    public StatsDTO getCurrentMonthStats() {
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);
        
        logger.info("Fetching stats for the current month ({} to {})", firstDayOfMonth, today);
        
        return getBasicStats(firstDayOfMonth, today);

        
        
        
        
    }

    @Override 
    public List<RevenueDataPointDTO> getRevenueOverTime(LocalDate startDate, LocalDate endDate) {
        logger.info("Fetching daily revenue data points from {} to {}", startDate, endDate);

        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            logger.error("Invalid date range provided for getRevenueOverTime: start={}, end={}", startDate, endDate);
            throw new IllegalArgumentException("Ngày bắt đầu và ngày kết thúc không hợp lệ.");
        }

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        
        List<Object[]> results = orderRepository.findDailyRevenueBetweenDates(startDateTime, endDateTime);
        logger.debug("Raw daily revenue results count: {}", results.size());

        
        Map<LocalDate, BigDecimal> revenueMap = results.stream()
                .filter(record -> record != null && record.length >= 2 && record[0] != null && record[1] instanceof BigDecimal) 
                .collect(Collectors.toMap(
                        record -> {
                            
                            Object dateObject = record[0];
                            if (dateObject instanceof java.sql.Date sqlDate) {
                                return sqlDate.toLocalDate();
                            } else if (dateObject instanceof java.sql.Timestamp sqlTimestamp) {
                                return sqlTimestamp.toLocalDateTime().toLocalDate();
                            } else if (dateObject instanceof LocalDate localDate){ 
                                return localDate;
                            }
                            
                            logger.error("Unexpected date type returned from repository for revenue data: {}", dateObject.getClass().getName());
                            
                            
                            throw new IllegalStateException("Unexpected date type in daily revenue query result: " + dateObject.getClass().getName());
                        },
                        record -> (BigDecimal) record[1], 
                        (revenue1, revenue2) -> revenue1.add(revenue2) 
                ));
        logger.debug("Revenue map created with {} entries.", revenueMap.size());

        List<RevenueDataPointDTO> revenueDataPoints = new ArrayList<>();
        long numberOfDays = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        logger.debug("Generating revenue data points for {} days.", numberOfDays);

        
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            
            BigDecimal dailyRevenue = revenueMap.getOrDefault(date, BigDecimal.ZERO);
            revenueDataPoints.add(new RevenueDataPointDTO(date, dailyRevenue));
        }

        
        if (revenueDataPoints.size() != numberOfDays) {
            logger.warn("Mismatch in expected number of data points ({}) and generated points ({}). Check date iteration logic.", numberOfDays, revenueDataPoints.size());
        }

        logger.info("Generated {} revenue data points for the period {} to {}", revenueDataPoints.size(), startDate, endDate);
        return revenueDataPoints;
    }
}