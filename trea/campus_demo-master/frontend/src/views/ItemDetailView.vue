<template>
  <div class="item-detail-page">
    <v-container class="py-6">
      <v-btn variant="text" class="mb-4" @click="goBack">返回大厅</v-btn>

    <v-row v-if="itemDetail">
      <v-col cols="12" md="7">
        <v-card rounded="lg" elevation="2">
          <v-img :src="resolvedImage" height="340" cover />
          <v-card-title class="text-h6">{{ itemDetail.itemName }}</v-card-title>
          <v-card-subtitle>
            分类：{{ itemDetail.category }} |
            状态：{{ formatItemStatus(itemDetail.itemStatus) }} |
            发布时间：{{ formatDate(itemDetail.createdAt) }}
          </v-card-subtitle>
          <v-card-text>
            <div class="mb-3">{{ itemDetail.itemDescription }}</div>
            <div class="text-medium-emphasis">取件地点：{{ itemDetail.pickupLocation }}</div>
          </v-card-text>
          <v-card-actions class="d-flex ga-2">
            <v-btn color="primary" :disabled="!canApply" @click="applyDialog = true">
              申请物品
            </v-btn>
            <v-btn
              v-if="!isOwner"
              variant="outlined"
              @click="openPrivateChat"
            >
              与发布者私聊
            </v-btn>
            <v-btn
              v-if="!isOwner"
              color="error"
              variant="text"
              @click="reportDialog = true"
            >
              举报
            </v-btn>
            <v-chip v-if="myApplication" color="secondary" variant="tonal">
              我的申请：{{ formatClaimStatus(myApplication.claimStatus) }}
            </v-chip>
          </v-card-actions>
        </v-card>
      </v-col>

      <v-col cols="12" md="5">
        <v-card rounded="lg" elevation="2" class="mb-4">
          <v-card-title class="text-subtitle-1 font-weight-bold">发布者信息</v-card-title>
          <v-card-text>
            <div>
              <div class="font-weight-medium">{{ itemDetail.donorName }}</div>
              <div class="text-caption text-medium-emphasis">角色：{{ formatRole(itemDetail.donorRole) }}</div>
            </div>
          </v-card-text>
        </v-card>

        <v-card rounded="lg" elevation="2">
          <v-card-title class="text-subtitle-1 font-weight-bold">
            公开留言（学生可见）
          </v-card-title>
          <v-card-text>
            <v-textarea v-model="messageContent" label="留言内容" rows="3" variant="outlined" />
            <div class="d-flex justify-end mb-3">
              <v-btn color="primary" :disabled="!messageContent.trim()" @click="sendMessage">
                发送留言
              </v-btn>
            </div>

            <v-divider class="mb-3" />
            <div v-if="itemMessages.length === 0" class="text-medium-emphasis text-body-2">暂无留言</div>
            <v-list lines="two" density="comfortable">
              <v-list-item v-for="msg in itemMessages" :key="msg.messageId">
                <v-list-item-title>{{ msg.senderName }}</v-list-item-title>
                <v-list-item-subtitle>{{ msg.messageContent }}</v-list-item-subtitle>
                <template #append>
                  <span class="text-caption text-medium-emphasis">{{ formatDateTime(msg.createdAt) }}</span>
                </template>
              </v-list-item>
            </v-list>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>

    <v-card v-if="isOwner || isAdmin" rounded="lg" elevation="2" class="mt-5">
      <v-card-title class="text-subtitle-1 font-weight-bold">申请列表</v-card-title>
      <v-table density="comfortable">
        <thead>
          <tr>
            <th>申请人</th>
            <th>备注</th>
            <th>状态</th>
            <th v-if="isOwner">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="itemApplications.length === 0">
            <td :colspan="isOwner ? 4 : 3" class="text-center text-medium-emphasis">暂无申请</td>
          </tr>
          <tr v-for="app in itemApplications" :key="app.claimId">
            <td>{{ app.requesterName }}</td>
            <td>{{ app.requestNote || "-" }}</td>
            <td>{{ formatClaimStatus(app.claimStatus) }}</td>
            <td v-if="isOwner">
              <v-btn
                size="small"
                color="secondary"
                variant="text"
                :disabled="app.claimStatus !== 'PENDING'"
                @click="approve(app.claimId)"
              >
                通过
              </v-btn>
              <v-btn
                size="small"
                color="error"
                variant="text"
                :disabled="app.claimStatus !== 'PENDING'"
                @click="reject(app.claimId)"
              >
                拒绝
              </v-btn>
            </td>
          </tr>
        </tbody>
      </v-table>
    </v-card>
    </v-container>

    <v-dialog v-model="applyDialog" max-width="520">
      <v-card rounded="lg">
        <v-card-title>申请物品</v-card-title>
        <v-card-text>
          <v-textarea v-model="applyNote" label="申请说明（可选）" variant="outlined" />
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="applyDialog = false">取消</v-btn>
          <v-btn color="primary" @click="submitApply">提交</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <v-dialog v-model="reportDialog" max-width="540">
      <v-card rounded="lg">
        <v-card-title>提交举报</v-card-title>
        <v-card-text>
          <v-radio-group v-model="reportTarget" inline>
            <v-radio label="举报物品" value="item" />
            <v-radio label="举报发布者" value="publisher" />
          </v-radio-group>
          <v-textarea
            v-model="reportReason"
            label="举报原因"
            variant="outlined"
            rows="4"
            counter="1000"
            :maxlength="1000"
          />
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="reportDialog = false">取消</v-btn>
          <v-btn color="error" @click="submitReport">提交</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useStore } from "vuex";
