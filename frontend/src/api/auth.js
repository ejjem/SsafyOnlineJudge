import axios from "axios";
import http from "@/api/http.js";

const plain = axios.create({ baseURL: "/api", timeout: 15000 });
/**
 * 로그인
 * dto: { email, password }
 * return: { accessToken, refreshToken }
 */
export async function login(dto) {
    const res = await plain.post("/auth/login", dto);
    return res.data.data; // { accessToken, refreshToken }
}

/**
 * 토큰 재발급
 * dto: { refreshToken }
 * return: { accessToken, refreshToken }
 */
export async function refresh(dto) {
    const res = await plain.post("/auth/refresh", dto);
    return res.data.data;
}

/**
 * 로그아웃
 * dto: { refreshToken }
 * return: (서버 응답에 data 없어도 됨)
 */
export async function logout(dto) {
    const res = await http.post("/auth/logout", dto);
    return res.data.data;
}
