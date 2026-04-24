<template>
  <v-container class="py-6 activity-page">
    <v-btn variant="text" prepend-icon="mdi-arrow-left" class="mb-3" @click="goBack">返回首页</v-btn>

    <v-card rounded="xl" elevation="1" class="mb-4">
      <v-card-text class="pa-5 pa-md-7">
        <div class="text-overline text-secondary mb-2">相赠活动详情</div>
        <h1 class="text-h5 text-md-h4 font-weight-bold mb-2">{{ activity?.title || "活动详情" }}</h1>
        <p class="text-body-1 text-medium-emphasis mb-3">{{ activity?.activityDescription }}</p>
        <div class="meta-row">
          <v-chip color="primary" variant="tonal" size="small">发布老师：{{ activity?.teacherName || "-" }}</v-chip>
          <v-chip color="secondary" variant="tonal" size="small">时间：{{ activityDateRange }}</v-chip>
          <v-chip color="success" variant="tonal" size="small">报名数：{{ activity?.donationCount || 0 }}</v-chip>
        </div>
      </v-card-text>
    </v-card>

    <v-row>
      <v-col cols="12" md="6" v-if="isStudent">
        <v-card rounded="lg" elevation="1">
          <v-card-title>我想参与捐赠</v-card-title>
          <v-card-text>
            <v-form ref="formRef" @submit.prevent="submitDonation">
              <v-text-field
                v-model="donationForm.donationItemName"
                label="捐赠物品名称"
                variant="outlined"
                :rules="[requiredRule('请输入物品名称')]"
              />
              <v-textarea
                v-model="donationForm.donationDescription"
                label="物品说明"
                variant="outlined"
                :rules="[requiredRule('请输入物品说明')]"
              />
              <v-text-field
                v-model="donationForm.contactInfo"
                label="联系信息（可选）"
                variant="outlined"
              />
              <v-btn color="primary" type="submit" :loading="submitting" :disabled="submitting">提交登记</v-btn>
            </v-form>
          </v-card-text>
        </v-card>
      </v-col>

      <v-col cols="12" :md="isStudent ? 6 : 12" v-if="isActivityTeacher">
        <v-card rounded="lg" elevation="1">
          <v-card-title class="d-flex align-center justify-space-between">
            <span>活动捐赠情况</span>
            <div class="d-flex ga-2">
              <v-btn size="small" variant="tonal" color="success" :disabled="!hasPendingDonations" :loading="bulkAccepting" @click="bulkAccept">一键接受</v-btn>
              <v-btn size="small" variant="tonal" color="primary" @click="exportDonations" prepend-icon="mdi-microsoft-excel">导出</v-btn>
              <v-btn size="small" variant="tonal" color="primary" :loading="loadingDonations" @click="loadDonations">刷新</v-btn>
            </div>
          </v-card-title>
          <v-card-text>
            <v-table density="comfortable">
              <thead>
                <tr>
                  <th>学生</th>
                  <th>物品</th>
                  <th>说明</th>
                  <th>联系方式</th>
                  <th>状态</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="record in donations" :key="record.donationId">
                  <td>{{ record.studentName }}</td>
                  <td>{{ record.donationItemName }}</td>
                  <td>{{ record.donationDescription }}</td>
                  <td>{{ record.contactInfo || '-' }}</td>
                  <td>
                    <v-chip size="x-small" variant="tonal" :color="donationStatusColor(record.donationStatus)">
                      {{ formatDonationStatus(record.donationStatus) }}
                    </v-chip>
                  </td>
                  <td>
                    <v-btn
                      size="x-small"
                      variant="text"
                      color="success"
                      :disabled="record.donationStatus === 'ACCEPTED'"
                      @click="updateStatus(record, 'ACCEPTED')"
                    >
                      接收
                    </v-btn>
                    <v-btn
                      size="x-small"
                      variant="text"
                      color="error"
                      :disabled="record.donationStatus === 'REJECTED'"
                      @click="updateStatus(record, 'REJECTED')"
                    >
                      拒绝
                    </v-btn>
                    <v-btn
                      size="x-small"
                      variant="text"
                      color="error"
                      @click="removeDonation(record)"
                    >
                      删除
                    </v-btn>
                  </td>
                </tr>
              </tbody>
            </v-table>
            <v-alert
              v-if="!donations.length"
              type="info"
              variant="tonal"
              density="comfortable"
              text="暂时还没有学生提交活动捐赠登记。"
              class="mt-3"
            />
          </v-card-text>
        </v-card>
      </v-col>

      <v-col cols="12" md="6" v-if="isStudent">
        <v-card rounded="lg" elevation="1">
          <v-card-title class="d-flex align-center justify-space-between">
            <span>我的捐赠记录</span>
            <v-btn size="small" variant="tonal" color="primary" :loading="loadingMyDonations" @click="loadMyDonations">
              刷新
            </v-btn>
          </v-card-title>
          <v-card-text>
            <v-table density="comfortable" v-if="myDonations.length">
              <thead>
                <tr>
                  <th>物品</th>
                  <th>说明</th>
                  <th>状态</th>
                  <th>提交时间</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="record in myDonations" :key="record.donationId">
                  <td>{{ record.donationItemName }}</td>
                  <td>{{ record.donationDescription }}</td>
                  <td>
                    <v-chip size="x-small" variant="tonal" :color="donationStatusColor(record.donationStatus)">
                      {{ formatDonationStatus(record.donationStatus) }}
                    </v-chip>
                  </td>
                  <td>{{ formatDateTime(record.submittedAt) }}</td>
                  <td>
                    <v-btn
                      size="x-small"
                      variant="text"
                      color="error"
                      :disabled="record.donationStatus !== 'SUBMITTED'"
                      @click="removeDonation(record)"
                    >
                      删除
                    </v-btn>
                  </td>
                </tr>
              </tbody>
            </v-table>
            <v-alert
              v-else
              type="info"
              variant="tonal"
              density="comfortable"
              text="你还没有提交活动捐赠记录。"
            />
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useStore } from "vuex";
import client from "../api/client";

