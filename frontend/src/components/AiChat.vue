<script setup>
import { nextTick, ref, watch, computed } from "vue";
import { marked } from "marked";

const props = defineProps({
  messages: { type: Array, required: true },
  problemId: { type: [String, Number], default: null },
  problemTitle: { type: String, default: "" },
  userCode: { type: String, default: "" },
});

const emit = defineEmits(["send"]);

const logsRef = ref(null);

const scrollToBottom = async () => {
  await nextTick();
  const el = logsRef.value;
  if (!el) return;
  el.scrollTop = el.scrollHeight;
};

watch(
    () => props.messages.length,
    () => scrollToBottom(),
    { flush: "post" }
);

const renderMarkdown = (text) => {
  if (!text) return "";
  return marked.parse(text);
};

const buildPrompt = (template) => {
  const pid = props.problemId ?? "알 수 없음";
  const title = (props.problemTitle || "").trim() || "(제목 없음)";
  const code = (props.userCode || "").trim() || "(코드 없음)";

  return template
      .replaceAll("{problemId}", String(pid))
      .replaceAll("{problemTitle}", title)
      .replaceAll("{userCode}", code);
};

const quickPrompts = computed(() => [
  {
    label: "문제 해설",
    displayText: "이 문제에 대해서 설명해주고 풀이를 해줘",
    promptTemplate:
        "현재 나는 백준 {problemId}번 문제, {problemTitle}를 풀고 있어. 이 문제에 대해서 다음과 같이 해설해줘. 1) 문제 분석 2) 알고리즘 선택과 선택 이유 3) java 언어를 통한 실제 구현 방법 및 실제 코드.",
  },
  {
    label: "힌트 요청",
    displayText: "이 문제를 풀기 위한 힌트를 제공해줘",
    promptTemplate:
        "현재 나는 백준 {problemId}번 문제({problemTitle})를 풀고 있어. 이 문제를 혼자서 풀기 조금 어려운데, 문제 해결을 위한 전략적인 힌트를 부탁해. 이 때 절대 실제 코드나 답에 대해서 직접적으로 언급하지 말고 정확하게 힌트만 줘야해.",
  },
  {
    label: "디버깅 요청",
    displayText: "내 코드의 문제점을 고쳐줘",
    promptTemplate:
        "현재 나는 백준 {problemId}번 문제({problemTitle})를 풀고 있고, 내 코드는 다음과 같아:\n\n{userCode}\n\n내 코드에 오류가 있는데(문법상 오류 혹은 구현 과정에서의 오류) 해당 오류의 원인이 뭐고, 어떻게 해결해야 하는지 알려줘.",
  },
  {
    label: "코드 개선",
    displayText: "내 코드의 개선점을 알려줘",
    promptTemplate:
        "현재 나는 백준 {problemId}번 문제({problemTitle})를 풀고 있고, 내 코드는 다음과 같아:\n\n{userCode}\n\n코드를 더 깔끔하고 안정적으로 개선해줘. (가독성/성능/엣지케이스/불필요한 로직 제거 관점)",
  },
  {
    label: "시간·공간복잡도",
    displayText: "내 코드의 시간·공간복잡도를 분석해줘",
    promptTemplate:
        "현재 나는 백준 {problemId}번 문제({problemTitle})를 풀고 있고, 내 코드는 다음과 같아:\n\n{userCode}\n\n시간복잡도와 공간복잡도를 근거와 함께 분석해줘. 이 때 정확하게 시간복잡도와 공간복잡도에 대해서만 언급해주고, 이 외 개선사항 같은 추가 정보는 말하지 말아줘.",
  },
  {
    label: "반례 찾기",
    displayText: "내 코드의 반례 찾아줘",
    promptTemplate:
        "현재 나는 백준 {problemId}번 문제({problemTitle})를 풀고 있고, 내 코드는 다음과 같아:\n\n{userCode}\n\n이 코드가 틀릴 수 있는 반례(입력 케이스)의 대표 예시를 찾아주고 해당 반례에서 왜 실패하는지 이유도 같이 설명해줘.",
  },
]);

const onClickPrompt = (item) => {
  const prompt = buildPrompt(item.promptTemplate);
  emit("send", { displayText: item.displayText, prompt });
};
</script>


<template>

  <div class="view-ai">
    <div class="chat-logs" ref="logsRef">
      <div
          v-for="(msg, i) in messages"
          :key="i"
          :class="['chat-bubble', msg.role]"
      >
        <div
            class="bubble-text"
            v-if="msg.role === 'user'"
        >
          {{ msg.text }}
        </div>

        <div
            class="bubble-text markdown"
            v-else
            v-html="renderMarkdown(msg.text)"
        ></div>
      </div>
    </div>

    <div class="chat-quick-row">
      <button
          v-for="(item, idx) in quickPrompts"
          :key="idx"
          class="quick-btn"
          type="button"
          @click="onClickPrompt(item)"
      >
        {{ item.label }}
      </button>
    </div>
  </div>
</template>

<style scoped>
.view-ai {
  flex: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #f4f6f6;
}

.chat-logs {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.chat-bubble {
  max-width: 80%;
  padding: 12px;
  border: 1px solid #bdc3c7;
  font-size: 14px;
  line-height: 1.4;
  border-radius: 0;
  background: #fff;
  white-space: pre-wrap;
  word-break: break-word;
}

.chat-bubble.ai {
  align-self: flex-start;
  border-left: 4px solid #3498db;
}

.chat-bubble.user {
  align-self: flex-end;
  background: #3498db;
  color: #fff;
  border: none;
}

.chat-quick-row {
  padding: 10px;
  background: #fff;
  border-top: 1px solid #bdc3c7;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}

.quick-btn {
  padding: 10px 8px;
  background: #fff;
  color: #2c3e50;
  border: 1px solid #bdc3c7;
  font-weight: 700;
  cursor: pointer;
  border-radius: 0;
  font-size: 13px;
  line-height: 1.2;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.quick-btn:hover {
  background: #f4f6f6;
}

.quick-btn:active {
  transform: translateY(1px);
}

.bubble-text.markdown {
  line-height: 1.6;
}

/* headings */
.bubble-text.markdown h1 {
  font-size: 18px;
  margin: 8px 0;
}
.bubble-text.markdown h2 {
  font-size: 16px;
  margin: 8px 0;
}
.bubble-text.markdown h3 {
  font-size: 14px;
  margin: 6px 0;
}

/* lists */
.bubble-text.markdown ul,
.bubble-text.markdown ol {
  padding-left: 18px;
  margin: 6px 0;
}

/* inline code */
.bubble-text.markdown code {
  background: #f4f4f4;
  padding: 2px 4px;
  border-radius: 3px;
  font-family: 'JetBrains Mono', monospace;
  font-size: 13px;
}

/* code block */
.bubble-text.markdown pre {
  background: #1e1e1e;
  color: #e5e7eb;
  padding: 10px;
  border-radius: 4px;
  overflow-x: auto;
  margin: 8px 0;
}

/* links */
.bubble-text.markdown a {
  color: #3498db;
  text-decoration: underline;
}
</style>
