<template>
  <div class="dashboard-page">
    <v-layout>
    <v-app-bar class="dashboard-topbar" color="surface" border="b" density="comfortable" elevation="0">
      <v-app-bar-title class="brand-title">校园互捐平台</v-app-bar-title>
      <v-spacer />
      <div class="welcome-text mr-3 d-none d-sm-block">你好，{{ user?.fullName }}</div>
      <v-btn variant="text" class="mr-1 nav-btn" @click="goProfile">个人中心</v-btn>
      <v-btn
        v-if="user?.role === 'ADMIN'"
        color="secondary"
        variant="tonal"
        class="mr-1 nav-btn"
        @click="goAdmin"
      >
        管理后台
      </v-btn>
      <v-badge :content="unreadNotifications" :model-value="unreadNotifications > 0" color="error" class="mr-1">
        <v-btn variant="text" class="nav-btn" @click="goNotifications">通知</v-btn>
      </v-badge>
      <v-badge :content="totalUnreadChat" :model-value="totalUnreadChat > 0" color="error" class="mr-1">
        <v-btn variant="text" class="nav-btn" @click="goChat">聊天</v-btn>
      </v-badge>
      <v-btn variant="text" class="nav-btn" @click="onLogout">退出登录</v-btn>
    </v-app-bar>

    <v-main>
      <v-container class="py-6 dashboard-container">
        <v-sheet class="hero-panel pa-5 pa-md-7 mb-5" rounded="xl" color="surface">
          <div class="hero-orb hero-orb-a" />
          <div class="hero-orb hero-orb-b" />
          <v-row align="center">
            <v-col cols="12" md="8">
              <div class="hero-kicker">捐赠大厅</div>
              <h1 class="hero-title">发现校内可用的闲置物品</h1>
              <p class="hero-subtitle">
                浏览最新发布物品，提交申请，并与发布者直接沟通。
              </p>
              <div class="hero-metrics mt-4">
                <v-chip size="small" variant="flat" color="primary" class="metric-chip" prepend-icon="mdi-package-variant-closed">在架物品 {{ totalElements }}</v-chip>
                <v-chip size="small" variant="flat" color="secondary" class="metric-chip" prepend-icon="mdi-bullhorn-outline">置顶活动 {{ topActivities.length }}</v-chip>
                <v-chip size="small" variant="flat" color="accent" class="metric-chip" prepend-icon="mdi-account-badge-outline">角色 {{ user?.role }}</v-chip>
              </div>
            </v-col>
            <v-col cols="12" md="4" class="d-flex justify-md-end">
              <div class="d-flex ga-2 align-center flex-wrap justify-md-end">
                <v-chip color="primary" variant="tonal" size="large" class="total-chip clickable-chip" @click="scrollToItems">共 {{ totalElements }} 件最新物品</v-chip>
                <v-btn
                  color="primary"
                  variant="flat"
                  prepend-icon="mdi-plus-circle-outline"
                  class="publish-btn"
                  @click="goProfile"
                >
                  发布物品
                </v-btn>
                <v-btn
                  v-if="user?.role === 'TEACHER'"
                  color="secondary"
                  variant="flat"
                  prepend-icon="mdi-bullhorn-outline"
                  class="publish-btn"
                  @click="activityDialog = true"
                >
                  发布相赠活动
                </v-btn>
              </div>
            </v-col>
          </v-row>
        </v-sheet>

        <div class="tabs-wrap mb-3">
          <v-tabs v-model="tab" color="primary" align-tabs="start" class="dashboard-tabs" slider-color="accent">
            <v-tab value="hall" prepend-icon="mdi-home-city-outline">首页</v-tab>
            <v-tab value="mine" prepend-icon="mdi-package-variant-closed">我的发布</v-tab>
            <v-tab value="applications" prepend-icon="mdi-file-document-outline">我的申请</v-tab>
            <v-tab value="inbox" prepend-icon="mdi-inbox-arrow-down-outline">待处理</v-tab>
          </v-tabs>
        </div>

        <v-window v-model="tab" class="tab-window" :touch="false">
          <v-window-item value="hall">
            <v-card class="mb-4 pinned-activity-card surface-card" rounded="lg" elevation="1">
              <v-card-title class="d-flex align-center justify-space-between">
                <span class="text-subtitle-1 font-weight-bold d-flex align-center ga-2">
                  <v-icon icon="mdi-bullhorn-outline" color="secondary" />
                  置顶相赠活动
                </span>
                <v-btn size="small" variant="text" prepend-icon="mdi-refresh" @click="refreshTopActivities">刷新</v-btn>
              </v-card-title>
              <v-card-text>
                <v-row v-if="topActivities.length" dense>
                  <v-col v-for="activity in topActivities" :key="activity.activityId" cols="12" md="6" lg="4">
                    <v-sheet class="activity-card" rounded="lg">
                      <p class="activity-title">{{ activity.title }}</p>
                      <p class="activity-desc">{{ activity.activityDescription }}</p>
                      <div class="text-caption text-medium-emphasis mb-2">
                        老师：{{ activity.teacherName }} ｜ 时间：{{ activity.startDate }} ~ {{ activity.endDate }}
                      </div>
                      <div class="d-flex align-center justify-space-between">
                        <v-chip size="x-small" color="success" variant="tonal">已登记 {{ activity.donationCount || 0 }}</v-chip>
                        <v-btn size="small" color="primary" variant="text" @click="goToActivity(activity.activityId)">查看活动</v-btn>
                      </div>
                    </v-sheet>
                  </v-col>
                </v-row>
                <v-alert v-else type="info" variant="tonal" text="当前暂无置顶相赠活动。" />
              </v-card-text>
            </v-card>

            <v-card class="mb-4 filter-card surface-card" rounded="lg" elevation="1">
              <v-card-title class="text-subtitle-1 font-weight-bold d-flex align-center ga-2">
                <v-icon icon="mdi-tune-variant" color="primary" />
                搜索与筛选
              </v-card-title>
              <v-card-text>
                <v-row dense align="center">
                  <v-col cols="12" md="2">
                    <v-text-field
                      v-model="filters.keyword"
                      label="物品名称"
                      variant="outlined"
                      density="comfortable"
                      hide-details
                      clearable
                      placeholder="输入关键词模糊搜索"
                    />
                  </v-col>
                  <v-col cols="12" md="1">
                    <v-select
                      v-model="filters.category"
                      :items="dbCategoryOptions"
                      label="分类"
                      clearable
                      variant="outlined"
                      density="comfortable"
                      hide-details
                    />
                  </v-col>
                  <v-col cols="12" md="2">
                    <v-text-field
                      v-model="filters.startDate"
                      label="开始日期"
                      type="date"
                      variant="outlined"
                      density="comfortable"
                      hide-details
                    />
                  </v-col>
                  <v-col cols="12" md="2">
                    <v-text-field
                      v-model="filters.endDate"
                      label="结束日期"
                      type="date"
                      variant="outlined"
                      density="comfortable"
                      hide-details
                    />
                  </v-col>
                  <v-col cols="12" md="2">
                    <v-select
                      v-model="sort.by"
                      :items="sortFieldOptions"
                      item-title="label"
                      item-value="value"
                      label="排序字段"
                      variant="outlined"
                      density="comfortable"
                      hide-details
                    />
                  </v-col>
                  <v-col cols="12" md="1">
                    <v-select
                      v-model="sort.direction"
                      :items="sortDirectionOptions"
                      item-title="label"
                      item-value="value"
                      label="排序方式"
                      variant="outlined"
                      density="comfortable"
                      hide-details
                    />
                  </v-col>
                  <v-col cols="12" md="2" class="d-flex justify-end ga-2">
                    <v-btn color="primary" @click="applyFilters">应用</v-btn>
                    <v-btn variant="text" @click="resetFilters">重置</v-btn>
                  </v-col>
                </v-row>
              </v-card-text>
            </v-card>

            <v-row v-if="availableItems.length" ref="itemsGridRef" class="items-grid">
              <v-col v-for="item in availableItems" :key="item.itemId" cols="12" sm="6" lg="4">
                <ItemCard
                  :item="item"
                  :can-claim="item.donorId !== user?.userId"
                  @claim="openApplyDialog"
                  @view="goToDetail"
                />
              </v-col>
            </v-row>
            <v-alert v-else type="info" variant="tonal" text="当前筛选条件下暂无物品。" />

            <div class="d-flex justify-center align-center mt-6 ga-3">
              <v-pagination :model-value="page" :length="totalPages" :total-visible="5" @update:model-value="changePage" />
              <div class="d-flex align-center ga-2">
                <span class="text-body-2 text-medium-emphasis">跳至</span>
                <v-text-field
                  v-model="jumpPage"
                  type="number"
                  density="compact"
                  variant="outlined"
                  hide-details
                  style="width: 60px"
                  min="1"
                  :max="totalPages"
                  @keydown.enter="handleJumpPage"
                />
                <span class="text-body-2 text-medium-emphasis">页</span>
                <v-btn size="small" variant="tonal" color="primary" @click="handleJumpPage">跳转</v-btn>
              </div>
            </div>
          </v-window-item>

          <v-window-item value="mine">
            <v-row v-if="myItems.length">
              <v-col v-for="item in myItems" :key="item.itemId" cols="12" sm="6" lg="4">
                <ItemCard :item="item" :show-apply-action="false" @view="goToDetail" />
              </v-col>
            </v-row>
            <v-alert v-else type="info" variant="tonal" text="你还没有发布物品。" />
          </v-window-item>

          <v-window-item value="applications">
            <v-card rounded="lg" elevation="1" class="surface-card table-card">
              <v-table density="comfortable">
                <thead>
                  <tr>
                    <th>物品</th>
                    <th>发布者</th>
                    <th>备注</th>
                    <th>状态</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="app in myApplications" :key="app.claimId">
                    <td class="d-flex align-center ga-2">
                      <v-avatar v-if="app.imageUrl" size="36" rounded="sm" class="flex-shrink-0">
                        <v-img :src="resolvedImage(app.imageUrl)" cover />
                      </v-avatar>
                      <v-avatar v-else size="36" rounded="sm" color="grey-lighten-3" class="flex-shrink-0">
                        <v-icon icon="mdi-image-off-outline" size="18" color="grey" />
                      </v-avatar>
                      {{ app.itemName }}
                    </td>
                    <td>{{ app.donorName }}</td>
                    <td>{{ app.requestNote || "-" }}</td>
                    <td>{{ formatClaimStatus(app.claimStatus) }}</td>
                    <td>
                      <v-btn
                        size="small"
                        color="warning"
                        variant="text"
                        :disabled="app.claimStatus !== 'PENDING'"
                        @click="cancelApply(app.claimId)"
                      >
                        取消
                      </v-btn>
                    </td>
                  </tr>
                </tbody>
              </v-table>
            </v-card>
          </v-window-item>

          <v-window-item value="inbox">
            <v-card rounded="lg" elevation="1" class="surface-card table-card">
              <v-table density="comfortable">
                <thead>
                  <tr>
                    <th>物品</th>
                    <th>申请人</th>
                    <th>备注</th>
                    <th>状态</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="app in inboxApplications" :key="app.claimId">
                    <td class="d-flex align-center ga-2">
                      <v-avatar v-if="app.imageUrl" size="36" rounded="sm" class="flex-shrink-0">
                        <v-img :src="resolvedImage(app.imageUrl)" cover />
                      </v-avatar>
                      <v-avatar v-else size="36" rounded="sm" color="grey-lighten-3" class="flex-shrink-0">
                        <v-icon icon="mdi-image-off-outline" size="18" color="grey" />
                      </v-avatar>
                      {{ app.itemName }}
                    </td>
                    <td>{{ app.requesterName }}</td>
                    <td>{{ app.requestNote || "-" }}</td>
                    <td>{{ formatClaimStatus(app.claimStatus) }}</td>
                    <td>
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
          </v-window-item>
        </v-window>
      </v-container>
    </v-main>
    </v-layout>

    <v-dialog v-model="applyDialog" max-width="520">
      <v-card rounded="lg">
        <v-card-title>申请物品</v-card-title>
        <v-card-text>
          <div class="mb-2">物品：{{ selectedItem?.itemName }}</div>
          <v-textarea v-model="applyNote" label="申请说明（可选）" variant="outlined" />
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="applyDialog = false">取消</v-btn>
          <v-btn color="primary" @click="submitApply">提交</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <v-dialog v-model="activityDialog" max-width="620">
      <v-card rounded="lg">
        <v-card-title>发布相赠活动</v-card-title>
        <v-card-text>
          <v-form ref="activityFormRef" @submit.prevent="submitActivity">
            <v-text-field
              v-model="activityForm.title"
              label="活动标题"
              variant="outlined"
              :rules="[requiredRule('请输入活动标题')]"
            />
            <v-textarea
              v-model="activityForm.activityDescription"
              label="活动说明"
              variant="outlined"
              :rules="[requiredRule('请输入活动说明')]"
            />
            <v-row dense>
              <v-col cols="12" md="6">
                <v-text-field
                  v-model="activityForm.startDate"
                  type="date"
                  label="开始日期"
                  variant="outlined"
                  :rules="[requiredRule('请选择开始日期')]"
                />
              </v-col>
              <v-col cols="12" md="6">
                <v-text-field
                  v-model="activityForm.endDate"
                  type="date"
                  label="结束日期"
                  variant="outlined"
                  :rules="[requiredRule('请选择结束日期')]"
                />
              </v-col>
            </v-row>
          </v-form>
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="activityDialog = false">取消</v-btn>
          <v-btn color="secondary" :loading="publishingActivity" @click="submitActivity">发布</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { useStore } from "vuex";
