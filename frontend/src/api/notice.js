import { setTokens } from "@/api/tokenStorage";
import http from "@/api/http.js";

/**
 * 도움말 조회
 * return: { title, content }
 */
export async function getHelp() {
  const res = await http.get("/notice?type=HELP");
  return res.data.data;
}

/**
 * 공지사항 조회
 * return: { title, content }
 */
export async function getNotice() {
  const res = await http.get("/notice?type=NOTICE");
  return res.data.data;
}
