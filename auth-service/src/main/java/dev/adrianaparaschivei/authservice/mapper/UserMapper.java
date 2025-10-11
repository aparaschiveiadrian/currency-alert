package dev.adrianaparaschivei.authservice.mapper;

import dev.adrianaparaschivei.authservice.model.dto.AuthenticationResponseDto;
import dev.adrianaparaschivei.authservice.model.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
  AuthenticationResponseDto toDto(User user);
  AuthenticationResponseDto toTokenDto(String token);
}
