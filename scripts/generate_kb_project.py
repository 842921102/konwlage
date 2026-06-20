#!/usr/bin/env python3
# -*- coding: utf-8 -*-
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
KB_JAVA = ROOT / "ruoyi-kb/src/main/java/com/ruoyi/kb"
KB_XML = ROOT / "ruoyi-kb/src/main/resources/mapper"
UI_VIEWS = ROOT / "ruoyi-ui/src/views/kb"
UI_API = ROOT / "ruoyi-ui/src/api/kb"

ENTITIES = [
    {"name": "KbSpace", "table": "kb_space", "comment": "\u77e5\u8bc6\u7a7a\u95f4", "module": "space", "url": "space", "perm": "kb:space", "del_flag": True,
     "fields": [("spaceName", "space_name", "String"), ("spaceCode", "space_code", "String"), ("spaceDesc", "space_desc", "String"),
                ("categoryId", "category_id", "Long"), ("ownerUserId", "owner_user_id", "Long"), ("visibleScope", "visible_scope", "String"),
                ("difyDatasetId", "dify_dataset_id", "String"), ("status", "status", "String"), ("sortOrder", "sort_order", "Integer")]},
    {"name": "KbCategory", "table": "kb_category", "comment": "\u77e5\u8bc6\u5206\u7c7b", "module": "space", "url": "category", "perm": "kb:category", "del_flag": True,
     "fields": [("parentId", "parent_id", "Long"), ("categoryName", "category_name", "String"), ("categoryCode", "category_code", "String"),
                ("sortOrder", "sort_order", "Integer"), ("status", "status", "String")]},
    {"name": "KbSpacePermission", "table": "kb_space_permission", "comment": "\u7a7a\u95f4\u6743\u9650", "module": "space", "url": "permission", "perm": "kb:spacePermission", "del_flag": False,
     "fields": [("spaceId", "space_id", "Long"), ("permissionType", "permission_type", "String"), ("targetId", "target_id", "Long"),
                ("canView", "can_view", "String"), ("canAsk", "can_ask", "String"), ("canUpload", "can_upload", "String"), ("canManage", "can_manage", "String")]},
    {"name": "KbDocument", "table": "kb_document", "comment": "\u6587\u6863", "module": "document", "url": "document", "perm": "kb:document", "del_flag": True,
     "fields": [("spaceId", "space_id", "Long"), ("categoryId", "category_id", "Long"), ("docName", "doc_name", "String"), ("docType", "doc_type", "String"),
                ("fileUrl", "file_url", "String"), ("fileSize", "file_size", "Long"), ("fileHash", "file_hash", "String"), ("versionNo", "version_no", "String"),
                ("ownerUserId", "owner_user_id", "Long"), ("tags", "tags", "String"), ("parseStatus", "parse_status", "String"),
                ("publishStatus", "publish_status", "String"), ("failReason", "fail_reason", "String")]},
    {"name": "KbDocumentTag", "table": "kb_document_tag", "comment": "\u6587\u6863\u6807\u7b7e", "module": "document", "url": "tag", "perm": "kb:documentTag", "del_flag": True,
     "fields": [("tagName", "tag_name", "String"), ("tagCode", "tag_code", "String"), ("color", "color", "String"), ("sortOrder", "sort_order", "Integer"), ("status", "status", "String")]},
    {"name": "KbParseTask", "table": "kb_parse_task", "comment": "\u89e3\u6790\u4efb\u52a1", "module": "document", "url": "parseTask", "perm": "kb:parseTask", "del_flag": False,
     "fields": [("documentId", "document_id", "Long"), ("spaceId", "space_id", "Long"), ("taskStatus", "task_status", "String"), ("progress", "progress", "Integer"),
                ("difyTaskId", "dify_task_id", "String"), ("failReason", "fail_reason", "String")]},
    {"name": "KbPublishRecord", "table": "kb_publish_record", "comment": "\u53d1\u5e03\u8bb0\u5f55", "module": "publish", "url": "record", "perm": "kb:publishRecord", "del_flag": False,
     "fields": [("documentId", "document_id", "Long"), ("spaceId", "space_id", "Long"), ("publishStatus", "publish_status", "String"),
                ("auditUserId", "audit_user_id", "Long"), ("auditComment", "audit_comment", "String")]},
    {"name": "KbChatMessage", "table": "kb_chat_message", "comment": "\u95ee\u7b54\u8bb0\u5f55", "module": "qa", "url": "message", "perm": "kb:chatMessage", "del_flag": False,
     "fields": [("sessionId", "session_id", "Long"), ("spaceId", "space_id", "Long"), ("userId", "user_id", "Long"), ("questionContent", "question_content", "String"),
                ("answerContent", "answer_content", "String"), ("difyMessageId", "dify_message_id", "String"), ("hitKnowledge", "hit_knowledge", "String"),
                ("hasReference", "has_reference", "String"), ("feedbackStatus", "feedback_status", "String")]},
    {"name": "KbChatSession", "table": "kb_chat_session", "comment": "\u4f1a\u8bdd\u8bb0\u5f55", "module": "qa", "url": "session", "perm": "kb:chatSession", "del_flag": True,
     "fields": [("sessionTitle", "session_title", "String"), ("spaceId", "space_id", "Long"), ("userId", "user_id", "Long"),
                ("difyConversationId", "dify_conversation_id", "String"), ("messageCount", "message_count", "Integer"), ("status", "status", "String")]},
    {"name": "KbChatReference", "table": "kb_chat_reference", "comment": "\u5f15\u7528\u6765\u6e90", "module": "qa", "url": "reference", "perm": "kb:chatReference", "del_flag": False,
     "fields": [("messageId", "message_id", "Long"), ("documentId", "document_id", "Long"), ("spaceId", "space_id", "Long"), ("documentName", "document_name", "String"),
                ("quoteContent", "quote_content", "String"), ("score", "score", "java.math.BigDecimal"), ("pageNo", "page_no", "Integer"),
                ("sectionTitle", "section_title", "String"), ("difySegmentId", "dify_segment_id", "String")]},
    {"name": "KbIssue", "table": "kb_issue", "comment": "\u95ee\u9898\u6c60", "module": "feedback", "url": "issue", "perm": "kb:issue", "del_flag": True,
     "fields": [("issueTitle", "issue_title", "String"), ("issueContent", "issue_content", "String"), ("sourceType", "source_type", "String"),
                ("sourceId", "source_id", "Long"), ("spaceId", "space_id", "Long"), ("priority", "priority", "String"), ("ownerUserId", "owner_user_id", "Long"),
                ("status", "status", "String"), ("handleResult", "handle_result", "String"), ("relatedDocumentId", "related_document_id", "Long")]},
    {"name": "KbFaq", "table": "kb_faq", "comment": "FAQ", "module": "space", "url": "faq", "perm": "kb:faq", "del_flag": True,
     "fields": [("spaceId", "space_id", "Long"), ("question", "question", "String"), ("answer", "answer", "String"), ("categoryId", "category_id", "Long"),
                ("relatedDocumentId", "related_document_id", "Long"), ("ownerUserId", "owner_user_id", "Long"), ("status", "status", "String"), ("sortOrder", "sort_order", "Integer")]},
    {"name": "KbModelProvider", "table": "kb_model_provider", "comment": "\u6a21\u578b\u4f9b\u5e94\u5546", "module": "model", "url": "provider", "perm": "kb:modelProvider", "del_flag": True,
     "fields": [("providerName", "provider_name", "String"), ("providerCode", "provider_code", "String"), ("providerType", "provider_type", "String"),
                ("apiBaseUrl", "api_base_url", "String"), ("apiKey", "api_key", "String"), ("status", "status", "String")]},
    {"name": "KbModelConfig", "table": "kb_model_config", "comment": "\u6a21\u578b\u914d\u7f6e", "module": "model", "url": "config", "perm": "kb:modelConfig", "del_flag": True,
     "fields": [("providerId", "provider_id", "Long"), ("modelName", "model_name", "String"), ("modelCode", "model_code", "String"), ("modelType", "model_type", "String"),
                ("isDefault", "is_default", "String"), ("contextLength", "context_length", "Integer"), ("temperature", "temperature", "java.math.BigDecimal"), ("status", "status", "String")]},
    {"name": "KbDifyConfig", "table": "kb_dify_config", "comment": "Dify\u914d\u7f6e", "module": "model", "url": "dify", "perm": "kb:difyConfig", "del_flag": False,
     "fields": [("difyBaseUrl", "dify_base_url", "String"), ("apiKey", "api_key", "String"), ("appId", "app_id", "String"), ("datasetId", "dataset_id", "String"), ("status", "status", "String")]},
    {"name": "KbLicense", "table": "kb_license", "comment": "\u6388\u6743\u4fe1\u606f", "module": "license", "url": "info", "perm": "kb:license", "del_flag": False,
     "fields": [("licenseNo", "license_no", "String"), ("enterpriseName", "enterprise_name", "String"), ("creditCode", "credit_code", "String"),
                ("licenseVersion", "license_version", "String"), ("maxUsers", "max_users", "Integer"), ("maxSpaces", "max_spaces", "Integer"),
                ("maxDocuments", "max_documents", "Integer"), ("machineCode", "machine_code", "String"), ("licenseContent", "license_content", "String"), ("licenseStatus", "license_status", "String")]},
    {"name": "KbBackupRecord", "table": "kb_backup_record", "comment": "\u5907\u4efd\u8bb0\u5f55", "module": "ops", "url": "backup", "perm": "kb:backupRecord", "del_flag": False,
     "fields": [("backupName", "backup_name", "String"), ("backupType", "backup_type", "String"), ("backupScope", "backup_scope", "String"),
                ("fileUrl", "file_url", "String"), ("backupStatus", "backup_status", "String"), ("fileSize", "file_size", "Long"), ("failReason", "fail_reason", "String")]},
    {"name": "KbAuditLog", "table": "kb_audit_log", "comment": "\u6269\u5c55\u5ba1\u8ba1\u65e5\u5fd7", "module": "audit", "url": "log", "perm": "kb:auditLog", "del_flag": False,
     "fields": [("logType", "log_type", "String"), ("businessId", "business_id", "Long"), ("businessName", "business_name", "String"), ("userId", "user_id", "Long"),
                ("userName", "user_name", "String"), ("deptId", "dept_id", "Long"), ("operation", "operation", "String"), ("ipaddr", "ipaddr", "String"), ("userAgent", "user_agent", "String")]},
]

