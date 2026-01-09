<script setup>
import { ref, onBeforeUnmount } from 'vue';

const props = defineProps({
  // 실행 결과 출력용
  result: {
    type: String,
    default: '',
  },
  // (선택) 부모에서 v-model:inputValue로 사용할 수 있게
  inputValue: {
    type: String,
    default: '',
  },
});

const emit = defineEmits(['update:inputValue']);

const onInputChange = (e) => {
  const target = e.target;
  emit('update:inputValue', target.value);
};

/* -----------------------------
   좌/우 리사이즈 관련 상태
----------------------------- */
const termBodyRef = ref(null);
const leftWidth = ref(50); // 좌측 INPUT 영역 너비(%)
const isDragging = ref(false);

const onDrag = (e) => {
  if (!isDragging.value || !termBodyRef.value) return;

  const rect = termBodyRef.value.getBoundingClientRect();
  const offsetX = e.clientX - rect.left;
  let percent = (offsetX / rect.width) * 100;

  // 너무 극단적이지 않게 최소/최대 폭 제한
  if (percent < 20) percent = 20;
  if (percent > 80) percent = 80;

  leftWidth.value = percent;
};

const stopDrag = () => {
  if (!isDragging.value) return;
  isDragging.value = false;
  document.body.style.cursor = 'default';
  document.body.style.userSelect = 'auto';
  window.removeEventListener('mousemove', onDrag);
  window.removeEventListener('mouseup', stopDrag);
};

const startDrag = () => {
  isDragging.value = true;
  document.body.style.cursor = 'col-resize';
  document.body.style.userSelect = 'none';
  window.addEventListener('mousemove', onDrag);
  window.addEventListener('mouseup', stopDrag);
};

onBeforeUnmount(() => {
  stopDrag();
});
</script>

<template>
  <div class="terminal-area">
    <!-- 상단 헤더: Input | Output (몸통 비율과 동기화) -->
    <div class="term-header">
      <div
        class="term-header-left"
        :style="{ width: leftWidth + '%' }"
      >
        INPUT
      </div>
      <div
        class="term-header-right"
        :style="{ width: (100 - leftWidth) + '%' }"
      >
        OUTPUT
      </div>
    </div>

    <!-- 본문 영역: 좌측 입력, 가운데 리사이저, 우측 출력 -->
    <div class="term-body" ref="termBodyRef">
      <!-- Input -->
      <div
        class="term-pane term-input"
        :style="{ width: leftWidth + '%' }"
      >
        <textarea
          class="term-input-textarea"
          :value="inputValue"
          @input="onInputChange"
          placeholder="프로그램에 전달할 입력값을 작성하세요."
          spellcheck="false"
        ></textarea>
      </div>

      <!-- 가운데 수직 리사이저 (얇은 직선) -->
      <div class="term-resizer" @mousedown="startDrag"></div>

      <!-- Output -->
      <div
        class="term-pane term-output"
        :style="{ width: (100 - leftWidth) + '%' }"
      >
        <pre class="term-output-pre">
{{ result || '실행 대기 중...' }}
        </pre>
      </div>
    </div>
  </div>
</template>

<style scoped>
.terminal-area {
  height: 100%;
  background: #fff;
  display: flex;
  flex-direction: column;
  border-top: 1px solid #bdc3c7;
  border-left: 1px solid #bdc3c7;
  border-right: 1px solid #bdc3c7;
}

/* 상단 헤더 */
.term-header {
  display: flex;
  background: #f4f6f6;
  border-bottom: 1px solid #bdc3c7;
  font-size: 11px;
  font-weight: 700;
  color: #7f8c8d;
  text-transform: uppercase;
}

.term-header-left,
.term-header-right {
  padding: 6px 12px;
  box-sizing: border-box;
}

/* 본문 영역 */
.term-body {
  flex: 1;
  display: flex;
  min-height: 0;
}

/* 좌우 패널 공통 */
.term-pane {
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
}

/* 좌측 Input 영역 */
.term-input {
  background: #ffffff;
}

.term-input-textarea {
  flex: 1;
  width: 100%;
  border: none;
  padding: 8px 10px;
  font-family: 'JetBrains Mono', monospace;
  font-size: 13px;
  resize: none;
  outline: none;
  box-sizing: border-box;
  color: #2c3e50;
}

/* 가운데 리사이저: 얇은 직선만 보이게 */
.term-resizer {
  width: 1px;
  flex: 0 0 1px;
  background: #bdc3c7;  /* 선 색상 */
  cursor: col-resize;
}

.term-resizer:hover,
.term-resizer:active {
  background: #95a5a6;
}

/* 우측 Output 영역 */
.term-output {
  background: #ffffff;
}

.term-output-pre {
  flex: 1;
  margin: 0;
  padding: 8px 10px;
  font-family: 'JetBrains Mono', monospace;
  font-size: 13px;
  white-space: pre-wrap;
  word-break: break-word;
  overflow: auto;
  color: #2c3e50;
}
</style>