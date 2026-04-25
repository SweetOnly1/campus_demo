<template>
  <div class="profile-page">
    <v-container class="py-8 profile-container">
      <div class="d-flex align-center mb-5 profile-head">
        <v-btn variant="text" class="mr-2" prepend-icon="mdi-arrow-left" @click="goDashboard">返回</v-btn>
        <h2 class="text-h5">个人中心</h2>
      </div>

    <v-row>
      <v-col cols="12" md="4">
        <v-card rounded="xl" class="mb-4 profile-card">
          <v-card-title class="d-flex align-center ga-2"><v-icon icon="mdi-account-circle-outline" color="primary" />个人资料</v-card-title>
          <v-card-text>
            <div class="text-body-2 text-medium-emphasis mb-3">
              账号：{{ user?.studentNo || user?.phoneNumber || "暂无账号信息" }}
            </div>
            <div class="d-flex align-center mb-3">
              <span class="text-body-2 mr-2">信誉分：</span>
              <v-chip size="small" color="secondary" variant="tonal">
                {{ user?.reputationScore ?? 100 }}
              </v-chip>
            </div>
            <v-text-field v-model="profileForm.fullName" label="姓名" variant="outlined" />
            <v-btn color="primary" block @click="saveProfile">保存资料</v-btn>
          </v-card-text>
        </v-card>

        <v-card rounded="xl" class="profile-card">
          <v-card-title class="d-flex align-center ga-2"><v-icon icon="mdi-lock-reset" color="secondary" />修改密码</v-card-title>
          <v-card-text>
            <v-text-field
              v-model="passwordForm.currentPassword"
              :type="showCurrentPassword ? 'text' : 'password'"
              :append-inner-icon="showCurrentPassword ? 'mdi-eye-off' : 'mdi-eye'"
              @click:append-inner="showCurrentPassword = !showCurrentPassword"
              label="当前密码"
              variant="outlined"
            />
            <v-text-field
              v-model="passwordForm.newPassword"
              :type="showNewPassword ? 'text' : 'password'"
              :append-inner-icon="showNewPassword ? 'mdi-eye-off' : 'mdi-eye'"
              @click:append-inner="showNewPassword = !showNewPassword"
              label="新密码"
              variant="outlined"
            />
            <v-text-field
              v-model="passwordForm.confirmPassword"
              :type="showConfirmPassword ? 'text' : 'password'"
              :append-inner-icon="showConfirmPassword ? 'mdi-eye-off' : 'mdi-eye'"
              @click:append-inner="showConfirmPassword = !showConfirmPassword"
              label="确认新密码"
              variant="outlined"
            />
            <v-btn color="secondary" block @click="updatePassword">更新密码</v-btn>
          </v-card-text>
        </v-card>
      </v-col>

      <v-col cols="12" md="8">
        <v-card rounded="xl" class="mb-4 profile-card">
          <v-card-title class="d-flex align-center">
            <span class="d-flex align-center ga-2"><v-icon icon="mdi-package-variant-closed" color="primary" />我的发布</span>
            <v-spacer />
            <v-btn color="primary" size="small" class="mr-2 action-btn" prepend-icon="mdi-plus-circle-outline" @click="openPublishDialog">发布闲置物品</v-btn>
            <v-btn variant="text" size="small" @click="refreshMine">刷新</v-btn>
          </v-card-title>
          <v-card-text>
            <v-alert
              v-if="myItems.length === 0"
              type="info"
              variant="tonal"
              text="你还没有发布物品。"
            />
            <v-table v-else density="comfortable">
              <thead>
                <tr>
                  <th>物品</th>
                  <th>分类</th>
                  <th>状态</th>
                  <th>发布时间</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in myItems" :key="item.itemId">
                  <td>
                    <div class="d-flex align-center ga-2">
                      <v-img :src="resolvedImage(item.imageUrl)" width="42" height="42" cover class="item-thumb" />
                      <div>
                        <div class="font-weight-medium">{{ item.itemName }}</div>
                        <div class="text-caption text-medium-emphasis">{{ item.itemDescription }}</div>
                      </div>
                    </div>
                  </td>
                  <td>{{ item.category }}</td>
                  <td>
                    <v-chip size="small" :color="statusColor(item.itemStatus)" variant="tonal">
                      {{ formatItemStatus(item.itemStatus) }}
                    </v-chip>
                  </td>
                  <td>{{ formatDateTime(item.createdAt) }}</td>
                  <td>
                    <v-btn size="small" variant="text" @click="openEditDialog(item)">编辑</v-btn>
                    <v-btn
                      size="small"
                      variant="text"
                      color="warning"
                      :disabled="item.itemStatus !== 'AVAILABLE'"
                      @click="offShelf(item)"
                    >
                      下架
                    </v-btn>
                    <v-btn
                      size="small"
                      variant="text"
                      color="error"
                      @click="removeItem(item)"
                    >
                      删除
                    </v-btn>
                  </td>
                </tr>
              </tbody>
            </v-table>
          </v-card-text>
        </v-card>

        <v-card rounded="xl" class="profile-card">
          <v-card-title class="d-flex align-center ga-2"><v-icon icon="mdi-file-document-outline" color="secondary" />我的申请</v-card-title>
          <v-card-text>
            <v-alert
              v-if="myApplications.length === 0"
              type="info"
              variant="tonal"
              text="暂无申请记录。"
            />
            <v-table v-else density="comfortable">
              <thead>
                <tr>
                  <th>物品</th>
                  <th>发布者</th>
                  <th>状态</th>
                  <th>申请时间</th>
                  <th>备注</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="app in myApplications" :key="app.claimId">
                  <td>{{ app.itemName }}</td>
                  <td>{{ app.donorName }}</td>
                  <td>
                    <v-chip size="small" :color="claimStatusColor(app.claimStatus)" variant="tonal">
                      {{ formatClaimStatus(app.claimStatus) }}
                    </v-chip>
                  </td>
                  <td>{{ formatDateTime(app.createdAt) }}</td>
                  <td>{{ app.requestNote || "-" }}</td>
                </tr>
              </tbody>
            </v-table>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
    </v-container>

  <v-dialog v-model="editDialog" max-width="680">
    <v-card rounded="lg">
      <v-card-title>编辑物品</v-card-title>
      <v-card-text>
        <v-row>
          <v-col cols="12" md="6">
            <v-text-field v-model="itemForm.itemName" label="物品名称" variant="outlined" />
          </v-col>
          <v-col cols="12" md="6">
            <v-select v-model="itemForm.category" :items="dbCategoryOptions" label="分类" variant="outlined" />
          </v-col>
          <v-col cols="12">
            <v-text-field v-model="itemForm.pickupLocation" label="取件地点" variant="outlined" />
          </v-col>
          <v-col cols="12">
            <v-textarea v-model="itemForm.itemDescription" label="物品描述" variant="outlined" />
          </v-col>
          <v-col cols="12">
            <v-file-input
              label="替换图片（可选）"
              accept="image/*"
              variant="outlined"
              show-size
              @update:model-value="onImageChange"
            />
          </v-col>
        </v-row>
      </v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn variant="text" @click="editDialog = false">取消</v-btn>
        <v-btn color="primary" @click="submitItemUpdate">保存</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>

    <v-dialog v-model="publishDialog" max-width="720">
    <v-card rounded="xl">
      <v-card-title>发布闲置物品</v-card-title>
      <v-card-text>
        <v-row>
          <v-col cols="12" md="6">
            <v-text-field v-model="publishForm.itemName" label="物品名称" variant="outlined" />
          </v-col>
          <v-col cols="12" md="6">
            <v-select v-model="publishForm.category" :items="dbCategoryOptions" label="分类" variant="outlined" />
          </v-col>
          <v-col cols="12">
            <v-text-field v-model="publishForm.pickupLocation" label="取件地点" variant="outlined" />
          </v-col>
          <v-col cols="12">
            <v-textarea v-model="publishForm.itemDescription" label="物品描述" variant="outlined" />
          </v-col>
          <v-col cols="12">
            <v-file-input
              label="物品图片（可选）"
              accept="image/*"
              variant="outlined"
              show-size
              @update:model-value="onPublishImageChange"
            />
          </v-col>
        </v-row>
      </v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn variant="text" @click="publishDialog = false">取消</v-btn>
        <v-btn color="primary" :loading="publishing" @click="submitPublishItem">发布</v-btn>
      </v-card-actions>
    </v-card>
    </v-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { useStore } from "vuex";
