<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <div class="brand-block">
        <h2>校园互捐管理台</h2>
      </div>

      <v-btn
        v-for="entry in menuEntries"
        :key="entry.key"
        :prepend-icon="entry.icon"
        :variant="currentMenu === entry.key ? 'flat' : 'text'"
        :color="currentMenu === entry.key ? 'secondary' : 'default'"
        class="menu-btn"
        @click="currentMenu = entry.key"
      >
        {{ entry.label }}
      </v-btn>

      <v-divider class="my-3" />

      <v-btn variant="text" prepend-icon="mdi-home-outline" @click="goDashboard">返回前台</v-btn>
      <v-btn variant="text" prepend-icon="mdi-logout" @click="logout">退出登录</v-btn>
    </aside>

    <main class="admin-main">
      <header class="main-header">
        <div>
          <h1><v-icon icon="mdi-shield-crown-outline" class="mr-1" />管理员后台</h1>
          <p>当前账号：{{ user?.fullName }}（{{ user?.role }}）</p>
        </div>
        <v-btn color="primary" prepend-icon="mdi-refresh" :loading="globalLoading" @click="refreshCurrent">
          刷新数据
        </v-btn>
      </header>

      <v-alert
        v-if="!isAdmin"
        type="error"
        variant="tonal"
        text="仅管理员可访问后台管理页面。"
        class="mb-4"
      />

      <template v-if="isAdmin">
        <section v-if="currentMenu === 'overview'" class="panel">
          <v-row>
            <v-col cols="12" md="4">
              <v-sheet class="metric-card" rounded="lg">
                <div class="metric-title">用户总数（当前页）</div>
                <div class="metric-value">{{ userPage.totalElements }}</div>
              </v-sheet>
            </v-col>
            <v-col cols="12" md="4">
              <v-sheet class="metric-card" rounded="lg">
                <div class="metric-title">待审物品（当前页）</div>
                <div class="metric-value">{{ itemPage.totalElements }}</div>
              </v-sheet>
            </v-col>
            <v-col cols="12" md="4">
              <v-sheet class="metric-card" rounded="lg">
                <div class="metric-title">未处理举报（当前页）</div>
                <div class="metric-value">{{ reportPage.totalElements }}</div>
              </v-sheet>
            </v-col>
          </v-row>
        </section>

        <section v-else-if="currentMenu === 'users'" class="panel">
          <div class="section-head">
            <h3>用户管理</h3>
            <div class="section-actions">
              <v-text-field
                v-model="userKeyword"
                label="搜索用户"
                density="comfortable"
                variant="outlined"
                hide-details
                clearable
                class="search-input"
                @keydown.enter="fetchUsers(0)"
              />
              <v-btn color="primary" :loading="usersLoading" @click="fetchUsers(0)">查询</v-btn>
              <v-btn color="success" prepend-icon="mdi-microsoft-excel" @click="exportData('users')">导出</v-btn>
            </div>
          </div>

          <v-card rounded="lg" elevation="1">
            <v-table density="comfortable">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>姓名</th>
                  <th>账号信息</th>
                  <th>角色</th>
                  <th>认证状态</th>
                  <th>信誉分</th>
                  <th>状态</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="target in users" :key="target.userId">
                  <td>{{ target.userId }}</td>
                  <td>{{ target.fullName }}</td>
                  <td>{{ target.studentNo || target.phoneNumber || '-' }}</td>
                  <td>{{ target.role }}</td>
                  <td>
                    <v-chip :color="verificationStatusColor(target.verificationStatus)" size="small" variant="tonal">
                      {{ formatVerificationStatus(target.verificationStatus) }}
                    </v-chip>
                  </td>
                  <td>{{ target.reputationScore ?? 100 }}</td>
                  <td>
                    <v-chip :color="target.enabled ? 'success' : 'warning'" size="small" variant="tonal">
                      {{ target.enabled ? '启用' : '禁用' }}
                    </v-chip>
                  </td>
                  <td>
                    <v-btn size="small" variant="text" color="secondary" @click="openUserEditDialog(target)">编辑</v-btn>
                    <v-btn
                      size="small"
                      variant="text"
                      color="success"
                      :disabled="target.role === 'ADMIN' || target.verificationStatus === 'APPROVED'"
                      @click="reviewUserVerification(target, true)"
                    >
                      通过认证
                    </v-btn>
                    <v-btn
                      size="small"
                      variant="text"
                      color="warning"
                      :disabled="target.role === 'ADMIN' || target.verificationStatus === 'REJECTED'"
                      @click="reviewUserVerification(target, false)"
                    >
                      驳回认证
                    </v-btn>
                    <v-btn
                      size="small"
                      variant="text"
                      color="primary"
                      @click="toggleUser(target)"
                    >
                      {{ target.enabled ? '禁用' : '启用' }}
                    </v-btn>
                    <v-btn size="small" variant="text" color="error" @click="removeUser(target)">删除</v-btn>
                  </td>
                </tr>
              </tbody>
            </v-table>
          </v-card>

          <div class="pager-wrap">
            <div class="pager-label">当前第 {{ userPage.page + 1 }} / {{ Math.max(1, userPage.totalPages) }} 页</div>
            <v-pagination
              :model-value="userPage.page + 1"
              :length="Math.max(1, userPage.totalPages)"
              @update:model-value="fetchUsers($event - 1)"
            />
          </div>
        </section>

        <section v-else-if="currentMenu === 'items'" class="panel">
          <div class="section-head">
            <h3>物品管理</h3>
            <div class="section-actions">
              <v-text-field
                v-model="itemKeyword"
                label="搜索物品/发布者"
                density="comfortable"
                variant="outlined"
                hide-details
                clearable
                class="search-input"
                @keydown.enter="fetchItems(0)"
              />
              <v-select
                v-model="itemApprovalStatus"
                :items="approvalOptions"
                item-title="label"
                item-value="value"
                label="审核状态"
                density="comfortable"
                variant="outlined"
                hide-details
                class="status-select"
              />
              <v-select
                v-model="itemStatusFilter"
                :items="itemStatusOptions"
                item-title="label"
                item-value="value"
                label="物品状态"
                density="comfortable"
                variant="outlined"
                hide-details
                class="status-select"
              />
              <v-btn color="primary" :loading="itemsLoading" @click="fetchItems(0)">查询</v-btn>
              <v-btn color="success" prepend-icon="mdi-check-all" @click="bulkApproveItems">一键全部通过</v-btn>
              <v-btn color="success" prepend-icon="mdi-microsoft-excel" @click="exportData('items')">导出</v-btn>
              <v-btn color="secondary" prepend-icon="mdi-plus" @click="openItemCreateDialog">新增物品</v-btn>
            </div>
          </div>

          <v-card rounded="lg" elevation="1">
            <v-table density="comfortable">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>物品</th>
                  <th>发布者</th>
                  <th>审核状态</th>
                  <th>物品状态</th>
                  <th>发布时间</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="target in items" :key="target.itemId">
                  <td>{{ target.itemId }}</td>
                  <td class="d-flex align-center ga-2">
                    <v-avatar v-if="target.imageUrl" size="36" rounded="sm" class="flex-shrink-0">
                      <v-img :src="resolvedImage(target.imageUrl)" cover />
                    </v-avatar>
                    <v-avatar v-else size="36" rounded="sm" color="grey-lighten-3" class="flex-shrink-0">
                      <v-icon icon="mdi-image-off-outline" size="18" color="grey" />
                    </v-avatar>
                    {{ target.itemName }}
                  </td>
                  <td>{{ target.donorName }}</td>
                  <td>{{ formatApprovalStatus(target.approvalStatus) }}</td>
                  <td>{{ formatItemStatus(target.itemStatus) }}</td>
                  <td>{{ target.createdAt ? target.createdAt.slice(0, 10) : '-' }}</td>
                  <td>
                    <v-btn
                      size="small"
                      variant="text"
                      color="secondary"
                      @click="openItemEditDialog(target)"
                    >
                      编辑
                    </v-btn>
                    <v-btn
                      size="small"
                      variant="text"
                      color="success"
                      :disabled="target.approvalStatus !== 'PENDING_APPROVAL'"
                      @click="reviewItem(target.itemId, 'approve')"
                    >
                      通过
                    </v-btn>
                    <v-btn
                      size="small"
                      variant="text"
                      color="error"
                      :disabled="target.approvalStatus !== 'PENDING_APPROVAL'"
                      @click="reviewItem(target.itemId, 'reject')"
                    >
                      驳回
                    </v-btn>
                    <v-btn
                      size="small"
                      variant="text"
                      color="warning"
                      :disabled="target.itemStatus !== 'AVAILABLE'"
                      @click="forceOffShelf(target)"
                    >
                      下架
                    </v-btn>
                    <v-btn
                      size="small"
                      variant="text"
                      color="secondary"
                      :disabled="!(target.itemStatus === 'OFF_SHELF' && target.approvalStatus === 'APPROVED')"
                      @click="restoreItem(target)"
                    >
                      恢复
                    </v-btn>
                    <v-btn
                      size="small"
                      variant="text"
                      color="error"
                      @click="removeItem(target)"
                    >
                      删除
                    </v-btn>
                  </td>
                </tr>
              </tbody>
            </v-table>
          </v-card>

          <div class="pager-wrap">
            <div class="pager-label">当前第 {{ itemPage.page + 1 }} / {{ Math.max(1, itemPage.totalPages) }} 页</div>
            <v-pagination
              :model-value="itemPage.page + 1"
              :length="Math.max(1, itemPage.totalPages)"
              @update:model-value="fetchItems($event - 1)"
            />
          </div>
        </section>

        <section v-else-if="currentMenu === 'activities'" class="panel">
          <div class="section-head">
            <h3>活动管理</h3>
            <div class="section-actions">
              <v-text-field
                v-model="activityKeyword"
                label="搜索活动"
                density="comfortable"
                variant="outlined"
                hide-details
                clearable
                class="search-input"
                @keydown.enter="fetchActivities(0)"
              />
              <v-btn color="primary" :loading="activitiesLoading" @click="fetchActivities(0)">查询</v-btn>
              <v-btn color="secondary" prepend-icon="mdi-plus" @click="activityDialog = true">新建活动</v-btn>
            </div>
          </div>

          <v-card rounded="lg" elevation="1">
            <v-table density="comfortable">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>标题</th>
                  <th>老师</th>
                  <th>日期</th>
                  <th>登记数</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="target in activities" :key="target.activityId">
                  <td>{{ target.activityId }}</td>
                  <td>{{ target.title }}</td>
                  <td>{{ target.teacherName }}</td>
                  <td>{{ dateRangeLabel(target) }}</td>
                  <td>{{ target.donationCount || 0 }}</td>
                  <td>
                    <v-btn size="small" variant="text" color="secondary" @click="openActivityEditDialog(target)">
                      编辑
                    </v-btn>
                    <v-btn size="small" variant="text" color="error" @click="removeActivity(target.activityId)">
                      删除
                    </v-btn>
                  </td>
                </tr>
              </tbody>
            </v-table>
          </v-card>

          <div class="pager-wrap">
            <div class="pager-label">当前第 {{ activityPage.page + 1 }} / {{ Math.max(1, activityPage.totalPages) }} 页</div>
            <v-pagination
              :model-value="activityPage.page + 1"
              :length="Math.max(1, activityPage.totalPages)"
              @update:model-value="fetchActivities($event - 1)"
            />
          </div>
        </section>

        <section v-else-if="currentMenu === 'categories'" class="panel">
          <div class="section-head">
            <h3>分类管理</h3>
            <div class="section-actions">
              <v-text-field
                v-model="categoryForm.categoryName"
                label="分类名称"
                density="comfortable"
                variant="outlined"
                hide-details
                class="search-input"
                @keydown.enter="submitCategory"
              />
              <v-btn color="secondary" :loading="categoriesLoading" @click="submitCategory">
                {{ editingCategoryId ? '保存' : '新增' }}
              </v-btn>
              <v-btn v-if="editingCategoryId" variant="text" @click="resetCategoryForm">取消</v-btn>
            </div>
          </div>

          <v-card rounded="lg" elevation="1">
            <v-table density="comfortable">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>分类名称</th>
                  <th>关联物品数</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="target in categories" :key="target.categoryId">
                  <td>{{ target.categoryId }}</td>
                  <td>{{ target.categoryName }}</td>
                  <td>{{ target.itemCount || 0 }}</td>
                  <td>
                    <v-btn size="small" variant="text" color="secondary" @click="startEditCategory(target)">编辑</v-btn>
                    <v-btn size="small" variant="text" color="error" @click="removeCategory(target)">删除</v-btn>
                  </td>
                </tr>
              </tbody>
            </v-table>
          </v-card>
        </section>

        <section v-else class="panel">
          <div class="section-head">
            <h3>举报处理</h3>
            <div class="section-actions">
              <v-select
                v-model="reportStatus"
                :items="reportOptions"
                item-title="label"
                item-value="value"
                label="举报状态"
                density="comfortable"
                variant="outlined"
                hide-details
                class="status-select"
                @update:model-value="fetchReports(0)"
              />
              <v-btn color="primary" :loading="reportsLoading" @click="fetchReports(0)">查询</v-btn>
              <v-btn color="success" prepend-icon="mdi-microsoft-excel" @click="exportData('reports')">导出</v-btn>
            </div>
          </div>

          <v-card rounded="lg" elevation="1">
            <v-table density="comfortable">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>举报人</th>
                  <th>被举报对象</th>
                  <th>原因</th>
                  <th>状态</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="target in reports" :key="target.reportId">
                  <td>{{ target.reportId }}</td>
                  <td>{{ target.reporterName }}</td>
                  <td>{{ target.reportedUserName || target.reportedItemName || '-' }}</td>
                  <td>{{ target.reportReason }}</td>
                  <td>{{ target.reportStatus }}</td>
                  <td>
                    <v-btn
                      size="small"
                      variant="text"
                      color="secondary"
                      :disabled="target.reportStatus === 'RESOLVED'"
                      @click="openResolveDialog(target)"
                    >
                      标记已处理
                    </v-btn>
                    <v-btn
                      size="small"
                      variant="text"
                      color="error"
                      @click="removeReport(target)"
                    >
                      删除
                    </v-btn>
                  </td>
                </tr>
              </tbody>
            </v-table>
          </v-card>

          <div class="pager-wrap">
            <div class="pager-label">当前第 {{ reportPage.page + 1 }} / {{ Math.max(1, reportPage.totalPages) }} 页</div>
            <v-pagination
              :model-value="reportPage.page + 1"
              :length="Math.max(1, reportPage.totalPages)"
              @update:model-value="fetchReports($event - 1)"
            />
          </div>
        </section>
      </template>
    </main>

    <v-dialog v-model="activityDialog" max-width="640">
      <v-card rounded="lg">
        <v-card-title>{{ activityEditingId ? '编辑活动' : '新建活动' }}</v-card-title>
        <v-card-text>
          <v-text-field v-model="activityForm.title" label="活动标题" variant="outlined" />
          <v-textarea v-model="activityForm.activityDescription" label="活动说明" variant="outlined" />
          <v-row dense>
            <v-col cols="12" md="6">
              <v-text-field v-model="activityForm.startDate" type="date" label="开始日期" variant="outlined" />
            </v-col>
            <v-col cols="12" md="6">
              <v-text-field v-model="activityForm.endDate" type="date" label="结束日期" variant="outlined" />
            </v-col>
          </v-row>
          <v-text-field
            v-model="activityForm.teacherId"
            label="教师用户ID"
            variant="outlined"
            hint="请输入老师账号的用户ID"
            persistent-hint
          />
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="activityDialog = false">取消</v-btn>
          <v-btn color="secondary" :loading="submittingActivity" @click="createActivityByAdmin">
            {{ activityEditingId ? '保存' : '创建' }}
          </v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <v-dialog v-model="userEditDialog" max-width="560">
      <v-card rounded="lg">
        <v-card-title>编辑用户</v-card-title>
        <v-card-text>
          <v-text-field v-model="userEditForm.fullName" label="姓名" variant="outlined" />
          <v-select
            v-model="userEditForm.role"
            :items="roleOptions"
            item-title="label"
            item-value="value"
            label="角色"
            variant="outlined"
          />
          <v-select
            v-model="userEditForm.enabled"
            :items="enabledOptions"
            item-title="label"
            item-value="value"
            label="账号状态"
            variant="outlined"
          />
          <v-text-field
            v-model.number="userEditForm.reputationScore"
            type="number"
            label="信誉分"
            min="0"
            max="100"
            variant="outlined"
          />
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="userEditDialog = false">取消</v-btn>
          <v-btn color="secondary" :loading="userEditLoading" @click="submitUserUpdate">保存</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <v-dialog v-model="itemEditDialog" max-width="680">
      <v-card rounded="lg">
        <v-card-title>编辑物品</v-card-title>
        <v-card-text>
          <v-text-field v-model="itemEditForm.itemName" label="物品名称" variant="outlined" />
          <v-select
            v-model="itemEditForm.category"
            :items="categories.map((c) => c.categoryName)"
            label="分类"
            variant="outlined"
          />
          <v-text-field v-model="itemEditForm.pickupLocation" label="取件地点" variant="outlined" />
          <v-textarea v-model="itemEditForm.itemDescription" label="物品描述" variant="outlined" rows="3" />
          <v-file-input
            label="物品图片（可选，上传后将替换原图）"
            accept="image/*"
            variant="outlined"
            show-size
            @update:model-value="onAdminItemImageChange"
          />
          <v-row dense>
            <v-col cols="12" md="6">
              <v-select
                v-model="itemEditForm.itemStatus"
                :items="itemStatusApiOptions"
                item-title="label"
                item-value="value"
                label="物品状态"
                variant="outlined"
              />
            </v-col>
            <v-col cols="12" md="6">
              <v-select
                v-model="itemEditForm.approvalStatus"
                :items="approvalApiOptions"
                item-title="label"
                item-value="value"
                label="审核状态"
                variant="outlined"
              />
            </v-col>
          </v-row>
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="itemEditDialog = false">取消</v-btn>
          <v-btn color="secondary" :loading="itemEditLoading" @click="submitItemUpdate">保存</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <v-dialog v-model="itemCreateDialog" max-width="680">
      <v-card rounded="lg">
        <v-card-title>新增物品</v-card-title>
        <v-card-text>
          <v-text-field
            v-model="itemCreateForm.donorUserId"
            type="number"
            label="发布者用户ID（可选）"
            hint="留空则默认使用当前管理员账号发布"
            persistent-hint
            variant="outlined"
          />
          <v-text-field v-model="itemCreateForm.itemName" label="物品名称" variant="outlined" />
          <v-select
            v-model="itemCreateForm.category"
            :items="categories.map((c) => c.categoryName)"
            label="分类"
            variant="outlined"
          />
          <v-text-field v-model="itemCreateForm.pickupLocation" label="取件地点" variant="outlined" />
          <v-textarea v-model="itemCreateForm.itemDescription" label="物品描述" variant="outlined" rows="3" />
          <v-file-input
            label="物品图片（可选）"
            accept="image/*"
            variant="outlined"
            show-size
            @update:model-value="onAdminCreateItemImageChange"
          />
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="itemCreateDialog = false">取消</v-btn>
          <v-btn color="secondary" :loading="itemCreateLoading" @click="submitItemCreate">创建</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <v-dialog v-model="reportResolveDialog" max-width="560">
      <v-card rounded="lg">
        <v-card-title>处理举报</v-card-title>
        <v-card-text>
          <v-alert type="info" variant="tonal" class="mb-3">
            举报ID：{{ resolvingReport?.reportId }}
          </v-alert>
          <v-text-field
            v-model.number="resolveForm.deductPoints"
            type="number"
            label="扣除信誉分"
            hint="0-100，填 0 表示不扣分"
            persistent-hint
            min="0"
            max="100"
            variant="outlined"
          />
          <v-textarea
            v-model="resolveForm.resolutionNote"
            label="处理说明"
            rows="3"
            counter="500"
            :maxlength="500"
            variant="outlined"
          />
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="reportResolveDialog = false">取消</v-btn>
          <v-btn color="secondary" :loading="resolvingReportLoading" @click="submitResolveReport">确认处理</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { useStore } from "vuex";
