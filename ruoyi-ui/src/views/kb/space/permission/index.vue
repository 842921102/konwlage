<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="100px">
      <el-form-item label="知识空间ID" prop="spaceId">
        <el-input v-model="queryParams.spaceId" placeholder="知识空间ID" clearable @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['kb:space:permission']">配置权限</el-button></el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"/>
    </el-row>
    <el-table v-loading="loading" :data="spacePermissionList">
      <el-table-column label="编号" prop="id" width="80" align="center"/>
      <el-table-column label="知识空间ID" prop="spaceId" align="center" width="110"/>
      <el-table-column label="授权类型" prop="permissionType" align="center" width="100">
        <template slot-scope="scope">{{ typeLabel(scope.row.permissionType) }}</template>
      </el-table-column>
      <el-table-column label="授权对象ID" prop="targetId" align="center" width="110"/>
      <el-table-column label="可查看" prop="canView" align="center" width="80"/>
      <el-table-column label="可提问" prop="canAsk" align="center" width="80"/>
      <el-table-column label="可上传" prop="canUpload" align="center" width="80"/>
      <el-table-column label="可管理" prop="canManage" align="center" width="80"/>
      <el-table-column label="操作" align="center" width="100">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['kb:space:permission']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog title="知识空间权限配置" :visible.sync="open" width="720px" append-to-body>
      <el-form label-width="110px">
        <el-form-item label="知识空间ID"><el-input v-model="form.spaceId" placeholder="请输入知识空间 ID"/></el-form-item>
        <el-form-item label="授权规则">
          <div v-for="(item, idx) in form.targets" :key="idx" class="perm-row">
            <el-select v-model="item.permissionType" placeholder="类型" style="width:120px;margin-right:8px">
              <el-option label="所有人" value="all"/>
              <el-option label="部门" value="dept"/>
              <el-option label="角色" value="role"/>
              <el-option label="用户" value="user"/>
            </el-select>
            <treeselect v-if="item.permissionType === 'dept'" v-model="item.targetId" :options="deptOptions" :normalizer="deptNormalizer" placeholder="部门" style="width:180px;display:inline-block;vertical-align:middle;margin-right:8px"/>
            <el-select v-else-if="item.permissionType === 'role'" v-model="item.targetId" filterable placeholder="角色" style="width:180px;margin-right:8px">
              <el-option v-for="r in roleOptions" :key="r.roleId" :label="r.roleName" :value="r.roleId"/>
            </el-select>
            <el-select v-else-if="item.permissionType === 'user'" v-model="item.targetId" filterable placeholder="用户" style="width:180px;margin-right:8px">
              <el-option v-for="u in userOptions" :key="u.userId" :label="u.nickName" :value="u.userId"/>
            </el-select>
            <el-checkbox v-model="item.canView" true-label="1" false-label="0">查看</el-checkbox>
            <el-checkbox v-model="item.canAsk" true-label="1" false-label="0">提问</el-checkbox>
            <el-checkbox v-model="item.canUpload" true-label="1" false-label="0">上传</el-checkbox>
            <el-checkbox v-model="item.canManage" true-label="1" false-label="0">管理</el-checkbox>
            <el-button type="text" icon="el-icon-delete" @click="form.targets.splice(idx, 1)"/>
          </div>
          <el-button type="text" icon="el-icon-plus" @click="addTarget">添加授权</el-button>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button type="primary" @click="submitForm">保存</el-button>
        <el-button @click="open = false">取消</el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script>
import { listspacePermission } from '@/api/kb/space/permission'
import { saveSpacePermissions, deleteSpacePermission } from '@/api/kb/permission'
import { deptTreeSelect, listUser } from '@/api/system/user'
import { listRole } from '@/api/system/role'
import Treeselect from '@riophae/vue-treeselect'
import '@riophae/vue-treeselect/dist/vue-treeselect.css'

export default {
  name: 'KbSpacePermission',
  components: { Treeselect },
  data() {
    return {
      loading: false, showSearch: true, spacePermissionList: [], open: false,
      queryParams: { spaceId: undefined },
      form: { spaceId: '', targets: [] },
      deptOptions: [], roleOptions: [], userOptions: []
    }
  },
  created() {
    this.loadOptions()
    if (this.$route.query.spaceId) {
      this.queryParams.spaceId = this.$route.query.spaceId
      this.getList()
    }
  },
  methods: {
    typeLabel(t) {
      return { all: '所有人', dept: '部门', role: '角色', user: '用户' }[t] || t
    },
    deptNormalizer(node) {
      return { id: node.id, label: node.label, children: node.children }
    },
    loadOptions() {
      deptTreeSelect().then(res => { this.deptOptions = res.data || [] })
      listRole({ pageNum: 1, pageSize: 200 }).then(res => { this.roleOptions = res.rows || [] })
      listUser({ pageNum: 1, pageSize: 500 }).then(res => { this.userOptions = res.rows || [] })
    },
    getList() {
      if (!this.queryParams.spaceId) {
        this.spacePermissionList = []
        return
      }
      this.loading = true
      listspacePermission({ spaceId: this.queryParams.spaceId, pageNum: 1, pageSize: 200 }).then(res => {
        this.spacePermissionList = res.rows || []
        this.loading = false
      })
    },
    handleQuery() { this.getList() },
    resetQuery() { this.queryParams = { spaceId: undefined }; this.spacePermissionList = [] },
    defaultTarget() {
      return { permissionType: 'dept', targetId: null, canView: '1', canAsk: '1', canUpload: '0', canManage: '0' }
    },
    addTarget() { this.form.targets.push(this.defaultTarget()) },
    handleAdd() {
      this.form = { spaceId: this.queryParams.spaceId || '', targets: [this.defaultTarget()] }
      this.open = true
    },
    submitForm() {
      if (!this.form.spaceId) {
        this.$modal.msgWarning('请填写知识空间 ID')
        return
      }
      saveSpacePermissions(this.form.spaceId, { targets: this.form.targets }).then(() => {
        this.$modal.msgSuccess('保存成功')
        this.open = false
        this.queryParams.spaceId = this.form.spaceId
        this.getList()
      })
    },
    handleDelete(row) {
      this.$modal.confirm('确认删除该授权？').then(() => {
        return deleteSpacePermission(row.spaceId, row.id)
      }).then(() => {
        this.$modal.msgSuccess('已删除')
        this.getList()
      }).catch(() => {})
    }
  }
}
</script>
<style scoped>
.perm-row { margin-bottom: 10px; display: flex; flex-wrap: wrap; align-items: center; gap: 6px; }
</style>
