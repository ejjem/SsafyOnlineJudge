<template>
  <header class="header">
    <h1><span style="color: #3396F4;">SSAFY</span> Online Judge</h1>

    <div class="user-section">
      <div class="header-buttons">
        <button class="icon-btn" @click="openModal('help')" title="도움말">
          <span class="icon-text">?</span>
        </button>
        <button class="icon-btn" @click="openModal('notice')" title="공지사항">
          <span class="icon-text">!</span>
        </button>
      </div>

      <span class="welcome-text">
        <strong>{{ userName }}</strong> 님 환영합니다
      </span>

      <button class="btn btn-secondary" @click="goToProfileEdit">회원 정보 수정</button>
      <button class="btn btn-logout" @click="handleLogout">로그아웃</button>
    </div>

    <!-- Help Modal -->
    <div
        class="simple-modal-overlay"
        :class="{ active: activeModal === 'help' }"
        @click.self="closeModal"
    >
      <div class="simple-modal-content">
        <div class="simple-modal-header">
          <h3 class="simple-modal-title">{{ helpData.title || "도움말" }}</h3>
          <button class="simple-modal-close" @click="closeModal" aria-label="close">✕</button>
        </div>

        <div class="modal-body">
          <pre v-if="helpData.content" class="modal-text">{{ formatText(helpData.content) }}</pre>
          <p v-else class="loading-text">도움말을 불러오는 중입니다...</p>
        </div>

        <div class="simple-modal-footer">
          <button class="btn btn-secondary" @click="closeModal">닫기</button>
        </div>
      </div>
    </div>

    <!-- Notice Modal -->
    <div
        class="simple-modal-overlay"
        :class="{ active: activeModal === 'notice' }"
        @click.self="closeModal"
    >
      <div class="simple-modal-content">
        <div class="simple-modal-header">
          <h3 class="simple-modal-title">{{ noticeData.title || "공지사항" }}</h3>
          <button class="simple-modal-close" @click="closeModal" aria-label="close">✕</button>
        </div>

        <div class="modal-body">
          <pre v-if="noticeData.content" class="modal-text">{{ formatText(noticeData.content) }}</pre>
          <p v-else class="loading-text">공지사항을 불러오는 중입니다...</p>
        </div>

        <div class="simple-modal-footer">
          <button class="btn btn-secondary" @click="closeModal">닫기</button>
        </div>
      </div>
    </div>

    <!-- =============================
         공통 Alert/Confirm 모달
         ============================= -->
    <teleport to="body">
      <div
          v-if="alertModal.open"
          class="alert-overlay"
          @click.self="closeAlert(false)"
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
            <!-- Confirm 모드면 취소/확인 -->
            <button
                v-if="alertModal.mode === 'confirm'"
                class="btn ghost"
                type="button"
                @click="closeAlert(false)"
            >
              취소
            </button>
            <button
                class="btn primary"
                type="button"
                @click="closeAlert(true)"
            >
              {{ alertModal.mode === 'confirm' ? (alertModal.okText || "확인") : "확인" }}
            </button>
          </div>
        </div>
      </div>
    </teleport>
  </header>
</template>

<script>
import { defineComponent, ref, onMounted, computed, reactive, onBeforeUnmount } from "vue";
import { useAuthStore } from "@/stores/auth";
import { useRouter } from "vue-router";
import { getHelp, getNotice } from "@/api/notice";

