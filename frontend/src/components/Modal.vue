<template>
  <div class="modal-overlay" :class="{ active: isModalOpen }" @click.self="closeModal">
    <div class="modal-container" :class="{ small: isSmall }">
      <div class="modal-header">
        <h2>{{ title }}</h2>
        <button class="modal-close" @click="closeModal">&times;</button>
      </div>
      <div class="modal-body">
        <slot></slot>
      </div>
      <div v-if="showFooter" class="modal-footer">
        <slot name="footer"></slot>
      </div>
    </div>
  </div>
</template>

<script>
import { defineComponent } from 'vue';

export default defineComponent({
  name: 'AppModal',
  props: {
    isModalOpen: {
      type: Boolean,
      required: true,
    },
    title: {
      type: String,
      required: true,
    },
    isSmall: {
      type: Boolean,
      default: false,
    },
    showFooter: {
      type: Boolean,
      default: true,
    },
  },
  setup(props, { emit }) {
    const closeModal = () => {
      emit('close');
    };

    return {
      closeModal,
    };
  },
});
</script>

<style scoped>
/* web-ide-test-popup.html 의 팝업 관련 스타일을 여기에 붙여넣습니다. */
/* .modal-overlay, .modal-overlay.active, .modal-container, .modal-container.small, @keyframes modalSlideIn, .modal-header, .modal-header h2, .modal-close, .modal-close:hover, .modal-body, .modal-footer 등 */

/* 팝업 오버레이 */
.modal-overlay {
    display: none;
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-color: rgba(0, 0, 0, 0.5);
    z-index: 1000;
    align-items: center;
    justify-content: center;
}

.modal-overlay.active {
    display: flex;
}

/* 팝업 컨테이너 */
.modal-container {
    background-color: white;
    border-radius: 8px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
    width: 90%;
    max-width: 700px;
    max-height: 85vh;
    overflow-x: hidden;
    overflow-y: auto;
    animation: modalSlideIn 0.3s ease-out;
}

.modal-container.small {
    max-width: 500px;
}
/* ... 나머지 스타일 ... */
@keyframes modalSlideIn {
    from {
        transform: translateY(-50px);
        opacity: 0;
    }
    to {
        transform: translateY(0);
        opacity: 1;
    }
}

/* 팝업 헤더 */
.modal-header {
    padding: 20px 25px;
    background-color: #2c3e50;
    color: white;
    border-radius: 8px 8px 0 0;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.modal-header h2 {
    font-size: 20px;
    font-weight: 600;
}

.modal-close {
    background: none;
    border: none;
    color: white;
    font-size: 28px;
    cursor: pointer;
    line-height: 1;
    padding: 0;
    width: 30px;
    height: 30px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 4px;
    transition: background-color 0.3s;
}

.modal-close:hover {
    background-color: rgba(255, 255, 255, 0.1);
}

/* 팝업 본문 */
.modal-body {
    padding: 25px;
}

/* 팝업 푸터 */
.modal-footer {
    padding: 20px 25px;
    background-color: #f8f9fa;
    border-radius: 0 0 8px 8px;
    display: flex;
    justify-content: flex-end;
    gap: 10px;
}
</style>