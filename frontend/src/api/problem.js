import { setTokens } from "@/api/tokenStorage";
import http from "@/api/http.js";

/**
 * 랜덤 문제 번호 생성
 * dto: { tier, algo }
 * return: { problemId }
 */
export async function getRandomProblem(dto) {
    const res = await http.get("/problem/random", {params:dto});
    return res.data.data; // { problemId }
}

/**
 * 문제 크롤링
 * id: problemId
 */
export async function createProblem(id) {
    const res = await http.get(`/problem/${id}`);
    return res.data.data;
}