package com.euphorie.user.mapper;


import java.util.List;

import org.springframework.stereotype.Component;

import com.euphorie.jwt_commun.dto.JwtPayloadDto;
import com.euphorie.user.dto.UserResponseDto;
import com.euphorie.user.entity.User;

@Component
public class UserMapper {


    public UserResponseDto toDto(User user) {
        return UserResponseDto.builder()
        .id(user.getId())
        .email(user.getEmail())
        .githubPseudo(
            user.getGithubPseudo() != null 
            ? 
            user.getGithubPseudo()
            :
            String.join(" ", user.getEmail().split("@")[0].split("\\."))
        )
        .build();
    }

    public JwtPayloadDto toJwtPayloadDto(UserResponseDto dto) {
        return new JwtPayloadDto(
            dto.getId().toString(),
            dto.getEmail(),
            dto.getGithubPseudo(),
            List.of()
        );
    }

} 