#!/usr/bin/env python3
# -*- coding: utf-8 -*-
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "scripts"))
from generate_kb_project import ENTITIES, write, KB_JAVA, UI_VIEWS

FIELD_LABELS = {
    "spaceName": "\u7a7a\u95f4\u540d\u79f0", "spaceCode": "\u7a7a\u95f4\u7f16\u7801", "spaceDesc": "\u7a7a\u95f4\u63cf\u8ff0",
    "categoryId": "\u5206\u7c7bID", "ownerUserId": "\u8d1f\u8d23\u4ebaID", "visibleScope": "\u53ef\u89c1\u8303\u56f4",
    "difyDatasetId": "Dify\u77e5\u8bc6\u5e93ID", "status": "\u72b6\u6001", "sortOrder": "\u6392\u5e8f",
    "parentId": "\u7236\u7ea7ID", "categoryName": "\u5206\u7c7b\u540d\u79f0", "categoryCode": "\u5206\u7c7b\u7f16\u7801",
    "spaceId": "\u77e5\u8bc6\u7a7a\u95f4ID", "permissionType": "\u6388\u6743\u7c7b\u578b", "targetId": "\u6388\u6743\u5bf9\u8c61ID",
    "canView": "\u53ef\u67e5\u770b", "canAsk": "\u53ef\u63d0\u95ee", "canUpload": "\u53ef\u4e0a\u4f20", "canManage": "\u53ef\u7ba1\u7406",
    "docName": "\u6587\u6863\u540d\u79f0", "docType": "\u6587\u6863\u7c7b\u578b", "fileUrl": "\u6587\u4ef6\u5730\u5740",
    "fileSize": "\u6587\u4ef6\u5927\u5c0f", "fileHash": "\u6587\u4ef6Hash", "versionNo": "\u7248\u672c\u53f7",
    "tags": "\u6807\u7b7e", "parseStatus": "\u89e3\u6790\u72b6\u6001", "publishStatus": "\u53d1\u5e03\u72b6\u6001", "failReason": "\u5931\u8d25\u539f\u56e0",
    "tagName": "\u6807\u7b7e\u540d\u79f0", "tagCode": "\u6807\u7b7e\u7f16\u7801", "color": "\u6807\u7b7e\u989c\u8272",
    "documentId": "\u6587\u6863ID", "taskStatus": "\u4efb\u52a1\u72b6\u6001", "progress": "\u8fdb\u5ea6", "difyTaskId": "Dify\u4efb\u52a1ID",
    "auditUserId": "\u5ba1\u6838\u4ebaID", "auditComment": "\u5ba1\u6838\u610f\u89c1",
    "sessionId": "\u4f1a\u8bddID", "userId": "\u7528\u6237ID", "questionContent": "\u95ee\u9898\u5185\u5bb9",
    "answerContent": "\u56de\u7b54\u5185\u5bb9", "difyMessageId": "Dify\u6d88\u606fID", "hitKnowledge": "\u547d\u4e2d\u77e5\u8bc6\u5e93",
    "hasReference": "\u6709\u5f15\u7528\u6765\u6e90", "feedbackStatus": "\u53cd\u9988\u72b6\u6001",
    "sessionTitle": "\u4f1a\u8bdd\u6807\u9898", "difyConversationId": "Dify\u4f1a\u8bddID", "messageCount": "\u6d88\u606f\u6570\u91cf",
    "messageId": "\u6d88\u606fID", "documentName": "\u6587\u6863\u540d\u79f0", "quoteContent": "\u5f15\u7528\u7247\u6bb5",
    "score": "\u5339\u914d\u5206\u6570", "pageNo": "\u9875\u7801", "sectionTitle": "\u7ae0\u8282\u6807\u9898", "difySegmentId": "Dify\u7247\u6bb5ID",
    "issueTitle": "\u95ee\u9898\u6807\u9898", "issueContent": "\u95ee\u9898\u5185\u5bb9", "sourceType": "\u6765\u6e90\u7c7b\u578b",
    "sourceId": "\u6765\u6e90ID", "priority": "\u4f18\u5148\u7ea7", "handleResult": "\u5904\u7406\u7ed3\u679c", "relatedDocumentId": "\u5173\u8054\u6587\u6863ID",
    "question": "\u6807\u51c6\u95ee\u9898", "answer": "\u6807\u51c6\u7b54\u6848",
    "providerName": "\u4f9b\u5e94\u5546\u540d\u79f0", "providerCode": "\u4f9b\u5e94\u5546\u7f16\u7801", "providerType": "\u4f9b\u5e94\u5546\u7c7b\u578b",
    "apiBaseUrl": "API\u5730\u5740", "apiKey": "API Key",
    "providerId": "\u4f9b\u5e94\u5546ID", "modelName": "\u6a21\u578b\u540d\u79f0", "modelCode": "\u6a21\u578b\u7f16\u7801",
    "modelType": "\u6a21\u578b\u7c7b\u578b", "isDefault": "\u662f\u5426\u9ed8\u8ba4", "contextLength": "\u4e0a\u4e0b\u6587\u957f\u5ea6", "temperature": "\u6e29\u5ea6",
    "difyBaseUrl": "Dify\u5730\u5740", "appId": "\u5e94\u7528ID", "datasetId": "\u77e5\u8bc6\u5e93ID",
    "licenseNo": "\u6388\u6743\u7f16\u53f7", "enterpriseName": "\u4f01\u4e1a\u540d\u79f0", "creditCode": "\u7edf\u4e00\u793e\u4f1a\u4fe1\u7528\u4ee3\u7801",
    "licenseVersion": "\u6388\u6743\u7248\u672c", "maxUsers": "\u6700\u5927\u7528\u6237\u6570", "maxSpaces": "\u6700\u5927\u7a7a\u95f4\u6570",
    "maxDocuments": "\u6700\u5927\u6587\u6863\u6570", "machineCode": "\u673a\u5668\u7801", "licenseContent": "License\u5185\u5bb9",
    "licenseStatus": "\u6388\u6743\u72b6\u6001",
    "backupName": "\u5907\u4efd\u540d\u79f0", "backupType": "\u5907\u4efd\u7c7b\u578b", "backupScope": "\u5907\u4efd\u8303\u56f4",
    "backupStatus": "\u5907\u4efd\u72b6\u6001",
    "logType": "\u65e5\u5fd7\u7c7b\u578b", "businessId": "\u4e1a\u52a1ID", "businessName": "\u4e1a\u52a1\u540d\u79f0",
    "deptId": "\u90e8\u95e8ID", "operation": "\u64cd\u4f5c\u5185\u5bb9", "ipaddr": "IP\u5730\u5740", "userAgent": "\u6d4f\u89c8\u5668\u4fe1\u606f",
    "userName": "\u7528\u6237\u540d\u79f0",
}

