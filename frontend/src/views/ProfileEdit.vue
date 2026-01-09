<template>
  <div class="profile-edit-page">
    <AppHeader @go-to-profile-edit="editProfileAlert" :userName="originalName" />

    <div class="main-container">
      <AppSidebar />

      <div class="content-area">
        <div class="profile-container">
          <h2 class="section-title">회원 정보 수정</h2>

          <div class="success-message" :class="{ show: showSuccessMessage }">
            ✓ 회원 정보가 성공적으로 수정되었습니다.
          </div>

          <div class="form-group">
            <label class="form-label">이메일</label>
            <input type="email" class="form-input" :value="userEmail" disabled />
            <p class="info-text">이메일은 변경할 수 없습니다.</p>
          </div>

          <div class="form-group">
            <label class="form-label">비밀번호 *</label>
            <input
                type="password"
                class="form-input"
                v-model="passwordInput"
                placeholder="비밀번호를 입력하세요"
            />
            <p class="info-text">비밀번호를 입력하세요.</p>
          </div>

          <div class="form-group">
            <label class="form-label">이름 *</label>
            <input
                type="text"
                class="form-input"
                v-model="nameInput"
                placeholder="이름을 입력하세요"
            />
            <p class="info-text">이름을 입력하세요.</p>
          </div>

          <div class="button-group">
            <button class="btn-large btn-cancel" @click="goBack">취소</button>
            <button class="btn-large btn-primary" @click="saveProfile">저장</button>
          </div>
        </div>
      </div>
    </div>

    <!-- ===== Custom Alert / Confirm Modal (SubmitModal 스타일) ===== -->
    <div v-if="uiModal.open" class="modal-backdrop" @mousedown.self="onBackdrop">
      <div
          class="submit-modal"
          role="dialog"
          aria-modal="true"
          :aria-label="uiModal.title"
      >
        <div class="submit-modal-header">
          <h3 class="submit-title">{{ uiModal.title }}</h3>
          <button class="submit-close" @click="closeUiModal">✕</button>
        </div>

        <p class="submit-subtitle" v-html="uiModal.message"></p>

        <div class="submit-actions">
          <!-- confirm 모드일 때 -->
          <template v-if="uiModal.type === 'confirm'">
            <button class="submit-action cancel" @click="handleCancel">
              {{ uiModal.cancelText }}
            </button>
            <button class="submit-action confirm" @click="handleConfirm">
              {{ uiModal.confirmText }}
            </button>
          </template>

          <!-- alert 모드일 때 -->
          <template v-else>
            <button class="submit-action confirm" @click="handleConfirm">
              확인
            </button>
          </template>
        </div>
      </div>
    </div>
    <!-- ===== /Custom Modal ===== -->
  </div>
</template>

<script>
import { defineComponent, ref, computed } from "vue";
import { useRouter } from "vue-router";
import { useAuthStore } from "@/stores/auth";
import AppHeader from "../components/Header.vue";
import AppSidebar from "../components/Sidebar.vue";
import { updateUser as apiUpdateUser } from "@/api/user";

export default defineComponent({
  name: "ProfileEdit",
  components: {
    AppHeader,
    AppSidebar,
  },
  setup() {
    const auth = useAuthStore();
    const router = useRouter();

    // 상태 (데이터)
    const passwordInput = ref("");
    const nameInput = ref(auth.user?.name);
    const originalName = computed(() => auth.user?.name);
    const showSuccessMessage = ref(false);
    const userEmail = ref(auth.user?.email);

    // ===== Custom Alert / Confirm State =====
    const uiModal = ref({
      open: false,
      type: "alert", // 'alert' | 'confirm'
      title: "안내",
      message: "",
      confirmText: "확인",
      cancelText: "취소",
      // 내부 콜백(기능 유지를 위해)
      onConfirm: null,
      onCancel: null,
      closeOnBackdrop: true,
    });

    const nl2br = (s) => String(s ?? "").replaceAll("\n", "<br>");

    const showAlert = ({ title = "안내", message = "" } = {}) => {
      uiModal.value = {
        open: true,
        type: "alert",
        title,
        message: nl2br(message),
        confirmText: "확인",
        cancelText: "취소",
        onConfirm: null,
        onCancel: null,
        closeOnBackdrop: true,
      };
    };

    const showConfirm = ({
                           title = "확인",
                           message = "",
                           confirmText = "확인",
                           cancelText = "취소",
                           onConfirm,
                           onCancel,
                           closeOnBackdrop = true,
                         } = {}) => {
      uiModal.value = {
        open: true,
        type: "confirm",
        title,
        message: nl2br(message),
        confirmText,
        cancelText,
        onConfirm: typeof onConfirm === "function" ? onConfirm : null,
        onCancel: typeof onCancel === "function" ? onCancel : null,
        closeOnBackdrop,
      };
    };

    const closeUiModal = () => {
      uiModal.value.open = false;
    };

    const handleConfirm = async () => {
      const fn = uiModal.value.onConfirm;
      closeUiModal();
      if (fn) await fn();
    };

    const handleCancel = async () => {
      const fn = uiModal.value.onCancel;
      closeUiModal();
      if (fn) await fn();
    };

    const onBackdrop = () => {
      if (uiModal.value.closeOnBackdrop) closeUiModal();
    };
    // ===== /Custom Alert / Confirm =====

    // 메서드 (로직)
    const editProfileAlert = () => {
      // alert('이미 회원 정보 수정 페이지에 있습니다.');
      showAlert({
        title: "안내",
        message: "이미 회원 정보 수정 페이지에 있습니다.",
      });
    };

    const goBack = () => {
      // 변경 사항이 있는지 확인하는 로직 추가 가능
      if (nameInput.value !== originalName.value) {
        // if (!confirm('변경사항이 저장되지 않을 수 있습니다. 취소하시겠습니까?')) return;
        showConfirm({
          title: "확인",
          message: "변경사항이 저장되지 않을 수 있습니다.\n취소하시겠습니까?",
          confirmText: "네, 취소할게요",
          cancelText: "아니요",
          onConfirm: () => router.push("/"),
        });
        return;
      }
      router.push("/"); // 대시보드로 돌아가기
    };

    const saveProfile = async () => {
      const name = (nameInput.value ?? "").trim();
      const password = passwordInput.value === "" ? null : passwordInput.value.trim();

      // 이름이 비어있는 경우
      if (name === "") {
        // alert('이름을 입력해주세요.');
        showAlert({ title: "안내", message: "이름을 입력해주세요." });
        return;
      }

      // 이름이 너무 짧은 경우
      if (name.length < 2) {
        // alert('이름은 최소 2자 이상이어야 합니다.');
        showAlert({ title: "안내", message: "이름은 최소 2자 이상이어야 합니다." });
        return;
      }

      try {
        // 서버에 데이터 전송
        const res = await apiUpdateUser({ password, name });

        // 성공 시 처리
        if (res.message) {
          showSuccessMessage.value = true;
          await auth.fetchMe();

          // 2초 후 성공 메시지 숨김
          setTimeout(() => {
            showSuccessMessage.value = false;
          }, 3000);

          // alert(`회원 정보가 수정되었습니다.`);
          showAlert({ title: "완료", message: "회원 정보가 수정되었습니다." });

          passwordInput.value = "";
          nameInput.value = originalName.value;
        } else {
          throw new Error("서버 응답 오류");
        }
      } catch (error) {
        // alert('정보 저장에 실패했습니다. 다시 시도해주세요.');
        showAlert({
          title: "오류",
          message: "정보 저장에 실패했습니다.\n다시 시도해주세요.",
        });
        console.error("Error saving profile:", error);

        showSuccessMessage.value = false;
      }
    };

    return {
      passwordInput,
      nameInput,
      originalName,
      showSuccessMessage,
      userEmail,

      // header click
      editProfileAlert,

      // actions
      goBack,
      saveProfile,

      // modal
      uiModal,
      closeUiModal,
      handleConfirm,
      handleCancel,
      onBackdrop,
    };
  },
});
</script>

