<template>
  <v-app class="app-shell">
    <v-progress-linear
      :model-value="loading ? 70 : 0"
      :active="loading"
      :indeterminate="loading"
      color="primary"
      height="3"
      absolute
      class="global-loading"
    />

    <router-view v-slot="{ Component, route }">
      <transition name="route-fade" mode="out-in">
        <component :is="Component" :key="route.fullPath" />
      </transition>
    </router-view>

    <v-snackbar
      :model-value="!!message"
      :color="messageType"
      timeout="2500"
      location="top"
      @update:model-value="clearMessage"
    >
      {{ message }}
    </v-snackbar>
  </v-app>
</template>

<script setup>
import { computed } from "vue";
import { useStore } from "vuex";

const store = useStore();
const message = computed(() => store.state.message);
const messageType = computed(() => store.state.messageType);
const loading = computed(() => store.state.loading);

function clearMessage(value) {
  if (!value) {
    store.commit("setMessage", { text: "", type: "success" });
  }
}
</script>

<style>
@import url("https://fonts.googleapis.com/css2?family=Montserrat:wght@500;600;700;800&family=Noto+Sans+SC:wght@400;500;700&display=swap");

:root {
  --bg-soft: #f3f6fb;
  --bg-card: #ffffff;
  --text-main: #102033;
  --text-muted: #5f7085;
  --primary-500: #0f62fe;
  --primary-600: #0043ce;
  --accent-500: #009f86;
  --ring-200: rgba(15, 98, 254, 0.24);
  --card-border: rgba(16, 32, 51, 0.08);
}

html,
body,
#app {
  font-family: "Noto Sans SC", "PingFang SC", "Microsoft YaHei", sans-serif;
  color: var(--text-main);
  background: var(--bg-soft);
}

h1,
h2,
h3,
h4,
.text-h1,
.text-h2,
.text-h3,
.text-h4 {
  font-family: "Montserrat", "Noto Sans SC", sans-serif;
  letter-spacing: 0.01em;
}

.app-shell {
  background:
    radial-gradient(circle at 10% 5%, rgba(15, 98, 254, 0.12), transparent 34%),
    radial-gradient(circle at 92% 0%, rgba(0, 159, 134, 0.1), transparent 28%),
    linear-gradient(180deg, #f7f9fd 0%, #f2f6fb 100%);
}

.global-loading {
  position: fixed !important;
  top: 0;
  left: 0;
  right: 0;
  z-index: 3000;
}

.route-fade-enter-active,
.route-fade-leave-active {
  transition: opacity 0.26s ease, transform 0.26s ease;
}

.route-fade-enter-from,
.route-fade-leave-to {
  opacity: 0;
  transform: translateY(10px);
}

.v-card {
  border: 1px solid var(--card-border);
}

.v-btn {
  transition: transform 0.2s ease, box-shadow 0.2s ease, filter 0.2s ease;
}

.v-btn:hover {
  transform: translateY(-1px);
}

.v-field {
  transition: box-shadow 0.2s ease, border-color 0.2s ease;
}

.v-field--focused {
  box-shadow: 0 0 0 4px var(--ring-200);
}

.v-field input::placeholder,
.v-field textarea::placeholder {
  color: #90a0b4;
  transition: color 0.2s ease;
}

.v-field--focused input::placeholder,
.v-field--focused textarea::placeholder {
  color: #5e7597;
}
</style>
