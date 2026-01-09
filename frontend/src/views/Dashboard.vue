<template>
  <div class="dashboard-page">
    <AppHeader @go-to-profile-edit="goToProfileEdit" :userName="currentUserName" />

    <div class="main-container">
      <AppSidebar
          isDashboard
          @open-problem-solving="openModal('problemSolvingSelectModal')"
          @open-coding-test-select="openModal('codingTestSelectModal')"
      />

      <div class="content-area">
        <div class="header-control-area">
          <div class="tab-container">
            <button
                class="tab-button"
                :class="{ active: activeTab === 'problems' }"
                @click="activeTab = 'problems'"
            >
              코드 노트
            </button>
            <button
                class="tab-button"
                :class="{ active: activeTab === 'testHistory' }"
                @click="activeTab = 'testHistory'"
            >
              코딩 테스트
            </button>
          </div>

          <div class="search-box" v-if="activeTab === 'problems'">
            <input
                type="text"
                placeholder="문제 번호 또는 제목 검색"
                class="search-input"
                v-model="searchKeyword"
                @keyup.enter="searchProblem"
            >
            <button type="button" class="search-btn" @click="searchProblem">
              🔍
            </button>
          </div>
        </div>

        <!-- 내가 푼 문제 탭 컨텐츠 -->
        <div v-if="activeTab === 'problems'" class="problem-list">
          <div
              class="problem-item"
              v-for="problem in problems"
              :key="problem.problemId"
              @click="openProblem(problem.problemId)"
          >
            <div class="problem-left">
              <div class="problem-title">
                {{ problem.problemId }} - {{ problem.title }}
              </div>
            </div>

            <div
                class="problem-status"
                :class="problem.state === 'IN_PROGRESS' ? 'status-in-progress' : 'status-done'"
            >
              {{ problem.state === 'IN_PROGRESS' ? '풀이중' : '풀이 완료' }}
            </div>

            <div class="problem-dates">
              생성일: {{ formatDate(problem.createdAt) }} / 수정일: {{ formatDate(problem.updatedAt) }}
            </div>
          </div>
        </div>

        <!-- 코딩 테스트 응시 이력 탭 컨텐츠 -->
        <div v-if="activeTab === 'testHistory'" class="test-history-list">
          <div
              class="test-history-item"
              v-for="test in testHistory"
              :key="test.id"
              @click="viewTestDetail(test.accessCode)"
          >
            <div class="test-header">
              <div class="test-title">{{ test.title }}</div>
            </div>
            <div class="test-info">
              <span class="test-date">📅 {{ formatDatewithTime(test.startTime) }}</span>
              <span class="test-time">🕒 응시 시간: {{ test.examDuration }}시간</span>
              <span class="test-problems">📝 진행 여부: {{ test.progress }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- ✅ 커스텀 Alert Modal (기존 alert 대체) -->
    <AppModal
        :isModalOpen="alertOpen"
        :title="alertTitle"
        isSmall
        @close="closeAlert"
    >
      <div class="alert-body">
        <p class="alert-message" v-html="alertMessage"></p>

        <!-- 코딩테스트 생성 성공 시에만 노출 -->
        <div v-if="alertAccessCode" class="alert-code-box">
          <div class="alert-code">{{ alertAccessCode }}</div>
          <button
              class="alert-copy-btn"
              :class="{ copied: alertCopied }"
              type="button"
              @click="copyAccessCode"
          >
            {{ alertCopied ? "복사 완료" : "복사" }}
          </button>
        </div>
      </div>

      <template #footer>
        <button class="btn-large btn-primary" @click="closeAlert">확인</button>
      </template>
    </AppModal>

    <AppModal
        :isModalOpen="activeModal === 'problemSolvingSelectModal'"
        title="🔍 문제 풀이 방식 선택"
        isSmall
        :showFooter="false"
        @close="closeModal"
    >
      <div class="option-buttons">
        <button class="option-btn" @click="openModal('problemNumberModal')">
          <div class="option-btn-title">🔢 번호로 문제 선택</div>
          <div class="option-btn-desc">특정 문제 번호를 입력하여 풀이를 시작합니다</div>
        </button>
        <button class="option-btn" @click="openModal('problemSettingModal')">
          <div class="option-btn-title">⚙️ 난이도/알고리즘 선택</div>
          <div class="option-btn-desc">원하는 난이도와 알고리즘 유형을 선택합니다</div>
        </button>
      </div>
    </AppModal>

    <AppModal
        :isModalOpen="activeModal === 'problemNumberModal'"
        title="🔢 문제 번호 입력"
        isSmall
        @close="closeModal"
    >
      <div class="form-section">
        <label class="form-label">문제 번호</label>
        <input
            type="number"
            class="form-input"
            v-model="problemNumberInput"
            placeholder="문제 번호를 입력하세요 (예: 1234)"
            min="1"
            style="max-width: 70%; min-width: 250px; margin: 0 auto; display: block"
        />
        <p class="info-text">풀고자 하는 문제의 번호를 입력해주세요</p>
      </div>
      <template #footer>
        <button class="btn-large btn-cancel" @click="closeModal">취소</button>
        <button class="btn-large btn-primary" @click="startProblemByNumber">시작</button>
      </template>
    </AppModal>

    <AppModal
        :isModalOpen="activeModal === 'problemSettingModal'"
        title="⚙️ 문제 설정"
        @close="closeModal"
    >
      <div class="form-section">
        <div class="problems-container">
          <div class="problem-card">
            <div class="problem-card-header">🔍 문제</div>
            <div class="form-row">
              <div class="form-group">
                <label>난이도</label>
                <select class="form-select" v-model="selectedTier">
                  <option value="랜덤">랜덤</option>
                  <option value="브론즈">브론즈</option>
                  <option value="실버">실버</option>
                  <option value="골드">골드</option>
                  <option value="플래티넘">플래티넘</option>
                </select>
              </div>
              <div class="form-group">
                <label>알고리즘 유형</label>
                <select class="form-select" v-model="selectedAlgo">
                  <option value="랜덤">랜덤</option>
                  <option value="구현">구현</option>
                  <option value="수학">수학</option>
                  <option value="자료구조">자료구조</option>
                  <option value="정렬">정렬</option>
                  <option value="이분 탐색">이분 탐색</option>
                  <option value="그래프탐색">그래프탐색</option>
                  <option value="최단 경로">최단 경로</option>
                  <option value="브루트포스">브루트포스</option>
                  <option value="그리디">그리디</option>
                  <option value="다이나믹 프로그래밍">다이나믹 프로그래밍</option>
                </select>
              </div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <button class="btn-large btn-cancel" @click="closeModal">취소</button>
        <button class="btn-large btn-primary" @click="startProblemBySetting">시작</button>
      </template>
    </AppModal>

    <AppModal
        :isModalOpen="activeModal === 'codingTestSelectModal'"
        title="💻 코딩테스트 선택"
        isSmall
        :showFooter="false"
        @close="closeModal"
    >
      <div class="option-buttons">
        <button class="option-btn" @click="openModal('codingTestCreateModal')">
          <div class="option-btn-title">➕ 코딩테스트 생성</div>
          <div class="option-btn-desc">새로운 코딩테스트를 생성하고 문제를 설정합니다</div>
        </button>
        <button class="option-btn" @click="openModal('codingTestJoinModal')">
          <div class="option-btn-title">🚪 코딩테스트 입장</div>
          <div class="option-btn-desc">코드를 입력하여 기존 테스트에 참여합니다</div>
        </button>
      </div>
    </AppModal>

    <AppModal
        :isModalOpen="activeModal === 'codingTestCreateModal'"
        title="➕ 코딩테스트 생성"
        @close="closeModal"
    >
      <div class="form-section">
        <div class="form-row">
          <div class="form-group">
            <label>코딩테스트 제목</label>
            <input
                type="text"
                class="form-input"
                v-model="testTitle"
                style="max-width: 70%; min-width: 250px; margin: 0 auto; display: block"
            />
          </div>
          <div class="form-group">
            <label>응시 시작 날짜</label>
            <input
                type="date"
                class="form-input"
                v-model="startDate"
                style="max-width: 70%; min-width: 250px; margin: 0 auto; display: block"
            />
          </div>
          <div class="form-group">
            <label>응시 시작 시각</label>
            <input
                type="time"
                class="form-input"
                v-model="startTime"
                style="max-width: 70%; min-width: 250px; margin: 0 auto; display: block"
            />
          </div>
          <div class="form-group">
            <label>시험 시간</label>
            <input
                type="number"
                class="form-input"
                v-model="durationHours"
                min="1"
                max="8"
                style="max-width: 70%; min-width: 250px; margin: 0 auto; display: block"
            />
          </div>
        </div>
        <p class="info-text">응시 시각과 총 시험 시간을 설정합니다.</p>
      </div>

      <div class="form-section">
        <label class="form-label">문제 개수</label>
        <input
            type="number"
            class="form-input"
            v-model="testProblemCount"
            min="1"
            max="10"
            style="max-width: 70%; min-width: 250px; margin: 0 auto; display: block"
        />
        <p class="info-text">1개 ~ 10개까지 선택 가능합니다</p>
      </div>

      <div class="form-section">
        <label class="form-label">문제 설정</label>
        <div class="problems-container">
          <div class="problem-card" v-for="problem in testProblems" :key="problem.id">
            <div class="problem-card-header">🔍 문제 {{ problem.id }}</div>
            <div class="form-row">
              <div class="form-group">
                <label>난이도</label>
                <select class="form-select" v-model="problem.difficulty">
                  <option value="랜덤">랜덤</option>
                  <option value="브론즈">브론즈</option>
                  <option value="실버">실버</option>
                  <option value="골드">골드</option>
                  <option value="플래티넘">플래티넘</option>
                </select>
              </div>
              <div class="form-group">
                <label>알고리즘 유형</label>
                <select class="form-select" v-model="problem.algorithm">
                  <option value="랜덤">랜덤</option>
                  <option value="구현">구현</option>
                  <option value="수학">수학</option>
                  <option value="자료구조">자료구조</option>
                  <option value="정렬">정렬</option>
                  <option value="이분 탐색">이분 탐색</option>
                  <option value="그래프탐색">그래프탐색</option>
                  <option value="최단 경로">최단 경로</option>
                  <option value="브루트포스">브루트포스</option>
                  <option value="그리디">그리디</option>
                  <option value="다이나믹 프로그래밍">다이나믹 프로그래밍</option>
                </select>
              </div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <button class="btn-large btn-cancel" @click="closeModal">취소</button>
        <button class="btn-large btn-primary" @click="createCodingTest">생성</button>
      </template>
    </AppModal>

    <AppModal
        :isModalOpen="activeModal === 'codingTestJoinModal'"
        title="🚪 코딩테스트 입장"
        isSmall
        @close="closeModal"
    >
      <div class="form-section">
        <label class="form-label">입장 코드</label>
        <input
            type="text"
            class="form-input"
            v-model="joinCode"
            placeholder="입장 코드를 입력하세요 (예: ABC123)"
            maxlength="10"
            style="max-width: 70%; min-width: 250px; margin: 0 auto; display: block"
        />
        <p class="info-text">코딩테스트 생성 시 발급된 코드를 입력해주세요</p>
      </div>
      <template #footer>
        <button class="btn-large btn-cancel" @click="closeModal">취소</button>
        <button class="btn-large btn-primary" @click="joinCodingTest">입장</button>
      </template>
    </AppModal>
  </div>
</template>

<script>
import { defineComponent, ref, watch, computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import { useAuthStore } from "@/stores/auth";
import { getCodeNoteDashboard, createCodeNote, getCodeNoteDashboardWithKeyword } from "@/api/codenote";
import { getRandomProblem, createProblem } from "@/api/problem";
import AppHeader from "../components/Header.vue";
import AppSidebar from "../components/Sidebar.vue";
import AppModal from "../components/Modal.vue";
import { createCodingTestRequest, getCodingTest, getCodingTestDashboard } from "@/api/codingtest";

export default defineComponent({
  name: "Dashboard",
  components: {
    AppHeader,
    AppSidebar,
    AppModal,
  },
  setup() {
    const router = useRouter();
    const authStore = useAuthStore();

    const currentUserName = computed(() => authStore.user?.name || "유저 이름");
    const activeModal = ref(null);
    const activeTab = ref("problems");
    const problemNumberInput = ref("");
    const problemCount = ref(1);
    const testProblemCount = ref(3);
    const joinCode = ref("");
    const problems = ref([]);
    const selectedTier = ref("랜덤");
    const selectedAlgo = ref("랜덤");
    const searchKeyword = ref("");

    const testHistory = ref([
      {
        title: "2024 상반기 코딩테스트",
        startTime: "2024-03-15",
        examDuration: 3,
        progress: "진행 중",
        accessCode: 1,
      },
    ]);

    const testTitle = ref("제목");
    const startDate = ref(new Date().toISOString().substring(0, 10));
    const startTime = ref("10:00");
    const durationHours = ref(2);

    const testProblems = computed(() => {
      return Array.from({ length: testProblemCount.value }, (_, i) => ({
        id: i + 1,
        difficulty: "",
        algorithm: "",
      }));
    });

    /* ✅ 커스텀 Alert 상태 */
    const alertOpen = ref(false);
    const alertTitle = ref("안내");
    const alertMessage = ref("");
    const alertAccessCode = ref("");
    const alertCopied = ref(false);

    const showAlert = ({ title = "안내", message = "", accessCode = "" } = {}) => {
      alertTitle.value = title;
      // 줄바꿈 유지
      alertMessage.value = String(message).replaceAll("\n", "<br>");
      alertAccessCode.value = accessCode ? String(accessCode) : "";
      alertCopied.value = false;
      alertOpen.value = true;
    };

    const closeAlert = () => {
      alertOpen.value = false;
      alertCopied.value = false;
      alertAccessCode.value = "";
    };

    const copyAccessCode = async () => {
      const code = alertAccessCode.value;
      if (!code) return;

      const markCopied = () => {
        alertCopied.value = true;
        setTimeout(() => (alertCopied.value = false), 1500);
      };

      try {
        await navigator.clipboard.writeText(code);
        markCopied();
      } catch (e) {
        // fallback
        try {
          const ta = document.createElement("textarea");
          ta.value = code;
          ta.style.position = "fixed";
          ta.style.left = "-9999px";
          document.body.appendChild(ta);
          ta.focus();
          ta.select();
          document.execCommand("copy");
          document.body.removeChild(ta);
          markCopied();
        } catch (err) {
          console.error("copy failed:", err);
          showAlert({ title: "오류", message: "복사에 실패했습니다." });
        }
      }
    };

    const fetchDashboardData = async () => {
      try {
        const data = await getCodeNoteDashboard();
        problems.value = data;
        const codingTestData = await getCodingTestDashboard();
        testHistory.value = codingTestData;
      } catch (err) {
        console.error("대시보드 데이터를 가져오는데 실패했습니다:", err);
      }
    };

    const goToProfileEdit = () => {
      router.push("/profile-edit");
    };

    const openModal = (id) => {
      activeModal.value = id;
    };

    const closeModal = () => {
      activeModal.value = null;
    };

    const startProblemByNumber = async () => {
      closeModal();
      try {
        await createProblem(problemNumberInput.value);
        await createCodeNote(problemNumberInput.value);
        closeModal();
        await fetchDashboardData();
        const problemId = problemNumberInput.value;
        problemNumberInput.value = "";
        await router.push(`/codenote/${problemId}`);
      } catch (error) {
        console.error("문제 생성 중 오류 발생:", error);
        const status = error?.response?.status;

        if (status === 409) {
          showAlert({
            title: "안내",
            message: "⚠️ 이미 해당 문제에 대한 코드 노트가 존재합니다.\n대시보드에서 해당 문제를 선택해주세요.",
          });
          return;
        }

        showAlert({
          title: "오류",
          message: "❌ 해당 문제를 찾을 수 없습니다.\n문제 번호를 다시 확인해주세요.",
        });
      }
    };

    const startProblemBySetting = async () => {
      closeModal();
      try {
        const params = {
          tier: selectedTier.value === "랜덤" ? "" : selectedTier.value,
          algo: selectedAlgo.value === "랜덤" ? "" : selectedAlgo.value,
        };

        const problemId = await getRandomProblem(params);
        await createProblem(problemId);
        await createCodeNote(problemId);
        closeModal();
        await fetchDashboardData();
        await router.push(`/codenote/${problemId}`);
      } catch (err) {
        console.error("랜덤 문제 생성 실패:", err);
        showAlert({
          title: "오류",
          message: "❌ 조건에 맞는 문제를 찾을 수 없습니다.\n다시 시도해주세요.",
        });
      }
    };

    const createCodingTest = async () => {
      try {
        const combinedStartTime = `${startDate.value}T${startTime.value}:00`;

        const requestData = {
          title: testTitle.value,
          startTime: combinedStartTime,
          examDuration: durationHours.value,
          problemCount: testProblemCount.value,
          problems: testProblems.value.map((p) => ({
            tier: p.difficulty === "랜덤" ? "" : p.difficulty,
            algo: p.algorithm === "랜덤" ? "" : p.algorithm,
          })),
        };

        const res = await createCodingTestRequest(requestData);

        // ✅ 성공 안내: accessCode 복사 버튼 포함
        showAlert({
          title: "코딩테스트 생성 완료",
          message: "코딩테스트가 생성되었습니다!\n입장 코드를 복사해 사용하세요.",
          accessCode: res,
        });

        closeModal();
        await fetchDashboardData();
      } catch (err) {
        closeModal();
        console.error("코딩테스트 생성 실패:", err);
        showAlert({
          title: "오류",
          message: "코딩테스트 생성 중 오류가 발생했습니다.",
        });
      }
    };

    const joinCodingTest = async () => {
      closeModal();
      try {
        const code = joinCode.value;
        const ct = await getCodingTest(joinCode.value);
        const { title, startTime, examDuration } = ct.data;

        const start = new Date(startTime);
        const end = new Date(start.getTime() + Number(examDuration) * 60 * 60 * 1000);
        const now = new Date();
        const isInTime = now >= start && now < end;

        if (isInTime) {
          await router.push(`/codingtest/${joinCode.value}`);
        } else {
          showAlert({
            title: "안내",
            message: `이미 종료된 코딩테스트입니다: [${title}]`,
          });
        }
      } catch (err) {
        const status = err?.response?.status;
        if (status === 400) {
          showAlert({
            title: "오류",
            message: err?.response?.data?.message ?? "요청이 올바르지 않습니다.",
          });
        } else if (status === 404) {
          showAlert({
            title: "오류",
            message: "존재하지 않는 코딩테스트입니다.",
          });
        } else {
          showAlert({
            title: "오류",
            message: err?.response?.data?.message ?? "오류가 발생했습니다. 다시 시도해주세요.",
          });
        }
      } finally {
        joinCode.value = "";
      }
    };

    onMounted(() => {
      fetchDashboardData();
    });

    const openProblem = (id) => {
      router.push(`/codenote/${id}`);
    };

    const viewTestDetail = async (accessCode) => {
      try {
        await getCodingTest(accessCode);
        router.push(`/codingtest/${accessCode}`);
      } catch (err) {
        showAlert({
          title: "오류",
          message: err?.response?.data?.message ?? "요청이 올바르지 않습니다.",
        });
      }
    };

    const searchProblem = async () => {
      try {
        const data = await getCodeNoteDashboardWithKeyword(searchKeyword.value);
        problems.value = data;
      } catch (err) {
        console.error("검색 중 오류 발생:", err);
      }
    };

    const formatDate = (value) => {
      if (!value) return "-";
      const d = new Date(value);
      if (Number.isNaN(d.getTime())) return String(value).slice(0, 10);
      const yyyy = d.getFullYear();
      const mm = String(d.getMonth() + 1).padStart(2, "0");
      const dd = String(d.getDate()).padStart(2, "0");
      return `${yyyy}-${mm}-${dd}`;
    };

    const formatDatewithTime = (value) => {
      if (!value) return "-";
      const d = new Date(value);
      if (Number.isNaN(d.getTime())) return d;
      const yyyy = d.getFullYear();
      const mm = String(d.getMonth() + 1).padStart(2, "0");
      const dd = String(d.getDate()).padStart(2, "0");
      const hh = String(d.getHours()).padStart(2, "0");
      const mi = String(d.getMinutes()).padStart(2, "0");
      return `${yyyy}.${mm}.${dd} ${hh}:${mi}`;
    };

    watch(testProblemCount, (newVal) => {
      if (newVal < 1 || newVal > 10) {
        testProblemCount.value = Math.max(1, Math.min(10, newVal));
        showAlert({
          title: "안내",
          message: "문제 개수는 1개 ~ 10개까지 선택 가능합니다.",
        });
      }
    });

    return {
      currentUserName,
      activeModal,
      activeTab,
      problemNumberInput,
      problemCount,
      testProblemCount,
      joinCode,
      problems,
      testHistory,
      testTitle,
      startDate,
      startTime,
      durationHours,
      testProblems,
      selectedTier,
      selectedAlgo,
      searchKeyword,

      goToProfileEdit,
      openModal,
      closeModal,
      startProblemByNumber,
      startProblemBySetting,
      createCodingTest,
      joinCodingTest,
      openProblem,
      viewTestDetail,
      searchProblem,
      formatDate,
      formatDatewithTime,

      // alert modal
      alertOpen,
      alertTitle,
      alertMessage,
      alertAccessCode,
      alertCopied,
      closeAlert,
      copyAccessCode,
    };
  },
});
</script>

<style scoped>
/* ====== 기존 스타일 그대로 ====== */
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
}

.header-control-area {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #3498db;
}

.tab-container {
  display: flex;
  gap: 10px;
}

.tab-button {
  padding: 10px 20px;
  font-size: 16px;
  font-weight: 600;
  color: #7f8c8d;
  background-color: transparent;
  border: none;
  border-bottom: 3px solid transparent;
  cursor: pointer;
  transition: all 0.3s;
}

.tab-button:hover {
  color: #3498db;
}

.tab-button.active {
  color: #3498db;
  border-bottom-color: #3498db;
}

.section-title {
  display: none;
}

.section-title-text {
  font-size: 20px;
  color: #2c3e50;
  font-weight: 600;
}

.search-box {
  display: flex;
  align-items: center;
  width: 280px;
}

.search-input {
  flex-grow: 1;
  padding: 8px 15px;
  font-size: 14px;
  border: 1px solid #dcdde1;
  border-radius: 20px 0 0 20px;
  transition: all 0.3s;
}

.search-input:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 2px rgba(52, 152, 219, 0.2);
  z-index: 1;
}

