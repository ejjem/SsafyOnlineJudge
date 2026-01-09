import axios from "axios";
import {
    getAccessToken,
    getRefreshToken,
    setTokens,
    clearTokens,
} from "@/api/tokenStorage";
import { refresh } from "@/api/auth";

/**
 * 일반 API용 (기존)
 */
const http = axios.create({
    baseURL: "/api",
    timeout: 15000,
});

// 요청마다 access 자동 첨부
http.interceptors.request.use((config) => {
    const token = getAccessToken();
    if (token) config.headers.Authorization = `Bearer ${token}`;
    return config;
});

let isRefreshing = false;
let pendingQueue = []; // refresh 중에 들어온 요청들 대기

function enqueue(cb) {
    pendingQueue.push(cb);
}
function flushQueue(newAccessToken) {
    pendingQueue.forEach((cb) => cb(newAccessToken));
    pendingQueue = [];
}

http.interceptors.response.use(
    (res) => res,
    async (error) => {
        const original = error.config;

        // 네트워크/서버 다운 등 config가 없을 수 있음
        if (!original) return Promise.reject(error);

        const status = error.response?.status;

        // 401이 아니면 그대로
        if (status !== 401) return Promise.reject(error);

        // 무한 재시도 방지 플래그
        if (original._retry) return Promise.reject(error);
        original._retry = true;

        // refresh 토큰이 없으면: "로그인 안 된 상태"로 판단 → 여기서 강제 로그아웃 처리
        const refreshToken = getRefreshToken();
        if (!refreshToken) {
            clearTokens();
            return Promise.reject(error);
        }

        // refresh 중이면 큐에 넣고, refresh 끝나면 재시도
        if (isRefreshing) {
            return new Promise((resolve) => {
                enqueue((newAccess) => {
                    original.headers.Authorization = `Bearer ${newAccess}`;
                    resolve(http(original));
                });
            });
        }

        // 지금 요청이 refresh를 수행
        isRefreshing = true;
        try {
            const tokens = await refresh({ refreshToken }); // { accessToken, refreshToken }
            setTokens(tokens);

            const newAccess = tokens.accessToken;

            // 대기중이던 요청들 재시도
            flushQueue(newAccess);

            // 원요청도 재시도
            original.headers.Authorization = `Bearer ${newAccess}`;
            return http(original);
        } catch (refreshErr) {
            clearTokens();
            pendingQueue = [];
            return Promise.reject(refreshErr);
        } finally {
            isRefreshing = false;
        }
    }
);

/**
 *  AI API용
 * - 동일한 인증/리프레시 로직
 * - timeout만 길게(예: 60초) 설정
 */
const aiHttp = axios.create({
    baseURL: "/api",
    timeout: 100000, // AI 응답이 길 수 있으니 넉넉히
});

// 요청마다 access 자동 첨부
aiHttp.interceptors.request.use((config) => {
    const token = getAccessToken();
    if (token) config.headers.Authorization = `Bearer ${token}`;
    return config;
});

let isRefreshingAI = false;
let pendingQueueAI = [];

function enqueueAI(cb) {
    pendingQueueAI.push(cb);
}
function flushQueueAI(newAccessToken) {
    pendingQueueAI.forEach((cb) => cb(newAccessToken));
    pendingQueueAI = [];
}

aiHttp.interceptors.response.use(
    (res) => res,
    async (error) => {
        const original = error.config;
        if (!original) return Promise.reject(error);

        const status = error.response?.status;
        if (status !== 401) return Promise.reject(error);

        if (original._retry) return Promise.reject(error);
        original._retry = true;

        const refreshToken = getRefreshToken();
        if (!refreshToken) {
            clearTokens();
            return Promise.reject(error);
        }

        if (isRefreshingAI) {
            return new Promise((resolve) => {
                enqueueAI((newAccess) => {
                    original.headers.Authorization = `Bearer ${newAccess}`;
                    resolve(aiHttp(original));
                });
            });
        }

        isRefreshingAI = true;
        try {
            const tokens = await refresh({ refreshToken });
            setTokens(tokens);

            const newAccess = tokens.accessToken;

            flushQueueAI(newAccess);

            original.headers.Authorization = `Bearer ${newAccess}`;
            return aiHttp(original);
        } catch (refreshErr) {
            clearTokens();
            pendingQueueAI = [];
            return Promise.reject(refreshErr);
        } finally {
            isRefreshingAI = false;
        }
    }
);

export { http, aiHttp };
export default http;