export default defineComponent({
  name: "AppHeader",
  props: {
    userName: { type: String, default: "홍길동" },
  },
  setup(props, { emit }) {
    const router = useRouter();
    const auth = useAuthStore();

    const activeModal = ref(null);

    const helpData = ref({ title: "", content: "" });
    const noticeData = ref({ title: "", content: "" });

    const fetchInformation = async () => {
      try {
        const [helpRes, noticeRes] = await Promise.all([getHelp(), getNotice()]);
        if (helpRes) helpData.value = helpRes;
        if (noticeRes) noticeData.value = noticeRes;
      } catch (err) {
        console.error("정보를 불러오는 중 오류 발생:", err);
      }
    };

    onMounted(() => {
      fetchInformation();
    });

    const openModal = (type) => {
      activeModal.value = type;
    };

    const closeModal = () => {
      activeModal.value = null;
    };

    const goToProfileEdit = () => {
      emit("go-to-profile-edit");
    };

    // ✅ 핵심: "\\n" 을 실제 개행으로 변환해서 표시
    const formatText = (text) => {
      if (text == null) return "";
      return String(text)
          .replace(/\r\n/g, "\n")
          .replace(/\\n/g, "\n");
    };

    // =============================
    // 공통 Alert/Confirm 모달
    // =============================
    const alertModal = reactive({
      open: false,
      type: "info",     // success | error | warning | info
      title: "알림",
      message: "",
      mode: "alert",    // alert | confirm
      okText: "확인",   // confirm일 때 확인 버튼 텍스트
    });

    let resolveFn = null;

    const showAlert = (message, type = "info", title = "알림") => {
      alertModal.open = true;
      alertModal.type = type;
      alertModal.title = title;
      alertModal.message = String(message || "");
      alertModal.mode = "alert";
      alertModal.okText = "확인";
      resolveFn = null;
    };

    const showConfirm = (message, title = "확인", okText = "확인", type = "warning") => {
      alertModal.open = true;
      alertModal.type = type;
      alertModal.title = title;
      alertModal.message = String(message || "");
      alertModal.mode = "confirm";
      alertModal.okText = okText;

      return new Promise((resolve) => {
        resolveFn = resolve;
      });
    };

    const closeAlert = (ok) => {
      alertModal.open = false;
      if (resolveFn) {
        const fn = resolveFn;
        resolveFn = null;
        fn(!!ok);
      }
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

    // ESC로 닫기 (confirm도 ESC는 취소로 처리)
    const onKeydown = (e) => {
      if (!alertModal.open) return;
      if (e.key === "Escape") closeAlert(false);
    };
    window.addEventListener("keydown", onKeydown);
    onBeforeUnmount(() => window.removeEventListener("keydown", onKeydown));

    // =============================
    // 로그아웃 (confirm/alert 전부 모달로)
    // =============================
    const handleLogout = async () => {
      const ok = await showConfirm(
          "로그아웃 하시겠습니까?",
          "로그아웃",
          "로그아웃",
          "info"
      );
      if (!ok) return;

      try {
        await auth.logout();
        showAlert("로그아웃 되었습니다.", "success", "완료");
        router.push("/login");
      } catch (err) {
        console.error(err);
        showAlert("로그아웃 처리 중 오류가 발생했습니다.", "error", "오류");
      }
    };

    return {
      goToProfileEdit,
      handleLogout,
      activeModal,
      openModal,
      closeModal,
      helpData,
      noticeData,
      formatText,

      // alert modal
      alertModal,
      alertTypeLabel,
      closeAlert,
    };
  },
});
</script>

<style scoped>
.header {
  background-color: #2c3e50;
  color: white;
  padding: 15px 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header h1 {
  font-size: 24px;
  font-weight: 600;
}

.user-section {
  display: flex;
  align-items: center;
  gap: 15px;
}

.header-buttons {
  display: flex;
  gap: 10px;
  margin-right: 5px;
}

.icon-btn {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  color: white;
  border: none;
  cursor: pointer;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
  transition: background-color 0.2s;
}

.user-section .header-buttons button:first-child {
  background-color: #3498db;
}
.user-section .header-buttons button:first-child:hover {
  background-color: #2980b9;
}
.user-section .header-buttons button:last-child {
  background-color: #e67e22;
}
.user-section .header-buttons button:last-child:hover {
  background-color: #d35400;
}

.welcome-text {
  font-size: 14px;
  margin-right: 10px;
}

.btn {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-secondary {
  background-color: #34495e;
  color: white;
}
.btn-secondary:hover {
  background-color: #415a77;
}

.btn-logout {
  background-color: #e74c3c;
  color: white;
}
.btn-logout:hover {
  background-color: #c0392b;
}

/* ===== Modal ===== */
.simple-modal-overlay {
  display: none;
  position: fixed;
  inset: 0;
  background-color: rgba(0, 0, 0, 0.6);
  z-index: 1001;
  justify-content: center;
  align-items: center;
}

.simple-modal-overlay.active {
  display: flex;
}

/* ✅ 반응형: 내용/화면에 맞추되, 최대치 넘으면 내부 스크롤 */
.simple-modal-content {
  width: min(880px, 92vw);
  max-height: 86vh;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 10px 28px rgba(0, 0, 0, 0.25);
  overflow: hidden;

  display: flex;
  flex-direction: column;
}

.simple-modal-header {
  flex: 0 0 auto;
  background: #2c3e50;
  color: #ecf0f1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
}

.simple-modal-title {
  margin: 0;
  font-size: 16px;
  font-weight: 800;
}

.simple-modal-close {
  border: none;
  background: transparent;
  color: #ecf0f1;
  font-size: 18px;
  cursor: pointer;
  line-height: 1;
  padding: 6px 8px;
  border-radius: 6px;
}

.simple-modal-close:hover {
  background: rgba(255, 255, 255, 0.12);
}

/* ✅ 본문만 스크롤 */
.modal-body {
  flex: 1 1 auto;
  min-height: 0;
  overflow-y: auto;
  padding: 16px;
  background: #fbfcfd;
}

/* ✅ 줄바꿈/긴 문장 자동 줄바꿈 */
.modal-text {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
  color: #2c3e50;
  font-size: 14px;
  line-height: 1.6;
  font-family: "Noto Sans KR", sans-serif;
}

.loading-text {
  color: #95a5a6;
  font-style: italic;
  text-align: center;
  margin: 0;
}

.simple-modal-footer {
  flex: 0 0 auto;
  padding: 12px 16px;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: flex-end;
  background: #fff;
}

/* =============================
   Alert/Confirm Modal Styles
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
  gap: 10px;
  margin-top: 16px;
}
</style>
