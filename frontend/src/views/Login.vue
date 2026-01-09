<template>
  <div class="login-page">
    <div class="login-container">
      <header class="header">
        <h1 class="service-title">
          <span style="color: #3396F4;">SSAFY</span> Online Judge
        </h1>

        <!--
        <h1 class="service-title">
          <span style="color: #a0a0a0;">&lt;</span>
          SOJ
          <span style="color: #a0a0a0;">/&gt;</span>
        </h1>

        <h1 class="service-title">
          SO<span style="color: #00E676;">JU</span>
        </h1>
        -->

        <p class="service-subtitle">
          Solve Baekjoon problems with a synchronized Web IDE in a single view.
        </p>
      </header>

      <form @submit.prevent="handleLogin" class="login-form">
        <div class="input-group">
          <input
              id="email"
              v-model.trim="email"
              type="text"
              autocomplete="username"
              placeholder="이메일"
              class="clean-input"
              :disabled="loading"
          />
          <input
              id="password"
              v-model="password"
              type="password"
              autocomplete="current-password"
              placeholder="비밀번호"
              class="clean-input"
              :disabled="loading"
          />
        </div>

        <button type="submit" class="btn primary" :disabled="loading">
          {{ loading ? "로그인 중..." : "로그인" }}
        </button>

        <p v-if="errorMsg" class="error-msg">
          {{ errorMsg }}
        </p>

        <div class="sub-actions">
          <button
              type="button"
              class="link-text"
              @click="goToSignUp"
              :disabled="loading"
          >
            회원가입
          </button>

          <!-- 비밀번호 찾기 기능 임시 비활성화
          <span class="divider">|</span>
          <button
            type="button"
            class="link-text"
            :disabled="loading"
          >
            비밀번호 찾기
          </button>
          -->
        </div>

        <!-- OAuth 로그인 기능 임시 비활성화
        <div class="or-divider">
          <span>또는</span>
        </div>

        <div class="oauth-group">
          <button
            type="button"
            class="btn oauth github"
            :disabled="loading"
          >
            <span class="icon">🐙</span> GitHub 로그인
          </button>
          <button
            type="button"
            class="btn oauth google"
            :disabled="loading"
          >
            <span class="icon">G</span> Google 로그인
          </button>
        </div>
        -->
      </form>

      <!--
      <footer class="footer">
        <span>Want more features?</span>
        <button type="button" class="link-button highlight">
          Request a feature!
        </button>
      </footer>
      -->
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { useAuthStore } from "@/stores/auth";

const auth = useAuthStore();
const router = useRouter();
const email = ref("");
const password = ref("");
const loading = ref(false);
const errorMsg = ref("");

const handleLogin = async () => {
  errorMsg.value = "";
  if (!email.value || !password.value) {
    errorMsg.value = "이메일과 비밀번호를 입력해 주세요.";
    return;
  }

  loading.value = true;
  try {
    const { accessToken, refreshToken } = await auth.login({
      email: email.value,
      password: password.value,
    });

    if (!accessToken || !refreshToken) {
      throw new Error("토큰이 응답에 없습니다.");
    }

    // 유저 정보 저장
    await auth.fetchMe();

    router.push("/");
  } catch (err) {
    errorMsg.value =
        err?.response?.data?.message ||
        err?.message ||
        "로그인에 실패했습니다.";
    console.error(err);
  } finally {
    loading.value = false;
  }
};

const goToSignUp = () => {
  router.push("/signup");
};
</script>

<style scoped>
/* 1. 기본 설정 */
:global(body) {
  margin: 0;
  padding: 0;
  background-color: #1d1f22;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto,
  "Helvetica Neue", Arial, sans-serif;
}

.login-page {
  min-height: 100vh;
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #1d1f22;
  color: #f5f5f5;
  padding: 20px;
  box-sizing: border-box;
}

.login-container {
  width: 100%;
  max-width: 400px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

/* 2. 헤더 */
.header {
  text-align: center;
  margin-bottom: 40px;
}

.service-title {
  font-size: 42px;
  font-weight: 700;
  margin: 0;
  color: #ffffff;
  letter-spacing: -0.02em;
}

.service-subtitle {
  margin-top: 10px;
  font-size: 14px;
  color: #a0a0a0;
  white-space: nowrap;
}

/* 3. 폼 스타일 */
.login-form {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.input-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* 흰색 배경 입력창 스타일 */
.clean-input {
  width: 100%;
  height: 50px;
  padding: 0 16px;
  border-radius: 8px;
  border: 1px solid #ddd;
  background-color: #ffffff;
  color: #333333;
  font-size: 15px;
  box-sizing: border-box;
  transition: all 0.2s;
}

.clean-input::placeholder {
  color: #999;
}

.clean-input:focus {
  outline: none;
  border-color: #3ea6ff;
  box-shadow: 0 0 0 3px rgba(62, 166, 255, 0.2);
}

.clean-input:disabled {
  opacity: 0.7;
}

/* 버튼 공통 */
.btn {
  height: 50px;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
  border: none;
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  transition: background-color 0.2s, opacity 0.2s;
}

.btn:disabled {
  cursor: not-allowed;
  opacity: 0.7;
}

.btn.primary {
  background-color: #3ea6ff;
  color: #fff;
  margin-top: 8px;
}

.btn.primary:hover {
  background-color: #308cd6;
}

/* 에러 메시지 */
.error-msg {
  margin: 0;
  margin-top: 2px;
  color: #ff6b6b;
  font-size: 13px;
  text-align: center;
  line-height: 1.3;
}

/* 서브 액션 (회원가입 | 비번찾기) */
.sub-actions {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: #888;
}

.link-text {
  background: none;
  border: none;
  color: #bbb;
  cursor: pointer;
  font-size: inherit;
  padding: 0;
}

.link-text:hover {
  color: #fff;
  text-decoration: underline;
}

.link-text:disabled {
  cursor: not-allowed;
  opacity: 0.7;
}

.divider {
  color: #555;
  font-size: 10px;
}

/* 구분선 (또는) */
.or-divider {
  display: flex;
  align-items: center;
  margin: 10px 0;
  color: #666;
  font-size: 12px;
}

.or-divider::before,
.or-divider::after {
  content: "";
  flex: 1;
  height: 1px;
  background-color: #444;
}

.or-divider span {
  padding: 0 10px;
}

/* 4. OAuth 버튼 스타일 */
.oauth-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.btn.oauth {
  font-weight: 600;
  color: #fff;
}

.btn.oauth.github {
  background-color: #333;
}
.btn.oauth.github:hover {
  background-color: #444;
}

.btn.oauth.google {
  background-color: #ffffff;
  color: #333;
  border: 1px solid #ddd;
}
.btn.oauth.google:hover {
  background-color: #f1f1f1;
}

/* 반응형 미세 조정 */
@media (max-width: 600px) {
  .service-title {
    font-size: 32px;
  }
  .login-container {
    max-width: 100%;
  }
}
</style>