.search-btn {
  padding: 8px 15px;
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 0 10px 10px 0;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  line-height: 1.2;
  transition: background-color 0.2s;
  height: 33px;
  flex-shrink: 0;
  margin-left: -1px;
}

.search-btn:hover {
  background-color: #2980b9;
}

.problem-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.problem-item {
  padding: 15px 20px;
  background-color: #f8f9fa;
  border-left: 4px solid #3498db;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;

  display: flex;
  align-items: center;
  gap: 14px;
}

.problem-item:hover {
  background-color: #e9ecef;
  transform: translateX(5px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.problem-left {
  flex: 1;
  min-width: 0;
}

.problem-title {
  font-size: 16px;
  color: #2c3e50;
  font-weight: 500;

  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.problem-status {
  padding: 6px 12px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 700;
  color: #fff;
  flex-shrink: 0;
}

.status-in-progress {
  background-color: #e74c3c;
}

.status-done {
  background-color: #3498db;
}

.problem-dates {
  margin-left: auto;
  flex-shrink: 0;

  font-size: 13px;
  color: #7f8c8d;
  white-space: nowrap;
}

.test-history-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.test-history-item {
  padding: 20px;
  background-color: #f8f9fa;
  border-left: 4px solid #9b59b6;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.test-history-item:hover {
  background-color: #e9ecef;
  transform: translateX(5px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.test-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.test-title {
  font-size: 18px;
  color: #2c3e50;
  font-weight: 600;
}

.test-info {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #7f8c8d;
}

.test-date,
.test-time,
.test-problems {
  display: flex;
  align-items: center;
  gap: 5px;
}

.form-section {
  margin-bottom: 25px;
}

.form-label {
  display: block;
  font-size: 15px;
  color: #2c3e50;
  font-weight: 600;
  margin-bottom: 10px;
}

.form-input {
  width: 100%;
  padding: 12px 15px;
  font-size: 15px;
  border: 2px solid #dcdde1;
  border-radius: 6px;
  transition: all 0.3s;
}

.form-input:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1);
}

.info-text {
  font-size: 13px;
  color: #7f8c8d;
  margin-top: 5px;
}

.option-buttons {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.option-btn {
  padding: 20px;
  background-color: #f8f9fa;
  border: 2px solid #dcdde1;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: left;
}

.option-btn:hover {
  background-color: #e9ecef;
  border-color: #3498db;
  transform: translateX(5px);
}

.option-btn-title {
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
}

.option-btn-desc {
  font-size: 14px;
  color: #7f8c8d;
}

.problems-container {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.problem-card {
  border: 2px solid #dcdde1;
  border-radius: 8px;
  padding: 20px;
  background-color: #f8f9fa;
}

.problem-card-header {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 2px solid #3498db;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
  margin-bottom: 15px;
}

.form-group {
  display: flex;
  flex-direction: column;
}

.form-group label {
  font-size: 14px;
  color: #2c3e50;
  font-weight: 500;
  margin-bottom: 8px;
}

.form-select {
  padding: 10px 12px;
  font-size: 14px;
  border: 2px solid #dcdde1;
  border-radius: 6px;
  background-color: white;
  cursor: pointer;
  transition: all 0.3s;
}

.form-select:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1);
}

.btn-large {
  padding: 12px 24px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 15px;
  font-weight: 500;
  transition: all 0.3s;
}

.btn-cancel {
  background-color: #95a5a6;
  color: white;
}

.btn-cancel:hover {
  background-color: #7f8c8d;
}

.btn-primary {
  background-color: #3498db;
  color: white;
}

.btn-primary:hover {
  background-color: #2980b9;
}

/* ====== ✅ Alert Modal 전용 스타일 (통일감) ====== */
.alert-body {
  padding: 10px 4px;
}

.alert-message {
  margin: 0;
  font-size: 14px;
  color: #2c3e50;
  line-height: 1.55;
  word-break: keep-all;
}

.alert-code-box {
  margin-top: 14px;
  padding: 12px;
  border: 1px solid #dcdde1;
  border-radius: 10px;
  background: #f8f9fa;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.alert-code {
  font-family: "JetBrains Mono", monospace;
  font-size: 16px;
  font-weight: 800;
  color: #2c3e50;
  letter-spacing: 0.5px;
}

.alert-copy-btn {
  height: 34px;
  min-width: 86px;
  padding: 0 12px;
  border-radius: 10px;
  border: 1px solid #27ae60;
  background: transparent;
  color: #27ae60;
  font-size: 12px;
  font-weight: 800;
  cursor: pointer;
  transition: all 0.15s ease;
}

.alert-copy-btn:hover {
  background: rgba(39, 174, 96, 0.08);
}

.alert-copy-btn.copied {
  border-color: #3498db;
  color: #fff;
  background: #3498db;
}
</style>
