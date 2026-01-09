import { createPinia } from 'pinia';
import piniaPersistedstate from 'pinia-plugin-persistedstate';

// Pinia 인스턴스를 생성하고 persist 플러그인 활성화
const pinia = createPinia();
pinia.use(piniaPersistedstate);

export default pinia;