PLACEHOLDER_TITLES = {
    ("dashboard", "board"): "\u6570\u636e\u770b\u677f", ("dashboard", "todo"): "\u5f85\u529e\u4e8b\u9879", ("dashboard", "overview"): "\u7cfb\u7edf\u6982\u51b5",
    ("ai", "chat"): "AI\u95ee\u7b54", ("ai", "history"): "\u5386\u53f2\u4f1a\u8bdd", ("ai", "myQuestion"): "\u6211\u7684\u63d0\u95ee", ("ai", "favorite"): "\u6211\u7684\u6536\u85cf",
    ("document", "upload"): "\u4e0a\u4f20\u6587\u6863", ("document", "version"): "\u6587\u6863\u7248\u672c", ("document", "expired"): "\u8fc7\u671f\u6587\u6863", ("document", "recycle"): "\u56de\u6536\u7ad9",
    ("publish", "pending"): "\u5f85\u5ba1\u6838", ("publish", "approved"): "\u5df2\u901a\u8fc7", ("publish", "rejected"): "\u5df2\u9a73\u56de",
    ("qa", "noReference"): "\u65e0\u5f15\u7528\u56de\u7b54", ("qa", "sensitive"): "\u654f\u611f\u63d0\u95ee",
    ("feedback", "pending"): "\u5f85\u5904\u7406", ("feedback", "processing"): "\u5904\u7406\u4e2d", ("feedback", "resolved"): "\u5df2\u89e3\u51b3", ("feedback", "closed"): "\u5df2\u5173\u95ed",
    ("analysis", "hotQuestion"): "\u9ad8\u9891\u95ee\u9898", ("analysis", "knowledgeGap"): "\u77e5\u8bc6\u7f3a\u53e3", ("analysis", "hotDocument"): "\u70ed\u95e8\u6587\u6863",
    ("analysis", "lowScore"): "\u4f4e\u6ee1\u610f\u56de\u7b54", ("analysis", "updateReminder"): "\u66f4\u65b0\u63d0\u9192", ("analysis", "usageStats"): "\u4f7f\u7528\u7edf\u8ba1",
    ("org", "member"): "\u6210\u5458\u7ba1\u7406",
    ("permission", "document"): "\u6587\u6863\u6743\u9650",
    ("audit", "docView"): "\u6587\u6863\u8bbf\u95ee\u65e5\u5fd7", ("audit", "download"): "\u4e0b\u8f7d\u8bb0\u5f55", ("audit", "permission"): "\u6743\u9650\u53d8\u66f4\u65e5\u5fd7", ("audit", "export"): "\u6570\u636e\u5bfc\u51fa\u8bb0\u5f55",
    ("model", "local"): "\u672c\u5730\u6a21\u578b", ("model", "external"): "\u5916\u90e8API", ("model", "test"): "\u6a21\u578b\u6d4b\u8bd5", ("model", "callLog"): "\u8c03\u7528\u65e5\u5fd7", ("model", "masking"): "\u8131\u654f\u914d\u7f6e",
    ("system", "enterprise"): "\u4f01\u4e1a\u4fe1\u606f", ("system", "appearance"): "\u7cfb\u7edf\u5916\u89c2", ("system", "storage"): "\u6587\u4ef6\u5b58\u50a8", ("system", "notification"): "\u6d88\u606f\u901a\u77e5",
    ("license", "manage"): "License\u7ba1\u7406", ("license", "machine"): "\u673a\u5668\u7801", ("license", "log"): "\u6388\u6743\u65e5\u5fd7",
    ("ops", "manual"): "\u624b\u52a8\u5907\u4efd", ("ops", "schedule"): "\u5b9a\u65f6\u5907\u4efd", ("ops", "restore"): "\u6062\u590d\u8bb0\u5f55", ("ops", "upgrade"): "\u5347\u7ea7\u5907\u4efd",
}