import { useRouter } from "vue-router";
import client, { apiBaseURL } from "../api/client";

const store = useStore();
const router = useRouter();

const currentMenu = ref("overview");
const globalLoading = ref(false);

const usersLoading = ref(false);
const itemsLoading = ref(false);
const reportsLoading = ref(false);
const activitiesLoading = ref(false);
const categoriesLoading = ref(false);

const userKeyword = ref("");
const itemKeyword = ref("");
const itemApprovalStatus = ref("ALL");
const itemStatusFilter = ref("ALL");
const reportStatus = ref("ALL");
const activityKeyword = ref("");

const users = ref([]);
const items = ref([]);
const reports = ref([]);
const activities = ref([]);
const categories = ref([]);

const userPage = ref({ page: 0, totalPages: 1, totalElements: 0 });
const itemPage = ref({ page: 0, totalPages: 1, totalElements: 0 });
const reportPage = ref({ page: 0, totalPages: 1, totalElements: 0 });
const activityPage = ref({ page: 0, totalPages: 1, totalElements: 0 });
const activityDialog = ref(false);
const submittingActivity = ref(false);
const activityEditingId = ref(null);
const reportResolveDialog = ref(false);
const resolvingReportLoading = ref(false);
const resolvingReport = ref(null);
const editingCategoryId = ref(null);
const userEditDialog = ref(false);
const userEditLoading = ref(false);
const editingUserId = ref(null);
const itemEditDialog = ref(false);
const itemEditLoading = ref(false);
const editingItemId = ref(null);
const itemCreateDialog = ref(false);
const itemCreateLoading = ref(false);
const activityForm = ref({
  title: "",
  activityDescription: "",
  startDate: "",
  endDate: "",
  teacherId: ""
});
const categoryForm = ref({
  categoryName: ""
});
const userEditForm = ref({
  fullName: "",
  role: "STUDENT",
  enabled: true,
  reputationScore: 100
});
const itemEditForm = ref({
  itemName: "",
  category: "",
  itemDescription: "",
  pickupLocation: "",
  itemStatus: "AVAILABLE",
  approvalStatus: "PENDING_APPROVAL",
  imageFile: null
});
const itemCreateForm = ref({
  donorUserId: "",
  itemName: "",
  category: "",
  itemDescription: "",
  pickupLocation: "",
  imageFile: null
});
const resolveForm = ref({
  deductPoints: 0,
  resolutionNote: ""
});

