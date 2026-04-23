<template>
  <div class="auth-page">
    <section class="brand-panel">
      <div class="brand-content">
        <p class="brand-kicker">校园互捐</p>
        <h1 class="brand-title">让闲置流转
          <br />让善意被看见</h1>
        <p class="brand-subtitle">在校园里快速发布、申请与沟通，让每一件物品都被需要的人接住。</p>
        <div class="brand-tags">
          <span>实时沟通</span>
          <span>身份区分</span>
          <span>流程透明</span>
        </div>
      </div>
    </section>

    <section class="form-panel">
      <div class="auth-card">
        <div class="mobile-brand d-md-none">
          <p class="brand-kicker">校园互捐</p>
          <h2>校园互捐平台</h2>
        </div>

        <v-tabs
          v-model="tab"
          color="primary"
          grow
          class="auth-tabs"
          slider-color="secondary"
        >
          <v-tab value="login">登录</v-tab>
          <v-tab value="register">注册</v-tab>
        </v-tabs>

        <v-window v-model="tab" class="mt-5" :touch="false">
          <v-window-item value="login">
            <v-form ref="loginFormRef" v-model="loginValid" @submit.prevent="onLogin">
              <v-alert
                v-if="registerSuccessTip"
                type="success"
                variant="tonal"
                density="compact"
                class="mb-3"
              >
                {{ registerSuccessTip }}
              </v-alert>
              <v-alert
                v-if="loginError"
                type="error"
                variant="tonal"
                density="compact"
                class="mb-3"
              >
                {{ loginError }}
              </v-alert>
              <v-text-field
                v-model="loginForm.account"
                label="账号"
                placeholder="手机号或学号"
                prepend-inner-icon="mdi-account-outline"
                variant="outlined"
                density="comfortable"
                class="mb-3"
                :rules="[requiredRule('请输入账号')]"
              />
              <v-text-field
                v-model="loginForm.password"
                label="密码"
                placeholder="请输入密码"
                :type="showLoginPassword ? 'text' : 'password'"
                prepend-inner-icon="mdi-lock-outline"
                :append-inner-icon="showLoginPassword ? 'mdi-eye-off' : 'mdi-eye'"
                @click:append-inner="showLoginPassword = !showLoginPassword"
                variant="outlined"
                density="comfortable"
                class="mb-2"
                :rules="[requiredRule('请输入密码')]"
              />
              <div class="auth-actions">
                <v-btn
                  block
                  color="primary"
                  size="large"
                  type="submit"
                  :loading="loading"
                  :disabled="loading"
                >
                  登录
                </v-btn>
              </div>
              <p class="switch-tip">
                还没有账号？
                <button type="button" class="switch-link" @click="tab = 'register'">去注册</button>
              </p>
            </v-form>
          </v-window-item>

          <v-window-item value="register">
            <v-form ref="registerFormRef" v-model="registerValid" @submit.prevent="onRegister">
              <v-row dense>
                <v-col cols="12" sm="6">
                  <v-text-field
                    v-model="registerForm.phoneNumber"
                    label="手机号"
                    placeholder="可选，11位"
                    prepend-inner-icon="mdi-phone-outline"
                    variant="outlined"
                    density="comfortable"
                    :rules="[phoneRule]"
                  />
                </v-col>
                <v-col cols="12" sm="6">
                  <v-text-field
                    v-model="registerForm.studentNo"
                    label="学号"
                    placeholder="可选"
                    prepend-inner-icon="mdi-card-account-details-outline"
                    variant="outlined"
                    density="comfortable"
                  />
                </v-col>
              </v-row>

              <v-text-field
                v-model="registerForm.fullName"
                label="姓名"
                prepend-inner-icon="mdi-badge-account-outline"
                variant="outlined"
                density="comfortable"
                class="mb-1"
                :rules="[requiredRule('请输入姓名')]"
              />

              <v-select
                v-model="registerForm.role"
                :items="roleOptions"
                item-title="label"
                item-value="value"
                label="角色"
                prepend-inner-icon="mdi-school-outline"
                variant="outlined"
                density="comfortable"
                class="mb-1"
                :rules="[requiredRule('请选择角色')]"
              />

              <v-text-field
                v-model="registerForm.password"
                label="密码"
                placeholder="至少6位"
                :type="showRegisterPassword ? 'text' : 'password'"
                prepend-inner-icon="mdi-lock-outline"
                :append-inner-icon="showRegisterPassword ? 'mdi-eye-off' : 'mdi-eye'"
                @click:append-inner="showRegisterPassword = !showRegisterPassword"
                variant="outlined"
                density="comfortable"
                :rules="[requiredRule('请输入密码'), passwordRule]"
              />

              <v-text-field
                v-model="registerForm.confirmPassword"
                label="确认密码"
                placeholder="请再次输入密码"
                :type="showConfirmPassword ? 'text' : 'password'"
                prepend-inner-icon="mdi-lock-check-outline"
                :append-inner-icon="showConfirmPassword ? 'mdi-eye-off' : 'mdi-eye'"
                @click:append-inner="showConfirmPassword = !showConfirmPassword"
                variant="outlined"
                density="comfortable"
                :rules="[requiredRule('请确认密码'), confirmPasswordRule]"
              />

              <v-textarea
                v-model="registerForm.verificationInfo"
                label="校内身份验证信息"
                placeholder="请填写院系、班级/工号、校内邮箱等信息，供管理员审核"
                prepend-inner-icon="mdi-shield-account-outline"
                variant="outlined"
                density="comfortable"
                rows="3"
                counter="500"
                :maxlength="500"
                class="mt-1"
                :rules="[requiredRule('请填写身份验证信息')]"
              />

              <v-alert
                v-if="registerIdentityHint"
                type="info"
                variant="tonal"
                density="compact"
                class="my-2"
              >
                注册时请至少填写手机号或学号中的一项，用于后续登录。
              </v-alert>

              <div class="auth-actions">
                <v-btn
                  block
                  color="secondary"
                  size="large"
                  type="submit"
                  :loading="loading"
                  :disabled="loading"
                >
                  注册
                </v-btn>
              </div>

              <p class="switch-tip">
                已有账号？
                <button type="button" class="switch-link" @click="tab = 'login'">去登录</button>
              </p>
            </v-form>
          </v-window-item>
        </v-window>
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref, computed } from "vue";
import { useStore } from "vuex";
import { useRouter } from "vue-router";

