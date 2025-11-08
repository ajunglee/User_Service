package com.example.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
// 어떤 데이터를 받는지 모를 때 <T>로 작성해둠 : 제네릭 클래스
public class UserApiResponse<T> {
    private String status; // 성공("success") 또는 에러("error")
    private String message; // 성공 또는 에러에 대한 부가 메세지를 전송
    private T data; // T형식의 데이터 // 전송할 데이터 오브젝트

//    public UserApiResponse(String a, String b, T c){
//        status = a;
//        message = b;
//        data = c;
//    } -> AllArgsConstructor로 자동생성
}
