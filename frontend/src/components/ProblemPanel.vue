<script setup>
import { ref, onMounted, watch, nextTick } from 'vue';

const props = defineProps({
  data: {
    type: Object,
    required: true,
  },
});

// 어떤 예제가 복사됐는지 표시용 (예: "input-0", "output-1")
const copiedKey = ref('');

// BOJ 베이스 URL
const BOJ_BASE_URL = 'https://www.acmicpc.net';

// v-html로 들어가는 영역 루트
const descRoot = ref(null);

// /upload/... 같은 상대 경로 img를 절대 경로로 바꾸는 함수
const fixImageSrcs = () => {
  if (!descRoot.value) return;

  const imgs = descRoot.value.querySelectorAll('img');

  imgs.forEach((img) => {
    const src = img.getAttribute('src');
    if (!src) return;

    // 이미 절대 URL이면 그대로 둠 (http, https, data:)
    if (/^https?:\/\//i.test(src) || src.startsWith('data:')) {
      return;
    }

    // //onlinejudge... 같이 프로토콜만 없는 경우
    if (src.startsWith('//')) {
      img.src = 'https:' + src;
      return;
    }

    // /upload/... 형태인 경우 BOJ 도메인 붙이기
    if (src.startsWith('/upload/')) {
      img.src = BOJ_BASE_URL + src;
      return;
    }

    // 필요시 기타 상대 경로 처리 추가 가능
    // 예: img.src = BOJ_BASE_URL + '/' + src.replace(/^\.?\//, '');
  });
};

// 처음 마운트될 때 한 번 실행
onMounted(() => {
  nextTick(fixImageSrcs);
});

// 문제 데이터가 바뀔 때마다 다시 실행
watch(
  () => props.data,
  () => {
    nextTick(fixImageSrcs);
  },
  { deep: true }
);

// kind: 'input' | 'output'
const copyExample = async (kind, index, text) => {
  if (!text) return;
  const key = `${kind}-${index}`;

  try {
    await navigator.clipboard.writeText(text);
    copiedKey.value = key;

    // 1.5초 후 다시 '복사'로 되돌리기
    setTimeout(() => {
      if (copiedKey.value === key) {
        copiedKey.value = '';
      }
    }, 1500);
  } catch (e) {
    alert('복사 중 오류가 발생했습니다.');
  }
};
</script>

<template>
  <div class="panel-content problem-scroll">
    <div class="section-title">PROBLEM DESCRIPTION</div>
    <!-- 👇 이미지 src 고치기 위해 ref 추가 -->
    <div class="desc-content" ref="descRoot">
      <div v-if="data.timeLimit || data.memoryLimit" class="meta-table-wrap">
        <table class="meta-table">
          <thead>
          <tr>
            <th>시간 제한</th>
            <th>메모리 제한</th>
          </tr>
          </thead>
          <tbody>
          <tr>
            <td>{{ data.timeLimit ?? '-' }}</td>
            <td>{{ data.memoryLimit ?? '-' }}</td>
          </tr>
          </tbody>
        </table>
      </div>
      <!-- 문제 -->
      <h3 v-if="data.description" class="q-header">문제</h3>
      <div
        v-if="data.description"
        class="html-block"
        v-html="data.description"
      ></div>

      <!-- 입력 -->
      <h3 v-if="data.inputDesc" class="q-header">입력</h3>
      <div
        v-if="data.inputDesc"
        class="html-block"
        v-html="data.inputDesc"
      ></div>

      <!-- 출력 -->
      <h3 v-if="data.outputDesc" class="q-header">출력</h3>
      <div
        v-if="data.outputDesc"
        class="html-block"
        v-html="data.outputDesc"
      ></div>

      <!-- 제한 -->
      <h3 v-if="data.limitDesc" class="q-header">제한</h3>
      <div
        v-if="data.limitDesc"
        class="html-block"
        v-html="data.limitDesc"
      ></div>

      <!-- 예제 -->
      <h3
        v-if="data.examples && data.examples.length > 0"
        class="q-header"
      >
        예제
      </h3>

      <div
        v-if="data.examples && data.examples.length > 0"
        v-for="(ex, i) in data.examples"
        :key="i"
        class="example-box"
      >
        <!-- Input 예제 -->
        <div class="ex-col" v-if="ex.input">
          <div class="ex-label-row">
            <span class="ex-label-text">Input {{ i + 1 }}</span>
            <span
              class="copy-link"
              @click="copyExample('input', i, ex.input)"
            >
              {{ copiedKey === `input-${i}` ? '복사 완료!' : '복사' }}
            </span>
          </div>
          <pre class="ex-code">{{ ex.input }}</pre>
        </div>

        <!-- Output 예제 -->
        <div class="ex-col" v-if="ex.output">
          <div class="ex-label-row">
            <span class="ex-label-text">Output {{ i + 1 }}</span>
            <span
              class="copy-link"
              @click="copyExample('output', i, ex.output)"
            >
              {{ copiedKey === `output-${i}` ? '복사 완료!' : '복사' }}
            </span>
          </div>
          <pre class="ex-code">{{ ex.output }}</pre>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* === Problem Panel Styles === */