import ItemCard from "../components/ItemCard.vue";
import client, { apiBaseURL } from "../api/client";

const store = useStore();
const router = useRouter();

const tab = ref("hall");
const applyDialog = ref(false);
const selectedItem = ref(null);
const applyNote = ref("");
const activityDialog = ref(false);
const publishingActivity = ref(false);
const activityFormRef = ref(null);
const itemsGridRef = ref(null);
const jumpPage = ref(null);
const itemNameOptions = ref([]);
const itemNameSearch = ref(null);
const dbCategoryOptions = ref([]);
let itemNameTimer = null;
const activityForm = reactive({
  title: "",
  activityDescription: "",
  startDate: "",
  endDate: ""
});

const filters = reactive({
  keyword: store.state.filters.keyword,
  category: store.state.filters.category,
  startDate: store.state.filters.startDate,
  endDate: store.state.filters.endDate
});

const sort = reactive({
  by: store.state.sort.by,
  direction: store.state.sort.direction
});

const sortFieldOptions = [
  { label: "发布时间", value: "createdAt" },
  { label: "分类", value: "category" },
  { label: "名称", value: "itemName" }
];

const sortDirectionOptions = [
  { label: "降序", value: "desc" },
  { label: "升序", value: "asc" }
];

const user = computed(() => store.state.user);
const availableItems = computed(() => store.getters.pagedAvailableItems);
const categoryOptions = computed(() => store.getters.categoryOptions);
const totalPages = computed(() => store.getters.availableTotalPages);
const totalElements = computed(() => store.getters.availableTotalElements);
const page = computed(() => store.state.page);
const myItems = computed(() => store.state.myItems);
const myApplications = computed(() => store.state.myApplications);
const inboxApplications = computed(() => store.state.inboxApplications);
const totalUnreadChat = computed(() => store.getters.totalUnreadChat);
const unreadNotifications = computed(() => (store.state.notifications || []).filter((item) => !item.read).length);
const topActivities = computed(() => store.state.topActivities);