PLACEHOLDERS = [
    ("dashboard", "board"), ("dashboard", "todo"), ("dashboard", "overview"),
    ("ai", "chat"), ("ai", "history"), ("ai", "myQuestion"), ("ai", "favorite"),
    ("document", "upload"), ("document", "version"), ("document", "expired"), ("document", "recycle"),
    ("publish", "pending"), ("publish", "approved"), ("publish", "rejected"),
    ("qa", "noReference"), ("qa", "sensitive"),
    ("feedback", "pending"), ("feedback", "processing"), ("feedback", "resolved"), ("feedback", "closed"),
    ("analysis", "hotQuestion"), ("analysis", "knowledgeGap"), ("analysis", "hotDocument"),
    ("analysis", "lowScore"), ("analysis", "updateReminder"), ("analysis", "usageStats"),
    ("org", "member"), ("permission", "document"),
    ("audit", "docView"), ("audit", "download"), ("audit", "permission"), ("audit", "export"),
    ("model", "local"), ("model", "external"), ("model", "test"), ("model", "callLog"), ("model", "masking"),
    ("system", "enterprise"), ("system", "appearance"), ("system", "storage"), ("system", "notification"),
    ("license", "manage"), ("license", "machine"), ("license", "log"),
    ("ops", "manual"), ("ops", "schedule"), ("ops", "restore"), ("ops", "upgrade"),
]