.panel-content {
  flex: 1;
  overflow-y: auto;
  container-type: inline-size;
  container-name: problem-panel;
}

.section-title {
  background: #ecf0f1;
  padding: 8px 16px;
  font-size: 12px;
  font-weight: 700;
  color: #2c3e50;
  border-bottom: 1px solid #bdc3c7;
  text-align: left;
}

.desc-content {
  padding: 24px;
  color: #2c3e50;
  line-height: 1.6;
  text-align: left;
  word-break: break-word;
}

/* 섹션 제목(문제/입력/출력/제한/예제) - 파란 구분선 */
.q-header {
  position: relative;
  color: #3498db;
  font-size: 18px;
  padding-bottom: 10px;
  margin-top: 24px;
  margin-bottom: 12px;
  border-bottom: none;
}
.q-header::after {
  content: '';
  position: absolute;
  left: 0;
  bottom: 0;
  width: 100%;
  height: 2px;
  background: rgba(52, 152, 219, 0.35);
}
.q-header:first-of-type {
  margin-top: 0;
}

.example-box {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.ex-col {
  flex: 1;
  min-width: 140px;
}

/* 라벨 + 복사 링크 한 줄 */
.ex-label-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  font-weight: 700;
  color: #000000;
  margin-bottom: 4px;
}

/* 파란색 복사 / 복사 완료 텍스트 */
.copy-link {
  font-size: 12px;
  color: #3498db;
  cursor: pointer;
}
.copy-link:hover {
  text-decoration: underline;
}

.ex-code {
  background: #f8f9fa;
  border: 1px solid #bdc3c7;
  padding: 10px;
  font-family: 'JetBrains Mono', monospace;
  font-size: 13px;
  margin: 0;
  white-space: pre-wrap;
  color: #2c3e50;
  border-radius: 0;
  text-align: left;
  overflow-x: auto;
}

/* === 2행 테이블 스타일 (시간/메모리 제한) === */
.meta-table-wrap {
  margin: 0 0 16px 0;
}

.meta-table {
  width: 100%;
  border-collapse: collapse;
  border: 1px solid #e5e7eb;
  background: #fff;
  font-size: 13px;
  table-layout: fixed; /*  정확히 반반 */
}

.meta-table th,
.meta-table td {
  width: 50%;
  padding: 10px 12px;
  border: 1px solid #e5e7eb;
  text-align: left;
  vertical-align: middle;
}

.meta-table thead th {
  font-weight: 700;
  color: #000000;
  background: #f3f4f6; /*  헤더 회색 */
}

.meta-table tbody td {
  color: #111827;
}

/* v-html로 들어오는 HTML 안의 <pre> 스타일 */
:deep(.html-block pre) {
  background: #f5f5f5;
  padding: 14px;
  border-radius: 6px;
  border: 1px solid #ddd;
  font-family: 'JetBrains Mono', monospace;
  font-size: 14px;
  overflow-x: auto;
  white-space: pre-wrap;
  margin: 12px 0;
}

/* inline code 스타일 */
:deep(.html-block code) {
  background: #eef1f5;
  padding: 2px 6px;
  border-radius: 4px;
  font-family: 'JetBrains Mono', monospace;
  font-size: 13px;
}

/* Container Queries for Responsiveness */
@container problem-panel (max-width: 500px) {
  .desc-content {
    padding: 16px;
  }
  .q-header {
    font-size: 16px;
    margin-top: 20px;
  }
}

@container problem-panel (max-width: 350px) {
  .desc-content {
    padding: 12px;
    font-size: 13px;
  }
  .example-box {
    flex-direction: column;
    gap: 8px;
  }
}
</style>