const user = computed(() => store.state.user);
const isAdmin = computed(() => user.value?.role === "ADMIN");

const menuEntries = [
  { key: "overview", label: "总览", icon: "mdi-view-dashboard-outline" },
  { key: "users", label: "用户管理", icon: "mdi-account-group-outline" },
  { key: "categories", label: "分类管理", icon: "mdi-shape-outline" },
  { key: "activities", label: "活动管理", icon: "mdi-bullhorn-outline" },
  { key: "items", label: "物品管理", icon: "mdi-package-variant-closed-check" },
  { key: "reports", label: "举报处理", icon: "mdi-alert-decagram-outline" }
];

const roleOptions = [
  { label: "学生", value: "STUDENT" },
  { label: "老师", value: "TEACHER" },
  { label: "管理员", value: "ADMIN" }
];

const enabledOptions = [
  { label: "启用", value: true },
  { label: "禁用", value: false }
];

const itemStatusApiOptions = [
  { label: "可领取", value: "AVAILABLE" },
  { label: "已预留", value: "RESERVED" },
  { label: "已捐出", value: "DONATED" },
  { label: "已下架", value: "OFF_SHELF" }
];
const approvalApiOptions = [
  { label: "待审核", value: "PENDING_APPROVAL" },
  { label: "已通过", value: "APPROVED" },
  { label: "已驳回", value: "REJECTED" }
];