def write(path, content):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(content, encoding="utf-8")


def uc(s):
    return s[0].upper() + s[1:]


def gen_domain(e):
    fields = "\n".join(f"    private {t} {n};" for n, c, t in e["fields"])
    gs = "\n".join(f"    public {t} get{uc(n)}() {{ return {n}; }}\n    public void set{uc(n)}({t} {n}) {{ this.{n} = {n}; }}" for n, c, t in e["fields"])
    df = "\n    private String delFlag;\n    public String getDelFlag() { return delFlag; }\n    public void setDelFlag(String delFlag) { this.delFlag = delFlag; }\n" if e["del_flag"] else ""
    return f"""package com.ruoyi.kb.{e['module']}.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class {e['name']} extends BaseEntity {{
    private static final long serialVersionUID = 1L;
    private Long id;
{fields}
{df}
    public Long getId() {{ return id; }}
    public void setId(Long id) {{ this.id = id; }}
{gs}
}}
"""


def gen_mapper_java(e):
    n, m = e["name"], e["module"]
    return f"""package com.ruoyi.kb.{m}.mapper;
import java.util.List;
import com.ruoyi.kb.{m}.domain.{n};
public interface {n}Mapper {{
    {n} select{n}ById(Long id);
    List<{n}> select{n}List({n} query);
    int insert{n}({n} entity);
    int update{n}({n} entity);
    int delete{n}ById(Long id);
    int delete{n}ByIds(Long[] ids);
}}
"""


