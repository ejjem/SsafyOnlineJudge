<script setup>
import { ref, computed } from 'vue';
import { marked } from 'marked';

const props = defineProps({
  modelValue: {
    type: String,
    default: '',
  },
});

const emit = defineEmits(['update:modelValue']);

// 'edit' | 'preview'
const mode = ref('edit');

// Markdown → HTML
const compiledMarkdown = computed(() => {
  const src = props.modelValue && props.modelValue.trim().length > 0
    ? props.modelValue
    : '# Markdown supported\n\n메모를 작성해 보세요.';
  return marked.parse(src);
});

const onInput = (e) => {
  emit('update:modelValue', e.target.value);
};
</script>

<template>
  <div class="view-memo">
    <!-- 상단 툴바: Edit / Preview 버튼 -->
    <div class="memo-toolbar">
      <button
        class="memo-tab-btn"
        :class="{ active: mode === 'edit' }"
        @click="mode = 'edit'"
      >
        Edit
      </button>
      <button
        class="memo-tab-btn"
        :class="{ active: mode === 'preview' }"
        @click="mode = 'preview'"
      >
        Preview
      </button>
    </div>

    <!-- 본문 영역 -->
    <div class="memo-body">
      <!-- 편집 모드 -->
      <textarea
        v-if="mode === 'edit'"
        :value="modelValue"
        @input="onInput"
        class="full-editor"
        placeholder="# Markdown supported"
        spellcheck="false"
      ></textarea>

      <!-- 미리보기 모드 -->
      <div
        v-else
        class="preview-pane"
        v-html="compiledMarkdown"
      ></div>
    </div>
  </div>
</template>

<style scoped>
.view-memo {
  flex: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
}

/* 상단 Edit / Preview 툴바 */
.memo-toolbar {
  height: 36px;
  display: flex;
  align-items: center;
  background: #f4f6f6;
  border-bottom: 1px solid #dde1e4;
  padding: 0 8px;
}

.memo-tab-btn {
  padding: 6px 14px;
  margin-right: 4px;
  border: none;
  border-radius: 4px 4px 0 0;
  background: transparent;
  font-size: 12px;
  font-weight: 600;
  color: #7f8c8d;
  cursor: pointer;
}

.memo-tab-btn.active {
  background: #ffffff;
  color: #3498db;
  border: 1px solid #dde1e4;
  border-bottom-color: #ffffff;
}

/* 에디터 / 프리뷰 공통 영역 */
.memo-body {
  flex: 1;
  min-height: 0;
  display: flex;
}

/* 편집기 */
.full-editor {
  flex: 1;
  border: none;
  padding: 16px 20px;
  font-size: 14px;
  resize: none;
  outline: none;
  color: #2c3e50;
  font-family: 'JetBrains Mono', 'Noto Sans KR', sans-serif;
  line-height: 1.5;
}

/* 프리뷰 영역 */
.preview-pane {
  flex: 1;
  padding: 16px 20px;
  overflow: auto;
  background: #ffffff;
  color: #2c3e50;
  font-size: 14px;
  line-height: 1.6;
}

/* 간단한 Markdown 스타일링 */
.preview-pane h1 {
  font-size: 22px;
  margin-bottom: 12px;
}

.preview-pane h2 {
  font-size: 18px;
  margin-top: 20px;
  margin-bottom: 10px;
}

.preview-pane h3 {
  font-size: 16px;
  margin-top: 16px;
  margin-bottom: 8px;
}

.preview-pane p {
  margin: 4px 0 8px;
}

.preview-pane ul,
.preview-pane ol {
  padding-left: 20px;
  margin: 6px 0 10px;
}

.preview-pane code {
  padding: 2px 4px;
  border-radius: 3px;
  background: #f4f4f4;
  font-family: 'JetBrains Mono', monospace;
  font-size: 13px;
}

.preview-pane pre {
  padding: 10px 12px;
  border-radius: 4px;
  background: #1e1e1e;
  color: #e5e7eb;
  overflow: auto;
}

.preview-pane a {
  color: #3498db;
  text-decoration: underline;
}
</style>