def lbl(name):
    return FIELD_LABELS.get(name, name)


def gen_domain_fixed(e):
    fields = ""
    gs = ""
    for n, c, t in e["fields"]:
        label = lbl(n)
        excel = f'    @Excel(name = "{label}")\n'
        if n == "status":
            excel = '    @Excel(name = "\u72b6\u6001", readConverterExp = "0=\u6b63\u5e38,1=\u505c\u7528")\n'
        fields += f"    /** {label} */\n{excel}    private {t} {n};\n\n"
        uc = n[0].upper() + n[1:]
        gs += f"    public {t} get{uc}() {{ return {n}; }}\n    public void set{uc}({t} {n}) {{ this.{n} = {n}; }}\n"
    df = ""
    if e["del_flag"]:
        df = '    @Excel(name = "\u5220\u9664\u6807\u5fd7", readConverterExp = "0=\u5b58\u5728,2=\u5220\u9664")\n    private String delFlag;\n    public String getDelFlag() { return delFlag; }\n    public void setDelFlag(String delFlag) { this.delFlag = delFlag; }\n'
    return f"""package com.ruoyi.kb.{e['module']}.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/** {e['comment']} */
public class {e['name']} extends BaseEntity {{
    private static final long serialVersionUID = 1L;

    @Excel(name = "\u4e3b\u952e")
    private Long id;

{fields}{df}
    public Long getId() {{ return id; }}
    public void setId(Long id) {{ this.id = id; }}
{gs}
}}
"""


