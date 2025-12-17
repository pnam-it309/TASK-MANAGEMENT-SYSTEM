package com.example.analyticsservice.client;

import com.example.analyticsservice.dto.user.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = "user-service")
public interface UserServiceClient {
    
    @GetMapping("/api/users/{id}")
    UserDto getUserById(@PathVariable("id") Long id);
    
    @GetMapping("/api/users/team/{teamId}")
    List<UserDto> getUsersByTeam(@PathVariable("teamId") Long teamId);
    
    @GetMapping("/api/users/active")
    List<UserDto> getActiveUsers();
    
    @GetMapping("/api/users/stats")
    Map<String, Object> getUserActivityStats(
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate
    );
}
