package com.example.user.service;

import com.example.user.dto.LoginUserDTO;
import com.example.user.dto.LoginUserResponseDTO;
import com.example.user.dto.SignupUserDTO;
import com.example.user.entity.User;
import com.example.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository; // 자동 주입(AutoWired)
    private final PasswordEncoder passwordEncoder; // 자동 주입(new사용x)

    @Transactional
    public User signup(SignupUserDTO signupDTO) {
        // 이메일 중복 체크
        if(userRepository.existsByEmail(signupDTO.getEmail())){
            // exception 발생시킴
            throw new IllegalArgumentException(signupDTO.getEmail() + "는 이미 존재하는 이메일입니다.");
        }
        // SignupUserDTO instance를 이용하여 User instance를 생성한다.
        User user = User.fromDTO(signupDTO);

        // 플레인 패스워드를 암호화된 패스워드(encPassword)로 변환
        String encPassword = passwordEncoder.encode(signupDTO.getPassword());
        user.setPassword(encPassword); // user instance에 암호화된 비밀번호로 다시 설정

        return userRepository.save(user); // JPA에 의해서 자동으로 테이블에 저장된다.(insert into 쿼리가 자동으로 만들어져서 전달됨)
        // insert into `users`(`email`, `password`, `nickname`)
        // values('test@gmail.com', '$2a$10$8.bChZimqb9deWL33wHnL.3uLV3tSZdi0zfg/loNKyCSHX6AN2N2m', '홍길동')

        //select id from users where email='test01@gmail.com' limit 1;
        //mysql로 날림. 1이면 정보 있음.
    }
    // 로그인 후
    // LoginUserResponseDTO의 정보(이메일, 닉네임)를 반환하겠다. void삭제
    public LoginUserResponseDTO login(LoginUserDTO loginUserDTO) {
        User user = userRepository.findByEmail(loginUserDTO.getEmail())
                .orElseThrow(()->new IllegalArgumentException(loginUserDTO.getEmail() + "사용자가 존재하지 않습니다."));
                // 이메일 데이터가 없을 경우(null) Exception 발생시킴.
                // findByEmail을 Optional로 감싸놨기 때문에 orElseTrow사용가능

        // 패스워드 검증
        boolean isEqual = passwordEncoder.matches(loginUserDTO.getPassword(), user.getPassword()); // user.getPassword : 암호화된 비밀번호
        if(!isEqual){
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }

        //LoginUserResponseDTO dto = User.toLoginUserResponse(user);
        //return dto;
        return User.toLoginUserResponse(user);
        // User 인스턴스를 LoginUserResponseDTO 인스턴스로 변환하여 반환한다.
    }
}
