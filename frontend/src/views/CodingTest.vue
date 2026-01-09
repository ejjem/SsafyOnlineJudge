<script setup>
import { ref, reactive, onMounted, watch, computed, onBeforeUnmount } from "vue";
import { useRoute, useRouter } from "vue-router";
import { getCodingTest, updateCodingTest } from "@/api/codingtest.js";

import { renderMathInHtml } from "@/utils/mathRender";
import ProblemPanel from "@/components/ProblemPanel.vue";
import CodeEditor from "@/components/CodeEditor.vue";
import TerminalPanel from "@/components/TerminalPanel.vue";
import { compileCode } from "@/api/compile.js";

const route = useRoute();
const router = useRouter();

const goHome = () => router.push("/");

// =============================
// 공통 Alert 모달 (alert() 대체)
// =============================
const alertModal = reactive({
  open: false,
  type: "info", // success | error | warning | info
  title: "알림",
  message: "",
});

const showAlert = (message, type = "info", title) => {
  alertModal.open = true;
  alertModal.type = type;
  alertModal.title =
      title ||
      (type === "success"
          ? "완료"
          : type === "error"
              ? "오류"
              : type === "warning"
                  ? "주의"
                  : "알림");
  alertModal.message = String(message ?? "");
};

const closeAlert = () => {
  alertModal.open = false;
  alertModal.message = "";
};

// =============================
// 코딩 테스트 / 문제 데이터
// =============================
const testTitle = ref("코딩 테스트");
const startTime = ref(null); // Date
const examDuration = ref(0); // hours
const endTime = ref(null); // Date

const executionResult = ref("");
const terminalInput = ref("");
const isCompiling = ref(false);

const problems = ref([]);
const currentProblemIndex = ref(0);

const copiedMap = reactive({});

const problemData = reactive({
  id: null,
  timeLimit: "",
  memoryLimit: "",
  title: "",
  description: "",
  inputDesc: "",
  outputDesc: "",
  limitDesc: "",
  examples: [],
});

// 문제별 코드 저장
const codeByProblemId = reactive({}); // { [problemId]: "code..." }

// 기본 템플릿 코드
const defaultTemplate = `import java.util.*;
import java.lang.*;
import java.io.*;

// 반드시 클래스 이름을 "Main" 으로 유지해주세요.
class Main {
    public static void main(String[] args) {
        System.out.println("Hello world!");
    }
}
`;

// 현재 선택 문제의 코드 (CodeEditor v-model 연결)
const userCode = computed({
  get() {
    const pid = problemData.id;
    if (!pid) return "";                 // 선택된 문제가 없으면 빈 값
    return codeByProblemId[pid] ?? "";   // 서버 값 없으면 빈 값
  },
  set(v) {
    const pid = problemData.id;
    if (!pid) return;
    codeByProblemId[pid] = v ?? "";
  },
});


// 현재 문제를 problemData에 반영
const setCurrentProblem = (problem) => {
  executionResult.value = "";
  terminalInput.value = "";
  isCompiling.value = false;

  if (!problem) {
    problemData.id = null;
    problemData.timeLimit = "";
    problemData.memoryLimit = "";
    problemData.title = "";
    problemData.description = "";
    problemData.inputDesc = "";
    problemData.outputDesc = "";
    problemData.limitDesc = "";
    problemData.examples = [];
    return;
  }


  problemData.id = problem.id ?? null;
  problemData.title = problem.title ?? "";

  problemData.timeLimit =
      problem.timeLimit ?? problem.time_limit ?? "";
  problemData.memoryLimit =
      problem.memoryLimit ?? problem.memory_limit ?? "";
  problemData.description = renderMathInHtml(problem.problemContent ?? "");
  problemData.inputDesc = renderMathInHtml(problem.inputContent ?? "");
  problemData.outputDesc = renderMathInHtml(problem.outputContent ?? "");
  problemData.limitDesc = renderMathInHtml(problem.limitContent ?? "");

  problemData.examples = (problem.examples ?? []).map((ex) => ({
    input: ex.input_example,
    output: ex.output_example,
  }));

  // 해당 문제 코드가 아직 없으면 기본 템플릿 주입
  if (problemData.id != null && codeByProblemId[problemData.id] == null) {
    codeByProblemId[problemData.id] = defaultTemplate;
  }
};

