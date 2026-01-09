// src/stores/auth.js
import { defineStore } from "pinia";
import { getAccessToken, getRefreshToken, setTokens, clearTokens } from "@/api/tokenStorage";
import { login, refresh, logout} from "@/api/auth"; // auth.js는 DTO 방식으로 통일될 예정
import { me } from "@/api/user.js";

export const useAuthStore = defineStore("auth", {
    state: () => ({
        accessToken: getAccessToken(),     // localStorage -> state 초기화
        refreshToken: getRefreshToken(),
        user: JSON.parse(localStorage.getItem('user')) || null
    }),

    getters: {
        isLoggedIn: (state) => !!state.accessToken,
    },

    actions: {
        /**
         * DTO: { email, password }
         * 반환: { accessToken, refreshToken }
         */
        async login(dto) {
            const tokens = await login(dto);

            this.accessToken = tokens.accessToken;
            this.refreshToken = tokens.refreshToken;

            setTokens(tokens); // localStorage 동기화
            return tokens;
        },

        /**
         * DTO: { refreshToken }
         */
        async refresh(dto) {
            const target = dto?.refreshToken ?? this.refreshToken;
            if (!target) throw new Error("No refresh token");

            const tokens = await refresh({ refreshToken: target });

            this.accessToken = tokens.accessToken;
            this.refreshToken = tokens.refreshToken;

            setTokens(tokens);
            return tokens;
        },

        /**
         * DTO: { refreshToken }
         * - refresh revoke 요청 후 local 상태/스토리지 삭제
         */
        async logout(dto) {
            const target = dto?.refreshToken ?? this.refreshToken;

            try {
                if (target) {
                    await logout({ refreshToken: target });
                }
            } finally {
                this.accessToken = null;
                this.refreshToken = null;
                this.user = null;
                clearTokens();
            }
        },

        /**
         * /auth/me 붙일 때 사용
         */
        async fetchMe() {
            const user = await me();
            this.user = user;
            localStorage.setItem('user', JSON.stringify(user));
            return user;
        },

        persist: {
            enabled: true,           // Pinia 상태를 localStorage에 저장
            strategies: [
                {
                    key: "auth",         // 저장할 키 (localStorage에 auth로 저장됨)
                    storage: localStorage, // localStorage에 저장
                    paths: ["accessToken", "refreshToken", "user"], // persist할 state 속성
                },
            ],
        },
    },
});