def gen_mapper_xml(e):
    n, m, t = e["name"], e["module"], e["table"]
    cols = "id, " + ", ".join(c for _, c, _ in e["fields"]) + ", create_by, create_time, update_by, update_time, remark"
    if e["del_flag"]:
        cols += ", del_flag"
    rm = "\n".join(f'        <result property="{fn}" column="{col}"/>' for fn, col, _ in e["fields"])
    rm += '\n        <result property="createBy" column="create_by"/>\n        <result property="createTime" column="create_time"/>\n        <result property="updateBy" column="update_by"/>\n        <result property="updateTime" column="update_time"/>\n        <result property="remark" column="remark"/>'
    if e["del_flag"]:
        rm += '\n        <result property="delFlag" column="del_flag"/>'
    wh = " and del_flag = '0'" if e["del_flag"] else ""
    sw = ""
    for fn, col, tp in e["fields"]:
        if tp == "String":
            sw += f"\n            <if test=\"{fn} != null and {fn} != ''\"> and {col} like concat('%', #{{{fn}}}, '%')</if>"
        else:
            sw += f"\n            <if test=\"{fn} != null\"> and {col} = #{{{fn}}}</if>"
    ic = ", ".join(c for _, c, _ in e["fields"])
    iv = ", ".join(f"#{{{fn}}}" for fn, _, _ in e["fields"])
    us = "\n".join(f'            <if test="{fn} != null">{col} = #{{{fn}}}, </if>' for fn, col, _ in e["fields"])
    del_sql = f"update {t} set del_flag = '2'" if e["del_flag"] else f"delete from {t}"
    return f"""<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.ruoyi.kb.{m}.mapper.{n}Mapper">
    <resultMap type="com.ruoyi.kb.{m}.domain.{n}" id="{n}Result">
        <result property="id" column="id"/>
{rm}
    </resultMap>
    <sql id="selectVo">select {cols} from {t}</sql>
    <select id="select{n}ById" resultMap="{n}Result"> <include refid="selectVo"/> where id = #{{id}}{wh} </select>
    <select id="select{n}List" resultMap="{n}Result">
        <include refid="selectVo"/><where>{wh}{sw}</where> order by id desc
    </select>
    <insert id="insert{n}" useGeneratedKeys="true" keyProperty="id">
        insert into {t} ({ic}, create_by, create_time) values ({iv}, #{{createBy}}, sysdate())
    </insert>
    <update id="update{n}">
        update {t}<set>{us}
            <if test="updateBy != null">update_by = #{{updateBy}},</if>
            update_time = sysdate()
        </set> where id = #{{id}}
    </update>
    <update id="delete{n}ById">{del_sql} where id = #{{id}}</update>
    <update id="delete{n}ByIds">{del_sql} where id in
        <foreach item="id" collection="array" open="(" separator="," close=")">#{{id}}</foreach>
    </update>
</mapper>
"""


