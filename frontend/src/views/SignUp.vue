<template>
  <div class="signup-page">
    <div class="signup-container">
      <header class="header">
        <h1 class="service-title">
          <span style="color: #3396F4;">SSAFY</span> Online Judge
        </h1>
        <p class="service-subtitle">
          Create your account to start solving problems.
        </p>
      </header>

      <!-- 회원가입 폼 -->
      <form @submit.prevent="handleSignup" class="signup-form">
        <!-- 이메일 + 중복 체크 -->
        <div class="input-group">
          <label class="field-label" for="email">이메일</label>
          <div class="email-row">
            <input
                id="email"
                v-model="email"
                type="email"
                autocomplete="email"
                placeholder="이메일 주소를 입력하세요"
                class="clean-input email-input"
                required
                :disabled="signingUp || checkingEmail"
            />
            <button
                type="button"
                class="btn small secondary"
                @click="handleCheckEmail"
                :disabled="checkingEmail || signingUp || !email"
            >
              {{ emailButtonLabel }}
            </button>
          </div>
        </div>

        <!-- 이름 -->
        <div class="input-group">
          <label class="field-label" for="name">이름</label>
          <input
              id="name"
              v-model="name"
              type="text"
              autocomplete="name"
              placeholder="이름을 입력하세요"
              class="clean-input"
              required
              :disabled="signingUp"
          />
        </div>

        <!-- 비밀번호 -->
        <div class="input-group">
          <label class="field-label" for="password">비밀번호</label>
          <input
              id="password"
              v-model="password"
              type="password"
              autocomplete="new-password"
              placeholder="비밀번호를 입력하세요"
              class="clean-input"
              required
              :disabled="signingUp"
          />
        </div>

        <!-- 비밀번호 재확인 -->
        <div class="input-group">
          <label class="field-label" for="passwordConfirm">비밀번호 재확인</label>
          <input
              id="passwordConfirm"
              v-model="passwordConfirm"
              type="password"
              autocomplete="new-password"
              placeholder="비밀번호를 한 번 더 입력하세요"
              class="clean-input"
              required
              :disabled="signingUp"
          />
        </div>

        <!-- 버튼 영역 -->
        <div class="action-row">
          <button
              type="submit"
              class="btn primary"
              :disabled="signingUp || checkingEmail || !emailChecked"
          >
            {{ signingUp ? "회원가입 중..." : "회원가입" }}
          </button>
          <button
              type="button"
              class="btn ghost"
              @click="handleCancel"
              :disabled="signingUp || checkingEmail"
          >
            취소
          </button>
        </div>
      </form>
    </div>

    <!-- =============================
         공통 Alert 모달 (alert() 대체)
         ============================= -->
    <teleport to="body">
      <div
          v-if="alertModal.open"
          class="alert-overlay"
          @click.self="closeAlert"
      >
        <div class="alert-modal" role="dialog" aria-modal="true" aria-labelledby="alertTitle">
          <div class="alert-top">
            <div class="alert-badge" :class="alertModal.type">
              {{ alertTypeLabel }}
            </div>
          </div>

          <h3 id="alertTitle" class="alert-title">
            {{ alertModal.title || "알림" }}
          </h3>

          <p class="alert-message" v-html="alertModal.message"></p>

          <div class="alert-actions">
            <button class="btn primary" type="button" @click="closeAlert">
              확인
            </button>
          </div>
        </div>
      </div>
    </teleport>
  </div>
</template>

<script setup>
import { ref, computed, watch, reactive, onBeforeUnmount } from "vue";
import { useRouter } from "vue-router";
import { checkEmail as apiCheckEmail, signUp as apiSignup } from "@/api/user";

const router = useRouter();

const email = ref("");
const name = ref("");
const password = ref("");
const passwordConfirm = ref("");

// 상태 플래그
const checkingEmail = ref(false);
const signingUp = ref(false);
const emailChecked = ref(false); // "이 이메일로 이미 중복 체크 통과함" 상태

// FE 이메일 형식 검사용 정규식
const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