onMounted(async () => {
  await store.dispatch("fetchItems", { resetPage: true });
  await store.dispatch("fetchTopActivities", 6);
  await store.dispatch("fetchMyItems");
  await store.dispatch("fetchMyApplications");
  await store.dispatch("fetchInboxApplications");
  await store.dispatch("fetchNotifications");
  await store.dispatch("connectChat");
  loadDbCategories();
  loadItemNames("");
});

watch(tab, async (current) => {
  if (current === "mine") {
    await store.dispatch("fetchMyItems");
  } else if (current === "applications") {
    await store.dispatch("fetchMyApplications");
  } else if (current === "inbox") {
    await store.dispatch("fetchInboxApplications");
  }
});

async function onLogout() {
  await store.dispatch("logout");
  router.push("/login");
}

function goChat() {
  router.push("/chat");
}

function goNotifications() {
  router.push("/notifications");
}

function goProfile() {
  router.push("/profile");
}

function goAdmin() {
  router.push("/admin");
}

function goToActivity(activityId) {
  router.push(`/activities/${activityId}`);
}

async function refreshTopActivities() {
  await store.dispatch("fetchTopActivities", 6);
}

async function applyFilters() {
  store.commit("setFilters", { ...filters });
  store.commit("setSort", { ...sort });
  await store.dispatch("fetchItems", { resetPage: true });
}