import client, { apiBaseURL } from "../api/client";

const store = useStore();
const router = useRouter();

const editDialog = ref(false);
const publishDialog = ref(false);
const publishing = ref(false);
const editingItemId = ref(null);
const dbCategoryOptions = ref([]);
const showCurrentPassword = ref(false);
const showNewPassword = ref(false);
const showConfirmPassword = ref(false);

const profileForm = reactive({
  fullName: ""
});

const passwordForm = reactive({
  currentPassword: "",
  newPassword: "",
  confirmPassword: ""
});

const itemForm = reactive({
  itemName: "",
  category: "",
  itemDescription: "",
  pickupLocation: "",
  imageFile: null
});

const publishForm = reactive({
  itemName: "",
  category: "",
  itemDescription: "",
  pickupLocation: "",
  imageFile: null
});

const user = computed(() => store.state.user);
const myItems = computed(() => store.state.myItems);
const myApplications = computed(() => store.state.myApplications);

onMounted(async () => {
  await store.dispatch("fetchMyProfile");
  await refreshMine();
  await store.dispatch("fetchMyApplications");
  loadDbCategories();
});

watch(
  () => user.value,
  (next) => {
    profileForm.fullName = next?.fullName || "";
  },
  { immediate: true }
);

async function loadDbCategories() {
  try {
    const { data } = await client.get("/items/categories");
    dbCategoryOptions.value = data || [];
  } catch {
    dbCategoryOptions.value = [];
  }
}

