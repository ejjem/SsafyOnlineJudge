<template>
  <router-view />
</template>

<script>
export default {
  name: 'App',
};
</script>

<style>
html, body {
    margin: 0;
    padding: 0;
    width: 100%;
    height: 100%; /* 뷰포트 전체 높이를 사용하도록 설정 */
}

/* 기존 body 스타일은 유지하면서 높이 설정만 확인 */
body {
    font-family: 'Segoe UI', Toto, sans-serif;
    background-color: #f5f5f5;
    height: 100vh; /* 뷰포트 높이 100% */
    display: flex;
    flex-direction: column;
}
</style>