// 숫자 탭 클릭 시 문제 전환
const selectProblem = (index) => {
  if (index < 0 || index >= problems.value.length) return;
  currentProblemIndex.value = index;
  setCurrentProblem(problems.value[index]);
};

const copyCode = async (problemId) => {
  const text = codeByProblemId[problemId] ?? defaultTemplate;

  try {
    await navigator.clipboard.writeText(text);
    copiedMap[problemId] = true;
    setTimeout(() => {
      copiedMap[problemId] = false;
    }, 1500);
  } catch (e) {
    try {
      const ta = document.createElement("textarea");
      ta.value = text;
      ta.style.position = "fixed";
      ta.style.left = "-9999px";
      document.body.appendChild(ta);
      ta.focus();
      ta.select();
      document.execCommand("copy");
      document.body.removeChild(ta);

      copiedMap[problemId] = true;
      setTimeout(() => {
        copiedMap[problemId] = false;
      }, 1500);
    } catch (err) {
      console.error("복사 실패:", err);
      showAlert("복사에 실패했습니다.", "error", "복사 실패");
    }
  }
};

// =============================
// 코딩테스트 로드 (BE 반환 구조 반영)
// =============================
const loadCodingTest = async (accessCode) => {
  try {
    const res = await getCodingTest(accessCode);
    const payload = res?.data ?? res;

    testTitle.value = payload.title ?? "";
    examDuration.value = Number(payload.examDuration ?? 0);

    startTime.value = payload.startTime ? new Date(payload.startTime) : null;

    if (startTime.value && examDuration.value > 0) {
      endTime.value = new Date(
          startTime.value.getTime() + examDuration.value * 60 * 60 * 1000
      );
    } else {
      endTime.value = null;
    }

    problems.value = payload.problems ?? [];

    // problems[i].id ↔ codes[i] 인덱스 매핑
    const codes = Array.isArray(payload.codes) ? payload.codes : [];
    for (let i = 0; i < problems.value.length; i++) {
      const pid = problems.value[i]?.id;
      if (!pid) continue;

      const code = codes[i];
      codeByProblemId[pid] = (typeof code === "string") ? code : "";
    }

    // 첫 문제 선택
    if (problems.value.length > 0) {
      currentProblemIndex.value = 0;
      setCurrentProblem(problems.value[0]); // problemData.id 세팅 → userCode가 즉시 해당 코드 반영
    } else {
      currentProblemIndex.value = 0;
      setCurrentProblem(null);
    }
  } catch (err) {
    console.error("코딩 테스트 불러오기 실패:", err);
    const msg =
        err?.response?.data?.message ??
        err?.message ??
        "코딩 테스트 불러오기에 실패했습니다.";
    showAlert(msg, "error", "로딩 실패");
  }
};
// =============================
// 화면 분할 로직
// =============================
const leftWidth = ref(45);
const isDragging = ref(false);

const onMouseMove = (e) => {
  if (!isDragging.value) return;
  const newWidth = (e.clientX / window.innerWidth) * 100;
  if (newWidth > 20 && newWidth < 80) leftWidth.value = newWidth;
};

const stopResize = () => {
  isDragging.value = false;
  document.body.style.cursor = "default";
  document.body.style.userSelect = "auto";
  window.removeEventListener("mousemove", onMouseMove);
  window.removeEventListener("mouseup", stopResize);
};

const startResize = () => {
  isDragging.value = true;
  document.body.style.cursor = "col-resize";
  document.body.style.userSelect = "none";
  window.addEventListener("mousemove", onMouseMove);
  window.addEventListener("mouseup", stopResize);
};