const approvalOptions = [
  { label: "全部审核状态", value: "ALL" },
  { label: "待审核", value: "PENDING_APPROVAL" },
  { label: "已通过", value: "APPROVED" },
  { label: "已驳回", value: "REJECTED" }
];

const itemStatusOptions = [
  { label: "全部物品状态", value: "ALL" },
  { label: "可领取", value: "AVAILABLE" },
  { label: "已被领取", value: "CLAIMED" },
  { label: "已下架", value: "OFF_SHELF" }
];

const reportOptions = [
  { label: "全部状态", value: "ALL" },
  { label: "未处理", value: "UNRESOLVED" },
  { label: "已处理", value: "RESOLVED" }
];

onMounted(async () => {
  if (!isAdmin.value) return;
  await refreshAll();
});

function authConfig() {
  return {
    headers: {
      Authorization: `Bearer ${user.value?.accessToken || ""}`
    }
  };
}

function toast(text, type = "success") {
  store.commit("setMessage", { text, type });
}

async function refreshAll() {
  globalLoading.value = true;
  try {
    await Promise.all([fetchUsers(0), fetchCategories(), fetchActivities(0), fetchItems(0), fetchReports(0)]);
  } finally {
    globalLoading.value = false;
  }
}

async function refreshCurrent() {
  if (currentMenu.value === "users") {
    await fetchUsers(userPage.value.page);
  } else if (currentMenu.value === "categories") {
    await fetchCategories();
  } else if (currentMenu.value === "activities") {
    await fetchActivities(activityPage.value.page);
  } else if (currentMenu.value === "items") {
    await fetchItems(itemPage.value.page);
  } else if (currentMenu.value === "reports") {
    await fetchReports(reportPage.value.page);
  } else {
    await refreshAll();
  }
}

