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
          <el-form-item label="发票编号" prop="invoiceNo">
            <el-input v-model="queryParams.invoiceNo" placeholder="请输入发票编号" clearable @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="客户名称" prop="customerName">
            <el-input
              v-model="queryParams.customerName"
              placeholder="请输入客户名称"
              clearable
              @keyup.enter="handleQuery"
            />
          </el-form-item>
          <el-form-item label="开票日期" prop="invoiceDateRange">
            <el-date-picker
              v-model="queryParams.invoiceDateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              style="width: 240px"
            />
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
        <el-button type="primary" @click="openAdd">新增发票</el-button>
        <el-button type="success" @click="toVoucher">入账</el-button>
        <el-button type="danger" :disabled="ids.length === 0" @click="handleDelete">删除选中</el-button>
      </div>
      <el-table
        v-loading="loading"
        border
        :data="invoiceList"
        row-key="id"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="invoiceNo" label="发票编号" min-width="150" :show-overflow-tooltip="true" />
        <el-table-column prop="customerName" label="客户" min-width="160" :show-overflow-tooltip="true" />
        <el-table-column prop="invoiceDate" label="开票日期" width="120" />
        <el-table-column prop="totalAmount" label="金额(不含税)" min-width="120" align="right" />
        <el-table-column prop="taxAmount" label="税额" min-width="100" align="right" />
        <el-table-column prop="amountWithTax" label="含税金额" min-width="120" align="right" />
        <el-table-column prop="remark" label="备注" min-width="160" :show-overflow-tooltip="true" />
        <el-table-column label="操作" fixed="right" width="140" align="center">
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
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" class="invoice-form">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="客户" prop="customerId">
              <el-select v-model="form.customerId" placeholder="请选择客户" filterable @change="syncCustomerName">
                <el-option v-for="item in customerOptions" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="客户名称" prop="customerName">
              <el-input v-model="form.customerName" placeholder="自动带入或手动填写" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="开票日期" prop="invoiceDate">
              <el-date-picker
                v-model="form.invoiceDate"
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
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input type="textarea" v-model="form.remark" :rows="2" placeholder="请输入备注" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider>发票明细</el-divider>
        <el-table :data="form.items" border size="small" class="item-table">
          <el-table-column label="#" type="index" width="50" />
          <el-table-column label="描述" min-width="160">
            <template #default="{ row }">
              <el-input v-model="row.description" placeholder="必填" @change="() => recalcRow(row)" />
            </template>
          </el-table-column>
          <el-table-column label="收入科目" min-width="200">
            <template #default="{ row }">
              <el-select
                v-model="row.revenueSubjectId"
                filterable
                clearable
                placeholder="选择收入科目"
                style="width: 100%"
                @change="(val) => syncRevenueSubject(row, val)"
              >
                <el-option
                  v-for="item in subjectOptions"
                  :key="item.id"
                  :label="item.label"
                  :value="item.id"
                />
              </el-select>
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
import { fetchAllCustomers } from '@/api/sales/customer'
import {
  addInvoice,
  deleteInvoices,
  getInvoice,
  listInvoices,
  updateInvoice,
} from '@/api/sales/invoice'
import { getTree as getSubjectTree } from '@/api/system/standard/standard-subject'
import useBookStore from '@/store/modules/bookStore'

const router = useRouter()
const bookStore = useBookStore()

const queryParams: any = reactive({
  current: 1,
  size: 10,
  invoiceNo: '',
  customerName: '',
  invoiceDateRange: [],
})

const invoiceList: any = ref([])
const total = ref(0)
const loading = ref(false)
const showSearch = ref(true)
const ids: any = ref([])

const customerOptions: any = ref([])
const subjectOptions: any = ref([])

