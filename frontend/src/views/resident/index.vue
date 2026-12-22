<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div class="page-title">居民健康档案<span class="page-subtitle">辖区居民电子档案统一管理</span></div>
        <el-button v-if="canEdit" type="primary" :icon="Plus" @click="openCreate">新建档案</el-button>
      </div>

      <div class="search-bar">
        <el-input v-model="query.keyword" placeholder="姓名 / 档案编号 / 身份证 / 电话" clearable @keyup.enter="search" />
        <el-select v-model="query.gender" placeholder="性别" clearable>
          <el-option v-for="item in GENDER_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-input v-model="query.healthTag" placeholder="健康标签" clearable @keyup.enter="search" />
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button :icon="Refresh" @click="reset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="archiveNo" label="档案编号" width="145" />
        <el-table-column prop="name" label="姓名" width="100">
          <template #default="{ row }">
            <el-link type="primary" @click="goDetail(row)">{{ row.name }}</el-link>
          </template>
        </el-table-column>
        <el-table-column label="性别" width="70">
          <template #default="{ row }">{{ genderText(row.gender) }}</template>
        </el-table-column>
        <el-table-column label="年龄" width="70">
          <template #default="{ row }">{{ calcAge(row.birthDate) }}</template>
        </el-table-column>
        <el-table-column label="身份证号" width="180">
          <template #default="{ row }">{{ maskIdCard(row.idCard) }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column prop="address" label="现住址" min-width="200" show-overflow-tooltip />
        <el-table-column label="健康标签" min-width="160">
          <template #default="{ row }">
            <div class="tag-group">
              <el-tag v-for="tag in splitTags(row.healthTags)" :key="tag" size="small" effect="plain">{{ tag }}</el-tag>
              <span v-if="!splitTags(row.healthTags).length" class="muted">-</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="建档时间" width="110">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="goDetail(row)">详情</el-button>
            <el-button v-if="canEdit" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="canEdit" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="query.current"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="load"
          @current-change="load"
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑居民档案' : '新建居民档案'" width="760px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" placeholder="请输入居民姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="form.gender">
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期" prop="birthDate">
              <el-date-picker v-model="form.birthDate" type="date" value-format="YYYY-MM-DD" placeholder="选择出生日期" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="form.idCard" placeholder="18 位身份证号" maxlength="18" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="11 位手机号" maxlength="11" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="健康标签">
              <el-select v-model="tags" multiple filterable allow-create default-first-option placeholder="选择或输入标签" style="width: 100%">
                <el-option v-for="tag in TAG_SUGGESTIONS" :key="tag" :label="tag" :value="tag" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="现住址" prop="address">
              <el-input v-model="form.address" placeholder="请输入现住址" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="既往史">
              <el-input v-model="form.pastHistory" type="textarea" :rows="3" placeholder="既往疾病史、用药情况" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="家族史">
              <el-input v-model="form.familyHistory" type="textarea" :rows="3" placeholder="直系亲属疾病史" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="其他需要说明的信息" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { pageResidents, createResident, updateResident, deleteResident } from '@/api/resident'
import { useUserStore } from '@/stores/user'
import { calcAge, formatDate, genderText, maskIdCard, splitTags } from '@/utils/format'
import { GENDER_OPTIONS } from '@/utils/options'

const TAG_SUGGESTIONS = ['高血压', '糖尿病', '冠心病', '血脂异常', '肥胖', '老年人', '孕产妇', '儿童']

const router = useRouter()
const userStore = useUserStore()
const canEdit = computed(() => ['ADMIN', 'DOCTOR'].includes(userStore.roleCode))

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, keyword: '', gender: null, healthTag: '' })

const dialogVisible = ref(false)
const formRef = ref()
const tags = ref([])
const emptyForm = () => ({
  id: null,
  name: '',
  gender: 1,
  birthDate: '',
  idCard: '',
  phone: '',
  address: '',
  pastHistory: '',
  familyHistory: '',
  healthTags: '',
  remark: ''
})
const form = reactive(emptyForm())

const rules = {
  name: [{ required: true, message: '请输入居民姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  idCard: [
    { pattern: /(^\d{15}$)|(^\d{17}[0-9Xx]$)/, message: '身份证号格式不正确', trigger: 'blur' }
  ]
}

async function load() {
  loading.value = true
  try {
    const res = await pageResidents({
      current: query.current,
      size: query.size,
      keyword: query.keyword || undefined,
      gender: query.gender || undefined,
      healthTag: query.healthTag || undefined
    })
    list.value = res.data.records || []
    total.value = Number(res.data.total || 0)
  } finally {
    loading.value = false
  }
}

function search() {
  query.current = 1
  load()
}

function reset() {
  query.keyword = ''
  query.gender = null
  query.healthTag = ''
  query.current = 1
  load()
}

function resetForm(data) {
  Object.assign(form, emptyForm(), data || {})
  tags.value = splitTags(form.healthTags)
}

function openCreate() {
  resetForm()
  dialogVisible.value = true
}

function openEdit(row) {
  resetForm(row)
  dialogVisible.value = true
}

async function submit() {
  await formRef.value.validate()
  form.healthTags = tags.value.join(',')
  saving.value = true
  try {
    if (form.id) {
      await updateResident(form.id, form)
      ElMessage.success('档案已更新')
    } else {
      await createResident(form)
      ElMessage.success('建档成功')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

function remove(row) {
  ElMessageBox.confirm(`确认删除居民「${row.name}」的健康档案？`, '删除确认', { type: 'warning' })
    .then(async () => {
      await deleteResident(row.id)
      ElMessage.success('删除成功')
      load()
    })
    .catch(() => {})
}

function goDetail(row) {
  router.push(`/residents/${row.id}`)
}

onMounted(load)
</script>
