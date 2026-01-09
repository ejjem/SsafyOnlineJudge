<script setup>
import { ref } from 'vue';
import CodeMirrorEditor from '@/components/CodeMirrorEditor.vue';

const props = defineProps({
  modelValue: {
    type: String,
    default: '',
  },
});

const emit = defineEmits(['update:modelValue']);

// 터미널 높이 (px 단위)
const terminalHeight = ref(160); // 기본 높이
const isResizing = ref(false);
const mainRef = ref(null); // 코드+터미널 전체 래퍼

const startResizeTerminal = (e) => {
  isResizing.value = true;
  document.body.style.cursor = 'row-resize';
  document.body.style.userSelect = 'none';

  window.addEventListener('mousemove', onMouseMoveTerminal);
  window.addEventListener('mouseup', stopResizeTerminal);
};

const onMouseMoveTerminal = (e) => {
  if (!isResizing.value || !mainRef.value) return;

  const rect = mainRef.value.getBoundingClientRect();
  // 마우스 위치 기준으로 "아래쪽 영역 높이" 계산
  const rawHeight = rect.bottom - e.clientY;

  const MIN_TERMINAL = 80; // 터미널 최소 높이
  const MIN_EDITOR = 120;  // 위쪽 코드 영역 최소 높이

  // 코드 영역 최소 높이를 고려해서 터미널 최대 높이 제한
  const maxTerminal = Math.max(MIN_TERMINAL, rect.height - MIN_EDITOR);

  const clamped = Math.min(Math.max(rawHeight, MIN_TERMINAL), maxTerminal);
  terminalHeight.value = clamped;
};

const stopResizeTerminal = () => {
  isResizing.value = false;
  document.body.style.cursor = 'default';
  document.body.style.userSelect = 'auto';

  window.removeEventListener('mousemove', onMouseMoveTerminal);
  window.removeEventListener('mouseup', stopResizeTerminal);
};
</script>

<template>
  <div class="code-editor-panel">
    <!-- 상단 파일/언어 헤더 -->
    <header class="code-editor-header">
      <span class="lang-pill">Java</span>
      <span class="file-name">Main.java</span>
    </header>

    <!-- 코드 + 리사이저 + 터미널 영역 -->
    <div class="code-editor-main" ref="mainRef">
      <!-- 1) 코드 에디터 -->
      <div class="editor-area">
        <CodeMirrorEditor
          :model-value="props.modelValue"
          @update:model-value="val => emit('update:modelValue', val)"
        />
      </div>

      <!-- 2) 수직 리사이저 바 -->
      <div class="terminal-resizer" @mousedown="startResizeTerminal"></div>

      <!-- 3) 터미널 -->
      <div class="terminal-area" :style="{ height: terminalHeight + 'px' }">
        <slot name="terminal" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.code-editor-panel {
  display: flex;
  flex-direction: column;
  height: 100%;
}

/* 상단 헤더 */
.code-editor-header {
  height: 32px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 12px;
  background: #1f2933;
  color: #e5e7eb;
  font-size: 12px;
  border-bottom: 1px solid #111827;
}

.lang-pill {
  padding: 2px 8px;
  border-radius: 999px;
  background: #374151;
  font-family: "JetBrains Mono", monospace;
}

.file-name {
  opacity: 0.8;
}

/* 코드 + 리사이저 + 터미널 래퍼 */
.code-editor-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0; /* 내부 스크롤용 필수 */
}

/* 코드 영역 (위) */
.editor-area {
  flex: 1;
  min-height: 80px;
  overflow: auto;
  background: #282c34; /* oneDark와 통일 */
}

/* 코드와 터미널 사이 리사이저 바 */
.terminal-resizer {
  height: 4px;
  cursor: row-resize;
  background: #1f2933;
  border-top: 1px solid #111827;
  border-bottom: 1px solid #111827;
}

/* 터미널 영역 (아래) */
.terminal-area {
  /* height는 JS에서 동적으로 제어 (terminalHeight) */
  overflow: auto;
  background: #000;
}
</style>