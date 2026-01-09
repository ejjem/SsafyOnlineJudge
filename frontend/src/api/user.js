import axios from "axios";
import http from "@/api/http.js";

const plain = axios.create({ baseURL: "/api", timeout: 15000 });
/**
 * 내 정보 조회
 * Authorization 헤더는 http 인터셉터가 자동 첨부
 */
export async function me() {
    const res = await http.get("/user/me");
    return res.data.data;
}

/**
 * 이메일 중복 체크
 * param: email (string)
 * return: 서버 응답 (200이면 사용 가능, 409면 이미 사용 중)
 */
export async function checkEmail(email) {
    const res = await plain.get("/user/check-email", {
        params: { email },
    });
    return res.data.data;
}

/**
 * 회원가입
 * dto: { email, name, password }
 * return: 서버 응답 (data 없을 수도 있음)
 */
export async function signUp(dto) {
    const res = await plain.post("/user/signup", dto);
    return res.data.data;
}

/**
 * 회원가입
 * dto: { password, name }
 * return: 서버 응답 (data 없을 수도 있음)
 */
export async function updateUser(dto) {
    const res = await http.put("/user/profile", dto);
    return res.data;
}
