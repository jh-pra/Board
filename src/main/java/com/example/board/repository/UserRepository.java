package com.example.board.repository;
import com.example.board.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;//Crud및 페이지 정렬기능 자동 사용가능
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Date;
import java.util.Optional;//Null가능성이 있는 객체 사용시 필요
public interface UserRepository extends JpaRepository<User, Long>
//이 Repository는 User라는 엔티티를 다루며, 그 엔티티의 기본 키(id) 는 Long 타입이다.
{
    boolean existsByUsername(String username);
    Optional<User> findByUsername(String username);
    boolean existsByEmail(String email);
    @Query("SELECT u.username FROM User u WHERE u.email = :email")
    String findUsernameByEmail(@Param("email") String email);
}
