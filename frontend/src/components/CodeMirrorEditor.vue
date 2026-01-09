<script setup>
import { ref, onMounted, onBeforeUnmount, watch } from 'vue';
import { EditorState } from '@codemirror/state';
import { EditorView, keymap, lineNumbers } from '@codemirror/view';
import { defaultKeymap } from '@codemirror/commands';
import { java } from '@codemirror/lang-java';
import { oneDark } from '@codemirror/theme-one-dark';

const props = defineProps({
  modelValue: {
    type: String,
    default: '',
  },
  theme: {
    type: String,
    default: 'dark',
  },
});

const emit = defineEmits(['update:modelValue']);

const editorRoot = ref(null);
let view = null;
onMounted(() => {
  const startState = EditorState.create({
    doc: props.modelValue || '',
    extensions: [
      keymap.of(defaultKeymap),
      EditorView.lineWrapping,
      lineNumbers(),   // 줄 번호
      java(),          // ✅ Java 문법 하이라이트
      oneDark,         // 🌑 다크 테마 (배경 + 토큰 색 포함)
      EditorView.updateListener.of((update) => {
        if (update.docChanged) {
          const value = update.state.doc.toString();
          emit('update:modelValue', value);
        }
      }),
    ],
  });

  view = new EditorView({
    state: startState,
    parent: editorRoot.value,
  });
});

// 외부 v-model이 바뀔 때 에디터랑 동기화
watch(
  () => props.modelValue,
  (newVal) => {
    if (!view) return;
    const current = view.state.doc.toString();
    if (newVal !== current) {
      view.dispatch({
        changes: { from: 0, to: current.length, insert: newVal || '' },
      });
    }
  }
);

onBeforeUnmount(() => {
  if (view) {
    view.destroy();
    view = null;
  }
});
</script>

<template>
  <div class="cm-wrapper" ref="editorRoot"></div>
</template>

<style scoped>
.cm-wrapper {
  width: 100%;
  height: 100%;
  background: #282c34; /* 다크 배경 */
}

/* CodeMirror 기본 테두리 / 포커스 아웃라인 제거 */
:deep(.cm-editor) {
  border: none;
  outline: none;
}

/* 포커스 되었을 때도 테두리 안 보이게 */
:deep(.cm-editor.cm-focused) {
  outline: none;
}
</style>