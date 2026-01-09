import { createRouter, createWebHistory } from "vue-router";
import Dashboard from "../views/Dashboard.vue";
import ProfileEdit from "../views/ProfileEdit.vue";
import CodeNote from "../views/CodeNote.vue";
import Login from "../views/Login.vue";
import SignUp from "../views/SignUp.vue";
import CodingTest from "@/views/CodingTest.vue";

import { getAccessToken } from "@/api/tokenStorage";

const routes = [
  { path: "/", name: "Dashboard", component: Dashboard },
  { path: "/profile-edit", name: "ProfileEdit", component: ProfileEdit },
  { path: "/codenote/:id", name: "CodeNote", component: CodeNote },
  { path: "/login", name: "login", component: Login },
  { path: "/signup", name: "signup", component: SignUp },
  { path: "/codingtest/:accessCode", name: "codingtest", component: CodingTest },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

// 공개 라우트
const PUBLIC_PATHS = new Set(["/login", "/signup"]);

router.beforeEach((to) => {
  // 공개 페이지는 통과
  if (PUBLIC_PATHS.has(to.path)) return true;

  // accessToken 없으면 로그인으로
  const token = getAccessToken();
  if (!token) {
    return { path: "/login", query: { redirect: to.fullPath } };
  }

  return true;
});

export default router;