package com.example.user.controller;

import com.example.user.dto.LoginUserDTO;
import com.example.user.dto.LoginUserResponseDTO;
import com.example.user.dto.SignupUserDTO;
import com.example.user.dto.UserApiResponse;
import com.example.user.entity.User;
import com.example.user.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// http://localhost:8095/api/user/

// 리퀘스트의 종류: GET, POST(Form), PUT(입력), DELETE(삭제), UPDATE(수정), ...
// method: GET, POST(Form), PUT(입력), DELETE(삭제), UPDATE(수정), ...

// 가장 먼저 리퀘스트를 받는 역할(UserController)

@RestController     //이 클래스를 RestController로 만듦 -> Response를 Json구조로 전달
@RequiredArgsConstructor        // priviate final로 선언된 멤버 필드를 자동 주입
@RequestMapping("/api/user") // http://127.0.0.1:8095/api/user
public class UserController {
    private final UserService userService;

    // healthCheck : 서버가 동작하는지 여부를 확인하기 위한 리퀘스트 처리부
    /**
     * 서버가 동작하는지 여부를 확인하기 위한 리퀘스트 처리부
     *
     * @return ResponseEntity : message에 동작중임을 알리는 내용이 전달된다.
     * */
    @GetMapping("/health") // http://localhost:8095/api/user/health
    public ResponseEntity<UserApiResponse<String>> healthCheck() { //() 받는 데이터가 없음.
        String res = "User 서비스가 동작중입니다.";
        //생성자
        UserApiResponse<String> apiResponse = new UserApiResponse<>(
        "success",
        res,
        null);
        //빌더패던
//        UserApiResponse<Object> apiResponse = UserApiResponse.builder()
//                .status("success")
//                .message(res)
//                .data(null)
//                .build();
        return ResponseEntity.ok(apiResponse); // response code : 200
    }

    // signup : 회원가입 리퀘스트 처리부
    /**
     * 회원가입 요청(request) 처리
     * param : SignupUserDTO signupDTO
     * 아래와 같이 JSON형태로 전달한다.
    * {
    *   "email" : "test@gmail.com",
    *   "password" : "1234",
    *   "nick_name : "홍길동"
    * }
    * */
    @PostMapping("/signup") // http://localhost:8095/api/user/signup
    public ResponseEntity<UserApiResponse<String>> signup(@RequestBody SignupUserDTO signupDTO) {
        try {
            // 이메일 정보가 누락되었다면 에러 코드를 반환한다.
            if (signupDTO.getEmail() == null || signupDTO.getEmail().isEmpty()) {
                UserApiResponse<String> response = new UserApiResponse<>(
                        "error",
                        "이메일은 필수 필드입니다.",
                        null
                ); // 클라이언트 에러메세지
                return ResponseEntity.badRequest().body(response);
            }

            // 비밀번호 정보가 누락되었다면 에러 코드를 반환한다.
            if (signupDTO.getPassword() == null || signupDTO.getPassword().isEmpty()) {
                UserApiResponse<String> response = new UserApiResponse<>(
                        "error",
                        "비밀번호는 필수 필드입니다.",
                        null
                ); // 클라이언트 에러메세지
                return ResponseEntity.badRequest().body(response);
            }

            // 닉네임 정보가 누락되었다면 에러 코드를 반환한다.
            if (signupDTO.getNickname() == null || signupDTO.getNickname().isEmpty()) {
                UserApiResponse<String> response = new UserApiResponse<>(
                        "error",
                        "닉네임은 필수 필드입니다.",
                        null
                ); // 클라이언트 에러메세지
                return ResponseEntity.badRequest().body(response);
            }


            // 누락된 정보가 없다면 회원가입 처리를 userService에게 처리하게하고 결과를 반환한다.
            User user = userService.signup(signupDTO);
            if (user.getEmail() != null && user.getNickname() != null) {
                UserApiResponse<String> response = new UserApiResponse<>(
                        "success",
                        "회원가입 성공",
                        null
                );
                return ResponseEntity.ok(response);
            }

            UserApiResponse<String> response = new UserApiResponse<>(
                    "error",
                    "회원가입 실패",
                    null
            );
            return ResponseEntity.internalServerError().body(response);

        } catch (IllegalArgumentException e) {
            UserApiResponse<String> response = new UserApiResponse<>(
                    "error",
                    "데이터베이스 저장중에 알 수 없는 에러가 발생했습니다.",
                    null
            );
            return ResponseEntity.internalServerError().body(response);
        }
    }