function resetFilters() {
  filters.keyword = "";
  filters.category = "";
  filters.startDate = "";
  filters.endDate = "";
  sort.by = "createdAt";
  sort.direction = "desc";
  applyFilters();
}

async function changePage(pageNo) {
  store.commit("setPage", pageNo);
  await store.dispatch("fetchItems");
}

function handleJumpPage() {
  const target = parseInt(jumpPage.value, 10);
  if (!isNaN(target) && target >= 1 && target <= totalPages.value) {
    changePage(target);
    jumpPage.value = null;
  }
}

function openApplyDialog(item) {
  selectedItem.value = item;
  applyNote.value = "";
  applyDialog.value = true;
}

const requiredRule = (message) => (value) => !!String(value || "").trim() || message;

async function submitActivity() {
  if (!activityFormRef.value) return;
  const { valid } = await activityFormRef.value.validate();
  if (!valid) return;
  publishingActivity.value = true;
  try {
    await store.dispatch("createTeacherActivity", {
      title: activityForm.title.trim(),
      activityDescription: activityForm.activityDescription.trim(),
      startDate: activityForm.startDate,
      endDate: activityForm.endDate
    });
    activityDialog.value = false;
    activityForm.title = "";
    activityForm.activityDescription = "";
    activityForm.startDate = "";
    activityForm.endDate = "";
    await refreshTopActivities();
  } finally {
    publishingActivity.value = false;
  }
}

