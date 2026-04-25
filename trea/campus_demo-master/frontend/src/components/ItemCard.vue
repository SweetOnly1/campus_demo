<template>
  <v-hover v-slot="{ isHovering, props: hoverProps }">
    <v-card
      v-bind="hoverProps"
      class="item-card h-100 d-flex flex-column"
      :class="{ 'item-card--hover': isHovering }"
      rounded="xl"
      elevation="1"
      @click="$emit('view', item)"
    >
      <v-img :src="resolvedImage" height="204" cover class="align-end item-cover">
        <div class="cover-overlay" />
        <div class="d-flex justify-space-between pa-3 w-100 cover-header">
          <v-chip size="small" color="primary" variant="flat" class="cover-chip">{{ item.category }}</v-chip>
          <v-chip size="small" color="secondary" variant="tonal" class="cover-chip">{{ formatItemStatus(item.itemStatus) }}</v-chip>
        </div>
      </v-img>

      <v-card-title class="text-subtitle-1 font-weight-bold pb-1 item-title">
        {{ item.itemName }}
      </v-card-title>
      <v-card-subtitle class="pt-0 text-medium-emphasis item-subtitle">
        发布者：{{ item.donorName }} | {{ formatDate(item.createdAt) }}
      </v-card-subtitle>

      <v-card-text class="text-body-2 pb-2">
        <div class="mb-2 text-medium-emphasis text-truncate-3">
          {{ item.itemDescription }}
        </div>
        <div class="text-caption text-medium-emphasis d-flex align-center ga-1">
          <v-icon icon="mdi-map-marker-outline" size="16" />
          取件地点：{{ item.pickupLocation }}
        </div>
      </v-card-text>

      <v-spacer />
      <v-card-actions>
        <v-btn v-if="showViewAction" variant="text" @click.stop="$emit('view', item)">查看详情</v-btn>
        <v-spacer />
        <v-btn
          v-if="showApplyAction"
          color="primary"
          variant="flat"
          :disabled="!canClaim"
          @click.stop="$emit('claim', item)"
        >
          申请
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-hover>
</template>

<script setup>
import { computed } from "vue";
import { apiBaseURL } from "@/api/client";

const props = defineProps({
  item: {
    type: Object,
    required: true
  },
  canClaim: {
    type: Boolean,
    default: false
  },
  showApplyAction: {
    type: Boolean,
    default: true
  },
  showViewAction: {
    type: Boolean,
    default: true
  }
});

defineEmits(["claim", "view"]);

const resolvedImage = computed(() => {
  if (props.item.imageUrl) {
    if (props.item.imageUrl.startsWith("http")) {
      return props.item.imageUrl;
    }
    return `${apiBaseURL}${props.item.imageUrl}`;
  }
  return "https://placehold.co/600x360/E8EEF7/4B5A73?text=%E6%9A%82%E6%97%A0%E5%9B%BE%E7%89%87";
});

function formatDate(value) {
  if (!value) return "-";
  const date = new Date(value);
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}-${String(
    date.getDate()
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
</script>

<style scoped>
.item-card {
  cursor: pointer;
  border: 1px solid rgba(15, 23, 42, 0.09);
  background: linear-gradient(160deg, #ffffff 0%, #fbfdff 100%);
  overflow: hidden;
  transition: transform 0.26s ease, box-shadow 0.26s ease, border-color 0.26s ease;
}

.item-card--hover {
  transform: translateY(-6px);
  box-shadow: 0 20px 34px rgba(18, 40, 68, 0.16);
  border-color: rgba(15, 98, 254, 0.4);
}

.item-cover {
  position: relative;
}

.cover-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(11, 20, 33, 0.06) 0%, rgba(11, 20, 33, 0.46) 100%);
}

.cover-header {
  position: relative;
  z-index: 1;
}

.cover-chip {
  font-weight: 700;
}

.item-title {
  letter-spacing: 0.01em;
  color: #101826;
  line-height: 1.35;
}

.item-subtitle {
  font-size: 12px;
}

.text-truncate-3 {
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