<style scoped>
/* ===== 기존 스타일 ===== */
.dashboard-page,
.profile-edit-page {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.main-container {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.content-area {
  flex: 1;
  padding: 30px;
  overflow-y: auto;
  background-color: white;
  display: flex;
  justify-content: center;
  align-items: flex-start;
}

.profile-container {
  width: 100%;
  max-width: 600px;
  margin-top: 20px;
}

.section-title {
  font-size: 20px;
  color: #2c3e50;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #3498db;
}

.form-group {
  margin-bottom: 25px;
}

.form-label {
  display: block;
  font-size: 15px;
  color: #2c3e50;
  font-weight: 500;
  margin-bottom: 8px;
}

.form-input {
  width: 100%;
  padding: 12px 15px;
  font-size: 15px;
  border: 2px solid #dcdde1;
  border-radius: 6px;
  transition: all 0.3s;
  font-family: "Segoe UI", Toto, sans-serif;
}

.form-input:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1);
}

.form-input:disabled {
  background-color: #f8f9fa;
  color: #7f8c8d;
  cursor: not-allowed;
}

.info-text {
  font-size: 13px;
  color: #7f8c8d;
  margin-top: 5px;
}

.button-group {
  display: flex;
  gap: 10px;
  margin-top: 30px;
}

.btn-large {
  flex: 1;
  padding: 12px 20px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 16px;
  font-weight: 500;
  transition: all 0.3s;
}

.btn-primary {
  background-color: #3498db;
  color: white;
}

.btn-primary:hover {
  background-color: #2980b9;
}

.btn-cancel {
  background-color: #95a5a6;
  color: white;
}

.btn-cancel:hover {
  background-color: #7f8c8d;
}

.success-message {
  display: none;
  padding: 15px;
  background-color: #d4edda;
  color: #155724;
  border: 1px solid #c3e6cb;
  border-radius: 6px;
  margin-bottom: 20px;
}

.success-message.show {
  display: block;
}

/* ===== SubmitModal 스타일 Alert/Confirm ===== */
.modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.submit-modal {
  width: min(520px, 92vw);
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.submit-modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  background: #2c3e50;
  color: #ecf0f1;
}

.submit-title {
  margin: 0;
  font-size: 15px;
  font-weight: 700;
}

.submit-close {
  border: none;
  background: transparent;
  color: #ecf0f1;
  font-size: 16px;
  cursor: pointer;
}

.submit-close:hover {
  opacity: 0.8;
}

.submit-subtitle {
  margin: 0;
  padding: 14px 16px;
  font-size: 13px;
  color: #2c3e50;
  line-height: 1.5;
  border-bottom: 1px solid #eee;
}

.submit-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  padding: 12px 16px;
  background: #fff;
}

.submit-action {
  min-width: 90px;
  height: 34px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
  border: none;
}

.submit-action.cancel {
  background: #ecf0f1;
  color: #7f8c8d;
}

.submit-action.cancel:hover {
  background: #dde1e4;
}

.submit-action.confirm {
  background: #3498db;
  color: #fff;
}

.submit-action.confirm:hover {
  background: #2980b9;
}
</style>
