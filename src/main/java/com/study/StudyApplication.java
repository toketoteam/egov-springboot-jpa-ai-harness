package com.study;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

// 회사: EgovBootApplication (+ @ComponentScan/@EntityScan/@EnableJpaRepositories 로 범위 지정)
// 여기: 이 클래스의 패키지(com.study) 아래를 전부 자동 스캔하므로 생략 가능
@EnableJpaAuditing          // BaseTimeEntity 의 created_at / updated_at 자동 입력 스위치
@SpringBootApplication
public class StudyApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudyApplication.class, args);
    }
}