// =============================
// 실행
// =============================
const runCode = async () => {
  if (isCompiling.value) return;

  let errorOutput = "";

  try {
    isCompiling.value = true;
    executionResult.value = "컴파일 중...\n";

    const res = await compileCode({
      code: userCode.value,
      stdin: terminalInput.value,
    });

    if (res) executionResult.value = res.data;
    else executionResult.value = "실행 결과를 받지 못했습니다.";
  } catch (error) {
    console.error("컴파일 실패:", error);

    if (error?.response && error.response.data) {
      if (error.response.data.compile) {
        const { stderr, code: exitCode } = error.response.data.compile;
        if (stderr) errorOutput += stderr;
        else errorOutput += `컴파일 실패 (exit code: ${exitCode})`;
      } else {
        errorOutput +=
            error.response.data.error ||
            error.response.data.message ||
            JSON.stringify(error.response.data);
      }
    } else {
      errorOutput += `네트워크 오류: ${error?.message ?? "알 수 없는 오류"}`;
    }

    executionResult.value = errorOutput;
  } finally {
    isCompiling.value = false;
  }
};

// =============================
// 종료 시각 기준 타이머
// - 이미 종료된 시험으로 들어왔을 때는 alert를 띄우지 않음
// - 진행 중인 시험이 0초가 되는 순간에만 alert
// =============================
const timerIntervalId = ref(null);
const remainingMs = ref(0);
const countdownActive = ref(false);

const timerLabel = computed(() => {
  const ms = Math.max(0, remainingMs.value);
  const totalSec = Math.floor(ms / 1000);

  const h = Math.floor(totalSec / 3600);
  const m = Math.floor((totalSec % 3600) / 60);
  const s = totalSec % 60;

  const pad = (n) => String(n).padStart(2, "0");
  return `${pad(h)}:${pad(m)}:${pad(s)}`;
});

const syncRemaining = () => {
  if (!endTime.value) {
    remainingMs.value = 0;
    return;
  }
  remainingMs.value = endTime.value.getTime() - Date.now();
};

const stopCountdown = () => {
  if (timerIntervalId.value != null) {
    clearInterval(timerIntervalId.value);
    timerIntervalId.value = null;
  }
};

const startCountdown = () => {
  stopCountdown();
  syncRemaining();

  if (remainingMs.value <= 0) {
    countdownActive.value = false;
    return;
  }

  countdownActive.value = true;

  timerIntervalId.value = setInterval(() => {
    syncRemaining();

    if (countdownActive.value && remainingMs.value <= 0) {
      countdownActive.value = false;
      stopCountdown();
      showAlert("코딩 테스트 시간이 종료되었습니다.", "warning", "시간 종료");
    }
  }, 1000);
};

onBeforeUnmount(() => {
  stopCountdown();
  stopResize();
});

// =============================
// Submit 모달
// =============================
const showSubmitModal = ref(false);

const openSubmitModal = () => {
  showSubmitModal.value = true;
};

const closeSubmitModal = () => {
  showSubmitModal.value = false;
};

const submitOne = async (problemId) => {
  const url = `https://www.acmicpc.net/submit/${problemId}`;
  window.open(url, "_blank", "noopener,noreferrer");
};

// 남겨둠(기능 유지)
const submitAll = async () => {
  for (const p of problems.value) {
    await submitOne(p.id);
  }
};

// =============================
// SaveTest (BE 호출은 나중에)
// - 각 문제 코드 저장(localStorage)
// - 저장 완료 알림
// =============================
const getStorageKey = () => {
  const accessCode = route.params.accessCode ?? "unknown";
  return `codingtest:${String(accessCode)}:codes`;
};

const saveTest = async () => {
  const accessCode = route.params.accessCode;

  if (!accessCode) {
    showAlert("접속 코드(accessCode)가 없어 저장할 수 없습니다.", "error", "저장 실패");
    return;
  }

  try {
    // 1) 서버 DTO 구성
    const dto = {
      accessCode: String(accessCode),
      codes: Object.entries(codeByProblemId).map(([problemId, code]) => ({
        problemId: Number(problemId),
        code: String(code ?? ""),
      })),
    };

    // 2) 서버 저장
    await updateCodingTest(dto); // status 200이면 여기까지 정상 통과

    showAlert("저장이 완료되었습니다.", "success", "저장");
  } catch (err) {
    console.error("저장 실패:", err);

    const msg =
        err?.response?.data?.message ??
        err?.response?.data?.error ??
        err?.message ??
        "저장 중 오류가 발생했습니다.";

    showAlert(msg, "error", "저장 실패");
  }
};

