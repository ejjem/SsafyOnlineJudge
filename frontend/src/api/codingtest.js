import { setTokens } from "@/api/tokenStorage";
import http from "@/api/http.js";

/**
 * 코드 노트 생성 요청
 * dto: {
      title,
      startTime,
      examDuration,
      problemCount,
      problems: {
        tier,
        algo
      }
    };
 * return: [{ problemId, title }, ...]
 */
export async function createCodingTestRequest(dto) {
  const res = await http.post("/codingtest", dto);
  return res.data.data; // { accessToken, refreshToken }
}

/**
 * 전체 코딩테스트 조회
 * return: [{ title, startTime, examDuration, progress, accessCode }, ...]
 */
export async function getCodingTestDashboard() {
  const res = await http.get("/codingtest");
  return res.data.data;
}

export async function getCodingTest(accessCode) {
  const res = await http.get(`/codingtest/${accessCode}`);
  return res.data;
}

export async function updateCodingTest(dto) {
  const res = await http.patch("/codingtest", dto);
  return res.data;
}