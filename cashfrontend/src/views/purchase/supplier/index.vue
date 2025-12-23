<template>
  <div class="app-container">
    <el-card class="common-card query-box">
      <div class="queryForm">
        <el-form
          ref="queryRef"
          :model="queryParams"
          :inline="true"
          v-show="showSearch"
          label-width="90px"
        >
          <el-form-item label="供应商名称" prop="name">
            <el-input v-model="queryParams.name" placeholder="请输入名称" clearable @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="供应商编码" prop="code">
            <el-input v-model="queryParams.code" placeholder="请输入编码" clearable @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="联系人" prop="contactPerson">
            <el-input
              v-model="queryParams.contactPerson"
              placeholder="请输入联系人"
              clearable
              @keyup.enter="handleQuery"
            />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 140px">
              <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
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
        <el-button type="primary" @click="openAdd">新增供应商</el-button>
        <el-button type="danger" :disabled="ids.length === 0" @click="handleDelete">删除选中</el-button>
      </div>
      <el-table
        v-loading="loading"
        border
        :data="supplierList"
        @selection-change="handleSelectionChange"
        row-key="id"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="name" label="名称" min-width="160" :show-overflow-tooltip="true" />
        <el-table-column prop="code" label="编码" min-width="110" :show-overflow-tooltip="true" />
        <el-table-column prop="contactPerson" label="联系人" min-width="100" :show-overflow-tooltip="true" />
        <el-table-column prop="contactPhone" label="联系电话" min-width="130" :show-overflow-tooltip="true" />
        <el-table-column prop="contactEmail" label="邮箱" min-width="180" :show-overflow-tooltip="true" />
        <el-table-column prop="address" label="地址" min-width="180" :show-overflow-tooltip="true" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="180" :show-overflow-tooltip="true" />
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="720px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="供应商名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入供应商名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="供应商编码" prop="code">
              <el-input v-model="form.code" placeholder="请输入编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactPerson">
              <el-input v-model="form.contactPerson" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系邮箱" prop="contactEmail">
              <el-input v-model="form.contactEmail" placeholder="请输入联系邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="地址" prop="address">
              <el-input v-model="form.address" placeholder="请输入地址" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="税号" prop="taxNumber">
              <el-input v-model="form.taxNumber" placeholder="请输入税号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开户银行" prop="bankName">
              <el-input v-model="form.bankName" placeholder="请输入开户银行" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="银行账号" prop="bankAccount">
              <el-input v-model="form.bankAccount" placeholder="请输入银行账号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio :label="1">启用</el-radio>
                <el-radio :label="0">禁用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input type="textarea" v-model="form.remark" :rows="2" placeholder="请输入备注" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import modal from '@/plugins/modal'
import {
  addSupplier,
  deleteSuppliers,
  getSupplier,
  listSuppliers,
  updateSupplier,
} from '@/api/purchase/supplier'

const queryParams: any = reactive({
  current: 1,
  size: 10,
  name: '',
  code: '',
  contactPerson: '',
  status: undefined,
})

const statusOptions = [
  { label: '启用', value: 1 },
  { label: '禁用', value: 0 },
]

const supplierList: any = ref([])
const total = ref(0)
const loading = ref(false)
const showSearch = ref(true)
const ids: any = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const form: any = reactive({
  id: '',
  name: '',
  code: '',
  contactPerson: '',
  contactPhone: '',
  contactEmail: '',
  address: '',
  taxNumber: '',
  bankName: '',
  bankAccount: '',
  remark: '',
  status: 1,
})

const rules = {
  name: [{ required: true, message: '请输入供应商名称', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
}

function getList(): void {
  loading.value = true
  listSuppliers({ ...queryParams }).then((res: any) => {
    supplierList.value = res.data?.records || []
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
  queryParams.name = ''
  queryParams.code = ''
  queryParams.contactPerson = ''
  queryParams.status = undefined
  handleQuery()
}

function handleSelectionChange(selection: any[]): void {
  ids.value = selection.map((item: any) => item.id)
}

function resetForm(): void {
  formRef.value?.resetFields()
  Object.assign(form, {
    id: '',
    name: '',
    code: '',
    contactPerson: '',
    contactPhone: '',
    contactEmail: '',
    address: '',
    taxNumber: '',
    bankName: '',
    bankAccount: '',
    remark: '',
    status: 1,
  })
}

function openAdd(): void {
  resetForm()
  dialogTitle.value = '新增供应商'
  dialogVisible.value = true
}

function openEdit(row: any): void {
  resetForm()
  dialogTitle.value = '编辑供应商'
  const id = row.id
  if (!id) {
    Object.assign(form, row)
    dialogVisible.value = true
    return
  }
  getSupplier(id).then((res: any) => {
    Object.assign(form, res.data || {})
    dialogVisible.value = true
  })
}

function submitForm(): void {
  formRef.value?.validate((valid: boolean) => {
    if (!valid) return
    const payload = { ...form }
    const request = payload.id ? updateSupplier(payload) : addSupplier(payload)
    request.then((res: any) => {
      if (res.code === 0) {
        modal.msgSuccess('保存成功')
        dialogVisible.value = false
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
  modal.confirm('确认删除选中的供应商吗？').then(() => {
    return deleteSuppliers({ listIds: targetIds })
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

getList()
</script>

<style scoped lang="scss">
.btn-form {
  margin-bottom: 12px;
}
.common-card {
  margin-bottom: 12px;
}
</style>