def gen_service(e):
    n, m = e["name"], e["module"]
    return f"""package com.ruoyi.kb.{m}.service;
import java.util.List;
import com.ruoyi.kb.{m}.domain.{n};
public interface I{n}Service {{
    {n} select{n}ById(Long id);
    List<{n}> select{n}List({n} query);
    int insert{n}({n} entity);
    int update{n}({n} entity);
    int delete{n}ByIds(Long[] ids);
}}
"""


def gen_service_impl(e):
    n, m = e["name"], e["module"]
    v = n[0].lower() + n[1:]
    return f"""package com.ruoyi.kb.{m}.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.{m}.domain.{n};
import com.ruoyi.kb.{m}.mapper.{n}Mapper;
import com.ruoyi.kb.{m}.service.I{n}Service;
@Service
public class {n}ServiceImpl implements I{n}Service {{
    @Autowired private {n}Mapper {v}Mapper;
    public {n} select{n}ById(Long id) {{ return {v}Mapper.select{n}ById(id); }}
    public List<{n}> select{n}List({n} q) {{ return {v}Mapper.select{n}List(q); }}
    public int insert{n}({n} e) {{ return {v}Mapper.insert{n}(e); }}
    public int update{n}({n} e) {{ return {v}Mapper.update{n}(e); }}
    public int delete{n}ByIds(Long[] ids) {{ return {v}Mapper.delete{n}ByIds(ids); }}
}}
"""


def gen_controller(e):
    n, m, u, p, c = e["name"], e["module"], e["url"], e["perm"], e["comment"]
    return f"""package com.ruoyi.kb.{m}.controller;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.{m}.domain.{n};
import com.ruoyi.kb.{m}.service.I{n}Service;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/{m}/{u}")
public class {n}Controller extends BaseController {{
    @Autowired private I{n}Service service;
    @PreAuthorize("@ss.hasPermi('{p}:list')")
    @GetMapping("/list")
    public TableDataInfo list({n} query) {{ startPage(); return getDataTable(service.select{n}List(query)); }}
    @PreAuthorize("@ss.hasPermi('{p}:export')")
    @Log(title = "{c}", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, {n} query) {{
        ExcelUtil<{n}> util = new ExcelUtil<>({n}.class);
        util.exportExcel(response, service.select{n}List(query), "{c}");
    }}
    @PreAuthorize("@ss.hasPermi('{p}:query')")
    @GetMapping("/{{id}}")
    public AjaxResult getInfo(@PathVariable Long id) {{ return success(service.select{n}ById(id)); }}
    @PreAuthorize("@ss.hasPermi('{p}:add')")
    @Log(title = "{c}", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody {n} entity) {{ entity.setCreateBy(getUsername()); return toAjax(service.insert{n}(entity)); }}
    @PreAuthorize("@ss.hasPermi('{p}:edit')")
    @Log(title = "{c}", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody {n} entity) {{ entity.setUpdateBy(getUsername()); return toAjax(service.update{n}(entity)); }}
    @PreAuthorize("@ss.hasPermi('{p}:remove')")
    @Log(title = "{c}", businessType = BusinessType.DELETE)
    @DeleteMapping("/{{ids}}")
    public AjaxResult remove(@PathVariable Long[] ids) {{ return toAjax(service.delete{n}ByIds(ids)); }}
}}
"""


def gen_api(e):
    fn = e["name"][2:]
    fn = fn[0].lower() + fn[1:]
    m, u = e["module"], e["url"]
    return f"""import request from '@/utils/request'
export function list{fn}(query) {{ return request({{ url: '/kb/{m}/{u}/list', method: 'get', params: query }}) }}
export function get{fn}(id) {{ return request({{ url: '/kb/{m}/{u}/' + id, method: 'get' }}) }}
export function add{fn}(data) {{ return request({{ url: '/kb/{m}/{u}', method: 'post', data }}) }}
export function update{fn}(data) {{ return request({{ url: '/kb/{m}/{u}', method: 'put', data }}) }}
export function del{fn}(id) {{ return request({{ url: '/kb/{m}/{u}/' + id, method: 'delete' }}) }}
"""


