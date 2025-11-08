package com.example.user.repository;

import com.example.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// <User, Long> - entity명, Class id의 데이터타입
// Query를 전송함 -> mySQL에 selet * from user(예시) 같은 내용을 전송해주는 역할..
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email); // email 정보를 주어 해당 사용자를 찾는 함수
    boolean existsByEmail(String email); // 있는지 없는지 true false만 반환

}
