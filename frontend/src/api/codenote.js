import http from "@/api/http.js";

/**
 * 전체 코드 노트 조회
 * return: [{ problemId, title }, ...]
 */
export async function getCodeNoteDashboard() {
    const res = await http.get("/codenote");
    return res.data.data; // { accessToken, refreshToken }
}

/**
 * 코드 노트 생성
 * id: problemId
 */
export async function createCodeNote(id) {
    const res = await http.post(`/codenote/${id}`);
    return res.data.data; // { accessToken, refreshToken }
}

/**
 * 키워드 기반 코드 노트 검색
 * keyword: 검색어
 * return: [{ problemId, title }, ...]
 */
export async function getCodeNoteDashboardWithKeyword(keyword) {
    const res = await http.get("/codenote/search", {
        params: { keyword }
    });
    return res.data.data;
}

/**
 * 특정 번호 코드 노트 조회
 * return: { code, memo }
 */
export async function getCodeNote(problemId) {
    const res = await http.get(`/codenote/${problemId}`);
    return res.data.data;
}


/**
 * 업데이트
 * dto: { code, memo }
 * return: (서버 응답에 data 없어도 됨)
 */
export async function updateCodeNote(problemId, dto) {
    const res = await http.put(`/codenote/${problemId}`, dto);
    return res.data;
}