const store = useStore();
const router = useRouter();

const tab = ref("login");
const loginFormRef = ref(null);
const registerFormRef = ref(null);
const loginValid = ref(false);
const registerValid = ref(false);
const showLoginPassword = ref(false);
const showRegisterPassword = ref(false);
const showConfirmPassword = ref(false);
const loading = computed(() => store.state.loading);
const loginError = ref("");
const registerSuccessTip = ref("");

const loginForm = reactive({
  account: "",
  password: ""
});

const registerForm = reactive({
  phoneNumber: "",
  studentNo: "",
  fullName: "",
  role: "STUDENT",
  password: "",
  confirmPassword: "",
  verificationInfo: ""
});

const roleOptions = [
  { label: "学生", value: "STUDENT" },
  { label: "老师", value: "TEACHER" }
];

const registerIdentityHint = computed(() => !registerForm.phoneNumber && !registerForm.studentNo);

const requiredRule = (message) => (value) => !!String(value || "").trim() || message;
const phoneRule = (value) => {
  if (!value) return true;
  return /^1\d{10}$/.test(value) || "手机号格式不正确";
};
const passwordRule = (value) => String(value || "").length >= 6 || "密码至少6位";
const confirmPasswordRule = (value) => String(value || "") === registerForm.password || "两次密码不一致";

async function onLogin() {
  loginError.value = "";
  registerSuccessTip.value = "";
  const { valid } = await loginFormRef.value.validate();
  if (!valid) return;

  try {
    await store.dispatch("login", {
      account: loginForm.account.trim(),
      password: loginForm.password
    });
    router.push("/");
  } catch (error) {
    loginError.value = error?.response?.data?.message || "登录失败，请检查账号和密码";
  }
}