async function submitApply() {
  if (!selectedItem.value) return;
  try {
    await store.dispatch("applyForItem", {
      itemId: selectedItem.value.itemId,
      requestNote: applyNote.value
    });
    applyDialog.value = false;
  } catch (error) {
    // handled in snackbar
  }
}

async function approve(applicationId) {
  await store.dispatch("approveApplication", { applicationId });
}

async function reject(applicationId) {
  await store.dispatch("rejectApplication", { applicationId });
}

async function cancelApply(claimId) {
  if (!window.confirm("确认取消该申请吗？")) return;
  await store.dispatch("cancelApplication", { applicationId: claimId });
}

function goToDetail(item) {
  router.push(`/items/${item.itemId}`);
}

function scrollToItems() {
  tab.value = "hall";
  setTimeout(() => {
    const el = itemsGridRef.value?.$el || itemsGridRef.value;
    if (el) {
      el.scrollIntoView({ behavior: "smooth", block: "start" });
    }
  }, 100);
}

async function loadDbCategories() {
  try {
    const { data } = await client.get("/items/categories");
    dbCategoryOptions.value = data || [];
  } catch {
    dbCategoryOptions.value = [];
  }
}

async function loadItemNames(keyword) {
  try {
    const { data } = await client.get("/items/names", { params: { keyword: keyword || null } });
    itemNameOptions.value = data || [];
  } catch {
    itemNameOptions.value = [];
  }
}

function onItemNameSearch(val) {
  itemNameSearch.value = val;
  clearTimeout(itemNameTimer);
  itemNameTimer = setTimeout(() => {
    loadItemNames(val || "");
  }, 300);
}

