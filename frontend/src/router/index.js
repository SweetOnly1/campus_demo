import { createRouter, createWebHistory } from "vue-router";
import store from "../store";
import LoginView from "../views/LoginView.vue";
import DashboardView from "../views/DashboardView.vue";
import ItemDetailView from "../views/ItemDetailView.vue";
import ActivityDetailView from "../views/ActivityDetailView.vue";
import ChatView from "../views/ChatView.vue";
import PersonalCenterView from "../views/PersonalCenterView.vue";
import AdminConsoleView from "../views/AdminConsoleView.vue";
import NotificationCenterView from "../views/NotificationCenterView.vue";

const router = createRouter({
  history: createWebHistory(),
  scrollBehavior() {
    return { top: 0, behavior: "smooth" };
  },
  routes: [
    { path: "/login", name: "login", component: LoginView, meta: { guestOnly: true } },
    { path: "/", name: "dashboard", component: DashboardView, meta: { requiresAuth: true } },
    { path: "/items/:itemId", name: "item-detail", component: ItemDetailView, meta: { requiresAuth: true } },
    { path: "/activities/:activityId", name: "activity-detail", component: ActivityDetailView, meta: { requiresAuth: true } },
    { path: "/chat", name: "chat", component: ChatView, meta: { requiresAuth: true } },
    { path: "/notifications", name: "notifications", component: NotificationCenterView, meta: { requiresAuth: true } },
    { path: "/profile", name: "profile", component: PersonalCenterView, meta: { requiresAuth: true } },
    { path: "/admin", name: "admin-console", component: AdminConsoleView, meta: { requiresAuth: true, adminOnly: true } }
  ]
});

router.beforeEach((to) => {
  const isLoggedIn = !!store.state.user?.accessToken;

  if (store.state.user && !store.state.user.accessToken) {
    store.commit("setUser", null);
    localStorage.removeItem("campus_share_user");
  }

  if (to.meta.requiresAuth && !isLoggedIn) {
    return "/login";
  }
  if (to.meta.guestOnly && isLoggedIn) {
    return "/";
  }
  if (to.meta.adminOnly && store.state.user?.role !== "ADMIN") {
    return "/";
  }

  return true;
});

export default router;
