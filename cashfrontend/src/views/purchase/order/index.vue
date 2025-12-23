<template>
  <div class="app-container">
    <el-card class="common-card query-box">
      <div class="queryForm">
        <el-form
          ref="queryRef"
          :inline="true"
          :model="queryParams"
          v-show="showSearch"
          label-width="90px"
        >
          <el-form-item label="订单编号" prop="orderNo">
            <el-input v-model="queryParams.orderNo" placeholder="请输入订单编号" clearable @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="供应商" prop="supplierName">
            <el-input
              v-model="queryParams.supplierName"
              placeholder="供应商名称"
              clearable
              @keyup.enter="handleQuery"
            />
          </el-form-item>
          <el-form-item label="订单日期" prop="orderDateRange">
            <el-date-picker
              v-model="queryParams.orderDateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              style="width: 240px"
            />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 140px">
              <el-option v-for="item in orderStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleQuery">查询</el-button>
            <el-button @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <el-card class="common-card">
      <div class="btn-form">
        <el-button type="primary" @click="openAdd">新增采购订单</el-button>
        <el-button type="success" @click="toVoucher">入账</el-button>
        <el-button type="danger" :disabled="ids.length === 0" @click="handleDelete">删除选中</el-button>
      </div>
      <el-table
        v-loading="loading"
        border
        :data="orderList"
        row-key="id"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="orderNo" label="订单编号" min-width="150" :show-overflow-tooltip="true" />
        <el-table-column prop="supplierName" label="供应商" min-width="160" :show-overflow-tooltip="true" />
        <el-table-column prop="orderDate" label="订单日期" width="120" />
        <el-table-column prop="expectedDate" label="预计到货" width="120" />
        <el-table-column prop="totalAmount" label="金额(不含税)" min-width="120" align="right" />
        <el-table-column prop="taxAmount" label="税额" min-width="100" align="right" />
        <el-table-column prop="amountWithTax" label="含税金额" min-width="120" align="right" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag size="small" :type="statusTag(scope.row.status)">
              {{ statusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="160" :show-overflow-tooltip="true" />
        <el-table-column label="操作" fixed="right" width="150" align="center">
          <template #default="scope">
            <el-button link type="primary" @click="openEdit(scope.row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.current"
        v-model:limit="queryParams.size"
        @pagination="getList"
      />
    </el-card>

    <el-drawer v-model="drawerVisible" :title="drawerTitle" size="75%" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" class="order-form">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="供应商" prop="supplierId">
              <el-select v-model="form.supplierId" placeholder="请选择供应商" filterable @change="syncSupplierName">
                <el-option v-for="item in supplierOptions" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="供应商名称" prop="supplierName">
              <el-input v-model="form.supplierName" placeholder="自动带入或手动填写" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="订单日期" prop="orderDate">
              <el-date-picker
                v-model="form.orderDate"
                type="date"
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="预计到货" prop="expectedDate">
              <el-date-picker
                v-model="form.expectedDate"
                type="date"
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="币种" prop="currency">
              <el-input v-model="form.currency" placeholder="例如：CNY" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="订单状态" prop="status">
              <el-select v-model="form.status" placeholder="选择状态">
                <el-option v-for="item in orderStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="付款方式" prop="paymentMethod">
              <el-input v-model="form.paymentMethod" placeholder="银行转账/现金等" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="付款条件" prop="paymentTerm">
              <el-input v-model="form.paymentTerm" placeholder="如：货到付款" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="交货地址" prop="deliveryAddress">
              <el-input v-model="form.deliveryAddress" placeholder="请输入交货地址" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input type="textarea" v-model="form.remark" :rows="2" placeholder="请输入备注" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider>订单明细</el-divider>
        <el-table :data="form.items" border size="small" class="item-table">
          <el-table-column label="#" type="index" width="50" />
          <el-table-column label="商品名称" min-width="160">
            <template #default="{ row }">
              <el-input v-model="row.productName" placeholder="必填" @change="() => recalcRow(row)" />
            </template>
          </el-table-column>
          <el-table-column label="商品编码" min-width="120">
            <template #default="{ row }">
              <el-input v-model="row.productCode" placeholder="可选" />
            </template>
          </el-table-column>
          <el-table-column label="规格型号" min-width="140">
            <template #default="{ row }">
              <el-input v-model="row.specification" placeholder="可选" />
            </template>
          </el-table-column>
          <el-table-column label="单位" width="90">
            <template #default="{ row }">
              <el-input v-model="row.unit" placeholder="单位" />
            </template>
          </el-table-column>
          <el-table-column label="数量" width="120" align="right">
            <template #default="{ row }">
              <el-input-number
                v-model="row.quantity"
                :min="0"
                :precision="2"
                :step="1"
                @change="() => recalcRow(row)"
              />
            </template>
          </el-table-column>
          <el-table-column label="单价" width="120" align="right">
            <template #default="{ row }">
              <el-input-number
                v-model="row.unitPrice"
                :min="0"
                :precision="2"
                :step="1"
                @change="() => recalcRow(row)"
              />
            </template>
          </el-table-column>
          <el-table-column label="金额" width="130" align="right">
            <template #default="{ row }">
              <el-input v-model="row.amount" readonly />
            </template>
          </el-table-column>
          <el-table-column label="税率(%)" width="110" align="right">
            <template #default="{ row }">
              <el-input-number
                v-model="row.taxRate"
                :min="0"
                :precision="2"
                :step="1"
                @change="() => recalcRow(row)"
              />
            </template>
          </el-table-column>
          <el-table-column label="税额" width="120" align="right">
            <template #default="{ row }">
              <el-input v-model="row.taxAmount" readonly />
            </template>
          </el-table-column>
          <el-table-column label="含税金额" width="140" align="right">
            <template #default="{ row }">
              <el-input v-model="row.amountWithTax" readonly />
            </template>
          </el-table-column>
          <el-table-column label="备注" min-width="140">
            <template #default="{ row }">
              <el-input v-model="row.remark" placeholder="备注" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="90" fixed="right" align="center">
            <template #default="{ $index }">
              <el-button link type="danger" @click="removeItem($index)" :disabled="form.items.length === 1">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="item-toolbar">
          <el-button type="primary" link @click="addItem">新增行</el-button>
          <div class="summary">
            <span>不含税金额：{{ form.totalAmount }}</span>
            <span>税额：{{ form.taxAmount }}</span>
            <span>含税金额：{{ form.amountWithTax }}</span>
          </div>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="drawerVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">保存</el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import modal from '@/plugins/modal'
import { fetchAllSuppliers } from '@/api/purchase/supplier'
import {
  addPurchaseOrder,
  deletePurchaseOrders,
  getPurchaseOrder,
  listPurchaseOrders,
  updatePurchaseOrder,
} from '@/api/purchase/order'

const router = useRouter()

const queryParams: any = reactive({
  current: 1,
  size: 10,
  orderNo: '',
  supplierName: '',
  status: undefined,
  orderDateRange: [],
})

const orderStatusOptions = [
  { label: '草稿', value: 0 },
  { label: '已提交', value: 1 },
  { label: '已审核', value: 2 },
  { label: '已发货', value: 3 },
  { label: '已完成', value: 4 },
  { label: '已取消', value: 5 },
]

const orderList: any = ref([])
const total = ref(0)
const loading = ref(false)
const showSearch = ref(true)
const ids: any = ref([])

const supplierOptions: any = ref([])

const drawerVisible = ref(false)
const drawerTitle = ref('新增采购订单')
const formRef = ref()
const form: any = reactive({
  id: '',
  supplierId: '',
  supplierName: '',
  orderDate: '',
  expectedDate: '',
  currency: 'CNY',
  paymentMethod: '',
  paymentTerm: '',
  deliveryAddress: '',
  remark: '',
  status: 0,
  totalAmount: 0,
  taxAmount: 0,
  amountWithTax: 0,
  items: [
    {
      itemNo: 1,
      productName: '',
      productCode: '',
      specification: '',
      unit: '',
      quantity: 1,
      unitPrice: 0,
      amount: 0,
      taxRate: 13,
      taxAmount: 0,
      amountWithTax: 0,
      remark: '',
    },
  ],
})

const rules: any = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  supplierName: [{ required: true, message: '请输入供应商名称', trigger: 'blur' }],
  orderDate: [{ required: true, message: '请选择订单日期', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
}

function statusLabel(status: number): string {
  return orderStatusOptions.find((item) => item.value === status)?.label || '-'
}

function statusTag(status: number): string {
  if (status === 0) return 'info'
  if (status === 4) return 'success'
  if (status === 5) return 'danger'
  return 'warning'
}

function getList(): void {
  loading.value = true
  const params: any = { ...queryParams }
  if (params.orderDateRange?.length === 2) {
    params.orderDateStart = params.orderDateRange[0]
    params.orderDateEnd = params.orderDateRange[1]
  }
  delete params.orderDateRange
  listPurchaseOrders(params).then((res: any) => {
    orderList.value = res.data?.records || []
    total.value = res.data?.total || 0
  }).finally(() => {
    loading.value = false
  })
}

function handleQuery(): void {
  queryParams.current = 1
  getList()
}

function resetQuery(): void {
  queryParams.orderNo = ''
  queryParams.supplierName = ''
  queryParams.status = undefined
  queryParams.orderDateRange = []
  handleQuery()
}

function handleSelectionChange(selection: any[]): void {
  ids.value = selection.map((item) => item.id)
}

function resetForm(): void {
  formRef.value?.resetFields()
  Object.assign(form, {
    id: '',
    supplierId: '',
    supplierName: '',
    orderDate: '',
    expectedDate: '',
    currency: 'CNY',
    paymentMethod: '',
    paymentTerm: '',
    deliveryAddress: '',
    remark: '',
    status: 0,
    totalAmount: 0,
    taxAmount: 0,
    amountWithTax: 0,
    items: [
      {
        itemNo: 1,
        productName: '',
        productCode: '',
        specification: '',
        unit: '',
        quantity: 1,
        unitPrice: 0,
        amount: 0,
        taxRate: 13,
        taxAmount: 0,
        amountWithTax: 0,
        remark: '',
      },
    ],
  })
}

function syncSupplierName(val: string): void {
  const matched = supplierOptions.value.find((item: any) => item.id === val)
  if (matched) {
    form.supplierName = matched.name
  }
}

function addItem(): void {
  form.items.push({
    itemNo: form.items.length + 1,
    productName: '',
    productCode: '',
    specification: '',
    unit: '',
    quantity: 1,
    unitPrice: 0,
    amount: 0,
    taxRate: 13,
    taxAmount: 0,
    amountWithTax: 0,
    remark: '',
  })
}

function removeItem(index: number): void {
  if (form.items.length === 1) return
  form.items.splice(index, 1)
  form.items.forEach((item: any, idx: number) => {
    item.itemNo = idx + 1
  })
  recalcTotals()
}

function recalcRow(row: any): void {
  const qty = Number(row.quantity) || 0
  const price = Number(row.unitPrice) || 0
  const rate = Number(row.taxRate) || 0
  row.amount = Number((qty * price).toFixed(2))
  row.taxAmount = Number((row.amount * rate / 100).toFixed(2))
  row.amountWithTax = Number((row.amount + row.taxAmount).toFixed(2))
  recalcTotals()
}

function recalcTotals(): void {
  const totalAmount = form.items.reduce((sum: number, item: any) => sum + Number(item.amount || 0), 0)
  const taxAmount = form.items.reduce((sum: number, item: any) => sum + Number(item.taxAmount || 0), 0)
  form.totalAmount = Number(totalAmount.toFixed(2))
  form.taxAmount = Number(taxAmount.toFixed(2))
  form.amountWithTax = Number((form.totalAmount + form.taxAmount).toFixed(2))
}

function openAdd(): void {
  resetForm()
  drawerTitle.value = '新增采购订单'
  drawerVisible.value = true
}

function openEdit(row: any): void {
  resetForm()
  drawerTitle.value = '编辑采购订单'
  getPurchaseOrder(row.id).then((res: any) => {
    const data = res.data || {}
    Object.assign(form, data)
    if (!data.items || !data.items.length) {
      form.items = [{
        itemNo: 1,
        productName: '',
        productCode: '',
        specification: '',
        unit: '',
        quantity: 1,
        unitPrice: 0,
        amount: 0,
        taxRate: 13,
        taxAmount: 0,
        amountWithTax: 0,
        remark: '',
      }]
    }
    form.items.forEach((item: any) => recalcRow(item))
    drawerVisible.value = true
  })
}

function validateItems(): boolean {
  if (!form.items || form.items.length === 0) {
    modal.msgWarning('请至少添加一条明细')
    return false
  }
  const invalid = form.items.find((item: any) => !item.productName || item.quantity === undefined || item.unitPrice === undefined)
  if (invalid) {
    modal.msgWarning('请完善明细的商品名称、数量和单价')
    return false
  }
  return true
}

function submitForm(): void {
  if (!validateItems()) return
  formRef.value?.validate((valid: boolean) => {
    if (!valid) return
    const payload = {
      ...form,
      items: form.items.map((item: any, index: number) => ({
        ...item,
        itemNo: index + 1,
      })),
    }
    recalcTotals()
    payload.totalAmount = form.totalAmount
    payload.taxAmount = form.taxAmount
    payload.amountWithTax = form.amountWithTax
    const request = payload.id ? updatePurchaseOrder(payload) : addPurchaseOrder(payload)
    request.then((res: any) => {
      if (res.code === 0) {
        modal.msgSuccess('保存成功')
        drawerVisible.value = false
        getList()
      } else {
        modal.msgError(res.message || '操作失败')
      }
    })
  })
}

function handleDelete(row?: any): void {
  const targetIds = row?.id ? [row.id] : ids.value
  if (!targetIds || targetIds.length === 0) {
    modal.msgWarning('请先选择要删除的记录')
    return
  }
  modal.confirm('确认删除选中的订单吗？').then(() => {
    return deletePurchaseOrders({ listIds: targetIds })
  }).then((res: any) => {
    if (res.code === 0) {
      modal.msgSuccess('删除成功')
      getList()
    } else {
      modal.msgError(res.message || '删除失败')
    }
  }).catch(() => {
  })
}

function loadSuppliers(): void {
  fetchAllSuppliers().then((res: any) => {
    supplierOptions.value = res.data || []
  })
}

function toVoucher(): void {
  router.push({ path: '/voucher/voucher-edit' })
}

loadSuppliers()
getList()
</script>

<style scoped lang="scss">
.btn-form {
  margin-bottom: 12px;
}
.common-card {
  margin-bottom: 12px;
}
.order-form {
  padding-right: 12px;
}
.item-table {
  margin-bottom: 8px;
}
.item-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 2px;
  color: #606266;
}
.item-toolbar .summary span {
  margin-left: 16px;
}
</style>