async function fetchUsers(page = 0) {
  usersLoading.value = true;
  try {
    const { data } = await client.get("/admin/users", {
      ...authConfig(),
      params: {
        keyword: userKeyword.value || null,
        page,
        size: 8
      }
    });
    users.value = data.content || [];
    userPage.value = {
      page: Number(data.page || 0),
      totalPages: Math.max(1, Number(data.totalPages || 1)),
      totalElements: Number(data.totalElements || 0)
    };
  } catch (error) {
    toast(error?.response?.data?.message || "用户数据加载失败", "error");
  } finally {
    usersLoading.value = false;
  }
}

async function toggleUser(target) {
  try {
    const action = target.enabled ? "disable" : "enable";
    await client.put(`/admin/users/${target.userId}/${action}`, null, authConfig());
    toast("用户状态已更新");
    await fetchUsers(userPage.value.page);
  } catch (error) {
    toast(error?.response?.data?.message || "状态更新失败", "error");
  }
}

async function reviewUserVerification(target, approved) {
  try {
    let rejectReason = null;
    if (!approved) {
      rejectReason = window.prompt("请输入驳回原因（必填）", "身份信息不完整");
      if (rejectReason === null) {
        return;
      }
      if (!String(rejectReason).trim()) {
        toast("驳回原因不能为空", "error");
        return;
      }
    }

    await client.put(
      `/admin/users/${target.userId}/verification`,
      {
        approved,
        rejectReason: rejectReason ? String(rejectReason).trim() : null
      },
      authConfig()
    );
    toast(approved ? "已通过身份认证" : "已驳回身份认证");
    await fetchUsers(userPage.value.page);
  } catch (error) {
    toast(error?.response?.data?.message || "认证审核失败", "error");
  }
}

async function removeUser(target) {
  try {
    await client.delete(`/admin/users/${target.userId}`, authConfig());
    toast("用户已删除");
    await fetchUsers(userPage.value.page);
  } catch (error) {
    toast(error?.response?.data?.message || "删除用户失败", "error");
  }
}

async function fetchItems(page = 0) {
  itemsLoading.value = true;
  try {
    const { data } = await client.get("/admin/items", {
      ...authConfig(),
      params: {
        keyword: itemKeyword.value || null,
        approvalStatus: itemApprovalStatus.value === "ALL" ? null : itemApprovalStatus.value,
        itemStatus: itemStatusFilter.value === "ALL" ? null : itemStatusFilter.value,
        page,
        size: 8
      }
    });
    items.value = data.content || [];
    itemPage.value = {
      page: Number(data.page || 0),
      totalPages: Math.max(1, Number(data.totalPages || 1)),
      totalElements: Number(data.totalElements || 0)
    };
  } catch (error) {
    toast(error?.response?.data?.message || "物品审核数据加载失败", "error");
  } finally {
    itemsLoading.value = false;
  }
}

async function fetchActivities(page = 0) {
  activitiesLoading.value = true;
  try {
    const { data } = await client.get("/admin/activities", {
      ...authConfig(),
      params: {
        keyword: activityKeyword.value || null,
        page,
        size: 8
      }
    });
    activities.value = data.content || [];
    activityPage.value = {
      page: Number(data.page || 0),
      totalPages: Math.max(1, Number(data.totalPages || 1)),
      totalElements: Number(data.totalElements || 0)
    };
  } catch (error) {
    toast(error?.response?.data?.message || "活动数据加载失败", "error");
  } finally {
    activitiesLoading.value = false;
  }
}

