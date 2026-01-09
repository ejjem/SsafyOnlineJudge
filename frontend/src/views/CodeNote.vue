<script setup>
import { ref, reactive, onMounted, watch, computed, onBeforeUnmount } from "vue";
import { useRoute, useRouter } from "vue-router";

import { renderMathInHtml } from "@/utils/mathRender";
import ProblemPanel from "@/components/ProblemPanel.vue";
import CodeEditor from "@/components/CodeEditor.vue";
import TerminalPanel from "@/components/TerminalPanel.vue";
import MemoPad from "@/components/MemoPad.vue";
import AiChat from "@/components/AiChat.vue";

import { generateAI } from "@/api/ai";
import { createProblem } from "@/api/problem";
import { getCodeNote, updateCodeNote } from "@/api/codenote.js";
import { compileCode } from "@/api/compile.js";

const route = useRoute();
const router = useRouter();

const goHome = () => {
  router.push("/");
};

// --- 상태 및 데이터 ---
const currentTab = ref("code");
const userCode = ref(``);
const userMemo = ref("");
const state = ref("");
const lastUpdate = ref("");
const executionResult = ref("");
const terminalInput = ref("");
const isCompiling = ref(false);

// 화면 분할 로직
const leftWidth = ref(45);
const isDragging = ref(false);

const startResize = () => {
  isDragging.value = true;
  document.body.style.cursor = "col-resize";
  document.body.style.userSelect = "none";
  window.addEventListener("mousemove", onMouseMove);
  window.addEventListener("mouseup", stopResize);
};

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

// 문제 데이터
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