// (선택) 자동 복구: 같은 accessCode로 다시 들어오면 이전 저장 코드 복원
const restoreTest = () => {
  try {
    const raw = localStorage.getItem(getStorageKey());
    if (!raw) return;

    const parsed = JSON.parse(raw);
    const codes = parsed?.codes ?? {};
    for (const [k, v] of Object.entries(codes)) {
      codeByProblemId[k] = v;
    }
  } catch (e) {
    console.warn("저장 데이터 복구 실패(무시 가능):", e);
  }
};

// =============================
// 마운트 / 라우트 변경 시 로드
// =============================
const boot = async (accessCode) => {
  if (!accessCode) return;
  await loadCodingTest(accessCode);

  // 문제 로딩 후 복구
  restoreTest();

  startCountdown();
};

onMounted(async () => {
  const accessCode = route.params.accessCode;
  await boot(accessCode);
});

watch(
    () => route.params.accessCode,
    async (newCode, oldCode) => {
      if (newCode && newCode !== oldCode) {
        await boot(newCode);
      }
    }
);
</script>

<template>
  <div class="ide-layout">
    <!-- Header -->
    <header class="main-header">
      <div class="header-left">
        <span class="home-logo-text" @click="goHome"
        ><span style="color: #3396f4">S</span>OJ</span
        >
        <span class="test-name">{{ testTitle }}</span>
      </div>

      <div class="header-right">
        <div class="timer-display">⏱️ {{ timerLabel }}</div>
      </div>
    </header>

    <!-- Workspace -->
    <div class="workspace">
      <!-- Problem Panel (Left) -->
      <section class="panel left-panel" :style="{ width: `${leftWidth}%` }">
        <ProblemPanel :data="problemData" />
      </section>

      <!-- Resizer -->
      <div class="resizer" @mousedown="startResize"></div>

      <!-- Solution Panel (Right) -->
      <section class="panel right-panel">
        <!-- 숫자 탭: 문제 전환 -->
        <div class="tab-header">
          <button
              v-for="(p, idx) in problems"
              :key="p.id ?? idx"
              :class="['tab-btn', { active: currentProblemIndex === idx }]"
              @click="selectProblem(idx)"
              :title="p.title"
          >
            {{ idx + 1 }}
          </button>
        </div>

        <div class="tab-body">
          <CodeEditor v-model="userCode">
            <template #terminal>
              <TerminalPanel :result="executionResult" v-model:inputValue="terminalInput" />
            </template>
          </CodeEditor>
        </div>

        <!-- Footer -->
        <footer class="status-bar">
          <div class="status-left"></div>
          <div class="status-right">
            <button class="action-btn outline" @click="saveTest">Save</button>
            <button class="action-btn primary" @click="runCode">Run</button>
            <button class="action-btn success" @click="openSubmitModal">Submit</button>
          </div>
        </footer>
      </section>
    </div>

    <!-- Submit Modal -->
    <div v-if="showSubmitModal" class="modal-backdrop">
      <div class="submit-modal">
        <div class="submit-modal-header">
          <h3 class="submit-title">제출</h3>
          <button class="submit-close" @click="closeSubmitModal">✕</button>
        </div>

        <p class="submit-subtitle">아래 문제별로 제출할 코드를 확인하고 제출하세요.</p>

        <div class="submit-list">
          <div v-for="(p, idx) in problems" :key="p.id ?? idx" class="submit-card">
            <div class="submit-card-top">
              <div class="submit-problem-title">{{ idx + 1 }}. {{ p.title }}</div>

              <div class="submit-card-actions">
                <button
                    class="copy-btn"
                    :class="{ copied: copiedMap[p.id] }"
                    @click="copyCode(p.id)"
                >
                  {{ copiedMap[p.id] ? "복사 완료" : "복사" }}
                </button>

                <button class="submit-one-btn" @click="submitOne(p.id)">이 문제 제출</button>
              </div>
            </div>

            <div class="submit-code-preview">
              <pre>{{ codeByProblemId[p.id] ?? defaultTemplate }}</pre>
            </div>
          </div>
        </div>

        <div class="submit-actions">
          <button class="submit-action cancel" @click="closeSubmitModal">닫기</button>
        </div>
      </div>
    </div>

    <!-- Alert Modal -->
    <div v-if="alertModal.open" class="alert-backdrop" @mousedown.self="closeAlert">
      <div class="alert-shell" role="dialog" aria-modal="true">
        <div class="alert-head" :class="`t-${alertModal.type}`">
          <div class="alert-title">{{ alertModal.title }}</div>
          <button class="alert-x" type="button" @click="closeAlert">✕</button>
        </div>

        <div class="alert-body">
          <p class="alert-message">{{ alertModal.message }}</p>
        </div>

        <div class="alert-actions">
          <button class="alert-btn" type="button" @click="closeAlert">확인</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style>
