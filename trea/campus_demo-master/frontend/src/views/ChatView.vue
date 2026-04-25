<template>
  <div class="chat-page">
    <v-container class="py-5">
      <v-row class="chat-grid" align="stretch">
      <v-col cols="12" md="4">
        <v-card rounded="lg" class="chat-panel d-flex flex-column">
          <v-card-title class="d-flex justify-space-between align-center">
            <span>会话列表</span>
            <v-chip size="small" :color="chatConnected ? 'success' : 'warning'" variant="tonal">
              {{ chatConnected ? "已连接" : "离线" }}
            </v-chip>
          </v-card-title>
          <v-divider />
          <v-list class="overflow-y-auto flex-grow-1" lines="two">
            <v-list-item
              v-for="conv in conversationList"
              :key="conv.key"
              @click="openConversation(conv)"
            >
              <v-list-item-title>{{ resolvePeerName(conv) }}</v-list-item-title>
              <v-list-item-subtitle>
                {{ conv.itemLabel || "私聊" }} • {{ conv.lastMessage || "暂无消息" }}
              </v-list-item-subtitle>
              <template #append>
                <v-badge
                  :content="unreadCount(conv.key)"
                  :model-value="unreadCount(conv.key) > 0"
                  color="error"
                />
              </template>
            </v-list-item>
            <v-list-item v-if="conversationList.length === 0">
              <v-list-item-title>暂无会话</v-list-item-title>
              <v-list-item-subtitle>可从物品详情页发起聊天</v-list-item-subtitle>
            </v-list-item>
          </v-list>
        </v-card>
      </v-col>

      <v-col cols="12" md="8">
        <v-card rounded="lg" class="chat-panel d-flex flex-column">
          <v-card-title class="d-flex align-center ga-2">
            <v-btn size="small" variant="text" @click="backToHall">返回</v-btn>
            <span>{{ activeTitle }}</span>
          </v-card-title>
          <v-divider />
          <v-card-text class="flex-grow-1 overflow-y-auto chat-message-area">
            <div v-if="!activePeerUserId" class="text-medium-emphasis">
              请在左侧选择会话，或从物品详情页进入聊天。
            </div>

            <div
              v-for="msg in activeMessages"
              :key="msg.chatMessageId"
              class="mb-3 d-flex"
              :class="msg.senderUserId === currentUserId ? 'justify-end' : 'justify-start'"
            >
              <div
                class="px-3 py-2 rounded-lg"
                :class="msg.senderUserId === currentUserId ? 'bg-blue-lighten-5' : 'bg-grey-lighten-4'"
                style="max-width: 70%;"
              >
                <div class="text-caption text-medium-emphasis mb-1">
                  {{ msg.senderUserId === currentUserId ? "我" : msg.senderName }}
                  • {{ formatDateTime(msg.createdAt) }}
                </div>
                <div>{{ msg.messageContent }}</div>
              </div>
            </div>
          </v-card-text>
          <v-divider />
          <v-card-actions>
            <v-text-field
              v-model="draftMessage"
              placeholder="输入消息..."
              hide-details
              density="comfortable"
              variant="outlined"
              class="flex-grow-1"
              @keyup.enter="send"
            />
            <v-btn color="primary" :disabled="!canSend" @click="send">发送</v-btn>
          </v-card-actions>
        </v-card>
      </v-col>
      </v-row>
    </v-container>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useStore } from "vuex";

const route = useRoute();
const router = useRouter();
const store = useStore();
const draftMessage = ref("");
let syncTimer = null;

const currentUserId = computed(() => store.state.user?.userId);
const chatConnected = computed(() => store.state.chatConnected);
const conversationList = computed(() => store.getters.chatConversationList);
const activeMessages = computed(() => store.getters.activeChatMessages);
const activePeerUserId = computed(() => store.state.activeChat.peerUserId);
const activeItemId = computed(() => store.state.activeChat.itemId);
const activeMeta = computed(() => {
  if (!activePeerUserId.value) return null;
  const key = `${activePeerUserId.value}:${activeItemId.value || 0}`;
  return store.state.chatMetaByKey[key] || null;
});

const activeTitle = computed(() => {
  if (!activePeerUserId.value) {
    return "私聊";
  }
  const peerName = activeMeta.value?.peerName || route.query.peerName || `用户 #${activePeerUserId.value}`;
  const itemLabel = activeMeta.value?.itemLabel || parseText(route.query.itemName);
  return `与${peerName}聊天${itemLabel ? `（${itemLabel}）` : ""}`;
});

const canSend = computed(() => !!activePeerUserId.value && draftMessage.value.trim().length > 0);

