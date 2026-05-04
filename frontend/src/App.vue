<template>
  <div class="app-container">
    <div v-if="!isLoggedIn" class="login-page">
      <router-view />
    </div>
    <el-container v-else class="main-container">
      <el-header height="60px" class="header">
        <div class="header-left">
          <h1 class="system-title">超市管理系统</h1>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="user-info">
              <el-avatar size="small" :src="userAvatar"></el-avatar>
              <span>{{ userName }}</span>
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>个人中心</el-dropdown-item>
                <el-dropdown-item>修改密码</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-container>
        <el-aside class="sidebar">
          <el-menu
            :default-active="activeMenu"
            class="menu"
            background-color="#e6f2ff"
            text-color="#003366"
            active-text-color="#0070e0"
            :collapse-transition="false"
            router
          >
            <el-menu-item index="/dashboard">
              <el-icon><house /></el-icon>
              <span>首页</span>
            </el-menu-item>
            <el-sub-menu index="goods" v-if="hasPermission('goods') || hasPermission('goods:list') || hasPermission('goods:barcode')">
              <template #title>
                <el-icon><goods /></el-icon>
                <span>商品管理</span>
              </template>
              <el-menu-item index="/goods/category" v-if="hasPermission('goods:category')">商品分类</el-menu-item>
              <el-menu-item index="/goods/list" v-if="hasPermission('goods:list')">商品信息</el-menu-item>
              <el-menu-item index="/goods/price" v-if="hasPermission('goods:price')">价格管理</el-menu-item>
              <el-menu-item index="/goods/barcode" v-if="hasPermission('goods:barcode')">条码管理</el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="inventory" v-if="hasPermission('stock:query') || hasPermission('stock:alert') || hasPermission('purchase:order') || hasPermission('purchase:inbound') || hasPermission('purchase')">
              <template #title>
                <el-icon><box /></el-icon>
                <span>采购与库存</span>
              </template>
              <el-menu-item index="/inventory/query" v-if="hasPermission('stock:query')">库存查询</el-menu-item>
              <el-menu-item index="/inventory/alert" v-if="hasPermission('stock:alert')">库存预警</el-menu-item>
              <el-menu-item index="/inventory/purchase" v-if="hasPermission('purchase:order')">采购订单</el-menu-item>
              <el-menu-item index="/inventory/inbound" v-if="hasPermission('purchase:inbound')">入库管理</el-menu-item>
              <el-menu-item index="/inventory/outbound" v-if="hasPermission('purchase')">出库管理</el-menu-item>
            </el-sub-menu>
            <el-menu-item index="/cashier" v-if="hasPermission('sale:cashier')">
              <el-icon><shop /></el-icon>
              <span>前台收银</span>
            </el-menu-item>
            <el-menu-item index="/sales/order" v-if="hasPermission('sale:order')">
              <el-icon><Document /></el-icon>
              <span>销售订单</span>
            </el-menu-item>
            <el-menu-item index="/sales/return" v-if="hasPermission('sale:return')">
              <el-icon><RefreshRight /></el-icon>
              <span>退货管理</span>
            </el-menu-item>
            <el-sub-menu index="report" v-if="hasPermission('report:sale') || hasPermission('report:profit') || hasPermission('report:stock')">
              <template #title>
                <el-icon><data-analysis /></el-icon>
                <span>销售统计与报表</span>
              </template>
              <el-menu-item index="/report/sales" v-if="hasPermission('report:sale')">销售数据</el-menu-item>
              <el-menu-item index="/report/profit" v-if="hasPermission('report:profit')">利润分析</el-menu-item>
              <el-menu-item index="/report/turnover" v-if="hasPermission('report:turnover')">库存周转率</el-menu-item>
              <el-menu-item index="/report/trend" v-if="hasPermission('report:trend')">销售趋势</el-menu-item>
              <el-menu-item index="/report/visual" v-if="hasPermission('report:visual')">可视化报表</el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="system" v-if="hasPermission('system:user') || hasPermission('system:role') || hasPermission('member') || hasPermission('system:settings') || hasPermission('system:log')">
              <template #title>
                <el-icon><setting /></el-icon>
                <span>系统管理</span>
              </template>
              <el-menu-item index="/system/user" v-if="hasPermission('system:user')">用户管理</el-menu-item>
              <el-menu-item index="/system/role" v-if="hasPermission('system:role')">权限管理</el-menu-item>
              <el-menu-item index="/system/member" v-if="hasPermission('member')">会员管理</el-menu-item>
              <el-menu-item index="/system/settings" v-if="hasPermission('system:settings')">系统设置</el-menu-item>
              <el-menu-item index="/system/log" v-if="hasPermission('system:log')">日志管理</el-menu-item>
            </el-sub-menu>
          </el-menu>
        </el-aside>
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowDown, House, Goods, Box, Shop, DataAnalysis, Setting, Document, RefreshRight } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'App',
  components: {
    ArrowDown,
    House,
    Goods,
    Box,
    Shop,
    DataAnalysis,
    Setting,
    Document,
    RefreshRight
  },
  setup() {
    const route = useRoute()
    const userAvatar = ref('https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png')
    const userName = ref('管理员')
    const userPermissions = ref([])

    const isLoggedIn = computed(() => {
      return !!localStorage.getItem('token')
    })

    const updateUserInfo = () => {
      const userInfo = localStorage.getItem('userInfo')
      if (userInfo) {
        try {
          const parsed = JSON.parse(userInfo)
          userName.value = parsed.realName || parsed.username || '管理员'
        } catch (e) {
          console.error('解析用户信息失败', e)
        }
      }
      const permissionsStr = localStorage.getItem('permissions')
      if (permissionsStr) {
        try {
          userPermissions.value = JSON.parse(permissionsStr)
        } catch (e) {
          userPermissions.value = []
        }
      }
    }

    const hasPermission = (permission) => {
      if (!permission) return true
      return userPermissions.value.includes(permission)
    }

    onMounted(() => {
      updateUserInfo()
    })

    watch(() => route.path, () => {
      updateUserInfo()
    })

    const activeMenu = computed(() => {
      return route.path
    })

    const handleLogout = () => {
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        ElMessage.success('已退出登录')
        window.location.href = '/login'
      }).catch(() => {
      })
    }

    return {
      isLoggedIn,
      userAvatar,
      userName,
      userPermissions,
      activeMenu,
      hasPermission,
      handleLogout
    }
  }
}
</script>

<style scoped>
.app-container {
  height: 100vh;
  width: 100vw;
  overflow: hidden;
}

.login-page {
  height: 100vh;
  width: 100vw;
}

.main-container {
  height: 100%;
  background-color: #f0f2f5;
}

.header {
  background-color: #d0e8ff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  flex-shrink: 0;
}

.system-title {
  color: #003366;
  font-size: 20px;
  margin: 0;
  font-weight: bold;
}

.user-info {
  color: #003366;
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 8px;
}

.sidebar {
  background-color: #e6f2ff;
  box-shadow: 2px 0 4px rgba(0, 0, 0, 0.1);
  overflow-y: auto;
  overflow-x: hidden;
  height: calc(100vh - 60px);
  width: 200px;
  flex-shrink: 0;
}

.sidebar::-webkit-scrollbar {
  display: none;
}

.sidebar {
  -ms-overflow-style: none;
  scrollbar-width: none;
}

.menu {
  border-right: none;
  min-height: calc(100vh - 60px);
}

.main-content {
  padding: 20px;
  overflow-y: auto;
  background-color: #f0f2f5;
  height: calc(100vh - 60px);
}
</style>