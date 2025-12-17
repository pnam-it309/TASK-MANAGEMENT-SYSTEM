package com.example.userservice.model.dto;

import com.example.userservice.model.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String avatarUrl;
    private User.UserRole role;
    private String timezone;
    private LocalTime workingHoursStart;
    private LocalTime workingHoursEnd;
    private User.UserStatus status;
    private Date createdAt;
    private Date updatedAt;

    public static UserDTO fromEntity(User user) {
        return new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getAvatarUrl(),
                user.getRole(),
                user.getTimezone(),
                user.getWorkingHoursStart(),
                user.getWorkingHoursEnd(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
