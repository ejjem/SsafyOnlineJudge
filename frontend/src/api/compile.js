import http from "@/api/http.js";

/**
 * 코드 컴파일
 * dto: { code, stdin }
 * return : string
 */
export async function compileCode(dto) {
    const res = await http.post('/compile', dto);
    return res.data;
}