def gen_vue(e):
    fn = e["name"][2:]
    fn = fn[0].lower() + fn[1:]
    lv = fn + "List"
    m, u, p, c = e["module"], e["url"], e["perm"], e["comment"]
    sf = [f for f in e["fields"] if f[2] == "String"][:2]
    search = "".join(f'\n      <el-form-item label="{n}" prop="{n}"><el-input v-model="queryParams.{n}" clearable @keyup.enter.native="handleQuery"/></el-form-item>' for n, _, _ in sf)
    cols = "".join(f'\n      <el-table-column label="{n}" prop="{n}" align="center" :show-overflow-tooltip="true"/>' for n, _, _ in e["fields"][:6])
    form = "".join(f'\n        <el-form-item label="{n}" prop="{n}"><el-input v-model="form.{n}"/></el-form-item>' for n, _, _ in e["fields"])
    qd = "".join(f"        {n}: undefined,\n" for n, _, _ in sf)
    fd = "".join(f"        {n}: undefined,\n" for n, _, _ in e["fields"])
    return f"""<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch">{search}
      <el-form-item><el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">\u641c\u7d22</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">\u91cd\u7f6e</el-button></el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['{p}:add']">\u65b0\u589e</el-button></el-col>
      <el-col :span="1.5"><el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['{p}:edit']">\u4fee\u6539</el-button></el-col>
      <el-col :span="1.5"><el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['{p}:remove']">\u5220\u9664</el-button></el-col>
      <el-col :span="1.5"><el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['{p}:export']">\u5bfc\u51fa</el-button></el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"/>
    </el-row>
    <el-table v-loading="loading" :data="{lv}" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55"/>
      <el-table-column label="ID" prop="id" width="80"/>{cols}
      <el-table-column label="\u521b\u5efa\u65f6\u95f4" prop="createTime" width="160"><template slot-scope="s">{{{{ parseTime(s.row.createTime) }}}}</template></el-table-column>
      <el-table-column label="\u64cd\u4f5c" width="180"><template slot-scope="s">
        <el-button size="mini" type="text" @click="handleUpdate(s.row)" v-hasPermi="['{p}:edit']">\u7f16\u8f91</el-button>
        <el-button size="mini" type="text" @click="handleDelete(s.row)" v-hasPermi="['{p}:remove']">\u5220\u9664</el-button>
      </template></el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList"/>
    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
      <el-form ref="form" :model="form" label-width="100px">{form}
        <el-form-item label="\u5907\u6ce8"><el-input v-model="form.remark" type="textarea"/></el-form-item>
      </el-form>
      <div slot="footer"><el-button type="primary" @click="submitForm">\u786e \u5b9a</el-button><el-button @click="cancel">\u53d6 \u6d88</el-button></div>
    </el-dialog>
  </div>
</template>
<script>
import {{ list{fn}, get{fn}, add{fn}, update{fn}, del{fn} }} from '@/api/kb/{m}/{u}'
export default {{
  name: '{e["name"]}',
  data() {{ return {{ loading: true, ids: [], single: true, multiple: true, showSearch: true, total: 0, {lv}: [], title: '', open: false,
    queryParams: {{ pageNum: 1, pageSize: 10, {qd} }},
    form: {{}} }} }},
  created() {{ this.getList() }},
  methods: {{
    getList() {{ this.loading = true; list{fn}(this.queryParams).then(r => {{ this.{lv}=r.rows; this.total=r.total; this.loading=false }}) }},
    cancel() {{ this.open=false; this.form={{}} }},
    handleQuery() {{ this.queryParams.pageNum=1; this.getList() }},
    resetQuery() {{ this.resetForm('queryForm'); this.handleQuery() }},
    handleSelectionChange(s) {{ this.ids=s.map(i=>i.id); this.single=s.length!==1; this.multiple=!s.length }},
    handleAdd() {{ this.form={{}}; this.open=true; this.title='\u65b0\u589e{c}' }},
    handleUpdate(row) {{ get{fn}(row.id||this.ids[0]).then(r=>{{ this.form=r.data; this.open=true; this.title='\u4fee\u6539{c}' }}) }},
    submitForm() {{ const fn=this.form.id?update{fn}:add{fn}; fn(this.form).then(()=>{{ this.$modal.msgSuccess('\u64cd\u4f5c\u6210\u529f'); this.open=false; this.getList() }}) }},
    handleDelete(row) {{ const ids=row.id?[row.id]:this.ids; this.$modal.confirm('\u786e\u8ba4\u5220\u9664\uff1f').then(()=>del{fn}(ids.join(','))).then(()=>{{ this.getList(); this.$modal.msgSuccess('\u5220\u9664\u6210\u529f') }}) }},
    handleExport() {{ this.download('/kb/{m}/{u}/export', {{...this.queryParams}}, '{c}.xlsx') }}
  }}
}}
</script>
"""