async function onRegister() {
  registerSuccessTip.value = "";
  const { valid } = await registerFormRef.value.validate();
  if (!valid) return;
  if (!registerForm.phoneNumber && !registerForm.studentNo) {
    store.commit("setMessage", { text: "请至少填写手机号或学号", type: "error" });
    return;
  }

  try {
    await store.dispatch("register", {
      phoneNumber: registerForm.phoneNumber.trim(),
      studentNo: registerForm.studentNo.trim(),
      fullName: registerForm.fullName.trim(),
      role: registerForm.role,
      password: registerForm.password,
      verificationInfo: registerForm.verificationInfo.trim()
    });
    tab.value = "login";
    loginForm.account = (registerForm.studentNo || registerForm.phoneNumber).trim();
    loginForm.password = "";
    registerForm.phoneNumber = "";
    registerForm.studentNo = "";
    registerForm.fullName = "";
    registerForm.role = "STUDENT";
    registerForm.password = "";
    registerForm.confirmPassword = "";
    registerForm.verificationInfo = "";
    registerSuccessTip.value = "注册已提交，等待管理员审核通过后可登录";
    router.replace("/login");
  } catch (error) {
    // handled by snackbar
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  width: 100%;
  display: grid;
  grid-template-columns: minmax(360px, 1fr) minmax(420px, 1fr);
  background: #f3f7fb;
}

.auth-card {
  width: min(560px, 92%);
  border-radius: 24px;
  border: 1px solid rgba(15, 23, 42, 0.1);
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 22px 44px rgba(15, 35, 63, 0.13);
  padding: 30px 24px 22px;
  animation: card-in 0.45s ease both;
}

.brand-panel {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background:
    linear-gradient(168deg, rgba(8, 79, 133, 0.96) 0%, rgba(8, 56, 114, 0.96) 100%),
    repeating-linear-gradient(
      -45deg,
      rgba(255, 255, 255, 0.06),
      rgba(255, 255, 255, 0.06) 8px,
      transparent 8px,
      transparent 16px
    );
  color: #f5fbff;
  position: relative;
}

.brand-content {
  max-width: 560px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 16px;
  font-family: "Noto Sans SC", "PingFang SC", "Microsoft YaHei", sans-serif;
}

.brand-kicker {
  margin: 0;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  font-size: 12px;
  opacity: 0.86;
}

.brand-title {
  margin: 0;
  line-height: 1.28;
  font-size: 32px;
  font-weight: 800;
  font-family: "Montserrat", "Noto Sans SC", sans-serif;
}

.brand-subtitle {
  margin: 0;
  font-size: 15px;
  line-height: 1.7;
  opacity: 0.9;
}

.brand-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.brand-tags span {
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 12px;
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.22);
}

.form-panel {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background:
    radial-gradient(circle at 8% 12%, rgba(15, 98, 254, 0.1), transparent 30%),
    radial-gradient(circle at 90% 84%, rgba(0, 159, 134, 0.1), transparent 35%),
    linear-gradient(140deg, #fafdff 0%, #edf3f9 100%);
  font-family: "Noto Sans SC", "PingFang SC", "Microsoft YaHei", sans-serif;
}

.mobile-brand h2 {
  margin: 2px 0 0;
  font-size: 22px;
}

.auth-tabs :deep(.v-btn) {
  font-weight: 700;
  letter-spacing: 0.02em;
}

.auth-actions {
  margin-top: 16px;
}

.switch-tip {
  margin: 14px 0 2px;
  text-align: center;
  font-size: 13px;
  color: #51616d;
}

.switch-link {
  border: none;
  background: transparent;
  color: #0f62fe;
  font-weight: 700;
  cursor: pointer;
}

.switch-link:hover {
  text-decoration: underline;
}

@keyframes card-in {
  from {
    opacity: 0;
    transform: translateY(10px) scale(0.995);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

@media (max-width: 960px) {
  .auth-page {
    grid-template-columns: 1fr;
  }

  .brand-panel {
    display: none;
  }

  .form-panel {
    padding: 18px 14px;
    min-height: 100vh;
    align-items: flex-start;
  }

  .auth-card {
    margin-top: 16px;
    width: 100%;
    padding: 22px 16px 18px;
  }
}
</style>