function resolvedImage(url) {
  if (!url) return "https://placehold.co/120x120/E8EEF7/4B5A73?text=%E6%9A%82%E6%97%A0%E5%9B%BE%E7%89%87";
  if (url.startsWith("http")) return url;
  return `${apiBaseURL}${url}`;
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
</script>

<style scoped>
.dashboard-page {
  min-height: 100vh;
  background:
    radial-gradient(circle at 5% -4%, rgba(15, 98, 254, 0.14), transparent 35%),
    radial-gradient(circle at 98% 18%, rgba(0, 159, 134, 0.12), transparent 30%),
    linear-gradient(180deg, #f7f9fc 0%, #f1f6fb 100%);
}

.dashboard-topbar {
  backdrop-filter: blur(6px);
  border-bottom: 1px solid rgba(13, 27, 45, 0.08) !important;
  background: rgba(255, 255, 255, 0.72) !important;
}

.brand-title {
  font-weight: 700;
  letter-spacing: 0.01em;
  font-family: "Montserrat", "Noto Sans SC", sans-serif;
}

.welcome-text {
  color: #5c6978;
  font-size: 13px;
}

.nav-btn {
  font-weight: 700;
}

.dashboard-container {
  max-width: 1260px;
}

.hero-panel {
  position: relative;
  overflow: hidden;
  border: 1px solid rgba(15, 23, 42, 0.05);
  box-shadow: 0 20px 46px rgba(17, 39, 72, 0.1);
  background:
    linear-gradient(130deg, rgba(255, 255, 255, 0.97) 10%, rgba(245, 251, 255, 0.97) 100%),
    #ffffff;
}

.hero-orb {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
}

.hero-orb-a {
  width: 280px;
  height: 280px;
  right: -70px;
  top: -90px;
  background: radial-gradient(circle, rgba(29, 78, 216, 0.16), rgba(29, 78, 216, 0));
}

.hero-orb-b {
  width: 220px;
  height: 220px;
  right: 200px;
  bottom: -120px;
  background: radial-gradient(circle, rgba(15, 118, 110, 0.16), rgba(15, 118, 110, 0));
}

.hero-kicker {
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: #2d64ce;
}

.hero-title {
  margin: 6px 0 8px;
  font-size: clamp(30px, 4vw, 44px);
  line-height: 1.15;
  font-weight: 800;
  color: #111827;
  font-family: "Montserrat", "Noto Sans SC", sans-serif;
}

.hero-subtitle {
  margin: 0;
  font-size: 16px;
  line-height: 1.85;
  color: #4f5f71;
  max-width: 640px;
}

.hero-metrics {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.metric-chip {
  font-weight: 700;
  letter-spacing: 0.02em;
}

.total-chip {
  font-weight: 700;
}

.clickable-chip {
  cursor: pointer;
  transition: transform 0.15s ease, box-shadow 0.15s ease;
}

.clickable-chip:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(15, 98, 254, 0.25);
}

.publish-btn {
  box-shadow: 0 10px 20px rgba(15, 98, 254, 0.24);
}

.tabs-wrap {
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.74), rgba(255, 255, 255, 0.96));
  border: 1px solid rgba(15, 23, 42, 0.07);
  border-radius: 16px;
  padding: 4px 10px;
}

.dashboard-tabs :deep(.v-btn) {
  font-weight: 700;
  letter-spacing: 0.02em;
}

.dashboard-tabs :deep(.v-tab) {
  min-height: 44px;
}

.tab-window {
  min-height: 420px;
}

.surface-card {
  border: 1px solid rgba(15, 23, 42, 0.08);
  box-shadow: 0 14px 30px rgba(23, 44, 76, 0.08);
  background: linear-gradient(180deg, #ffffff 0%, #fcfdff 100%);
}

.pinned-activity-card {
  background:
    radial-gradient(circle at 110% -20%, rgba(29, 78, 216, 0.16), transparent 44%),
    linear-gradient(150deg, #ffffff 0%, #f7fbff 100%);
}

.filter-card {
  background:
    radial-gradient(circle at 0% 120%, rgba(234, 88, 12, 0.12), transparent 36%),
    linear-gradient(150deg, #ffffff 0%, #f9fcff 100%);
}

.activity-card {
  border: 1px solid rgba(15, 23, 42, 0.08);
  padding: 14px;
  min-height: 170px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  background: linear-gradient(160deg, #ffffff 0%, #f4f8ff 100%);
  transition: transform 0.22s ease, box-shadow 0.22s ease, border-color 0.22s ease;
}

.activity-card:hover {
  transform: translateY(-4px);
  border-color: rgba(15, 98, 254, 0.35);
  box-shadow: 0 14px 24px rgba(29, 78, 216, 0.16);
}

.activity-title {
  margin: 0 0 6px;
  font-weight: 700;
}

.activity-desc {
  margin: 0 0 8px;
  color: #51606f;
  font-size: 13px;
  line-height: 1.5;
}

.items-grid {
  margin-top: 6px;
}

.table-card {
  overflow: hidden;
}

.items-grid > * {
  animation: fade-up 0.36s ease both;
}

.items-grid > *:nth-child(2) { animation-delay: 0.04s; }
.items-grid > *:nth-child(3) { animation-delay: 0.08s; }
.items-grid > *:nth-child(4) { animation-delay: 0.12s; }

@keyframes fade-up {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 960px) {
  .hero-title {
    font-size: 30px;
  }

  .tabs-wrap {
    padding: 4px 6px;
  }
}
</style>