function goDashboard() {
  router.push("/");
}

async function refreshMine() {
  await store.dispatch("fetchMyItems");
}

async function saveProfile() {
  if (!profileForm.fullName.trim()) {
    store.commit("setMessage", { text: "姓名不能为空", type: "error" });
    return;
  }
  try {
    await store.dispatch("updateMyProfile", {
      fullName: profileForm.fullName.trim()
    });
  } catch (error) {
    // handled by snackbar
  }
}

function openPublishDialog() {
  resetPublishForm();
  publishDialog.value = true;
}

function onPublishImageChange(fileOrFiles) {
  if (Array.isArray(fileOrFiles)) {
    publishForm.imageFile = fileOrFiles[0] || null;
    return;
  }
  publishForm.imageFile = fileOrFiles || null;
}

function resetPublishForm() {
  publishForm.itemName = "";
  publishForm.category = "";
  publishForm.itemDescription = "";
  publishForm.pickupLocation = "";
  publishForm.imageFile = null;
}

async function submitPublishItem() {
  if (
    !publishForm.itemName.trim()
    || !publishForm.category.trim()
    || !publishForm.itemDescription.trim()
    || !publishForm.pickupLocation.trim()
  ) {
    store.commit("setMessage", { text: "请完整填写物品信息", type: "error" });
    return;
  }
  publishing.value = true;
  try {
    await store.dispatch("publishItem", {
      itemName: publishForm.itemName.trim(),
      category: publishForm.category.trim(),
      itemDescription: publishForm.itemDescription.trim(),
      pickupLocation: publishForm.pickupLocation.trim(),
      imageFile: publishForm.imageFile
    });
    publishDialog.value = false;
    resetPublishForm();
    await refreshMine();
  } catch (error) {
    // handled by snackbar
  } finally {
    publishing.value = false;
  }
}