const drawerVisible = ref(false)
const drawerTitle = ref('新增发票')
const formRef = ref()
const form: any = reactive({
  id: '',
  customerId: '',
  customerName: '',
  invoiceDate: '',
  currency: 'CNY',
  remark: '',
  totalAmount: 0,
  taxAmount: 0,
  amountWithTax: 0,
  items: [
    {
      itemNo: 1,
      description: '',
      revenueSubjectId: '',
      revenueSubjectName: '',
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
  customerId: [{ required: true, message: '请选择客户', trigger: 'change' }],
  customerName: [{ required: true, message: '请输入客户名称', trigger: 'blur' }],
  invoiceDate: [{ required: true, message: '请选择开票日期', trigger: 'change' }],
}

function getList(): void {
  loading.value = true
  const params: any = { ...queryParams }
  if (params.invoiceDateRange?.length === 2) {
    params.invoiceDateStart = params.invoiceDateRange[0]
    params.invoiceDateEnd = params.invoiceDateRange[1]
  }
  delete params.invoiceDateRange
  listInvoices(params).then((res: any) => {
    invoiceList.value = res.data?.records || []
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
  queryParams.invoiceNo = ''
  queryParams.customerName = ''
  queryParams.invoiceDateRange = []
  handleQuery()
}

function handleSelectionChange(selection: any[]): void {
  ids.value = selection.map((item: any) => item.id)
}

function resetForm(): void {
  formRef.value?.resetFields()
  Object.assign(form, {
    id: '',
    customerId: '',
    customerName: '',
    invoiceDate: '',
    currency: 'CNY',
    remark: '',
    totalAmount: 0,
    taxAmount: 0,
    amountWithTax: 0,
    items: [
      {
        itemNo: 1,
        description: '',
        revenueSubjectId: '',
        revenueSubjectName: '',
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

function syncCustomerName(val: string): void {
  const matched = customerOptions.value.find((item: any) => item.id === val)
  if (matched) {
    form.customerName = matched.name
  }
}

function syncRevenueSubject(row: any, val: string): void {
  const matched = subjectOptions.value.find((item: any) => item.id === val)
  row.revenueSubjectName = matched ? matched.label : ''
}

function loadSubjects(): void {
  if (!bookStore.bookId) return
  getSubjectTree({ bookId: bookStore.bookId }).then((res: any) => {
    const flatten = (nodes: any[] = [], acc: any[] = []): any[] => {
      nodes.forEach((n: any) => {
        acc.push({ id: n.id, label: `${n.code || ''}${n.code ? ' - ' : ''}${n.name || n.label || ''}` })
        if (n.children && n.children.length) {
          flatten(n.children, acc)
        }
      })
      return acc
    }
    subjectOptions.value = flatten(res.data || [])
  })
}

function addItem(): void {
  form.items.push({
    itemNo: form.items.length + 1,
    description: '',
    revenueSubjectId: '',
    revenueSubjectName: '',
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
  drawerTitle.value = '新增发票'
  drawerVisible.value = true
}

function openEdit(row: any): void {
  resetForm()
  drawerTitle.value = '编辑发票'
  getInvoice(row.id).then((res: any) => {
    const data = res.data || {}
    Object.assign(form, data)
    if (!data.items || !data.items.length) {
      form.items = [
        {
          itemNo: 1,
          description: '',
          revenueSubjectId: '',
          revenueSubjectName: '',
          quantity: 1,
          unitPrice: 0,
          amount: 0,
          taxRate: 13,
          taxAmount: 0,
          amountWithTax: 0,
          remark: '',
        },
      ]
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
  const invalid = form.items.find((item: any) => !item.description || item.quantity === undefined || item.unitPrice === undefined)
  if (invalid) {
    modal.msgWarning('请完善明细的描述、数量和单价')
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
    const request = payload.id ? updateInvoice(payload) : addInvoice(payload)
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
  modal.confirm('确认删除选中的发票吗？').then(() => {
    return deleteInvoices({ listIds: targetIds })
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

function loadCustomers(): void {
  fetchAllCustomers().then((res: any) => {
    customerOptions.value = res.data || []
  })
}

function toVoucher(): void {
  router.push({ path: '/voucher/voucher-edit' })
}

loadCustomers()
loadSubjects()
getList()
</script>

<style scoped lang="scss">
.btn-form {
  margin-bottom: 12px;
}
.common-card {
  margin-bottom: 12px;
}
.invoice-form {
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

