import { createStore } from "vuex";
import { Client } from "@stomp/stompjs";
import client, { wsBaseURL } from "../api/client";

const USER_KEY = "campus_share_user";
let stompClient = null;

export default createStore({
  state: {
    user: null,
    allAvailableItems: [],
    availableTotalElements: 0,
    availableTotalPages: 1,
    page: 1,
    size: 6,
    filters: {
      keyword: "",
      category: "",
      startDate: "",
      endDate: ""
    },
    sort: {
      by: "createdAt",
      direction: "desc"
    },
    myItems: [],
    myApplications: [],
    inboxApplications: [],
    itemDetail: null,
    itemMessages: [],
    itemApplications: [],
    notifications: [],
    topActivities: [],
    activityDetail: null,
    activityDonations: [],
    myActivityDonations: [],
    chatConnected: false,
    activeChat: {
      peerUserId: null,
      itemId: null
    },
    chatMessagesByKey: {},
    chatUnreadByKey: {},
    chatMetaByKey: {},
    loading: false,
    message: "",
    messageType: "success"
  },
  getters: {
    isLoggedIn: (state) => !!state.user,
    categoryOptions: (state) => {
      const categories = state.allAvailableItems.map((item) => item.category).filter(Boolean);
      return [...new Set(categories)].sort((a, b) => a.localeCompare(b, "zh-CN"));
    },
    filteredAvailableItems: (state) => state.allAvailableItems,
    availableTotalElements: (state) => state.availableTotalElements,
    availableTotalPages: (state) => Math.max(1, state.availableTotalPages || 1),
    pagedAvailableItems: (state, getters) => getters.filteredAvailableItems,
    isCurrentUserItemOwner: (state) => {
      if (!state.user || !state.itemDetail) return false;
      return state.user.userId === state.itemDetail.donorId;
    },
    myApplicationForCurrentItem: (state) => {
      if (!state.itemDetail) return null;
      return state.myApplications.find((app) => app.itemId === state.itemDetail.itemId) || null;
    },
    activeChatKey: (state) => conversationKey(state.activeChat.peerUserId, state.activeChat.itemId),
    activeChatMessages: (state, getters) => {
      const key = getters.activeChatKey;
      return key ? state.chatMessagesByKey[key] || [] : [];
    },
    totalUnreadChat: (state) =>
      Object.values(state.chatUnreadByKey).reduce((sum, count) => sum + Number(count || 0), 0),
    chatConversationList: (state) =>
      Object.values(state.chatMetaByKey).sort(
        (a, b) => new Date(b.lastMessageAt || 0).getTime() - new Date(a.lastMessageAt || 0).getTime()
      )
  },
  mutations: {
    setUser(state, user) {
      state.user = user;
    },
    setAllAvailableItems(state, items) {
      state.allAvailableItems = items;
    },
    setAvailablePagination(state, { totalElements, totalPages }) {
      state.availableTotalElements = Number(totalElements || 0);
      state.availableTotalPages = Math.max(1, Number(totalPages || 1));
    },
    setPage(state, page) {
      state.page = page;
    },
    setFilters(state, filters) {
      state.filters = { ...state.filters, ...filters };
      state.page = 1;
    },
    setSort(state, sort) {
      state.sort = { ...state.sort, ...sort };
      state.page = 1;
    },
    setMyItems(state, items) {
      state.myItems = items;
    },
    setMyApplications(state, claims) {
      state.myApplications = claims;
    },
    setInboxApplications(state, claims) {
      state.inboxApplications = claims;
    },
    setItemDetail(state, item) {
      state.itemDetail = item;
    },
    setItemMessages(state, messages) {
      state.itemMessages = messages;
    },
    addItemMessage(state, message) {
      state.itemMessages = [...state.itemMessages, message];
    },
    setItemApplications(state, claims) {
      state.itemApplications = claims;
    },
    setNotifications(state, notifications) {
      state.notifications = notifications;
    },
    setTopActivities(state, activities) {
      state.topActivities = activities;
    },
    setActivityDetail(state, activity) {
      state.activityDetail = activity;
    },
    setActivityDonations(state, donations) {
      state.activityDonations = donations;
    },
    setMyActivityDonations(state, donations) {
      state.myActivityDonations = donations;
    },
    setChatConnected(state, connected) {
      state.chatConnected = connected;
    },
    mergeConversationList(state, conversations) {
      const incoming = Array.isArray(conversations) ? conversations : [];
      if (!incoming.length) {
        return;
      }
      const merged = { ...state.chatMetaByKey };
      for (const conv of incoming) {
        if (!conv?.key) continue;
        const existing = merged[conv.key] || {};
        merged[conv.key] = {
          ...existing,
          key: conv.key,
          peerUserId: conv.peerUserId,
          peerName: conv.peerName || existing.peerName || `用户 #${conv.peerUserId}`,
          itemId: conv.itemId ?? null,
          itemName: conv.itemName || existing.itemName || null,
          itemLabel: conv.itemLabel || existing.itemLabel || (conv.itemId ? `物品 #${conv.itemId}` : "私聊"),
          lastMessage: conv.lastMessage || existing.lastMessage || "",
          lastMessageAt: conv.lastMessageAt || existing.lastMessageAt || null
        };
      }
      state.chatMetaByKey = merged;
    },
    resetChatState(state) {
      state.chatConnected = false;
      state.activeChat = {
        peerUserId: null,
        itemId: null
      };
      state.chatMessagesByKey = {};
      state.chatUnreadByKey = {};
      state.chatMetaByKey = {};
    },
    setActiveChat(state, { peerUserId, itemId }) {
      state.activeChat = { peerUserId, itemId: itemId ?? null };
      const key = conversationKey(peerUserId, itemId);
      if (key) {
        state.chatUnreadByKey = { ...state.chatUnreadByKey, [key]: 0 };
      }
    },
    setConversationMessages(state, { peerUserId, itemId, messages, peerName: incomingPeerName, itemName: incomingItemName }) {
      const key = conversationKey(peerUserId, itemId);
      state.chatMessagesByKey = { ...state.chatMessagesByKey, [key]: messages || [] };
      state.chatUnreadByKey = { ...state.chatUnreadByKey, [key]: 0 };
      const last = (messages || []).at(-1);
      const currentUserId = state.user?.userId;
      const peerName = last
        ? (last.senderUserId === currentUserId ? last.recipientName : last.senderName)
        : (incomingPeerName || `用户 #${peerUserId}`);
      const itemLabel = incomingItemName
        ? `物品：${incomingItemName}`
        : (last?.itemId ? `物品 #${last.itemId}` : "私聊");
      state.chatMetaByKey = {
        ...state.chatMetaByKey,
        [key]: {
          key,
          peerUserId,
          peerName,
          itemId: itemId ?? null,
          itemName: incomingItemName || null,
          itemLabel,
          lastMessage: last?.messageContent || "",
          lastMessageAt: last?.createdAt || null
        }
      };
    },
    appendIncomingChatMessage(state, { message, currentUserId }) {
      const peerUserId = message.senderUserId === currentUserId ? message.recipientUserId : message.senderUserId;
      const key = conversationKey(peerUserId, message.itemId);
      const current = state.chatMessagesByKey[key] || [];
      if (!current.some((msg) => msg.chatMessageId === message.chatMessageId)) {
        state.chatMessagesByKey = {
          ...state.chatMessagesByKey,
          [key]: [...current, message]
        };
      }

      const activeKey = conversationKey(state.activeChat.peerUserId, state.activeChat.itemId);
      if (key !== activeKey && message.senderUserId !== currentUserId) {
        const unread = state.chatUnreadByKey[key] || 0;
        state.chatUnreadByKey = {
          ...state.chatUnreadByKey,
          [key]: unread + 1
        };
      }

      state.chatMetaByKey = {
        ...state.chatMetaByKey,
        [key]: {
          key,
          peerUserId,
          peerName: message.senderUserId === currentUserId ? message.recipientName : message.senderName,
          itemId: message.itemId ?? null,
          itemName: null,
          itemLabel: message.itemId ? `物品 #${message.itemId}` : "私聊",
          lastMessage: message.messageContent,
          lastMessageAt: message.createdAt
        }
      };
    },
    setLoading(state, loading) {
      state.loading = loading;
    },
    setMessage(state, { text, type }) {
      if (state.message === text && state.messageType === type) {
        return;
      }
      state.message = text;
      state.messageType = type;
    }
  },
  actions: {
    async initUser({ commit, dispatch }) {
      const saved = localStorage.getItem(USER_KEY);
      if (saved) {
        try {
          const parsed = JSON.parse(saved);
          if (!parsed?.accessToken) {
            localStorage.removeItem(USER_KEY);
            commit("setUser", null);
            commit("resetChatState");
            return;
          }
          commit("setUser", parsed);
          await dispatch("connectChat");
        } catch (error) {
          localStorage.removeItem(USER_KEY);
          commit("setUser", null);
          commit("resetChatState");
        }
      }
    },
    async register({ commit }, payload) {
      commit("setLoading", true);
      try {
        await client.post("/auth/register", payload);
        commit("setMessage", { text: "注册成功", type: "success" });
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      } finally {
        commit("setLoading", false);
      }
    },
    async login({ commit, dispatch }, payload) {
      commit("setLoading", true);
      try {
        commit("resetChatState");
        const { data } = await client.post("/auth/login", payload);
        commit("setUser", data);
        localStorage.setItem(USER_KEY, JSON.stringify(data));
        await dispatch("connectChat");
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      } finally {
        commit("setLoading", false);
      }
    },
    async logout({ commit, state, dispatch }) {
      try {
        if (state.user?.accessToken) {
          await client.post("/auth/logout", null, { headers: authHeaders(state) });
        }
      } catch (error) {
        // ignore
      } finally {
        await dispatch("disconnectChat");
        commit("resetChatState");
        commit("setUser", null);
        localStorage.removeItem(USER_KEY);
      }
    },
    async fetchMyProfile({ commit, state }) {
      if (!state.user) return;
      try {
        const { data } = await client.get("/users/me", { headers: authHeaders(state) });
        const mergedUser = { ...state.user, ...data };
        commit("setUser", mergedUser);
        localStorage.setItem(USER_KEY, JSON.stringify(mergedUser));
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
      }
    },
    async updateMyProfile({ commit, state }, payload) {
      try {
        const { data } = await client.put(
          "/users/me",
          { fullName: payload.fullName },
          { headers: authHeaders(state) }
        );
        const mergedUser = { ...state.user, ...data };
        commit("setUser", mergedUser);
        localStorage.setItem(USER_KEY, JSON.stringify(mergedUser));
        commit("setMessage", { text: "个人信息已更新", type: "success" });
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      }
    },
    async changeMyPassword({ commit, state }, payload) {
      try {
        await client.put(
          "/users/me/password",
          {
            currentPassword: payload.currentPassword,
            newPassword: payload.newPassword,
            confirmPassword: payload.confirmPassword
          },
          { headers: authHeaders(state) }
        );
        commit("setMessage", { text: "密码修改成功", type: "success" });
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      }
    },
    async fetchItems({ commit, state }, { resetPage = false } = {}) {
      try {
        const requestPage = resetPage ? 1 : state.page;
        if (resetPage) commit("setPage", 1);
        const { data } = await client.get("/items", {
          params: {
            keyword: state.filters.keyword || null,
            category: state.filters.category || null,
            startDate: state.filters.startDate || null,
            endDate: state.filters.endDate || null,
            sortBy: state.sort.by || "createdAt",
            sortDirection: state.sort.direction || "desc",
            page: Math.max(requestPage - 1, 0),
            size: state.size
          }
        });
        commit("setAllAvailableItems", data.content || []);
        commit("setAvailablePagination", {
          totalElements: data.totalElements,
          totalPages: data.totalPages
        });
        commit("setPage", Number(data.page || 0) + 1);
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
      }
    },
    async fetchItemDetail({ commit }, itemId) {
      const { data } = await client.get(`/items/${itemId}`);
      commit("setItemDetail", data);
    },
    async publishItem({ dispatch, state, commit }, payload) {
      try {
        const formData = new FormData();
        formData.append(
          "item",
          new Blob(
            [
              JSON.stringify({
                itemName: payload.itemName,
                category: payload.category,
                itemDescription: payload.itemDescription,
                pickupLocation: payload.pickupLocation
              })
            ],
            { type: "application/json" }
          )
        );
        if (payload.imageFile) formData.append("imageFile", payload.imageFile);
        await client.post("/items", formData, {
          headers: { "Content-Type": "multipart/form-data", ...authHeaders(state) }
        });
        commit("setMessage", { text: "物品发布成功，审核通过后会展示在捐赠大厅", type: "success" });
        await dispatch("fetchItems", { resetPage: true });
        await dispatch("fetchMyItems");
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      }
    },
    async fetchMyItems({ commit, state }) {
      if (!state.user) return;
      const { data } = await client.get("/items/mine", { headers: authHeaders(state) });
      commit("setMyItems", data);
    },
    async updateMyItem({ dispatch, state, commit }, payload) {
      try {
        const formData = new FormData();
        formData.append(
          "item",
          new Blob(
            [
              JSON.stringify({
                itemName: payload.itemName,
                category: payload.category,
                itemDescription: payload.itemDescription,
                pickupLocation: payload.pickupLocation
              })
            ],
            { type: "application/json" }
          )
        );
        if (payload.imageFile) formData.append("imageFile", payload.imageFile);

        await client.put(`/items/${payload.itemId}`, formData, {
          headers: { "Content-Type": "multipart/form-data", ...authHeaders(state) }
        });
        commit("setMessage", { text: "物品更新成功", type: "success" });
        await dispatch("fetchMyItems");
        await dispatch("fetchItems");
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      }
    },
    async offShelfItem({ dispatch, state, commit }, itemId) {
      try {
        await client.put(`/items/${itemId}/off-shelf`, null, { headers: authHeaders(state) });
        commit("setMessage", { text: "物品已下架", type: "success" });
        await dispatch("fetchMyItems");
        await dispatch("fetchItems");
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      }
    },
    async deleteMyItem({ dispatch, state, commit }, itemId) {
      try {
        await client.delete(`/items/${itemId}`, { headers: authHeaders(state) });
        commit("setMessage", { text: "物品删除成功", type: "success" });
        await dispatch("fetchMyItems");
        await dispatch("fetchItems");
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      }
    },
    async applyForItem({ dispatch, state, commit }, { itemId, requestNote }) {
      await client.post(`/applications/items/${itemId}`, { requestNote }, { headers: authHeaders(state) });
      commit("setMessage", { text: "申请已提交", type: "success" });
      await dispatch("fetchMyApplications");
      await dispatch("fetchInboxApplications");
      await dispatch("fetchItemDetail", itemId);
    },
    async submitReport({ commit, state }, payload) {
      try {
        await client.post(
          "/reports",
          {
            reportedUserId: payload.reportedUserId ?? null,
            reportedItemId: payload.reportedItemId ?? null,
            reportReason: payload.reportReason
          },
          { headers: authHeaders(state) }
        );
        commit("setMessage", { text: "举报已提交", type: "success" });
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      }
    },
    async fetchMyApplications({ commit, state }) {
      if (!state.user) return;
      const { data } = await client.get("/applications/mine", { headers: authHeaders(state) });
      commit("setMyApplications", data);
    },
    async fetchInboxApplications({ commit, state }) {
      if (!state.user) return;
      const { data } = await client.get("/applications/inbox", { headers: authHeaders(state) });
      commit("setInboxApplications", data);
    },
    async fetchItemApplications({ commit, state }, itemId) {
      const { data } = await client.get(`/applications/items/${itemId}`, { headers: authHeaders(state) });
      commit("setItemApplications", data);
    },
    async approveApplication({ dispatch, state, commit }, { applicationId, itemId }) {
      await client.put(`/applications/${applicationId}/approve`, null, { headers: authHeaders(state) });
      commit("setMessage", { text: "申请已通过", type: "success" });
      if (itemId) {
        await dispatch("fetchItemApplications", itemId);
        await dispatch("fetchItemDetail", itemId);
      }
      await dispatch("fetchInboxApplications");
    },
    async rejectApplication({ dispatch, state, commit }, { applicationId, itemId }) {
      await client.put(`/applications/${applicationId}/reject`, null, { headers: authHeaders(state) });
      commit("setMessage", { text: "申请已拒绝", type: "success" });
      if (itemId) {
        await dispatch("fetchItemApplications", itemId);
        await dispatch("fetchItemDetail", itemId);
      }
      await dispatch("fetchInboxApplications");
    },
    async cancelApplication({ dispatch, state, commit }, { applicationId }) {
      await client.put(`/applications/${applicationId}/cancel`, null, { headers: authHeaders(state) });
      commit("setMessage", { text: "申请已取消", type: "success" });
      await dispatch("fetchMyApplications");
      await dispatch("fetchInboxApplications");
    },
    async fetchItemMessages({ commit, state }, itemId) {
      const { data } = await client.get(`/items/${itemId}/messages`, { headers: authHeaders(state) });
      commit("setItemMessages", data);
    },
    async postItemMessage({ commit, state }, { itemId, messageContent }) {
      const { data } = await client.post(
        `/items/${itemId}/messages`,
        { messageContent },
        { headers: authHeaders(state) }
      );
      commit("addItemMessage", data);
    },
    async fetchNotifications({ commit, state }) {
      if (!state.user) return;
      const { data } = await client.get("/notifications/me", { headers: authHeaders(state) });
      commit("setNotifications", data);
    },
    async fetchTopActivities({ commit, state }, limit = 5) {
      try {
        const requestConfig = {
          params: { limit: Math.min(Math.max(Number(limit) || 5, 1), 12) }
        };
        if (state.user?.accessToken) {
          requestConfig.headers = authHeaders(state);
        }
        const { data } = await client.get("/activities/top", requestConfig);
        commit("setTopActivities", data || []);
      } catch (error) {
        commit("setMessage", { text: "置顶活动加载失败", type: "error" });
      }
    },
    async fetchActivityDetail({ commit }, activityId) {
      try {
        const { data } = await client.get(`/activities/${activityId}`);
        commit("setActivityDetail", data);
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      }
    },
    async createTeacherActivity({ commit, state, dispatch }, payload) {
      try {
        await client.post(
          "/activities/teacher",
          {
            title: payload.title,
            activityDescription: payload.activityDescription,
            startDate: payload.startDate,
            endDate: payload.endDate
          },
          { headers: authHeaders(state) }
        );
        commit("setMessage", { text: "活动发布成功", type: "success" });
        await dispatch("fetchTopActivities", 5);
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      }
    },
    async submitActivityDonation({ commit, state, dispatch }, payload) {
      try {
        await client.post(
          `/activities/${payload.activityId}/donations`,
          {
            donationItemName: payload.donationItemName,
            donationDescription: payload.donationDescription,
            contactInfo: payload.contactInfo
          },
          { headers: authHeaders(state) }
        );
        commit("setMessage", { text: "活动捐赠登记已提交", type: "success" });
        await dispatch("fetchActivityDetail", payload.activityId);
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      }
    },
    async fetchActivityDonations({ commit, state }, activityId) {
      try {
        const { data } = await client.get(`/activities/${activityId}/donations`, {
          headers: authHeaders(state)
        });
        commit("setActivityDonations", data || []);
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      }
    },
    async fetchMyActivityDonations({ commit, state }, activityId) {
      try {
        const { data } = await client.get(`/activities/${activityId}/donations/mine`, {
          headers: authHeaders(state)
        });
        commit("setMyActivityDonations", data || []);
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      }
    },
    async deleteActivityDonation({ commit, state }, { activityId, donationId }) {
      try {
        await client.delete(`/activities/${activityId}/donations/${donationId}`, {
          headers: authHeaders(state)
        });
        commit("setMessage", { text: "捐赠记录删除成功", type: "success" });
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      }
    },
    async updateActivityDonationStatus({ commit, state, dispatch }, payload) {
      try {
        await client.put(
          `/activities/${payload.activityId}/donations/${payload.donationId}/status`,
          { status: payload.status },
          { headers: authHeaders(state) }
        );
        commit("setMessage", { text: "活动捐赠状态已更新", type: "success" });
        await dispatch("fetchActivityDonations", payload.activityId);
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      }
    },
    async bulkAcceptActivityDonations({ commit, state }, activityId) {
      try {
        const { data } = await client.put(
          `/activities/${activityId}/donations/bulk-accept`,
          null,
          { headers: authHeaders(state) }
        );
        commit("setMessage", { text: `已接受 ${data.acceptedCount} 条捐赠申请`, type: "success" });
      } catch (error) {
        commit("setMessage", { text: readError(error), type: "error" });
        throw error;
      }
    },
    async markNotificationRead({ dispatch, state }, notificationId) {
      await client.put(`/notifications/${notificationId}/read`, null, { headers: authHeaders(state) });
      await dispatch("fetchNotifications");
    },
    async connectChat({ state, commit }) {
      if (!state.user?.accessToken) return;
      if (stompClient && stompClient.active) return;

      stompClient = new Client({
        brokerURL: `${wsBaseURL}/ws-chat`,
        reconnectDelay: 5000,
        heartbeatIncoming: 10000,
        heartbeatOutgoing: 10000,
        connectHeaders: {
          Authorization: `Bearer ${state.user.accessToken}`
        },
        onConnect: () => {
          commit("setChatConnected", true);
          const onMessage = (frame) => {
            try {
              const message = JSON.parse(frame.body);
              commit("appendIncomingChatMessage", {
                message,
                currentUserId: state.user.userId
              });
            } catch (error) {
              // ignore parse errors
            }
          };

          stompClient.subscribe("/user/queue/messages", onMessage);
          stompClient.subscribe(`/topic/messages/${state.user.userId}`, onMessage);
        },
        onWebSocketClose: () => {
          commit("setChatConnected", false);
        },
        onStompError: () => {
          commit("setChatConnected", false);
        }
      });
      stompClient.activate();
    },
    async disconnectChat({ commit }) {
      if (stompClient) {
        try {
          await stompClient.deactivate();
        } catch (error) {
          // ignore
        }
      }
      stompClient = null;
      commit("setChatConnected", false);
    },
    async openChatConversation({ commit, dispatch }, { peerUserId, itemId = null, peerName = null, itemName = null }) {
      commit("setActiveChat", { peerUserId, itemId });
      await dispatch("fetchChatHistory", { peerUserId, itemId, peerName, itemName });
    },
    async fetchChatHistory({ commit, state }, { peerUserId, itemId = null, peerName = null, itemName = null }) {
      const { data } = await client.get("/chats/history", {
        params: { peerUserId, itemId },
        headers: authHeaders(state)
      });
      commit("setConversationMessages", { peerUserId, itemId, messages: data, peerName, itemName });
    },
    async fetchChatConversations({ commit, state }, limit = 30) {
      if (!state.user?.accessToken) return;
      try {
        const { data } = await client.get("/chats/conversations", {
          params: { limit: Math.min(Math.max(Number(limit) || 30, 1), 100) },
          headers: authHeaders(state)
        });
        commit("mergeConversationList", data || []);
      } catch (error) {
        // keep silent for polling fallback
      }
    },
    async sendChatMessage({ state, dispatch }, { recipientUserId, itemId = null, messageContent }) {
      if (!messageContent || !messageContent.trim()) return;
      await dispatch("connectChat");
      if (!stompClient || !stompClient.connected) {
        throw new Error("聊天连接尚未就绪");
      }
      stompClient.publish({
        destination: "/app/chat.send",
        body: JSON.stringify({
          recipientUserId,
          itemId,
          messageContent: messageContent.trim()
        })
      });
    }
  }
});

function authHeaders(state) {
  if (!state.user?.accessToken) return {};
  return { Authorization: `Bearer ${state.user.accessToken}` };
}

function readError(error) {
  const message = error?.response?.data?.message || error.message || "请求失败";
  if (message === "Authentication required") {
    return "登录已过期，请重新登录";
  }
  return message;
}

function conversationKey(peerUserId, itemId) {
  if (!peerUserId) return "";
  return `${peerUserId}:${itemId || 0}`;
}