async function createActivityByAdmin() {
  submittingActivity.value = true;
  try {
    const payload = {
      title: activityForm.value.title,
      activityDescription: activityForm.value.activityDescription,
      startDate: activityForm.value.startDate,
      endDate: activityForm.value.endDate,
      teacherId: Number(activityForm.value.teacherId),
      itemIds: []
    };
    if (activityEditingId.value) {
      await client.put(`/admin/activities/${activityEditingId.value}`, payload, authConfig());
      toast("活动更新成功");
    } else {
      await client.post("/admin/activities", payload, authConfig());
      toast("活动创建成功");
    }
    activityDialog.value = false;
    activityEditingId.value = null;
    activityForm.value = {
      title: "",
      activityDescription: "",
      startDate: "",
      endDate: "",
      teacherId: ""
    };
    await fetchActivities(0);
  } catch (error) {
    toast(error?.response?.data?.message || "活动创建失败", "error");
  } finally {
    submittingActivity.value = false;
  }
}

function openActivityEditDialog(target) {
  activityEditingId.value = target.activityId;
  activityForm.value = {
    title: target.title || "",
    activityDescription: target.activityDescription || "",
    startDate: target.startDate || "",
    endDate: target.endDate || "",
    teacherId: target.teacherId || ""
  };
  activityDialog.value = true;
}

async function fetchCategories() {
  categoriesLoading.value = true;
  try {
    const { data } = await client.get("/admin/item-categories", authConfig());
    categories.value = data || [];
  } catch (error) {
    toast(error?.response?.data?.message || "分类加载失败", "error");
  } finally {
    categoriesLoading.value = false;
  }
}

function startEditCategory(target) {
  editingCategoryId.value = target.categoryId;
  categoryForm.value.categoryName = target.categoryName;
}

function resetCategoryForm() {
  editingCategoryId.value = null;
  categoryForm.value.categoryName = "";
}

async function submitCategory() {
  const name = (categoryForm.value.categoryName || "").trim();
  if (!name) {
    toast("分类名称不能为空", "error");
    return;
  }
  categoriesLoading.value = true;
  try {
    if (editingCategoryId.value) {
      await client.put(`/admin/item-categories/${editingCategoryId.value}`, { categoryName: name }, authConfig());
      toast("分类更新成功");
    } else {
      await client.post("/admin/item-categories", { categoryName: name }, authConfig());
      toast("分类新增成功");
    }
    resetCategoryForm();
    await fetchCategories();
    await fetchItems(itemPage.value.page);
  } catch (error) {
    toast(error?.response?.data?.message || "分类操作失败", "error");
  } finally {
    categoriesLoading.value = false;
  }
}

async function removeCategory(target) {
  if (!window.confirm(`确认删除分类【${target.categoryName}】吗？`)) {
    return;
  }
  try {
    await client.delete(`/admin/item-categories/${target.categoryId}`, authConfig());
    toast("分类已删除");
    await fetchCategories();
  } catch (error) {
    toast(error?.response?.data?.message || "分类删除失败", "error");
  }
}

function openUserEditDialog(target) {
  editingUserId.value = target.userId;
  userEditForm.value = {
    fullName: target.fullName || "",
    role: target.role || "STUDENT",
    enabled: !!target.enabled,
    reputationScore: Number(target.reputationScore ?? 100)
  };
  userEditDialog.value = true;
}

async function submitUserUpdate() {
  if (!editingUserId.value) return;
  const payload = {
    fullName: (userEditForm.value.fullName || "").trim(),
    role: userEditForm.value.role,
    enabled: !!userEditForm.value.enabled,
    reputationScore: Number(userEditForm.value.reputationScore)
  };
  if (!payload.fullName) {
    toast("姓名不能为空", "error");
    return;
  }
  if (!Number.isFinite(payload.reputationScore) || payload.reputationScore < 0 || payload.reputationScore > 100) {
    toast("信誉分必须在0-100之间", "error");
    return;
  }
  userEditLoading.value = true;
  try {
    await client.put(`/admin/users/${editingUserId.value}`, payload, authConfig());
    toast("用户更新成功");
    userEditDialog.value = false;
    await fetchUsers(userPage.value.page);
  } catch (error) {
    toast(error?.response?.data?.message || "用户更新失败", "error");
  } finally {
    userEditLoading.value = false;
  }
}

function openItemEditDialog(target) {
  editingItemId.value = target.itemId;
  itemEditForm.value = {
    itemName: target.itemName || "",
    category: target.category || "",
    itemDescription: target.itemDescription || "",
    pickupLocation: target.pickupLocation || "",
    itemStatus: target.itemStatus || "AVAILABLE",
    approvalStatus: target.approvalStatus || "PENDING_APPROVAL",
    imageFile: null
  };
  itemEditDialog.value = true;
}

function openItemCreateDialog() {
  itemCreateForm.value = {
    donorUserId: "",
    itemName: "",
    category: categories.value[0]?.categoryName || "",
    itemDescription: "",
    pickupLocation: "",
    imageFile: null
  };
  itemCreateDialog.value = true;
}

function onAdminItemImageChange(fileOrFiles) {
  if (Array.isArray(fileOrFiles)) {
    itemEditForm.value.imageFile = fileOrFiles[0] || null;
    return;
  }
  itemEditForm.value.imageFile = fileOrFiles || null;
}

function onAdminCreateItemImageChange(fileOrFiles) {
  if (Array.isArray(fileOrFiles)) {
    itemCreateForm.value.imageFile = fileOrFiles[0] || null;
    return;
  }
  itemCreateForm.value.imageFile = fileOrFiles || null;
}