import { apiBaseURL } from "../api/client";

const route = useRoute();
const router = useRouter();
const store = useStore();

const itemId = Number(route.params.itemId);
const applyDialog = ref(false);
const applyNote = ref("");
const messageContent = ref("");
const reportDialog = ref(false);
const reportTarget = ref("item");
const reportReason = ref("");

const user = computed(() => store.state.user);
const itemDetail = computed(() => store.state.itemDetail);
const itemMessages = computed(() => store.state.itemMessages);
const itemApplications = computed(() => store.state.itemApplications);
const isOwner = computed(() => store.getters.isCurrentUserItemOwner);
const isAdmin = computed(() => user.value?.role === "ADMIN");
const myApplication = computed(() => store.getters.myApplicationForCurrentItem);

const canApply = computed(() => {
  if (!itemDetail.value || !user.value) return false;
  if (isOwner.value) return false;
  if (itemDetail.value.itemStatus !== "AVAILABLE") return false;
  return !myApplication.value || myApplication.value.claimStatus === "REJECTED";
});

const resolvedImage = computed(() => {
  if (!itemDetail.value?.imageUrl) {
    return "https://placehold.co/900x540/E8EEF7/4B5A73?text=%E6%9A%82%E6%97%A0%E5%9B%BE%E7%89%87";
  }
  if (itemDetail.value.imageUrl.startsWith("http")) return itemDetail.value.imageUrl;
  return `${apiBaseURL}${itemDetail.value.imageUrl}`;
});

onMounted(async () => {
  await store.dispatch("fetchItemDetail", itemId);
  await store.dispatch("fetchItemMessages", itemId);
  await store.dispatch("fetchMyApplications");
  if (isOwner.value || isAdmin.value) {
    await store.dispatch("fetchItemApplications", itemId);
  }
});

function goBack() {
  router.push("/");
}

function openPrivateChat() {
  router.push({
    path: "/chat",
    query: {
      peerUserId: itemDetail.value.donorId,
      itemId: itemDetail.value.itemId,
      peerName: itemDetail.value.donorName,
      itemName: itemDetail.value.itemName
    }
  });
}

async function sendMessage() {
  const content = messageContent.value.trim();
  if (!content) return;
  try {
    await store.dispatch("postItemMessage", { itemId, messageContent: content });
    messageContent.value = "";
  } catch (error) {
    // handled by snackbar
  }
}

async function submitApply() {
  try {
    await store.dispatch("applyForItem", {
      itemId,
      requestNote: applyNote.value
    });
    applyDialog.value = false;
    applyNote.value = "";
    await store.dispatch("fetchItemApplications", itemId);
  } catch (error) {
    // handled by snackbar
  }
}

async function submitReport() {
  const reason = reportReason.value.trim();
  if (!reason) {
    store.commit("setMessage", { text: "请填写举报原因", type: "error" });
    return;
  }

  const payload =
    reportTarget.value === "publisher"
      ? { reportedUserId: itemDetail.value.donorId, reportReason: reason }
      : { reportedItemId: itemId, reportReason: reason };

  try {
    await store.dispatch("submitReport", payload);
    reportDialog.value = false;
    reportReason.value = "";
    reportTarget.value = "item";
  } catch (error) {
    // handled by snackbar
  }
}

async function approve(applicationId) {
  await store.dispatch("approveApplication", { applicationId, itemId });
}

async function reject(applicationId) {
  await store.dispatch("rejectApplication", { applicationId, itemId });
}

function formatDate(value) {
  if (!value) return "-";
  const date = new Date(value);
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}-${String(
    date.getDate()
  ).padStart(2, "0")}`;
}

function formatDateTime(value) {
  if (!value) return "-";
  const date = new Date(value);
  return `${formatDate(value)} ${String(date.getHours()).padStart(2, "0")}:${String(
    date.getMinutes()
  ).padStart(2, "0")}`;
}

function formatItemStatus(status) {
  const map = {
    AVAILABLE: "可领取",
    RESERVED: "已预留",
    DONATED: "已捐出",
    OFF_SHELF: "已下架"
  };
  return map[status] || status || "-";
}

function formatClaimStatus(status) {
  const map = {
    PENDING: "待处理",
    APPROVED: "已通过",
    REJECTED: "已拒绝",
    CANCELED: "已取消"
  };
  return map[status] || status || "-";
}

function formatRole(role) {
  const map = {
    STUDENT: "学生",
    TEACHER: "老师",
    ADMIN: "管理员"
  };
  return map[role] || role || "-";
}
</script>

<style scoped>
.item-detail-page {
  min-height: 100vh;
}
</style>
