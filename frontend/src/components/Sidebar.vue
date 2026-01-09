<template>
  <div class="sidebar">
    <button v-if="isDashboard" class="sidebar-btn" @click="openProblemSolvingModal">
      📝 문제 풀이
    </button>
    <button v-if="isDashboard" class="sidebar-btn" @click="openCodingTestSelectModal">
      💻 코딩테스트
    </button>

    <button v-if="!isDashboard" class="sidebar-btn" @click="goToDashboard">
      🏠 대시보드
    </button>
  </div>
</template>

<script>
import { defineComponent } from 'vue';
import { useRouter } from 'vue-router';

export default defineComponent({
  name: 'AppSidebar',
  props: {
    isDashboard: {
        type: Boolean,
        default: false,
    }
  },
  setup(props, { emit }) {
    const router = useRouter();

    // 대시보드에서 팝업을 여는 이벤트
    const openProblemSolvingModal = () => {
      emit('open-problem-solving');
    };
    const openCodingTestSelectModal = () => {
      emit('open-coding-test-select');
    };

    // 다른 페이지에서 라우팅하는 함수
    const goToDashboard = () => {
        router.push('/');
    };
    const goToProblemSolving = () => {
        alert('문제 풀이 페이지로 이동합니다.');
        // router.push('/problem-solving'); // 실제 라우팅 경로
    };
    const goToCodingTest = () => {
        alert('코딩테스트 페이지로 이동합니다.');
        // router.push('/coding-test'); // 실제 라우팅 경로
    };

    return {
      openProblemSolvingModal,
      openCodingTestSelectModal,
      goToDashboard,
      goToProblemSolving,
      goToCodingTest,
    };
  },
});
</script>

<style scoped>
/* web-ide-test-popup.html 및 web-ide-profile-edit.html 의 .sidebar, .sidebar-btn 관련 스타일을 여기에 붙여넣습니다. */
.sidebar {
    width: 250px;
    background-color: #34495e;
    padding: 20px;
    display: flex;
    flex-direction: column;
    gap: 15px;
    min-height: 100vh;
}

.sidebar-btn {
    padding: 15px 20px;
    background-color: #3498db;
    color: white;
    border: none;
    border-radius: 6px;
    cursor: pointer;
    font-size: 16px;
    font-weight: 500;
    transition: all 0.3s;
    text-align: left;
}

.sidebar-btn:hover {
    background-color: #2980b9;
    transform: translateX(5px);
}
</style>