<template>
  <div class="app-container">
    <div class="dashboard">
      <div class="panel panel-lg">
        <fund-balance style="height: 320px"></fund-balance>
      </div>
      <div class="panel panel-lg">
        <receivable style="height: 320px"></receivable>
      </div>
      <div class="panel panel-lg">
        <expected-available-funds style="height: 320px"></expected-available-funds>
      </div>
    <Footer position="relative"></Footer>
    </div>
  </div>
</template>


<script setup name="Index" lang="ts">
import {ref, getCurrentInstance} from "vue";
import {useI18n} from 'vue-i18n'
import {useRoute, useRouter} from "vue-router";
import Footer from "@/components/Footer/index.vue"
import FundBalance from "@/views/dashboard/accounting/fund_balance.vue";
import receivable from "@/views/dashboard/accounting/receivable.vue";
import ExpectedAvailableFunds from "@/views/dashboard/accounting/expected_available_funds.vue";
// 精简仪表盘：保留核心资金与应收可用资金模块

const {t} = useI18n()
const route: any = useRoute();
const router: any = useRouter();
const {proxy} = getCurrentInstance()!;


</script>
<style scoped lang="scss">
.app-container {
  min-height: 100%;
  padding: 20px 16px 32px;
  background: linear-gradient(135deg, rgba(91, 139, 255, 0.12), rgba(126, 27, 255, 0.18));
}

.dashboard {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.panel {
  width: 100%;
  padding: 12px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.25);
  box-shadow: 0 18px 46px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  transition: transform 0.2s ease, box-shadow 0.2s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 22px 56px rgba(0, 0, 0, 0.12);
  }
}

.panel-lg {
  min-height: 340px;
}

:deep(.el-card) {
  --el-card-border-radius: 14px;
  background: transparent;
}

/* 放大仪表盘内部字号，便于阅读 */
:deep(.el-card__body),
:deep(.panel),
:deep(.el-card) {
  font-size: 18px;
}
</style>