async function updatePassword() {
  if (!passwordForm.currentPassword || !passwordForm.newPassword || !passwordForm.confirmPassword) {
    store.commit("setMessage", { text: "请完整填写密码字段", type: "error" });
    return;
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    store.commit("setMessage", { text: "新密码与确认密码不一致", type: "error" });
    return;
  }
  try {
    await store.dispatch("changeMyPassword", {
      currentPassword: passwordForm.currentPassword,
      newPassword: passwordForm.newPassword,
      confirmPassword: passwordForm.confirmPassword
    });
    await store.dispatch("logout");
    store.commit("setMessage", { text: "密码修改成功，请重新登录", type: "success" });
    await router.push("/login");
    passwordForm.currentPassword = "";
    passwordForm.newPassword = "";
    passwordForm.confirmPassword = "";
  } catch (error) {
    // handled by snackbar
  }
}

function openEditDialog(item) {
  editingItemId.value = item.itemId;
  itemForm.itemName = item.itemName || "";
  itemForm.category = item.category || "";
  itemForm.itemDescription = item.itemDescription || "";
  itemForm.pickupLocation = item.pickupLocation || "";
  itemForm.imageFile = null;
  editDialog.value = true;
}

function onImageChange(fileOrFiles) {
  if (Array.isArray(fileOrFiles)) {
    itemForm.imageFile = fileOrFiles[0] || null;
    return;
  }
  itemForm.imageFile = fileOrFiles || null;
}

async function submitItemUpdate() {
  if (!editingItemId.value) return;
  if (!itemForm.itemName.trim() || !itemForm.category.trim() || !itemForm.itemDescription.trim() || !itemForm.pickupLocation.trim()) {
    store.commit("setMessage", { text: "请完整填写物品信息", type: "error" });
    return;
  }
  try {
    await store.dispatch("updateMyItem", {
      itemId: editingItemId.value,
      itemName: itemForm.itemName.trim(),
      category: itemForm.category.trim(),
      itemDescription: itemForm.itemDescription.trim(),
      pickupLocation: itemForm.pickupLocation.trim(),
      imageFile: itemForm.imageFile
    });
    editDialog.value = false;
  } catch (error) {
    // handled by snackbar
  }
}

async function offShelf(item) {
  try {
    await store.dispatch("offShelfItem", item.itemId);
  } catch (error) {
    // handled by snackbar
  }
}

async function removeItem(item) {
  const confirmed = window.confirm(`确认删除“${item.itemName}”吗？删除后无法恢复。`);
  if (!confirmed) {
    return;
  }
  try {
    await store.dispatch("deleteMyItem", item.itemId);
  } catch (error) {
    // handled by snackbar
  }
}

function resolvedImage(url) {
  if (!url) return "https://placehold.co/120x120/E8EEF7/4B5A73?text=%E6%9A%82%E6%97%A0%E5%9B%BE%E7%89%87";
  if (url.startsWith("http")) return url;
  return `${apiBaseURL}${url}`;
}

function statusColor(status) {
  if (status === "AVAILABLE") return "success";
  if (status === "OFF_SHELF") return "warning";
  if (status === "DONATED") return "primary";
  return "grey";
}

function claimStatusColor(status) {
  if (status === "APPROVED") return "success";
  if (status === "REJECTED") return "error";
  return "warning";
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
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background:
    radial-gradient(circle at 0% 10%, rgba(15, 98, 254, 0.08), transparent 24%),
    radial-gradient(circle at 100% 0%, rgba(0, 159, 134, 0.08), transparent 22%);
}

.profile-container {
  max-width: 1240px;
}

.profile-head h2 {
  letter-spacing: 0.01em;
  font-weight: 800;
}

.profile-card {
  border: 1px solid rgba(15, 23, 42, 0.08);
  box-shadow: 0 12px 24px rgba(17, 39, 72, 0.08);
}

.action-btn {
  box-shadow: 0 10px 18px rgba(15, 98, 254, 0.24);
}

.item-thumb {
  border-radius: 10px;
  border: 1px solid rgba(15, 23, 42, 0.08);
}
</style>