body,
html,
#app {
  margin: 0;
  padding: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
}
</style>

<style scoped>
@import url("https://fonts.googleapis.com/css2?family=JetBrains+Mono:wght@400;500&family=Noto+Sans+KR:wght@400;500;700&display=swap");

.ide-layout {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: #fff;
  display: flex;
  flex-direction: column;
  font-family: "Noto Sans KR", sans-serif;
}

/* Header */
.main-header {
  height: 50px;
  background: #2c3e50;
  border-bottom: 1px solid #1a252f;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 16px;
  color: #ecf0f1;
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 16px;
  font-weight: 700;
}

.home-logo-text {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 800;
  color: #ffffff;
  cursor: pointer;
  margin-right: 10px;
  text-shadow: -1px 0 0 #000, 1px 0 0 #000, 0 -1px 0 #000, 0 1px 0 #000;
}

.home-logo-text:hover {
  opacity: 0.9;
}

.test-name {
  font-size: 15px;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.timer-display {
  background: rgba(0, 0, 0, 0.3);
  padding: 4px 12px;
  font-family: "JetBrains Mono", monospace;
  font-size: 14px;
  border-radius: 4px;
}

/* Panels */
.workspace {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.panel {
  display: flex;
  flex-direction: column;
  background: #fff;
  min-width: 200px;
}

.left-panel {
  border-right: 1px solid #ddd;
}

.right-panel {
  flex: 1;
}

/* Resizer */
.resizer {
  width: 5px;
  background: #ecf0f1;
  border-left: 1px solid #bdc3c7;
  border-right: 1px solid #bdc3c7;
  cursor: col-resize;
  z-index: 10;
}

.resizer:hover,
.resizer:active {
  background: #3498db;
}

/* 숫자 탭 */
.tab-header {
  height: 40px;
  background: #ecf0f1;
  border-bottom: 1px solid #bdc3c7;
  display: flex;
}

.tab-btn {
  padding: 0 24px;
  height: 100%;
  border: none;
  border-right: 1px solid #bdc3c7;
  background: transparent;
  color: #7f8c8d;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  border-radius: 0;
}

.tab-btn.active {
  background: #fff;
  color: #3498db;
  border-top: 3px solid #3498db;
}

.tab-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-height: 0;
}

/* Footer */
.status-bar {
  height: 36px;
  background: #34495e;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 8px;
  color: #ecf0f1;
  font-size: 12px;
  border-top: 1px solid #2c3e50;
  flex-shrink: 0;
}

.status-left,
.status-right {
  display: flex;
  gap: 8px;
}

.action-btn {
  height: 24px;
  padding: 0 16px;
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
  border: none;
  border-radius: 0;
}

.action-btn.outline {
  background: transparent;
  border: 1px solid #7f8c8d;
  color: #bdc3c7;
}

.action-btn.outline:hover {
  border-color: #ecf0f1;
  color: #fff;
}

.action-btn.primary {
  background: #3498db;
  color: #fff;
}

.action-btn.primary:hover {
  background: #2980b9;
}

.action-btn.success {
  background: #27ae60;
  color: #fff;
}

.action-btn.success:hover {
  background: #2ecc71;
}

/* ===== Submit Modal ===== */
.modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

/* 모달 자체 높이를 고정(화면 기준) */
.submit-modal {
  width: min(920px, 92vw);
  height: 85vh;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  overflow: hidden;

  display: flex;
  flex-direction: column;
}

.submit-modal-header {
  flex: 0 0 auto;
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
  flex: 0 0 auto;
  margin: 0;
  padding: 10px 16px;
  font-size: 12px;
  color: #7f8c8d;
  border-bottom: 1px solid #eee;
}

/* 리스트 영역만 스크롤 */
.submit-list {
  flex: 1 1 auto;
  min-height: 0;
  overflow-y: auto;
  overflow-x: hidden;

  padding: 14px 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;

  scrollbar-gutter: stable;
}

/* 한 카드 높이 고정 */
.submit-card {
  border: 1px solid #e6e6e6;
  border-radius: 8px;
  overflow: hidden;
  background: #fff;

  display: flex;
  flex-direction: column;
  flex: 0 0 220px;
}

.submit-card-top {
  flex: 0 0 48px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  background: #f7f9fb;
  border-bottom: 1px solid #e6e6e6;
}

.submit-problem-title {
  font-size: 13px;
  font-weight: 700;
  color: #2c3e50;
}

.submit-one-btn {
  height: 26px;
  padding: 0 10px;
  font-size: 11px;
  font-weight: 700;
  border-radius: 6px;
  border: 1px solid #27ae60;
  background: transparent;
  color: #27ae60;
  cursor: pointer;
}

.submit-one-btn:hover {
  background: rgba(39, 174, 96, 0.08);
}

.submit-code-preview {
  flex: 1 1 auto;
  min-height: 0;
  overflow: auto;

  background: #0f172a;
  color: #e5e7eb;
  font-family: "JetBrains Mono", monospace;
  font-size: 12px;
  padding: 10px 12px;
}

.submit-code-preview pre {
  margin: 0;
  white-space: pre;
  overflow-x: auto;
}

.submit-actions {
  flex: 0 0 auto;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  padding: 12px 16px;
  border-top: 1px solid #eee;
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

.submit-card-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.copy-btn {
  height: 26px;
  padding: 0 10px;
  font-size: 11px;
  font-weight: 700;
  border-radius: 6px;
  border: 1px solid #3498db;
  background: transparent;
  color: #3498db;
  cursor: pointer;
}

.copy-btn:hover {
  background: rgba(52, 152, 219, 0.08);
}

.copy-btn.copied {
  background: #3498db;
  color: #fff;
  border-color: #3498db;
}

/* ===== Alert Modal ===== */
.alert-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1200; /* submit 모달보다 위 */
}

.alert-shell {
  width: 360px;
  max-width: calc(100vw - 32px);
  background: #ffffff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 18px 60px rgba(0, 0, 0, 0.35);
  border: 1px solid rgba(0, 0, 0, 0.08);
}

.alert-head {
  height: 42px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 12px;
  color: #ffffff;
}

.alert-head.t-success {
  background: #27ae60;
}
.alert-head.t-error {
  background: #e74c3c;
}
.alert-head.t-warning {
  background: #f39c12;
}
.alert-head.t-info {
  background: #3498db;
}

.alert-title {
  font-size: 13px;
  font-weight: 900;
  letter-spacing: 0.2px;
}

.alert-x {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  border: 1px solid rgba(255, 255, 255, 0.35);
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
  cursor: pointer;
}

.alert-x:hover {
  background: rgba(255, 255, 255, 0.22);
}

.alert-body {
  padding: 14px;
}

.alert-message {
  margin: 0;
  font-size: 13px;
  color: #2c3e50;
  line-height: 1.4;
  white-space: pre-line;
}

.alert-actions {
  padding: 0 14px 14px;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

.alert-btn {
  height: 34px;
  padding: 0 14px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 900;
  cursor: pointer;
  background: #2c3e50;
  border: 1px solid rgba(0, 0, 0, 0.1);
  color: #ffffff;
}

.alert-btn:hover {
  filter: brightness(0.95);
}
</style>
