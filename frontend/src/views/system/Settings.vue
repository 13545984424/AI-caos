<template>
  <div class="system-settings">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>系统设置</span>
        </div>
      </template>
      <el-tabs v-model="activeTab" type="border-card">
        <el-tab-pane label="基本设置" name="basic">
          <el-form :model="basicForm" :rules="basicRules" ref="basicFormRef" label-width="120px">
            <el-form-item label="系统名称" prop="systemName">
              <el-input v-model="basicForm.systemName" placeholder="请输入系统名称"></el-input>
            </el-form-item>
            <el-form-item label="系统版本" prop="systemVersion">
              <el-input v-model="basicForm.systemVersion" placeholder="请输入系统版本"></el-input>
            </el-form-item>
            <el-form-item label="系统描述" prop="systemDescription">
              <el-input v-model="basicForm.systemDescription" placeholder="请输入系统描述" type="textarea"></el-input>
            </el-form-item>
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="basicForm.contactPhone" placeholder="请输入联系电话"></el-input>
            </el-form-item>
            <el-form-item label="联系邮箱" prop="contactEmail">
              <el-input v-model="basicForm.contactEmail" placeholder="请输入联系邮箱"></el-input>
            </el-form-item>
            <el-form-item label="公司名称" prop="companyName">
              <el-input v-model="basicForm.companyName" placeholder="请输入公司名称"></el-input>
            </el-form-item>
            <el-form-item label="公司地址" prop="companyAddress">
              <el-input v-model="basicForm.companyAddress" placeholder="请输入公司地址" type="textarea"></el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitBasicForm">保存</el-button>
              <el-button @click="resetBasicForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="业务设置" name="business">
          <el-form :model="businessForm" :rules="businessRules" ref="businessFormRef" label-width="120px">
            <el-form-item label="默认税率" prop="defaultTaxRate">
              <el-input v-model="businessForm.defaultTaxRate" placeholder="请输入默认税率" type="number"></el-input>
            </el-form-item>
            <el-form-item label="默认折扣率" prop="defaultDiscountRate">
              <el-input v-model="businessForm.defaultDiscountRate" placeholder="请输入默认折扣率" type="number"></el-input>
            </el-form-item>
            <el-form-item label="库存预警阈值" prop="inventoryWarningThreshold">
              <el-input v-model="businessForm.inventoryWarningThreshold" placeholder="请输入库存预警阈值" type="number"></el-input>
            </el-form-item>
            <el-form-item label="最大采购数量" prop="maxPurchaseQuantity">
              <el-input v-model="businessForm.maxPurchaseQuantity" placeholder="请输入最大采购数量" type="number"></el-input>
            </el-form-item>
            <el-form-item label="最小采购数量" prop="minPurchaseQuantity">
              <el-input v-model="businessForm.minPurchaseQuantity" placeholder="请输入最小采购数量" type="number"></el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitBusinessForm">保存</el-button>
              <el-button @click="resetBusinessForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="邮件设置" name="email">
          <el-form :model="emailForm" :rules="emailRules" ref="emailFormRef" label-width="120px">
            <el-form-item label="SMTP服务器" prop="smtpServer">
              <el-input v-model="emailForm.smtpServer" placeholder="请输入SMTP服务器"></el-input>
            </el-form-item>
            <el-form-item label="SMTP端口" prop="smtpPort">
              <el-input v-model="emailForm.smtpPort" placeholder="请输入SMTP端口" type="number"></el-input>
            </el-form-item>
            <el-form-item label="发件人邮箱" prop="senderEmail">
              <el-input v-model="emailForm.senderEmail" placeholder="请输入发件人邮箱"></el-input>
            </el-form-item>
            <el-form-item label="发件人名称" prop="senderName">
              <el-input v-model="emailForm.senderName" placeholder="请输入发件人名称"></el-input>
            </el-form-item>
            <el-form-item label="邮箱密码" prop="emailPassword">
              <el-input v-model="emailForm.emailPassword" placeholder="请输入邮箱密码" type="password"></el-input>
            </el-form-item>
            <el-form-item label="启用SSL" prop="enableSSL">
              <el-switch v-model="emailForm.enableSSL"></el-switch>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitEmailForm">保存</el-button>
              <el-button @click="resetEmailForm">重置</el-button>
              <el-button type="success" @click="testEmail">测试邮件</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="安全设置" name="security">
          <el-form :model="securityForm" :rules="securityRules" ref="securityFormRef" label-width="120px">
            <el-form-item label="密码最小长度" prop="minPasswordLength">
              <el-input v-model="securityForm.minPasswordLength" placeholder="请输入密码最小长度" type="number"></el-input>
            </el-form-item>
            <el-form-item label="密码过期天数" prop="passwordExpireDays">
              <el-input v-model="securityForm.passwordExpireDays" placeholder="请输入密码过期天数" type="number"></el-input>
            </el-form-item>
            <el-form-item label="登录失败限制" prop="loginFailLimit">
              <el-input v-model="securityForm.loginFailLimit" placeholder="请输入登录失败限制" type="number"></el-input>
            </el-form-item>
            <el-form-item label="锁定时间(分钟)" prop="lockTime">
              <el-input v-model="securityForm.lockTime" placeholder="请输入锁定时间" type="number"></el-input>
            </el-form-item>
            <el-form-item label="启用验证码" prop="enableCaptcha">
              <el-switch v-model="securityForm.enableCaptcha"></el-switch>
            </el-form-item>
            <el-form-item label="会话超时(分钟)" prop="sessionTimeout">
              <el-input v-model="securityForm.sessionTimeout" placeholder="请输入会话超时时间" type="number"></el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitSecurityForm">保存</el-button>
              <el-button @click="resetSecurityForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'