// =============================
// 공통 Alert 모달 (alert() 대체)
// =============================
const alertModal = reactive({
  open: false,
  type: "info", // success | error | warning | info
  title: "알림",
  message: "",
});

let alertAfterClose = null; // 모달 닫힌 뒤 실행할 콜백(필요시)

const showAlert = (message, type = "info", title = "알림", afterClose) => {
  alertModal.open = true;
  alertModal.type = type;
  alertModal.title = title;
  alertModal.message = String(message || "");
  alertAfterClose = typeof afterClose === "function" ? afterClose : null;
};

const closeAlert = () => {
  alertModal.open = false;

  // 닫힘 이후 콜백 실행
  const fn = alertAfterClose;
  alertAfterClose = null;
  if (fn) fn();
};

const alertTypeLabel = computed(() => {
  switch (alertModal.type) {
    case "success":
      return "성공";
    case "error":
      return "오류";
    case "warning":
      return "주의";
    default:
      return "안내";
  }
});

// ESC로 닫기
const onKeydown = (e) => {
  if (!alertModal.open) return;
  if (e.key === "Escape") closeAlert();
};
window.addEventListener("keydown", onKeydown);
onBeforeUnmount(() => window.removeEventListener("keydown", onKeydown));

// 이메일 버튼 라벨: 중복 체크 / 확인 중... / 확인!
const emailButtonLabel = computed(() => {
  if (checkingEmail.value) return "확인 중...";
  if (emailChecked.value) return "확인!";
  return "중복 체크";
});

// 이메일 값이 바뀌면, 다시 중복 체크 필요
watch(email, () => {
  emailChecked.value = false;
});

const handleCheckEmail = async () => {
  if (!email.value) {
    showAlert("이메일을 먼저 입력해주세요.", "warning", "입력 확인");
    return;
  }

  // 프론트에서 선제적으로 형식 검사
  if (!emailPattern.test(email.value)) {
    showAlert("이메일 형식이 올바르지 않습니다.<br/>예: example@soj.com", "warning", "형식 오류");
    return;
  }

  emailChecked.value = false;
  checkingEmail.value = true;

  try {
    await apiCheckEmail(email.value);
    emailChecked.value = true;
    showAlert("사용 가능한 이메일입니다.", "success", "확인 완료");
  } catch (err) {
    emailChecked.value = false;

    const status = err?.response?.status;
    if (status === 409) {
      showAlert("이미 사용 중인 이메일입니다.", "error", "중복 이메일");
    } else if (status === 400) {
      showAlert(err?.response?.data?.message || "이메일 형식을 확인해주세요.", "warning", "요청 오류");
    } else {
      showAlert("이메일 중복 체크 중 오류가 발생했습니다.", "error", "서버 오류");
    }
    console.error("checkEmail error:", err);
  } finally {
    checkingEmail.value = false;
  }
};

const handleSignup = async () => {
  if (!email.value || !name.value || !password.value || !passwordConfirm.value) {
    showAlert("모든 필드를 입력해 주세요.", "warning", "입력 확인");
    return;
  }

  // 회원가입 시에도 형식 한 번 더 검증
  if (!emailPattern.test(email.value)) {
    showAlert("이메일 형식이 올바르지 않습니다.<br/>이메일을 다시 확인해 주세요.", "warning", "형식 오류");
    return;
  }

  if (!emailChecked.value) {
    showAlert("이메일 중복 체크를 먼저 진행해 주세요.", "warning", "확인 필요");
    return;
  }

  if (password.value !== passwordConfirm.value) {
    showAlert("비밀번호가 서로 일치하지 않습니다.", "warning", "입력 확인");
    return;
  }

  signingUp.value = true;
  try {
    await apiSignup({
      email: email.value,
      name: name.value,
      password: password.value,
    });

    showAlert(
        "회원가입이 완료되었습니다.<br/>로그인 페이지로 이동합니다.",
        "success",
        "완료",
        () => router.push("/login")
    );
  } catch (err) {
    const msg =
        err?.response?.data?.message ||
        err?.message ||
        "회원가입 중 오류가 발생했습니다.";
    showAlert(msg, "error", "회원가입 실패");
    console.error("signup error:", err);
  } finally {
    signingUp.value = false;
  }
};