def gen_placeholder(mod, page):
    return f"""<template><div class="app-container"><el-card><div slot="header">{mod}/{page}</div>
<el-empty description="\u529f\u80fd\u5f00\u53d1\u4e2d\uff0c\u656c\u8bf7\u671f\u5f85"/></el-card></div></template>
<script>export default {{ name: 'Kb{mod}{page}' }}</script>
"""


def main():
    for e in ENTITIES:
        m = e["module"]
        write(KB_JAVA / m / "domain" / f"{e['name']}.java", gen_domain(e))
        write(KB_JAVA / m / "mapper" / f"{e['name']}Mapper.java", gen_mapper_java(e))
        write(KB_XML / m / f"{e['name']}Mapper.xml", gen_mapper_xml(e))
        write(KB_JAVA / m / "service" / f"I{e['name']}Service.java", gen_service(e))
        write(KB_JAVA / m / "service" / "impl" / f"{e['name']}ServiceImpl.java", gen_service_impl(e))
        write(KB_JAVA / m / "controller" / f"{e['name']}Controller.java", gen_controller(e))
        write(UI_API / m / f"{e['url']}.js", gen_api(e))
        write(UI_VIEWS / m / e["url"] / "index.vue", gen_vue(e))
    for mod, page in PLACEHOLDERS:
        write(UI_VIEWS / mod / page / "index.vue", gen_placeholder(mod, page))
    write(KB_JAVA / "dify/service/DifyService.java", """package com.ruoyi.kb.dify.service;
import java.util.HashMap; import java.util.Map; import org.springframework.stereotype.Service;
@Service
public class DifyService {
    public Map<String,Object> createDataset(String name,String desc){Map<String,Object> r=new HashMap<>();r.put("datasetId","mock-ds");r.put("name",name);return r;}
    public Map<String,Object> uploadDocument(String ds,String fn){Map<String,Object> r=new HashMap<>();r.put("documentId","mock-doc");return r;}
    public Map<String,Object> getDocumentStatus(String id){Map<String,Object> r=new HashMap<>();r.put("status","success");return r;}
    public Map<String,Object> chat(String cid,String q,String sid){Map<String,Object> r=new HashMap<>();r.put("answer","mock answer");return r;}
    public Map<String,Object> getConversation(String id){return new HashMap<>();}
    public Map<String,Object> deleteDocument(String id){Map<String,Object> r=new HashMap<>();r.put("status","deleted");return r;}
}
""")
    write(KB_JAVA / "license/service/LicenseService.java", """package com.ruoyi.kb.license.service;
import java.util.HashMap; import java.util.Map; import org.springframework.stereotype.Service;
@Service
public class LicenseService {
    public String getMachineCode(){return "MOCK-MACHINE-CODE";}
    public boolean verifyLicense(String c){return c!=null&&!c.isEmpty();}
    public Map<String,Object> loadLicense(String p){Map<String,Object> r=new HashMap<>();r.put("loaded",true);return r;}
    public Map<String,Object> getLicenseInfo(){Map<String,Object> r=new HashMap<>();r.put("licenseStatus","valid");return r;}
    public boolean checkUserLimit(int n){return n<100;}
    public boolean checkSpaceLimit(int n){return n<50;}
    public boolean checkDocumentLimit(int n){return n<10000;}
    public boolean checkExpire(){return true;}
}
""")
    print("done", len(ENTITIES), len(PLACEHOLDERS))


if __name__ == "__main__":
    main()