async function submitItemCreate() {
  const payload = {
    itemName: (itemCreateForm.value.itemName || "").trim(),
    category: (itemCreateForm.value.category || "").trim(),
    itemDescription: (itemCreateForm.value.itemDescription || "").trim(),
    pickupLocation: (itemCreateForm.value.pickupLocation || "").trim()
  };
  if (!payload.itemName || !payload.category || !payload.itemDescription || !payload.pickupLocation) {
    toast("请完整填写物品信息", "error");
    return;
  }

  const donorText = String(itemCreateForm.value.donorUserId || "").trim();
  const donorUserId = donorText ? Number(donorText) : null;
  if (donorText && (!Number.isInteger(donorUserId) || donorUserId <= 0)) {
    toast("发布者用户ID必须是正整数", "error");
    return;
  }

  itemCreateLoading.value = true;
  try {
    const formData = new FormData();
    formData.append("item", new Blob([JSON.stringify(payload)], { type: "application/json" }));
    if (itemCreateForm.value.imageFile) {
      formData.append("imageFile", itemCreateForm.value.imageFile);
    }

    const endpoint = donorUserId ? `/admin/items?donorUserId=${donorUserId}` : "/admin/items";
    await client.post(endpoint, formData, {
      headers: { "Content-Type": "multipart/form-data", ...authConfig().headers }
    });

    toast("物品创建成功");
    itemCreateDialog.value = false;
    await fetchItems(0);
  } catch (error) {
    toast(error?.response?.data?.message || "创建物品失败", "error");
  } finally {
    itemCreateLoading.value = false;
  }
}

async function submitItemUpdate() {
  if (!editingItemId.value) return;
  const payload = {
    itemName: (itemEditForm.value.itemName || "").trim(),
    category: (itemEditForm.value.category || "").trim(),
    itemDescription: (itemEditForm.value.itemDescription || "").trim(),
    pickupLocation: (itemEditForm.value.pickupLocation || "").trim(),
    itemStatus: itemEditForm.value.itemStatus,
    approvalStatus: itemEditForm.value.approvalStatus
  };
  if (!payload.itemName || !payload.category || !payload.itemDescription || !payload.pickupLocation) {
    toast("请完整填写物品信息", "error");
    return;
  }
  itemEditLoading.value = true;
  try {
    await client.put(`/admin/items/${editingItemId.value}`, payload, authConfig());
    if (itemEditForm.value.imageFile) {
      const formData = new FormData();
      formData.append("imageFile", itemEditForm.value.imageFile);
      await client.put(`/admin/items/${editingItemId.value}/image`, formData, {
        headers: { "Content-Type": "multipart/form-data", ...authConfig().headers }
      });
    }
    toast("物品更新成功");
    itemEditDialog.value = false;
    await fetchItems(itemPage.value.page);
  } catch (error) {
    toast(error?.response?.data?.message || "物品更新失败", "error");
  } finally {
    itemEditLoading.value = false;
  }
}

async function removeActivity(activityId) {
  try {
    await client.delete(`/admin/activities/${activityId}`, authConfig());
    toast("活动已删除");
    await fetchActivities(activityPage.value.page);
  } catch (error) {
    toast(error?.response?.data?.message || "活动删除失败", "error");
  }
}

async function reviewItem(itemId, action) {
  try {
    await client.put(`/admin/reviews/items/${itemId}/${action}`, null, authConfig());
    toast(action === "approve" ? "物品已审核通过" : "物品已驳回");
    await fetchItems(itemPage.value.page);
  } catch (error) {
    toast(error?.response?.data?.message || "审核操作失败", "error");
  }
}

async function bulkApproveItems() {
  if (!window.confirm("确认将所有待审核物品全部通过审核吗？")) {
    return;
  }
  try {
    const { data } = await client.put("/admin/reviews/items/bulk-approve", null, authConfig());
    toast(`已批量通过 ${data.approvedCount} 件物品`);
    await fetchItems(itemPage.value.page);
  } catch (error) {
    toast(error?.response?.data?.message || "批量审核失败", "error");
  }
}

async function exportData(type) {
  try {
    const { data } = await client.get(`/admin/export/${type}`, {
      ...authConfig(),
      responseType: "blob"
    });
    const url = window.URL.createObjectURL(new Blob([data]));
    const link = document.createElement("a");
    link.href = url;
    link.setAttribute("download", `${type}.xlsx`);
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
    toast("导出成功");
  } catch (error) {
    toast(error?.response?.data?.message || "导出失败", "error");
  }
}

async function forceOffShelf(target) {
  if (!window.confirm(`确认下架物品【${target.itemName}】吗？`)) {
    return;
  }
  try {
    await client.put(`/admin/items/${target.itemId}/off-shelf`, null, authConfig());
    toast("物品已下架");
    await fetchItems(itemPage.value.page);
  } catch (error) {
    toast(error?.response?.data?.message || "下架失败", "error");
  }
}

async function restoreItem(target) {
  if (!window.confirm(`确认恢复物品【${target.itemName}】上架吗？`)) {
    return;
  }
  try {
    await client.put(`/admin/items/${target.itemId}/restore`, null, authConfig());
    toast("物品已恢复上架");
    await fetchItems(itemPage.value.page);
  } catch (error) {
    toast(error?.response?.data?.message || "恢复失败", "error");
  }
}

async function removeItem(target) {
  if (!window.confirm(`确认删除物品【${target.itemName}】吗？该操作不可恢复。`)) {
    return;
  }
  try {
    await client.delete(`/admin/items/${target.itemId}`, authConfig());
    toast("物品已删除");
    await fetchItems(itemPage.value.page);
  } catch (error) {
    toast(error?.response?.data?.message || "删除失败", "error");
  }
}