// =============================
// 공통 Alert 모달 (브라우저 alert 대체)
// =============================
const alertModal = reactive({
  open: false,
  type: "info", // "success" | "error" | "warning" | "info"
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

// --- 문제 불러오기 함수 ---
const loadProblem = async (id) => {
  try {
    const data = await createProblem(id);

    problemData.id = data.id;
    problemData.title = data.title;
    problemData.timeLimit = data.timeLimit;
    problemData.memoryLimit = data.memoryLimit;
    problemData.description = renderMathInHtml(data.problemContent);
    problemData.inputDesc = renderMathInHtml(data.inputContent);
    problemData.outputDesc = renderMathInHtml(data.outputContent);
    problemData.limitDesc = renderMathInHtml(data.limitContent);
    problemData.examples = data.examples.map((ex) => ({
      input: ex.input_example,
      output: ex.output_example,
    }));
  } catch (err) {
    console.error("문제 불러오기 실패:", err);
    showAlert("문제 정보를 불러오지 못했습니다.", "error", "문제 로딩 실패");
  }
};

// --- 코드, 메모 불러오기 함수 ---
const loadCodeNote = async (id) => {
  try {
    const res = await getCodeNote(id);
    userCode.value = res.code ?? "";
    userMemo.value = res.memo ?? "";
    state.value = res.state ?? "IN_PROGRESS";
    lastUpdate.value = res.updatedAt ?? res.updated_at ?? "";
  } catch (err) {
    console.error("CodeNote 불러오기 실패:", err);
    // CodeNote 없는 케이스일 수도 있으니 에러 alert은 과하지 않게
  }
};

onMounted(() => {
  const id = route.params.id;
  if (id) {
    loadProblem(id);
    loadCodeNote(id);
  }
});

watch(
    () => route.params.id,
    (newId, oldId) => {
      if (newId && newId !== oldId) {
        loadProblem(newId);
        loadCodeNote(newId);
      }
    }
);

const chatMessages = reactive([
  { role: "ai", text: "안녕하세요! 문제 풀이 중 막히는 부분이 있다면 언제든지 도와드릴게요.\n" +
        "아래 버튼을 누르면 상황에 맞는 도움을 바로 받을 수 있어요.\n" +
        "현재 모델: " + "**gemini 2.5 pro**\n" +
        "- **문제 해설**\n" +
        "문제를 어떻게 해석해야 하는지부터 어떤 알고리즘을 써야 하는지, 그리고 Java 기준으로 구현 흐름까지 차근차근 설명해줘요.\n" +
        "- **힌트 요청**\n" +
        "정답이나 코드는 직접 알려주지 않고, 혼자 풀 수 있도록 방향만 잡아주는 힌트를 제공해요.\n" +
        "- **디버깅 요청**\n" +
        "지금 작성한 코드에서 어디가 잘못됐는지, 왜 오류가 나는지 원인과 해결 방법을 중심으로 설명해줘요.\n" +
        "- **코드 개선**\n" +
        "동작은 하지만 아쉬운 부분이 있는 코드라면, 가독성·성능·엣지 케이스 관점에서 더 좋은 형태로 개선 포인트를 알려줘요.\n" +
        "- **시간·공간복잡도**\n" +
        "현재 코드가 어느 정도의 시간·공간복잡도를 가지는지 근거와 함께 정확하게 분석해줘요.\n" +
        "- **반례 찾기**\n" +
        "이 코드가 틀릴 수 있는 대표적인 입력 예시를 찾아주고, 왜 그 경우에 실패하는지도 같이 설명해줘요." },
]);

// 코드 실행 핸들러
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

    if (res) {
      executionResult.value = res.data;
    } else {
      executionResult.value = "실행 결과를 받지 못했습니다.";
    }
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

const onSendAI = async ({ displayText, prompt }) => {
  chatMessages.push({ role: "user", text: displayText });

  const pendingIndex =
      chatMessages.push({ role: "ai", text: "답변 생성 중..." }) - 1;

  try {
    const aiText = await generateAI(prompt);

    chatMessages[pendingIndex] = {
      role: "ai",
      text: aiText?.trim() ? aiText : "(응답이 비어 있습니다.)",
    };
  } catch (e) {
    console.error("AI 요청 실패:", e);
    chatMessages[pendingIndex] = {
      role: "ai",
      text: "AI 요청 중 오류가 발생했습니다. 잠시 후 다시 시도해주세요.",
    };
  }
};

// =============================
// 타이머 관련 상태 & 로직
// =============================
const showTimerModal = ref(false);

const timerHourInput = ref(0);
const timerMinuteInput = ref(30);
const timerSecondInput = ref(0);

const configuredDuration = ref(30 * 60);
const timerRemaining = ref(configuredDuration.value);

const timerRunning = ref(false);
const timerIntervalId = ref(null);

const timerLabel = computed(() => {
  const total = timerRemaining.value;
  const h = Math.floor(total / 3600);
  const m = Math.floor((total % 3600) / 60);
  const s = total % 60;

  const pad = (n) => String(n).padStart(2, "0");
  return `${pad(h)}:${pad(m)}:${pad(s)}`;
});

const openTimerModal = () => {
  showTimerModal.value = true;
};

const closeTimerModal = () => {
  showTimerModal.value = false;
};

const clearTimerInterval = () => {
  if (timerIntervalId.value !== null) {
    clearInterval(timerIntervalId.value);
    timerIntervalId.value = null;
  }
  timerRunning.value = false;
};

const applyPresetMinutes = (minutes) => {
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;

  timerHourInput.value = h;
  timerMinuteInput.value = m;
  timerSecondInput.value = 0;
};

const applyTimerSetting = () => {
  const h = Number(timerHourInput.value) || 0;
  const m = Number(timerMinuteInput.value) || 0;
  const s = Number(timerSecondInput.value) || 0;

  const totalSeconds = h * 3600 + m * 60 + s;

  if (totalSeconds <= 0) {
    showAlert("1초 이상으로 타이머를 설정해주세요.", "warning", "타이머 설정");
    return;
  }

  configuredDuration.value = totalSeconds;

  if (!timerRunning.value) {
    timerRemaining.value = configuredDuration.value;
  }

  showTimerModal.value = false;
};

const startTimer = () => {
  if (timerRunning.value) return;

  if (timerRemaining.value <= 0) {
    if (configuredDuration.value <= 0) {
      showAlert("먼저 타이머 시간을 설정해주세요.", "warning", "타이머");
      return;
    }
    timerRemaining.value = configuredDuration.value;
  }

  timerRunning.value = true;

  timerIntervalId.value = setInterval(() => {
    if (timerRemaining.value > 0) {
      timerRemaining.value -= 1;
    } else {
      clearTimerInterval();
      showAlert("타이머가 종료되었습니다.", "info", "타이머");
    }
  }, 1000);
};

const pauseTimer = () => {
  if (!timerRunning.value) return;
  clearTimerInterval();
};

const resetTimer = () => {
  clearTimerInterval();
  timerRemaining.value = configuredDuration.value;
};

onBeforeUnmount(() => {
  clearTimerInterval();
  stopResize();
});

const openBaekjoonSubmit = () => {
  const id = problemData.id || route.params.id;

  if (!id) {
    showAlert("문제 번호를 확인할 수 없습니다.", "error", "Submit");
    return;
  }

  const url = `https://www.acmicpc.net/submit/${id}`;
  window.open(url, "_blank", "noopener,noreferrer");
};

const saveCodeNote = async () => {
  try {
    const res = await updateCodeNote(problemData.id, {
      code: userCode.value,
      memo: userMemo.value,
      state: state.value,
    });

    if (!res) throw new Error("저장 실패");

    // 응답 구조가 섞여 있을 가능성 대비
    const updated =
        res?.data?.updatedAt ?? res?.updatedAt ?? res?.updated_at ?? null;

    if (updated) lastUpdate.value = updated;

    showAlert("저장이 완료되었습니다.", "success", "저장");
  } catch (error) {
    console.error("CodeNote 저장 중 오류:", error);
    showAlert("저장 중 오류가 발생했습니다. 다시 시도해주세요.", "error", "저장 실패");
  }
};

const toggleCodeState = () => {
  state.value = state.value === "IN_PROGRESS" ? "DONE" : "IN_PROGRESS";
};

const lastUpdateLabel = computed(() => {
  const v = lastUpdate.value;
  if (!v) return "-";

  const d = new Date(v);
  if (Number.isNaN(d.getTime())) return v;

  const yyyy = d.getFullYear();
  const mm = String(d.getMonth() + 1).padStart(2, "0");
  const dd = String(d.getDate()).padStart(2, "0");
  const hh = String(d.getHours()).padStart(2, "0");
  const mi = String(d.getMinutes()).padStart(2, "0");

  return `${yyyy}.${mm}.${dd} ${hh}:${mi}`;
});
</script>

<template>
  <div class="ide-layout">
    <!-- Header -->
    <header class="main-header">
      <div class="header-left">
        <span class="home-logo-text" @click="goHome"> <span style="color: #3396F4;">S</span>OJ </span>

        <span class="problem-name">
          <span class="p-id">{{ problemData.id }}번</span>
          {{ problemData.title }}
        </span>
      </div>

      <div class="header-right">
        <div class="timer-display">⏱️ {{ timerLabel }}</div>

        <button class="timer-btn" @click="openTimerModal">타이머 설정</button>

        <button class="timer-control-btn start" @click="startTimer">시작</button>
        <button class="timer-control-btn stop" @click="pauseTimer">정지</button>
        <button class="timer-control-btn reset" @click="resetTimer">초기화</button>
      </div>
    </header>

    <!-- Workspace -->
    <div class="workspace">
      <!-- 1. Problem Panel (Left) -->
      <section class="panel left-panel" :style="{ width: `${leftWidth}%` }">
        <ProblemPanel :data="problemData" />
      </section>

      <!-- Resizer -->
      <div class="resizer" @mousedown="startResize"></div>

      <!-- 2. Solution Panel (Right) -->
      <section class="panel right-panel">
        <!-- Tab Header -->
        <div class="tab-header">
          <button
              v-for="tab in ['code', 'memo', 'ai']"
              :key="tab"
              :class="['tab-btn', { active: currentTab === tab }]"
              @click="currentTab = tab"
          >
            {{ tab === "code" ? "CODE" : tab === "memo" ? "MEMO" : "AI CHAT" }}
          </button>

          <div class="last-update">
            마지막 수정 시간 :
            <span class="last-update-value">{{ lastUpdateLabel }}</span>
          </div>
        </div>

        <!-- Tab Body -->
        <div class="tab-body">
          <template v-if="currentTab === 'code'">
            <CodeEditor v-model="userCode">
              <template #terminal>
                <TerminalPanel :result="executionResult" v-model:inputValue="terminalInput" />
              </template>
            </CodeEditor>
          </template>

          <MemoPad v-else-if="currentTab === 'memo'" v-model="userMemo" />

          <AiChat
              v-else-if="currentTab === 'ai'"
              :messages="chatMessages"
              :problemId="problemData.id"
              :problemTitle="problemData.title"
              :userCode="userCode"
              @send="onSendAI"
          />
        </div>

        <!-- Status Bar -->
        <footer class="status-bar">
          <div class="status-left"></div>

          <div class="status-right">
            <button
                class="state-toggle"
                :class="state === 'IN_PROGRESS' ? 'in-progress' : 'done'"
                @click="toggleCodeState"
                type="button"
            >
              <span class="toggle-label left" :class="{ active: state === 'IN_PROGRESS' }"
              >풀이중</span
              >
              <span class="toggle-knob"></span>
              <span class="toggle-label right" :class="{ active: state !== 'IN_PROGRESS' }"
              >풀이 완료</span
              >
            </button>

            <button class="action-btn outline" @click="saveCodeNote">Save</button>
            <button class="action-btn primary" @click="runCode">Run</button>
            <button class="action-btn success" @click="openBaekjoonSubmit">Submit</button>
          </div>
        </footer>
      </section>
    </div>

    <!-- ===========================
         타이머 설정 모달 (Submit 모달 톤으로 통일)
         =========================== -->
    <div v-if="showTimerModal" class="modal-backdrop" @mousedown.self="closeTimerModal">
      <div class="modal-shell">
        <div class="modal-head">
          <h3 class="modal-title">타이머 설정</h3>
          <button class="modal-x" type="button" @click="closeTimerModal">✕</button>
        </div>

        <div class="modal-body">
          <p class="modal-subtitle">원하는 시간을 설정하거나 프리셋을 선택해주세요.</p>

          <div class="preset-row">
            <button class="preset-btn" @click="applyPresetMinutes(30)">30분</button>
            <button class="preset-btn" @click="applyPresetMinutes(60)">1시간</button>
          </div>

          <div class="time-input-row">
            <div class="time-input-group">
              <label>시</label>
              <input type="number" min="0" max="99" v-model.number="timerHourInput" />
            </div>
            <div class="time-input-group">
              <label>분</label>
              <input type="number" min="0" max="59" v-model.number="timerMinuteInput" />
            </div>
            <div class="time-input-group">
              <label>초</label>
              <input type="number" min="0" max="59" v-model.number="timerSecondInput" />
            </div>
          </div>
        </div>

        <div class="modal-actions">
          <button class="modal-btn cancel" @click="closeTimerModal">취소</button>
          <button class="modal-btn confirm" @click="applyTimerSetting">적용</button>
        </div>
      </div>
    </div>

    <!-- ===========================
         공통 Alert 모달 (기존 alert() 대체)
         =========================== -->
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
/* Global Reset */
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

/* Main Layout */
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

.p-id {
  color: #3498db;
  margin-right: 4px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* Timer */
.timer-display {
  background: rgba(0, 0, 0, 0.3);
  padding: 4px 12px;
  font-family: "JetBrains Mono", monospace;
  font-size: 14px;
  border-radius: 4px;
}
.timer-btn {
  height: 28px;
  padding: 0 10px;
  font-size: 11px;
  font-weight: 600;
  border-radius: 4px;
  border: 1px solid #7f8c8d;
  background: transparent;
  color: #ecf0f1;
  cursor: pointer;
}
.timer-btn:hover {
  background: rgba(255, 255, 255, 0.12);
}
.timer-control-btn {
  height: 28px;
  padding: 0 10px;
  font-size: 11px;
  font-weight: 600;
  border-radius: 4px;
  border: 1px solid transparent;
  cursor: pointer;
}
.timer-control-btn.start {
  border-color: #2ecc71;
  background: transparent;
  color: #2ecc71;
}
.timer-control-btn.start:hover {
  background: rgba(46, 204, 113, 0.1);
}
.timer-control-btn.stop {
  border-color: #e74c3c;
  background: transparent;
  color: #e74c3c;
}
.timer-control-btn.stop:hover {
  background: rgba(231, 76, 60, 0.1);
}
.timer-control-btn.reset {
  border-color: #f1c40f;
  background: transparent;
  color: #f1c40f;
}
.timer-control-btn.reset:hover {
  background: rgba(241, 196, 15, 0.1);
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

.resizer:hover {
  background: #3498db;
}

/* Tab Header */
.tab-header {
  height: 40px;
  background: #ecf0f1;
  border-bottom: 1px solid #bdc3c7;
  display: flex;
  align-items: center;
  overflow: hidden;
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
}

.tab-btn.active {
  background: #fff;
  color: #3498db;
  border-top: 3px solid #3498db;
}

/* 마지막 수정 시간 */
.last-update {
  margin-left: auto;
  padding: 0 12px;
  font-size: 12px;
  color: #7f8c8d;
  display: flex;
  align-items: center;
  gap: 6px;
  white-space: nowrap;
  border-left: 1px solid #bdc3c7;
  height: 100%;
}

.last-update-value {
  font-family: "JetBrains Mono", monospace;
  font-size: 12px;
  color: #2c3e50;
  font-weight: 600;
}

/* Tab Body */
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
  gap: 6px;
}

/* Action Buttons */
.action-btn {
  height: 24px;
  padding: 0 16px;
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
  border: none;
}

.action-btn.outline {
  background: transparent;
  border: 1px solid #7f8c8d;
  color: #bdc3c7;
}

.action-btn.primary {
  background: #3498db;
  color: #fff;
}

.action-btn.success {
  background: #27ae60;
  color: #fff;
}

/* 풀이 상태 토글 */
.state-toggle {
  height: 24px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 0 10px;
  background: transparent;
  border: 1px solid #7f8c8d;
  color: #bdc3c7;
  cursor: pointer;
  font-size: 11px;
  font-weight: 600;
  border-radius: 999px;
  transition: all 0.2s;
}

.state-toggle.in-progress {
  border-color: rgba(231, 76, 60, 0.75);
}

.state-toggle.done {
  border-color: rgba(52, 152, 219, 0.85);
}

.toggle-label {
  color: rgba(236, 240, 241, 0.6);
}

.toggle-label.active {
  color: #ffffff;
}

.toggle-knob {
  width: 30px;
  height: 14px;
  border-radius: 999px;
  background: rgba(236, 240, 241, 0.25);
  position: relative;
}

.toggle-knob::after {
  content: "";
  position: absolute;
  top: 1px;
  left: 1px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #ecf0f1;
  transition: left 0.2s;
}

.state-toggle.done .toggle-knob::after {
  left: 17px;
}

.state-toggle.in-progress .toggle-knob {
  background: rgba(231, 76, 60, 0.35);
}

.state-toggle.done .toggle-knob {
  background: rgba(52, 152, 219, 0.35);
}

/* ===========================
   공통 모달 톤 (Submit 모달 느낌)
   =========================== */
.modal-backdrop,
.alert-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

/* 타이머 모달 */
.modal-shell {
  width: 380px;
  max-width: calc(100vw - 32px);
  background: #ffffff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 18px 60px rgba(0, 0, 0, 0.35);
  border: 1px solid rgba(0, 0, 0, 0.08);
}

.modal-head {
  height: 44px;
  background: #2c3e50;
  color: #ecf0f1;
  display: flex;
  align-items: center;
  padding: 0 12px;
  justify-content: space-between;
}

.modal-title {
  margin: 0;
  font-size: 14px;
  font-weight: 800;
  letter-spacing: 0.2px;
}

.modal-x {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  border: 1px solid rgba(236, 240, 241, 0.35);
  background: rgba(236, 240, 241, 0.08);
  color: #ecf0f1;
  cursor: pointer;
}

.modal-x:hover {
  background: rgba(236, 240, 241, 0.18);
}

.modal-body {
  padding: 14px 14px 8px;
}

.modal-subtitle {
  margin: 0 0 12px;
  font-size: 12px;
  color: #7f8c8d;
}

.preset-row {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.preset-btn {
  flex: 1;
  height: 32px;
  border-radius: 8px;
  border: 1px solid rgba(52, 152, 219, 0.35);
  background: rgba(52, 152, 219, 0.08);
  color: #2c3e50;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
}

.preset-btn:hover {
  background: rgba(52, 152, 219, 0.14);
}

.time-input-row {
  display: flex;
  gap: 10px;
}

.time-input-group {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.time-input-group label {
  font-size: 11px;
  color: #7f8c8d;
  font-weight: 700;
}

.time-input-group input {
  height: 34px;
  border-radius: 8px;
  border: 1px solid rgba(0, 0, 0, 0.15);
  padding: 0 10px;
  font-size: 13px;
  outline: none;
}

.time-input-group input:focus {
  border-color: rgba(52, 152, 219, 0.85);
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.12);
}

.modal-actions {
  padding: 12px 14px 14px;
  display: flex;
  gap: 8px;
  justify-content: flex-end;
  border-top: 1px solid rgba(0, 0, 0, 0.06);
}

.modal-btn {
  height: 34px;
  padding: 0 14px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 800;
  cursor: pointer;
  border: 1px solid transparent;
}

.modal-btn.cancel {
  background: #ffffff;
  border-color: rgba(0, 0, 0, 0.18);
  color: #2c3e50;
}

.modal-btn.cancel:hover {
  background: rgba(0, 0, 0, 0.03);
}

.modal-btn.confirm {
  background: #3498db;
  color: #ffffff;
}

.modal-btn.confirm:hover {
  filter: brightness(0.95);
}

/* ===========================
   공통 Alert 모달 (상단 컬러 헤더)
   =========================== */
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