export default {
  name: 'SystemSettings',
  setup() {
    const activeTab = ref('basic')
    const basicFormRef = ref(null)
    const businessFormRef = ref(null)
    const emailFormRef = ref(null)
    const securityFormRef = ref(null)

    // 基本设置表单
    const basicForm = reactive({
      systemName: '超市管理系统',
      systemVersion: '1.0.0',
      systemDescription: '现代化超市管理系统，提供商品管理、采购库存、前台收银、销售统计等功能',
      contactPhone: '400-123-4567',
      contactEmail: 'support@example.com',
      companyName: '示例超市有限公司',
      companyAddress: '北京市朝阳区示例街道123号'
    })

    // 业务设置表单
    const businessForm = reactive({
      defaultTaxRate: 0.13,
      defaultDiscountRate: 0.95,
      inventoryWarningThreshold: 50,
      maxPurchaseQuantity: 1000,
      minPurchaseQuantity: 10
    })

    // 邮件设置表单
    const emailForm = reactive({
      smtpServer: 'smtp.example.com',
      smtpPort: 465,
      senderEmail: 'system@example.com',
      senderName: '超市管理系统',
      emailPassword: 'password',
      enableSSL: true
    })

    // 安全设置表单
    const securityForm = reactive({
      minPasswordLength: 6,
      passwordExpireDays: 90,
      loginFailLimit: 5,
      lockTime: 30,
      enableCaptcha: true,
      sessionTimeout: 30
    })

    // 验证规则
    const basicRules = {
      systemName: [
        { required: true, message: '请输入系统名称', trigger: 'blur' }
      ],
      systemVersion: [
        { required: true, message: '请输入系统版本', trigger: 'blur' }
      ]
    }

    const businessRules = {
      defaultTaxRate: [
        { required: true, message: '请输入默认税率', trigger: 'blur' }
      ],
      inventoryWarningThreshold: [
        { required: true, message: '请输入库存预警阈值', trigger: 'blur' }
      ]
    }

    const emailRules = {
      smtpServer: [
        { required: true, message: '请输入SMTP服务器', trigger: 'blur' }
      ],
      smtpPort: [
        { required: true, message: '请输入SMTP端口', trigger: 'blur' }
      ],
      senderEmail: [
        { required: true, message: '请输入发件人邮箱', trigger: 'blur' },
        { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
      ]
    }

    const securityRules = {
      minPasswordLength: [
        { required: true, message: '请输入密码最小长度', trigger: 'blur' }
      ],
      passwordExpireDays: [
        { required: true, message: '请输入密码过期天数', trigger: 'blur' }
      ]
    }

    // 提交基本设置表单
    const submitBasicForm = () => {
      basicFormRef.value.validate((valid) => {
        if (valid) {
          console.log('提交基本设置', basicForm)
          // 实际项目中这里会调用API保存设置
          ElMessage.success('保存成功')
        }
      })
    }

    // 重置基本设置表单
    const resetBasicForm = () => {
      basicFormRef.value.resetFields()
    }

    // 提交业务设置表单
    const submitBusinessForm = () => {
      businessFormRef.value.validate((valid) => {
        if (valid) {
          // 验证库存上下限
          if (businessForm.maxPurchaseQuantity <= businessForm.minPurchaseQuantity) {
            ElMessage.warning('最大采购数量必须大于最小采购数量')
            return
          }
          console.log('提交业务设置', businessForm)
          // 实际项目中这里会调用API保存设置
          ElMessage.success('保存成功')
        }
      })
    }

    // 重置业务设置表单
    const resetBusinessForm = () => {
      businessFormRef.value.resetFields()
    }

    // 提交邮件设置表单
    const submitEmailForm = () => {
      emailFormRef.value.validate((valid) => {
        if (valid) {
          console.log('提交邮件设置', emailForm)
          // 实际项目中这里会调用API保存设置
          ElMessage.success('保存成功')
        }
      })
    }

    // 重置邮件设置表单
    const resetEmailForm = () => {
      emailFormRef.value.resetFields()
    }

    // 测试邮件
    const testEmail = () => {
      console.log('测试邮件')
      // 实际项目中这里会调用API测试邮件发送
      ElMessage.success('邮件测试成功')
    }

    // 提交安全设置表单
    const submitSecurityForm = () => {
      securityFormRef.value.validate((valid) => {
        if (valid) {
          console.log('提交安全设置', securityForm)
          // 实际项目中这里会调用API保存设置
          ElMessage.success('保存成功')
        }
      })
    }

    // 重置安全设置表单
    const resetSecurityForm = () => {
      securityFormRef.value.resetFields()
    }

    return {
      activeTab,
      basicFormRef,
      businessFormRef,
      emailFormRef,
      securityFormRef,
      basicForm,
      businessForm,
      emailForm,
      securityForm,
      basicRules,
      businessRules,
      emailRules,
      securityRules,
      submitBasicForm,
      resetBasicForm,
      submitBusinessForm,
      resetBusinessForm,
      submitEmailForm,
      resetEmailForm,
      testEmail,
      submitSecurityForm,
      resetSecurityForm
    }
  }
}
</script>

<style scoped>
.system-settings {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.el-tabs {
  margin-top: 20px;
}

.el-form {
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.el-form-item {
  margin-bottom: 20px;
}
</style>