    // login : 로그인 리퀘스트 처리부
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginUserDTO loginUserDTO, HttpSession session){
        try {
            // loginUserDTO에 누락된 정보가 있는지 검사
            if(loginUserDTO.getEmail() == null || loginUserDTO.getEmail().isEmpty()){
                UserApiResponse<String> response = new UserApiResponse<>(
                        "error",
                        "이메일은 필수 입력필드입니다.",
                        null
                ); // 클라이언트 에러메세지
                return ResponseEntity.badRequest().body(response);
            }
            if (loginUserDTO.getPassword() == null || loginUserDTO.getPassword().isEmpty()) {
                UserApiResponse<String> response = new UserApiResponse<>(
                        "error",
                        "비밀번호는 필수 입력필드입니다.",
                        null
                ); // 클라이언트 에러메세지
                return ResponseEntity.badRequest().body(response);
            }

            LoginUserResponseDTO dto = userService.login(loginUserDTO);

            // Session 객체를 만들어서 서버와 클라이언트가 가짐
            session.setAttribute("loginUser", dto); // 로그인 처리
            
            
            // 실제 로그인 처리를 한 것은 아님. 사용자에게 보여주기
            UserApiResponse<LoginUserResponseDTO> response = new UserApiResponse<>(
                    "success",
                    "로그인 성공",
                    dto // data : dto
            );
            return ResponseEntity.ok(response);
            /*
             *    {
             *    "status":"success",
             *    "message":"로그인 처리가 되었습니다.",
             *    "data":{
             *               "id": 1,
             *               "email": test@xxxx.xxx
             *               "nickname": 아이유
             *           }
             * */

            // return ResponseEntity.ok(dto); //dto를 그대로 넣었을 때
            /*
            *{
            *     "id": 1,
            *     "email": test@xxxx.xxx
            *     "nickname": 아이유
            *}
            * */
        } catch (IllegalArgumentException e){
            UserApiResponse<String> response = new UserApiResponse<>(
                    "error",
                    e.getMessage(),
                    null
            );
            return ResponseEntity.internalServerError().body(response);
        } catch (Exception e){
            UserApiResponse<String> response = new UserApiResponse<>(
                    "error",
                    e.getMessage(),
                    null
            );
            return ResponseEntity.badRequest().body(response);
        }
    }

    // logout : 로그아웃 리퀘스트 처리부
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session){
        session.invalidate(); // 현재 사용자(스레드) session 클리어
        return ResponseEntity.ok(new UserApiResponse<>("success", "로그아웃 되었습니다.", null));
    }

    // session : 세션 확인(로그인 확인) 처리부
    // 로그인한 사용자만 접근 가능한 리퀘스트 테스트
    @GetMapping("/session")
    public ResponseEntity<?> checkSession(HttpSession session){
        LoginUserResponseDTO userDTO = (LoginUserResponseDTO)session.getAttribute("loginUser"); //Object로 반환해야 하는데 형식이 LoginUserResponseDTO로 되어있어서 앞에서 형변환해줌.
        if(userDTO == null) {
            // Http Error 401 : Unauthorized
            return ResponseEntity.status(401).body("로그인이 필요합니다.");
        }
        // 로그인 사용자
        String data = "사용자 데이터 : " + userDTO.getNickname() + "님, 반갑습니다.";
        return ResponseEntity.ok(new UserApiResponse<String>("success","로그인 사용자",data));
    }

    // session은 상태(state) 객체이다. <==> stateless
    // 배우기 쉽지만 보안취약..
    // stateless - 효율적, 서버 사이드 개발에 좋음

}