onMounted(async () => {
  await store.dispatch("connectChat");
  await store.dispatch("fetchChatConversations", 50);
  const peerUserId = parseNumber(route.query.peerUserId);
  const itemId = parseNumber(route.query.itemId);
  const peerName = parseText(route.query.peerName);
  const itemName = parseText(route.query.itemName);
  if (peerUserId) {
    try {
      await store.dispatch("openChatConversation", { peerUserId, itemId, peerName, itemName });
    } catch (error) {
      store.commit("setMessage", { text: "会话加载失败，请稍后重试", type: "error" });
    }
  }

  syncTimer = window.setInterval(() => {
    void store.dispatch("fetchChatConversations", 50);
    void syncActiveConversation();
  }, 2500);
});

onUnmounted(() => {
  if (syncTimer) {
    window.clearInterval(syncTimer);
    syncTimer = null;
  }
});

watch(
  () => route.query,
  async (query) => {
    const peerUserId = parseNumber(query.peerUserId);
    const itemId = parseNumber(query.itemId);
    const peerName = parseText(query.peerName);
    const itemName = parseText(query.itemName);
    if (peerUserId) {
      try {
        await store.dispatch("openChatConversation", { peerUserId, itemId, peerName, itemName });
      } catch (error) {
        store.commit("setMessage", { text: "会话加载失败，请稍后重试", type: "error" });
      }
    }
  }
);

async function openConversation(conv) {
  try {
    await router.replace({
      path: "/chat",
      query: {
        peerUserId: String(conv.peerUserId),
        itemId: conv.itemId ? String(conv.itemId) : undefined,
        peerName: conv.peerName || undefined,
        itemName: conv.itemName || undefined
      }
    });
    await store.dispatch("openChatConversation", {
      peerUserId: conv.peerUserId,
      itemId: conv.itemId,
      peerName: conv.peerName || null,
      itemName: conv.itemName || null
    });
  } catch (error) {
    store.commit("setMessage", { text: "打开会话失败，请稍后重试", type: "error" });
  }
}

async function send() {
  if (!canSend.value) return;
  try {
    await store.dispatch("sendChatMessage", {
      recipientUserId: activePeerUserId.value,
      itemId: activeItemId.value,
      messageContent: draftMessage.value
    });
    draftMessage.value = "";
    await syncActiveConversation();
  } catch (error) {
    store.commit("setMessage", { text: error?.message || "消息发送失败", type: "error" });
  }
}

async function syncActiveConversation() {
  if (!activePeerUserId.value) return;
  try {
    await store.dispatch("fetchChatHistory", {
      peerUserId: activePeerUserId.value,
      itemId: activeItemId.value,
      peerName: activeMeta.value?.peerName || parseText(route.query.peerName),
      itemName: activeMeta.value?.itemName || parseText(route.query.itemName)
    });
  } catch (error) {
    // keep silent for polling fallback
  }
}

function resolvePeerName(conv) {
  return conv?.peerName || `用户 #${conv.peerUserId}`;
}

function unreadCount(key) {
  return store.state.chatUnreadByKey[key] || 0;
}

function backToHall() {
  router.push("/");
}

function formatDateTime(value) {
  if (!value) return "-";
  const date = new Date(value);
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, "0");
  const d = String(date.getDate()).padStart(2, "0");
  const h = String(date.getHours()).padStart(2, "0");
  const mm = String(date.getMinutes()).padStart(2, "0");
  return `${y}-${m}-${d} ${h}:${mm}`;
}

function parseNumber(value) {
  if (value === null || value === undefined || value === "") {
    return null;
  }
  const first = Array.isArray(value) ? value[0] : value;
  const parsed = Number(first);
  return Number.isFinite(parsed) && parsed > 0 ? parsed : null;
}

function parseText(value) {
  if (value === null || value === undefined || value === "") {
    return null;
  }
  const first = Array.isArray(value) ? value[0] : value;
  const text = String(first).trim();
  return text || null;
}
</script>

<style scoped>
.chat-page {
  min-height: 100vh;
}

.chat-grid {
  min-height: calc(100vh - 84px);
}

.chat-panel {
  min-height: 680px;
  border: 1px solid rgba(15, 23, 42, 0.08);
}

.chat-message-area {
  min-height: 480px;
  max-height: 62vh;
}

@media (max-width: 960px) {
  .chat-grid {
    min-height: auto;
  }

  .chat-panel {
    min-height: 420px;
  }

  .chat-message-area {
    min-height: 280px;
    max-height: 54vh;
  }
}
</style>