def gen_vue_fixed(e):
    fn = e["name"][2:]
    fn = fn[0].lower() + fn[1:]
    lv = fn + "List"
    m, u, p, c = e["module"], e["url"], e["perm"], e["comment"]
    sf = [f for f in e["fields"] if f[2] == "String"][:2]
    search = "".join(
        f'\n      <el-form-item label="{lbl(n)}" prop="{n}"><el-input v-model="queryParams.{n}" placeholder="\u8bf7\u8f93\u5165{lbl(n)}" clearable @keyup.enter.native="handleQuery"/></el-form-item>'
        for n, _, _ in sf)
    cols = "".join(
        f'\n      <el-table-column label="{lbl(n)}" prop="{n}" align="center" min-width="120" :show-overflow-tooltip="true"/>'
        for n, _, _ in e["fields"][:8])
    form = "".join(
        f'\n        <el-form-item label="{lbl(n)}" prop="{n}"><el-input v-model="form.{n}" placeholder="\u8bf7\u8f93\u5165{lbl(n)}"/></el-form-item>'
        for n, _, _ in e["fields"])
    qd = "".join(f"        {n}: undefined,\n" for n, _, _ in sf)
    return f"""<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="88px">{search}
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">\u641c\u7d22</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">\u91cd\u7f6e</el-button>
      </el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['{p}:add']">\u65b0\u589e</el-button></el-col>
      <el-col :span="1.5"><el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['{p}:edit']">\u4fee\u6539</el-button></el-col>
      <el-col :span="1.5"><el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['{p}:remove']">\u5220\u9664</el-button></el-col>
      <el-col :span="1.5"><el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['{p}:export']">\u5bfc\u51fa</el-button></el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"/>
    </el-row>
    <el-table v-loading="loading" :data="{lv}" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="\u7f16\u53f7" prop="id" width="80" align="center"/>{cols}
      <el-table-column label="\u521b\u5efa\u65f6\u95f4" prop="createTime" width="160" align="center"><template slot-scope="scope"><span>{{{{ parseTime(scope.row.createTime) }}}}</span></template></el-table-column>
      <el-table-column label="\u64cd\u4f5c" align="center" width="160" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['{p}:edit']">\u7f16\u8f91</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['{p}:remove']">\u5220\u9664</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList"/>
    <el-dialog :title="title" :visible.sync="open" width="640px" append-to-body>
      <el-form ref="form" :model="form" label-width="110px">{form}
        <el-form-item label="\u5907\u6ce8" prop="remark"><el-input v-model="form.remark" type="textarea" placeholder="\u8bf7\u8f93\u5165\u5907\u6ce8"/></el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">\u786e \u5b9a</el-button>
        <el-button @click="cancel">\u53d6 \u6d88</el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script>
import {{ list{fn}, get{fn}, add{fn}, update{fn}, del{fn} }} from '@/api/kb/{m}/{u}'
export default {{
  name: '{e["name"]}',
  data() {{
    return {{
      loading: true, ids: [], single: true, multiple: true, showSearch: true, total: 0,
      {lv}: [], title: '', open: false,
      queryParams: {{ pageNum: 1, pageSize: 10, {qd} }},
      form: {{}}
    }}
  }},
  created() {{ this.getList() }},
  methods: {{
    getList() {{
      this.loading = true
      list{fn}(this.queryParams).then(res => {{
        this.{lv} = res.rows
        this.total = res.total
        this.loading = false
      }})
    }},
    cancel() {{ this.open = false; this.reset() }},
    reset() {{ this.form = {{}}; this.resetForm('form') }},
    handleQuery() {{ this.queryParams.pageNum = 1; this.getList() }},
    resetQuery() {{ this.resetForm('queryForm'); this.handleQuery() }},
    handleSelectionChange(selection) {{
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    }},
    handleAdd() {{ this.reset(); this.open = true; this.title = '\u65b0\u589e{c}' }},
    handleUpdate(row) {{
      this.reset()
      const id = row.id || this.ids[0]
      get{fn}(id).then(res => {{ this.form = res.data; this.open = true; this.title = '\u4fee\u6539{c}' }})
    }},
    submitForm() {{
      const api = this.form.id ? update{fn} : add{fn}
      api(this.form).then(() => {{
        this.$modal.msgSuccess('\u64cd\u4f5c\u6210\u529f')
        this.open = false
        this.getList()
      }})
    }},
    handleDelete(row) {{
      const ids = row.id || this.ids.join(',')
      this.$modal.confirm('\u662f\u5426\u786e\u8ba4\u5220\u9664\u6240\u9009{c}\uff1f').then(() => del{fn}(ids)).then(() => {{
        this.getList()
        this.$modal.msgSuccess('\u5220\u9664\u6210\u529f')
      }}).catch(() => {{}})
    }},
    handleExport() {{
      this.download('/kb/{m}/{u}/export', {{ ...this.queryParams }}, '{c}.xlsx')
    }}
  }}
}}
</script>
"""