const store = useStore();
const route = useRoute();
const router = useRouter();
const formRef = ref(null);
const submitting = ref(false);
const loadingDonations = ref(false);
const loadingMyDonations = ref(false);
const bulkAccepting = ref(false);

const donationForm = reactive({
  donationItemName: "",
  donationDescription: "",
  contactInfo: ""
});

const activityId = computed(() => Number(route.params.activityId));
const activity = computed(() => store.state.activityDetail);
const donations = computed(() => store.state.activityDonations);
const myDonations = computed(() => store.state.myActivityDonations);
const user = computed(() => store.state.user);
const isStudent = computed(() => user.value?.role === "STUDENT");
const isActivityTeacher = computed(
  () => user.value?.role === "TEACHER" && user.value?.userId === activity.value?.teacherId
);
const hasPendingDonations = computed(
  () => donations.value.some((d) => d.donationStatus === "SUBMITTED")
);
const activityDateRange = computed(() => {
  if (!activity.value?.startDate) return "-";
  return `${activity.value.startDate} ~ ${activity.value.endDate}`;
});

const requiredRule = (message) => (value) => !!String(value || "").trim() || message;

onMounted(async () => {
  await store.dispatch("fetchActivityDetail", activityId.value);
  if (isActivityTeacher.value) {
    await loadDonations();
  }
  if (isStudent.value) {
    await loadMyDonations();
  }
});

async function loadDonations() {
  loadingDonations.value = true;
  try {
    await store.dispatch("fetchActivityDonations", activityId.value);
  } finally {
    loadingDonations.value = false;
  }
}

async function bulkAccept() {
  if (!window.confirm("确认一键接受所有待处理的捐赠申请吗？")) return;
  bulkAccepting.value = true;
  try {
    await store.dispatch("bulkAcceptActivityDonations", activityId.value);
    await loadDonations();
  } finally {
    bulkAccepting.value = false;
  }
}

async function exportDonations() {
  try {
    const { data } = await client.get(`/activities/${activityId.value}/donations/export`, {
      headers: { Authorization: `Bearer ${user.value?.accessToken || ""}` },
      responseType: "blob"
    });
    const url = window.URL.createObjectURL(new Blob([data]));
    const link = document.createElement("a");
    link.href = url;
    link.setAttribute("download", `activity-${activityId.value}-donations.xlsx`);
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
    store.commit("setMessage", { text: "导出成功", type: "success" });
  } catch (error) {
    store.commit("setMessage", { text: error?.response?.data?.message || "导出失败", type: "error" });
  }
}

async function loadMyDonations() {
  loadingMyDonations.value = true;
  try {
    await store.dispatch("fetchMyActivityDonations", activityId.value);
  } finally {
    loadingMyDonations.value = false;
  }
}

async function submitDonation() {
  const { valid } = await formRef.value.validate();
  if (!valid) return;
  submitting.value = true;
  try {
    await store.dispatch("submitActivityDonation", {
      activityId: activityId.value,
      donationItemName: donationForm.donationItemName.trim(),
      donationDescription: donationForm.donationDescription.trim(),
      contactInfo: donationForm.contactInfo.trim()
    });
    if (formRef.value?.reset) {
      formRef.value.reset();
    } else {
      donationForm.donationItemName = "";
      donationForm.donationDescription = "";
      donationForm.contactInfo = "";
      formRef.value?.resetValidation?.();
    }
    await loadMyDonations();
  } finally {
    submitting.value = false;
  }
}

async function updateStatus(record, status) {
  await store.dispatch("updateActivityDonationStatus", {
    activityId: activityId.value,
    donationId: record.donationId,
    status
  });
}

async function removeDonation(record) {
  const teacherAction = isActivityTeacher.value;
  const studentAction = isStudent.value && record.donationStatus === "SUBMITTED";
  if (!teacherAction && !studentAction) {
    store.commit("setMessage", { text: "当前状态不可删除该捐赠记录", type: "error" });
    return;
  }

  const confirmText = teacherAction ? "确认删除这条捐赠记录吗？" : "确认撤回该捐赠记录吗？";
  if (!window.confirm(confirmText)) {
    return;
  }

  await store.dispatch("deleteActivityDonation", {
    activityId: activityId.value,
    donationId: record.donationId
  });

  if (isActivityTeacher.value) {
    await loadDonations();
  }
  if (isStudent.value) {
    await loadMyDonations();
  }
  await store.dispatch("fetchActivityDetail", activityId.value);
}

function donationStatusColor(status) {
  if (status === "ACCEPTED") return "success";
  if (status === "REJECTED") return "error";
  return "warning";
}

function formatDonationStatus(status) {
  const map = {
    SUBMITTED: "待处理",
    ACCEPTED: "已通过",
    REJECTED: "已拒绝"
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

function goBack() {
  router.push("/");
}
</script>

<style scoped>
.activity-page {
  max-width: 1280px;
}

.meta-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
</style>
