<template>
  <div class="notification-page">
    <v-container class="py-8 notification-container">
      <div class="d-flex align-center justify-space-between mb-5 header-row">
        <div class="d-flex align-center ga-2">
          <v-btn variant="text" prepend-icon="mdi-arrow-left" @click="goBack">返回</v-btn>
          <h2 class="text-h5">通知中心</h2>
        </div>
        <div class="d-flex align-center ga-2">
          <v-chip size="small" color="primary" variant="tonal">未读 {{ unreadCount }}</v-chip>
          <v-btn
            size="small"
            color="secondary"
            variant="tonal"
            :disabled="unreadCount === 0 || markingAll"
            :loading="markingAll"
            @click="markAllRead"
          >
            全部已读
          </v-btn>
          <v-btn size="small" variant="text" prepend-icon="mdi-refresh" :loading="loading" @click="loadNotifications">
            刷新
          </v-btn>
        </div>
      </div>

      <v-card rounded="xl" class="notification-card" elevation="1">
        <v-card-text>
          <v-alert
            v-if="notifications.length === 0"
            type="info"
            variant="tonal"
            text="暂时没有通知。"
          />

          <v-list v-else class="notification-list">
            <v-list-item
              v-for="item in notifications"
              :key="item.notificationId"
              class="notification-item"
              :class="{ unread: !item.read }"
            >
              <template #prepend>
                <v-icon :icon="item.read ? 'mdi-bell-outline' : 'mdi-bell-ring-outline'" :color="item.read ? 'grey' : 'secondary'" />
              </template>

              <v-list-item-title class="d-flex align-center ga-2">
                <span>{{ item.title }}</span>
                <v-chip v-if="!item.read" size="x-small" color="error" variant="flat">未读</v-chip>
              </v-list-item-title>

              <v-list-item-subtitle class="mt-1">
                <div>{{ item.content }}</div>
                <div class="text-caption text-medium-emphasis mt-1">{{ formatDateTime(item.createdAt) }}</div>
              </v-list-item-subtitle>

              <template #append>
                <div class="d-flex ga-2 align-center">
                  <v-btn
                    v-if="item.relatedItemId"
                    size="small"
                    variant="text"
                    color="primary"
                    @click="goItem(item.relatedItemId)"
                  >
                    查看关联物品
                  </v-btn>
                  <v-btn
                    size="small"
                    variant="text"
                    color="primary"
                    @click="openDetail(item)"
                  >
                    查看详情
                  </v-btn>
                  <v-btn
                    v-if="!item.read"
                    size="small"
                    variant="text"
                    color="secondary"
                    @click="markOneRead(item.notificationId)"
                  >
                    标记已读
                  </v-btn>
                </div>
              </template>
            </v-list-item>
          </v-list>
        </v-card-text>
      </v-card>

      <v-dialog v-model="detailDialog" max-width="720">
        <v-card rounded="lg">
          <v-card-title class="d-flex align-center ga-2">
            <v-icon icon="mdi-text-box-search-outline" color="primary" />
            通知详情
          </v-card-title>
          <v-card-text v-if="activeNotification">
            <div class="text-subtitle-1 font-weight-bold mb-2">{{ activeNotification.title }}</div>
            <div class="detail-content mb-3">{{ activeNotification.content }}</div>
            <div class="text-caption text-medium-emphasis mb-2">
              时间：{{ formatDateTime(activeNotification.createdAt) }}
            </div>
            <div class="d-flex align-center ga-2" v-if="activeNotification.relatedItemId">
              <v-chip size="x-small" color="primary" variant="tonal">
                关联物品 ID: {{ activeNotification.relatedItemId }}
              </v-chip>
              <v-btn size="small" variant="text" color="primary" @click="goItem(activeNotification.relatedItemId)">
                前往物品详情
              </v-btn>
            </div>
          </v-card-text>
          <v-card-actions>
            <v-spacer />
            <v-btn variant="text" @click="detailDialog = false">关闭</v-btn>
          </v-card-actions>
        </v-card>
      </v-dialog>
    </v-container>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { useStore } from "vuex";

const store = useStore();
const router = useRouter();

const loading = ref(false);
const markingAll = ref(false);
const detailDialog = ref(false);
const activeNotification = ref(null);

const notifications = computed(() => store.state.notifications || []);
const unreadCount = computed(() => notifications.value.filter((item) => !item.read).length);

onMounted(async () => {
  await loadNotifications();
});

async function loadNotifications() {
  loading.value = true;
  try {
    await store.dispatch("fetchNotifications");
  } finally {
    loading.value = false;
  }
}

async function markOneRead(notificationId) {
  try {
    await store.dispatch("markNotificationRead", notificationId);
  } catch (error) {
    // snackbar handled in store
  }
}

async function markAllRead() {
  const unreadIds = notifications.value.filter((item) => !item.read).map((item) => item.notificationId);
  if (!unreadIds.length) return;

  markingAll.value = true;
  try {
    await Promise.all(unreadIds.map((id) => store.dispatch("markNotificationRead", id)));
  } catch (error) {
    // snackbar handled in store
  } finally {
    markingAll.value = false;
  }
}

function goBack() {
  router.push("/");
}

function goItem(itemId) {
  router.push(`/items/${itemId}`);
}

function openDetail(item) {
  activeNotification.value = item;
  detailDialog.value = true;
}

function formatDateTime(value) {
  if (!value) return "-";
  const date = new Date(value);
  const yyyy = date.getFullYear();
  const mm = String(date.getMonth() + 1).padStart(2, "0");
  const dd = String(date.getDate()).padStart(2, "0");
  const hh = String(date.getHours()).padStart(2, "0");
  const mi = String(date.getMinutes()).padStart(2, "0");
  return `${yyyy}-${mm}-${dd} ${hh}:${mi}`;
}
</script>

<style scoped>
.notification-page {
  min-height: 100vh;
  background:
    radial-gradient(circle at 2% -2%, rgba(15, 98, 254, 0.12), transparent 30%),
    linear-gradient(180deg, #f7f9fc 0%, #eef4fb 100%);
}

.notification-container {
  max-width: 980px;
}

.notification-card {
  border: 1px solid rgba(15, 23, 42, 0.08);
  box-shadow: 0 10px 24px rgba(14, 34, 65, 0.08);
}

.notification-list {
  background: transparent;
}

.notification-item {
  border-radius: 12px;
  margin-bottom: 8px;
  transition: background-color 0.2s ease, transform 0.2s ease;
}

.notification-item:hover {
  background: rgba(15, 98, 254, 0.04);
  transform: translateY(-1px);
}

.notification-item.unread {
  background: linear-gradient(120deg, rgba(15, 98, 254, 0.1), rgba(15, 98, 254, 0.02));
}

.detail-content {
  white-space: pre-wrap;
  line-height: 1.7;
  color: #223446;
}

@media (max-width: 860px) {
  .header-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
}
</style>