def gen_placeholder_fixed(mod, page, title):
    return f"""<template>
  <div class="app-container">
    <el-card shadow="never">
      <div slot="header"><span>{title}</span></div>
      <el-empty description="\u529f\u80fd\u5f00\u53d1\u4e2d\uff0c\u656c\u8bf7\u671f\u5f85">
        <p style="color:#909399;font-size:14px;">\u4f01\u4e1a\u79c1\u6709\u5316 AI \u77e5\u8bc6\u5e93\u7cfb\u7edf \u2014 {title}</p>
      </el-empty>
    </el-card>
  </div>
</template>
<script>
export default {{
  name: 'Kb{mod.capitalize()}{page.capitalize()}'
}}
</script>
"""


def main():
    for e in ENTITIES:
        m = e["module"]
        write(KB_JAVA / m / "domain" / f"{e['name']}.java", gen_domain_fixed(e))
        write(UI_VIEWS / m / e["url"] / "index.vue", gen_vue_fixed(e))
    for (mod, page), title in PLACEHOLDER_TITLES.items():
        write(UI_VIEWS / mod / page / "index.vue", gen_placeholder_fixed(mod, page, title))
    dify_java = """package com.ruoyi.kb.dify.service;

import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class DifyService
{
    public Map<String, Object> createDataset(String name, String description)
    {
        Map<String, Object> result = new HashMap<>();
        result.put("datasetId", "mock-dataset-" + System.currentTimeMillis());
        result.put("name", name);
        result.put("status", "success");
        return result;
    }

    public Map<String, Object> uploadDocument(String datasetId, String fileName)
    {
        Map<String, Object> result = new HashMap<>();
        result.put("documentId", "mock-doc-" + System.currentTimeMillis());
        result.put("datasetId", datasetId);
        result.put("fileName", fileName);
        result.put("status", "pending");
        return result;
    }

    public Map<String, Object> getDocumentStatus(String documentId)
    {
        Map<String, Object> result = new HashMap<>();
        result.put("documentId", documentId);
        result.put("status", "success");
        result.put("progress", 100);
        return result;
    }

    public Map<String, Object> chat(String conversationId, String query, String spaceId)
    {
        Map<String, Object> result = new HashMap<>();
        result.put("conversationId", conversationId != null ? conversationId : "mock-conv-" + System.currentTimeMillis());
        result.put("answer", "\u8fd9\u662f\u6a21\u62df\u56de\u7b54\uff0c\u540e\u7eed\u5c06\u5bf9\u63a5 Dify API\u3002");
        result.put("hasReference", true);
        return result;
    }

    public Map<String, Object> getConversation(String conversationId)
    {
        Map<String, Object> result = new HashMap<>();
        result.put("conversationId", conversationId);
        result.put("messageCount", 0);
        return result;
    }

    public Map<String, Object> deleteDocument(String documentId)
    {
        Map<String, Object> result = new HashMap<>();
        result.put("documentId", documentId);
        result.put("status", "deleted");
        return result;
    }
}
"""
    write(KB_JAVA / "dify/service/DifyService.java", dify_java)
    print("fixed", len(ENTITIES), len(PLACEHOLDER_TITLES))


if __name__ == "__main__":
    main()