async function fetchReports(page = 0) {
  reportsLoading.value = true;
  try {
    const selectedStatus = reportStatus.value && typeof reportStatus.value === "object"
      ? reportStatus.value.value
      : reportStatus.value;
    const { data } = await client.get("/admin/reports", {
      ...authConfig(),
      params: {
        status: selectedStatus === "ALL" ? null : selectedStatus,
        page,
        size: 8
      }
    });
    reports.value = data.content || [];
    reportPage.value = {
      page: Number(data.page || 0),
      totalPages: Math.max(1, Number(data.totalPages || 1)),
      totalElements: Number(data.totalElements || 0)
    };
  } catch (error) {
    toast(error?.response?.data?.message || "举报数据加载失败", "error");
  } finally {
    reportsLoading.value = false;
  }
}

function openResolveDialog(target) {
  resolvingReport.value = target;
  resolveForm.value = {
    deductPoints: 0,
    resolutionNote: "后台已处理"
  };
  reportResolveDialog.value = true;
}

async function submitResolveReport() {
  const reportId = resolvingReport.value?.reportId;
  if (!reportId) {
    return;
  }
  const points = Number(resolveForm.value.deductPoints);
  if (!Number.isFinite(points) || points < 0 || points > 100) {
    toast("扣分范围必须在 0 到 100 之间", "error");
    return;
  }

  resolvingReportLoading.value = true;
  try {
    await client.put(
      `/admin/reports/${reportId}/resolve`,
      {
        resolutionNote: resolveForm.value.resolutionNote || "后台已处理",
        deductPoints: points
      },
      authConfig()
    );
    toast("举报已标记为处理完成");
    reportResolveDialog.value = false;
    resolvingReport.value = null;
    await fetchReports(reportPage.value.page);
    await fetchUsers(userPage.value.page);
  } catch (error) {
    toast(error?.response?.data?.message || "处理举报失败", "error");
  } finally {
    resolvingReportLoading.value = false;
  }
}

async function removeReport(target) {
  if (!window.confirm(`确认删除举报记录 #${target.reportId} 吗？该操作不可恢复。`)) {
    return;
  }
  try {
    await client.delete(`/admin/reports/${target.reportId}`, authConfig());
    toast("举报已删除");
    await fetchReports(reportPage.value.page);
  } catch (error) {
    toast(error?.response?.data?.message || "删除举报失败", "error");
  }
}

function dateRangeLabel(record) {
  return `${record.startDate} ~ ${record.endDate}`;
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

function resolvedImage(url) {
  if (!url) return "https://placehold.co/120x120/E8EEF7/4B5A73?text=%E6%9A%82%E6%97%A0%E5%9B%BE%E7%89%87";
  if (url.startsWith("http")) return url;
  return `${apiBaseURL}${url}`;
}

function formatApprovalStatus(status) {
  const map = {
    PENDING_APPROVAL: "待审核",
    APPROVED: "已通过",
    REJECTED: "已驳回"
  };
  return map[status] || status || "-";
}

function formatVerificationStatus(status) {
  const map = {
    PENDING: "待审核",
    APPROVED: "已认证",
    REJECTED: "已驳回"
  };
  return map[status] || status || "-";
}

function verificationStatusColor(status) {
  if (status === "APPROVED") return "success";
  if (status === "REJECTED") return "warning";
  return "info";
}

function goDashboard() {
  router.push("/");
}

async function logout() {
  await store.dispatch("logout");
  router.push("/login");
}
</script>

<style scoped>
.admin-shell {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 250px 1fr;
  background:
    radial-gradient(circle at 2% 0%, rgba(15, 98, 254, 0.08), transparent 22%),
    #f3f7fb;
}

.admin-sidebar {
  border-right: 1px solid rgba(15, 23, 42, 0.08);
  background:
    linear-gradient(180deg, #073f58 0%, #0a5367 100%),
    repeating-linear-gradient(
      35deg,
      rgba(255, 255, 255, 0.04),
      rgba(255, 255, 255, 0.04) 10px,
      transparent 10px,
      transparent 20px
    );
  color: #f3fbff;
  padding: 20px 14px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.brand-block {
  padding: 8px 10px 10px;
}

.brand-kicker {
  margin: 0;
  font-size: 12px;
  letter-spacing: 0.08em;
  opacity: 0.8;
}

.brand-block h2 {
  margin: 4px 0 0;
  font-size: 20px;
}

.menu-btn {
  justify-content: flex-start;
  border-radius: 12px;
}

.admin-main {
  padding: 28px;
}

.main-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 18px;
}

.main-header h1 {
  margin: 0;
  font-size: 30px;
  display: flex;
  align-items: center;
  font-weight: 800;
}

.main-header p {
  margin: 4px 0 0;
  color: #63717c;
}

.panel {
  border: 1px solid rgba(15, 23, 42, 0.07);
  border-radius: 18px;
  background: #fff;
  padding: 20px;
  box-shadow: 0 12px 24px rgba(17, 39, 72, 0.08);
}

.metric-card {
  padding: 18px;
  border: 1px solid rgba(15, 23, 42, 0.08);
  background: linear-gradient(160deg, #ffffff 0%, #f4f8fc 100%);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.metric-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 14px 24px rgba(21, 60, 108, 0.14);
}

.metric-title {
  color: #667684;
  font-size: 13px;
}

.metric-value {
  margin-top: 8px;
  font-size: 34px;
  font-weight: 800;
  color: #0d4d62;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.section-head h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 800;
}

.section-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.search-input {
  width: 240px;
}

.status-select {
  width: 180px;
}

.pager-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  margin-top: 20px;
}

.pager-label {
  color: #5f6f7f;
  font-size: 13px;
  font-weight: 600;
}

@media (max-width: 980px) {
  .admin-shell {
    grid-template-columns: 1fr;
  }

  .admin-sidebar {
    border-right: 0;
    border-bottom: 1px solid rgba(15, 23, 42, 0.12);
  }

  .main-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .section-head {
    flex-direction: column;
    align-items: flex-start;
  }

  .section-actions {
    width: 100%;
  }

  .search-input,
  .status-select {
    width: 100%;
  }
}
</style>