const handleCancel = () => {
  email.value = "";
  name.value = "";
  password.value = "";
  passwordConfirm.value = "";
  emailChecked.value = false;
  router.push("/login");
};
</script>

<style scoped>
:global(body) {
  margin: 0;
  padding: 0;
  background-color: #1d1f22;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto,
  "Helvetica Neue", Arial, sans-serif;
}

.signup-page {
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

.signup-container {
  width: 100%;
  max-width: 400px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

/* 헤더 */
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

/* 폼 */
.signup-form {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.input-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.field-label {
  font-size: 13px;
  color: #cccccc;
}

/* 이메일 + 중복 체크 한 줄 배치 */
.email-row {
  display: flex;
  gap: 8px;
  align-items: center;
}

.email-input {
  flex: 1;
}

/* 공통 인풋 스타일 */
.clean-input {
  width: 100%;
  height: 48px;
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

/* 버튼 공통 */
.btn {
  height: 48px;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
  border: none;
  display: inline-flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  transition: background-color 0.2s, color 0.2s, border-color 0.2s,
  opacity 0.2s;
}

.btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

/* 이메일 중복 체크용 작은 버튼 */
.btn.small {
  height: 48px;
  padding: 0 14px;
  font-size: 13px;
  white-space: nowrap;
}

/* 메인 액션 버튼 */
.btn.primary {
  background-color: #3ea6ff;
  color: #fff;
  flex: 1;
}

.btn.primary:hover {
  background-color: #308cd6;
}

/* 서브(취소) 버튼 */
.btn.ghost {
  flex: 1;
  background-color: transparent;
  color: #dddddd;
  border: 1px solid #555;
}

.btn.ghost:hover {
  border-color: #777;
  background-color: rgba(255, 255, 255, 0.04);
}

/* 이메일 중복 체크 버튼 색 */
.btn.secondary {
  background-color: #2c2f33;
  color: #e0e0e0;
  border: 1px solid #555;
}

.btn.secondary:hover {
  background-color: #393d43;
}

/* 하단 액션 버튼 배치 */
.action-row {
  display: flex;
  gap: 10px;
  margin-top: 4px;
}

/* =============================
   Alert Modal Styles
   ============================= */
.alert-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.55);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  padding: 16px;
  box-sizing: border-box;
}

.alert-modal {
  width: 100%;
  max-width: 420px;
  background: #1f2328;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.45);
  padding: 18px 18px 16px;
  box-sizing: border-box;
}

.alert-top {
  display: flex;
  justify-content: flex-start;
  margin-bottom: 10px;
}

.alert-badge {
  font-size: 12px;
  font-weight: 800;
  padding: 6px 10px;
  border-radius: 999px;
  letter-spacing: -0.01em;
  border: 1px solid rgba(255, 255, 255, 0.12);
  color: #eaeaea;
  background: rgba(255, 255, 255, 0.06);
}

.alert-badge.success {
  border-color: rgba(62, 166, 255, 0.45);
  background: rgba(62, 166, 255, 0.12);
}
.alert-badge.error {
  border-color: rgba(255, 99, 99, 0.5);
  background: rgba(255, 99, 99, 0.12);
}
.alert-badge.warning {
  border-color: rgba(255, 196, 87, 0.55);
  background: rgba(255, 196, 87, 0.12);
}
.alert-badge.info {
  border-color: rgba(160, 160, 160, 0.35);
  background: rgba(160, 160, 160, 0.10);
}

.alert-title {
  margin: 0 0 8px;
  font-size: 18px;
  font-weight: 800;
  color: #ffffff;
}

.alert-message {
  margin: 0;
  font-size: 14px;
  line-height: 1.55;
  color: #d7d7d7;
  word-break: keep-all;
}

.alert-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* 반응형 */
@media (max-width: 600px) {
  .service-title {
    font-size: 32px;
  }
  .signup-container {
    max-width: 100%;
  }
  .service-subtitle {
    white-space: normal;
  }
}
</style>
